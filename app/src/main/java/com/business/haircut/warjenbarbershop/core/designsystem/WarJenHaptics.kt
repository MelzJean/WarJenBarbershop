package com.business.haircut.warjenbarbershop.core.designsystem

import android.os.SystemClock
import android.view.HapticFeedbackConstants
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import java.util.concurrent.atomic.AtomicLong

enum class HapticSignal { LIGHT, WARNING }

@Immutable
data class HapticPulse(
    val signal: HapticSignal,
    val id: Long = nextHapticId()
)

private val hapticCounter = AtomicLong(1L)
private fun nextHapticId(): Long = hapticCounter.getAndIncrement()

@Composable
fun HapticPulseEffect(pulse: HapticPulse?) {
    val view = LocalView.current
    LaunchedEffect(pulse?.id) {
        val target = pulse ?: return@LaunchedEffect
        val constant = when (target.signal) {
            HapticSignal.LIGHT -> HapticFeedbackConstants.KEYBOARD_TAP
            HapticSignal.WARNING -> HapticFeedbackConstants.LONG_PRESS
        }
        view.performHapticFeedback(constant, HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING)
    }
}

/**
 * Triggers crisp haptic feedback whenever a tap (not a drag/scroll) is consumed by an interactive element.
 */
fun Modifier.touchTapHaptics(): Modifier = composed {
    val view = LocalView.current
    pointerInput(view) {
        val touchSlop = viewConfiguration.touchSlop
        awaitPointerEventScope {
            var downId = -1L
            var downX = 0f
            var downY = 0f
            var downAtMs = 0L
            var dragged = false
            while (true) {
                val initial = awaitPointerEvent(PointerEventPass.Initial)
                val down = initial.changes.firstOrNull { it.changedToDownIgnoreConsumed() }
                if (down != null) {
                    downId = down.id.value
                    downX = down.position.x
                    downY = down.position.y
                    downAtMs = SystemClock.uptimeMillis()
                    dragged = false
                }
                if (downId != -1L && !dragged) {
                    val tracked = initial.changes.firstOrNull { it.id.value == downId }
                    if (tracked != null) {
                        val dx = tracked.position.x - downX
                        val dy = tracked.position.y - downY
                        if (dx * dx + dy * dy > touchSlop * touchSlop) dragged = true
                    }
                }
                val finalEvent = awaitPointerEvent(PointerEventPass.Final)
                val up = finalEvent.changes.firstOrNull { it.id.value == downId && it.changedToUpIgnoreConsumed() }
                if (up != null) {
                    val elapsed = SystemClock.uptimeMillis() - downAtMs
                    if (!dragged && elapsed < 500L && up.isConsumed) {
                        view.performHapticFeedback(
                            HapticFeedbackConstants.KEYBOARD_TAP,
                            HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING
                        )
                    }
                    downId = -1L
                }
            }
        }
    }
}
