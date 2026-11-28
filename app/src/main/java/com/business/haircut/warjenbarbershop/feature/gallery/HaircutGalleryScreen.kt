package com.business.haircut.warjenbarbershop.feature.gallery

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.R
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsTopBar
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.domain.model.GalleryCutItem

@Composable
fun HaircutGalleryScreen(
    uiState: GalleryUiState,
    onLoadGallery: () -> Unit,
    onCategorySelected: (String) -> Unit,
    onOpenAddSheet: () -> Unit,
    onDismissAddSheet: () -> Unit,
    onAddFromBytes: (String, String, ByteArray) -> Unit,
    onAddFromUrl: (String, String, String) -> Unit,
    onDeleteCut: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) { onLoadGallery() }

    if (uiState.showAddSheet) {
        AddHaircutSheet(
            isLoading = uiState.isLoading,
            statusMessage = uiState.statusMessage,
            onAddFromBytes = onAddFromBytes,
            onAddFromUrl = onAddFromUrl,
            onDismiss = onDismissAddSheet
        )
    }

    var selectedCut by remember { mutableStateOf<GalleryCutItem?>(null) }
    var showWomens by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize().background(WarJenColors.Obsidian).systemBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        val cols = if (maxWidth >= 840.dp) 4 else if (maxWidth >= 600.dp) 3 else 2
        val maxW = if (maxWidth >= 840.dp) 1040.dp else if (maxWidth >= 600.dp) 720.dp else 480.dp

        Column(
            modifier = Modifier.widthIn(max = maxW).fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsTopBar(title = "Haircut Gallery", onBackClick = onBackClick)
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All", "Men", "Women", "Fade", "Scissor", "Short", "Beard", "Fringe").forEach { cat ->
                        val selected = cat == uiState.selectedCategory
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (selected) WarJenColors.DevBadgeBg else WarJenColors.SurfaceSlate)
                                .border(1.dp, if (selected) WarJenColors.AntiqueBrass else WarJenColors.BorderSubtle, RoundedCornerShape(6.dp))
                                .clickable { onCategorySelected(cat) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(cat, color = if (selected) WarJenColors.AntiqueBrass else WarJenColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(WarJenColors.AntiqueBrass)
                        .clickable(onClick = onOpenAddSheet)
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text("+ Add", color = WarJenColors.Obsidian, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            uiState.statusMessage?.let { Text(it, color = WarJenColors.AntiqueBrass, fontSize = 12.sp) }

            if (uiState.filteredCuts.isEmpty()) {
                Text(if (uiState.isLoading) "Loading gallery..." else "No haircuts added yet. Tap + Add to upload a cut.", color = WarJenColors.TextSecondary, fontSize = 13.sp)
            } else {
                val mensCuts = uiState.filteredCuts.filterNot(::isWomensCut)
                val womensCuts = uiState.filteredCuts.filter(::isWomensCut)
                CutGenderToggleRow(
                    showWomens = showWomens,
                    mensCount = mensCuts.size,
                    womensCount = womensCuts.size,
                    onSelectWomens = { showWomens = it }
                )
                val activeCuts = if (showWomens) womensCuts else mensCuts
                val activeTitle = if (showWomens) "WOMEN'S CUTS (${womensCuts.size})" else "MEN'S CUTS (${mensCuts.size})"
                if (activeCuts.isEmpty()) {
                    Text("No cuts in this category yet.", color = WarJenColors.TextMuted, fontSize = 12.sp)
                } else {
                    GallerySectionGrid(activeTitle, activeCuts, cols, { selectedCut = it }, onDeleteCut)
                }
            }
            }
        }
    }

    selectedCut?.let { cut ->
        GalleryCutDetailSheet(item = cut, onDismiss = { selectedCut = null })
    }
}

@Composable
private fun GallerySectionGrid(
    title: String,
    cuts: List<GalleryCutItem>,
    cols: Int,
    onSelect: (GalleryCutItem) -> Unit,
    onDelete: (String) -> Unit
) {
    Text(title, color = WarJenColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
    cuts.chunked(cols).forEach { rowItems ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            rowItems.forEach { item ->
                GalleryCutCard(item = item, onClick = { onSelect(item) }, onDeleteClick = { onDelete(item.id) }, modifier = Modifier.weight(1f))
            }
            repeat(cols - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
        }
    }
}

@Composable
internal fun galleryCutResId(imageUrl: String): Int? = when (imageUrl) {
    "res://cut_low_skin_fade" -> R.drawable.cut_low_skin_fade
    "res://cut_mid_taper_fade" -> R.drawable.cut_mid_taper_fade
    "res://cut_classic_scissor" -> R.drawable.cut_classic_scissor
    "res://cut_textured_crop" -> R.drawable.cut_textured_crop
    "res://cut_buzz_lineup" -> R.drawable.cut_buzz_lineup
    "res://cut_beard_sculpt" -> R.drawable.cut_beard_sculpt
    "res://cut_high_drop_fade" -> R.drawable.cut_high_drop_fade
    "res://cut_burst_fade_mullet" -> R.drawable.cut_burst_fade_mullet
    "res://cut_curly_top_fade" -> R.drawable.cut_curly_top_fade
    "res://cut_slick_back" -> R.drawable.cut_slick_back
    "res://cut_quiff_taper" -> R.drawable.cut_quiff_taper
    "res://cut_pompadour" -> R.drawable.cut_pompadour
    "res://cut_undercut" -> R.drawable.cut_undercut
    "res://cut_two_block" -> R.drawable.cut_two_block
    "res://cut_wolf_cut" -> R.drawable.cut_wolf_cut
    "res://cut_curtain_flow" -> R.drawable.cut_curtain_flow
    "res://cut_boxed_beard" -> R.drawable.cut_boxed_beard
    "res://cut_edgar" -> R.drawable.cut_edgar
    "res://cut_high_and_tight" -> R.drawable.cut_high_and_tight
    "res://cut_fohawk" -> R.drawable.cut_fohawk
    "res://cut_curly_perm" -> R.drawable.cut_curly_perm
    "res://cut_flat_top" -> R.drawable.cut_flat_top
    "res://cut_women_classic_pixie" -> R.drawable.cut_women_classic_pixie
    "res://cut_women_bixie" -> R.drawable.cut_women_bixie
    "res://cut_women_mixie" -> R.drawable.cut_women_mixie
    "res://cut_women_tomboy_crop" -> R.drawable.cut_women_tomboy_crop
    "res://cut_women_textured_pixie" -> R.drawable.cut_women_textured_pixie
    "res://cut_women_undercut_pixie" -> R.drawable.cut_women_undercut_pixie
    "res://cut_women_buzz_cut" -> R.drawable.cut_women_buzz_cut
    "res://cut_women_blunt_bob" -> R.drawable.cut_women_blunt_bob
    "res://cut_women_french_bob" -> R.drawable.cut_women_french_bob
    "res://cut_women_aline_bob" -> R.drawable.cut_women_aline_bob
    "res://cut_women_stacked_bob" -> R.drawable.cut_women_stacked_bob
    "res://cut_women_tassel_cut" -> R.drawable.cut_women_tassel_cut
    "res://cut_women_italian_bob" -> R.drawable.cut_women_italian_bob
    "res://cut_women_asymmetrical_bob" -> R.drawable.cut_women_asymmetrical_bob
    "res://cut_women_curly_bob" -> R.drawable.cut_women_curly_bob
    "res://cut_women_classic_lob" -> R.drawable.cut_women_classic_lob
    "res://cut_women_textured_lob" -> R.drawable.cut_women_textured_lob
    else -> null
}

@Composable
private fun GalleryCutCard(
    item: GalleryCutItem,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val localResId = galleryCutResId(item.imageUrl)
    val bmp = if (localResId == null) rememberRemoteImage(item.imageUrl) else null
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(WarJenColors.SurfaceSlate)
            .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f).background(WarJenColors.SurfaceLowest), contentAlignment = Alignment.Center) {
            if (localResId != null) {
                Image(painter = painterResource(id = localResId), contentDescription = item.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else if (bmp != null) {
                Image(bitmap = bmp, contentDescription = item.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Text("Loading...", color = WarJenColors.TextMuted, fontSize = 11.sp)
            }
        }
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(item.title, color = WarJenColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(item.category, color = WarJenColors.AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Text("Remove", color = WarJenColors.ErrorBorder, fontSize = 11.sp, modifier = Modifier.clickable(onClick = onDeleteClick))
            }
        }
    }
}
