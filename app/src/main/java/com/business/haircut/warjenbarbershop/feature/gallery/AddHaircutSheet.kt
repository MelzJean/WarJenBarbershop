package com.business.haircut.warjenbarbershop.feature.gallery

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.SearchGlassIcon
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenInputField
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenModalSheet

@Composable
internal fun AddHaircutSheet(
    isLoading: Boolean,
    statusMessage: String?,
    onAddFromBytes: (title: String, category: String, bytes: ByteArray) -> Unit,
    onAddFromUrl: (title: String, category: String, url: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var isWomens by remember { mutableStateOf(false) }
    var category by remember { mutableStateOf("Fade") }
    var imageUrl by remember { mutableStateOf("") }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) { pickedUri = uri; imageUrl = "" }
    }

    WarJenModalSheet(onDismissRequest = onDismiss) {
        Text("Add Haircut to Gallery", color = WarJenColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        WarJenInputField(label = "HAIRCUT TITLE", value = title, onValueChange = { title = it }, placeholder = "e.g. Low Skin Fade", leadingIcon = { SearchGlassIcon() })
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(false to "Men's Cut", true to "Women's Cut").forEach { (womenFlag, label) ->
                val selected = isWomens == womenFlag
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) WarJenColors.DevBadgeBg else WarJenColors.SurfaceLowest)
                        .border(1.dp, if (selected) WarJenColors.AntiqueBrass else WarJenColors.BorderSubtle, RoundedCornerShape(6.dp))
                        .clickable { isWomens = womenFlag },
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = if (selected) WarJenColors.AntiqueBrass else WarJenColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Fade", "Scissor", "Short", "Beard", "Fringe").forEach { cat ->
                val selected = cat == category
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) WarJenColors.DevBadgeBg else WarJenColors.SurfaceLowest)
                        .border(1.dp, if (selected) WarJenColors.AntiqueBrass else WarJenColors.BorderSubtle, RoundedCornerShape(6.dp))
                        .clickable { category = cat }
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(cat, color = if (selected) WarJenColors.AntiqueBrass else WarJenColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(WarJenColors.SurfaceLowest)
                .border(1.dp, WarJenColors.AntiqueBrass, RoundedCornerShape(8.dp))
                .clickable { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (pickedUri != null) "Photo Selected (Tap to Change)" else "Pick Photo from Phone",
                color = WarJenColors.AntiqueBrass,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        WarJenInputField(
            label = "OR PASTE UNSPLASH / IMAGE URL",
            value = imageUrl,
            onValueChange = { imageUrl = it; if (it.isNotBlank()) pickedUri = null },
            placeholder = "https://images.unsplash.com/...",
            leadingIcon = { SearchGlassIcon() }
        )
        statusMessage?.let { msg ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(msg, color = WarJenColors.AntiqueBrass, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(WarJenColors.AntiqueBrass)
                .clickable(enabled = !isLoading) {
                    val resolvedCategory = if (isWomens) "Women • $category" else category
                    val uri = pickedUri
                    if (uri != null) {
                        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        if (bytes != null) onAddFromBytes(title, resolvedCategory, bytes)
                    } else {
                        onAddFromUrl(title, resolvedCategory, imageUrl)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(if (isLoading) "Saving..." else "Save to Gallery", color = WarJenColors.Obsidian, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}
