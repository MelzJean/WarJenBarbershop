package com.business.haircut.warjenbarbershop.feature.bookings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.business.haircut.warjenbarbershop.core.platform.AdminNotifier
import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.domain.model.AppointmentStatus
import com.business.haircut.warjenbarbershop.domain.model.PaymentMethod
import com.business.haircut.warjenbarbershop.domain.model.UserDirectoryEntry
import com.business.haircut.warjenbarbershop.domain.model.UserRole
import com.business.haircut.warjenbarbershop.domain.model.formatTo12Hour
import com.business.haircut.warjenbarbershop.domain.repository.AgendaRepository
import com.business.haircut.warjenbarbershop.domain.repository.ClientRepository
import com.business.haircut.warjenbarbershop.domain.repository.EmailEngineService
import com.business.haircut.warjenbarbershop.domain.repository.FinanceRepository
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
    private val sessionStorage: SessionStorage? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookingsUiState())
    val uiState: StateFlow<BookingsUiState> = _uiState.asStateFlow()

    init {
        val directoryFlow = userRoleRepository?.directory ?: MutableStateFlow(emptyList())
        combine(agendaRepository.appointments, directoryFlow) { appts, directory ->
            val uid = sessionStorage?.getSupabaseUid().orEmpty()
            val ownedAppts = if (uid.isNotBlank()) appts.filter { it.clientId == uid } else emptyList()
            val active = ownedAppts.lastOrNull {
                it.status == AppointmentStatus.CONFIRMED ||
                    it.status == AppointmentStatus.IN_CHAIR ||
                    (it.status == AppointmentStatus.PAID && it.ratingStars == null)
            }
            val pastList = ownedAppts.filter { it.status == AppointmentStatus.PAID && it.ratingStars != null }.reversed().map { a ->
                val barberName = resolveBarberName(a.barberId, directory)
                PastBookingItem(
                    id = a.id,
                    completedLabel = "HAIRCUT COMPLETED • ${a.endTime.ifBlank { "Today" }} • ${formatTo12Hour(a.startTime)}",
                    serviceTitle = a.serviceTitle,
                    barberAndPaid = "Barber: $barberName • ${String.format(Locale.US, "₱%.2f", a.priceAmount)}",
                    formulaLogged = "Barber note: ${a.note.ifBlank { "No barber note logged" }}",
                    rebookLabel = "Book Again",
                    ratingStars = a.ratingStars
                )
            }
            _uiState.update { state ->
                val mappedUpcoming = active?.let { a ->
                    val existing = state.upcoming?.takeIf { it.id == a.id }
                    val resolvedBarber = resolveBarberName(a.barberId, directory)
                    val initials = resolvedBarber.split(" ")
                        .filter { it.isNotBlank() }
                        .take(2)
                        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                        .joinToString("")
                        .ifBlank { "WJ" }
                    val isCompleted = a.status == AppointmentStatus.PAID
                    UpcomingBooking(
                        id = a.id,
                        countdownLabel = when (a.status) {
                            AppointmentStatus.PAID -> "HAIRCUT COMPLETED"
                            AppointmentStatus.IN_CHAIR -> "IN CHAIR"
                            else -> "CONFIRMED"
                        },
                        dateTimeText = "${a.endTime} • ${formatTo12Hour(a.startTime)}".trim(' ', '•'),
                        serviceSummary = "${a.serviceTitle} • ${String.format(Locale.US, "₱%.2f", a.priceAmount)}",
                        barberInitials = existing?.barberInitials ?: initials,
                        barberName = existing?.barberName ?: resolvedBarber,
                        barberRole = "Barber",
                        shopName = "📍 WarJen Barbershop",
                        shopAddress = "Get Directions →",
                        isCompletedAwaitingRating = isCompleted,
                        barberNote = a.note
                    )
                }
                state.copy(
                    upcoming = mappedUpcoming,
                    pastBookings = pastList
                )
            }
        }.launchIn(viewModelScope)
    }

    private fun resolveBarberName(barberId: String, directory: List<UserDirectoryEntry>): String {
        val matched = directory.firstOrNull {
            it.id == barberId ||
                it.fullName.equals(barberId, ignoreCase = true) ||
                (it.role == UserRole.ADMIN && barberId == "barber-01")
        }
        return when {
            matched != null -> matched.fullName.ifBlank { matched.email.substringBefore("@") }
            barberId.isNotBlank() && barberId != "barber-01" -> barberId
            else -> "WarJen Barber"
        }
    }

    private fun resolveBarberId(barberName: String, directory: List<UserDirectoryEntry>): String {
        val trimmed = barberName.trim()
        val staff = directory.filter { it.role != UserRole.CUSTOMER }
        return staff.firstOrNull {
            it.id == trimmed || it.fullName.equals(trimmed, ignoreCase = true) || it.email.equals(trimmed, ignoreCase = true)
        }?.id
            ?: staff.firstOrNull { it.role == UserRole.BARBER }?.id
            ?: staff.firstOrNull()?.id
            ?: trimmed
    }

    fun onSegmentSelected(segment: BookingSegment) {
        _uiState.update { it.copy(selectedSegment = segment, statusMessage = null) }
    }

    fun openBookingFlow(initialService: String = "", initialBarber: String = "") {
        val taken = agendaRepository.appointments.value
            .filter { it.status == AppointmentStatus.CONFIRMED || it.status == AppointmentStatus.IN_CHAIR }
            .map { it.startTime }
        _uiState.update {
            it.copy(bookingDraft = BookingDraft(initialService, initialBarber, taken), statusMessage = null)
        }
    }

    fun dismissBookingFlow() = _uiState.update { it.copy(bookingDraft = null) }

    fun authorizeBookingPayment(service: String, barber: String, slot: String, barberId: String = "") {
        val initials = barber.split(" ").mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("")
        val parsedPrice = service.substringAfter("₱", "").ifBlank { service.substringAfter("$", "0.00") }.toDoubleOrNull() ?: 0.0
        val isNow = slot.startsWith("Now", ignoreCase = true)
        val shortTime = if (isNow) "Now" else slot.substringAfter("•", slot).trim()
        val scheduledDate = if (isNow) "" else slot.substringBefore("•", "").trim()
        val directory = userRoleRepository?.directory?.value.orEmpty()
        val resolvedBarberId = barberId.trim().ifBlank { resolveBarberId(barber, directory) }
        val updated = UpcomingBooking(
            id = "appt-${System.currentTimeMillis()}",
            countdownLabel = "CONFIRMED",
            dateTimeText = slot,
            serviceSummary = service,
            barberInitials = initials.ifBlank { "WJ" },
            barberName = barber,
            barberRole = "Barber",
            shopName = "📍 WarJen Barbershop",
            shopAddress = "Get Directions →"
        )
        val cleanTitle = service.substringBefore("•").trim()
        val priceText = if (parsedPrice > 0.0) String.format(Locale.US, "₱%.2f", parsedPrice) else "Pay at shop"
        val customerName = sessionStorage?.getSupabaseFullName()?.ifBlank { null } ?: "Customer"
        val customerUid = sessionStorage?.getSupabaseUid().orEmpty()
        viewModelScope.launch {
            val saveResult = agendaRepository.addWalkIn(customerName, cleanTitle, parsedPrice, shortTime, scheduledDate, resolvedBarberId, customerUid)
            saveResult.onSuccess { savedId ->
                val savedBooking = updated.copy(id = savedId)
                if (customerUid.isNotBlank()) {
                    clientRepository?.ensureClientProfile(customerUid, customerName)
                } else {
                    val alreadyInClients = clientRepository?.clients?.value?.any { it.name.equals(customerName, ignoreCase = true) } ?: true
                    if (!alreadyInClients) {
                        clientRepository?.addClient(customerName, "", cleanTitle)
                    }
                }
                if (resolvedBarberId.isNotBlank()) {
                    financeRepository.logTransaction(resolvedBarberId, parsedPrice, 0.0, PaymentMethod.CASH)
                }
                adminNotifier?.notify("New Booking Confirmed", "$cleanTitle with $barber ($slot)")
                emailEngineService.sendBookingConfirmation(
                    clientEmail = "",
                    clientName = customerName,
                    serviceTitle = cleanTitle,
                    barberName = barber,
                    appointmentTime = slot,
                    price = priceText
                )
                _uiState.update {
                    it.copy(
                        upcoming = savedBooking,
                        bookingDraft = null,
                        confirmedBooking = savedBooking,
                        selectedSegment = BookingSegment.UPCOMING,
                        statusMessage = null
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(
                        bookingDraft = null,
                        statusMessage = "Could not save your booking. Please try again."
                    )
                }
            }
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
                    _uiState.update { state ->
                        state.copy(
                            upcoming = current.copy(id = targetId, dateTimeText = newSlot, countdownLabel = "RESCHEDULED"),
                            showRescheduleSheet = false,
                            statusMessage = "Appointment rescheduled to $newSlot."
                        )
                    }
                }
                .onFailure {
                    _uiState.update { state ->
                        state.copy(
                            showRescheduleSheet = false,
                            statusMessage = "Could not reschedule your appointment. Please try again."
                        )
                    }
                }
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
                    _uiState.update { state ->
                        state.copy(
                            upcoming = null,
                            showRescheduleSheet = false,
                            statusMessage = "Booking cancelled."
                        )
                    }
                }
                .onFailure {
                    _uiState.update { state ->
                        state.copy(
                            showRescheduleSheet = false,
                            statusMessage = "Could not cancel your booking. Please try again."
                        )
                    }
                }
        }
    }

    private fun resolveAppointmentId(booking: UpcomingBooking): String {
        val uid = sessionStorage?.getSupabaseUid().orEmpty()
        val appts = agendaRepository.appointments.value.let { all ->
            if (uid.isNotBlank()) all.filter { it.clientId == uid } else all
        }
        appts.firstOrNull { it.id == booking.id }?.let { return it.id }
        val serviceTitle = booking.serviceSummary.substringBefore("•").trim()
        return appts.lastOrNull {
            it.status != AppointmentStatus.CANCELLED &&
                it.serviceTitle.equals(serviceTitle, ignoreCase = true)
        }?.id ?: booking.id
    }

    fun onRebookClick(item: PastBookingItem) = openBookingFlow(initialService = item.serviceTitle)

    fun onRateBarberClick(item: PastBookingItem) = _uiState.update { it.copy(ratingTarget = item, statusMessage = null) }

    fun onRateUpcomingClick(booking: UpcomingBooking) {
        val item = PastBookingItem(
            id = booking.id,
            completedLabel = booking.dateTimeText,
            serviceTitle = booking.serviceSummary.substringBefore("•").trim(),
            barberAndPaid = booking.barberName,
            formulaLogged = booking.barberNote,
            rebookLabel = "Book Again"
        )
        _uiState.update { it.copy(ratingTarget = item, statusMessage = null) }
    }

    fun onDismissRating() = _uiState.update { it.copy(ratingTarget = null) }

    fun onSubmitRating(appointmentId: String, stars: Int) {
        viewModelScope.launch {
            agendaRepository.rateAppointment(appointmentId, stars)
                .onSuccess { _uiState.update { it.copy(ratingTarget = null, statusMessage = "Rated $stars/5 stars. Thank you!") } }
                .onFailure { _uiState.update { it.copy(ratingTarget = null, statusMessage = "Could not save rating. Please try again.") } }
        }
    }

    fun setStatusMessage(message: String) = _uiState.update { it.copy(statusMessage = message) }
}
