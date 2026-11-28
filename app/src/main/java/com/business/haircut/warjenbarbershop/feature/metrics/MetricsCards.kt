package com.business.haircut.warjenbarbershop.feature.metrics

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors

@Composable
internal fun MetricsHeroChartCard(uiState: MetricsUiState, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(WarJenColors.SurfaceSlate)
            .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Text(
            text = uiState.periodHeading,
            color = WarJenColors.TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = uiState.grossRevenue,
            color = WarJenColors.AntiqueBrass,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = WarJenColors.TextSecondary)) { append("${uiState.tipsText} • ") }
                withStyle(SpanStyle(color = WarJenColors.TextPrimary, fontWeight = FontWeight.SemiBold)) {
                    append(uiState.cutsCompletedText)
                }
            },
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(thickness = 1.dp, color = WarJenColors.BorderSubtle)
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(96.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            uiState.weeklyBars.forEach { bar ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val barHeight = (76f * bar.fraction.coerceIn(0.12f, 1f)).dp
                    val barColor = when {
                        bar.isHighlighted -> WarJenColors.AntiqueBrass
                        bar.isInactive -> WarJenColors.SurfaceLow
                        else -> WarJenColors.BorderSubtle
                    }
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .height(barHeight)
                            .clip(RoundedCornerShape(3.dp))
                            .background(barColor)
                            .then(
                                if (bar.isInactive) Modifier.border(1.dp, WarJenColors.BorderSubtle, RoundedCornerShape(3.dp))
                                else Modifier
                            )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = bar.dayInitial,
                        color = if (bar.isHighlighted) WarJenColors.AntiqueBrass else WarJenColors.TextMuted,
                        fontSize = 10.sp,
                        fontWeight = if (bar.isHighlighted) FontWeight.Bold else FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
internal fun RealtimeBarGraphCard(uiState: MetricsUiState, modifier: Modifier = Modifier) {
    val chartSubtitle = when (uiState.selectedPeriod) {
        MetricsPeriod.TODAY -> "Hourly breakdown (Today)"
        MetricsPeriod.THIS_WEEK -> "Daily breakdown (Mon–Sun)"
        MetricsPeriod.THIS_MONTH -> "Weekly breakdown (Weeks 1–4)"
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(WarJenColors.SurfaceSlate)
            .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "REALTIME BAR GRAPH • CUSTOMERS",
            color = WarJenColors.TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "$chartSubtitle • ${uiState.cutsCompletedText}", color = WarJenColors.TextMuted, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(136.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            uiState.weeklyBars.forEach { bar ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = bar.customerCount.toString(),
                        color = if (bar.isHighlighted) WarJenColors.AntiqueBrass else WarJenColors.TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val barHeight = (88f * bar.fraction.coerceIn(0.08f, 1f)).dp
                    val barColor = when {
                        bar.isHighlighted -> WarJenColors.AntiqueBrass
                        bar.isInactive -> WarJenColors.SurfaceLow
                        else -> WarJenColors.TextSecondary
                    }
                    Box(
                        modifier = Modifier
                            .width(26.dp)
                            .height(barHeight)
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(barColor)
                            .then(
                                if (bar.isInactive) Modifier.border(1.dp, WarJenColors.BorderSubtle, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                else Modifier
                            )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = bar.dayInitial,
                        color = if (bar.isHighlighted) WarJenColors.AntiqueBrass else WarJenColors.TextMuted,
                        fontSize = 10.sp,
                        fontWeight = if (bar.isHighlighted) FontWeight.Bold else FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
internal fun MetricsKpiRow(uiState: MetricsUiState, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        KpiCard("AVG TICKET", uiState.avgTicket, uiState.avgTicketDelta, WarJenColors.AntiqueBrass, Modifier.weight(1f))
        KpiCard("OCCUPANCY", uiState.occupancy, uiState.occupancyHours, WarJenColors.TextSecondary, Modifier.weight(1f))
    }
}

@Composable
private fun KpiCard(title: String, value: String, subtitle: String, subtitleColor: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(WarJenColors.SurfaceSlate)
            .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(text = title, color = WarJenColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = value, color = WarJenColors.TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = subtitle, color = subtitleColor, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
internal fun TopServicesCard(services: List<ServiceRevenueItem>, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(WarJenColors.SurfaceSlate)
            .border(1.dp, WarJenColors.BorderHairline, RoundedCornerShape(8.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(text = "Top Revenue Services", color = WarJenColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        services.forEach { item ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = item.name, color = WarJenColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = item.amountText,
                        color = if (item.isTop) WarJenColors.AntiqueBrass else WarJenColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(WarJenColors.SurfaceLowest)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(item.progress.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (item.isTop) WarJenColors.AntiqueBrass else WarJenColors.ProgressSilver)
                    )
                }
            }
        }
    }
}
