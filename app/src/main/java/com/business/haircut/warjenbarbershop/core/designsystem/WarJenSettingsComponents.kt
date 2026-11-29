package com.business.haircut.warjenbarbershop.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.BuildConfig
import com.business.haircut.warjenbarbershop.R
import com.business.haircut.warjenbarbershop.core.platform.DeviceStorageHelper
import kotlinx.coroutines.launch

@Composable
fun SettingsTopBar(title: String, onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(WarJenColors.SurfaceSlate)
                .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
                .clickable(onClick = onBackClick),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(14.dp)) {
                val path = Path().apply {
                    moveTo(size.width * 0.68f, size.height * 0.2f)
                    lineTo(size.width * 0.32f, size.height * 0.5f)
                    lineTo(size.width * 0.68f, size.height * 0.8f)
                }
                drawPath(path, WarJenColors.TextPrimary, style = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(title, color = WarJenColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SettingsSectionGroup(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title,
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
            content()
        }
    }
}

@Composable
fun SettingsToggleRow(title: String, subtitle: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = WarJenColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, color = WarJenColors.TextSecondary, fontSize = 12.sp)
        }
        Box(
            modifier = Modifier
                .size(width = 42.dp, height = 24.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (checked) WarJenColors.AntiqueBrass else WarJenColors.BorderSubtle)
                .then(if (checked) Modifier else Modifier.border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(12.dp)))
                .clickable(onClick = onToggle)
                .padding(horizontal = 3.dp),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(if (checked) WarJenColors.Obsidian else WarJenColors.TextMuted)
            )
        }
    }
}

@Composable
fun SettingsArrowRow(title: String, subtitle: String, subtitleColor: androidx.compose.ui.graphics.Color = WarJenColors.TextSecondary, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = WarJenColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, color = subtitleColor, fontSize = 12.sp)
        }
        Text("→", color = WarJenColors.TextMuted, fontSize = 16.sp)
    }
}

@Composable
fun SettingsDivider() {
    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 1.dp, color = WarJenColors.BorderSubtle)
}

@Composable
fun SettingsAboutSection(
    modifier: Modifier = Modifier,
    onReplayTour: (() -> Unit)? = null,
    setupId: String = ""
) {
    var showQrDialog by remember { mutableStateOf(false) }
    var saveStatus by remember { mutableStateOf<String?>(null) }
    var copiedSetupId by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val releaseUrl = "https://github.com/MelzJean/WarJenBarbershop/releases/latest/download/app-release.apk"

    if (showQrDialog) {
        AlertDialog(
            onDismissRequest = { showQrDialog = false; saveStatus = null },
            containerColor = WarJenColors.SurfaceSlate,
            title = { Text("Want the App?", color = WarJenColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .size(210.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White)
                            .padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.qr_app_download),
                            contentDescription = "QR code to download WarJen Barbershop APK",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(190.dp)
                        )
                    }
                    Text(
                        text = "Scan this QR code to directly download the latest APK (app-release.apk) from GitHub Releases.",
                        color = WarJenColors.TextSecondary,
                        fontSize = 12.sp
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(WarJenColors.AntiqueBrass)
                            .clickable {
                                scope.launch {
                                    val saved = DeviceStorageHelper(context).saveDrawablePngToPictures(
                                        R.drawable.qr_app_download,
                                        "WarJen_App_QR"
                                    )
                                    saveStatus = if (saved) "Saved QR PNG to Pictures/WarJenBarbershop." else "Could not save QR PNG."
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Download QR as PNG", color = WarJenColors.Obsidian, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    saveStatus?.let { msg ->
                        Text(msg, color = WarJenColors.AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { uriHandler.openUri(releaseUrl) }) {
                    Text("Open Link", color = WarJenColors.AntiqueBrass, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showQrDialog = false; saveStatus = null }) { Text("Close", color = WarJenColors.TextSecondary) }
            }
        )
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
