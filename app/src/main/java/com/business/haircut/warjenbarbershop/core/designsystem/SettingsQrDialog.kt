package com.business.haircut.warjenbarbershop.core.designsystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.R
import com.business.haircut.warjenbarbershop.core.platform.DeviceStorageHelper
import kotlinx.coroutines.launch

@Composable
internal fun GithubReleaseQrDialog(
    releaseUrl: String,
    onDismiss: () -> Unit
) {
    var saveStatus by remember { mutableStateOf<String?>(null) }
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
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
            TextButton(onClick = onDismiss) { Text("Close", color = WarJenColors.TextSecondary) }
        }
    )
}
