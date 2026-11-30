package com.business.haircut.warjenbarbershop.core.designsystem

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.util.concurrent.atomic.AtomicLong

private val modalIdCounter = AtomicLong(1L)

private class ModalSheetEntry(
    val id: Long = modalIdCounter.getAndIncrement(),
    onDismiss: () -> Unit,
    initialContent: @Composable ColumnScope.() -> Unit
) {
    var onDismiss by mutableStateOf(onDismiss)
    var content by mutableStateOf(initialContent)
}

internal class WarJenModalHostState {
    val entries = mutableStateListOf<ModalSheetEntry>()
}

private val LocalModalHostState = staticCompositionLocalOf<WarJenModalHostState?> { null }

/**
 * Hosts WarJenModalSheet overlays inside the Activity window so system IME insets always lift sheets cleanly.
 */
@Composable
fun WarJenModalHost(content: @Composable () -> Unit) {
    val hostState = remember { WarJenModalHostState() }
    CompositionLocalProvider(LocalModalHostState provides hostState) {
        Box(modifier = Modifier.fillMaxSize()) {
            content()
            hostState.entries.forEach { entry ->
                key(entry.id) {
                    BackHandler(enabled = true) { entry.onDismiss() }
                    WarJenSheetOverlay(
                        onDismissRequest = { entry.onDismiss() },
                        content = entry.content
                    )
                }
            }
        }
    }
}

/**
 * Shared tablet-adaptive bottom sheet styled in Obsidian & Antique Brass.
 */
@Composable
fun WarJenModalSheet(
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val hostState = LocalModalHostState.current
    if (hostState == null) {
        WarJenSheetOverlay(onDismissRequest = onDismissRequest, content = content)
        return
    }
    val entry = remember {
        ModalSheetEntry(onDismiss = onDismissRequest, initialContent = content)
    }
    SideEffect {
        entry.onDismiss = onDismissRequest
        entry.content = content
    }
    DisposableEffect(hostState, entry) {
        hostState.entries.add(entry)
        onDispose {
            hostState.entries.remove(entry)
        }
    }
}

@Composable
private fun WarJenSheetOverlay(
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismissRequest
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            color = WarJenColors.SurfaceSlate,
            contentColor = WarJenColors.TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 12.dp)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(WarJenColors.BorderHairline)
                )
                content()
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
