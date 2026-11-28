package com.business.haircut.warjenbarbershop.feature.clients

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
fun ClientsScreen(
    uiState: ClientsUiState,
    onSearchQueryChanged: (String) -> Unit,
    onFilterSelected: (ClientFilter) -> Unit,
    onAddClientClick: () -> Unit,
    onCallClientClick: (ClientRecord) -> Unit,
    onBookNextCutClick: (ClientRecord) -> Unit,
    modifier: Modifier = Modifier,
    onEditFormulaClick: (ClientRecord) -> Unit = {},
    onDismissEditFormula: () -> Unit = {},
    onSaveFormula: (String, String) -> Unit = { _, _ -> },
    onDismissAddClient: () -> Unit = {},
    onCreateClient: (String, String, String) -> Unit = { _, _, _ -> },
    onClientClick: (ClientRecord) -> Unit = {},
    onDismissHistory: () -> Unit = {}
) {
    uiState.selectedHistoryClient?.let { historyClient ->
        CustomerHistoryView(
            client = historyClient,
            items = uiState.selectedHistoryItems,
            onBackClick = onDismissHistory,
            modifier = modifier
        )
        return
    }
    if (uiState.showAddClientSheet) {
        AddClientSheet(onCreateClient = onCreateClient, onDismiss = onDismissAddClient)
    }
    uiState.editingClient?.let { client ->
        EditClientFormulaSheet(
            client = client,
            onSaveFormula = onSaveFormula,
            onDismiss = onDismissEditFormula
        )
    }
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ClientsTopSection(
                    uiState = uiState,
                    onSearchQueryChanged = onSearchQueryChanged,
                    onFilterSelected = onFilterSelected,
                    onAddClientClick = onAddClientClick
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (uiState.clients.isEmpty()) {
                        item(key = "empty", span = { GridItemSpan(2) }) {
                            EmptyClientsNotice()
                        }
                    } else {
                        items(items = uiState.clients, key = { it.id }) { client ->
                            ClientCard(
                                client = client,
                                onCallClick = { onCallClientClick(client) },
                                onBookNextCutClick = { onBookNextCutClick(client) },
                                onEditFormulaClick = { onEditFormulaClick(client) },
                                onClick = { onClientClick(client) }
                            )
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (isMediumTablet) Modifier.widthIn(max = 680.dp) else Modifier),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp)) {
                    ClientsTopSection(
                        uiState = uiState,
                        onSearchQueryChanged = onSearchQueryChanged,
                        onFilterSelected = onFilterSelected,
                        onAddClientClick = onAddClientClick
                    )
                }
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (uiState.clients.isEmpty()) {
                    item(key = "empty") { EmptyClientsNotice() }
                } else {
                    items(items = uiState.clients, key = { it.id }) { client ->
                        ClientCard(
                            client = client,
                            onCallClick = { onCallClientClick(client) },
                            onBookNextCutClick = { onBookNextCutClick(client) },
                            onEditFormulaClick = { onEditFormulaClick(client) },
                            onClick = { onClientClick(client) }
                        )
                    }
                }
                item(key = "spacer") { Spacer(modifier = Modifier.height(16.dp)) }
            }
            }
        }
    }
}

@Composable
private fun ClientsTopSection(
    uiState: ClientsUiState,
    onSearchQueryChanged: (String) -> Unit,
    onFilterSelected: (ClientFilter) -> Unit,
    onAddClientClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        ClientsHeader(
            totalRecords = uiState.totalRecords,
            chairLabel = uiState.chairLabel,
            onAddClientClick = onAddClientClick
        )
        Spacer(modifier = Modifier.height(16.dp))
        ClientsSearchBar(query = uiState.searchQuery, onQueryChange = onSearchQueryChanged)
        uiState.statusMessage?.let { msg ->
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = msg, color = WarJenColors.AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun EmptyClientsNotice() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "No matching client records found.",
            color = WarJenColors.TextSecondary,
            fontSize = 13.sp
        )
    }
}

@Preview(name = "Phone", widthDp = 412, heightDp = 915, showBackground = true)
@Preview(name = "Tablet Landscape", widthDp = 1280, heightDp = 800, showBackground = true)
@Composable
private fun ClientsScreenPreview() {
    WarJenBarbershopTheme {
        ClientsScreen(
            uiState = ClientsUiState(),
            onSearchQueryChanged = {},
            onFilterSelected = {},
            onAddClientClick = {},
            onCallClientClick = {},
            onBookNextCutClick = {}
        )
    }
}
