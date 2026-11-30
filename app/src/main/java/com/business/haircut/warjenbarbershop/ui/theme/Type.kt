package com.business.haircut.warjenbarbershop.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val googleSansName = DeviceFontFamilyName("google-sans")

val WarJenFontFamily = FontFamily(
    Font(googleSansName, weight = FontWeight.Normal),
    Font(googleSansName, weight = FontWeight.Medium),
    Font(googleSansName, weight = FontWeight.SemiBold),
    Font(googleSansName, weight = FontWeight.Bold)
)

private val base = Typography()

val Typography = Typography(
    displayLarge = base.displayLarge.copy(fontFamily = WarJenFontFamily),
    displayMedium = base.displayMedium.copy(fontFamily = WarJenFontFamily),
    displaySmall = base.displaySmall.copy(fontFamily = WarJenFontFamily),
    headlineLarge = base.headlineLarge.copy(fontFamily = WarJenFontFamily),
    headlineMedium = base.headlineMedium.copy(fontFamily = WarJenFontFamily),
    headlineSmall = base.headlineSmall.copy(fontFamily = WarJenFontFamily),
    titleLarge = base.titleLarge.copy(fontFamily = WarJenFontFamily),
    titleMedium = base.titleMedium.copy(fontFamily = WarJenFontFamily),
    titleSmall = base.titleSmall.copy(fontFamily = WarJenFontFamily),
    bodyLarge = TextStyle(
        fontFamily = WarJenFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = base.bodyMedium.copy(fontFamily = WarJenFontFamily),
    bodySmall = base.bodySmall.copy(fontFamily = WarJenFontFamily),
    labelLarge = base.labelLarge.copy(fontFamily = WarJenFontFamily),
    labelMedium = base.labelMedium.copy(fontFamily = WarJenFontFamily),
    labelSmall = base.labelSmall.copy(fontFamily = WarJenFontFamily)
)
