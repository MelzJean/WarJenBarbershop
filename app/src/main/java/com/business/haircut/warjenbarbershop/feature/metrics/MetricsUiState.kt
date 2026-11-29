package com.business.haircut.warjenbarbershop.feature.metrics

import androidx.compose.runtime.Immutable

enum class MetricsPeriod(val label: String) {
    TODAY("Today"),
    THIS_WEEK("This Week"),
    THIS_MONTH("This Month")
}

@Immutable
data class DailyBarPoint(
    val dayInitial: String,
    val fraction: Float,
    val customerCount: Int = 0,
    val isHighlighted: Boolean = false,
    val isInactive: Boolean = false
)

@Immutable
data class ServiceRevenueItem(
    val id: String,
    val name: String,
    val amountText: String,
    val progress: Float,
    val isTop: Boolean = false
)

@Immutable
data class MetricsUiState(
    val headerTitle: String = "My Sales",
    val chairLabel: String = "Chair 01",
    val selectedPeriod: MetricsPeriod = MetricsPeriod.THIS_WEEK,
    val periodHeading: String = "GROSS REVENUE (THIS WEEK)",
    val grossRevenue: String = "₱0.00",
    val tipsText: String = "+₱0.00 tips",
    val cutsCompletedText: String = "0 cuts completed",
    val weeklyBars: List<DailyBarPoint> = emptyList(),
    val avgTicket: String = "₱0.00",
    val avgTicketDelta: String = "No prior data",
    val occupancy: String = "0%",
    val occupancyHours: String = "0 hrs in chair",
    val topServices: List<ServiceRevenueItem> = emptyList(),
    val availableBalance: String = "₱0.00",
    val showWithdrawSheet: Boolean = false,
    val statusMessage: String? = null
)
