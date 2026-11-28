package com.business.haircut.warjenbarbershop.feature.bookings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenModalSheet

@Composable
internal fun RescheduleBookingSheet(
    currentDateTime: String,
    onConfirmSlot: (String) -> Unit,
    onCancelBooking: () -> Unit = {},
    onDismiss: () -> Unit
) {
    var selected by remember { mutableStateOf("Now (Walk-In)") }

    WarJenModalSheet(onDismissRequest = onDismiss) {
        Text("Reschedule or Cancel", color = WarJenColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Current: $currentDateTime", color = WarJenColors.TextSecondary, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(14.dp))
        BookingScheduleStep(takenTimes = emptyList(), onSlotChanged = { selected = it })
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .weight(0.38f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(WarJenColors.ErrorContainer)
                    .border(1.dp, WarJenColors.ErrorBorder, RoundedCornerShape(8.dp))
                    .clickable(onClick = onCancelBooking),
                contentAlignment = Alignment.Center
            ) {
                Text("Cancel Cut", color = WarJenColors.ErrorText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .weight(0.62f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(WarJenColors.AntiqueBrass)
                    .clickable { onConfirmSlot(selected) },
                contentAlignment = Alignment.Center
            ) {
                Text("Confirm New Time", color = WarJenColors.Obsidian, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun BookingOptionRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) WarJenColors.BorderSubtle else WarJenColors.SurfaceLowest)
            .border(1.dp, if (selected) WarJenColors.AntiqueBrass else WarJenColors.BorderHairline, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = if (selected) WarJenColors.TextPrimary else WarJenColors.TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        if (selected) Text("Selected", color = WarJenColors.AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}
