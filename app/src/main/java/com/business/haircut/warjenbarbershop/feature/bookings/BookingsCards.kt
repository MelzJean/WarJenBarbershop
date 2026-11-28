package com.business.haircut.warjenbarbershop.feature.bookings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors

@Composable
internal fun BookingsHeaderAndTabs(
    selectedSegment: BookingSegment,
    onSegmentSelected: (BookingSegment) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(text = "My Bookings", color = WarJenColors.TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Manage schedule & view cut formulas",
            color = WarJenColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BookingSegment.entries.forEach { segment ->
                val selected = segment == selectedSegment
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) WarJenColors.BorderSubtle else WarJenColors.SurfaceLow)
                        .border(
                            width = 1.dp,
                            color = if (selected) WarJenColors.AntiqueBrass else WarJenColors.BorderHairline,
                            shape = RoundedCornerShape(6.dp)
                        )
                        .clickable { onSegmentSelected(segment) }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = segment.label,
                        color = if (selected) WarJenColors.AntiqueBrass else WarJenColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
internal fun HeroAppointmentCard(
    booking: UpcomingBooking,
    onDirectionsClick: () -> Unit,
    onRescheduleClick: () -> Unit,
    onAddToCalendarClick: () -> Unit,
    modifier: Modifier = Modifier,
    onRateBarberClick: () -> Unit = {}
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = if (booking.isCompletedAwaitingRating) "HAIRCUT COMPLETED" else "CONFIRMED APPOINTMENT",
            color = WarJenColors.AntiqueBrass,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(WarJenColors.SurfaceSlate)
                .border(1.dp, WarJenColors.AntiqueBrass, RoundedCornerShape(8.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(WarJenColors.BorderSubtle)
                    .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(WarJenColors.AntiqueBrass))
                Text(
                    text = booking.countdownLabel,
                    color = WarJenColors.AntiqueBrass,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = booking.dateTimeText, color = WarJenColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = booking.serviceSummary, color = WarJenColors.TextSecondary, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(WarJenColors.BorderSubtle)
                        .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = booking.barberInitials, color = WarJenColors.AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(text = booking.barberName, color = WarJenColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = booking.barberRole, color = WarJenColors.TextSecondary, fontSize = 11.sp)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(WarJenColors.SurfaceLowest)
                    .border(1.dp, WarJenColors.BorderSubtle, RoundedCornerShape(6.dp))
                    .clickable(onClick = onDirectionsClick)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(text = booking.shopName, color = WarJenColors.TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Text(text = booking.shopAddress, color = WarJenColors.TextMuted, fontSize = 11.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (booking.isCompletedAwaitingRating) {
                if (booking.barberNote.isNotBlank()) {
                    Text(
                        text = "Barber note: ${booking.barberNote}",
                        color = WarJenColors.TextSecondary,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(WarJenColors.AntiqueBrass)
                        .clickable(onClick = onRateBarberClick),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "☆☆☆☆☆ Rate Barber", color = WarJenColors.Obsidian, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(WarJenColors.BorderSubtle)
                            .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(6.dp))
                            .clickable(onClick = onRescheduleClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Reschedule", color = WarJenColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(WarJenColors.AntiqueBrass)
                            .clickable(onClick = onAddToCalendarClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Add to Calendar", color = WarJenColors.Obsidian, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
