package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.PublicBranding

val LocalBranding = staticCompositionLocalOf { PublicBranding() }

val BharatiyaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun BharatiyaShikshaTheme(
    branding: PublicBranding = PublicBranding(),
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val primaryBrand = parseBrandColor(branding.primaryColor, BrandSaffron)
    val secondaryBrand = parseBrandColor(branding.secondaryColor, SlateInk)

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = primaryBrand,
            onPrimary = Color.White,
            primaryContainer = primaryBrand.copy(alpha = 0.2f),
            onPrimaryContainer = Color(0xFFFFD8BD),
            secondary = Color(0xFFE2E8F0),
            onSecondary = SlateInk,
            secondaryContainer = DarkSurfaceVariant,
            onSecondaryContainer = DarkTextPrimary,
            tertiary = SuccessEmerald,
            background = DarkCanvas,
            onBackground = DarkTextPrimary,
            surface = DarkSurface,
            onSurface = DarkTextPrimary,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkTextMuted,
            outline = DarkHairline,
            outlineVariant = DarkHairline,
            error = Color(0xFFF87171),
            errorContainer = Color(0xFF450A0A),
        )
    } else {
        lightColorScheme(
            primary = primaryBrand,
            onPrimary = Color.White,
            primaryContainer = primaryBrand.copy(alpha = 0.12f),
            onPrimaryContainer = BrandOnSaffronContainer,
            secondary = secondaryBrand,
            onSecondary = Color.White,
            secondaryContainer = SubtleSurfaceVariant,
            onSecondaryContainer = secondaryBrand,
            tertiary = SuccessEmerald,
            background = AlabasterCanvas,
            onBackground = secondaryBrand,
            surface = PureWhiteSurface,
            onSurface = secondaryBrand,
            surfaceVariant = SubtleSurfaceVariant,
            onSurfaceVariant = SlateMuted,
            outline = SlateBorderSubtle,
            outlineVariant = SlateHairline,
            error = ErrorCrimson,
            errorContainer = ErrorContainer,
        )
    }

    CompositionLocalProvider(LocalBranding provides branding) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BharatiyaTypography,
            shapes = BharatiyaShapes,
            content = content,
        )
    }
}
