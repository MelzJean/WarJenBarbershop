package com.business.haircut.warjenbarbershop.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.BuildConfig

@Composable
fun SettingsAboutSection(
    modifier: Modifier = Modifier,
    onReplayTour: (() -> Unit)? = null,
    setupId: String = ""
) {
    var showQrDialog by remember { mutableStateOf(false) }
    var copiedSetupId by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    val releaseUrl = "https://github.com/MelzJean/WarJenBarbershop/releases/latest/download/app-release.apk"

    if (showQrDialog) {
        GithubReleaseQrDialog(releaseUrl = releaseUrl, onDismiss = { showQrDialog = false })
    }

    SettingsSectionGroup(title = "ABOUT", modifier = modifier) {
        SettingsInfoRow(label = "Developer", value = "Melanio Casipong")
        SettingsDivider()
        SettingsInfoRow(label = "App Version", value = "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
        SettingsDivider()
        SettingsArrowRow(
            title = "Want the App?",
            subtitle = "QR code to download APK from GitHub",
            onClick = { showQrDialog = true }
        )
        if (onReplayTour != null) {
            SettingsDivider()
            SettingsArrowRow(
                title = "Replay Tour",
                subtitle = "Walk through the main screen guide again",
                onClick = onReplayTour
            )
        }
        if (setupId.isNotBlank()) {
            SettingsDivider()
            SettingsArrowRow(
                title = "Setup ID",
                subtitle = if (copiedSetupId) {
                    "Copied: $setupId"
                } else {
                    "Your Setup ID — send this to the shop owner to set up staff access. Tap to copy.\n$setupId"
                },
                onClick = {
                    clipboard.setText(AnnotatedString(setupId))
                    copiedSetupId = true
                }
            )
        }
    }
}

@Composable
private fun SettingsInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = WarJenColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Text(value, color = WarJenColors.AntiqueBrass, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}
