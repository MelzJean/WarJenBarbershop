package com.business.haircut.warjenbarbershop.feature.metrics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.business.haircut.warjenbarbershop.core.platform.DeviceStorageHelper
import com.business.haircut.warjenbarbershop.domain.model.Appointment
import com.business.haircut.warjenbarbershop.domain.model.AppointmentStatus
import com.business.haircut.warjenbarbershop.domain.model.ShopService
import com.business.haircut.warjenbarbershop.domain.repository.AgendaRepository
import com.business.haircut.warjenbarbershop.domain.repository.EmailEngineService
import com.business.haircut.warjenbarbershop.domain.repository.FinanceRepository
import com.business.haircut.warjenbarbershop.domain.repository.ShopRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class MetricsViewModel(
    private val financeRepository: FinanceRepository,
    private val emailEngineService: EmailEngineService,
    private val agendaRepository: AgendaRepository? = null,
    private val shopRepository: ShopRepository? = null,
    private val deviceStorageHelper: DeviceStorageHelper? = null
) : ViewModel() {

    private val selectedPeriodFlow = MutableStateFlow(MetricsPeriod.TODAY)
    private val _uiState = MutableStateFlow(MetricsUiState(selectedPeriod = MetricsPeriod.TODAY, periodHeading = "GROSS REVENUE (TODAY)"))
    val uiState: StateFlow<MetricsUiState> = _uiState.asStateFlow()

    init {
        val apptsFlow = agendaRepository?.appointments ?: MutableStateFlow(emptyList())
        val servicesFlow = shopRepository?.services ?: MutableStateFlow(emptyList())
        val clockFlow = shopRepository?.clockLogs ?: MutableStateFlow(emptyList())
        combine(
            combine(financeRepository.transactions, financeRepository.availableBalance, apptsFlow, selectedPeriodFlow) { txs, bal, appts, period ->
                MetricsInputs(txs, bal, appts, period)
            },
            servicesFlow,
            clockFlow
        ) { inputs, services, clockLogs ->
            val periodAppts = filterByPeriod(inputs.appts, inputs.period)
            val paidAppts = periodAppts.filter { it.status == AppointmentStatus.PAID }
            val activeAppts = periodAppts.filter { it.status == AppointmentStatus.PAID || it.status == AppointmentStatus.IN_CHAIR }
            val gross = if (inputs.txs.isNotEmpty() && inputs.period == MetricsPeriod.THIS_MONTH) {
                inputs.txs.sumOf { it.grossAmount }
            } else if (paidAppts.isNotEmpty()) {
                paidAppts.sumOf { it.priceAmount }
            } else {
                inputs.txs.sumOf { it.grossAmount }
            }
            val tips = inputs.txs.sumOf { it.tipAmount }
            val count = if (paidAppts.isNotEmpty()) paidAppts.size else inputs.txs.size
            val avg = if (count > 0) gross / count else 0.0
            val avgDelta = when {
                count == 0 -> "No cuts recorded"
                tips > 0.0 -> String.format(Locale.US, "Avg tip ₱%.0f", tips / count)
                else -> "Across $count ${if (count == 1) "cut" else "cuts"}"
            }
            val activeBarbers = clockLogs.count { it.isClockedIn && !it.roleLabel.equals("Manager", ignoreCase = true) }.coerceAtLeast(1)
            val (occupancyPct, occupancyHours) = computeOccupancy(activeAppts, services, inputs.period, activeBarbers)
            val bars = buildBars(inputs.period, gross, count)
            val heading = when (inputs.period) {
                MetricsPeriod.TODAY -> "GROSS REVENUE (TODAY)"
                MetricsPeriod.THIS_WEEK -> "GROSS REVENUE (THIS WEEK)"
                MetricsPeriod.THIS_MONTH -> "GROSS REVENUE (THIS MONTH)"
            }
            _uiState.update { state ->
                state.copy(
                    selectedPeriod = inputs.period,
                    periodHeading = heading,
                    grossRevenue = String.format(Locale.US, "₱%.2f", gross),
                    tipsText = String.format(Locale.US, "+₱%.2f tips", tips),
                    cutsCompletedText = "$count cuts completed",
                    weeklyBars = bars,
                    avgTicket = String.format(Locale.US, "₱%.2f", avg),
                    avgTicketDelta = avgDelta,
                    occupancy = "$occupancyPct%",
                    occupancyHours = occupancyHours,
                    availableBalance = String.format(Locale.US, "₱%.2f", inputs.bal)
                )
            }
        }.launchIn(viewModelScope)
    }

    fun onPeriodSelected(period: MetricsPeriod) {
        selectedPeriodFlow.value = period
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun onDownloadStatementClick() {
        val helper = deviceStorageHelper ?: run {
            _uiState.update { it.copy(statusMessage = "Storage helper unavailable.") }
            return
        }
        val state = _uiState.value
        val periodSlug = state.selectedPeriod.name.lowercase(Locale.US)
        val csv = buildString {
            appendLine("Period,Gross Revenue,Tips,Cuts Completed,Avg Ticket,Occupancy,Chair Hours")
            appendLine("\"${state.selectedPeriod.label}\",\"${state.grossRevenue}\",\"${state.tipsText}\",\"${state.cutsCompletedText}\",\"${state.avgTicket}\",\"${state.occupancy}\",\"${state.occupancyHours}\"")
        }
        viewModelScope.launch {
            val saved = helper.saveTextToDownloads("warjen_statement_$periodSlug.csv", csv)
            _uiState.update {
                it.copy(statusMessage = if (saved) "Statement saved to Downloads/WarJenBarbershop." else "Could not save statement.")
            }
        }
    }

    fun onWithdrawClick() = Unit
    fun onDismissWithdraw() = Unit
    fun onDispatchPayout(destination: String) = Unit

    private fun computeOccupancy(
        appts: List<Appointment>,
        services: List<ShopService>,
        period: MetricsPeriod,
        activeBarbers: Int
    ): Pair<Int, String> {
        val totalMinutes = appts.sumOf { appt ->
            services.firstOrNull { appt.serviceTitle.contains(it.title, ignoreCase = true) }?.durationMins ?: 45
        }
        val hoursInChair = totalMinutes / 60.0
        val periodCapacityHours = when (period) {
            MetricsPeriod.TODAY -> 10.0 * activeBarbers
            MetricsPeriod.THIS_WEEK -> 70.0 * activeBarbers
            MetricsPeriod.THIS_MONTH -> 300.0 * activeBarbers
        }
        val pct = ((hoursInChair / periodCapacityHours) * 100.0).roundToInt().coerceIn(0, 100)
        val hoursText = if (totalMinutes == 0) "0 hrs in chair" else String.format(Locale.US, "%.1f hrs in chair", hoursInChair)
        return pct to hoursText
    }

    private fun filterByPeriod(appts: List<Appointment>, period: MetricsPeriod): List<Appointment> {
        val fmt = SimpleDateFormat("MMM dd, yyyy", Locale.US)
        val now = Calendar.getInstance()
        val todayStr = fmt.format(now.time)
        return appts.filter { appt ->
            val dateLabel = appt.endTime.trim()
            when (period) {
                MetricsPeriod.TODAY -> dateLabel.isBlank() || dateLabel.equals(todayStr, ignoreCase = true)
                MetricsPeriod.THIS_WEEK -> isWithinDays(dateLabel, fmt, now, 7)
                MetricsPeriod.THIS_MONTH -> isWithinDays(dateLabel, fmt, now, 30)
            }
        }
    }

    private fun isWithinDays(dateLabel: String, fmt: SimpleDateFormat, now: Calendar, days: Int): Boolean {
        if (dateLabel.isBlank()) return true
        val parsed: Date = runCatching { fmt.parse(dateLabel) }.getOrNull() ?: return true
        val diffMillis = now.timeInMillis - parsed.time
        return diffMillis in -(24L * 3_600_000L)..(days * 24L * 3_600_000L)
    }

    private fun buildBars(period: MetricsPeriod, gross: Double, count: Int): List<DailyBarPoint> {
        val cal = Calendar.getInstance()
        val hasActivity = count > 0 || gross > 0.0
        val labels: List<String>
        val activeIdx: Int
        when (period) {
            MetricsPeriod.TODAY -> {
                val hour = cal.get(Calendar.HOUR_OF_DAY)
                labels = listOf("9a", "11a", "1p", "3p", "5p", "7p")
                activeIdx = ((hour - 9) / 2).coerceIn(0, labels.lastIndex)
            }
            MetricsPeriod.THIS_WEEK -> {
                labels = listOf("M", "T", "W", "T", "F", "S", "S")
                activeIdx = ((cal.get(Calendar.DAY_OF_WEEK) + 5) % 7)
            }
            MetricsPeriod.THIS_MONTH -> {
                labels = listOf("W1", "W2", "W3", "W4")
                activeIdx = ((cal.get(Calendar.DAY_OF_MONTH) - 1) / 7).coerceIn(0, 3)
            }
        }
        val counts = labels.indices.map { idx -> if (idx == activeIdx) count else 0 }
        val maxCount = (counts.maxOrNull() ?: 1).coerceAtLeast(1)
        return labels.mapIndexed { idx, label ->
            val c = counts[idx]
            DailyBarPoint(
                dayInitial = label,
                fraction = if (c > 0) (c.toFloat() / maxCount).coerceIn(0.18f, 1f) else 0.08f,
                customerCount = c,
                isHighlighted = idx == activeIdx && hasActivity,
                isInactive = c == 0
            )
        }
    }
}

private data class MetricsInputs(
    val txs: List<com.business.haircut.warjenbarbershop.domain.model.LedgerTransaction>,
    val bal: Double,
    val appts: List<Appointment>,
    val period: MetricsPeriod
)
