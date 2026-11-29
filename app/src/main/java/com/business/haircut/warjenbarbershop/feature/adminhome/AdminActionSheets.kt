package com.business.haircut.warjenbarbershop.feature.adminhome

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.LockPinIcon
import com.business.haircut.warjenbarbershop.core.designsystem.UserIdIcon
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenInputField
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenModalSheet
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun currentClockTime(): String =
    SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(Date())

@Composable
internal fun QuickWalkInSheet(
    prefillName: String,
    prefillCutStyle: String = "",
    cutStyles: List<String> = emptyList(),
    onConfirmClient: (name: String, serviceSummary: String, time: String) -> Unit,
    onDismiss: () -> Unit
) {
    var clientName by remember(prefillName) { mutableStateOf(prefillName) }
    var selectedCutStyle by remember(prefillCutStyle, cutStyles) {
        mutableStateOf(
            if (prefillCutStyle.isNotBlank() && cutStyles.any { it.equals(prefillCutStyle, ignoreCase = true) }) {
                cutStyles.first { it.equals(prefillCutStyle, ignoreCase = true) }
            } else ""
        )
    }
    var timeSlot by remember { mutableStateOf(currentClockTime()) }

    LaunchedEffect(Unit) {
        while (true) {
            timeSlot = currentClockTime()
            delay(1_000L)
        }
    }

    WarJenModalSheet(onDismissRequest = onDismiss) {
        Text("Quick Walk-In Logger", color = WarJenColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Add a walk-in or next appointment to Chair 01.", color = WarJenColors.TextSecondary, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(14.dp))
        WarJenInputField(
            label = "CLIENT NAME",
            value = clientName,
            onValueChange = { clientName = it },
            placeholder = "Enter customer name",
            leadingIcon = { UserIdIcon() }
        )
        if (cutStyles.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text("CUT STYLE (OPTIONAL)", color = WarJenColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SheetOptionChip(label = "None", selected = selectedCutStyle.isBlank(), onClick = { selectedCutStyle = "" })
                cutStyles.forEach { style ->
                    SheetOptionChip(label = style, selected = style == selectedCutStyle, onClick = { selectedCutStyle = style })
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text("TIME SLOT", color = WarJenColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(WarJenColors.SurfaceLowest)
                .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LockPinIcon()
            Text(text = timeSlot, color = WarJenColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.height(18.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(WarJenColors.AntiqueBrass)
                .clickable { onConfirmClient(clientName.ifBlank { "Walk-In Customer" }, selectedCutStyle, timeSlot) },
            contentAlignment = Alignment.Center
        ) {
            Text("Confirm Client", color = WarJenColors.Obsidian, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun CheckoutSettleSheet(
    slot: TimelineSlot.InChair,
    onConfirmPayment: (slotId: String, tipAmount: Double, method: String) -> Unit,
    onDismiss: () -> Unit
) {
    var tipInput by remember(slot.id) { mutableStateOf("") }
    val parsedTip = tipInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val total = slot.priceAmount + parsedTip

    WarJenModalSheet(onDismissRequest = onDismiss) {
        Text("Complete Cut & Settle Bill", color = WarJenColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text("${slot.clientName} • ${slot.serviceSummary}", color = WarJenColors.TextSecondary, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(14.dp))
        WarJenInputField(
            label = "TIP IN PESO (₱) • OPTIONAL",
            value = tipInput,
            onValueChange = { raw ->
                val filtered = raw.filter { it.isDigit() || it == '.' }
                if (filtered.count { it == '.' } <= 1) tipInput = filtered
            },
            placeholder = "0",
            keyboardType = KeyboardType.Number,
            leadingIcon = {
                Text("₱", color = WarJenColors.AntiqueBrass, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        )
        Spacer(modifier = Modifier.height(18.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(WarJenColors.AntiqueBrass)
                .clickable { onConfirmPayment(slot.id, parsedTip, "Cash") },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = String.format(Locale.US, "Log Cash Payment (₱%.2f)", total),
                color = WarJenColors.Obsidian,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SheetOptionChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) WarJenColors.BorderSubtle else WarJenColors.SurfaceLowest)
            .border(1.dp, if (selected) WarJenColors.AntiqueBrass else WarJenColors.BorderHairline, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = if (selected) WarJenColors.AntiqueBrass else WarJenColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}
