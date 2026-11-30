package com.business.haircut.warjenbarbershop.feature.staffauth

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.UserIdIcon
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenInputField

@Composable
internal fun StaffLoginForm(
    uiState: StaffLoginUiState,
    onFirstNameChanged: (String) -> Unit,
    onLastNameChanged: (String) -> Unit,
    onQuickNameContinueClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var copiedSetupId by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        WarJenInputField(
            label = "FIRST NAME",
            value = uiState.firstName,
            onValueChange = onFirstNameChanged,
            placeholder = "Enter your first name",
            leadingIcon = { UserIdIcon() }
        )
        Spacer(modifier = Modifier.height(16.dp))
        WarJenInputField(
            label = "LAST NAME",
            value = uiState.lastName,
            onValueChange = onLastNameChanged,
            placeholder = "Enter your last name",
            leadingIcon = { UserIdIcon() }
        )
        uiState.statusMessage?.let { message ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = message, color = WarJenColors.AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(modifier = Modifier.height(20.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(WarJenColors.AntiqueBrass)
                .clickable(enabled = !uiState.isCheckingName, onClick = onQuickNameContinueClick),
            contentAlignment = Alignment.Center
        ) {
            if (uiState.isCheckingName) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = WarJenColors.Obsidian)
                    Text("Checking...", color = WarJenColors.Obsidian, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Text("Continue", color = WarJenColors.Obsidian, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
        if (uiState.setupId.isNotBlank()) {
            Spacer(modifier = Modifier.height(14.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(WarJenColors.SurfaceSlate)
                    .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
                    .clickable {
                        clipboard.setText(AnnotatedString(uiState.setupId))
                        copiedSetupId = true
                    }
                    .padding(12.dp)
            ) {
                Text("Setup ID", color = WarJenColors.AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    "Your Setup ID — send this to the shop owner to set up staff access. Tap to copy.",
                    color = WarJenColors.TextSecondary,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(uiState.setupId, color = WarJenColors.TextPrimary, fontSize = 11.sp)
                if (copiedSetupId) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("Copied to clipboard.", color = WarJenColors.AntiqueBrass, fontSize = 11.sp)
                }
            }
        } else {
            Spacer(modifier = Modifier.height(12.dp))
            if (uiState.deviceId.isNotBlank()) {
                Text(
                    text = "Device ID: ${uiState.deviceId} • Locked to one name per device",
                    color = WarJenColors.TextSecondary,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
            Text(
                text = "Need staff access? Enter your name and continue, then copy your Setup ID in Profile → Settings and send it to the shop owner.",
                color = WarJenColors.TextMuted,
                fontSize = 11.sp
            )
        }
    }
}
