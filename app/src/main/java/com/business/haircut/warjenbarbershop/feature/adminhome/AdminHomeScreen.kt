package com.business.haircut.warjenbarbershop.feature.adminhome

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.core.designsystem.spotlightTarget
import com.business.haircut.warjenbarbershop.ui.theme.WarJenBarbershopTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHomeScreen(
    uiState: AdminHomeUiState,
    onDateSelected: (DateFilter) -> Unit,
    onTabSelected: (AdminTab) -> Unit,
    onCallClientClick: (String) -> Unit,
    onCompleteCutClick: (String) -> Unit,
    onAddWalkInClick: () -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
    onRefresh: () -> Unit = {},
    onClockToggleClick: () -> Unit = {},
    onDecrementWaitingClick: () -> Unit = {},
    onDismissQueueSheet: () -> Unit = {},
    onSeatQueueEntry: (com.business.haircut.warjenbarbershop.domain.model.QueueWaitingEntry) -> Unit = {},
    onRemoveQueueEntry: (String) -> Unit = {},
    clientsContent: @Composable () -> Unit = { TabPlaceholderContent(tab = AdminTab.CLIENTS) },
    metricsContent: @Composable () -> Unit = { TabPlaceholderContent(tab = AdminTab.METRICS) },
    shopContent: @Composable () -> Unit = { TabPlaceholderContent(tab = AdminTab.SHOP) },
    onDismissWalkIn: () -> Unit = {},
    onConfirmWalkIn: (String, String, String) -> Unit = { _, _, _ -> },
    onDismissCheckout: () -> Unit = {},
    onConfirmPayment: (String, Double, String) -> Unit = { _, _, _ -> },
    onStartHaircutClick: (String) -> Unit = {},
    onCalendarDateSelected: (String) -> Unit = {},
    onNoteChanged: (String, String) -> Unit = { _, _ -> },
    stationSettingsContent: @Composable () -> Unit = {},
    roleManagementContent: @Composable () -> Unit = {},
    galleryContent: @Composable () -> Unit = {},
    cutStyles: List<String> = emptyList()
) {
    if (uiState.showGallery) {
        galleryContent()
        return
    }
    if (uiState.showRoleManagement) {
        roleManagementContent()
        return
    }
    if (uiState.showStationSettings) {
        stationSettingsContent()
        return
    }
    if (uiState.showQueueSheet) {
        WalkInQueueSheet(
            entries = uiState.queueEntries,
            waitingCount = uiState.waitingInLounge,
            onSeatEntry = onSeatQueueEntry,
            onRemoveEntry = onRemoveQueueEntry,
            onDismiss = onDismissQueueSheet
        )
    }
    if (uiState.showWalkInSheet) {
        QuickWalkInSheet(
            prefillName = uiState.walkInPrefillName,
            prefillCutStyle = uiState.walkInPrefillCutStyle,
            cutStyles = cutStyles,
            onConfirmClient = onConfirmWalkIn,
            onDismiss = onDismissWalkIn
        )
    }
    uiState.checkoutSlot?.let { activeSlot ->
        CheckoutSettleSheet(
            slot = activeSlot,
            onConfirmPayment = onConfirmPayment,
            onDismiss = onDismissCheckout
        )
    }
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(WarJenColors.Obsidian)
            .systemBarsPadding()
    ) {
        val isExpandedTablet = maxWidth >= 840.dp
        val isMediumTablet = maxWidth >= 600.dp

        if (isExpandedTablet) {
            ExpandedAdminLayout(
                uiState = uiState,
                onDateSelected = onDateSelected,
                onTabSelected = onTabSelected,
                onCallClientClick = onCallClientClick,
                onCompleteCutClick = onCompleteCutClick,
                onAddWalkInClick = onAddWalkInClick,
                onSignOutClick = onSignOutClick,
                onDismissWalkIn = {},
                clientsContent = clientsContent,
                metricsContent = metricsContent,
                shopContent = shopContent,
                onStartHaircutClick = onStartHaircutClick,
                onCalendarDateSelected = onCalendarDateSelected,
                onNoteChanged = onNoteChanged,
                onClockToggleClick = onClockToggleClick,
                onDecrementWaitingClick = onDecrementWaitingClick
            )
        } else {
            Scaffold(
                containerColor = WarJenColors.Obsidian,
                floatingActionButton = {
                    if (uiState.selectedTab == AdminTab.AGENDA) {
                        AdminPlusFab(onClick = onAddWalkInClick, modifier = Modifier.spotlightTarget("admin_add_walkin"))
                    }
                },
                bottomBar = {
                    AdminBottomBar(selectedTab = uiState.selectedTab, onTabSelected = onTabSelected, metricsLabel = if (uiState.canManageRoles) "My Sales" else "Sales")
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    when (uiState.selectedTab) {
                        AdminTab.CLIENTS -> clientsContent()
                        AdminTab.METRICS -> metricsContent()
                        AdminTab.SHOP -> shopContent()
                        AdminTab.AGENDA -> Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(if (isMediumTablet) Modifier.widthIn(max = 680.dp) else Modifier)
                                    .padding(horizontal = 24.dp, vertical = 12.dp)
                            ) {
                                AdminTopBar(
                                    shopName = uiState.shopName,
                                    chairSubtitle = uiState.chairSubtitle,
                                    onQuickAddClick = onAddWalkInClick,
                                    onSignOutClick = onSignOutClick,
                                    waitingInLounge = uiState.waitingInLounge,
                                    isClockedIn = uiState.isClockedIn,
                                    onClockToggleClick = onClockToggleClick,
                                    onDecrementWaitingClick = onDecrementWaitingClick
                                )
                            }
                            AdminAgendaPullList(
                                uiState = uiState,
                                isMediumTablet = isMediumTablet,
                                onRefresh = onRefresh,
                                onDateSelected = onDateSelected,
                                onCalendarDateSelected = onCalendarDateSelected,
                                onCallClientClick = onCallClientClick,
                                onCompleteCutClick = onCompleteCutClick,
                                onStartHaircutClick = onStartHaircutClick,
                                onNoteChanged = onNoteChanged,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Phone", widthDp = 412, heightDp = 915, showBackground = true)
@Preview(name = "Tablet Landscape", widthDp = 1280, heightDp = 800, showBackground = true)
@Composable
private fun AdminHomeScreenPreview() {
    WarJenBarbershopTheme {
        AdminHomeScreen(
            uiState = AdminHomeUiState(),
            onDateSelected = {},
            onTabSelected = {},
            onCallClientClick = {},
            onCompleteCutClick = {},
            onAddWalkInClick = {},
            onSignOutClick = {}
        )
    }
}
