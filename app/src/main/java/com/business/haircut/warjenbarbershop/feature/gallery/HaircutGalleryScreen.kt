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
