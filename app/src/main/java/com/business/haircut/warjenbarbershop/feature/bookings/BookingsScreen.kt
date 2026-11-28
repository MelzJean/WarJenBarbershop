package com.business.haircut.warjenbarbershop.feature.bookings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.ui.theme.WarJenBarbershopTheme

@Composable
fun BookingsScreen(
    uiState: BookingsUiState,
    onSegmentSelected: (BookingSegment) -> Unit,
    onDirectionsClick: () -> Unit,
    onRescheduleClick: () -> Unit,
    onAddToCalendarClick: () -> Unit,
    onRebookClick: (PastBookingItem) -> Unit,
    modifier: Modifier = Modifier,
    onDismissReschedule: () -> Unit = {},
    onConfirmReschedule: (String) -> Unit = {},
    onCancelBookingClick: () -> Unit = {},
    onRateClick: (PastBookingItem) -> Unit = {},
    onRateUpcomingClick: (UpcomingBooking) -> Unit = {},
    onDismissRating: () -> Unit = {},
    onSubmitRating: (String, Int) -> Unit = { _, _ -> }
) {
    uiState.ratingTarget?.let { target ->
        RateBarberSheet(
            item = target,
            onSubmitRating = onSubmitRating,
            onDismiss = onDismissRating
        )
    }
    if (uiState.showRescheduleSheet && uiState.upcoming != null) {
        RescheduleBookingSheet(
            currentDateTime = uiState.upcoming.dateTimeText,
            onConfirmSlot = onConfirmReschedule,
            onCancelBooking = onCancelBookingClick,
            onDismiss = onDismissReschedule
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(WarJenColors.Obsidian),
        contentAlignment = Alignment.TopCenter
    ) {
        val isExpandedTablet = maxWidth >= 840.dp
        val isMediumTablet = maxWidth >= 600.dp

        if (isExpandedTablet) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                BookingsHeaderAndTabs(uiState.selectedSegment, onSegmentSelected)
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.48f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        uiState.upcoming?.let { upcoming ->
                            HeroAppointmentCard(upcoming, onDirectionsClick, onRescheduleClick, onAddToCalendarClick, onRateBarberClick = { onRateUpcomingClick(upcoming) })
                        } ?: EmptyBookingsNotice("No upcoming appointments.")
                        uiState.statusMessage?.let { msg ->
                            Text(text = msg, color = WarJenColors.AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    Column(
                        modifier = Modifier
                            .weight(0.52f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (uiState.pastBookings.isNotEmpty()) {
                            PastBookingsSection(items = uiState.pastBookings, onRebookClick = onRebookClick, onRateClick = onRateClick)
                        } else {
                            EmptyBookingsNotice("No past cuts logged yet.")
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (isMediumTablet) Modifier.widthIn(max = 680.dp) else Modifier)
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    BookingsHeaderAndTabs(uiState.selectedSegment, onSegmentSelected)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .then(if (isMediumTablet) Modifier.widthIn(max = 680.dp) else Modifier)
                            .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        if (uiState.selectedSegment == BookingSegment.UPCOMING) {
                        uiState.upcoming?.let { upcoming ->
                            HeroAppointmentCard(upcoming, onDirectionsClick, onRescheduleClick, onAddToCalendarClick, onRateBarberClick = { onRateUpcomingClick(upcoming) })
                        } ?: EmptyBookingsNotice("No upcoming appointments.")
                    }
                    if (uiState.pastBookings.isNotEmpty()) {
                        PastBookingsSection(items = uiState.pastBookings, onRebookClick = onRebookClick, onRateClick = onRateClick)
                    } else if (uiState.selectedSegment == BookingSegment.PAST_HISTORY) {
                        EmptyBookingsNotice("No past cuts logged yet.")
                    }
                    uiState.statusMessage?.let { msg ->
                        Text(text = msg, color = WarJenColors.AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
                }
            }
        }
    }
}

@Composable
private fun EmptyBookingsNotice(text: String) {
    Text(
        text = text,
        color = WarJenColors.TextSecondary,
        fontSize = 13.sp,
        modifier = Modifier.padding(vertical = 12.dp)
    )
}

@Preview(name = "Phone", widthDp = 412, heightDp = 915, showBackground = true)
@Preview(name = "Tablet Landscape", widthDp = 1280, heightDp = 800, showBackground = true)
@Composable
private fun BookingsScreenPreview() {
    WarJenBarbershopTheme {
        BookingsScreen(
            uiState = BookingsUiState(),
            onSegmentSelected = {},
            onDirectionsClick = {},
            onRescheduleClick = {},
            onAddToCalendarClick = {},
            onRebookClick = {}
        )
    }
}
