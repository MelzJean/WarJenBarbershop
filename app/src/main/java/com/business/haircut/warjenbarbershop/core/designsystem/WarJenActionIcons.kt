package com.business.haircut.warjenbarbershop.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun SettingsGearIcon(
    tint: Color = WarJenColors.TextSecondary,
    modifier: Modifier = Modifier.size(18.dp)
) {
    Canvas(modifier = modifier) {
        val stroke = 1.5.dp.toPx()
        val r = size.minDimension * 0.26f
        drawCircle(color = tint, radius = r, center = center, style = Stroke(width = stroke))
        val inner = size.minDimension * 0.34f
        val outer = size.minDimension * 0.46f
        drawLine(tint, Offset(center.x, center.y - outer), Offset(center.x, center.y - inner), stroke, StrokeCap.Round)
        drawLine(tint, Offset(center.x, center.y + inner), Offset(center.x, center.y + outer), stroke, StrokeCap.Round)
        drawLine(tint, Offset(center.x - outer, center.y), Offset(center.x - inner, center.y), stroke, StrokeCap.Round)
        drawLine(tint, Offset(center.x + inner, center.y), Offset(center.x + outer, center.y), stroke, StrokeCap.Round)
    }
}

@Composable
fun BellNotificationIcon(
    tint: Color = WarJenColors.TextSecondary,
    modifier: Modifier = Modifier.size(18.dp)
) {
    Canvas(modifier = modifier) {
        val stroke = 1.4.dp.toPx()
        val bell = Path().apply {
            moveTo(size.width * 0.25f, size.height * 0.68f)
            lineTo(size.width * 0.3f, size.height * 0.4f)
            cubicTo(size.width * 0.3f, size.height * 0.2f, size.width * 0.7f, size.height * 0.2f, size.width * 0.7f, size.height * 0.4f)
            lineTo(size.width * 0.75f, size.height * 0.68f)
            lineTo(size.width * 0.82f, size.height * 0.74f)
            lineTo(size.width * 0.18f, size.height * 0.74f)
            close()
        }
        drawPath(bell, tint, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(color = tint, radius = 1.4.dp.toPx(), center = Offset(size.width * 0.5f, size.height * 0.85f))
    }
}

@Composable
fun ScissorsActionIcon(
    tint: Color = WarJenColors.AntiqueBrass,
    modifier: Modifier = Modifier.size(18.dp)
) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(color = tint, radius = size.minDimension * 0.14f, center = Offset(size.width * 0.27f, size.height * 0.28f), style = stroke)
        drawCircle(color = tint, radius = size.minDimension * 0.14f, center = Offset(size.width * 0.27f, size.height * 0.72f), style = stroke)
        drawLine(color = tint, start = Offset(size.width * 0.37f, size.height * 0.36f), end = Offset(size.width * 0.82f, size.height * 0.76f), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
        drawLine(color = tint, start = Offset(size.width * 0.37f, size.height * 0.64f), end = Offset(size.width * 0.82f, size.height * 0.24f), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
    }
}

@Composable
fun ClockActionIcon(
    tint: Color = WarJenColors.TextSecondary,
    modifier: Modifier = Modifier.size(16.dp)
) {
    Canvas(modifier = modifier) {
        val stroke = 1.5.dp.toPx()
        drawCircle(
            color = tint,
            radius = size.minDimension * 0.40f,
            center = Offset(size.width * 0.5f, size.height * 0.5f),
            style = Stroke(width = stroke)
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.5f, size.height * 0.5f),
            end = Offset(size.width * 0.5f, size.height * 0.28f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.5f, size.height * 0.5f),
            end = Offset(size.width * 0.68f, size.height * 0.58f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}
