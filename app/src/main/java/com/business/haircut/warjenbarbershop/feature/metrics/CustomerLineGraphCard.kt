package com.business.haircut.warjenbarbershop.feature.metrics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors

@Composable
internal fun RealtimeBarGraphCard(uiState: MetricsUiState, modifier: Modifier = Modifier) {
    val chartSubtitle = when (uiState.selectedPeriod) {
        MetricsPeriod.TODAY -> "Hourly breakdown (Today)"
        MetricsPeriod.THIS_WEEK -> "Daily breakdown (Mon–Sun)"
        MetricsPeriod.THIS_MONTH -> "Weekly breakdown (Weeks 1–4)"
    }
    val points = uiState.weeklyBars
    val maxCustomers = (points.maxOfOrNull { it.customerCount } ?: 0).coerceAtLeast(4)
    val yStep = if (maxCustomers <= 4) 1 else (maxCustomers + 3) / 4
    val yTop = yStep * 4
    val yTicks = listOf(yTop, yStep * 3, yStep * 2, yStep, 0)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(WarJenColors.SurfaceSlate)
            .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "CUSTOMERS OVER TIME",
            color = WarJenColors.TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "$chartSubtitle • ${uiState.cutsCompletedText}", color = WarJenColors.TextMuted, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "Customers", color = WarJenColors.TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(4.dp))
        CustomerLineGraphBody(points = points, yTicks = yTicks, yTop = yTop)
    }
}

@Composable
private fun CustomerLineGraphBody(
    points: List<DailyBarPoint>,
    yTicks: List<Int>,
    yTop: Int
) {
    val textMeasurer = rememberTextMeasurer()
    val valueStyle = TextStyle(color = WarJenColors.AntiqueBrass, fontSize = 10.sp, fontWeight = FontWeight.Bold)

    Row(
        modifier = Modifier.fillMaxWidth().height(168.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.width(30.dp).fillMaxHeight().padding(end = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.End
        ) {
            yTicks.forEach { tick ->
                Text(
                    text = tick.toString(),
                    color = WarJenColors.TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        Canvas(modifier = Modifier.weight(1f).fillMaxHeight()) {
            val topPad = 8.dp.toPx()
            val bottomPad = 8.dp.toPx()
            val plotHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)
            val plotBottom = topPad + plotHeight
            val axisColor = WarJenColors.TextSecondary.copy(alpha = 0.7f)
            val gridColor = WarJenColors.BorderSubtle.copy(alpha = 0.5f)
            val tickLen = 4.dp.toPx()

            for (i in 0..4) {
                val y = topPad + (i / 4f) * plotHeight
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 0.8.dp.toPx())
                drawLine(axisColor, Offset(0f, y), Offset(tickLen, y), strokeWidth = 1.dp.toPx())
            }
            drawLine(axisColor, Offset(0f, topPad), Offset(0f, plotBottom), strokeWidth = 1.5.dp.toPx())
            drawLine(axisColor, Offset(0f, plotBottom), Offset(size.width, plotBottom), strokeWidth = 1.5.dp.toPx())

            if (points.isNotEmpty()) {
                val stepX = size.width / points.size.toFloat()
                val coords = points.mapIndexed { idx, pt ->
                    val x = stepX * (idx + 0.5f)
                    val frac = (pt.customerCount.toFloat() / yTop.toFloat()).coerceIn(0f, 1f)
                    Offset(x, plotBottom - frac * plotHeight)
                }
                coords.forEach { pt ->
                    drawLine(axisColor, Offset(pt.x, plotBottom), Offset(pt.x, plotBottom + tickLen), strokeWidth = 1.dp.toPx())
                }
                val areaPath = Path().apply {
                    moveTo(coords.first().x, plotBottom)
                    coords.forEach { lineTo(it.x, it.y) }
                    lineTo(coords.last().x, plotBottom)
                    close()
                }
                drawPath(areaPath, color = WarJenColors.AntiqueBrass.copy(alpha = 0.14f))

                val linePath = Path().apply {
                    coords.forEachIndexed { idx, pt -> if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y) }
                }
                drawPath(
                    path = linePath,
                    color = WarJenColors.AntiqueBrass,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                coords.forEachIndexed { idx, pt ->
                    val bar = points[idx]
                    if (bar.isHighlighted) {
                        drawCircle(WarJenColors.AntiqueBrass.copy(alpha = 0.25f), radius = 8.dp.toPx(), center = pt)
                    }
                    val dotRadius = if (bar.isHighlighted) 5.dp.toPx() else 4.dp.toPx()
                    drawCircle(
                        color = if (bar.customerCount > 0 || bar.isHighlighted) WarJenColors.AntiqueBrass else WarJenColors.SurfaceSlate,
                        radius = dotRadius,
                        center = pt
                    )
                    drawCircle(
                        color = WarJenColors.AntiqueBrass,
                        radius = dotRadius,
                        center = pt,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    if (bar.customerCount > 0 || bar.isHighlighted) {
                        val measured = textMeasurer.measure(bar.customerCount.toString(), valueStyle)
                        val labelY = (pt.y - measured.size.height - 6.dp.toPx()).coerceAtLeast(0f)
                        val labelX = (pt.x - measured.size.width / 2f).coerceIn(0f, (size.width - measured.size.width).coerceAtLeast(0f))
                        drawText(measured, topLeft = Offset(labelX, labelY))
                    }
                }
            }
        }
    }
    if (points.isNotEmpty()) {
        Row(modifier = Modifier.fillMaxWidth().padding(start = 30.dp, top = 6.dp)) {
            points.forEach { pt ->
                Text(
                    text = pt.dayInitial,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    color = if (pt.isHighlighted) WarJenColors.AntiqueBrass else WarJenColors.TextMuted,
                    fontSize = 10.sp,
                    fontWeight = if (pt.isHighlighted) FontWeight.Bold else FontWeight.SemiBold
                )
            }
        }
    }
}
