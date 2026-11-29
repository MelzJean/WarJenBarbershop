package com.business.haircut.warjenbarbershop.feature.customerhome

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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.core.designsystem.spotlightTarget
import com.business.haircut.warjenbarbershop.domain.model.GalleryCutItem
import com.business.haircut.warjenbarbershop.ui.theme.WarJenBarbershopTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerHomeScreen(
    uiState: CustomerHomeUiState,
    onSearchQueryChanged: (String) -> Unit,
    onTabSelected: (CustomerTab) -> Unit,
    onToggleWalkInQueue: () -> Unit,
    onBookAgainClick: () -> Unit,
    onSelectBarberClick: (BarberShowcaseItem) -> Unit,
    onServiceClick: (SignatureServiceItem) -> Unit,
    onNotificationsClick: () -> Unit,
    onSwitchToStaffPortal: () -> Unit,
    modifier: Modifier = Modifier,
    onRefresh: () -> Unit = {},
    onBarbersClick: () -> Unit = {},
    onGalleryCutClick: (GalleryCutItem) -> Unit = {},
    bookingsContent: @Composable () -> Unit = {
        CustomerTabPlaceholder(tab = CustomerTab.BOOKINGS, onSwitchToStaffPortal = onSwitchToStaffPortal)
    },
    profileContent: @Composable () -> Unit = {
        CustomerTabPlaceholder(tab = CustomerTab.PROFILE, onSwitchToStaffPortal = onSwitchToStaffPortal)
    }
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(WarJenColors.Obsidian)
            .systemBarsPadding()
    ) {
        val isExpandedTablet = maxWidth >= 840.dp
        val isMediumTablet = maxWidth >= 600.dp

        if (isExpandedTablet) {
            Row(modifier = Modifier.fillMaxSize()) {
                CustomerNavigationRail(selectedTab = uiState.selectedTab, onTabSelected = onTabSelected)
                when (uiState.selectedTab) {
                    CustomerTab.BOOKINGS -> Box(modifier = Modifier.weight(1f).fillMaxHeight()) { bookingsContent() }
                    CustomerTab.PROFILE -> Box(modifier = Modifier.weight(1f).fillMaxHeight()) { profileContent() }
                    CustomerTab.DISCOVER -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(horizontal = 32.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CustomerTopBar(uiState.locationLabel, uiState.shopName, onNotificationsClick, onBarbersClick = onBarbersClick)
                        Row(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(0.48f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                CustomerSearchBar(uiState.searchQuery, onSearchQueryChanged)
                                if (uiState.isWalkInQueueOpen) {
                                    Box(modifier = Modifier.spotlightTarget("customer_walkin_queue")) {
                                        WalkInQueueStatusCard(uiState.isInWalkInQueue, uiState.queueSummary, onToggleWalkInQueue)
                                    }
                                }
                                if (uiState.recentCutTitle.isNotBlank()) {
                                    RecentCutRebookCard(uiState.recentCutTitle, uiState.recentCutSubtitle, uiState.recentCutPrice, onBookAgainClick)
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .weight(0.52f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                if (uiState.services.isNotEmpty()) {
                                    Box(modifier = Modifier.spotlightTarget("customer_services")) {
                                        SignatureServicesSection(uiState.services, onServiceClick)
                                    }
                                }
                                if (uiState.galleryCuts.isNotEmpty()) {
                                    CustomerDiscoverGalleryRow(uiState.galleryCuts, onGalleryCutClick)
                                }
                                uiState.statusMessage?.let { msg ->
                                    Text(text = msg, color = WarJenColors.AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = WarJenColors.Obsidian,
                bottomBar = { CustomerBottomBar(selectedTab = uiState.selectedTab, onTabSelected = onTabSelected) }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (uiState.selectedTab) {
                        CustomerTab.BOOKINGS -> bookingsContent()
                        CustomerTab.PROFILE -> profileContent()
                        CustomerTab.DISCOVER -> Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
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
                                    CustomerDiscoverGalleryRow(uiState.galleryCuts, onGalleryCutClick)
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }
                        }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Phone", widthDp = 412, heightDp = 915, showBackground = true)
@Preview(name = "Tablet Landscape", widthDp = 1280, heightDp = 800, showBackground = true)
@Composable
private fun CustomerHomeScreenPreview() {
    WarJenBarbershopTheme {
        CustomerHomeScreen(
            uiState = CustomerHomeUiState(),
            onSearchQueryChanged = {},
            onTabSelected = {},
            onToggleWalkInQueue = {},
            onBookAgainClick = {},
            onSelectBarberClick = {},
            onServiceClick = {},
            onNotificationsClick = {},
            onSwitchToStaffPortal = {}
        )
    }
}
