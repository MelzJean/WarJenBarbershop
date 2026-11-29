package com.business.haircut.warjenbarbershop.feature.shop

import androidx.compose.runtime.Immutable
import com.business.haircut.warjenbarbershop.core.designsystem.HapticPulse

enum class ChairStatus(val label: String) {
    IN_CHAIR("IN CHAIR"),
    AVAILABLE("ONLINE"),
    OFFLINE("OFFLINE")
}

@Immutable
data class ChairRosterItem(
    val number: String,
    val barberName: String,
    val statusDetail: String,
    val status: ChairStatus,
    val ratingText: String = ""
)

@Immutable
data class ServiceMenuItem(
    val id: String,
    val name: String,
    val durationDetail: String,
    val priceText: String
)

@Immutable
data class ShopUiState(
    val shopSubtitle: String = "WarJen Barbershop",
    val acceptWalkIns: Boolean = false,
    val waitingInLounge: Int = 0,
    val estWaitMins: Int = 0,
    val rosterHeader: String = "ACTIVE CHAIR ROSTER (0 ON DUTY)",
    val chairs: List<ChairRosterItem> = emptyList(),
    val activeServiceCount: Int = 0,
    val services: List<ServiceMenuItem> = emptyList(),
    val todayHours: String = "09:00 AM – 07:00 PM",
    val isShopPaused: Boolean = false,
    val canManageRoles: Boolean = true,
    val editingService: ServiceMenuItem? = null,
    val showEditHoursSheet: Boolean = false,
    val statusMessage: String? = null,
    val hapticPulse: HapticPulse? = null
)
