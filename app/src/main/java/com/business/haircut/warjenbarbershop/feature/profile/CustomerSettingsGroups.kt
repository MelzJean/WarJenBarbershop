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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsArrowRow
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsDivider
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsSectionGroup
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsToggleRow
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.core.platform.ExternalAppLauncher

@Composable
internal fun AlertsGroup(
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
internal fun PreferencesGroup(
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
internal fun PrivacyGroup(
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
