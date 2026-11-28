package com.business.haircut.warjenbarbershop.ui.navigation

import androidx.compose.runtime.Composable
import com.business.haircut.warjenbarbershop.feature.staffauth.StaffLoginScreen
import com.business.haircut.warjenbarbershop.feature.staffauth.StaffLoginUiState
import com.business.haircut.warjenbarbershop.feature.staffauth.StaffLoginViewModel

@Composable
internal fun StaffLoginFlow(
    loginState: StaffLoginUiState,
    staffLoginViewModel: StaffLoginViewModel
) {
    StaffLoginScreen(
        uiState = loginState,
        onFirstNameChanged = staffLoginViewModel::onFirstNameChanged,
        onLastNameChanged = staffLoginViewModel::onLastNameChanged,
        onQuickNameContinueClick = staffLoginViewModel::onQuickNameContinueClick
    )
}
