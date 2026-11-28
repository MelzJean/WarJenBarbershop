package com.business.haircut.warjenbarbershop.feature.profile

import androidx.compose.runtime.Immutable

@Immutable
data class CustomerSettingsState(
    val appointmentReminders: Boolean = true,
    val smsUpdates: Boolean = true,
    val queueAlerts: Boolean = false,
    val calendarAutoSync: Boolean = true,
    val biometricCheckout: Boolean = true,
    val isFormulaPublic: Boolean = true,
    val preferredShop: String = "WarJen Barbershop",
    val cacheLabel: String = "Clear stored app cache",
    val showClearCacheDialog: Boolean = false,
    val showDeleteAccountDialog: Boolean = false
)

@Immutable
data class ProfileUiState(
    val initials: String = "WJ",
    val fullName: String = "Guest",
    val phoneAndTier: String = "No phone added",
    val loyaltyStatusText: String = "LOYALTY STATUS: 0 / 10 CUTS",
    val loyaltyRemainingText: String = "10 Cuts to Free Service",
    val loyaltyProgress: Float = 0f,
    val formulaTitle: String = "No cut formula saved yet",
    val formulaNote: String = "Tap Edit Formula to add notes",
    val formulaSyncedText: String = "Not synced yet • ",
    val paymentMethodText: String = "Cash at Shop",
    val remindersEnabled: Boolean = true,
    val primaryShopName: String = "WarJen Barbershop",
    val appVersionText: String = "WarJen Barbershop",
    val showFormulaSheet: Boolean = false,
    val showPaymentSheet: Boolean = false,
    val showSettingsScreen: Boolean = false,
    val settings: CustomerSettingsState = CustomerSettingsState(),
    val statusMessage: String? = null
)
