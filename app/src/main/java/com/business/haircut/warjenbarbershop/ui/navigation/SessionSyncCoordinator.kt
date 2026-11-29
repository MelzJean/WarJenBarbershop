package com.business.haircut.warjenbarbershop.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay

/**
 * Lifecycle-aware polling coordinator that pauses automatically in the background.
 */
@Composable
internal fun SyncPollingEffect(
    key: Any?,
    fastIntervalMs: Long = 15_000L,
    directoryEveryTicks: Int = 4,
    onInitialSync: suspend () -> Unit,
    onPollFast: suspend () -> Unit,
    onPollDirectory: suspend () -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(key, lifecycleOwner) {
        onInitialSync()
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            var pollTick = 0
            while (true) {
                onPollFast()
                if (pollTick > 0 && pollTick % directoryEveryTicks == 0) {
                    onPollDirectory()
                }
                pollTick++
                delay(fastIntervalMs)
            }
        }
    }
}
