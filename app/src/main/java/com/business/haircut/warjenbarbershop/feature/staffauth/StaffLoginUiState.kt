package com.business.haircut.warjenbarbershop.feature.staffauth

import androidx.compose.runtime.Immutable

@Immutable
data class StaffLoginUiState(
    val firstName: String = "",
    val lastName: String = "",
    val deviceId: String = "",
    val setupId: String = "",
    val isRestoringSession: Boolean = false,
    val isCheckingName: Boolean = false,
    val isSignedIn: Boolean = false,
    val statusMessage: String? = null
)
