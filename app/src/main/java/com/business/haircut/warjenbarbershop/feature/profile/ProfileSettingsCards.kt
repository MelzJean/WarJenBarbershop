package com.business.haircut.warjenbarbershop.feature.profile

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors

@Composable
internal fun PaymentPreferencesCard(
    uiState: ProfileUiState,
    onPaymentClick: () -> Unit,
    onToggleReminders: () -> Unit,
    onChangeShopClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "PAYMENT & NOTIFICATIONS",
            color = WarJenColors.TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(WarJenColors.SurfaceSlate)
                .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Default Payment", color = WarJenColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = uiState.paymentMethodText, color = WarJenColors.TextSecondary, fontSize = 12.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(WarJenColors.SurfaceLowest)
                        .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(4.dp))
                        .clickable(onClick = onPaymentClick)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(text = "Cash", color = WarJenColors.TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 1.dp, color = WarJenColors.BorderSubtle)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Cut Reminders", color = WarJenColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = "2 hours prior via Push & SMS", color = WarJenColors.TextSecondary, fontSize = 12.sp)
                }
                Box(
                    modifier = Modifier
                        .size(width = 44.dp, height = 24.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (uiState.remindersEnabled) WarJenColors.AntiqueBrass else WarJenColors.BorderSubtle)
                        .clickable(onClick = onToggleReminders)
                        .padding(horizontal = 3.dp),
                    contentAlignment = if (uiState.remindersEnabled) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(if (uiState.remindersEnabled) WarJenColors.Obsidian else WarJenColors.TextMuted)
                    )
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 1.dp, color = WarJenColors.BorderSubtle)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = WarJenColors.TextPrimary, fontWeight = FontWeight.Medium)) { append("Primary Shop: ") }
                        withStyle(SpanStyle(color = WarJenColors.TextPrimary, fontWeight = FontWeight.Bold)) { append(uiState.primaryShopName) }
                    },
                    fontSize = 13.sp
                )
                Text(
                    text = "Change →",
                    color = WarJenColors.AntiqueBrass,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable(onClick = onChangeShopClick)
                )
            }
        }
    }
}

@Composable
internal fun SystemAndStaffCard(
    onOpenSettingsClick: () -> Unit = {},
    onSwitchToStaffPortal: () -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSignOutDialog by remember { mutableStateOf(false) }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            containerColor = WarJenColors.SurfaceSlate,
            title = { Text("Sign out of this device?", color = WarJenColors.ErrorBorder, fontWeight = FontWeight.Bold) },
            text = { Text("You’ll enter your name again. Keep your Setup ID if staff access was set up.", color = WarJenColors.TextSecondary, fontSize = 13.sp) },
            confirmButton = {
                TextButton(onClick = { showSignOutDialog = false; onSignOutClick() }) {
                    Text("Sign Out", color = WarJenColors.ErrorBorder, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { showSignOutDialog = false }) { Text("Cancel", color = WarJenColors.TextSecondary) } }
        )
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("SYSTEM & ACCOUNT", color = WarJenColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                .background(WarJenColors.SurfaceSlate).border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenSettingsClick),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("App & Notification Settings", color = WarJenColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("→", color = WarJenColors.TextMuted, fontSize = 16.sp)
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 1.dp, color = WarJenColors.BorderSubtle)
            Row(
                modifier = Modifier.fillMaxWidth().clickable { showSignOutDialog = true },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Sign out of this device", color = WarJenColors.ErrorBorder, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("→", color = WarJenColors.ErrorBorder, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
