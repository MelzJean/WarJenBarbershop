package com.business.haircut.warjenbarbershop.data.repository

import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.data.remote.SqlApiClient
import com.business.haircut.warjenbarbershop.domain.model.LiveChairState
import com.business.haircut.warjenbarbershop.domain.model.LiveQueueState
import com.business.haircut.warjenbarbershop.domain.model.QueueWaitingEntry
import com.business.haircut.warjenbarbershop.domain.model.ShopService
import com.business.haircut.warjenbarbershop.domain.model.StaffClockLog
import com.business.haircut.warjenbarbershop.domain.repository.ShopRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DevShopRepository(
    private val sqlApiClient: SqlApiClient? = null,
    private val sessionStorage: SessionStorage? = null
) : ShopRepository {

    private val _queueState = MutableStateFlow(
        LiveQueueState(isOpen = sessionStorage?.loadBooleanPref(KEY_QUEUE_OPEN, false) ?: false, waitingCount = 0, estWaitMins = 15, activeBarbersCount = 0)
    )
    override val queueState: StateFlow<LiveQueueState> = _queueState.asStateFlow()
    private val _chairState = MutableStateFlow(LiveChairState(chairId = "01", status = "AVAILABLE", clientName = "", startTimestamp = 0L))
    override val chairState: StateFlow<LiveChairState> = _chairState.asStateFlow()
    private val _services = MutableStateFlow<List<ShopService>>(emptyList())
    override val services: StateFlow<List<ShopService>> = _services.asStateFlow()
    private val _clockLogs = MutableStateFlow(loadPersistedClockLogs(sessionStorage, KEY_CLOCK_LOGS))
    override val clockLogs: StateFlow<List<StaffClockLog>> = _clockLogs.asStateFlow()
    private val _queueEntries = MutableStateFlow<List<QueueWaitingEntry>>(emptyList())
    override val queueEntries: StateFlow<List<QueueWaitingEntry>> = _queueEntries.asStateFlow()
    private val _baseCutFee = MutableStateFlow(sessionStorage?.loadStringPref(KEY_BASE_CUT_FEE, "80.0")?.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 80.0)
    override val baseCutFee: StateFlow<Double> = _baseCutFee.asStateFlow()

    override suspend fun refreshQueueState() = coroutineScope {
        val shopClient = sqlApiClient?.shopClient ?: return@coroutineScope
        val queueDeferred = async { shopClient.readQueueState() }
        val logsDeferred = async { shopClient.readClockLogs() }
        val remote = queueDeferred.await()
        val remoteClockLogs = logsDeferred.await()
        if (remoteClockLogs != null) {
            _clockLogs.value = remoteClockLogs
            savePersistedClockLogs(sessionStorage, KEY_CLOCK_LOGS, remoteClockLogs)
        }
        val activeCount = _clockLogs.value.count { it.isClockedIn }
        if (remote != null) {
            _queueEntries.value = remote.entries
            _baseCutFee.value = remote.baseCutFee
            _queueState.update {
                it.copy(isOpen = remote.isOpen, estWaitMins = remote.estWaitMins, waitingCount = remote.entries.size, activeBarbersCount = activeCount)
            }
            sessionStorage?.saveBooleanPref(KEY_QUEUE_OPEN, remote.isOpen)
            sessionStorage?.saveStringPref(KEY_BASE_CUT_FEE, String.format(Locale.US, "%.2f", remote.baseCutFee))
        } else if (remoteClockLogs != null) {
            _queueState.update { it.copy(activeBarbersCount = activeCount) }
        }
    }

    override suspend fun updateBaseCutFee(fee: Double): Result<Unit> {
        if (fee <= 0.0) return Result.failure(IllegalArgumentException("Enter a valid cut fee."))
        val result = sqlApiClient?.shopClient?.writeBaseCutFee(fee) ?: Result.success(Unit)
        if (result.isSuccess) {
            _baseCutFee.value = fee
            sessionStorage?.saveStringPref(KEY_BASE_CUT_FEE, String.format(Locale.US, "%.2f", fee))
        }
        return result
    }

    override suspend fun toggleWalkInQueue(): Result<Unit> = setQueueOpen(!_queueState.value.isOpen)

    override suspend fun setQueueOpen(open: Boolean): Result<Unit> {
        val result = sqlApiClient?.shopClient?.writeQueueSettings(open, _queueState.value.estWaitMins) ?: Result.success(Unit)
        if (result.isFailure) return result
        if (!open) {
            sqlApiClient?.shopClient?.deleteQueueEntry("")
            _queueEntries.value = emptyList()
        }
        val nextWaiting = if (open) _queueState.value.waitingCount else 0
        _queueState.update { it.copy(isOpen = open, waitingCount = nextWaiting) }
        sessionStorage?.saveBooleanPref(KEY_QUEUE_OPEN, open)
        return Result.success(Unit)
    }

    override suspend fun joinWalkInQueue(userId: String, customerName: String, cutStyle: String): Result<Unit> {
        val cleanUid = userId.trim()
        if (sqlApiClient != null && cleanUid.isBlank()) {
            return Result.failure(IllegalStateException("Missing customer UID."))
        }
        val cleanName = customerName.trim().ifBlank { "Customer" }
        val now = SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(Date())
        val entry = QueueWaitingEntry("q-${System.currentTimeMillis()}", cleanName, now, cutStyle.trim(), cleanUid)
        val result = sqlApiClient?.shopClient?.insertQueueEntry(entry) ?: Result.success(Unit)
        if (result.isSuccess) {
            val nextEntries = _queueEntries.value.filterNot {
                if (cleanUid.isNotBlank()) it.userId == cleanUid else it.customerName.equals(cleanName, ignoreCase = true)
            } + entry
            _queueEntries.value = nextEntries
            _queueState.update { it.copy(waitingCount = nextEntries.size) }
        }
        return result
    }

    override suspend fun leaveWalkInQueue(identifier: String): Result<Unit> {
        val trimmed = identifier.trim()
        val result = sqlApiClient?.shopClient?.deleteQueueEntry(trimmed) ?: Result.success(Unit)
        if (result.isSuccess) {
            val nextEntries = if (trimmed.isBlank()) emptyList() else _queueEntries.value.filterNot {
                it.id == trimmed || it.userId == trimmed || it.customerName.equals(trimmed, ignoreCase = true)
            }
            _queueEntries.value = nextEntries
            _queueState.update { it.copy(waitingCount = nextEntries.size) }
        }
        return result
    }

    override suspend fun recordClockToggle(staffId: String, staffName: String, roleLabel: String, timeLabel: String): Result<Boolean> {
        val existing = findClockLog(staffId, staffName)
        val nextClockedIn = !(existing?.isClockedIn ?: false)
        val entry = StaffClockLog(
            staffId = staffId, staffName = staffName, roleLabel = roleLabel, isClockedIn = nextClockedIn,
            clockInTime = if (nextClockedIn) timeLabel else existing?.clockInTime.orEmpty(),
            clockOutTime = if (!nextClockedIn) timeLabel else existing?.clockOutTime.orEmpty()
        )
        return persistClockEntry(staffId, entry).map { nextClockedIn }
    }

    override suspend fun setStaffBarberMode(staffId: String, staffName: String, isBarber: Boolean): Result<Unit> {
        val existing = findClockLog(staffId, staffName)
        val entry = StaffClockLog(
            staffId = staffId, staffName = existing?.staffName?.ifBlank { staffName } ?: staffName,
            roleLabel = if (isBarber) "Barber" else "Manager", isClockedIn = existing?.isClockedIn ?: false,
            clockInTime = existing?.clockInTime.orEmpty(), clockOutTime = existing?.clockOutTime.orEmpty()
        )
        return persistClockEntry(staffId, entry)
    }

    private fun findClockLog(staffId: String, staffName: String): StaffClockLog? = _clockLogs.value.lastOrNull {
        it.staffId.equals(staffId, ignoreCase = true) || (staffName.isNotBlank() && it.staffName.equals(staffName, ignoreCase = true))
    }

    private suspend fun persistClockEntry(staffId: String, entry: StaffClockLog): Result<Unit> {
        val result = sqlApiClient?.shopClient?.writeClockLog(entry) ?: Result.success(Unit)
        if (result.isSuccess) {
            val nextList = _clockLogs.value.filterNot { it.staffId.equals(staffId, ignoreCase = true) } + entry
            _clockLogs.value = nextList
            _queueState.update { it.copy(activeBarbersCount = nextList.count { log -> log.isClockedIn }) }
            savePersistedClockLogs(sessionStorage, KEY_CLOCK_LOGS, nextList)
        }
        return result
    }

    override suspend fun updateChairState(chairId: String, status: String, clientName: String) {
        val ts = System.currentTimeMillis()
        _chairState.value = LiveChairState(chairId, status, clientName, ts)
    }

    override suspend fun updateService(serviceId: String, price: Double, durationDetail: String) {
        _services.update { list ->
            list.map { svc -> if (svc.serviceId == serviceId) svc.copy(price = price, durationDetail = durationDetail) else svc }
        }
    }

    override fun clearCache() {
        val persistedOpen = sessionStorage?.loadBooleanPref(KEY_QUEUE_OPEN, false) ?: false
        _queueState.value = LiveQueueState(isOpen = persistedOpen, waitingCount = 0, estWaitMins = 15, activeBarbersCount = 0)
        _chairState.value = LiveChairState(chairId = "01", status = "AVAILABLE", clientName = "", startTimestamp = 0L)
        _services.value = emptyList()
        _queueEntries.value = emptyList()
        _clockLogs.value = emptyList()
        _baseCutFee.value = 80.0
    }

    private companion object {
        const val KEY_QUEUE_OPEN = "walk_in_queue_open"
        const val KEY_CLOCK_LOGS = "staff_clock_logs"
        const val KEY_BASE_CUT_FEE = "base_cut_fee"
    }
}
