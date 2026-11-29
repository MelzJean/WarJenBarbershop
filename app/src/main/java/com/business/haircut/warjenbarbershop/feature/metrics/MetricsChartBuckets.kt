package com.business.haircut.warjenbarbershop.feature.metrics

import com.business.haircut.warjenbarbershop.domain.model.Appointment
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

internal fun buildCustomerChartPoints(
    period: MetricsPeriod,
    paidAppts: List<Appointment>,
    gross: Double,
    fallbackCount: Int
): List<DailyBarPoint> {
    val cal = Calendar.getInstance()
    val hasActivity = paidAppts.isNotEmpty() || fallbackCount > 0 || gross > 0.0
    val labels: List<String>
    val activeIdx: Int
    when (period) {
        MetricsPeriod.TODAY -> {
            val hour = cal.get(Calendar.HOUR_OF_DAY)
            labels = listOf("9a", "11a", "1p", "3p", "5p", "7p")
            activeIdx = ((hour - 9) / 2).coerceIn(0, labels.lastIndex)
        }
        MetricsPeriod.THIS_WEEK -> {
            labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            activeIdx = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
        }
        MetricsPeriod.THIS_MONTH -> {
            labels = listOf("W1", "W2", "W3", "W4")
            activeIdx = ((cal.get(Calendar.DAY_OF_MONTH) - 1) / 7).coerceIn(0, 3)
        }
    }
    val counts = IntArray(labels.size)
    if (paidAppts.isNotEmpty()) {
        val dateFmt = SimpleDateFormat("MMM dd, yyyy", Locale.US)
        paidAppts.forEach { appt ->
            val idx = bucketIndexFor(appt, period, activeIdx, labels.lastIndex, dateFmt)
            counts[idx]++
        }
    } else {
        counts[activeIdx] = fallbackCount
    }
    val maxCount = (counts.maxOrNull() ?: 1).coerceAtLeast(1)
    return labels.mapIndexed { idx, label ->
        val c = counts[idx]
        DailyBarPoint(
            dayInitial = label,
            fraction = if (c > 0) (c.toFloat() / maxCount).coerceIn(0.15f, 1f) else 0f,
            customerCount = c,
            isHighlighted = idx == activeIdx && hasActivity,
            isInactive = c == 0
        )
    }
}

private fun bucketIndexFor(
    appt: Appointment,
    period: MetricsPeriod,
    fallbackIdx: Int,
    maxIdx: Int,
    dateFmt: SimpleDateFormat
): Int {
    if (period == MetricsPeriod.TODAY) {
        val hour = parseHour24(appt.startTime) ?: return fallbackIdx
        return ((hour - 9) / 2).coerceIn(0, maxIdx)
    }
    val parsed = runCatching { dateFmt.parse(appt.endTime.trim()) }.getOrNull() ?: return fallbackIdx
    val c = Calendar.getInstance().apply { time = parsed }
    return if (period == MetricsPeriod.THIS_WEEK) {
        (c.get(Calendar.DAY_OF_WEEK) + 5) % 7
    } else {
        ((c.get(Calendar.DAY_OF_MONTH) - 1) / 7).coerceIn(0, maxIdx)
    }
}

private fun parseHour24(raw: String): Int? {
    val clean = raw.trim().uppercase(Locale.US)
    if (clean.isBlank() || clean.startsWith("NOW")) return null
    val parts = clean.substringBefore(" ").split(":")
    val hour = parts.firstOrNull()?.toIntOrNull() ?: return null
    return when {
        clean.endsWith("PM") && hour < 12 -> hour + 12
        clean.endsWith("AM") && hour == 12 -> 0
        else -> hour
    }
}
