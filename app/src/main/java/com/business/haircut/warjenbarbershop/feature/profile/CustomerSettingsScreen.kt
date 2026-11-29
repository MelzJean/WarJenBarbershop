package com.business.haircut.warjenbarbershop.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsAboutSection
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsArrowRow
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsDivider
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsSectionGroup
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsToggleRow
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsTopBar
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.core.platform.ExternalAppLauncher
import com.business.haircut.warjenbarbershop.ui.theme.WarJenBarbershopTheme

@Composable
fun CustomerSettingsScreen(
    settings: CustomerSettingsState,
    statusMessage: String?,
    onBackClick: () -> Unit,
    onToggleAppointmentReminders: () -> Unit,
    onToggleSmsUpdates: () -> Unit,
    onToggleQueueAlerts: () -> Unit,
    onToggleCalendarSync: () -> Unit,
    onToggleBiometricPay: () -> Unit,
    onClearCacheClick: () -> Unit,
    onActionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onToggleFormulaSharing: () -> Unit = {},
    onDismissClearCache: () -> Unit = {},
    onConfirmClearCache: () -> Unit = {},
    onRequestDeleteAccount: () -> Unit = {},
    onDismissDeleteAccount: () -> Unit = {},
    onConfirmDeleteAccount: () -> Unit = {},
    onReplayTour: () -> Unit = {},
    setupId: String = ""
) {
    if (settings.showClearCacheDialog) {
        ClearCacheDialog(onConfirm = onConfirmClearCache, onDismiss = onDismissClearCache)
    }
    if (settings.showDeleteAccountDialog) {
        DeleteAccountDialog(onConfirm = onConfirmDeleteAccount, onDismiss = onDismissDeleteAccount)
    }
    BoxWithConstraints(
        modifier = modifier.fillMaxSize().background(WarJenColors.Obsidian),
        contentAlignment = Alignment.TopCenter
    ) {
        val isExpandedTablet = maxWidth >= 840.dp
        val isMediumTablet = maxWidth >= 600.dp

        if (isExpandedTablet) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SettingsTopBar("Settings", onBackClick = onBackClick)
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(0.5f).fillMaxHeight().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AlertsGroup(settings, onToggleAppointmentReminders, onToggleSmsUpdates, onToggleQueueAlerts)
                        PreferencesGroup(settings, onToggleCalendarSync, onToggleBiometricPay, onActionClick)
                    }
                    Column(
                        modifier = Modifier.weight(0.5f).fillMaxHeight().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        PrivacyGroup(settings, onToggleFormulaSharing, onClearCacheClick, onActionClick)
                        SettingsAboutSection(onReplayTour = onReplayTour, setupId = setupId)
                        DeleteAccountBar(onClick = onRequestDeleteAccount)
                        statusMessage?.let { Text(it, color = WarJenColors.AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Medium) }
                        SettingsFootnote()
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
                    SettingsTopBar("Settings", onBackClick = onBackClick)
                }
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .then(if (isMediumTablet) Modifier.widthIn(max = 680.dp) else Modifier)
                            .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AlertsGroup(settings, onToggleAppointmentReminders, onToggleSmsUpdates, onToggleQueueAlerts)
                    PreferencesGroup(settings, onToggleCalendarSync, onToggleBiometricPay, onActionClick)
                    PrivacyGroup(settings, onToggleFormulaSharing, onClearCacheClick, onActionClick)
                    SettingsAboutSection(onReplayTour = onReplayTour, setupId = setupId)
                    DeleteAccountBar(onClick = onRequestDeleteAccount)
                    statusMessage?.let { Text(it, color = WarJenColors.AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Medium) }
                    SettingsFootnote()
                    Spacer(modifier = Modifier.height(16.dp))
                }
                }
            }
        }
    }
}

@Composable
private fun AlertsGroup(
    s: CustomerSettingsState,
    onReminders: () -> Unit,
    onSms: () -> Unit,
    onQueue: () -> Unit
) {
    SettingsSectionGroup("CUT REMINDERS & ALERTS") {
        SettingsToggleRow("Appointment Reminders", "Push notification 2 hours prior to cut", s.appointmentReminders, onReminders)
        SettingsDivider()
        SettingsToggleRow("SMS Booking Updates", "Direct text messages for schedule shifts", s.smsUpdates, onSms)
        SettingsDivider()
        SettingsToggleRow("Walk-in Queue Alerts", "Notify when wait time is under 15 mins", s.queueAlerts, onQueue)
    }
}

@Composable
private fun PreferencesGroup(
    s: CustomerSettingsState,
    onCal: () -> Unit,
    onBio: () -> Unit,
    onAction: (String) -> Unit
) {
    val context = LocalContext.current
    SettingsSectionGroup("BOOKING PREFERENCES") {
        SettingsToggleRow("Google Calendar Auto-Sync", "Automatically add booked slots to device", s.calendarAutoSync, onCal)
        SettingsDivider()
        SettingsArrowRow("Preferred Shop Location", s.preferredShop) {
            if (!ExternalAppLauncher.openMapsDirections(context, "https://maps.app.goo.gl/iGV5WRptYrmbpMCF8")) {
                onAction("Could not open Maps for shop location.")
            }
        }
        SettingsDivider()
        SettingsToggleRow("Biometric Checkout", "Require Fingerprint / Face Unlock at checkout", s.biometricCheckout, onBio)
    }
}

@Composable
private fun PrivacyGroup(
    s: CustomerSettingsState,
    onToggleSharing: () -> Unit,
    onClearCache: () -> Unit,
    onAction: (String) -> Unit
) {
    SettingsSectionGroup("DATA & PRIVACY") {
        SettingsToggleRow("Cut Formula Sharing", "Allow WarJen staff to view your cut notes", s.isFormulaPublic, onToggleSharing)
        SettingsDivider()
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text("Clear Local Cache", color = WarJenColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(s.cacheLabel, color = WarJenColors.TextSecondary, fontSize = 12.sp)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(WarJenColors.SurfaceLowest)
                    .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(4.dp))
                    .clickable(onClick = onClearCache)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text("Clear", color = WarJenColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        SettingsDivider()
        SettingsArrowRow("Cancellation Policy & Terms", "Read 2-hour free cancellation policy") { onAction("Free cancellation up to 2 hours prior.") }
    }
}

@Preview(name = "Phone", widthDp = 412, heightDp = 915, showBackground = true)
@Preview(name = "Tablet Landscape", widthDp = 1280, heightDp = 800, showBackground = true)
@Composable
private fun CustomerSettingsPreview() {
    WarJenBarbershopTheme {
        CustomerSettingsScreen(CustomerSettingsState(), null, {}, {}, {}, {}, {}, {}, {}, {})
    }
}
