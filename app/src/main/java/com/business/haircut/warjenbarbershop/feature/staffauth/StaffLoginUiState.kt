package com.business.haircut.warjenbarbershop.feature.staffauth

import androidx.compose.runtime.Immutable

@Immutable
data class StaffLoginUiState(
    val firstName: String = "",
    val lastName: String = "",
    val setupId: String = "",
    val isCheckingName: Boolean = false,
    val isSignedIn: Boolean = false,
    val statusMessage: String? = null
)
