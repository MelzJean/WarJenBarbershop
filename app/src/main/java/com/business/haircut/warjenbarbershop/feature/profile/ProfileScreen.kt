package com.business.haircut.warjenbarbershop.feature.profile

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.ui.theme.WarJenBarbershopTheme

@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    onEditFormulaClick: () -> Unit,
    onPaymentClick: () -> Unit,
    onToggleReminders: () -> Unit,
    onChangeShopClick: () -> Unit,
    onSwitchToStaffPortal: () -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
    onDismissFormula: () -> Unit = {},
    onSaveFormula: (String, String) -> Unit = { _, _ -> },
    onDismissPaymentSheet: () -> Unit = {},
    onSelectPaymentMethod: (String) -> Unit = {},
    onOpenSettingsClick: () -> Unit = {},
    settingsScreen: @Composable () -> Unit = {}
) {
    if (uiState.showSettingsScreen) {
        settingsScreen()
        return
    }
    if (uiState.showPaymentSheet) {
        PaymentMethodSheet(
            currentMethod = uiState.paymentMethodText,
            onSelectMethod = onSelectPaymentMethod,
            onDismiss = onDismissPaymentSheet
        )
    }
    if (uiState.showFormulaSheet) {
        EditProfileFormulaSheet(
            initialTitle = uiState.formulaTitle,
            initialNote = uiState.formulaNote,
            onSaveFormula = onSaveFormula,
            onDismiss = onDismissFormula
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
                ProfileHeader(onOpenSettingsClick = onOpenSettingsClick)
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.48f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        HeroLoyaltyCard(uiState = uiState)
                        StoredFormulaCard(uiState = uiState, onEditFormulaClick = onEditFormulaClick)
                        uiState.statusMessage?.let { msg ->
                            Text(text = msg, color = WarJenColors.AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    Column(
                        modifier = Modifier
                            .weight(0.52f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        PaymentPreferencesCard(uiState, onPaymentClick, onToggleReminders, onChangeShopClick)
                        SystemAndStaffCard(onOpenSettingsClick, onSwitchToStaffPortal, onSignOutClick)
                        Text(
                            text = uiState.appVersionText,
                            color = WarJenColors.BorderHairline,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                        )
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
                    ProfileHeader(onOpenSettingsClick = onOpenSettingsClick)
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
                        HeroLoyaltyCard(uiState = uiState)
                    StoredFormulaCard(uiState = uiState, onEditFormulaClick = onEditFormulaClick)
                    PaymentPreferencesCard(uiState, onPaymentClick, onToggleReminders, onChangeShopClick)
                    SystemAndStaffCard(onOpenSettingsClick, onSwitchToStaffPortal, onSignOutClick)
                    uiState.statusMessage?.let { msg ->
                        Text(text = msg, color = WarJenColors.AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    Text(
                        text = uiState.appVersionText,
                        color = WarJenColors.BorderHairline,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    )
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
private fun ProfileScreenPreview() {
    WarJenBarbershopTheme {
        ProfileScreen(
            uiState = ProfileUiState(),
            onEditFormulaClick = {},
            onPaymentClick = {},
            onToggleReminders = {},
            onChangeShopClick = {},
            onSwitchToStaffPortal = {},
            onSignOutClick = {}
        )
    }
}
