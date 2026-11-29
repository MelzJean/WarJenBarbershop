package com.business.haircut.warjenbarbershop.ui.navigation

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import com.business.haircut.warjenbarbershop.core.designsystem.HapticPulseEffect
import com.business.haircut.warjenbarbershop.core.designsystem.ProvideSpotlightRegistry
import com.business.haircut.warjenbarbershop.core.designsystem.SpotlightCoachMarkOverlay
import com.business.haircut.warjenbarbershop.core.di.LocalAppContainer
import com.business.haircut.warjenbarbershop.domain.model.AppRole
import com.business.haircut.warjenbarbershop.domain.model.GalleryCutItem
import com.business.haircut.warjenbarbershop.domain.model.UserRole
import com.business.haircut.warjenbarbershop.feature.bookings.BookingsViewModel
import com.business.haircut.warjenbarbershop.feature.customerhome.CustomerHomeScreen
import com.business.haircut.warjenbarbershop.feature.customerhome.CustomerHomeViewModel
import com.business.haircut.warjenbarbershop.feature.customerhome.CustomerTab
import com.business.haircut.warjenbarbershop.feature.profile.ProfileViewModel
import com.business.haircut.warjenbarbershop.feature.roles.RoleManagementViewModel

@Composable
internal fun CustomerAppFlow(
    context: Context,
    role: AppRole.Customer,
    onSwitchToStaffPortal: () -> Unit
) {
    val container = LocalAppContainer.current
    val customerHomeViewModel = flowViewModel {
        CustomerHomeViewModel(container.shopRepository, container.galleryRepository, container.agendaRepository, container.userRoleRepository, container.sessionStorage)
    }
    val bookingsViewModel = flowViewModel {
        BookingsViewModel(container.agendaRepository, container.financeRepository, container.emailEngineService, container.adminNotifier, container.clientRepository, container.userRoleRepository, container.sessionStorage, container.shopRepository)
    }
    val profileViewModel = flowViewModel { ProfileViewModel(container.clientRepository, container.settingsRepository, container.sessionStorage) }
    val roleManagementViewModel = flowViewModel { RoleManagementViewModel(container.userRoleRepository) }

    val customerState by customerHomeViewModel.uiState.collectAsStateWithLifecycle()
    val bookingsState by bookingsViewModel.uiState.collectAsStateWithLifecycle()
    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
    val roleState by roleManagementViewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val tabHistory = remember { mutableStateListOf<CustomerTab>() }
    var selectedGalleryCut by remember { mutableStateOf<GalleryCutItem?>(null) }
    var showWalkthrough by remember {
        mutableStateOf(!container.sessionStorage.hasCompletedWalkthrough(isStaff = false))
    }
    val customerTourSteps = remember { buildCustomerTourSteps() }

    HapticPulseEffect(customerState.hapticPulse)
    HapticPulseEffect(bookingsState.hapticPulse)

    SyncPollingEffect(
        key = role,
        onInitialSync = {
            tabHistory.clear()
            customerHomeViewModel.onTabSelected(CustomerTab.DISCOVER)
            roleManagementViewModel.loadDirectory()
            container.galleryRepository.refreshGallery()
            bookingsViewModel.checkPendingRatingReminders()
        },
        onPollFast = {
            coroutineScope {
                launch { container.agendaRepository.refreshAppointments() }
                launch { container.shopRepository.refreshQueueState() }
            }
            bookingsViewModel.checkPendingRatingReminders()
        },
        onPollDirectory = {
            container.userRoleRepository.refreshDirectory()
            val uid = container.sessionStorage.getSupabaseUid().orEmpty()
            if (uid.isNotBlank()) {
                container.userRoleRepository.refreshRoleIfNotPreview(uid, container.sessionStorage.getSupabaseFullName().orEmpty())
            }
        }
    )

    val hasCustomerBackTarget = customerState.showBarbersSheet ||
        customerState.showNotificationsSheet ||
        bookingsState.ratingTarget != null ||
        bookingsState.confirmedBooking != null ||
        bookingsState.bookingDraft != null ||
        bookingsState.showRescheduleSheet ||
        profileState.settings.showDeleteAccountDialog ||
        profileState.settings.showClearCacheDialog ||
        profileState.showPaymentSheet ||
        profileState.showFormulaSheet ||
        profileState.showSettingsScreen ||
        tabHistory.isNotEmpty() ||
        customerState.selectedTab != CustomerTab.DISCOVER

    BackHandler(enabled = hasCustomerBackTarget) {
        when {
            customerState.showBarbersSheet -> customerHomeViewModel.onDismissBarbers()
            customerState.showNotificationsSheet -> customerHomeViewModel.onDismissNotifications()
            bookingsState.ratingTarget != null -> bookingsViewModel.onDismissRating()
            bookingsState.confirmedBooking != null -> bookingsViewModel.dismissConfirmedBooking()
            bookingsState.bookingDraft != null -> {
                bookingsViewModel.dismissBookingFlow()
                customerHomeViewModel.leaveWalkInQueueIfJoined()
            }
            bookingsState.showRescheduleSheet -> bookingsViewModel.onDismissReschedule()
            profileState.settings.showDeleteAccountDialog -> profileViewModel.onDismissDeleteAccount()
            profileState.settings.showClearCacheDialog -> profileViewModel.onDismissClearCache()
            profileState.showPaymentSheet -> profileViewModel.onDismissPaymentSheet()
            profileState.showFormulaSheet -> profileViewModel.onDismissFormula()
            profileState.showSettingsScreen -> profileViewModel.onCloseSettings()
            tabHistory.isNotEmpty() -> customerHomeViewModel.onTabSelected(tabHistory.removeAt(tabHistory.lastIndex))
            customerState.selectedTab != CustomerTab.DISCOVER -> customerHomeViewModel.onTabSelected(CustomerTab.DISCOVER)
        }
    }

    val selectCustomerTab: (CustomerTab) -> Unit = { nextTab ->
        if (nextTab != customerState.selectedTab) {
            tabHistory.add(customerState.selectedTab)
            customerHomeViewModel.onTabSelected(nextTab)
            if (nextTab == CustomerTab.BOOKINGS || nextTab == CustomerTab.DISCOVER) {
                scope.launch { container.agendaRepository.refreshAppointments() }
                scope.launch { container.shopRepository.refreshQueueState() }
            }
        }
    }

    val availableBarbers = customerState.barbers
        .map { it.name.trim() }
        .filter { it.isNotBlank() }
        .ifEmpty {
            roleState.users
                .filter { it.role == UserRole.BARBER }
                .map { it.fullName.ifBlank { it.email }.trim() }
                .filter { it.isNotBlank() }
        }

    CustomerFlowSheets(
        context = context,
        customerState = customerState,
        bookingsState = bookingsState,
        roleState = roleState,
        availableBarbers = availableBarbers,
        selectedGalleryCut = selectedGalleryCut,
        onClearGalleryCut = { selectedGalleryCut = null },
        selectCustomerTab = selectCustomerTab,
        customerHomeViewModel = customerHomeViewModel,
        bookingsViewModel = bookingsViewModel
    )

    ProvideSpotlightRegistry { spotlightRegistry ->
        Box(modifier = Modifier.fillMaxSize()) {
            CustomerHomeScreen(
        uiState = customerState,
        onSearchQueryChanged = customerHomeViewModel::onSearchQueryChanged,
        onTabSelected = selectCustomerTab,
        onToggleWalkInQueue = customerHomeViewModel::onToggleWalkInQueue,
        onBookAgainClick = { bookingsViewModel.openBookingFlow(initialService = customerState.recentCutTitle) },
        onSelectBarberClick = { barber -> bookingsViewModel.openBookingFlow(initialBarber = barber.name) },
        onServiceClick = { service -> bookingsViewModel.openBookingFlow(initialService = "${service.name} • ${service.priceText}") },
        onNotificationsClick = customerHomeViewModel::onNotificationsClick,
        onSwitchToStaffPortal = onSwitchToStaffPortal,
        onRefresh = customerHomeViewModel::onRefresh,
        onBarbersClick = customerHomeViewModel::onBarbersClick,
        onGalleryCutClick = { cut -> selectedGalleryCut = cut },
        bookingsContent = {
            CustomerBookingsTabContent(context, bookingsState, bookingsViewModel)
        },
        profileContent = {
            CustomerProfileTabContent(
                context = context,
                container = container,
                profileState = profileState,
                profileViewModel = profileViewModel,
                customerHomeViewModel = customerHomeViewModel,
                onSwitchToStaffPortal = onSwitchToStaffPortal,
                onStartTour = { showWalkthrough = true }
            )
        }
    )

            if (showWalkthrough && customerState.selectedTab == CustomerTab.DISCOVER && !hasCustomerBackTarget) {
                SpotlightCoachMarkOverlay(
                    steps = customerTourSteps,
                    registry = spotlightRegistry,
                    onFinish = {
                        container.sessionStorage.setWalkthroughCompleted(isStaff = false, completed = true)
                        showWalkthrough = false
                    }
                )
            }
        }
    }
}
