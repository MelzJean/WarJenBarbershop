package com.business.haircut.warjenbarbershop.ui.theme

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors

private val WarJenDarkColorScheme = darkColorScheme(
    primary = WarJenColors.AntiqueBrass,
    onPrimary = WarJenColors.Obsidian,
    secondary = WarJenColors.TextSecondary,
    onSecondary = WarJenColors.Obsidian,
    background = WarJenColors.Obsidian,
    onBackground = WarJenColors.TextPrimary,
    surface = WarJenColors.SurfaceSlate,
    onSurface = WarJenColors.TextPrimary,
    surfaceVariant = WarJenColors.SurfaceLow,
    onSurfaceVariant = WarJenColors.TextSecondary,
    outline = WarJenColors.BorderHairline,
    outlineVariant = WarJenColors.BorderSubtle
)

@Composable
fun WarJenBarbershopTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = WarJenDarkColorScheme,
        typography = Typography
    ) {
        CompositionLocalProvider(
            LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = WarJenFontFamily),
            content = content
        )
    }
}
