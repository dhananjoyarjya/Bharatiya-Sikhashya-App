package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Apple-HIG White + Pure Black Palette for Bharatiya Shiksha
val BrandSaffron = Color(0xFFFF6B00)
val BrandSaffronDark = Color(0xFFE05A00)
val BrandSaffronContainer = Color(0xFFFFEFE5)
val BrandOnSaffronContainer = Color(0xFF4A1B00)

// Apple Light Mode (Pure White + Crisp Off-White + Jet Black Ink)
val SlateInk = Color(0xFF000000)
val SlateInkSecondary = Color(0xFF1D1D1F)
val SlateMuted = Color(0xFF6E6E73)
val SlateHairline = Color(0xFFE5E5EA)
val SlateBorderSubtle = Color(0xFFD1D1D6)

val AlabasterCanvas = Color(0xFFF5F5F7)
val PureWhiteSurface = Color(0xFFFFFFFF)
val FrostedHeaderTint = Color(0xE6FFFFFF)
val SubtleSurfaceVariant = Color(0xFFEFEFF4)

// Semantic Accents (Light & Dark)
val SuccessEmerald = Color(0xFF10B981)
val SuccessEmeraldDark = Color(0xFF059669)
val SuccessContainer = Color(0xFFECFDF5)
val SuccessContainerDark = Color(0xFF062E22)
val WarningAmber = Color(0xFFF59E0B)
val WarningAmberDark = Color(0xFFD97706)
val WarningContainer = Color(0xFFFFFBEB)
val WarningContainerDark = Color(0xFF2E2105)
val ErrorCrimson = Color(0xFFDC2626)
val ErrorContainer = Color(0xFFFEF2F2)
val ErrorCrimsonDark = Color(0xFFFF453A)
val ErrorContainerDark = Color(0xFF330D0D)

// Apple Dark Mode (True OLED Black + Elevated Carbon Black + Crisp White Ink)
val DarkCanvas = Color(0xFF000000)
val DarkSurface = Color(0xFF141416)
val DarkSurfaceVariant = Color(0xFF1F1F23)
val DarkHairline = Color(0xFF2C2C2E)
val DarkBorderSubtle = Color(0xFF3A3A3C)
val DarkTextPrimary = Color(0xFFFFFFFF)
val DarkTextMuted = Color(0xFF98989D)

fun parseBrandColor(hex: String?, fallback: Color): Color {
    if (hex.isNullOrBlank()) return fallback
    val clean = hex.trim().removePrefix("#")
    if (clean.length != 6 && clean.length != 8) return fallback
    return runCatching {
        val value = clean.toLong(16)
        if (clean.length == 6) Color(0xFF000000L or value) else Color(value)
    }.getOrElse { fallback }
}
