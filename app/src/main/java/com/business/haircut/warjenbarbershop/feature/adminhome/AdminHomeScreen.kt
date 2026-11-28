package com.business.haircut.warjenbarbershop.feature.adminhome

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
                    AdminBottomBar(selectedTab = uiState.selectedTab, onTabSelected = onTabSelected)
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
                            PullToRefreshBox(
                                isRefreshing = uiState.isRefreshing,
                                onRefresh = onRefresh,
                                modifier = Modifier.weight(1f).fillMaxWidth()
                            ) {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .then(if (isMediumTablet) Modifier.widthIn(max = 680.dp) else Modifier),
                                    contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                item(key = "metrics") { MetricSnapshotRow(uiState = uiState) }
                                item(key = "date-chips") {
                                    Box(modifier = Modifier.spotlightTarget("admin_date_filter")) {
                                        DateFilterChipsRow(selectedDate = uiState.selectedDate, onDateSelected = onDateSelected)
                                    }
                                }
                                if (uiState.selectedDate == DateFilter.VIEW_CALENDAR) {
                                    item(key = "calendar") {
                                        AdminCalendarSection(
                                            selectedDateLabel = uiState.selectedCalendarDate,
                                            bookingCountsByDate = uiState.bookingCountsByDate,
                                            onCalendarDateSelected = onCalendarDateSelected
                                        )
                                    }
                                }
                                uiState.statusMessage?.let { msg ->
                                    item(key = "status") {
                                        Text(text = msg, color = WarJenColors.AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                                items(items = uiState.slots, key = { it.id }) { slot ->
                                    TimelineSlotRow(
                                        slot = slot,
                                        onCallClick = onCallClientClick,
                                        onCompleteCutClick = onCompleteCutClick,
                                        onStartHaircutClick = onStartHaircutClick,
                                        onNoteChanged = onNoteChanged
                                    )
                                }
                                item(key = "bottom-spacer") { Spacer(modifier = Modifier.height(72.dp)) }
                            }
                        }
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
