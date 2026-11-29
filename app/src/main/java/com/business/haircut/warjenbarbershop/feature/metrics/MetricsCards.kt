package com.business.haircut.warjenbarbershop.feature.metrics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
        Spacer(modifier = Modifier.height(12.dp))
        HeroTrendSparkline(points = uiState.weeklyBars)
    }
}

@Composable
private fun HeroTrendSparkline(points: List<DailyBarPoint>) {
    if (points.isEmpty()) return
    Canvas(modifier = Modifier.fillMaxWidth().height(56.dp)) {
        val topPad = 6.dp.toPx()
        val plotH = (size.height - topPad * 2).coerceAtLeast(1f)
        val stepX = size.width / points.size.toFloat()
        val coords = points.mapIndexed { idx, pt ->
            val x = stepX * (idx + 0.5f)
            val y = topPad + plotH * (1f - pt.fraction.coerceIn(0f, 1f))
            Offset(x, y)
        }
        drawLine(WarJenColors.BorderSubtle, Offset(0f, topPad + plotH), Offset(size.width, topPad + plotH), 1.dp.toPx())
        val line = Path().apply {
            coords.forEachIndexed { idx, pt -> if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y) }
        }
        drawPath(line, WarJenColors.AntiqueBrass, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        coords.forEachIndexed { idx, pt ->
            val hl = points[idx].isHighlighted
            drawCircle(
                color = if (points[idx].customerCount > 0 || hl) WarJenColors.AntiqueBrass else WarJenColors.SurfaceSlate,
                radius = if (hl) 4.dp.toPx() else 3.dp.toPx(),
                center = pt
            )
            drawCircle(WarJenColors.AntiqueBrass, if (hl) 4.dp.toPx() else 3.dp.toPx(), pt, style = Stroke(1.2.dp.toPx()))
        }
    }
    Spacer(modifier = Modifier.height(4.dp))
    Row(modifier = Modifier.fillMaxWidth()) {
        points.forEach { bar ->
            Text(
                text = bar.dayInitial,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                color = if (bar.isHighlighted) WarJenColors.AntiqueBrass else WarJenColors.TextMuted,
                fontSize = 10.sp,
                fontWeight = if (bar.isHighlighted) FontWeight.Bold else FontWeight.SemiBold
            )
        }
    }
}
