package com.business.haircut.warjenbarbershop.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun NavDiscoverIcon(tint: Color, modifier: Modifier = Modifier.size(20.dp)) {
    Canvas(modifier = modifier) {
        val s = 1.6.dp.toPx()
        val w = size.width
        val h = size.height
        val compass = Path().apply {
            moveTo(w * 0.68f, h * 0.32f)
            lineTo(w * 0.56f, h * 0.56f)
            lineTo(w * 0.32f, h * 0.68f)
            lineTo(w * 0.44f, h * 0.44f)
            close()
        }
        drawCircle(tint, radius = w * 0.40f, style = Stroke(s))
        drawPath(compass, color = tint, style = Stroke(s, join = StrokeJoin.Round))
    }
}

@Composable
fun NavCalendarIcon(tint: Color, modifier: Modifier = Modifier.size(20.dp)) {
    Canvas(modifier = modifier) {
        val s = 1.6.dp.toPx()
        val w = size.width
        val h = size.height
        drawRoundRect(tint, topLeft = Offset(w * 0.14f, h * 0.22f), size = Size(w * 0.72f, h * 0.64f), cornerRadius = CornerRadius(3.dp.toPx()), style = Stroke(s))
        drawLine(tint, Offset(w * 0.14f, h * 0.40f), Offset(w * 0.86f, h * 0.40f), strokeWidth = s)
        drawLine(tint, Offset(w * 0.34f, h * 0.12f), Offset(w * 0.34f, h * 0.28f), strokeWidth = s, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.66f, h * 0.12f), Offset(w * 0.66f, h * 0.28f), strokeWidth = s, cap = StrokeCap.Round)
    }
}

@Composable
fun NavBookmarkIcon(tint: Color, modifier: Modifier = Modifier.size(20.dp)) {
    Canvas(modifier = modifier) {
        val s = 1.6.dp.toPx()
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.24f, h * 0.16f)
            lineTo(w * 0.76f, h * 0.16f)
            lineTo(w * 0.76f, h * 0.86f)
            lineTo(w * 0.50f, h * 0.66f)
            lineTo(w * 0.24f, h * 0.86f)
            close()
        }
        drawPath(path, color = tint, style = Stroke(s, join = StrokeJoin.Round))
    }
}

@Composable
fun NavPersonIcon(tint: Color, modifier: Modifier = Modifier.size(20.dp)) {
    Canvas(modifier = modifier) {
        val s = 1.6.dp.toPx()
        val w = size.width
        val h = size.height
        drawCircle(tint, radius = w * 0.17f, center = Offset(w * 0.50f, h * 0.32f), style = Stroke(s))
        val arc = Path().apply {
            moveTo(w * 0.18f, h * 0.86f)
            cubicTo(w * 0.18f, h * 0.60f, w * 0.82f, h * 0.60f, w * 0.82f, h * 0.86f)
        }
        drawPath(arc, color = tint, style = Stroke(s, cap = StrokeCap.Round))
    }
}

@Composable
fun NavClientsIcon(tint: Color, modifier: Modifier = Modifier.size(20.dp)) {
    Canvas(modifier = modifier) {
        val s = 1.6.dp.toPx()
        val w = size.width
        val h = size.height
        drawCircle(tint, radius = w * 0.14f, center = Offset(w * 0.38f, h * 0.34f), style = Stroke(s))
        drawCircle(tint, radius = w * 0.11f, center = Offset(w * 0.68f, h * 0.38f), style = Stroke(s))
        val mainArc = Path().apply {
            moveTo(w * 0.14f, h * 0.84f)
            cubicTo(w * 0.14f, h * 0.60f, w * 0.62f, h * 0.60f, w * 0.62f, h * 0.84f)
        }
        val sideArc = Path().apply {
            moveTo(w * 0.66f, h * 0.64f)
            cubicTo(w * 0.78f, h * 0.64f, w * 0.86f, h * 0.72f, w * 0.86f, h * 0.84f)
        }
        drawPath(mainArc, color = tint, style = Stroke(s, cap = StrokeCap.Round))
        drawPath(sideArc, color = tint, style = Stroke(s, cap = StrokeCap.Round))
    }
}

@Composable
fun NavMetricsIcon(tint: Color, modifier: Modifier = Modifier.size(20.dp)) {
    Canvas(modifier = modifier) {
        val s = 2.0.dp.toPx()
        val w = size.width
        val h = size.height
        drawLine(tint, Offset(w * 0.22f, h * 0.82f), Offset(w * 0.22f, h * 0.52f), strokeWidth = s, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.50f, h * 0.82f), Offset(w * 0.50f, h * 0.24f), strokeWidth = s, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.78f, h * 0.82f), Offset(w * 0.78f, h * 0.40f), strokeWidth = s, cap = StrokeCap.Round)
    }
}

@Composable
fun NavShopIcon(tint: Color, modifier: Modifier = Modifier.size(20.dp)) {
    Canvas(modifier = modifier) {
        val s = 1.6.dp.toPx()
        val w = size.width
        val h = size.height
        val roof = Path().apply {
            moveTo(w * 0.14f, h * 0.40f)
            lineTo(w * 0.22f, h * 0.18f)
            lineTo(w * 0.78f, h * 0.18f)
            lineTo(w * 0.86f, h * 0.40f)
            close()
        }
        drawPath(roof, color = tint, style = Stroke(s, join = StrokeJoin.Round))
        drawRoundRect(tint, topLeft = Offset(w * 0.18f, h * 0.40f), size = Size(w * 0.64f, h * 0.44f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(s))
        drawRect(tint, topLeft = Offset(w * 0.42f, h * 0.56f), size = Size(w * 0.16f, h * 0.28f), style = Stroke(s))
    }
}
