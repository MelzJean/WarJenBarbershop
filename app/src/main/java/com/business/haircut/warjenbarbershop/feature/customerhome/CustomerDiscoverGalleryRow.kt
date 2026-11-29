package com.business.haircut.warjenbarbershop.feature.customerhome

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.core.designsystem.spotlightTarget
import com.business.haircut.warjenbarbershop.domain.model.GalleryCutItem
import com.business.haircut.warjenbarbershop.feature.gallery.CutGenderToggleRow
import com.business.haircut.warjenbarbershop.feature.gallery.galleryCutResId
import com.business.haircut.warjenbarbershop.feature.gallery.isWomensCut
import com.business.haircut.warjenbarbershop.feature.gallery.rememberRemoteImage

@Composable
internal fun CustomerDiscoverGalleryRow(
    cuts: List<GalleryCutItem>,
    baseCutFeeText: String,
    onCutClick: (GalleryCutItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var showWomens by remember { mutableStateOf(false) }
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val cols = if (maxWidth >= 600.dp) 3 else 2
        val mensCuts = cuts.filterNot(::isWomensCut)
        val womensCuts = cuts.filter(::isWomensCut)
        val visibleCuts = if (showWomens) womensCuts else mensCuts
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.spotlightTarget("customer_gallery")) {
                CutGenderToggleRow(
                    showWomens = showWomens,
                    onSelectWomens = { showWomens = it }
                )
            }
            if (visibleCuts.isEmpty()) {
                Text(
                    text = if (showWomens) "No women's cuts match your search." else "No men's cuts match your search.",
                    color = WarJenColors.TextMuted,
                    fontSize = 12.sp
                )
            } else {
                DiscoverGallerySection(
                    header = if (showWomens) "WOMEN'S CUT STYLES" else "MEN'S CUT STYLES",
                    cuts = visibleCuts,
                    baseCutFeeText = baseCutFeeText,
                    cols = cols,
                    onCutClick = onCutClick
                )
            }
        }
    }
}

@Composable
private fun DiscoverGallerySection(
    header: String,
    cuts: List<GalleryCutItem>,
    baseCutFeeText: String,
    cols: Int,
    onCutClick: (GalleryCutItem) -> Unit
) {
    Text(
        text = header,
        color = WarJenColors.TextSecondary,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.6.sp
    )
    cuts.chunked(cols).forEach { rowItems ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            rowItems.forEach { item ->
                DiscoverCutCard(item = item, baseCutFeeText = baseCutFeeText, onClick = { onCutClick(item) }, modifier = Modifier.weight(1f))
            }
            repeat(cols - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun DiscoverCutCard(item: GalleryCutItem, baseCutFeeText: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val localRes = galleryCutResId(item.imageUrl)
    val bmp = if (localRes == null) rememberRemoteImage(item.imageUrl) else null
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(WarJenColors.SurfaceSlate)
            .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().aspectRatio(1f).background(WarJenColors.SurfaceLowest),
            contentAlignment = Alignment.Center
        ) {
            if (localRes != null) {
                Image(painter = painterResource(id = localRes), contentDescription = item.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else if (bmp != null) {
                Image(bitmap = bmp, contentDescription = item.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Text("Loading...", color = WarJenColors.TextMuted, fontSize = 10.sp)
            }
        }
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(item.title, color = WarJenColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${item.category} • $baseCutFeeText", color = WarJenColors.AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
