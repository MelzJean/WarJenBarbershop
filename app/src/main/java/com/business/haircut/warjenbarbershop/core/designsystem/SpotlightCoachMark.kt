package com.business.haircut.warjenbarbershop.core.designsystem

import androidx.compose.animation.core.animateRectAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.staticCompositionLocalOf
import kotlin.math.max
import kotlin.math.roundToInt

@Immutable
data class SpotlightStep(
    val targetKey: String,
    val title: String,
    val description: String,
    val isCircular: Boolean = false
)

class SpotlightRegistry {
    internal val targets = mutableStateMapOf<String, Rect>()
}

val LocalSpotlightRegistry = staticCompositionLocalOf<SpotlightRegistry?> { null }

@Composable
fun ProvideSpotlightRegistry(content: @Composable (SpotlightRegistry) -> Unit) {
    val registry = remember { SpotlightRegistry() }
    CompositionLocalProvider(LocalSpotlightRegistry provides registry) {
        content(registry)
    }
}

fun Modifier.spotlightTarget(key: String): Modifier = composed {
    val registry = LocalSpotlightRegistry.current
    onGloballyPositioned { coords ->
        registry?.targets?.put(key, coords.boundsInRoot())
    }
}

@Composable
fun SpotlightCoachMarkOverlay(
    steps: List<SpotlightStep>,
    registry: SpotlightRegistry,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeSteps = steps.filter { registry.targets[it.targetKey]?.let { r -> !r.isEmpty } == true }
    if (activeSteps.isEmpty()) return
    var currentIndex by remember(activeSteps.size) { mutableIntStateOf(0) }
    val safeIndex = currentIndex.coerceIn(0, activeSteps.lastIndex)
    val step = activeSteps[safeIndex]
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        val rootWidthPx = with(density) { maxWidth.toPx() }
        val rootHeightPx = with(density) { maxHeight.toPx() }
        val padPx = with(density) { 8.dp.toPx() }
        val rawRect = registry.targets[step.targetKey]
            ?: Rect(rootWidthPx * 0.2f, rootHeightPx * 0.35f, rootWidthPx * 0.8f, rootHeightPx * 0.45f)
        val paddedTarget = Rect(
            left = (rawRect.left - padPx).coerceAtLeast(4f),
            top = (rawRect.top - padPx).coerceAtLeast(4f),
            right = (rawRect.right + padPx).coerceAtMost(rootWidthPx - 4f),
            bottom = (rawRect.bottom + padPx).coerceAtMost(rootHeightPx - 4f)
        )
        val animRect by animateRectAsState(targetValue = paddedTarget, animationSpec = tween(320), label = "spotlight")
        val cornerPx = with(density) { 12.dp.toPx() }
        val strokePx = with(density) { 2.dp.toPx() }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            drawRect(Color.Black.copy(alpha = 0.72f))
            if (step.isCircular) {
                val radius = max(animRect.width, animRect.height) / 2f
                drawCircle(color = Color.Transparent, radius = radius, center = animRect.center, blendMode = BlendMode.Clear)
                drawCircle(color = WarJenColors.AntiqueBrass, radius = radius, center = animRect.center, style = Stroke(strokePx))
            } else {
                val topLeft = Offset(animRect.left, animRect.top)
                val boxSize = Size(animRect.width, animRect.height)
                drawRoundRect(color = Color.Transparent, topLeft = topLeft, size = boxSize, cornerRadius = CornerRadius(cornerPx, cornerPx), blendMode = BlendMode.Clear)
                drawRoundRect(color = WarJenColors.AntiqueBrass, topLeft = topLeft, size = boxSize, cornerRadius = CornerRadius(cornerPx, cornerPx), style = Stroke(strokePx))
            }
        }

        val placeBelow = animRect.center.y < rootHeightPx * 0.55f
        val marginPx = with(density) { 16.dp.toPx() }
        val cardWidthPx = with(density) { 320.dp.toPx() }.coerceAtMost(rootWidthPx - marginPx * 2)
        val cardLeftPx = (animRect.center.x - cardWidthPx / 2f).coerceIn(marginPx, (rootWidthPx - marginPx - cardWidthPx).coerceAtLeast(marginPx))
        val approxCardHeightPx = with(density) { 154.dp.toPx() }
        val gapPx = with(density) { 10.dp.toPx() }
        val cardTopPx = if (placeBelow) {
            (animRect.bottom + gapPx).coerceAtMost(rootHeightPx - approxCardHeightPx - marginPx)
        } else {
            (animRect.top - approxCardHeightPx - gapPx).coerceAtLeast(marginPx)
        }
        val arrowOffsetX = (animRect.center.x - cardLeftPx).coerceIn(with(density) { 24.dp.toPx() }, cardWidthPx - with(density) { 24.dp.toPx() })

        Column(
            modifier = Modifier
                .offset { IntOffset(cardLeftPx.roundToInt(), cardTopPx.roundToInt()) }
                .widthIn(max = 320.dp)
        ) {
            if (placeBelow) TooltipArrow(pointUp = true, xCenterPx = arrowOffsetX)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(WarJenColors.SurfaceSlate)
                    .border(1.dp, WarJenColors.AntiqueBrass, RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${safeIndex + 1} of ${activeSteps.size}", color = WarJenColors.AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Skip", color = WarJenColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable(onClick = onFinish).padding(horizontal = 4.dp))
                }
                Text(step.title, color = WarJenColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(step.description, color = WarJenColors.TextSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .align(Alignment.End)
                        .clip(RoundedCornerShape(8.dp))
                        .background(WarJenColors.AntiqueBrass)
                        .clickable {
                            if (safeIndex < activeSteps.lastIndex) currentIndex = safeIndex + 1 else onFinish()
                        }
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(if (safeIndex < activeSteps.lastIndex) "Next" else "Done", color = WarJenColors.Obsidian, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            if (!placeBelow) TooltipArrow(pointUp = false, xCenterPx = arrowOffsetX)
        }
    }
}

@Composable
private fun TooltipArrow(pointUp: Boolean, xCenterPx: Float) {
    Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
        val halfW = 8.dp.toPx()
        val path = Path().apply {
            if (pointUp) {
                moveTo(xCenterPx, 0f); lineTo(xCenterPx - halfW, size.height); lineTo(xCenterPx + halfW, size.height)
            } else {
                moveTo(xCenterPx, size.height); lineTo(xCenterPx - halfW, 0f); lineTo(xCenterPx + halfW, 0f)
            }
            close()
        }
        drawPath(path, color = WarJenColors.AntiqueBrass)
    }
}
