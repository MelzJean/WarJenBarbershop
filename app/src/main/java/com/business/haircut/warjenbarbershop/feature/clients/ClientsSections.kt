package com.business.haircut.warjenbarbershop.feature.clients

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors

@Composable
internal fun ClientsTopSection(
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
internal fun EmptyClientsNotice() {
    Box(
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "No matching client records found.", color = WarJenColors.TextSecondary, fontSize = 13.sp)
    }
}
