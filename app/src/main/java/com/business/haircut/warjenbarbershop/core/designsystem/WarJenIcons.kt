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
fun UserIdIcon(
    tint: Color = WarJenColors.TextMuted,
    modifier: Modifier = Modifier.size(20.dp)
) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(
            color = tint,
            radius = size.minDimension * 0.18f,
            center = Offset(size.width * 0.5f, size.height * 0.32f),
            style = stroke
        )
        val path = Path().apply {
            moveTo(size.width * 0.2f, size.height * 0.82f)
            cubicTo(
                size.width * 0.2f, size.height * 0.58f,
                size.width * 0.8f, size.height * 0.58f,
                size.width * 0.8f, size.height * 0.82f
            )
        }
        drawPath(path = path, color = tint, style = stroke)
    }
}

@Composable
fun LockPinIcon(
    tint: Color = WarJenColors.TextMuted,
    modifier: Modifier = Modifier.size(20.dp)
) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val bodyTop = size.height * 0.45f
        drawRoundRect(
            color = tint,
            topLeft = Offset(size.width * 0.22f, bodyTop),
            size = Size(size.width * 0.56f, size.height * 0.42f),
            cornerRadius = CornerRadius(2.dp.toPx()),
            style = stroke
        )
        val shackle = Path().apply {
            moveTo(size.width * 0.35f, bodyTop)
            lineTo(size.width * 0.35f, size.height * 0.28f)
            cubicTo(
                size.width * 0.35f, size.height * 0.14f,
                size.width * 0.65f, size.height * 0.14f,
                size.width * 0.65f, size.height * 0.28f
            )
            lineTo(size.width * 0.65f, bodyTop)
        }
        drawPath(path = shackle, color = tint, style = stroke)
    }
}

@Composable
fun EyeVisibilityIcon(
    visible: Boolean,
    tint: Color = WarJenColors.TextMuted,
    modifier: Modifier = Modifier.size(20.dp)
) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val eyePath = Path().apply {
            moveTo(size.width * 0.1f, size.height * 0.5f)
            quadraticTo(size.width * 0.5f, size.height * 0.18f, size.width * 0.9f, size.height * 0.5f)
            quadraticTo(size.width * 0.5f, size.height * 0.82f, size.width * 0.1f, size.height * 0.5f)
        }
        drawPath(path = eyePath, color = tint, style = stroke)
        drawCircle(
            color = tint,
            radius = size.minDimension * 0.1f,
            center = Offset(size.width * 0.5f, size.height * 0.5f)
        )
        if (visible) {
            drawLine(
                color = tint,
                start = Offset(size.width * 0.2f, size.height * 0.8f),
                end = Offset(size.width * 0.8f, size.height * 0.2f),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun BiometricArcIcon(
    tint: Color = WarJenColors.AntiqueBrass,
    modifier: Modifier = Modifier.size(22.dp)
) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
        val radii = listOf(0.44f, 0.30f, 0.16f)
        radii.forEach { factor ->
            val r = size.minDimension * factor
            drawArc(
                color = tint,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(center.x - r, center.y - r * 0.7f),
                size = Size(r * 2f, r * 2f),
                style = stroke
            )
        }
    }
}

@Composable
fun CheckMarkIcon(
    tint: Color = WarJenColors.AntiqueBrass,
    modifier: Modifier = Modifier.size(12.dp)
) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(size.width * 0.18f, size.height * 0.52f)
            lineTo(size.width * 0.42f, size.height * 0.76f)
            lineTo(size.width * 0.82f, size.height * 0.26f)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun SearchGlassIcon(
    tint: Color = WarJenColors.TextMuted,
    modifier: Modifier = Modifier.size(18.dp)
) {
    Canvas(modifier = modifier) {
        val stroke = 1.5.dp.toPx()
        val radius = size.minDimension * 0.32f
        val center = Offset(size.width * 0.42f, size.height * 0.42f)
        drawCircle(color = tint, radius = radius, center = center, style = Stroke(width = stroke))
        drawLine(
            color = tint,
            start = Offset(center.x + radius * 0.72f, center.y + radius * 0.72f),
            end = Offset(size.width * 0.88f, size.height * 0.88f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun DownloadTrayIcon(
    tint: Color = WarJenColors.TextSecondary,
    modifier: Modifier = Modifier.size(18.dp)
) {
    Canvas(modifier = modifier) {
        val stroke = 1.5.dp.toPx()
        val midX = size.width * 0.5f
        drawLine(tint, Offset(midX, size.height * 0.16f), Offset(midX, size.height * 0.68f), stroke, StrokeCap.Round)
        val arrow = Path().apply {
            moveTo(size.width * 0.28f, size.height * 0.48f)
            lineTo(midX, size.height * 0.7f)
            lineTo(size.width * 0.72f, size.height * 0.48f)
        }
        drawPath(arrow, tint, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(tint, Offset(size.width * 0.18f, size.height * 0.86f), Offset(size.width * 0.82f, size.height * 0.86f), stroke, StrokeCap.Round)
    }
}
