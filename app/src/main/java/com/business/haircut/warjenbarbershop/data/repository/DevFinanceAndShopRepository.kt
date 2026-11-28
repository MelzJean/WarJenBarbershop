package com.business.haircut.warjenbarbershop.data.repository

import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.data.remote.FirebaseRtdbSyncClient
import com.business.haircut.warjenbarbershop.data.remote.SqlApiClient
import com.business.haircut.warjenbarbershop.domain.model.LedgerTransaction
import com.business.haircut.warjenbarbershop.domain.model.LiveChairState
import com.business.haircut.warjenbarbershop.domain.model.LiveQueueState
import com.business.haircut.warjenbarbershop.domain.model.PaymentMethod
import com.business.haircut.warjenbarbershop.domain.model.QueueWaitingEntry
import com.business.haircut.warjenbarbershop.domain.model.ShopService
import com.business.haircut.warjenbarbershop.domain.model.StaffClockLog
import com.business.haircut.warjenbarbershop.domain.model.formatTo12Hour
import com.business.haircut.warjenbarbershop.domain.repository.FinanceRepository
import com.business.haircut.warjenbarbershop.domain.repository.ShopRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DevFinanceRepository(
    private val sqlApiClient: SqlApiClient? = null
) : FinanceRepository {

    private val _transactions = MutableStateFlow<List<LedgerTransaction>>(emptyList())
    override val transactions: StateFlow<List<LedgerTransaction>> = _transactions.asStateFlow()

    private val _availableBalance = MutableStateFlow(0.0)
    override val availableBalance: StateFlow<Double> = _availableBalance.asStateFlow()

    override suspend fun logTransaction(
        barberId: String,
        grossAmount: Double,
        tipAmount: Double,
        method: PaymentMethod
    ) {
        val loggedAt = SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(Date())
        _transactions.update { current ->
            current + LedgerTransaction("tx-${current.size + 1}", barberId, grossAmount, tipAmount, method, loggedAt)
        }
        _availableBalance.update { it + grossAmount + tipAmount }
        sqlApiClient?.insertLedgerTransaction(barberId, grossAmount, tipAmount, method)
    }

    override suspend fun dispatchPayout(destination: String): Result<Double> {
        val dispatched = _availableBalance.value
        _availableBalance.value = 0.0
        return Result.success(dispatched)
    }

    override fun clearCache() {
        _transactions.value = emptyList()
        _availableBalance.value = 0.0
    }
}

class DevShopRepository(
    private val rtdbSyncClient: FirebaseRtdbSyncClient? = null,
    private val sqlApiClient: SqlApiClient? = null,
    private val sessionStorage: SessionStorage? = null
) : ShopRepository {

    private val _queueState = MutableStateFlow(
        LiveQueueState(
            isOpen = sessionStorage?.loadBooleanPref(KEY_QUEUE_OPEN, false) ?: false,
            waitingCount = 0,
            estWaitMins = 15,
            activeBarbersCount = 0
        )
    )
    override val queueState: StateFlow<LiveQueueState> = _queueState.asStateFlow()

    private val _chairState = MutableStateFlow(LiveChairState(chairId = "01", status = "AVAILABLE", clientName = "", startTimestamp = 0L))
    override val chairState: StateFlow<LiveChairState> = _chairState.asStateFlow()

    private val _services = MutableStateFlow<List<ShopService>>(emptyList())
    override val services: StateFlow<List<ShopService>> = _services.asStateFlow()

    private val _clockLogs = MutableStateFlow(loadPersistedClockLogs())
    override val clockLogs: StateFlow<List<StaffClockLog>> = _clockLogs.asStateFlow()

    private val _queueEntries = MutableStateFlow<List<QueueWaitingEntry>>(emptyList())
    override val queueEntries: StateFlow<List<QueueWaitingEntry>> = _queueEntries.asStateFlow()

    override suspend fun refreshQueueState() {
        val remote = rtdbSyncClient?.readQueueState()
        val remoteClockLogs = rtdbSyncClient?.readClockLogs()
        if (remoteClockLogs != null) {
            _clockLogs.value = remoteClockLogs
            savePersistedClockLogs(remoteClockLogs)
        }
        val activeCount = _clockLogs.value.count { it.isClockedIn }
        if (remote != null) {
            val (triple, entries) = remote
            _queueEntries.value = entries
            _queueState.update {
                it.copy(
                    isOpen = triple.first,
                    estWaitMins = triple.second,
                    waitingCount = entries.size,
                    activeBarbersCount = activeCount
                )
            }
            sessionStorage?.saveBooleanPref(KEY_QUEUE_OPEN, triple.first)
        } else if (remoteClockLogs != null) {
            _queueState.update { it.copy(activeBarbersCount = activeCount) }
        }
    }

    override suspend fun toggleWalkInQueue() {
        val nextOpen = !_queueState.value.isOpen
        if (!nextOpen) _queueEntries.value = emptyList()
        val nextWaiting = if (nextOpen) _queueState.value.waitingCount else 0
        _queueState.update { it.copy(isOpen = nextOpen, waitingCount = nextWaiting) }
        sessionStorage?.saveBooleanPref(KEY_QUEUE_OPEN, nextOpen)
        rtdbSyncClient?.writeQueueState(nextOpen, _queueState.value.estWaitMins, nextWaiting, _queueEntries.value)
    }

    override suspend fun setQueueOpen(open: Boolean) {
        if (!open) _queueEntries.value = emptyList()
        val nextWaiting = if (open) _queueState.value.waitingCount else 0
        _queueState.update { it.copy(isOpen = open, waitingCount = nextWaiting) }
        sessionStorage?.saveBooleanPref(KEY_QUEUE_OPEN, open)
        rtdbSyncClient?.writeQueueState(open, _queueState.value.estWaitMins, nextWaiting, _queueEntries.value)
    }

    override suspend fun updateWaitingCount(delta: Int) {
        val nextCount = (_queueState.value.waitingCount + delta).coerceAtLeast(0)
        _queueState.update { it.copy(waitingCount = nextCount) }
        rtdbSyncClient?.writeQueueState(_queueState.value.isOpen, _queueState.value.estWaitMins, nextCount, _queueEntries.value)
    }

    override suspend fun joinWalkInQueue(customerName: String, cutStyle: String) {
        val cleanName = customerName.trim().ifBlank { "Walk-In Guest" }
        val now = SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(Date())
        val entry = QueueWaitingEntry("q-${System.currentTimeMillis()}", cleanName, now, cutStyle.trim())
        val nextEntries = _queueEntries.value.filterNot { it.customerName.equals(cleanName, ignoreCase = true) } + entry
        _queueEntries.value = nextEntries
        _queueState.update { it.copy(waitingCount = nextEntries.size) }
        rtdbSyncClient?.writeQueueState(_queueState.value.isOpen, _queueState.value.estWaitMins, nextEntries.size, nextEntries)
    }

    override suspend fun leaveWalkInQueue(idOrName: String) {
        val nextEntries = if (idOrName.isBlank()) emptyList() else _queueEntries.value.filterNot {
            it.id == idOrName || it.customerName.equals(idOrName.trim(), ignoreCase = true)
        }
        _queueEntries.value = nextEntries
        _queueState.update { it.copy(waitingCount = nextEntries.size) }
        rtdbSyncClient?.writeQueueState(_queueState.value.isOpen, _queueState.value.estWaitMins, nextEntries.size, nextEntries)
    }

    override suspend fun recordClockToggle(
        staffId: String,
        staffName: String,
        roleLabel: String,
        timeLabel: String
    ): Boolean {
        val existing = _clockLogs.value.firstOrNull { it.staffId == staffId }
        val nextClockedIn = !(existing?.isClockedIn ?: false)
        val updatedEntry = StaffClockLog(
            staffId = staffId,
            staffName = staffName,
            roleLabel = roleLabel,
            isClockedIn = nextClockedIn,
            clockInTime = if (nextClockedIn) timeLabel else existing?.clockInTime.orEmpty(),
            clockOutTime = if (!nextClockedIn) timeLabel else existing?.clockOutTime.orEmpty()
        )
        val nextList = _clockLogs.value.filterNot { it.staffId == staffId } + updatedEntry
        _clockLogs.value = nextList
        _queueState.update { it.copy(activeBarbersCount = nextList.count { log -> log.isClockedIn }) }
        savePersistedClockLogs(nextList)
        rtdbSyncClient?.writeClockLog(updatedEntry)
        return nextClockedIn
    }

    override suspend fun setStaffBarberMode(staffId: String, staffName: String, isBarber: Boolean) {
        val existing = _clockLogs.value.firstOrNull { it.staffId == staffId }
        val updatedEntry = StaffClockLog(
            staffId = staffId,
            staffName = existing?.staffName?.ifBlank { staffName } ?: staffName,
            roleLabel = if (isBarber) "Barber" else "Manager",
            isClockedIn = existing?.isClockedIn ?: false,
            clockInTime = existing?.clockInTime.orEmpty(),
            clockOutTime = existing?.clockOutTime.orEmpty()
        )
        val nextList = _clockLogs.value.filterNot { it.staffId == staffId } + updatedEntry
        _clockLogs.value = nextList
        savePersistedClockLogs(nextList)
        rtdbSyncClient?.writeClockLog(updatedEntry)
    }

    override suspend fun updateChairState(chairId: String, status: String, clientName: String) {
        val ts = System.currentTimeMillis()
        _chairState.value = LiveChairState(chairId, status, clientName, ts)
        rtdbSyncClient?.writeChairState(chairId, status, clientName, ts)
    }

    override suspend fun updateService(serviceId: String, price: Double, durationDetail: String) {
        _services.update { list ->
            list.map { svc ->
                if (svc.serviceId == serviceId) svc.copy(price = price, durationDetail = durationDetail) else svc
            }
        }
        sqlApiClient?.updateService(serviceId, price, durationDetail)
    }

    override fun clearCache() {
        val persistedOpen = sessionStorage?.loadBooleanPref(KEY_QUEUE_OPEN, false) ?: false
        _queueState.value = LiveQueueState(isOpen = persistedOpen, waitingCount = 0, estWaitMins = 15, activeBarbersCount = 0)
        _chairState.value = LiveChairState(chairId = "01", status = "AVAILABLE", clientName = "", startTimestamp = 0L)
        _services.value = emptyList()
    }

    private fun loadPersistedClockLogs(): List<StaffClockLog> = runCatching {
        val raw = sessionStorage?.loadStringPref(KEY_CLOCK_LOGS, "[]") ?: "[]"
        val arr = JSONArray(raw)
        List(arr.length()) { idx ->
            val obj = arr.getJSONObject(idx)
            StaffClockLog(
                staffId = obj.optString("staffId"),
                staffName = obj.optString("staffName"),
                roleLabel = obj.optString("roleLabel"),
                isClockedIn = obj.optBoolean("isClockedIn", false),
                clockInTime = formatTo12Hour(obj.optString("clockInTime", "")),
                clockOutTime = formatTo12Hour(obj.optString("clockOutTime", ""))
            )
        }
    }.getOrDefault(emptyList())

    private suspend fun savePersistedClockLogs(logs: List<StaffClockLog>) {
        val arr = JSONArray()
        logs.forEach { log ->
            arr.put(
                JSONObject()
                    .put("staffId", log.staffId)
                    .put("staffName", log.staffName)
                    .put("roleLabel", log.roleLabel)
                    .put("isClockedIn", log.isClockedIn)
                    .put("clockInTime", log.clockInTime)
                    .put("clockOutTime", log.clockOutTime)
            )
        }
        sessionStorage?.saveStringPref(KEY_CLOCK_LOGS, arr.toString())
    }

    private companion object {
        const val KEY_QUEUE_OPEN = "walk_in_queue_open"
        const val KEY_CLOCK_LOGS = "staff_clock_logs"
    }
}
