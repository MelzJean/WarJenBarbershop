package com.business.haircut.warjenbarbershop.feature.saved

import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.ui.theme.WarJenBarbershopTheme

@Composable
fun SavedScreen(
    uiState: SavedUiState,
    onFilterSelected: (SavedFilter) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onBookChairClick: (SavedBarberItem) -> Unit,
    onShowLookAtChairClick: (SavedLookItem) -> Unit,
    onToggleHoldProduct: () -> Unit,
    modifier: Modifier = Modifier
) {
    val showBarbers = uiState.selectedFilter == SavedFilter.ALL || uiState.selectedFilter == SavedFilter.BARBERS
    val showLooks = uiState.selectedFilter == SavedFilter.ALL || uiState.selectedFilter == SavedFilter.LOOKS
    val showProducts = uiState.selectedFilter == SavedFilter.ALL || uiState.selectedFilter == SavedFilter.PRODUCTS

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(WarJenColors.Obsidian),
        contentAlignment = Alignment.TopCenter
    ) {
        val isExpandedTablet = maxWidth >= 840.dp
        val isMediumTablet = maxWidth >= 600.dp

        if (isExpandedTablet) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                SavedHeaderAndChips(uiState.selectedFilter, onFilterSelected)
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.48f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        if (showBarbers && uiState.barbers.isNotEmpty()) {
                            FavoriteBarbersSection(uiState.barbers, onToggleFavorite, onBookChairClick)
                        }
                        uiState.statusMessage?.let { msg ->
                            Text(text = msg, color = WarJenColors.AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    Column(
                        modifier = Modifier
                            .weight(0.52f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        if (showLooks && uiState.looks.isNotEmpty()) {
                            SavedLookbookSection(uiState.looks, onShowLookAtChairClick)
                        }
                        if (showProducts && uiState.product != null) {
                            SavedProductSection(uiState.product, onToggleHoldProduct)
                        }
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
                    SavedHeaderAndChips(uiState.selectedFilter, onFilterSelected)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .then(if (isMediumTablet) Modifier.widthIn(max = 680.dp) else Modifier)
                            .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        if (showBarbers && uiState.barbers.isNotEmpty()) {
                        FavoriteBarbersSection(uiState.barbers, onToggleFavorite, onBookChairClick)
                    }
                    if (showLooks && uiState.looks.isNotEmpty()) {
                        SavedLookbookSection(uiState.looks, onShowLookAtChairClick)
                    }
                    if (showProducts && uiState.product != null) {
                        SavedProductSection(uiState.product, onToggleHoldProduct)
                    }
                    if (uiState.barbers.isEmpty() && uiState.looks.isEmpty() && uiState.product == null) {
                        Text("No saved items yet.", color = WarJenColors.TextSecondary, fontSize = 13.sp)
                    }
                    uiState.statusMessage?.let { msg ->
                        Text(text = msg, color = WarJenColors.AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
                }
            }
        }
    }
}

@Preview(name = "Phone", widthDp = 412, heightDp = 915, showBackground = true)
@Preview(name = "Tablet Landscape", widthDp = 1280, heightDp = 800, showBackground = true)
@Composable
private fun SavedScreenPreview() {
    WarJenBarbershopTheme {
        SavedScreen(
            uiState = SavedUiState(),
            onFilterSelected = {},
            onToggleFavorite = {},
            onBookChairClick = {},
            onShowLookAtChairClick = {},
            onToggleHoldProduct = {}
        )
    }
}
