package com.business.haircut.warjenbarbershop.feature.bookings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
fun CustomerBookingFlowSheet(
    initialService: String,
    initialBarber: String,
    takenTimes: List<String> = emptyList(),
    availableBarbers: List<String> = emptyList(),
    availableServices: List<String> = emptyList(),
    onAuthorizePayment: (service: String, barber: String, slot: String) -> Unit,
    onDismiss: () -> Unit
) {
    val services = remember(initialService, availableServices) {
        val cleanInitial = initialService.substringBefore("•").trim()
        val catalog = availableServices.distinct()
        when {
            catalog.isNotEmpty() && (cleanInitial.isBlank() || catalog.any { it.contains(cleanInitial, ignoreCase = true) }) -> catalog
            cleanInitial.isNotBlank() -> listOf(initialService.trim()) + catalog
            else -> listOf("Barber Cut")
        }
    }
    val barbers = availableBarbers.ifEmpty { listOf("Any Available Barber") }

    var step by remember { mutableIntStateOf(1) }
    var selectedService by remember(initialService, services) {
        mutableStateOf(
            if (initialService.isBlank()) services.first()
            else services.firstOrNull { it.contains(initialService.substringBefore("•").trim(), ignoreCase = true) } ?: services.first()
        )
    }
    var selectedBarber by remember(initialBarber) {
        mutableStateOf(barbers.firstOrNull { it.equals(initialBarber, ignoreCase = true) } ?: barbers.first())
    }
    var selectedSlot by remember { mutableStateOf("Now (Walk-In)") }
    var isSlotAvailable by remember { mutableStateOf(true) }

    WarJenModalSheet(onDismissRequest = onDismiss) {
        Text("Book Appointment • Step $step of 4", color = WarJenColors.AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        val stepTitle = when (step) {
            1 -> "Select Service"
            2 -> "Select Barber"
            3 -> "Now or Schedule"
            else -> "Confirm Booking"
        }
        Text(stepTitle, color = WarJenColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(14.dp))

        when (step) {
            1 -> services.forEach { svc ->
                BookingOptionRow(svc, svc == selectedService) { selectedService = svc }
            }
            2 -> barbers.forEach { barber ->
                BookingOptionRow(barber, barber == selectedBarber) { selectedBarber = barber }
            }
            3 -> BookingScheduleStep(
                takenTimes = takenTimes,
                onSlotChanged = { selectedSlot = it },
                onSlotAvailabilityChanged = { isSlotAvailable = it }
            )
            else -> Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(WarJenColors.SurfaceLowest)
                    .border(1.dp, WarJenColors.BorderSubtle, RoundedCornerShape(8.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(selectedService, color = WarJenColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("Barber: $selectedBarber", color = WarJenColors.TextSecondary, fontSize = 12.sp)
                Text(selectedSlot, color = WarJenColors.AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (step > 1) {
                Box(
                    modifier = Modifier
                        .weight(0.35f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(WarJenColors.BorderSubtle)
                        .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
                        .clickable { step-- },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Back", color = WarJenColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            val canContinue = step != 3 || isSlotAvailable
            Box(
                modifier = Modifier
                    .weight(if (step > 1) 0.65f else 1f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (canContinue) WarJenColors.AntiqueBrass else WarJenColors.BorderSubtle)
                    .clickable(enabled = canContinue) {
                        if (step < 4) step++ else onAuthorizePayment(selectedService, selectedBarber, selectedSlot)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (step < 4) "Continue" else "Confirm Booking — Pay at Shop",
                    color = if (canContinue) WarJenColors.Obsidian else WarJenColors.TextMuted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun BookingConfirmedSheet(
    booking: UpcomingBooking,
    onAddToCalendarClick: () -> Unit,
    onDoneClick: () -> Unit
) {
    WarJenModalSheet(onDismissRequest = onDoneClick) {
        Text("BOOKING CONFIRMED", color = WarJenColors.AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(booking.dateTimeText, color = WarJenColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text("${booking.serviceSummary} • ${booking.barberName}", color = WarJenColors.TextSecondary, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(WarJenColors.BorderSubtle)
                    .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
                    .clickable(onClick = onAddToCalendarClick),
                contentAlignment = Alignment.Center
            ) {
                Text("Add to Calendar", color = WarJenColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(WarJenColors.AntiqueBrass)
                    .clickable(onClick = onDoneClick),
                contentAlignment = Alignment.Center
            ) {
                Text("Done", color = WarJenColors.Obsidian, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
