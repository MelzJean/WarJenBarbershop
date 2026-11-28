package com.business.haircut.warjenbarbershop.feature.shop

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
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsArrowRow
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsSectionGroup
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.ui.theme.WarJenBarbershopTheme

@Composable
fun ShopScreen(
    uiState: ShopUiState,
    onToggleWalkIns: () -> Unit,
    onSettingsClick: () -> Unit,
    onEditMenuClick: () -> Unit,
    onTogglePauseShop: () -> Unit,
    modifier: Modifier = Modifier,
    onDismissEditService: () -> Unit = {},
    onSaveService: (String, String, String) -> Unit = { _, _, _ -> },
    onManageRolesClick: () -> Unit = {},
    onOpenGalleryClick: () -> Unit = {},
    onEditHoursClick: () -> Unit = {},
    onDismissEditHours: () -> Unit = {},
    onSaveHours: (String) -> Unit = {}
) {
    if (uiState.showEditHoursSheet) {
        EditShopHoursSheet(
            currentHours = uiState.todayHours,
            onSaveHours = onSaveHours,
            onDismiss = onDismissEditHours
        )
    }
    uiState.editingService?.let { svc ->
        EditServiceSheet(
            services = uiState.services,
            initialService = svc,
            onSaveService = onSaveService,
            onDismiss = onDismissEditService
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ShopHeader(subtitle = uiState.shopSubtitle, onSettingsClick = onSettingsClick)
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.5f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        WalkInQueueCard(
                            acceptWalkIns = uiState.acceptWalkIns,
                            waitingCount = uiState.waitingInLounge,
                            estWaitMins = uiState.estWaitMins,
                            onToggleWalkIns = onToggleWalkIns
                        )
                        ChairRosterSection(header = uiState.rosterHeader, chairs = uiState.chairs)
                    }
                    Column(
                        modifier = Modifier
                            .weight(0.5f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ServiceMenuCard(
                            activeCount = uiState.activeServiceCount,
                            services = uiState.services,
                            onEditMenuClick = onEditMenuClick
                        )
                        OperatingHoursBar(
                            todayHours = uiState.todayHours,
                            isShopPaused = uiState.isShopPaused,
                            onTogglePauseShop = onTogglePauseShop,
                            onEditHoursClick = onEditHoursClick
                        )
                        if (uiState.canManageRoles) {
                            SettingsSectionGroup("STAFF & ACCESS CONTROL") {
                                SettingsArrowRow("Manage Roles & Staff", "Promote barbers or assign Co-Admin", onClick = onManageRolesClick)
                            }
                        }
                        SettingsSectionGroup("PORTFOLIO & STYLES") {
                            SettingsArrowRow("Haircut Gallery", "Browse or add shop haircut photos", onClick = onOpenGalleryClick)
                        }
                        uiState.statusMessage?.let { msg ->
                            Text(text = msg, color = WarJenColors.AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Medium)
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
                    ShopHeader(subtitle = uiState.shopSubtitle, onSettingsClick = onSettingsClick)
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
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        WalkInQueueCard(
                        acceptWalkIns = uiState.acceptWalkIns,
                        waitingCount = uiState.waitingInLounge,
                        estWaitMins = uiState.estWaitMins,
                        onToggleWalkIns = onToggleWalkIns
                    )
                    ChairRosterSection(header = uiState.rosterHeader, chairs = uiState.chairs)
                    ServiceMenuCard(
                        activeCount = uiState.activeServiceCount,
                        services = uiState.services,
                        onEditMenuClick = onEditMenuClick
                    )
                    OperatingHoursBar(
                        todayHours = uiState.todayHours,
                        isShopPaused = uiState.isShopPaused,
                        onTogglePauseShop = onTogglePauseShop,
                        onEditHoursClick = onEditHoursClick
                    )
                    if (uiState.canManageRoles) {
                        SettingsSectionGroup("STAFF & ACCESS CONTROL") {
                            SettingsArrowRow("Manage Roles & Staff", "Promote barbers or assign Co-Admin", onClick = onManageRolesClick)
                        }
                    }
                    SettingsSectionGroup("PORTFOLIO & STYLES") {
                        SettingsArrowRow("Haircut Gallery", "Browse or add shop haircut photos", onClick = onOpenGalleryClick)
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
private fun ShopScreenPreview() {
    WarJenBarbershopTheme {
        ShopScreen(
            uiState = ShopUiState(),
            onToggleWalkIns = {},
            onSettingsClick = {},
            onEditMenuClick = {},
            onTogglePauseShop = {}
        )
    }
}
