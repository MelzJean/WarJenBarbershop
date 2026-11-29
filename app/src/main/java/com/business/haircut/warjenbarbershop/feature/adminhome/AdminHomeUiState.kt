package com.business.haircut.warjenbarbershop.feature.adminhome

import androidx.compose.runtime.Immutable
import com.business.haircut.warjenbarbershop.core.designsystem.HapticPulse
import com.business.haircut.warjenbarbershop.domain.model.QueueWaitingEntry

enum class AdminTab(val label: String) {
    AGENDA("Agenda"),
    CLIENTS("Customer"),
    METRICS("My Sales"),
    SHOP("Shop")
}

enum class DateFilter(val label: String) {
    TODAY("Today"),
    VIEW_CALENDAR("View Calendar")
}

@Immutable
sealed interface TimelineSlot {
    val id: String
    val time: String

    @Immutable
    data class Paid(
        override val id: String,
        override val time: String,
        val clientName: String,
        val serviceSummary: String,
        val completedAt: String = ""
    ) : TimelineSlot

    @Immutable
    data class InChair(
        override val id: String,
        override val time: String,
        val clientName: String,
        val serviceSummary: String,
        val priceAmount: Double,
        val note: String,
        val history: String
    ) : TimelineSlot

    @Immutable
    data class Break(
        override val id: String,
        override val time: String,
        val title: String
    ) : TimelineSlot

    @Immutable
    data class Confirmed(
        override val id: String,
        override val time: String,
        val clientName: String,
        val serviceSummary: String
    ) : TimelineSlot
}

@Immutable
data class StationSettingsState(
    val assignedWorkstation: String = "Chair 01",
    val cleanBufferLabel: String = "10 mins auto-blocked between appointments",
    val autoMarkNoShows: Boolean = true,
    val availableAsBarber: Boolean = true,
    val payoutBankLabel: String = "No bank account linked",
    val dailyClosingStatement: Boolean = true,
    val revenueSplitLabel: String = "100% Tips to Barber • 70/30 Service Split",
    val baseCutFeeText: String = "₱80.00",
    val biometricStationUnlock: Boolean = true,
    val nfcTerminalLabel: String = "Not connected",
    val showBufferSheet: Boolean = false,
    val showPinSheet: Boolean = false,
    val showNfcSheet: Boolean = false,
    val showCutFeeSheet: Boolean = false,
    val showSignOutDialog: Boolean = false
)

@Immutable
data class AdminHomeUiState(
    val shopName: String = "WarJen Barbershop",
    val chairSubtitle: String = "Chair 01",
    val revenueText: String = "₱0.00",
    val tipsText: String = "+₱0.00 cash tips",
    val completedCuts: Int = 0,
    val totalCuts: Int = 0,
    val progressSubtitle: String = "0 in chair • 0 left",
    val selectedDate: DateFilter = DateFilter.TODAY,
    val selectedCalendarDate: String = "",
    val bookingCountsByDate: Map<String, Int> = emptyMap(),
    val selectedTab: AdminTab = AdminTab.AGENDA,
    val slots: List<TimelineSlot> = emptyList(),
    val showWalkInSheet: Boolean = false,
    val walkInPrefillName: String = "",
    val walkInPrefillCutStyle: String = "",
    val walkInPrefillClientId: String = "",
    val checkoutSlot: TimelineSlot.InChair? = null,
    val showStationSettings: Boolean = false,
    val showRoleManagement: Boolean = false,
    val showGallery: Boolean = false,
    val canManageRoles: Boolean = true,
    val stationSettings: StationSettingsState = StationSettingsState(),
    val waitingInLounge: Int = 0,
    val queueEntries: List<QueueWaitingEntry> = emptyList(),
    val showQueueSheet: Boolean = false,
    val isClockedIn: Boolean = false,
    val isRefreshing: Boolean = false,
    val statusMessage: String? = null,
    val hapticPulse: HapticPulse? = null
)
