package com.business.haircut.warjenbarbershop.feature.bookings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun BookingScheduleStep(
    takenTimes: List<String>,
    onSlotChanged: (String) -> Unit
) {
    var isNow by remember { mutableStateOf(true) }
    var selectedDateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    val times = listOf("09:00 AM", "10:30 AM", "01:00 PM", "02:30 PM", "04:00 PM", "05:30 PM")
    val availableTimes = remember(takenTimes) {
        times.filterNot { t -> takenTimes.any { it.contains(t, ignoreCase = true) } }.ifEmpty { times }
    }
    var selectedTime by remember(availableTimes) { mutableStateOf(availableTimes.first()) }
    val formattedDate = remember(selectedDateMillis) {
        SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date(selectedDateMillis))
    }

    LaunchedEffect(isNow, formattedDate, selectedTime) {
        onSlotChanged(if (isNow) "Now (Walk-In)" else "$formattedDate • $selectedTime")
    }

    if (showDatePicker) {
        val todayStart = remember { System.currentTimeMillis() - 86_400_000L }
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDateMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= todayStart
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            colors = DatePickerDefaults.colors(containerColor = WarJenColors.SurfaceSlate),
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { selectedDateMillis = it }
                    showDatePicker = false
                }) { Text("Confirm", color = WarJenColors.AntiqueBrass, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel", color = WarJenColors.TextSecondary) }
            }
        ) {
            DatePicker(
                state = pickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = WarJenColors.SurfaceSlate,
                    titleContentColor = WarJenColors.TextPrimary,
                    headlineContentColor = WarJenColors.AntiqueBrass,
                    weekdayContentColor = WarJenColors.TextSecondary,
                    dayContentColor = WarJenColors.TextPrimary,
                    selectedDayContainerColor = WarJenColors.AntiqueBrass,
                    selectedDayContentColor = WarJenColors.Obsidian,
                    todayContentColor = WarJenColors.AntiqueBrass,
                    todayDateBorderColor = WarJenColors.AntiqueBrass
                )
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ModePill("Now", isNow, Modifier.weight(1f)) { isNow = true }
            ModePill("Schedule", !isNow, Modifier.weight(1f)) { isNow = false }
        }
        if (!isNow) {
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(WarJenColors.SurfaceLowest)
                    .border(1.dp, WarJenColors.AntiqueBrass, RoundedCornerShape(8.dp))
                    .clickable { showDatePicker = true }
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Date: $formattedDate", color = WarJenColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Pick Date", color = WarJenColors.AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                availableTimes.forEach { t ->
                    val selected = t == selectedTime
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (selected) WarJenColors.DevBadgeBg else WarJenColors.SurfaceLowest)
                            .border(1.dp, if (selected) WarJenColors.AntiqueBrass else WarJenColors.BorderSubtle, RoundedCornerShape(6.dp))
                            .clickable { selectedTime = t }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(t, color = if (selected) WarJenColors.AntiqueBrass else WarJenColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ModePill(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) WarJenColors.DevBadgeBg else WarJenColors.SurfaceLowest)
            .border(1.dp, if (selected) WarJenColors.AntiqueBrass else WarJenColors.BorderSubtle, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (selected) WarJenColors.AntiqueBrass else WarJenColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}
