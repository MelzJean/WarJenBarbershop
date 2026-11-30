package com.business.haircut.warjenbarbershop.ui.navigation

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
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.business.haircut.warjenbarbershop.core.designsystem.HapticPulseEffect
import com.business.haircut.warjenbarbershop.core.designsystem.ProvideSpotlightRegistry
import com.business.haircut.warjenbarbershop.core.designsystem.SpotlightCoachMarkOverlay
import com.business.haircut.warjenbarbershop.core.di.LocalAppContainer
import com.business.haircut.warjenbarbershop.domain.model.AppRole
import com.business.haircut.warjenbarbershop.feature.adminhome.AdminHomeScreen
import com.business.haircut.warjenbarbershop.feature.adminhome.AdminHomeViewModel
import com.business.haircut.warjenbarbershop.feature.adminhome.AdminTab
import com.business.haircut.warjenbarbershop.feature.clients.ClientsViewModel
import com.business.haircut.warjenbarbershop.feature.gallery.GalleryViewModel
import com.business.haircut.warjenbarbershop.feature.metrics.MetricsViewModel
import com.business.haircut.warjenbarbershop.feature.roles.RoleManagementViewModel
import com.business.haircut.warjenbarbershop.feature.shop.ShopViewModel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

@Composable
internal fun AdminRoleFlow(
    role: AppRole,
    onSwitchToClientApp: () -> Unit,
    onSignedOut: () -> Unit
) {
    val container = LocalAppContainer.current
    val adminHomeViewModel = flowViewModel {
        AdminHomeViewModel(container.agendaRepository, container.financeRepository, container.shopRepository, container.adminSettingsRepository, container.adminNotifier, container.clientRepository, container.sessionStorage, container.userRoleRepository)
    }
    val clientsViewModel = flowViewModel { ClientsViewModel(container.clientRepository, container.agendaRepository) }
    val metricsViewModel = flowViewModel {
        MetricsViewModel(container.financeRepository, container.agendaRepository, container.shopRepository, container.deviceStorageHelper)
    }
    val shopViewModel = flowViewModel { ShopViewModel(container.shopRepository, container.sessionStorage, container.userRoleRepository, container.agendaRepository) }
    val roleManagementViewModel = flowViewModel { RoleManagementViewModel(container.userRoleRepository) }
    val galleryViewModel = flowViewModel { GalleryViewModel(container.galleryRepository) }

    val adminState by adminHomeViewModel.uiState.collectAsStateWithLifecycle()
    val clientsState by clientsViewModel.uiState.collectAsStateWithLifecycle()
    val metricsState by metricsViewModel.uiState.collectAsStateWithLifecycle()
    val shopState by shopViewModel.uiState.collectAsStateWithLifecycle()
    val roleState by roleManagementViewModel.uiState.collectAsStateWithLifecycle()
    val galleryState by galleryViewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val tabHistory = remember { mutableStateListOf<AdminTab>() }
    var showWalkthrough by remember {
        mutableStateOf(!container.sessionStorage.hasCompletedWalkthrough(isStaff = true))
    }
    val staffTourSteps = remember { buildStaffTourSteps() }

    HapticPulseEffect(adminState.hapticPulse)
    HapticPulseEffect(clientsState.hapticPulse)
    HapticPulseEffect(shopState.hapticPulse)
    HapticPulseEffect(roleState.hapticPulse)

    SyncPollingEffect(
        key = role,
        onInitialSync = {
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
        },
        onPollFast = {
            coroutineScope {
                launch { adminHomeViewModel.refreshAppointments() }
                launch { adminHomeViewModel.refreshQueueState() }
            }
        },
        onPollDirectory = {
            container.userRoleRepository.refreshDirectory()
            val uid = container.sessionStorage.getSupabaseUid().orEmpty()
            if (uid.isNotBlank()) container.userRoleRepository.refreshRoleForUid(uid, container.sessionStorage.getSupabaseFullName().orEmpty())
        }
    )

    val hasAdminBackTarget = hasAdminBackTarget(adminState, galleryState, clientsState, metricsState, shopState, tabHistory)
    AdminFlowBackHandler(
        enabled = hasAdminBackTarget,
        adminState = adminState,
        galleryState = galleryState,
        clientsState = clientsState,
        metricsState = metricsState,
        shopState = shopState,
        tabHistory = tabHistory,
        adminHomeViewModel = adminHomeViewModel,
        galleryViewModel = galleryViewModel,
        clientsViewModel = clientsViewModel,
        metricsViewModel = metricsViewModel,
        shopViewModel = shopViewModel
    )

    val selectAdminTab: (AdminTab) -> Unit = { nextTab ->
        if (nextTab != adminState.selectedTab) {
            tabHistory.add(adminState.selectedTab)
            adminHomeViewModel.onTabSelected(nextTab)
            if (nextTab == AdminTab.AGENDA || nextTab == AdminTab.SHOP) {
                scope.launch { adminHomeViewModel.refreshAppointments() }
                scope.launch { adminHomeViewModel.refreshQueueState() }
            }
        }
    }
    val isBarber = role is AppRole.Barber
    val effectiveAdminState = if (role is AppRole.Barber) {
        val chairText = role.chairNumber.toString().padStart(2, '0')
        adminState.copy(
            chairSubtitle = "BARBER • CHAIR $chairText",
            canManageRoles = false,
            stationSettings = adminState.stationSettings.copy(assignedWorkstation = "Chair $chairText")
        )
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
        onRefresh = {
            adminHomeViewModel.refreshAppointments(isUserInitiated = true)
            scope.launch {
                adminHomeViewModel.refreshQueueState()
                val uid = container.sessionStorage.getSupabaseUid().orEmpty()
                if (uid.isNotBlank()) container.userRoleRepository.refreshRoleForUid(uid, container.sessionStorage.getSupabaseFullName().orEmpty())
            }
        },
        onClockToggleClick = adminHomeViewModel::onToggleClockInOut,
        onDecrementWaitingClick = adminHomeViewModel::onOpenQueueSheet,
        onDismissQueueSheet = adminHomeViewModel::onDismissQueueSheet,
        onSeatQueueEntry = adminHomeViewModel::onSeatQueueEntry,
        onRemoveQueueEntry = adminHomeViewModel::onRemoveQueueEntry,
        onCallClientClick = { name -> launchClientDialer(context, name, adminHomeViewModel.findClientPhone(name), adminHomeViewModel::onCallClientResult) },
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
        galleryContent = { AdminGallerySubScreen(galleryState, effectiveAdminState.chairSubtitle, galleryViewModel, adminHomeViewModel::onCloseGallery) },
        cutStyles = galleryState.cuts.map { it.title }.distinct(),
        roleManagementContent = { AdminRolesSubScreen(roleState, roleManagementViewModel, adminHomeViewModel::onCloseRoleManagement) },
        stationSettingsContent = {
            AdminStationSettingsSubScreen(
                effectiveAdminState = effectiveAdminState,
                container = container,
                adminHomeViewModel = adminHomeViewModel,
                onSwitchToClientApp = onSwitchToClientApp,
                onSignedOut = onSignedOut,
                onStartTour = { showWalkthrough = true }
            )
        },
        clientsContent = { AdminClientsTabContent(clientsState, clientsViewModel, adminHomeViewModel) },
        metricsContent = { AdminMetricsTabContent(metricsState, metricsViewModel, isBarber, effectiveAdminState.chairSubtitle) },
        shopContent = { AdminShopTabContent(effectiveShopState, shopViewModel, adminHomeViewModel) }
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
