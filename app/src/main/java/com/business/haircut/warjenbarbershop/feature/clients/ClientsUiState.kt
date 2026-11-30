package com.business.haircut.warjenbarbershop.feature.clients

import androidx.compose.runtime.Immutable
import com.business.haircut.warjenbarbershop.core.designsystem.HapticPulse

enum class ClientFilter(val label: String) {
    ALL("All"),
    VIPS("VIPs"),
    RECENT("Recent"),
    FLAGGED("Flagged")
}

enum class ClientTier {
    VIP,
    REGULAR,
    FLAGGED
}

@Immutable
data class ClientRecord(
    val id: String,
    val initials: String,
    val name: String,
    val phone: String,
    val cutsCount: Int,
    val lastSeen: String,
    val tier: ClientTier,
    val badgeText: String,
    val cutFormula: String,
    val isRecent: Boolean = true
)

@Immutable
data class CustomerHistoryEntry(
    val id: String,
    val serviceTitle: String,
    val dateText: String,
    val timeText: String,
    val statusLabel: String,
    val priceText: String
)

@Immutable
data class ClientsUiState(
    val totalRecords: Int = 0,
    val chairLabel: String = "Chair 01",
    val searchQuery: String = "",
    val selectedFilter: ClientFilter = ClientFilter.ALL,
    val clients: List<ClientRecord> = emptyList(),
    val editingClient: ClientRecord? = null,
    val selectedHistoryClient: ClientRecord? = null,
    val selectedHistoryItems: List<CustomerHistoryEntry> = emptyList(),
    val showAddClientSheet: Boolean = false,
    val statusMessage: String? = null,
    val hapticPulse: HapticPulse? = null
)
