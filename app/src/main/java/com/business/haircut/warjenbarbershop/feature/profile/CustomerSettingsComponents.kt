package com.business.haircut.warjenbarbershop.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors

@Composable
internal fun DeleteAccountBar(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(WarJenColors.SurfaceLow)
            .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Delete Account & Personal Cut History", color = WarJenColors.ErrorBorder, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Text("→", color = WarJenColors.ErrorBorder, fontSize = 16.sp)
    }
}

@Composable
internal fun SettingsFootnote() {
    Text(
        text = "WarJen Barbershop • Google Pay Certified",
        color = WarJenColors.BorderHairline,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
internal fun ClearCacheDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarJenColors.SurfaceSlate,
        title = { Text("Clear Local Cache?", color = WarJenColors.TextPrimary, fontWeight = FontWeight.Bold) },
        text = { Text("Removes temporary cached lookbook images and local data.", color = WarJenColors.TextSecondary, fontSize = 13.sp) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("Clear", color = WarJenColors.AntiqueBrass, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = WarJenColors.TextSecondary) }
        }
    )
}

@Composable
internal fun DeleteAccountDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarJenColors.SurfaceSlate,
        title = { Text("Delete Account & History?", color = WarJenColors.ErrorBorder, fontWeight = FontWeight.Bold) },
        text = {
            Text(
                "This removes your client profile, cut formula, and saved history, and logs you out.",
                color = WarJenColors.TextSecondary,
                fontSize = 13.sp
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("Delete", color = WarJenColors.ErrorBorder, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = WarJenColors.TextSecondary) }
        }
    )
}
