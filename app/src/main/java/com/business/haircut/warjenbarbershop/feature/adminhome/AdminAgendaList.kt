package com.business.haircut.warjenbarbershop.feature.adminhome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.core.designsystem.spotlightTarget

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AdminAgendaPullList(
    uiState: AdminHomeUiState,
    isMediumTablet: Boolean,
    onRefresh: () -> Unit,
    onDateSelected: (DateFilter) -> Unit,
    onCalendarDateSelected: (String) -> Unit,
    onCallClientClick: (String) -> Unit,
    onCompleteCutClick: (String) -> Unit,
    onStartHaircutClick: (String) -> Unit,
    onNoteChanged: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxWidth()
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
