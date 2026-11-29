package com.business.haircut.warjenbarbershop.feature.customerhome

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.domain.model.AppointmentStatus
import com.business.haircut.warjenbarbershop.domain.model.UserRole
import com.business.haircut.warjenbarbershop.domain.repository.AgendaRepository
import com.business.haircut.warjenbarbershop.domain.repository.AuthRepository
import com.business.haircut.warjenbarbershop.domain.repository.GalleryRepository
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

class CustomerHomeViewModel(
    private val shopRepository: ShopRepository,
    private val galleryRepository: GalleryRepository? = null,
    private val agendaRepository: AgendaRepository? = null,
    private val userRoleRepository: UserRoleRepository? = null,
    private val authRepository: AuthRepository? = null,
    private val sessionStorage: SessionStorage? = null
) : ViewModel() {

    private val searchFlow = MutableStateFlow("")
    private val _uiState = MutableStateFlow(CustomerHomeUiState())
    val uiState: StateFlow<CustomerHomeUiState> = _uiState.asStateFlow()

    init {
        val cutsFlow = galleryRepository?.cuts ?: MutableStateFlow(emptyList())
        val apptsFlow = agendaRepository?.appointments ?: MutableStateFlow(emptyList())
        val directoryFlow = userRoleRepository?.directory ?: MutableStateFlow(emptyList())
        combine(
            combine(shopRepository.queueState, shopRepository.services, searchFlow) { q, s, query -> Triple(q, s, query) },
            cutsFlow,
            apptsFlow,
            directoryFlow,
            combine(shopRepository.queueEntries, shopRepository.clockLogs) { qEntries, logs -> qEntries to logs }
        ) { (queue, services, query), cuts, appts, directory, (queueEntries, clockLogs) ->
            val q = query.trim().lowercase()
            val mappedServices = services.map { s ->
                SignatureServiceItem(s.serviceId, s.title, "${s.durationDetail} • ${s.durationMins}m", String.format(Locale.US, "₱%.2f", s.price))
            }
            val filteredServices = if (q.isEmpty()) mappedServices else mappedServices.filter {
                it.name.lowercase().contains(q) || it.description.lowercase().contains(q)
            }
            val shopBarbers = directory
                .filter { it.role != UserRole.CUSTOMER }
                .mapNotNull { user ->
                    val displayName = user.fullName.ifBlank { user.email.substringBefore("@") }
                    val matchingLog = clockLogs.firstOrNull {
                        it.staffId == user.id ||
                            it.staffName.equals(displayName, ignoreCase = true) ||
                            (user.role == UserRole.ADMIN && it.staffId == "admin-01")
                    }
                    val isOnline = matchingLog?.isClockedIn == true
                    val isManagerOnly = (user.role == UserRole.ADMIN || user.role == UserRole.CO_ADMIN) &&
                        matchingLog?.roleLabel.equals("Manager", ignoreCase = true)
                    if (!isOnline || isManagerOnly) return@mapNotNull null
                    val initials = displayName.split(" ")
                        .filter { it.isNotBlank() }
                        .take(2)
                        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                        .joinToString("")
                        .ifBlank { "WJ" }
                    val roleLabel = when (user.role) {
                        UserRole.ADMIN -> "Admin • Chair ${(user.assignedChair ?: 1).toString().padStart(2, '0')}"
                        UserRole.CO_ADMIN -> "Co-Admin"
                        UserRole.BARBER -> "Barber • Chair ${(user.assignedChair ?: 1).toString().padStart(2, '0')}"
                        UserRole.CUSTOMER -> ""
                    }
                    val ratings = appts.filter {
                        it.ratingStars != null && (it.barberId == user.id || (user.role == UserRole.ADMIN && it.barberId == "barber-01"))
                    }.mapNotNull { it.ratingStars }
                    val ratingText = if (ratings.isEmpty()) {
                        "New"
                    } else {
                        "★ ${String.format(Locale.US, "%.1f", ratings.average())} (${ratings.size})"
                    }
                    BarberShowcaseItem(
                        id = user.id,
                        initials = initials,
                        name = displayName,
                        role = roleLabel,
                        rating = ratingText,
                        nextSlot = "Online",
                        isFeatured = user.role == UserRole.ADMIN
                    )
                }
            val filteredBarbers = if (q.isEmpty()) shopBarbers else shopBarbers.filter {
                it.name.lowercase().contains(q) || it.role.lowercase().contains(q)
            }
            val filteredCuts = if (q.isEmpty()) cuts else cuts.filter {
                it.title.lowercase().contains(q) || it.category.lowercase().contains(q)
            }
            val queueMsg = if (queue.isOpen) {
                "Waiting in lounge: ${queue.waitingCount} • Est. wait ~${queue.estWaitMins} mins"
            } else {
                "Walk-in queue is currently paused"
            }
            val notices = buildList {
                appts.filter { it.status == AppointmentStatus.IN_CHAIR || it.status == AppointmentStatus.CONFIRMED }
                    .forEach { appt ->
                        val inChair = appt.status == AppointmentStatus.IN_CHAIR
                        add(
                            CustomerNotificationItem(
                                id = "appt-${appt.id}",
                                title = if (inChair) "Your Chair Is Ready" else "Upcoming Appointment",
                                detail = "${appt.serviceTitle} • ${appt.endTime.ifBlank { "Today" }} ${appt.startTime}",
                                badge = if (inChair) "IN CHAIR" else "CONFIRMED"
                            )
                        )
                    }
                add(
                    CustomerNotificationItem(
                        id = "queue-status",
                        title = if (queue.isOpen) "Walk-In Queue Open" else "Walk-In Queue Paused",
                        detail = queueMsg,
                        badge = if (queue.isOpen) "LIVE" else "PAUSED"
                    )
                )
            }
            val customerName = currentCustomerName()
            val isCustomerInQueue = queue.isOpen && queueEntries.any {
                it.customerName.equals(customerName, ignoreCase = true)
            }
            _uiState.update { state ->
                state.copy(
                    searchQuery = query,
                    isWalkInQueueOpen = queue.isOpen,
                    isInWalkInQueue = isCustomerInQueue,
                    queueSummary = queueMsg,
                    services = filteredServices,
                    galleryCuts = filteredCuts,
                    notifications = notices,
                    barbers = filteredBarbers
                )
            }
        }.launchIn(viewModelScope)
    }

    fun onSearchQueryChanged(query: String) {
        searchFlow.value = query
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun onTabSelected(tab: CustomerTab) = _uiState.update { it.copy(selectedTab = tab, statusMessage = null) }

    private fun currentCustomerName(): String =
        sessionStorage?.getSupabaseFullName()?.ifBlank { null }
            ?: authRepository?.currentStaff?.value?.name?.ifBlank { "Walk-In Guest" }
            ?: "Walk-In Guest"

    fun onToggleWalkInQueue() {
        val currentlyJoined = _uiState.value.isInWalkInQueue
        if (currentlyJoined) {
            val name = currentCustomerName()
            _uiState.update { it.copy(isInWalkInQueue = false, statusMessage = "Left walk-in queue.") }
            viewModelScope.launch { shopRepository.leaveWalkInQueue(name) }
        } else if (_uiState.value.galleryCuts.isEmpty()) {
            onConfirmJoinQueue("")
        } else {
            _uiState.update { it.copy(showJoinQueueSheet = true, statusMessage = null) }
        }
    }

    fun onDismissJoinQueue() = _uiState.update { it.copy(showJoinQueueSheet = false) }

    fun onConfirmJoinQueue(cutStyle: String) {
        val name = currentCustomerName()
        val cleanStyle = cutStyle.trim()
        val styleNote = if (cleanStyle.isNotBlank()) " ($cleanStyle)" else ""
        _uiState.update {
            it.copy(
                showJoinQueueSheet = false,
                isInWalkInQueue = true,
                statusMessage = "Joined walk-in queue as $name$styleNote."
            )
        }
        viewModelScope.launch { shopRepository.joinWalkInQueue(name, cleanStyle) }
    }

    fun leaveWalkInQueueIfJoined() {
        if (!_uiState.value.isInWalkInQueue) return
        val name = currentCustomerName()
        _uiState.update { it.copy(isInWalkInQueue = false) }
        viewModelScope.launch {
            shopRepository.leaveWalkInQueue(name)
        }
    }

    fun onBookAgainClick() = _uiState.update { it.copy(statusMessage = "Opening booking...") }

    fun onSelectBarberClick(barber: BarberShowcaseItem) =
        _uiState.update { it.copy(selectedBarberId = barber.id, statusMessage = "Selected ${barber.name} (${barber.nextSlot}).") }

    fun onServiceClick(service: SignatureServiceItem) =
        _uiState.update { it.copy(statusMessage = "Selected ${service.name} (${service.priceText}).") }

    fun onNotificationsClick() = _uiState.update { it.copy(showNotificationsSheet = true, statusMessage = null) }
    fun onDismissNotifications() = _uiState.update { it.copy(showNotificationsSheet = false) }
    fun onBarbersClick() = _uiState.update { it.copy(showBarbersSheet = true, statusMessage = null) }
    fun onDismissBarbers() = _uiState.update { it.copy(showBarbersSheet = false) }

    fun onRefresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            shopRepository.refreshQueueState()
            agendaRepository?.refreshAppointments()
            galleryRepository?.refreshGallery()
            userRoleRepository?.refreshDirectory()
            val supaUid = sessionStorage?.getSupabaseUid()
            if (!supaUid.isNullOrBlank()) {
                userRoleRepository?.refreshRoleForUid(supaUid, sessionStorage.getSupabaseFullName().orEmpty())
            } else {
                authRepository?.currentStaff?.value?.let { staff ->
                    userRoleRepository?.refreshRoleForEmail(staff.email, staff.name)
                }
            }
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }
}
