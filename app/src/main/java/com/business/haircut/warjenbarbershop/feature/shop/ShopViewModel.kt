package com.business.haircut.warjenbarbershop.feature.shop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.business.haircut.warjenbarbershop.core.designsystem.HapticPulse
import com.business.haircut.warjenbarbershop.core.designsystem.HapticSignal
import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.domain.model.UserRole
import com.business.haircut.warjenbarbershop.domain.repository.AgendaRepository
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

class ShopViewModel(
    private val shopRepository: ShopRepository,
    private val sessionStorage: SessionStorage? = null,
    private val userRoleRepository: UserRoleRepository? = null,
    private val agendaRepository: AgendaRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ShopUiState(todayHours = sessionStorage?.loadStringPref("shop_today_hours", "09:00 AM – 07:00 PM") ?: "09:00 AM – 07:00 PM")
    )
    val uiState: StateFlow<ShopUiState> = _uiState.asStateFlow()

    init {
        val directoryFlow = userRoleRepository?.directory ?: MutableStateFlow(emptyList())
        val apptsFlow = agendaRepository?.appointments ?: MutableStateFlow(emptyList())
        combine(shopRepository.queueState, shopRepository.services, shopRepository.clockLogs, directoryFlow, apptsFlow) { queue, services, logs, directory, appts ->
            val staffUsers = directory.filter { it.role != UserRole.CUSTOMER }
                .sortedBy { if (it.role == UserRole.ADMIN) 0 else 1 }
            val usedChairs = mutableSetOf<Int>()
            val roster = if (staffUsers.isNotEmpty()) {
                staffUsers.mapIndexed { idx, user ->
                    val displayName = user.fullName.ifBlank { user.email.substringBefore("@") }
                    val log = logs.lastOrNull {
                        it.staffId == user.id || it.staffName.equals(displayName, ignoreCase = true)
                    }
                    val preferredChair = user.assignedChair ?: if (user.role == UserRole.ADMIN) 1 else (idx + 1)
                    val assigned = if (usedChairs.add(preferredChair)) preferredChair else generateSequence(1) { it + 1 }.first { usedChairs.add(it) }
                    val chairNum = assigned.toString().padStart(2, '0')
                    val detail = when {
                        log == null -> "Not clocked in yet"
                        log.isClockedIn -> "Clocked in ${log.clockInTime}"
                        log.clockInTime.isNotBlank() && log.clockOutTime.isNotBlank() ->
                            "In ${log.clockInTime} • Out ${log.clockOutTime}"
                        log.clockOutTime.isNotBlank() -> "Clocked out ${log.clockOutTime}"
                        else -> "Not clocked in yet"
                    }
                    val ratings = appts.filter {
                        it.ratingStars != null && (it.barberId == user.id || it.barberId.equals(displayName, ignoreCase = true))
                    }.mapNotNull { it.ratingStars }
                    ChairRosterItem(
                        number = chairNum,
                        barberName = displayName,
                        statusDetail = detail,
                        status = if (log?.isClockedIn == true) ChairStatus.AVAILABLE else ChairStatus.OFFLINE,
                        ratingText = formatBarberRating(ratings)
                    )
                }
            } else {
                logs.mapIndexed { idx, log ->
                    val detail = if (log.isClockedIn) "Clocked in ${log.clockInTime}" else "In ${log.clockInTime} • Out ${log.clockOutTime}"
                    val ratings = appts.filter {
                        it.ratingStars != null && (
                            it.barberId == log.staffId ||
                                it.barberId.equals(log.staffName, ignoreCase = true)
                            )
                    }.mapNotNull { it.ratingStars }
                    ChairRosterItem(
                        number = (idx + 1).toString().padStart(2, '0'),
                        barberName = log.staffName,
                        statusDetail = detail,
                        status = if (log.isClockedIn) ChairStatus.AVAILABLE else ChairStatus.OFFLINE,
                        ratingText = formatBarberRating(ratings)
                    )
                }
            }
            val onDutyCount = roster.count { it.status != ChairStatus.OFFLINE }
            _uiState.update { state ->
                state.copy(
                    acceptWalkIns = queue.isOpen,
                    waitingInLounge = queue.waitingCount,
                    estWaitMins = queue.estWaitMins,
                    rosterHeader = "ACTIVE CHAIR ROSTER ($onDutyCount ON DUTY)",
                    chairs = roster,
                    services = services.map { s ->
                        ServiceMenuItem(s.serviceId, s.title, "${s.durationDetail} • ${s.durationMins}m", String.format(Locale.US, "₱%.2f", s.price))
                    },
                    activeServiceCount = services.size
                )
            }
        }.launchIn(viewModelScope)
    }

    fun onToggleWalkIns() {
        viewModelScope.launch {
            shopRepository.toggleWalkInQueue()
                .onSuccess {
                    val open = shopRepository.queueState.value.isOpen
                    _uiState.update { it.copy(statusMessage = if (open) "Walk-in queue opened." else "Walk-in queue closed.", hapticPulse = HapticPulse(HapticSignal.LIGHT)) }
                }
                .onFailure {
                    _uiState.update { it.copy(statusMessage = "Could not update walk-in queue. Please try again.", hapticPulse = HapticPulse(HapticSignal.WARNING)) }
                }
        }
    }

    fun onEditMenuClick() = _uiState.update { state ->
        state.copy(editingService = state.services.firstOrNull(), statusMessage = null)
    }

    fun onDismissEditService() = _uiState.update { it.copy(editingService = null) }

    fun onSaveService(id: String, priceText: String, durationDetail: String) {
        val parsedPrice = priceText.replace("₱", "").replace("$", "").trim().toDoubleOrNull()
        viewModelScope.launch {
            val current = shopRepository.services.value.firstOrNull { it.serviceId == id }
            if (current != null) {
                shopRepository.updateService(id, parsedPrice ?: current.price, durationDetail.ifBlank { current.durationDetail })
            }
            _uiState.update { it.copy(editingService = null, statusMessage = "Service pricing updated.", hapticPulse = HapticPulse(HapticSignal.LIGHT)) }
        }
    }

    fun onEditHoursClick() = _uiState.update { it.copy(showEditHoursSheet = true, statusMessage = null) }

    fun onDismissEditHours() = _uiState.update { it.copy(showEditHoursSheet = false) }

    fun onSaveHours(newHours: String) {
        val clean = newHours.trim()
        if (clean.isBlank()) {
            _uiState.update { it.copy(showEditHoursSheet = false, hapticPulse = HapticPulse(HapticSignal.WARNING)) }
            return
        }
        viewModelScope.launch {
            sessionStorage?.saveStringPref("shop_today_hours", clean)
            _uiState.update { it.copy(todayHours = clean, showEditHoursSheet = false, statusMessage = "Today's hours updated.", hapticPulse = HapticPulse(HapticSignal.LIGHT)) }
        }
    }

    fun onTogglePauseShop() {
        viewModelScope.launch {
            val nextPaused = !_uiState.value.isShopPaused
            if (nextPaused) shopRepository.setQueueOpen(false)
            _uiState.update {
                it.copy(
                    isShopPaused = nextPaused,
                    statusMessage = if (nextPaused) "Shop paused for new bookings." else "Shop resumed.",
                    hapticPulse = HapticPulse(HapticSignal.LIGHT)
                )
            }
        }
    }

    private fun formatBarberRating(ratings: List<Int>): String = if (ratings.isEmpty()) {
        "★ New"
    } else {
        "★ ${String.format(Locale.US, "%.1f", ratings.average())} (${ratings.size})"
    }
}
