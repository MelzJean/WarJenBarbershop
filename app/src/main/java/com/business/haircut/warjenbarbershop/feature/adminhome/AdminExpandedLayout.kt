package com.business.haircut.warjenbarbershop.feature.adminhome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.core.designsystem.spotlightTarget

@Composable
internal fun ExpandedAdminLayout(
    uiState: AdminHomeUiState,
    onDateSelected: (DateFilter) -> Unit,
    onTabSelected: (AdminTab) -> Unit,
    onCallClientClick: (String) -> Unit,
    onCompleteCutClick: (String) -> Unit,
    onAddWalkInClick: () -> Unit,
    onSignOutClick: () -> Unit,
    clientsContent: @Composable () -> Unit,
    metricsContent: @Composable () -> Unit,
    shopContent: @Composable () -> Unit,
    onDismissWalkIn: () -> Unit = {},
    onStartHaircutClick: (String) -> Unit = {},
    onCalendarDateSelected: (String) -> Unit = {},
    onNoteChanged: (String, String) -> Unit = { _, _ -> },
    onClockToggleClick: () -> Unit = {},
    onDecrementWaitingClick: () -> Unit = {}
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxSize()) {
            AdminNavigationRail(
                selectedTab = uiState.selectedTab,
                onTabSelected = onTabSelected,
                metricsLabel = if (uiState.canManageRoles) "My Sales" else "Sales"
            )
            when (uiState.selectedTab) {
                AdminTab.CLIENTS -> Box(modifier = Modifier.weight(1f).fillMaxHeight()) { clientsContent() }
                AdminTab.METRICS -> Box(modifier = Modifier.weight(1f).fillMaxHeight()) { metricsContent() }
                AdminTab.SHOP -> Box(modifier = Modifier.weight(1f).fillMaxHeight()) { shopContent() }
                AdminTab.AGENDA -> {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(horizontal = 32.dp, vertical = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(32.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(0.42f),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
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
                            MetricSnapshotRow(uiState = uiState)
                            Box(modifier = Modifier.spotlightTarget("admin_date_filter")) {
                                DateFilterChipsRow(selectedDate = uiState.selectedDate, onDateSelected = onDateSelected)
                            }
                            if (uiState.selectedDate == DateFilter.VIEW_CALENDAR) {
                                AdminCalendarSection(
                                    selectedDateLabel = uiState.selectedCalendarDate,
                                    bookingCountsByDate = uiState.bookingCountsByDate,
                                    onCalendarDateSelected = onCalendarDateSelected
                                )
                            }
                            uiState.statusMessage?.let { msg ->
                                Text(text = msg, color = WarJenColors.AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                        LazyColumn(
                            modifier = Modifier.weight(0.58f).fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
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
        if (uiState.selectedTab == AdminTab.AGENDA) {
            AdminPlusFab(
                onClick = onAddWalkInClick,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp)
            )
        }
    }
}
