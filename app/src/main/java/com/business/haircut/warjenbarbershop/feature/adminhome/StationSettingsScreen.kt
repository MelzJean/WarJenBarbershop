package com.business.haircut.warjenbarbershop.feature.adminhome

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsAboutSection
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsArrowRow
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsDivider
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsSectionGroup
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsToggleRow
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsTopBar
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
import com.business.haircut.warjenbarbershop.ui.theme.WarJenBarbershopTheme

@Composable
fun StationSettingsScreen(
    settings: StationSettingsState,
    statusMessage: String?,
    onBackClick: () -> Unit,
    onToggleAutoNoShows: () -> Unit,
    onToggleDailyStatement: () -> Unit,
    onToggleBiometricUnlock: () -> Unit,
    onActionClick: (String) -> Unit,
    onSwitchToCustomerApp: () -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenBufferSheet: () -> Unit = {},
    onDismissBufferSheet: () -> Unit = {},
    onSaveBuffer: (Int) -> Unit = {},
    onOpenPinSheet: () -> Unit = {},
    onDismissPinSheet: () -> Unit = {},
    onSavePin: (String) -> Unit = {},
    onOpenNfcSheet: () -> Unit = {},
    onDismissNfcSheet: () -> Unit = {},
    onPairNfcDevice: (String) -> Unit = {},
    onDismissSignOutDialog: () -> Unit = {},
    onConfirmSignOut: () -> Unit = {},
    canManageRoles: Boolean = true,
    onToggleAvailableAsBarber: () -> Unit = {},
    onOpenRoleManagement: () -> Unit = {},
    onReplayTour: () -> Unit = {},
    setupId: String = "",
    isClockedIn: Boolean = false,
    onEndShiftClick: () -> Unit = {}
) {
    if (settings.showBufferSheet) BufferTimeSheet(onSelectBuffer = onSaveBuffer, onDismiss = onDismissBufferSheet)
    if (settings.showPinSheet) ChangeAccessPinSheet(onSavePin = onSavePin, onDismiss = onDismissPinSheet)
    if (settings.showNfcSheet) PairNfcReaderSheet(onPairDevice = onPairNfcDevice, onDismiss = onDismissNfcSheet)
    if (settings.showSignOutDialog) SignOutStationDialog(onConfirm = onConfirmSignOut, onDismiss = onDismissSignOutDialog)
    BoxWithConstraints(
        modifier = modifier.fillMaxSize().background(WarJenColors.Obsidian).systemBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isExpandedTablet = maxWidth >= 840.dp
        val isMediumTablet = maxWidth >= 600.dp

        if (isExpandedTablet) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SettingsTopBar("Station Settings", onBackClick = onBackClick)
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(0.5f).fillMaxHeight().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ChairOperationsGroup(settings, canManageRoles, onToggleAutoNoShows, onToggleAvailableAsBarber, onOpenBufferSheet, onActionClick)
                        PaymentsAndPayoutsGroup(settings, onToggleDailyStatement, onActionClick)
                    }
                    Column(
                        modifier = Modifier.weight(0.5f).fillMaxHeight().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        HardwareSecurityGroup(settings, onToggleBiometricUnlock, onOpenPinSheet, onOpenNfcSheet)
                        if (canManageRoles) SettingsSectionGroup("TEAM & ROLE ACCESS") { SettingsArrowRow("Role & Staff Access", "Promote barbers or assign Co-Admin", onClick = onOpenRoleManagement) }
                        SettingsAboutSection(onReplayTour = onReplayTour, setupId = setupId)
                        statusMessage?.let { Text(it, color = WarJenColors.AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Medium) }
                        StationSignOutActions(isClockedIn, onEndShiftClick, onSignOutClick)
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
                    SettingsTopBar("Station Settings", onBackClick = onBackClick)
                }
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .then(if (isMediumTablet) Modifier.widthIn(max = 680.dp) else Modifier)
                            .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ChairOperationsGroup(settings, canManageRoles, onToggleAutoNoShows, onToggleAvailableAsBarber, onOpenBufferSheet, onActionClick)
                    PaymentsAndPayoutsGroup(settings, onToggleDailyStatement, onActionClick)
                    HardwareSecurityGroup(settings, onToggleBiometricUnlock, onOpenPinSheet, onOpenNfcSheet)
                    if (canManageRoles) SettingsSectionGroup("TEAM & ROLE ACCESS") { SettingsArrowRow("Role & Staff Access", "Promote barbers or assign Co-Admin", onClick = onOpenRoleManagement) }
                    SettingsAboutSection(onReplayTour = onReplayTour, setupId = setupId)
                    statusMessage?.let { Text(it, color = WarJenColors.AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Medium) }
                    StationSignOutActions(isClockedIn, onEndShiftClick, onSignOutClick)
                    Spacer(modifier = Modifier.height(16.dp))
                }
                }
            }
        }
    }
}

@Composable
private fun ChairOperationsGroup(
    s: StationSettingsState,
    canManageRoles: Boolean,
    onToggleNoShow: () -> Unit,
    onToggleAvailableAsBarber: () -> Unit,
    onOpenBuffer: () -> Unit,
    onAction: (String) -> Unit
) {
    SettingsSectionGroup("CHAIR OPERATIONS & BUFFER") {
        SettingsArrowRow("Assigned Workstation", s.assignedWorkstation) {
            onAction("Assigned to ${s.assignedWorkstation}. Manage chairs in Staff Roles.")
        }
        SettingsDivider()
        SettingsArrowRow("Station Clean Buffer", s.cleanBufferLabel, onClick = onOpenBuffer)
        SettingsDivider()
        SettingsToggleRow("Auto-Mark No-Shows", "Flag client profile if 15 mins late", s.autoMarkNoShows, onToggleNoShow)
        if (canManageRoles) {
            SettingsDivider()
            SettingsToggleRow(
                "Available as Barber",
                "Show yourself in customer barber list when clocked in",
                s.availableAsBarber,
                onToggleAvailableAsBarber
            )
        }
    }
}

@Composable
private fun PaymentsAndPayoutsGroup(s: StationSettingsState, onToggleStatement: () -> Unit, onAction: (String) -> Unit) {
    SettingsSectionGroup("PAYMENTS & PAYOUTS") {
        SettingsArrowRow("Payout Bank Account", s.payoutBankLabel) {
            onAction("Payouts are currently settled in cash at the shop counter.")
        }
        SettingsDivider()
        SettingsToggleRow("Daily Closing Statement", "Save daily closing summary preference", s.dailyClosingStatement, onToggleStatement)
        SettingsDivider()
        SettingsArrowRow("Revenue & Tip Split", s.revenueSplitLabel) {
            onAction("Active policy: ${s.revenueSplitLabel}.")
        }
    }
}

@Composable
private fun HardwareSecurityGroup(
    s: StationSettingsState,
    onToggleBio: () -> Unit,
    onOpenPin: () -> Unit,
    onOpenNfc: () -> Unit
) {
    SettingsSectionGroup("HARDWARE & ACCESS CONTROL") {
        SettingsToggleRow("Biometric Station Unlock", "Use Fingerprint / Face Unlock between cuts", s.biometricStationUnlock, onToggleBio)
        SettingsDivider()
        SettingsArrowRow("Terminal Access PIN", "6-digit PIN used for manual chair sign-in", onClick = onOpenPin)
        SettingsDivider()
        SettingsArrowRow("NFC Tap-to-Pay Terminal", s.nfcTerminalLabel, onClick = onOpenNfc)
    }
}

@Composable
private fun SignOutStationDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarJenColors.SurfaceSlate,
        title = { Text("Sign out of app?", color = WarJenColors.ErrorBorder, fontWeight = FontWeight.Bold) },
        text = {
            Text(
                "You’ll enter your name again on this device. Keep your Setup ID if staff access was set up.",
                color = WarJenColors.TextSecondary,
                fontSize = 13.sp
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("Sign Out", color = WarJenColors.ErrorBorder, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = WarJenColors.TextSecondary) }
        }
    )
}

@Preview(name = "Phone", widthDp = 412, heightDp = 915, showBackground = true)
@Preview(name = "Tablet Landscape", widthDp = 1280, heightDp = 800, showBackground = true)
@Composable
private fun StationSettingsPreview() {
    WarJenBarbershopTheme {
        StationSettingsScreen(StationSettingsState(), null, {}, {}, {}, {}, {}, {}, {})
    }
}
