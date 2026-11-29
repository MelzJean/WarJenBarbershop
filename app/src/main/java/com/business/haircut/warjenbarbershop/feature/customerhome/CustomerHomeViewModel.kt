package com.business.haircut.warjenbarbershop.feature.customerhome

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.domain.repository.AgendaRepository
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
            combine(shopRepository.queueState, shopRepository.services, searchFlow, shopRepository.baseCutFee) { q, s, query, fee -> listOf(q, s, query, fee) },
            cutsFlow,
            apptsFlow,
            directoryFlow,
            combine(shopRepository.queueEntries, shopRepository.clockLogs) { qEntries, logs -> qEntries to logs }
        ) { packed, cuts, appts, directory, (queueEntries, clockLogs) ->
            val queue = packed[0] as com.business.haircut.warjenbarbershop.domain.model.LiveQueueState
            @Suppress("UNCHECKED_CAST") val services = packed[1] as List<com.business.haircut.warjenbarbershop.domain.model.ShopService>
            val query = packed[2] as String
            val baseCutFee = packed[3] as Double
            val q = query.trim().lowercase()
            val filteredServices = mapAndFilterServices(services, q)
            val filteredBarbers = buildOnlineShopBarbers(directory, clockLogs, appts, q)
            val filteredCuts = if (q.isEmpty()) cuts else cuts.filter {
                it.title.lowercase().contains(q) || it.category.lowercase().contains(q)
            }
            val queueMsg = if (queue.isOpen) {
                "Waiting in lounge: ${queue.waitingCount} • Est. wait ~${queue.estWaitMins} mins"
            } else {
                "Walk-in queue is currently paused"
            }
            val notices = buildCustomerNotices(appts, queue, queueMsg)
            val customerUid = sessionStorage?.getSupabaseUid().orEmpty()
            val isCustomerInQueue = queue.isOpen && customerUid.isNotBlank() && queueEntries.any {
                it.userId == customerUid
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
                    barbers = filteredBarbers,
                    baseCutFeeText = String.format(Locale.US, "₱%.2f", baseCutFee)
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
        sessionStorage?.getSupabaseFullName()?.ifBlank { null } ?: "Customer"

    fun onToggleWalkInQueue() {
        val currentlyJoined = _uiState.value.isInWalkInQueue
        if (currentlyJoined) {
            val uid = sessionStorage?.getSupabaseUid().orEmpty()
            if (uid.isBlank()) {
                _uiState.update { it.copy(statusMessage = "Could not verify your account. Please try again.") }
                return
            }
            viewModelScope.launch {
                shopRepository.leaveWalkInQueue(uid)
                    .onSuccess { _uiState.update { it.copy(isInWalkInQueue = false, statusMessage = "Left walk-in queue.", hapticPulse = com.business.haircut.warjenbarbershop.core.designsystem.HapticPulse(com.business.haircut.warjenbarbershop.core.designsystem.HapticSignal.LIGHT)) } }
                    .onFailure { _uiState.update { it.copy(statusMessage = "Could not leave the walk-in queue. Please try again.", hapticPulse = com.business.haircut.warjenbarbershop.core.designsystem.HapticPulse(com.business.haircut.warjenbarbershop.core.designsystem.HapticSignal.WARNING)) } }
            }
        } else if (_uiState.value.galleryCuts.isEmpty()) {
            onConfirmJoinQueue("")
        } else {
            _uiState.update { it.copy(showJoinQueueSheet = true, statusMessage = null) }
        }
    }

    fun onDismissJoinQueue() = _uiState.update { it.copy(showJoinQueueSheet = false) }

    fun onConfirmJoinQueue(cutStyle: String) {
        val uid = sessionStorage?.getSupabaseUid().orEmpty()
        if (uid.isBlank()) {
            _uiState.update { it.copy(showJoinQueueSheet = false, statusMessage = "Could not verify your account. Please try again.") }
            return
        }
        val name = currentCustomerName()
        val cleanStyle = cutStyle.trim()
        viewModelScope.launch {
            shopRepository.joinWalkInQueue(uid, name, cleanStyle)
                .onSuccess {
                    val entries = shopRepository.queueEntries.value
                    val position = (entries.indexOfFirst { it.userId == uid }.takeIf { it >= 0 } ?: (entries.size - 1).coerceAtLeast(0)) + 1
                    _uiState.update {
                        it.copy(
                            showJoinQueueSheet = false,
                            isInWalkInQueue = true,
                            statusMessage = "You joined as $name — position $position",
                            hapticPulse = com.business.haircut.warjenbarbershop.core.designsystem.HapticPulse(com.business.haircut.warjenbarbershop.core.designsystem.HapticSignal.LIGHT)
                        )
                    }
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            showJoinQueueSheet = false,
                            isInWalkInQueue = false,
                            statusMessage = "Could not join the walk-in queue. Please try again.",
                            hapticPulse = com.business.haircut.warjenbarbershop.core.designsystem.HapticPulse(com.business.haircut.warjenbarbershop.core.designsystem.HapticSignal.WARNING)
                        )
                    }
                }
        }
    }

    fun leaveWalkInQueueIfJoined() {
        val uid = sessionStorage?.getSupabaseUid().orEmpty()
        if (!_uiState.value.isInWalkInQueue || uid.isBlank()) return
        viewModelScope.launch {
            shopRepository.leaveWalkInQueue(uid)
                .onSuccess { _uiState.update { it.copy(isInWalkInQueue = false) } }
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
                userRoleRepository?.refreshRoleIfNotPreview(supaUid, sessionStorage.getSupabaseFullName().orEmpty())
            }
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }
}
