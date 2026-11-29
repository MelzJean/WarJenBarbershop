package com.business.haircut.warjenbarbershop.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.business.haircut.warjenbarbershop.core.designsystem.ProvideSpotlightRegistry
import com.business.haircut.warjenbarbershop.core.designsystem.SpotlightCoachMarkOverlay
import com.business.haircut.warjenbarbershop.core.designsystem.SpotlightStep
import com.business.haircut.warjenbarbershop.core.di.LocalAppContainer
import kotlinx.coroutines.delay
import com.business.haircut.warjenbarbershop.domain.model.AppRole
import com.business.haircut.warjenbarbershop.feature.adminhome.AdminHomeScreen
import com.business.haircut.warjenbarbershop.feature.adminhome.AdminHomeViewModel
import com.business.haircut.warjenbarbershop.feature.adminhome.AdminTab
import com.business.haircut.warjenbarbershop.feature.adminhome.StationSettingsScreen
import com.business.haircut.warjenbarbershop.feature.clients.ClientsScreen
import com.business.haircut.warjenbarbershop.feature.clients.ClientsViewModel
import com.business.haircut.warjenbarbershop.feature.gallery.GalleryViewModel
import com.business.haircut.warjenbarbershop.feature.gallery.HaircutGalleryScreen
import com.business.haircut.warjenbarbershop.feature.metrics.MetricsScreen
import com.business.haircut.warjenbarbershop.feature.metrics.MetricsViewModel
import com.business.haircut.warjenbarbershop.feature.roles.RoleManagementScreen
import com.business.haircut.warjenbarbershop.feature.roles.RoleManagementViewModel
import com.business.haircut.warjenbarbershop.feature.shop.ShopScreen
import com.business.haircut.warjenbarbershop.feature.shop.ShopViewModel

@Composable
internal fun AdminRoleFlow(
    role: AppRole,
    onSwitchToClientApp: () -> Unit,
    onSignedOut: () -> Unit
) {
    val container = LocalAppContainer.current
    val adminHomeViewModel = flowViewModel {
        AdminHomeViewModel(
            container.agendaRepository,
            container.financeRepository,
            container.shopRepository,
            container.adminSettingsRepository,
            container.adminNotifier,
            container.clientRepository,
            container.sessionStorage
        )
    }
    val clientsViewModel = flowViewModel { ClientsViewModel(container.clientRepository, container.agendaRepository) }
    val metricsViewModel = flowViewModel {
        MetricsViewModel(
            container.financeRepository,
            container.emailEngineService,
            container.agendaRepository,
            container.shopRepository,
            container.deviceStorageHelper
        )
    }
    val shopViewModel = flowViewModel {
        ShopViewModel(container.shopRepository, container.sessionStorage, container.userRoleRepository, container.agendaRepository)
    }
    val roleManagementViewModel = flowViewModel { RoleManagementViewModel(container.userRoleRepository) }
    val galleryViewModel = flowViewModel { GalleryViewModel(container.galleryRepository) }

    val adminState by adminHomeViewModel.uiState.collectAsStateWithLifecycle()
    val clientsState by clientsViewModel.uiState.collectAsStateWithLifecycle()
    val metricsState by metricsViewModel.uiState.collectAsStateWithLifecycle()
    val shopState by shopViewModel.uiState.collectAsStateWithLifecycle()
    val roleState by roleManagementViewModel.uiState.collectAsStateWithLifecycle()
    val galleryState by galleryViewModel.uiState.collectAsStateWithLifecycle()
    val tabHistory = remember { mutableStateListOf<AdminTab>() }
    var showWalkthrough by remember {
        mutableStateOf(!container.sessionStorage.hasCompletedWalkthrough(isStaff = true))
    }
    val staffTourSteps = remember {
        listOf(
            SpotlightStep("admin_clock_in", "Clock In & Duty Status", "Toggle your duty status so customers can see you as ready for bookings.", isCircular = true),
            SpotlightStep("admin_date_filter", "Today & Calendar View", "Switch between today's schedule and the full calendar to check bookings."),
            SpotlightStep("admin_add_walkin", "Add a Walk-In Booking", "Tap the plus button to quickly log a walk-in or schedule a customer's cut.", isCircular = true),
            SpotlightStep("admin_nav_shop", "Shop, Metrics & Settings", "Open Shop to manage services, staff roles, or replay this tour in Settings.")
        )
    }

    LaunchedEffect(role) {
        tabHistory.clear()
        if (role is AppRole.Barber) {
            adminHomeViewModel.setStaffFilter(role.userId, role.barberName)
        } else {
            adminHomeViewModel.setStaffFilter(null)
        }
        adminHomeViewModel.onTabSelected(AdminTab.AGENDA)
        adminHomeViewModel.onCloseStationSettings()
        adminHomeViewModel.onCloseRoleManagement()
        adminHomeViewModel.onCloseGallery()
        roleManagementViewModel.loadDirectory()
        galleryViewModel.loadGallery()
        var pollTick = 0
        while (true) {
            adminHomeViewModel.refreshAppointments()
            container.shopRepository.refreshQueueState()
            if (pollTick > 0 && pollTick % 5 == 0) {
                container.userRoleRepository.refreshDirectory()
            }
            pollTick++
            delay(2_000L)
        }
    }

    val hasAdminBackTarget = galleryState.showAddSheet ||
        adminState.showGallery ||
        adminState.showRoleManagement ||
        adminState.stationSettings.showSignOutDialog ||
        adminState.stationSettings.showBufferSheet ||
        adminState.stationSettings.showPinSheet ||
        adminState.stationSettings.showNfcSheet ||
        adminState.showStationSettings ||
        adminState.checkoutSlot != null ||
        adminState.showQueueSheet ||
        adminState.showWalkInSheet ||
        clientsState.selectedHistoryClient != null ||
        clientsState.showAddClientSheet ||
        clientsState.editingClient != null ||
        metricsState.showWithdrawSheet ||
        shopState.showEditHoursSheet ||
        shopState.editingService != null ||
        tabHistory.isNotEmpty() ||
        adminState.selectedTab != AdminTab.AGENDA

    BackHandler(enabled = hasAdminBackTarget) {
        when {
            galleryState.showAddSheet -> galleryViewModel.onDismissAddSheet()
            adminState.showGallery -> adminHomeViewModel.onCloseGallery()
            adminState.showRoleManagement -> adminHomeViewModel.onCloseRoleManagement()
            adminState.stationSettings.showSignOutDialog -> adminHomeViewModel.onDismissSignOutDialog()
            adminState.stationSettings.showBufferSheet -> adminHomeViewModel.onDismissBufferSheet()
            adminState.stationSettings.showPinSheet -> adminHomeViewModel.onDismissPinSheet()
            adminState.stationSettings.showNfcSheet -> adminHomeViewModel.onDismissNfcSheet()
            adminState.showStationSettings -> adminHomeViewModel.onCloseStationSettings()
            adminState.checkoutSlot != null -> adminHomeViewModel.onDismissCheckout()
            adminState.showQueueSheet -> adminHomeViewModel.onDismissQueueSheet()
            adminState.showWalkInSheet -> adminHomeViewModel.onDismissWalkIn()
            clientsState.selectedHistoryClient != null -> clientsViewModel.onDismissClientHistory()
            clientsState.showAddClientSheet -> clientsViewModel.onDismissAddClient()
            clientsState.editingClient != null -> clientsViewModel.onDismissEditFormula()
            metricsState.showWithdrawSheet -> metricsViewModel.onDismissWithdraw()
            shopState.showEditHoursSheet -> shopViewModel.onDismissEditHours()
            shopState.editingService != null -> shopViewModel.onDismissEditService()
            tabHistory.isNotEmpty() -> adminHomeViewModel.onTabSelected(tabHistory.removeAt(tabHistory.lastIndex))
            adminState.selectedTab != AdminTab.AGENDA -> adminHomeViewModel.onTabSelected(AdminTab.AGENDA)
        }
    }

    val selectAdminTab: (AdminTab) -> Unit = { nextTab ->
        if (nextTab != adminState.selectedTab) {
            tabHistory.add(adminState.selectedTab)
            adminHomeViewModel.onTabSelected(nextTab)
        }
    }
    val isBarber = role is AppRole.Barber
    val effectiveAdminState = if (role is AppRole.Barber) {
        adminState.copy(chairSubtitle = "BARBER • CHAIR ${role.chairNumber.toString().padStart(2, '0')}", canManageRoles = false)
    } else {
        adminState.copy(chairSubtitle = "ADMIN • CHAIR 01", canManageRoles = true)
    }
    val effectiveShopState = shopState.copy(canManageRoles = !isBarber)

    ProvideSpotlightRegistry { spotlightRegistry ->
        Box(modifier = Modifier.fillMaxSize()) {
            AdminHomeScreen(
        uiState = effectiveAdminState,
        onDateSelected = adminHomeViewModel::onDateSelected,
        onTabSelected = selectAdminTab,
        onRefresh = { adminHomeViewModel.refreshAppointments(isUserInitiated = true) },
        onClockToggleClick = adminHomeViewModel::onToggleClockInOut,
        onDecrementWaitingClick = adminHomeViewModel::onOpenQueueSheet,
        onDismissQueueSheet = adminHomeViewModel::onDismissQueueSheet,
        onSeatQueueEntry = adminHomeViewModel::onSeatQueueEntry,
        onRemoveQueueEntry = adminHomeViewModel::onRemoveQueueEntry,
        onCallClientClick = adminHomeViewModel::onCallClientClick,
        onCompleteCutClick = adminHomeViewModel::onCompleteCutClick,
        onAddWalkInClick = { adminHomeViewModel.onAddWalkInClick() },
        onSignOutClick = adminHomeViewModel::onOpenStationSettings,
        onDismissWalkIn = adminHomeViewModel::onDismissWalkIn,
        onConfirmWalkIn = adminHomeViewModel::onConfirmWalkIn,
        onDismissCheckout = adminHomeViewModel::onDismissCheckout,
        onConfirmPayment = adminHomeViewModel::onConfirmPayment,
        onStartHaircutClick = adminHomeViewModel::onStartHaircutClick,
        onCalendarDateSelected = adminHomeViewModel::onCalendarDateSelected,
        onNoteChanged = adminHomeViewModel::onUpdateAppointmentNote,
        galleryContent = {
            HaircutGalleryScreen(
                uiState = galleryState,
                onLoadGallery = galleryViewModel::loadGallery,
                onCategorySelected = galleryViewModel::onCategorySelected,
                onOpenAddSheet = galleryViewModel::onOpenAddSheet,
                onDismissAddSheet = galleryViewModel::onDismissAddSheet,
                onAddFromBytes = { t, c, b -> galleryViewModel.addCutFromBytes(t, c, b, effectiveAdminState.chairSubtitle) },
                onAddFromUrl = { t, c, u -> galleryViewModel.addCutFromUrl(t, c, u, effectiveAdminState.chairSubtitle) },
                onDeleteCut = galleryViewModel::deleteCut,
                onBackClick = adminHomeViewModel::onCloseGallery
            )
        },
        cutStyles = galleryState.cuts.map { it.title }.distinct(),
        roleManagementContent = {
            RoleManagementScreen(
                uiState = roleState,
                onLoadDirectory = roleManagementViewModel::loadDirectory,
                onSearchQueryChanged = roleManagementViewModel::onSearchQueryChanged,
                onPromoteToBarber = roleManagementViewModel::promoteToBarber,
                onPromoteToCoAdmin = roleManagementViewModel::promoteToCoAdmin,
                onDemoteToCustomer = roleManagementViewModel::demoteToCustomer,
                onDeleteUser = roleManagementViewModel::deleteUser,
                onBackClick = adminHomeViewModel::onCloseRoleManagement
            )
        },
        stationSettingsContent = {
            StationSettingsScreen(
                settings = effectiveAdminState.stationSettings,
                statusMessage = effectiveAdminState.statusMessage,
                onBackClick = adminHomeViewModel::onCloseStationSettings,
                onToggleAutoNoShows = adminHomeViewModel::onToggleAutoNoShows,
                onToggleDailyStatement = adminHomeViewModel::onToggleDailyStatement,
                onToggleBiometricUnlock = adminHomeViewModel::onToggleBiometricUnlock,
                onActionClick = adminHomeViewModel::onStationSettingsAction,
                onSwitchToCustomerApp = { adminHomeViewModel.onCloseStationSettings(); onSwitchToClientApp() },
                onSignOutClick = adminHomeViewModel::onRequestSignOutDialog,
                onOpenBufferSheet = adminHomeViewModel::onOpenBufferSheet,
                onDismissBufferSheet = adminHomeViewModel::onDismissBufferSheet,
                onSaveBuffer = adminHomeViewModel::onSaveBuffer,
                onOpenPinSheet = adminHomeViewModel::onOpenPinSheet,
                onDismissPinSheet = adminHomeViewModel::onDismissPinSheet,
                onSavePin = adminHomeViewModel::onSavePin,
                onOpenNfcSheet = adminHomeViewModel::onOpenNfcSheet,
                onDismissNfcSheet = adminHomeViewModel::onDismissNfcSheet,
                onPairNfcDevice = adminHomeViewModel::onPairNfcDevice,
                onDismissSignOutDialog = adminHomeViewModel::onDismissSignOutDialog,
                onConfirmSignOut = { adminHomeViewModel.onConfirmStationSignOut(onSignedOut = onSignedOut) },
                canManageRoles = effectiveAdminState.canManageRoles,
                onToggleAvailableAsBarber = adminHomeViewModel::onToggleAvailableAsBarber,
                onOpenRoleManagement = adminHomeViewModel::onOpenRoleManagement,
                onReplayTour = {
                    adminHomeViewModel.onCloseStationSettings()
                    adminHomeViewModel.onTabSelected(AdminTab.AGENDA)
                    showWalkthrough = true
                },
                setupId = container.sessionStorage.getSupabaseUid().orEmpty(),
                isClockedIn = effectiveAdminState.isClockedIn,
                onEndShiftClick = adminHomeViewModel::onEndStationShift
            )
        },
        clientsContent = {
            ClientsScreen(
                uiState = clientsState, onSearchQueryChanged = clientsViewModel::onSearchQueryChanged,
                onFilterSelected = clientsViewModel::onFilterSelected, onAddClientClick = clientsViewModel::onAddClientClick,
                onCallClientClick = clientsViewModel::onCallClientClick,
                onBookNextCutClick = { client -> adminHomeViewModel.onAddWalkInClick(client.name) },
                onEditFormulaClick = clientsViewModel::onEditFormulaClick, onDismissEditFormula = clientsViewModel::onDismissEditFormula,
                onSaveFormula = clientsViewModel::onSaveFormula,
                onDismissAddClient = clientsViewModel::onDismissAddClient,
                onCreateClient = clientsViewModel::onCreateClient,
                onClientClick = clientsViewModel::onSelectClientHistory,
                onDismissHistory = clientsViewModel::onDismissClientHistory
            )
        },
        metricsContent = {
            MetricsScreen(
                uiState = metricsState, onPeriodSelected = metricsViewModel::onPeriodSelected,
                onDownloadStatementClick = metricsViewModel::onDownloadStatementClick, onWithdrawClick = metricsViewModel::onWithdrawClick,
                onDismissWithdraw = metricsViewModel::onDismissWithdraw, onDispatchPayout = metricsViewModel::onDispatchPayout
            )
        },
        shopContent = {
            ShopScreen(
                uiState = effectiveShopState, onToggleWalkIns = shopViewModel::onToggleWalkIns,
                onSettingsClick = adminHomeViewModel::onOpenStationSettings, onEditMenuClick = shopViewModel::onEditMenuClick,
                onTogglePauseShop = shopViewModel::onTogglePauseShop, onDismissEditService = shopViewModel::onDismissEditService,
                onSaveService = shopViewModel::onSaveService, onManageRolesClick = adminHomeViewModel::onOpenRoleManagement,
                onOpenGalleryClick = adminHomeViewModel::onOpenGallery,
                onEditHoursClick = shopViewModel::onEditHoursClick,
                onDismissEditHours = shopViewModel::onDismissEditHours,
                onSaveHours = shopViewModel::onSaveHours
            )
        }
    )

            if (showWalkthrough && adminState.selectedTab == AdminTab.AGENDA && !hasAdminBackTarget) {
                SpotlightCoachMarkOverlay(
                    steps = staffTourSteps,
                    registry = spotlightRegistry,
                    onFinish = {
                        container.sessionStorage.setWalkthroughCompleted(isStaff = true, completed = true)
                        showWalkthrough = false
                    }
                )
            }
        }
    }
}
