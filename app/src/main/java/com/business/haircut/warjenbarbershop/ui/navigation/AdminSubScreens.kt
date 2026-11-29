package com.business.haircut.warjenbarbershop.ui.navigation

import androidx.compose.runtime.Composable
import com.business.haircut.warjenbarbershop.core.di.AppContainer
import com.business.haircut.warjenbarbershop.feature.adminhome.AdminHomeUiState
import com.business.haircut.warjenbarbershop.feature.adminhome.AdminHomeViewModel
import com.business.haircut.warjenbarbershop.feature.adminhome.AdminTab
import com.business.haircut.warjenbarbershop.feature.adminhome.StationSettingsScreen
import com.business.haircut.warjenbarbershop.feature.gallery.GalleryUiState
import com.business.haircut.warjenbarbershop.feature.gallery.GalleryViewModel
import com.business.haircut.warjenbarbershop.feature.gallery.HaircutGalleryScreen
import com.business.haircut.warjenbarbershop.feature.roles.RoleManagementScreen
import com.business.haircut.warjenbarbershop.feature.roles.RoleManagementUiState
import com.business.haircut.warjenbarbershop.feature.roles.RoleManagementViewModel

@Composable
internal fun AdminGallerySubScreen(
    galleryState: GalleryUiState,
    chairSubtitle: String,
    galleryViewModel: GalleryViewModel,
    onBackClick: () -> Unit
) {
    HaircutGalleryScreen(
        uiState = galleryState,
        onLoadGallery = galleryViewModel::loadGallery,
        onCategorySelected = galleryViewModel::onCategorySelected,
        onOpenAddSheet = galleryViewModel::onOpenAddSheet,
        onDismissAddSheet = galleryViewModel::onDismissAddSheet,
        onAddFromBytes = { t, c, b -> galleryViewModel.addCutFromBytes(t, c, b, chairSubtitle) },
        onAddFromUrl = { t, c, u -> galleryViewModel.addCutFromUrl(t, c, u, chairSubtitle) },
        onDeleteCut = galleryViewModel::deleteCut,
        onBackClick = onBackClick
    )
}

@Composable
internal fun AdminRolesSubScreen(
    roleState: RoleManagementUiState,
    roleManagementViewModel: RoleManagementViewModel,
    onBackClick: () -> Unit
) {
    RoleManagementScreen(
        uiState = roleState,
        onLoadDirectory = roleManagementViewModel::loadDirectory,
        onSearchQueryChanged = roleManagementViewModel::onSearchQueryChanged,
        onPromoteToBarber = roleManagementViewModel::promoteToBarber,
        onPromoteToCoAdmin = roleManagementViewModel::promoteToCoAdmin,
        onDemoteToCustomer = roleManagementViewModel::demoteToCustomer,
        onDeleteUser = roleManagementViewModel::deleteUser,
        onBackClick = onBackClick
    )
}

@Composable
internal fun AdminStationSettingsSubScreen(
    effectiveAdminState: AdminHomeUiState,
    container: AppContainer,
    adminHomeViewModel: AdminHomeViewModel,
    onSwitchToClientApp: () -> Unit,
    onSignedOut: () -> Unit,
    onStartTour: () -> Unit
) {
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
            onStartTour()
        },
        setupId = container.sessionStorage.getSupabaseUid().orEmpty(),
        isClockedIn = effectiveAdminState.isClockedIn,
        onEndShiftClick = adminHomeViewModel::onEndStationShift,
        onOpenCutFeeSheet = adminHomeViewModel::onOpenCutFeeSheet,
        onDismissCutFeeSheet = adminHomeViewModel::onDismissCutFeeSheet,
        onSaveCutFee = adminHomeViewModel::onSaveCutFee
    )
}
