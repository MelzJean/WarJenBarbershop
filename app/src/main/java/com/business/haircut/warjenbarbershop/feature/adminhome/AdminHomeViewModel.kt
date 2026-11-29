package com.business.haircut.warjenbarbershop.feature.adminhome

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.business.haircut.warjenbarbershop.core.designsystem.HapticPulse
import com.business.haircut.warjenbarbershop.core.designsystem.HapticSignal
import com.business.haircut.warjenbarbershop.core.platform.AdminNotifier
import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.domain.model.Appointment
import com.business.haircut.warjenbarbershop.domain.model.AppointmentStatus
import com.business.haircut.warjenbarbershop.domain.model.LedgerTransaction
import com.business.haircut.warjenbarbershop.domain.model.LiveQueueState
import com.business.haircut.warjenbarbershop.domain.model.PaymentMethod
import com.business.haircut.warjenbarbershop.domain.model.QueueWaitingEntry
import com.business.haircut.warjenbarbershop.domain.repository.AdminSettingsRepository
import com.business.haircut.warjenbarbershop.domain.repository.AgendaRepository
import com.business.haircut.warjenbarbershop.domain.repository.ClientRepository
import com.business.haircut.warjenbarbershop.domain.repository.FinanceRepository
import com.business.haircut.warjenbarbershop.domain.repository.ShopRepository
import com.business.haircut.warjenbarbershop.domain.repository.UserRoleRepository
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
    private val sessionStorage: SessionStorage? = null,
    private val userRoleRepository: UserRoleRepository? = null
) : ViewModel() {

    private val staffFilterFlow = MutableStateFlow<Pair<String, String>?>(null)
    private val _uiState = MutableStateFlow(AdminHomeUiState(selectedCalendarDate = todayDateLabel()))
    val uiState: StateFlow<AdminHomeUiState> = _uiState.asStateFlow()
    private val station = AdminStationHelper(shopRepository, adminSettingsRepository, sessionStorage, _uiState) { staffFilterFlow.value }
    private val notifierTracker = AdminNotificationTracker(adminNotifier)

    fun setStaffFilter(barberId: String?, barberName: String? = null) {
        staffFilterFlow.value = if (barberId.isNullOrBlank() && barberName.isNullOrBlank()) null else (barberId.orEmpty() to barberName.orEmpty())
        notifierTracker.reset()
    }

    init {
        val queueFlow = shopRepository?.queueState ?: MutableStateFlow(LiveQueueState(isOpen = false, waitingCount = 0))
        val clockFlow = shopRepository?.clockLogs ?: MutableStateFlow(emptyList())
        val queueEntriesFlow = shopRepository?.queueEntries ?: MutableStateFlow(emptyList())
        val feeFlow = shopRepository?.baseCutFee ?: MutableStateFlow(80.0)
        combine(
            combine(agendaRepository.appointments, financeRepository.transactions, queueFlow, staffFilterFlow, feeFlow) { a, t, q, s, f -> listOf(a, t, q, s, f) },
            clockFlow,
            queueEntriesFlow
        ) { packed, clockLogs, qEntries ->
            @Suppress("UNCHECKED_CAST") val appts = packed[0] as List<Appointment>
            @Suppress("UNCHECKED_CAST") val txs = packed[1] as List<LedgerTransaction>
            val queue = packed[2] as LiveQueueState
            @Suppress("UNCHECKED_CAST") val staffFilter = packed[3] as Pair<String, String>?
            val baseCutFee = packed[4] as Double

            val scopedAppts = filterAppointmentsForStaff(appts, staffFilter)
            val activeStaffId = staffFilter?.first?.ifBlank { null } ?: sessionStorage?.getSupabaseUid().orEmpty()
            val activeStaffName = staffFilter?.second?.ifBlank { null } ?: sessionStorage?.getSupabaseFullName().orEmpty()
            val matchingLog = clockLogs.lastOrNull { (activeStaffId.isNotBlank() && it.staffId.equals(activeStaffId, ignoreCase = true)) || (activeStaffName.isNotBlank() && it.staffName.equals(activeStaffName, ignoreCase = true)) }
            val clockedIn = matchingLog?.isClockedIn == true
            val today = todayDateLabel()
            val counts = scopedAppts.filter { it.status != AppointmentStatus.CANCELLED }.groupingBy { it.endTime.ifBlank { today } }.eachCount()
            _uiState.update { state ->
                val activeDate = if (state.selectedDate == DateFilter.TODAY) today else state.selectedCalendarDate.ifBlank { today }
                val visible = visibleForDate(scopedAppts, activeDate, today)
                val feeText = String.format(Locale.US, "₱%.2f", baseCutFee)
                val syncedSettings = (matchingLog?.let { state.stationSettings.copy(availableAsBarber = !it.roleLabel.equals("Manager", ignoreCase = true)) } ?: state.stationSettings).copy(baseCutFeeText = feeText)
                state.copy(
                    revenueText = String.format(Locale.US, "₱%.2f", txs.sumOf { it.grossAmount }),
                    tipsText = String.format(Locale.US, "+₱%.2f cash tips", txs.sumOf { it.tipAmount }),
                    completedCuts = visible.count { it.status == AppointmentStatus.PAID }, totalCuts = visible.size,
                    progressSubtitle = "${visible.count { it.status == AppointmentStatus.IN_CHAIR }} in chair • ${visible.count { it.status == AppointmentStatus.CONFIRMED }} left",
                    bookingCountsByDate = counts, waitingInLounge = queue.waitingCount, queueEntries = qEntries, isClockedIn = clockedIn,
                    stationSettings = syncedSettings, slots = mapTodayTimelineSlots(visible)
                )
            }
        }.launchIn(viewModelScope)
    }

    private fun visibleForDate(appts: List<Appointment>, dateLabel: String, today: String) = appts.filter { it.status != AppointmentStatus.CANCELLED && it.endTime.ifBlank { today } == dateLabel }

    fun onDateSelected(filter: DateFilter) {
        val today = todayDateLabel()
        _uiState.update { state ->
            val targetDate = if (filter == DateFilter.TODAY) today else state.selectedCalendarDate.ifBlank { today }
            val visible = visibleForDate(filterAppointmentsForStaff(agendaRepository.appointments.value, staffFilterFlow.value), targetDate, today)
            state.copy(selectedDate = filter, selectedCalendarDate = targetDate, slots = mapTodayTimelineSlots(visible), statusMessage = null)
        }
    }

    fun onCalendarDateSelected(dateLabel: String) = _uiState.update {
        val visible = visibleForDate(filterAppointmentsForStaff(agendaRepository.appointments.value, staffFilterFlow.value), dateLabel, todayDateLabel())
        it.copy(selectedCalendarDate = dateLabel, slots = mapTodayTimelineSlots(visible), statusMessage = null)
    }

    fun onTabSelected(tab: AdminTab) = _uiState.update { it.copy(selectedTab = tab, statusMessage = null) }
    fun onOpenStationSettings() = _uiState.update { it.copy(showStationSettings = true, statusMessage = null) }
    fun onCloseStationSettings() = _uiState.update { it.copy(showStationSettings = false, statusMessage = null) }
    fun onToggleAutoNoShows() = viewModelScope.launch { station.toggleAutoNoShows() }
    fun onToggleDailyStatement() = viewModelScope.launch { station.toggleDailyStatement() }
    fun onToggleBiometricUnlock() = viewModelScope.launch { station.toggleBiometricUnlock() }
    fun onOpenBufferSheet() = _uiState.update { it.copy(stationSettings = it.stationSettings.copy(showBufferSheet = true)) }
    fun onDismissBufferSheet() = _uiState.update { it.copy(stationSettings = it.stationSettings.copy(showBufferSheet = false)) }
    fun onSaveBuffer(mins: Int) = viewModelScope.launch { station.saveBuffer(mins) }
    fun onOpenPinSheet() = _uiState.update { it.copy(stationSettings = it.stationSettings.copy(showPinSheet = true)) }
    fun onDismissPinSheet() = _uiState.update { it.copy(stationSettings = it.stationSettings.copy(showPinSheet = false)) }
    fun onSavePin(newPin: String) = viewModelScope.launch { station.savePin(newPin) }
    fun onOpenNfcSheet() = _uiState.update { it.copy(stationSettings = it.stationSettings.copy(showNfcSheet = true)) }
    fun onDismissNfcSheet() = _uiState.update { it.copy(stationSettings = it.stationSettings.copy(showNfcSheet = false)) }
    fun onPairNfcDevice(device: String) = _uiState.update { it.copy(stationSettings = it.stationSettings.copy(showNfcSheet = false, nfcTerminalLabel = "● Connected ($device)"), statusMessage = "Paired with $device.") }
    fun onOpenCutFeeSheet() = _uiState.update { it.copy(stationSettings = it.stationSettings.copy(showCutFeeSheet = true)) }
    fun onDismissCutFeeSheet() = _uiState.update { it.copy(stationSettings = it.stationSettings.copy(showCutFeeSheet = false)) }
    fun onSaveCutFee(rawFee: String) = viewModelScope.launch { station.saveCutFee(rawFee) }
    fun onRequestSignOutDialog() = _uiState.update { it.copy(stationSettings = it.stationSettings.copy(showSignOutDialog = true)) }
    fun onDismissSignOutDialog() = _uiState.update { it.copy(stationSettings = it.stationSettings.copy(showSignOutDialog = false)) }
    fun onEndStationShift() = if (!_uiState.value.isClockedIn) _uiState.update { it.copy(statusMessage = "Already clocked out of this station.") } else { onToggleClockInOut(); Unit }
    fun onConfirmStationSignOut(onSignedOut: () -> Unit) = viewModelScope.launch {
        adminSettingsRepository?.signOutChair("01")
        _uiState.update { it.copy(showStationSettings = false, stationSettings = it.stationSettings.copy(showSignOutDialog = false), hapticPulse = HapticPulse(HapticSignal.LIGHT)) }
        onSignedOut()
    }
    fun onStationSettingsAction(message: String) = _uiState.update { it.copy(statusMessage = message) }
    fun onOpenRoleManagement() = _uiState.update { it.copy(showRoleManagement = true, showStationSettings = false, showGallery = false) }
    fun onCloseRoleManagement() = _uiState.update { it.copy(showRoleManagement = false) }
    fun onOpenGallery() = _uiState.update { it.copy(showGallery = true, showStationSettings = false, showRoleManagement = false) }
    fun onCloseGallery() = _uiState.update { it.copy(showGallery = false) }
    fun onCompleteCutClick(slotId: String) = _uiState.value.slots.filterIsInstance<TimelineSlot.InChair>().firstOrNull { it.id == slotId }?.let { t -> _uiState.update { it.copy(checkoutSlot = t, statusMessage = null) } }
    fun onStartHaircutClick(slotId: String) = viewModelScope.launch {
        val appt = agendaRepository.appointments.value.firstOrNull { it.id == slotId } ?: return@launch
        agendaRepository.startHaircut(slotId).onSuccess {
            shopRepository?.leaveWalkInQueue(appt.clientId.ifBlank { appt.clientName })
            _uiState.update { it.copy(statusMessage = "Started haircut for ${appt.clientName}.", hapticPulse = HapticPulse(HapticSignal.LIGHT)) }
        }.onFailure { _uiState.update { it.copy(statusMessage = "Could not start haircut. Please try again.", hapticPulse = HapticPulse(HapticSignal.WARNING)) } }
    }
    fun onDismissCheckout() = _uiState.update { it.copy(checkoutSlot = null) }
    fun onConfirmPayment(slotId: String, tipAmount: Double, method: String) = viewModelScope.launch {
        val target = _uiState.value.slots.filterIsInstance<TimelineSlot.InChair>().firstOrNull { it.id == slotId } ?: return@launch
        val appt = agendaRepository.appointments.value.firstOrNull { it.id == slotId }
        val barberId = staffFilterFlow.value?.first?.ifBlank { null } ?: appt?.barberId?.ifBlank { null } ?: sessionStorage?.getSupabaseUid().orEmpty()
        val doneTime = SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(Date())
        agendaRepository.markPaid(slotId).onSuccess {
            shopRepository?.leaveWalkInQueue(appt?.clientId?.ifBlank { target.clientName } ?: target.clientName)
            if (barberId.isNotBlank()) financeRepository.logTransaction(barberId, target.priceAmount, tipAmount, PaymentMethod.CASH)
            adminNotifier?.notify("Haircut Completed", "${target.clientName} • ₱${String.format(Locale.US, "%.2f", target.priceAmount + tipAmount)} ($method)")
            _uiState.update { it.copy(checkoutSlot = null, statusMessage = "Completed at $doneTime ($method) for ${target.clientName}.", hapticPulse = HapticPulse(HapticSignal.LIGHT)) }
        }.onFailure { _uiState.update { it.copy(checkoutSlot = null, statusMessage = "Could not complete checkout. Please try again.", hapticPulse = HapticPulse(HapticSignal.WARNING)) } }
    }
    fun onOpenQueueSheet() = _uiState.update { it.copy(showQueueSheet = true, statusMessage = null) }
    fun onDismissQueueSheet() = _uiState.update { it.copy(showQueueSheet = false) }
    fun onRemoveQueueEntry(entryId: String) = viewModelScope.launch {
        (shopRepository?.leaveWalkInQueue(entryId) ?: Result.success(Unit))
            .onSuccess { _uiState.update { it.copy(statusMessage = "Removed customer from walk-in queue.", hapticPulse = HapticPulse(HapticSignal.LIGHT)) } }
            .onFailure { _uiState.update { it.copy(statusMessage = "Could not update walk-in queue.", hapticPulse = HapticPulse(HapticSignal.WARNING)) } }
    }
    fun onSeatQueueEntry(entry: QueueWaitingEntry) = viewModelScope.launch {
        (shopRepository?.leaveWalkInQueue(entry.id) ?: Result.success(Unit)).onSuccess {
            _uiState.update { it.copy(showQueueSheet = false, selectedTab = AdminTab.AGENDA, showWalkInSheet = true, walkInPrefillName = entry.customerName, walkInPrefillCutStyle = entry.cutStyle, walkInPrefillClientId = entry.userId, statusMessage = null, hapticPulse = HapticPulse(HapticSignal.LIGHT)) }
        }.onFailure { _uiState.update { it.copy(statusMessage = "Could not seat customer from queue.", hapticPulse = HapticPulse(HapticSignal.WARNING)) } }
    }
    fun onToggleClockInOut() = viewModelScope.launch { station.toggleClockInOut() }
    fun onToggleAvailableAsBarber() = viewModelScope.launch { station.toggleAvailableAsBarber() }
    fun onCallClientClick(clientName: String) = _uiState.update { it.copy(statusMessage = "Calling $clientName...") }
    fun onUpdateAppointmentNote(slotId: String, note: String) = viewModelScope.launch {
        agendaRepository.updateAppointmentNote(slotId, note).onFailure { _uiState.update { it.copy(statusMessage = "Could not save note. Please try again.", hapticPulse = HapticPulse(HapticSignal.WARNING)) } }
    }
    fun onAddWalkInClick(prefillName: String = "") = _uiState.update { it.copy(selectedTab = AdminTab.AGENDA, showWalkInSheet = true, walkInPrefillName = prefillName, walkInPrefillCutStyle = "", walkInPrefillClientId = "", statusMessage = null) }
    fun onDismissWalkIn() = _uiState.update { it.copy(showWalkInSheet = false, walkInPrefillName = "", walkInPrefillCutStyle = "", walkInPrefillClientId = "") }
    fun refreshAppointments(isUserInitiated: Boolean = false) = viewModelScope.launch {
        if (isUserInitiated) _uiState.update { it.copy(isRefreshing = true) }
        agendaRepository.refreshAppointments()
        notifierTracker.onAppointmentsRefreshed(filterAppointmentsForStaff(agendaRepository.appointments.value, staffFilterFlow.value), staffFilterFlow.value != null, userRoleRepository?.directory?.value.orEmpty(), sessionStorage?.getSupabaseUid().orEmpty(), sessionStorage?.getSupabaseFullName().orEmpty())
        if (isUserInitiated) _uiState.update { it.copy(isRefreshing = false) }
    }
    suspend fun refreshQueueState() { shopRepository?.let { it.refreshQueueState(); notifierTracker.onQueueRefreshed(it.queueEntries.value) } }
    fun onConfirmWalkIn(name: String, serviceSummary: String, time: String) = viewModelScope.launch {
        val activeBarberId = staffFilterFlow.value?.first?.ifBlank { null } ?: sessionStorage?.getSupabaseUid().orEmpty()
        val resolvedCut = serviceSummary.trim().ifBlank { "Barber Cut" }
        val fee = shopRepository?.baseCutFee?.value ?: 80.0
        agendaRepository.addWalkIn(name, resolvedCut, fee, time, barberId = activeBarberId, clientId = _uiState.value.walkInPrefillClientId.trim()).onSuccess {
            if (clientRepository?.clients?.value?.any { it.name.equals(name.trim(), ignoreCase = true) } == false) clientRepository.addClient(name, "", resolvedCut.substringBefore("•").trim())
            _uiState.update { it.copy(showWalkInSheet = false, walkInPrefillName = "", walkInPrefillCutStyle = "", walkInPrefillClientId = "", statusMessage = "Added $name at $time.", hapticPulse = HapticPulse(HapticSignal.LIGHT)) }
        }.onFailure { _uiState.update { it.copy(showWalkInSheet = false, walkInPrefillName = "", walkInPrefillCutStyle = "", walkInPrefillClientId = "", statusMessage = "Could not add walk-in. Please try again.", hapticPulse = HapticPulse(HapticSignal.WARNING)) } }
    }
}
