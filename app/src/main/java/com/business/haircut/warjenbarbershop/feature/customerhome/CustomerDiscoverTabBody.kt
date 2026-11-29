package com.business.haircut.warjenbarbershop.feature.customerhome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.core.designsystem.spotlightTarget
import com.business.haircut.warjenbarbershop.domain.model.GalleryCutItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CustomerDiscoverTabBody(
    uiState: CustomerHomeUiState,
    isMediumTablet: Boolean,
    onSearchQueryChanged: (String) -> Unit,
    onToggleWalkInQueue: () -> Unit,
    onBookAgainClick: () -> Unit,
    onServiceClick: (SignatureServiceItem) -> Unit,
    onNotificationsClick: () -> Unit,
    onBarbersClick: () -> Unit,
    onGalleryCutClick: (GalleryCutItem) -> Unit,
    onRefresh: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isMediumTablet) Modifier.widthIn(max = 680.dp) else Modifier)
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CustomerTopBar(uiState.locationLabel, uiState.shopName, onNotificationsClick, onBarbersClick = onBarbersClick)
            CustomerSearchBar(uiState.searchQuery, onSearchQueryChanged)
            if (uiState.isWalkInQueueOpen) {
                Box(modifier = Modifier.spotlightTarget("customer_walkin_queue")) {
                    WalkInQueueStatusCard(uiState.isInWalkInQueue, uiState.queueSummary, onToggleWalkInQueue)
                }
            }
        }
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (isMediumTablet) Modifier.widthIn(max = 680.dp) else Modifier)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (uiState.recentCutTitle.isNotBlank()) {
                    RecentCutRebookCard(uiState.recentCutTitle, uiState.recentCutSubtitle, uiState.recentCutPrice, onBookAgainClick)
                }
                if (uiState.services.isNotEmpty()) {
                    Box(modifier = Modifier.spotlightTarget("customer_services")) {
                        SignatureServicesSection(uiState.services, onServiceClick)
                    }
                }
                uiState.statusMessage?.let { msg ->
                    Text(text = msg, color = WarJenColors.AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                if (uiState.galleryCuts.isNotEmpty()) {
                    CustomerDiscoverGalleryRow(uiState.galleryCuts, uiState.baseCutFeeText, onGalleryCutClick)
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
