package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Apple-HIG inspired Bharatiya Shiksha White-Label Palette
val BrandSaffron = Color(0xFFFF6B00)
val BrandSaffronDark = Color(0xFFE05A00)
val BrandSaffronContainer = Color(0xFFFFEFE5)
val BrandOnSaffronContainer = Color(0xFF4A1B00)

val SlateInk = Color(0xFF0F172A)
val SlateInkSecondary = Color(0xFF334155)
val SlateMuted = Color(0xFF64748B)
val SlateHairline = Color(0xFFE2E8F0)
val SlateBorderSubtle = Color(0xFFCBD5E1)

val AlabasterCanvas = Color(0xFFF8FAFC)
val PureWhiteSurface = Color(0xFFFFFFFF)
val FrostedHeaderTint = Color(0xE6FFFFFF)
val SubtleSurfaceVariant = Color(0xFFF1F5F9)

val SuccessEmerald = Color(0xFF059669)
val SuccessContainer = Color(0xFFECFDF5)
val WarningAmber = Color(0xFFD97706)
val WarningContainer = Color(0xFFFFFBEB)
val ErrorCrimson = Color(0xFFDC2626)
val ErrorContainer = Color(0xFFFEF2F2)

// Dark mode equivalents (sleek Apple dark slate)
val DarkCanvas = Color(0xFF0B1120)
val DarkSurface = Color(0xFF131C31)
val DarkSurfaceVariant = Color(0xFF1E293B)
val DarkHairline = Color(0xFF283548)
val DarkTextPrimary = Color(0xFFF8FAFC)
val DarkTextMuted = Color(0xFF94A3B8)

fun parseBrandColor(hex: String?, fallback: Color): Color {
    if (hex.isNullOrBlank()) return fallback
    val clean = hex.trim().removePrefix("#")
    if (clean.length != 6 && clean.length != 8) return fallback
    return runCatching {
        val value = clean.toLong(16)
        if (clean.length == 6) Color(0xFF000000L or value) else Color(value)
    }.getOrElse { fallback }
}
