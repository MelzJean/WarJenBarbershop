package com.business.haircut.warjenbarbershop.domain.model

import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Converts 24-hour time strings (HH:mm:ss or HH:mm) into 12-hour AM/PM format while preserving labels like "Now".
 */
fun formatTo12Hour(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isBlank() ||
        trimmed.equals("Now", ignoreCase = true) ||
        trimmed.endsWith("AM", ignoreCase = true) ||
        trimmed.endsWith("PM", ignoreCase = true)
    ) {
        return trimmed
    }
    val inputPattern = when {
        Regex("""^\d{1,2}:\d{2}:\d{2}$""").matches(trimmed) -> "HH:mm:ss"
        Regex("""^\d{1,2}:\d{2}$""").matches(trimmed) -> "HH:mm"
        else -> return trimmed
    }
    val outputPattern = if (inputPattern == "HH:mm:ss") "hh:mm:ss a" else "hh:mm a"
    return runCatching {
        val parsed = SimpleDateFormat(inputPattern, Locale.US).parse(trimmed) ?: return trimmed
        SimpleDateFormat(outputPattern, Locale.US).format(parsed)
    }.getOrDefault(trimmed)
}
