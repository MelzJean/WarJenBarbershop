package com.business.haircut.warjenbarbershop.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import com.business.haircut.warjenbarbershop.core.designsystem.SpotlightStep
import com.business.haircut.warjenbarbershop.feature.adminhome.AdminHomeUiState
import com.business.haircut.warjenbarbershop.feature.adminhome.AdminHomeViewModel
import com.business.haircut.warjenbarbershop.feature.adminhome.AdminTab
import com.business.haircut.warjenbarbershop.feature.clients.ClientsScreen
import com.business.haircut.warjenbarbershop.feature.clients.ClientsUiState
import com.business.haircut.warjenbarbershop.feature.clients.ClientsViewModel
import com.business.haircut.warjenbarbershop.feature.gallery.GalleryUiState
import com.business.haircut.warjenbarbershop.feature.gallery.GalleryViewModel
import com.business.haircut.warjenbarbershop.feature.metrics.MetricsScreen
import com.business.haircut.warjenbarbershop.feature.metrics.MetricsUiState
import com.business.haircut.warjenbarbershop.feature.metrics.MetricsViewModel
import com.business.haircut.warjenbarbershop.feature.shop.ShopScreen
import com.business.haircut.warjenbarbershop.feature.shop.ShopUiState
import com.business.haircut.warjenbarbershop.feature.shop.ShopViewModel

internal fun buildStaffTourSteps(): List<SpotlightStep> = listOf(
    SpotlightStep("admin_clock_in", "Clock In & Duty Status", "Toggle your duty status so customers can see you as ready for bookings.", isCircular = true),
    SpotlightStep("admin_date_filter", "Today & Calendar View", "Switch between today's schedule and the full calendar to check bookings."),
    SpotlightStep("admin_add_walkin", "Add a Walk-In Booking", "Tap the plus button to quickly log a walk-in or schedule a customer's cut.", isCircular = true),
    SpotlightStep("admin_nav_shop", "Shop, Sales & Settings", "Open Shop to manage services, staff roles, or replay this tour in Settings.")
)

internal fun hasAdminBackTarget(
    adminState: AdminHomeUiState,
    galleryState: GalleryUiState,
    clientsState: ClientsUiState,
    metricsState: MetricsUiState,
    shopState: ShopUiState,
    tabHistory: List<AdminTab>
): Boolean = galleryState.showAddSheet || adminState.showGallery ||
    adminState.showRoleManagement || adminState.stationSettings.showSignOutDialog ||
    adminState.stationSettings.showBufferSheet || adminState.stationSettings.showPinSheet ||
    adminState.stationSettings.showCutFeeSheet || adminState.showStationSettings ||
    adminState.checkoutSlot != null || adminState.showQueueSheet || adminState.showWalkInSheet ||
    clientsState.selectedHistoryClient != null || clientsState.showAddClientSheet ||
    clientsState.editingClient != null ||
    shopState.showEditHoursSheet || shopState.editingService != null ||
    tabHistory.isNotEmpty() || adminState.selectedTab != AdminTab.AGENDA

@Composable
internal fun AdminFlowBackHandler(
    enabled: Boolean,
    adminState: AdminHomeUiState,
    galleryState: GalleryUiState,
    clientsState: ClientsUiState,
    metricsState: MetricsUiState,
    shopState: ShopUiState,
    tabHistory: MutableList<AdminTab>,
    adminHomeViewModel: AdminHomeViewModel,
    galleryViewModel: GalleryViewModel,
    clientsViewModel: ClientsViewModel,
    metricsViewModel: MetricsViewModel,
    shopViewModel: ShopViewModel
) {
    BackHandler(enabled = enabled) {
        when {
            galleryState.showAddSheet -> galleryViewModel.onDismissAddSheet()
            adminState.showGallery -> adminHomeViewModel.onCloseGallery()
            adminState.showRoleManagement -> adminHomeViewModel.onCloseRoleManagement()
            adminState.stationSettings.showSignOutDialog -> adminHomeViewModel.onDismissSignOutDialog()
            adminState.stationSettings.showBufferSheet -> adminHomeViewModel.onDismissBufferSheet()
            adminState.stationSettings.showPinSheet -> adminHomeViewModel.onDismissPinSheet()
            adminState.stationSettings.showCutFeeSheet -> adminHomeViewModel.onDismissCutFeeSheet()
            adminState.showStationSettings -> adminHomeViewModel.onCloseStationSettings()
            adminState.checkoutSlot != null -> adminHomeViewModel.onDismissCheckout()
            adminState.showQueueSheet -> adminHomeViewModel.onDismissQueueSheet()
            adminState.showWalkInSheet -> adminHomeViewModel.onDismissWalkIn()
            clientsState.selectedHistoryClient != null -> clientsViewModel.onDismissClientHistory()
            clientsState.showAddClientSheet -> clientsViewModel.onDismissAddClient()
            clientsState.editingClient != null -> clientsViewModel.onDismissEditFormula()
            shopState.showEditHoursSheet -> shopViewModel.onDismissEditHours()
            shopState.editingService != null -> shopViewModel.onDismissEditService()
            tabHistory.isNotEmpty() -> adminHomeViewModel.onTabSelected(tabHistory.removeAt(tabHistory.lastIndex))
            adminState.selectedTab != AdminTab.AGENDA -> adminHomeViewModel.onTabSelected(AdminTab.AGENDA)
        }
    }
}

internal fun launchClientDialer(
    context: android.content.Context,
    clientName: String,
    phone: String,
    onResult: (clientName: String, hasPhone: Boolean, opened: Boolean) -> Unit
) {
    val hasPhone = com.business.haircut.warjenbarbershop.core.platform.ExternalAppLauncher.hasDialablePhone(phone)
    val opened = if (hasPhone) com.business.haircut.warjenbarbershop.core.platform.ExternalAppLauncher.openDialer(context, phone) else false
    onResult(clientName, hasPhone, opened)
}

@Composable
internal fun AdminClientsTabContent(
    clientsState: ClientsUiState,
    clientsViewModel: ClientsViewModel,
    adminHomeViewModel: AdminHomeViewModel
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    ClientsScreen(
        uiState = clientsState,
        onSearchQueryChanged = clientsViewModel::onSearchQueryChanged,
        onFilterSelected = clientsViewModel::onFilterSelected,
        onAddClientClick = clientsViewModel::onAddClientClick,
        onCallClientClick = { client -> launchClientDialer(context, client.name, client.phone, clientsViewModel::onCallClientResult) },
        onBookNextCutClick = { client -> adminHomeViewModel.onAddWalkInClick(client.name) },
        onEditFormulaClick = clientsViewModel::onEditFormulaClick,
        onDismissEditFormula = clientsViewModel::onDismissEditFormula,
        onSaveFormula = clientsViewModel::onSaveFormula,
        onDismissAddClient = clientsViewModel::onDismissAddClient,
        onCreateClient = clientsViewModel::onCreateClient,
        onClientClick = clientsViewModel::onSelectClientHistory,
        onDismissHistory = clientsViewModel::onDismissClientHistory
    )
}

@Composable
internal fun AdminMetricsTabContent(
    metricsState: MetricsUiState,
    metricsViewModel: MetricsViewModel,
    isBarber: Boolean = false,
    chairSubtitle: String = metricsState.chairLabel
) {
    MetricsScreen(
        uiState = metricsState.copy(
            headerTitle = if (isBarber) "Sales" else "My Sales",
            chairLabel = chairSubtitle
        ),
        onPeriodSelected = metricsViewModel::onPeriodSelected,
        onDownloadStatementClick = metricsViewModel::onDownloadStatementClick
    )
}

@Composable
internal fun AdminShopTabContent(
    effectiveShopState: ShopUiState,
    shopViewModel: ShopViewModel,
    adminHomeViewModel: AdminHomeViewModel
) {
    ShopScreen(
        uiState = effectiveShopState,
        onToggleWalkIns = shopViewModel::onToggleWalkIns,
        onSettingsClick = adminHomeViewModel::onOpenStationSettings,
        onEditMenuClick = shopViewModel::onEditMenuClick,
        onTogglePauseShop = shopViewModel::onTogglePauseShop,
        onDismissEditService = shopViewModel::onDismissEditService,
        onSaveService = shopViewModel::onSaveService,
        onManageRolesClick = adminHomeViewModel::onOpenRoleManagement,
        onOpenGalleryClick = adminHomeViewModel::onOpenGallery,
        onEditHoursClick = shopViewModel::onEditHoursClick,
        onDismissEditHours = shopViewModel::onDismissEditHours,
        onSaveHours = shopViewModel::onSaveHours
    )
}
