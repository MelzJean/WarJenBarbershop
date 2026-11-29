package com.business.haircut.warjenbarbershop.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(pulse?.id) {
        val target = pulse ?: return@LaunchedEffect
        val type = when (target.signal) {
            HapticSignal.LIGHT -> HapticFeedbackType.TextHandleMove
            HapticSignal.WARNING -> HapticFeedbackType.LongPress
        }
        haptics.performHapticFeedback(type)
    }
}
