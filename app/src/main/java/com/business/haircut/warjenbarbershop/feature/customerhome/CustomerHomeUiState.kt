package com.business.haircut.warjenbarbershop.feature.customerhome

import androidx.compose.runtime.Immutable
import com.business.haircut.warjenbarbershop.core.designsystem.HapticPulse
import com.business.haircut.warjenbarbershop.domain.model.GalleryCutItem

enum class CustomerTab(val label: String) {
    DISCOVER("Discover"),
    BOOKINGS("Bookings"),
    PROFILE("Profile")
}

@Immutable
data class BarberShowcaseItem(
    val id: String,
    val initials: String,
    val name: String,
    val role: String,
    val rating: String,
    val nextSlot: String,
    val isFeatured: Boolean = false
)

@Immutable
data class SignatureServiceItem(
    val id: String,
    val name: String,
    val description: String,
    val priceText: String
)

@Immutable
data class CustomerNotificationItem(
    val id: String,
    val title: String,
    val detail: String,
    val badge: String
)

@Immutable
data class CustomerHomeUiState(
    val locationLabel: String = "📍 WARJEN BARBERSHOP",
    val shopName: String = "WarJen Barbershop",
    val searchQuery: String = "",
    val isWalkInQueueOpen: Boolean = false,
    val isInWalkInQueue: Boolean = false,
    val queueSummary: String = "Walk-in queue is currently paused",
    val recentCutTitle: String = "",
    val recentCutSubtitle: String = "",
    val recentCutPrice: String = "",
    val selectedBarberId: String? = null,
    val barbers: List<BarberShowcaseItem> = emptyList(),
    val services: List<SignatureServiceItem> = emptyList(),
    val galleryCuts: List<GalleryCutItem> = emptyList(),
    val notifications: List<CustomerNotificationItem> = emptyList(),
    val showNotificationsSheet: Boolean = false,
    val showBarbersSheet: Boolean = false,
    val showJoinQueueSheet: Boolean = false,
    val isRefreshing: Boolean = false,
    val selectedTab: CustomerTab = CustomerTab.DISCOVER,
    val baseCutFeeText: String = "₱80.00",
    val statusMessage: String? = null,
    val hapticPulse: HapticPulse? = null
)
