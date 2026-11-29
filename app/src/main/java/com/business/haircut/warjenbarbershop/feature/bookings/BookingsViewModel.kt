package com.business.haircut.warjenbarbershop.feature.bookings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.business.haircut.warjenbarbershop.core.designsystem.HapticPulse
import com.business.haircut.warjenbarbershop.core.designsystem.HapticSignal
import com.business.haircut.warjenbarbershop.core.platform.AdminNotifier
import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.domain.model.AppointmentStatus
import com.business.haircut.warjenbarbershop.domain.model.PaymentMethod
import com.business.haircut.warjenbarbershop.domain.repository.AgendaRepository
import com.business.haircut.warjenbarbershop.domain.repository.ClientRepository
import com.business.haircut.warjenbarbershop.domain.repository.EmailEngineService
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
import java.util.Locale

class BookingsViewModel(
    private val agendaRepository: AgendaRepository,
    private val financeRepository: FinanceRepository,
    private val emailEngineService: EmailEngineService,
    private val adminNotifier: AdminNotifier? = null,
    private val clientRepository: ClientRepository? = null,
    private val userRoleRepository: UserRoleRepository? = null,
    private val sessionStorage: SessionStorage? = null,
    private val shopRepository: ShopRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookingsUiState())
    val uiState: StateFlow<BookingsUiState> = _uiState.asStateFlow()

    init {
        val directoryFlow = userRoleRepository?.directory ?: MutableStateFlow(emptyList())
        combine(agendaRepository.appointments, directoryFlow) { appts, directory ->
            val uid = sessionStorage?.getSupabaseUid().orEmpty()
            val ownedAppts = if (uid.isNotBlank()) appts.filter { it.clientId == uid } else emptyList()
            val active = ownedAppts.lastOrNull {
                it.status == AppointmentStatus.CONFIRMED || it.status == AppointmentStatus.IN_CHAIR
            }
            val pastList = ownedAppts.filter { it.status == AppointmentStatus.PAID }
                .reversed().map { mapPastBookingItem(it, directory) }
            _uiState.update { state ->
                val mappedUpcoming = active?.let { a -> mapUpcomingBookingItem(a, state.upcoming?.takeIf { it.id == a.id }, directory) }
                state.copy(upcoming = mappedUpcoming, pastBookings = pastList)
            }
            checkTwoHourRatingReminders(ownedAppts, directory, sessionStorage, adminNotifier)
        }.launchIn(viewModelScope)
    }

    fun checkPendingRatingReminders() = viewModelScope.launch {
        val uid = sessionStorage?.getSupabaseUid().orEmpty()
        if (uid.isBlank()) return@launch
        val ownedAppts = agendaRepository.appointments.value.filter { it.clientId == uid }
        checkTwoHourRatingReminders(ownedAppts, userRoleRepository?.directory?.value.orEmpty(), sessionStorage, adminNotifier)
    }

    fun onSegmentSelected(segment: BookingSegment) = _uiState.update { it.copy(selectedSegment = segment, statusMessage = null) }

    fun openBookingFlow(initialService: String = "", initialBarber: String = "") {
        val directory = userRoleRepository?.directory?.value.orEmpty()
        val takenByBarber = buildTakenTimesByBarber(agendaRepository.appointments.value, directory)
        _uiState.update {
            it.copy(
                bookingDraft = BookingDraft(
                    initialService = initialService,
                    initialBarber = initialBarber,
                    takenTimesByBarber = takenByBarber
                ),
                statusMessage = null
            )
        }
    }

    fun dismissBookingFlow() = _uiState.update { it.copy(bookingDraft = null) }

    fun authorizeBookingPayment(service: String, barber: String, slot: String, barberId: String = "") {
        val resolvedBarberId = barberId.trim().ifBlank {
            resolveBookingBarberId(barber, userRoleRepository?.directory?.value.orEmpty())
        }
        if (resolvedBarberId.isBlank()) {
            _uiState.update {
                it.copy(bookingDraft = null, statusMessage = "No barber is available right now. Please try again later.", hapticPulse = HapticPulse(HapticSignal.WARNING))
            }
            return
        }
        val initials = barber.split(" ").mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("")
        val parsedPrice = service.substringAfter("₱", "").ifBlank { service.substringAfter("$", "") }.toDoubleOrNull()
        val resolvedPrice = parsedPrice?.takeIf { it > 0.0 } ?: shopRepository?.baseCutFee?.value ?: 80.0
        val isNow = slot.startsWith("Now", ignoreCase = true)
        val shortTime = if (isNow) "Now" else slot.substringAfter("•", slot).trim()
        val scheduledDate = if (isNow) "" else slot.substringBefore("•", "").trim()
        val updated = UpcomingBooking(
            id = "appt-${System.currentTimeMillis()}", countdownLabel = "CONFIRMED", dateTimeText = slot, serviceSummary = service,
            barberInitials = initials.ifBlank { "WJ" }, barberName = barber, barberRole = "Barber",
            shopName = "📍 WarJen Barbershop", shopAddress = "Get Directions →"
        )
        val cleanTitle = service.substringBefore("•").trim()
        val priceText = String.format(Locale.US, "₱%.2f", resolvedPrice)
        val customerName = sessionStorage?.getSupabaseFullName()?.ifBlank { null } ?: "Customer"
        val customerUid = sessionStorage?.getSupabaseUid().orEmpty()
        viewModelScope.launch {
            agendaRepository.addWalkIn(customerName, cleanTitle, resolvedPrice, shortTime, scheduledDate, resolvedBarberId, customerUid)
                .onSuccess { savedId ->
                    val savedBooking = updated.copy(id = savedId)
                    if (customerUid.isNotBlank()) clientRepository?.ensureClientProfile(customerUid, customerName)
                    else if (clientRepository?.clients?.value?.none { it.name.equals(customerName, ignoreCase = true) } == true) {
                        clientRepository.addClient(customerName, "", cleanTitle)
                    }
                    if (resolvedBarberId.isNotBlank()) financeRepository.logTransaction(resolvedBarberId, resolvedPrice, 0.0, PaymentMethod.CASH)
                    val notifDate = scheduledDate.ifBlank { "Today" }
                    val notifTime = if (isNow) "Now" else shortTime
                    adminNotifier?.notify("New Booking", "$customerName booked a $cleanTitle on $notifDate at $notifTime")
                    emailEngineService.sendBookingConfirmation("", customerName, cleanTitle, barber, slot, priceText)
                    _uiState.update {
                        it.copy(upcoming = savedBooking, bookingDraft = null, confirmedBooking = savedBooking, selectedSegment = BookingSegment.UPCOMING, statusMessage = null, hapticPulse = HapticPulse(HapticSignal.LIGHT))
                    }
                }
                .onFailure { _uiState.update { it.copy(bookingDraft = null, statusMessage = "Could not save your booking. Please try again.", hapticPulse = HapticPulse(HapticSignal.WARNING)) } }
        }
    }

    fun dismissConfirmedBooking() = _uiState.update { it.copy(confirmedBooking = null) }
    fun onRescheduleClick() = _uiState.update { it.copy(showRescheduleSheet = true, statusMessage = null) }
    fun onDismissReschedule() = _uiState.update { it.copy(showRescheduleSheet = false) }

    fun onConfirmReschedule(newSlot: String) {
        val current = _uiState.value.upcoming ?: return
        val shortTime = newSlot.substringAfter("•", newSlot).trim()
        val targetId = resolveAppointmentId(current)
        viewModelScope.launch {
            agendaRepository.rescheduleAppointment(targetId, shortTime)
                .onSuccess {
                    emailEngineService.sendCancellationOrReschedule("", current.serviceSummary, newSlot)
                    _uiState.update {
                        it.copy(upcoming = current.copy(id = targetId, dateTimeText = newSlot, countdownLabel = "RESCHEDULED"), showRescheduleSheet = false, statusMessage = "Appointment rescheduled to $newSlot.", hapticPulse = HapticPulse(HapticSignal.LIGHT))
                    }
                }
                .onFailure { _uiState.update { it.copy(showRescheduleSheet = false, statusMessage = "Could not reschedule your appointment. Please try again.", hapticPulse = HapticPulse(HapticSignal.WARNING)) } }
        }
    }

    fun onCancelBookingClick() {
        val current = _uiState.value.upcoming ?: return
        val targetId = resolveAppointmentId(current)
        viewModelScope.launch {
            agendaRepository.cancelAppointment(targetId)
                .onSuccess {
                    agendaRepository.refreshAppointments()
                    emailEngineService.sendCancellationOrReschedule("", current.serviceSummary, "CANCELLED")
                    _uiState.update { it.copy(upcoming = null, showRescheduleSheet = false, statusMessage = "Booking cancelled.", hapticPulse = HapticPulse(HapticSignal.LIGHT)) }
                }
                .onFailure { _uiState.update { it.copy(showRescheduleSheet = false, statusMessage = "Could not cancel your booking. Please try again.", hapticPulse = HapticPulse(HapticSignal.WARNING)) } }
        }
    }

    private fun resolveAppointmentId(booking: UpcomingBooking): String {
        val uid = sessionStorage?.getSupabaseUid().orEmpty()
        val appts = agendaRepository.appointments.value.let { all -> if (uid.isNotBlank()) all.filter { it.clientId == uid } else all }
        appts.firstOrNull { it.id == booking.id }?.let { return it.id }
        val serviceTitle = booking.serviceSummary.substringBefore("•").trim()
        return appts.lastOrNull { it.status != AppointmentStatus.CANCELLED && it.serviceTitle.equals(serviceTitle, ignoreCase = true) }?.id ?: booking.id
    }

    fun onRebookClick(item: PastBookingItem) = openBookingFlow(initialService = item.serviceTitle)
    fun onRateBarberClick(item: PastBookingItem) {
        if (item.ratingStars != null) return
        _uiState.update { it.copy(ratingTarget = item, statusMessage = null) }
    }
    fun onRateUpcomingClick(booking: UpcomingBooking) {
        val existing = agendaRepository.appointments.value.firstOrNull { it.id == booking.id }
        if (existing?.ratingStars != null) return
        val item = PastBookingItem(booking.id, booking.dateTimeText, booking.serviceSummary.substringBefore("•").trim(), booking.barberName, booking.barberNote, "Book Again")
        _uiState.update { it.copy(ratingTarget = item, statusMessage = null) }
    }
    fun onDismissRating() = _uiState.update { it.copy(ratingTarget = null) }
    fun onSubmitRating(appointmentId: String, stars: Int) = viewModelScope.launch {
        val existing = agendaRepository.appointments.value.firstOrNull { it.id == appointmentId }
        if (existing?.ratingStars != null) {
            _uiState.update { it.copy(ratingTarget = null, statusMessage = "This cut has already been rated.", hapticPulse = HapticPulse(HapticSignal.WARNING)) }
            return@launch
        }
        agendaRepository.rateAppointment(appointmentId, stars)
            .onSuccess { _uiState.update { it.copy(ratingTarget = null, statusMessage = "Rated $stars/5 stars. Thank you!", hapticPulse = HapticPulse(HapticSignal.LIGHT)) } }
            .onFailure { _uiState.update { it.copy(ratingTarget = null, statusMessage = "Could not save rating. Please try again.", hapticPulse = HapticPulse(HapticSignal.WARNING)) } }
    }
    fun setStatusMessage(message: String) = _uiState.update { it.copy(statusMessage = message) }
}
