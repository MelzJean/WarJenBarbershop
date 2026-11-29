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
    takenTimesByBarber: Map<String, List<String>> = emptyMap(),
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
    val barbers = remember(availableBarbers) { availableBarbers.map { it.trim() }.filter { it.isNotBlank() }.distinct() }
    val hasBarbers = barbers.isNotEmpty()
    val steps = remember(hasBarbers) {
        if (hasBarbers) listOf("Select Service", "Select Barber", "Now or Schedule", "Confirm Booking")
        else listOf("Select Service", "Now or Schedule", "Confirm Booking")
    }

    var stepIndex by remember { mutableIntStateOf(0) }
    val safeIndex = stepIndex.coerceIn(0, steps.lastIndex)
    val stepTitle = steps[safeIndex]
    var selectedService by remember(initialService, services) {
        mutableStateOf(
            if (initialService.isBlank()) services.first()
            else services.firstOrNull { it.contains(initialService.substringBefore("•").trim(), ignoreCase = true) } ?: services.first()
        )
    }
    var selectedBarber by remember(initialBarber, barbers) {
        mutableStateOf(
            if (barbers.isEmpty()) ""
            else barbers.firstOrNull { it.equals(initialBarber, ignoreCase = true) } ?: barbers.first()
        )
    }
    var selectedSlot by remember { mutableStateOf("Now (Walk-In)") }
    var isSlotAvailable by remember { mutableStateOf(true) }
    val activeTakenTimes = remember(selectedBarber, takenTimes, takenTimesByBarber) {
        if (selectedBarber.isNotBlank()) {
            takenTimesByBarber[selectedBarber.trim().lowercase()]
                ?: if (takenTimesByBarber.isEmpty()) takenTimes else emptyList()
        } else takenTimes
    }

    WarJenModalSheet(onDismissRequest = onDismiss) {
        Text("Book Appointment • Step ${safeIndex + 1} of ${steps.size}", color = WarJenColors.AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(stepTitle, color = WarJenColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(14.dp))

        when (stepTitle) {
            "Select Service" -> services.forEach { svc -> BookingOptionRow(svc, svc == selectedService) { selectedService = svc } }
            "Select Barber" -> barbers.forEach { barber -> BookingOptionRow(barber, barber == selectedBarber) { selectedBarber = barber } }
            "Now or Schedule" -> BookingScheduleStep(
                takenTimes = activeTakenTimes,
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
                if (selectedBarber.isNotBlank()) {
                    Text("Barber: $selectedBarber", color = WarJenColors.TextSecondary, fontSize = 12.sp)
                } else {
                    Text("No barber is available right now. Please try again later.", color = WarJenColors.ErrorBorder, fontSize = 12.sp)
                }
                Text(selectedSlot, color = WarJenColors.AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (safeIndex > 0) {
                Box(
                    modifier = Modifier
                        .weight(0.35f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(WarJenColors.BorderSubtle)
                        .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
                        .clickable { stepIndex = (safeIndex - 1).coerceAtLeast(0) },
                    contentAlignment = Alignment.Center
                ) { Text("Back", color = WarJenColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
            }
            val canContinue = when (stepTitle) {
                "Now or Schedule" -> isSlotAvailable
                "Confirm Booking" -> hasBarbers && selectedBarber.isNotBlank()
                else -> true
            }
            Box(
                modifier = Modifier
                    .weight(if (safeIndex > 0) 0.65f else 1f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (canContinue) WarJenColors.AntiqueBrass else WarJenColors.BorderSubtle)
                    .clickable(enabled = canContinue) {
                        if (safeIndex < steps.lastIndex) stepIndex = safeIndex + 1
                        else onAuthorizePayment(selectedService, selectedBarber, selectedSlot)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (safeIndex < steps.lastIndex) "Continue" else "Confirm Booking — Pay at Shop",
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
