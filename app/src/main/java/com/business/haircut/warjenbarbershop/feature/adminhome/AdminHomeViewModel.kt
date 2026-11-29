package com.business.haircut.warjenbarbershop.feature.adminhome

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.business.haircut.warjenbarbershop.core.platform.AdminNotifier
import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.domain.model.Appointment
import com.business.haircut.warjenbarbershop.domain.model.AppointmentStatus
import com.business.haircut.warjenbarbershop.domain.model.LiveQueueState
import com.business.haircut.warjenbarbershop.domain.model.PaymentMethod
import com.business.haircut.warjenbarbershop.domain.model.formatTo12Hour
import com.business.haircut.warjenbarbershop.domain.model.QueueWaitingEntry
import com.business.haircut.warjenbarbershop.domain.repository.AdminSettingsRepository
import com.business.haircut.warjenbarbershop.domain.repository.AgendaRepository
import com.business.haircut.warjenbarbershop.domain.repository.ClientRepository
import com.business.haircut.warjenbarbershop.domain.repository.FinanceRepository
import com.business.haircut.warjenbarbershop.domain.repository.ShopRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AdminHomeViewModel(
    private val agendaRepository: AgendaRepository,
    private val financeRepository: FinanceRepository,
    private val shopRepository: ShopRepository? = null,
    private val adminSettingsRepository: AdminSettingsRepository? = null,
    private val adminNotifier: AdminNotifier? = null,
    private val clientRepository: ClientRepository? = null,
    private val sessionStorage: SessionStorage? = null
) : ViewModel() {

    private val staffFilterFlow = MutableStateFlow<Pair<String, String>?>(null)
    private val _uiState = MutableStateFlow(AdminHomeUiState(selectedCalendarDate = todayDateLabel()))
    val uiState: StateFlow<AdminHomeUiState> = _uiState.asStateFlow()

    private fun todayDateLabel(): String = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date())

    fun setStaffFilter(barberId: String?, barberName: String? = null) {
        staffFilterFlow.value = if (barberId.isNullOrBlank() && barberName.isNullOrBlank()) null else (barberId.orEmpty() to barberName.orEmpty())
    }

    private fun filterForStaff(appts: List<Appointment>, filter: Pair<String, String>?): List<Appointment> {
        if (filter == null) return appts
        val (id, name) = filter
        return appts.filter { appt ->
            (id.isNotBlank() && appt.barberId == id) ||
                (name.isNotBlank() && appt.barberId.equals(name, ignoreCase = true))
        }
    }

    init {
        val queueFlow = shopRepository?.queueState ?: MutableStateFlow(LiveQueueState(isOpen = false, waitingCount = 0))
        val clockFlow = shopRepository?.clockLogs ?: MutableStateFlow(emptyList())
        val queueEntriesFlow = shopRepository?.queueEntries ?: MutableStateFlow(emptyList())
        combine(
            combine(agendaRepository.appointments, financeRepository.transactions, queueFlow, staffFilterFlow) { a, t, q, s ->
                listOf(a, t, q, s)
            },
            clockFlow,
            queueEntriesFlow
        ) { packed, clockLogs, qEntries ->
            @Suppress("UNCHECKED_CAST")
            val appts = packed[0] as List<Appointment>
            @Suppress("UNCHECKED_CAST")
            val txs = packed[1] as List<com.business.haircut.warjenbarbershop.domain.model.LedgerTransaction>
            val queue = packed[2] as LiveQueueState
            @Suppress("UNCHECKED_CAST")
            val staffFilter = packed[3] as Pair<String, String>?

            val scopedAppts = filterForStaff(appts, staffFilter)
            val activeStaffId = staffFilter?.first?.ifBlank { null } ?: sessionStorage?.getSupabaseUid() ?: "admin-01"
            val clockedIn = clockLogs.firstOrNull { it.staffId == activeStaffId }?.isClockedIn ?: false
            val gross = txs.sumOf { it.grossAmount }
            val tips = txs.sumOf { it.tipAmount }
            val today = todayDateLabel()
            val counts = scopedAppts.filter { it.status != AppointmentStatus.CANCELLED }
                .groupingBy { it.endTime.ifBlank { today } }.eachCount()
            _uiState.update { state ->
                val activeDate = if (state.selectedDate == DateFilter.TODAY) today else state.selectedCalendarDate.ifBlank { today }
                val visible = scopedAppts.filter {
                    it.status != AppointmentStatus.CANCELLED && it.endTime.ifBlank { today } == activeDate
                }
                state.copy(
                    revenueText = String.format(Locale.US, "₱%.2f", gross),
                    tipsText = String.format(Locale.US, "+₱%.2f cash tips", tips),
                    completedCuts = visible.count { it.status == AppointmentStatus.PAID },
                    totalCuts = visible.size,
                    progressSubtitle = "${visible.count { it.status == AppointmentStatus.IN_CHAIR }} in chair • ${visible.count { it.status == AppointmentStatus.CONFIRMED }} left",
                    bookingCountsByDate = counts,
                    waitingInLounge = queue.waitingCount,
                    queueEntries = qEntries,
                    isClockedIn = clockedIn,
                    slots = mapTodaySlots(visible)
                )
            }
        }.launchIn(viewModelScope)
    }

    fun onDateSelected(filter: DateFilter) {
        val today = todayDateLabel()
        _uiState.update { state ->
            val targetDate = if (filter == DateFilter.TODAY) today else state.selectedCalendarDate.ifBlank { today }
            val scoped = filterForStaff(agendaRepository.appointments.value, staffFilterFlow.value)
            val visible = scoped.filter { it.status != AppointmentStatus.CANCELLED && it.endTime.ifBlank { today } == targetDate }
            state.copy(selectedDate = filter, selectedCalendarDate = targetDate, slots = mapTodaySlots(visible), statusMessage = null)
        }
    }

    fun onCalendarDateSelected(dateLabel: String) {
        val today = todayDateLabel()
        val scoped = filterForStaff(agendaRepository.appointments.value, staffFilterFlow.value)
        val visible = scoped.filter { it.status != AppointmentStatus.CANCELLED && it.endTime.ifBlank { today } == dateLabel }
        _uiState.update { it.copy(selectedCalendarDate = dateLabel, slots = mapTodaySlots(visible), statusMessage = null) }
    }

    fun onTabSelected(tab: AdminTab) = _uiState.update { it.copy(selectedTab = tab, statusMessage = null) }

    fun onOpenStationSettings() = _uiState.update { it.copy(showStationSettings = true, statusMessage = null) }
    fun onCloseStationSettings() = _uiState.update { it.copy(showStationSettings = false, statusMessage = null) }

    fun onToggleAutoNoShows() {
        val next = !_uiState.value.stationSettings.autoMarkNoShows
        viewModelScope.launch {
            (adminSettingsRepository?.updateAutoNoShow("barber-01", next) ?: Result.success(Unit))
                .onSuccess { _uiState.update { it.copy(stationSettings = it.stationSettings.copy(autoMarkNoShows = next)) } }
                .onFailure { _uiState.update { it.copy(statusMessage = "Could not update auto-no-show setting.") } }
        }
    }

    fun onToggleDailyStatement() {
        val next = !_uiState.value.stationSettings.dailyClosingStatement
        _uiState.update { it.copy(stationSettings = it.stationSettings.copy(dailyClosingStatement = next)) }
        viewModelScope.launch { adminSettingsRepository?.toggleDailyReport("barber-01", next) }
    }

    fun onToggleBiometricUnlock() {
        val next = !_uiState.value.stationSettings.biometricStationUnlock
        _uiState.update { it.copy(stationSettings = it.stationSettings.copy(biometricStationUnlock = next)) }
        viewModelScope.launch { adminSettingsRepository?.setBiometricUnlock(next) }
    }

    fun onOpenBufferSheet() = _uiState.update { it.copy(stationSettings = it.stationSettings.copy(showBufferSheet = true)) }
    fun onDismissBufferSheet() = _uiState.update { it.copy(stationSettings = it.stationSettings.copy(showBufferSheet = false)) }
    fun onSaveBuffer(mins: Int) {
        viewModelScope.launch {
            (adminSettingsRepository?.updateSanitizeBuffer("barber-01", mins) ?: Result.success(Unit))
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            stationSettings = it.stationSettings.copy(showBufferSheet = false, cleanBufferLabel = "$mins mins auto-blocked between appointments"),
                            statusMessage = "Clean buffer set to $mins mins."
                        )
                    }
                }
                .onFailure {
                    _uiState.update {
                        it.copy(stationSettings = it.stationSettings.copy(showBufferSheet = false), statusMessage = "Could not save buffer time.")
                    }
                }
        }
    }

    fun onOpenPinSheet() = _uiState.update { it.copy(stationSettings = it.stationSettings.copy(showPinSheet = true)) }
    fun onDismissPinSheet() = _uiState.update { it.copy(stationSettings = it.stationSettings.copy(showPinSheet = false)) }
    fun onSavePin(newPin: String) {
        viewModelScope.launch {
            val result = adminSettingsRepository?.updateAccessPin(newPin) ?: Result.success(Unit)
            result.onSuccess {
                _uiState.update { it.copy(stationSettings = it.stationSettings.copy(showPinSheet = false), statusMessage = "Terminal PIN updated.") }
            }.onFailure { err ->
                _uiState.update { it.copy(statusMessage = err.message ?: "Invalid PIN.") }
            }
        }
    }

    fun onOpenNfcSheet() = _uiState.update { it.copy(stationSettings = it.stationSettings.copy(showNfcSheet = true)) }
    fun onDismissNfcSheet() = _uiState.update { it.copy(stationSettings = it.stationSettings.copy(showNfcSheet = false)) }
    fun onPairNfcDevice(device: String) = _uiState.update {
        it.copy(stationSettings = it.stationSettings.copy(showNfcSheet = false, nfcTerminalLabel = "● Connected ($device)"), statusMessage = "Paired with $device.")
    }

    fun onRequestSignOutDialog() = _uiState.update { it.copy(stationSettings = it.stationSettings.copy(showSignOutDialog = true)) }
    fun onDismissSignOutDialog() = _uiState.update { it.copy(stationSettings = it.stationSettings.copy(showSignOutDialog = false)) }
    fun onEndStationShift() {
        if (!_uiState.value.isClockedIn) {
            _uiState.update { it.copy(statusMessage = "Already clocked out of this station.") }
            return
        }
        onToggleClockInOut()
    }
    fun onConfirmStationSignOut(onSignedOut: () -> Unit) = viewModelScope.launch {
        adminSettingsRepository?.signOutChair("01")
        _uiState.update { it.copy(showStationSettings = false, stationSettings = it.stationSettings.copy(showSignOutDialog = false)) }
        onSignedOut()
    }

    fun onStationSettingsAction(message: String) = _uiState.update { it.copy(statusMessage = message) }
    fun onOpenRoleManagement() = _uiState.update { it.copy(showRoleManagement = true, showStationSettings = false, showGallery = false) }
    fun onCloseRoleManagement() = _uiState.update { it.copy(showRoleManagement = false) }
    fun onOpenGallery() = _uiState.update { it.copy(showGallery = true, showStationSettings = false, showRoleManagement = false) }
    fun onCloseGallery() = _uiState.update { it.copy(showGallery = false) }

    fun onCompleteCutClick(slotId: String) {
        val target = _uiState.value.slots.filterIsInstance<TimelineSlot.InChair>().firstOrNull { it.id == slotId } ?: return
        _uiState.update { it.copy(checkoutSlot = target, statusMessage = null) }
    }

    fun onStartHaircutClick(slotId: String) {
        val appt = agendaRepository.appointments.value.firstOrNull { it.id == slotId } ?: return
        viewModelScope.launch {
            agendaRepository.startHaircut(slotId)
                .onSuccess {
                    shopRepository?.leaveWalkInQueue(appt.clientId.ifBlank { appt.clientName })
                    _uiState.update { it.copy(statusMessage = "Started haircut for ${appt.clientName}.") }
                }
                .onFailure { _uiState.update { it.copy(statusMessage = "Could not start haircut. Please try again.") } }
        }
    }

    fun onDismissCheckout() = _uiState.update { it.copy(checkoutSlot = null) }

    fun onConfirmPayment(slotId: String, tipAmount: Double, method: String) {
        val target = _uiState.value.slots.filterIsInstance<TimelineSlot.InChair>().firstOrNull { it.id == slotId } ?: return
        val clientKey = agendaRepository.appointments.value.firstOrNull { it.id == slotId }?.clientId?.ifBlank { target.clientName } ?: target.clientName
        val payMethod = PaymentMethod.CASH
        val activeBarberId = staffFilterFlow.value?.first?.ifBlank { null } ?: sessionStorage?.getSupabaseUid() ?: "barber-01"
        val doneTime = SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            agendaRepository.markPaid(slotId)
                .onSuccess {
                    shopRepository?.leaveWalkInQueue(clientKey)
                    financeRepository.logTransaction(activeBarberId, target.priceAmount, tipAmount, payMethod)
                    adminNotifier?.notify("Haircut Completed", "${target.clientName} • ₱${String.format(Locale.US, "%.2f", target.priceAmount + tipAmount)} ($method)")
                    _uiState.update { it.copy(checkoutSlot = null, statusMessage = "Completed at $doneTime ($method) for ${target.clientName}.") }
                }
                .onFailure {
                    _uiState.update { it.copy(checkoutSlot = null, statusMessage = "Could not complete checkout. Please try again.") }
                }
        }
    }

    fun onOpenQueueSheet() = _uiState.update { it.copy(showQueueSheet = true, statusMessage = null) }
    fun onDismissQueueSheet() = _uiState.update { it.copy(showQueueSheet = false) }

    fun onRemoveQueueEntry(entryId: String) {
        viewModelScope.launch {
            (shopRepository?.leaveWalkInQueue(entryId) ?: Result.success(Unit))
                .onSuccess { _uiState.update { it.copy(statusMessage = "Removed customer from walk-in queue.") } }
                .onFailure { _uiState.update { it.copy(statusMessage = "Could not update walk-in queue.") } }
        }
    }

    fun onSeatQueueEntry(entry: QueueWaitingEntry) {
        viewModelScope.launch {
            (shopRepository?.leaveWalkInQueue(entry.id) ?: Result.success(Unit))
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            showQueueSheet = false,
                            selectedTab = AdminTab.AGENDA,
                            showWalkInSheet = true,
                            walkInPrefillName = entry.customerName,
                            walkInPrefillCutStyle = entry.cutStyle,
                            statusMessage = null
                        )
                    }
                }
                .onFailure { _uiState.update { it.copy(statusMessage = "Could not seat customer from queue.") } }
        }
    }

    fun onToggleClockInOut() {
        val filter = staffFilterFlow.value
        val staffId = filter?.first?.ifBlank { null } ?: sessionStorage?.getSupabaseUid() ?: "admin-01"
        val currentAdminName = sessionStorage?.getSupabaseFullName()?.ifBlank { null } ?: "Admin"
        val staffName = filter?.second?.ifBlank { currentAdminName } ?: currentAdminName
        val roleLabel = if (filter != null || _uiState.value.stationSettings.availableAsBarber) "Barber" else "Manager"
        val now = SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            val result = shopRepository?.recordClockToggle(staffId, staffName, roleLabel, now) ?: return@launch
            result.onSuccess { clockedIn ->
                _uiState.update {
                    it.copy(
                        isClockedIn = clockedIn,
                        statusMessage = if (clockedIn) "Clocked in at $now." else "Clocked out at $now."
                    )
                }
            }.onFailure {
                _uiState.update { it.copy(statusMessage = "Could not update clock status. Please try again.") }
            }
        }
    }

    fun onToggleAvailableAsBarber() {
        val next = !_uiState.value.stationSettings.availableAsBarber
        val filter = staffFilterFlow.value
        val staffId = filter?.first?.ifBlank { null } ?: sessionStorage?.getSupabaseUid() ?: "admin-01"
        val currentAdminName = sessionStorage?.getSupabaseFullName()?.ifBlank { null } ?: "Admin"
        val staffName = filter?.second?.ifBlank { currentAdminName } ?: currentAdminName
        viewModelScope.launch {
            (shopRepository?.setStaffBarberMode(staffId, staffName, next) ?: Result.success(Unit))
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            stationSettings = it.stationSettings.copy(availableAsBarber = next),
                            statusMessage = if (next) "Available as barber when clocked in." else "Admin-only mode: hidden from barber list."
                        )
                    }
                }
                .onFailure {
                    _uiState.update { it.copy(statusMessage = "Could not update barber visibility. Please try again.") }
                }
        }
    }

    fun onCallClientClick(clientName: String) = _uiState.update { it.copy(statusMessage = "Calling $clientName...") }
    fun onUpdateAppointmentNote(slotId: String, note: String) {
        viewModelScope.launch {
            agendaRepository.updateAppointmentNote(slotId, note)
                .onFailure { _uiState.update { it.copy(statusMessage = "Could not save note. Please try again.") } }
        }
    }
    fun onAddWalkInClick(prefillName: String = "") = _uiState.update { it.copy(selectedTab = AdminTab.AGENDA, showWalkInSheet = true, walkInPrefillName = prefillName, walkInPrefillCutStyle = "", statusMessage = null) }
    fun onDismissWalkIn() = _uiState.update { it.copy(showWalkInSheet = false, walkInPrefillName = "", walkInPrefillCutStyle = "") }
    fun refreshAppointments(isUserInitiated: Boolean = false) {
        viewModelScope.launch {
            if (isUserInitiated) _uiState.update { it.copy(isRefreshing = true) }
            val previousById = agendaRepository.appointments.value.associateBy { it.id }
            agendaRepository.refreshAppointments()
            if (isUserInitiated) shopRepository?.refreshQueueState()
            if (previousById.isNotEmpty()) {
                val scoped = filterForStaff(agendaRepository.appointments.value, staffFilterFlow.value)
                scoped.forEach { appt ->
                    val prev = previousById[appt.id]
                    val datePart = appt.endTime.ifBlank { todayDateLabel() }
                    val whenLabel = "$datePart • ${formatTo12Hour(appt.startTime)}"
                    when {
                        prev == null && appt.status == AppointmentStatus.CONFIRMED -> {
                            adminNotifier?.notify("New Booking", "${appt.clientName} • ${appt.serviceTitle} ($whenLabel)")
                        }
                        prev != null && prev.status != AppointmentStatus.CANCELLED && appt.status == AppointmentStatus.CANCELLED -> {
                            adminNotifier?.notify("Booking Cancelled", "${appt.clientName} • ${appt.serviceTitle} ($whenLabel)")
                        }
                    }
                }
            }
            if (isUserInitiated) _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    fun onConfirmWalkIn(name: String, serviceSummary: String, time: String) {
        viewModelScope.launch {
            val activeBarberId = staffFilterFlow.value?.first?.ifBlank { "barber-01" } ?: "barber-01"
            val resolvedCut = serviceSummary.trim().ifBlank { "Barber Cut" }
            agendaRepository.addWalkIn(name, resolvedCut, 80.0, time, barberId = activeBarberId)
                .onSuccess {
                    val alreadyInClients = clientRepository?.clients?.value?.any { it.name.equals(name.trim(), ignoreCase = true) } ?: true
                    if (!alreadyInClients) {
                        clientRepository?.addClient(name, "", resolvedCut.substringBefore("•").trim())
                    }
                    _uiState.update { it.copy(showWalkInSheet = false, walkInPrefillName = "", walkInPrefillCutStyle = "", statusMessage = "Added $name at $time.") }
                }
                .onFailure {
                    _uiState.update { it.copy(showWalkInSheet = false, walkInPrefillName = "", walkInPrefillCutStyle = "", statusMessage = "Could not add walk-in. Please try again.") }
                }
        }
    }

    private fun mapTodaySlots(appts: List<Appointment>): List<TimelineSlot> =
        appts.map { a ->
            val displayTime = formatTo12Hour(a.startTime)
            val summary = "${a.serviceTitle} • ${String.format(Locale.US, "₱%.2f", a.priceAmount)}"
            when (a.status) {
                AppointmentStatus.PAID -> TimelineSlot.Paid(a.id, displayTime, a.clientName, summary, a.historySummary)
                AppointmentStatus.IN_CHAIR -> TimelineSlot.InChair(a.id, displayTime, a.clientName, summary, a.priceAmount, a.note, a.historySummary)
                AppointmentStatus.CANCELLED -> TimelineSlot.Paid(a.id, displayTime, "${a.clientName} (Cancelled)", "Customer Cancelled • $summary")
                AppointmentStatus.CONFIRMED, AppointmentStatus.NO_SHOW -> TimelineSlot.Confirmed(a.id, displayTime, a.clientName, summary)
            }
        }
}
