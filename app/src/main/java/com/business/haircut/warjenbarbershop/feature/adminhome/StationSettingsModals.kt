package com.business.haircut.warjenbarbershop.feature.adminhome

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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.LockPinIcon
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenInputField
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenModalSheet

@Composable
internal fun BufferTimeSheet(
    onSelectBuffer: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val options = listOf(5, 10, 15)
    var selected by remember { mutableIntStateOf(10) }

    WarJenModalSheet(onDismissRequest = onDismiss) {
        Text("Station Clean Buffer", color = WarJenColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Auto-blocked sanitize time between appointments.", color = WarJenColors.TextSecondary, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(14.dp))
        options.forEach { mins ->
            val isSelected = mins == selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) WarJenColors.BorderSubtle else WarJenColors.SurfaceLowest)
                    .border(1.dp, if (isSelected) WarJenColors.AntiqueBrass else WarJenColors.BorderHairline, RoundedCornerShape(6.dp))
                    .clickable { selected = mins }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("$mins mins sanitize buffer", color = WarJenColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                if (isSelected) Text("Selected", color = WarJenColors.AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(WarJenColors.AntiqueBrass)
                .clickable { onSelectBuffer(selected) },
            contentAlignment = Alignment.Center
        ) {
            Text("Save Buffer ($selected mins)", color = WarJenColors.Obsidian, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun ChangeAccessPinSheet(
    onSavePin: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var showCurrentPin by remember { mutableStateOf(false) }
    var showNewPin by remember { mutableStateOf(false) }

    WarJenModalSheet(onDismissRequest = onDismiss) {
        Text("Change Access PIN", color = WarJenColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        WarJenInputField(
            label = "CURRENT PIN",
            value = currentPin,
            onValueChange = { currentPin = it.filter(Char::isDigit) },
            placeholder = "Enter current PIN",
            leadingIcon = { LockPinIcon() },
            isPassword = true,
            isPasswordVisible = showCurrentPin,
            onTogglePasswordVisibility = { showCurrentPin = !showCurrentPin },
            keyboardType = KeyboardType.NumberPassword
        )
        Spacer(modifier = Modifier.height(12.dp))
        WarJenInputField(
            label = "NEW 6-DIGIT PIN",
            value = newPin,
            onValueChange = { newPin = it.filter(Char::isDigit).take(6) },
            placeholder = "6-digit PIN",
            leadingIcon = { LockPinIcon() },
            isPassword = true,
            isPasswordVisible = showNewPin,
            onTogglePasswordVisibility = { showNewPin = !showNewPin },
            keyboardType = KeyboardType.NumberPassword
        )
        Spacer(modifier = Modifier.height(18.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(WarJenColors.AntiqueBrass)
                .clickable { onSavePin(newPin) },
            contentAlignment = Alignment.Center
        ) {
            Text("Update Station PIN", color = WarJenColors.Obsidian, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun PairNfcReaderSheet(
    onPairDevice: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val devices = listOf("WarJen POS #01 (BLE)", "Stripe Reader M2")
    WarJenModalSheet(onDismissRequest = onDismiss) {
        Text("Pair NFC Tap-to-Pay Reader", color = WarJenColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Select a nearby Bluetooth terminal to pair with Chair 01.", color = WarJenColors.TextSecondary, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(14.dp))
        devices.forEach { device ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(WarJenColors.SurfaceLowest)
                    .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(6.dp))
                    .clickable { onPairDevice(device) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(device, color = WarJenColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text("Pair →", color = WarJenColors.AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun StationSignOutActions(
    isClockedIn: Boolean,
    onEndShiftClick: () -> Unit,
    onSignOutClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = if (isClockedIn) "End station shift" else "Shift ended (clocked out)",
            color = if (isClockedIn) WarJenColors.AntiqueBrass else WarJenColors.TextMuted,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().clickable(onClick = onEndShiftClick).padding(vertical = 8.dp)
        )
        Text(
            text = "Sign out of app",
            color = WarJenColors.ErrorBorder,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().clickable(onClick = onSignOutClick).padding(vertical = 8.dp)
        )
    }
}
