package com.business.haircut.warjenbarbershop.feature.adminhome

import androidx.compose.runtime.Composable
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsArrowRow
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsDivider
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsSectionGroup
import com.business.haircut.warjenbarbershop.core.designsystem.SettingsToggleRow

@Composable
internal fun ChairOperationsGroup(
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
internal fun PaymentsAndPayoutsGroup(
    s: StationSettingsState,
    canManageRoles: Boolean = true,
    onToggleStatement: () -> Unit,
    onOpenCutFee: () -> Unit = {},
    onAction: (String) -> Unit
) {
    SettingsSectionGroup("PAYMENTS & PAYOUTS") {
        if (canManageRoles) {
            SettingsArrowRow("Base Cut Fee", s.baseCutFeeText, onClick = onOpenCutFee)
            SettingsDivider()
        }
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
internal fun HardwareSecurityGroup(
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
