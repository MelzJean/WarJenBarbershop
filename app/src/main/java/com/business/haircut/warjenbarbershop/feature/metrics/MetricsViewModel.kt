package com.business.haircut.warjenbarbershop.feature.metrics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.business.haircut.warjenbarbershop.domain.model.AppointmentStatus
import com.business.haircut.warjenbarbershop.domain.repository.AgendaRepository
import com.business.haircut.warjenbarbershop.domain.repository.EmailEngineService
import com.business.haircut.warjenbarbershop.domain.repository.FinanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class MetricsViewModel(
    private val financeRepository: FinanceRepository,
    private val emailEngineService: EmailEngineService,
    private val agendaRepository: AgendaRepository? = null
) : ViewModel() {

    private val selectedPeriodFlow = MutableStateFlow(MetricsPeriod.TODAY)
    private val _uiState = MutableStateFlow(MetricsUiState(selectedPeriod = MetricsPeriod.TODAY, periodHeading = "GROSS REVENUE (TODAY)"))
    val uiState: StateFlow<MetricsUiState> = _uiState.asStateFlow()

    init {
        val apptsFlow = agendaRepository?.appointments ?: MutableStateFlow(emptyList())
        combine(
            financeRepository.transactions,
            financeRepository.availableBalance,
            apptsFlow,
            selectedPeriodFlow
        ) { txs, bal, appts, period ->
            val paidAppts = appts.filter { it.status == AppointmentStatus.PAID }
            val gross = if (txs.isNotEmpty()) txs.sumOf { it.grossAmount } else paidAppts.sumOf { it.priceAmount }
            val tips = txs.sumOf { it.tipAmount }
            val count = if (txs.isNotEmpty()) txs.size else paidAppts.size
            val avg = if (count > 0) gross / count else 0.0
            val bars = buildBars(period, gross, count)

            val heading = when (period) {
                MetricsPeriod.TODAY -> "GROSS REVENUE (TODAY)"
                MetricsPeriod.THIS_WEEK -> "GROSS REVENUE (THIS WEEK)"
                MetricsPeriod.THIS_MONTH -> "GROSS REVENUE (THIS MONTH)"
            }
            _uiState.update { state ->
                state.copy(
                    selectedPeriod = period,
                    periodHeading = heading,
                    grossRevenue = String.format(Locale.US, "₱%.2f", gross),
                    tipsText = String.format(Locale.US, "+₱%.2f tips", tips),
                    cutsCompletedText = "$count cuts completed",
                    weeklyBars = bars,
                    avgTicket = String.format(Locale.US, "₱%.2f", avg),
                    availableBalance = String.format(Locale.US, "₱%.2f", bal)
                )
            }
        }.launchIn(viewModelScope)
    }

    fun onPeriodSelected(period: MetricsPeriod) {
        selectedPeriodFlow.value = period
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun onDownloadStatementClick() = _uiState.update { it.copy(statusMessage = "Statement export coming soon.") }
    fun onWithdrawClick() = Unit
    fun onDismissWithdraw() = Unit
    fun onDispatchPayout(destination: String) = Unit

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
