package com.example.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.model.PublicBranding

val LocalBranding = staticCompositionLocalOf { PublicBranding() }
val LocalIsDarkTheme = staticCompositionLocalOf { false }

val BharatiyaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
private fun animateThemeColor(target: Color, label: String): Color {
    val color by animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
        label = label,
    )
    return color
}

@Composable
private fun animateColorScheme(target: ColorScheme, isDark: Boolean): ColorScheme {
    val primary = animateThemeColor(target.primary, "primary")
    val onPrimary = animateThemeColor(target.onPrimary, "onPrimary")
    val primaryContainer = animateThemeColor(target.primaryContainer, "primaryContainer")
    val onPrimaryContainer = animateThemeColor(target.onPrimaryContainer, "onPrimaryContainer")
    val secondary = animateThemeColor(target.secondary, "secondary")
    val onSecondary = animateThemeColor(target.onSecondary, "onSecondary")
    val secondaryContainer = animateThemeColor(target.secondaryContainer, "secondaryContainer")
    val onSecondaryContainer = animateThemeColor(target.onSecondaryContainer, "onSecondaryContainer")
    val tertiary = animateThemeColor(target.tertiary, "tertiary")
    val background = animateThemeColor(target.background, "background")
    val onBackground = animateThemeColor(target.onBackground, "onBackground")
    val surface = animateThemeColor(target.surface, "surface")
    val onSurface = animateThemeColor(target.onSurface, "onSurface")
    val surfaceVariant = animateThemeColor(target.surfaceVariant, "surfaceVariant")
    val onSurfaceVariant = animateThemeColor(target.onSurfaceVariant, "onSurfaceVariant")
    val outline = animateThemeColor(target.outline, "outline")
    val outlineVariant = animateThemeColor(target.outlineVariant, "outlineVariant")
    val error = animateThemeColor(target.error, "error")
    val errorContainer = animateThemeColor(target.errorContainer, "errorContainer")

    return if (isDark) {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondary,
            onSecondary = onSecondary,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            tertiary = tertiary,
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            outline = outline,
            outlineVariant = outlineVariant,
            error = error,
            errorContainer = errorContainer,
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondary,
            onSecondary = onSecondary,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            tertiary = tertiary,
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            outline = outline,
            outlineVariant = outlineVariant,
            error = error,
            errorContainer = errorContainer,
        )
    }
}

@Composable
fun BharatiyaShikshaTheme(
    branding: PublicBranding = PublicBranding(),
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val primaryBrand = parseBrandColor(branding.primaryColor, BrandSaffron)
    val secondaryBrand = parseBrandColor(branding.secondaryColor, SlateInk)

    val targetScheme = if (darkTheme) {
        darkColorScheme(
            primary = primaryBrand,
            onPrimary = Color.White,
            primaryContainer = primaryBrand.copy(alpha = 0.22f),
            onPrimaryContainer = Color(0xFFFFD8BD),
            secondary = Color.White,
            onSecondary = Color.Black,
            secondaryContainer = DarkSurfaceVariant,
            onSecondaryContainer = DarkTextPrimary,
            tertiary = SuccessEmerald,
            background = DarkCanvas,
            onBackground = DarkTextPrimary,
            surface = DarkSurface,
            onSurface = DarkTextPrimary,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkTextMuted,
            outline = DarkBorderSubtle,
            outlineVariant = DarkHairline,
            error = ErrorCrimsonDark,
            errorContainer = ErrorContainerDark,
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
            tertiary = SuccessEmeraldDark,
            background = AlabasterCanvas,
            onBackground = SlateInkSecondary,
            surface = PureWhiteSurface,
            onSurface = SlateInkSecondary,
            surfaceVariant = SubtleSurfaceVariant,
            onSurfaceVariant = SlateMuted,
            outline = SlateBorderSubtle,
            outlineVariant = SlateHairline,
            error = ErrorCrimson,
            errorContainer = ErrorContainer,
        )
    }

    val animatedScheme = animateColorScheme(target = targetScheme, isDark = darkTheme)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalBranding provides branding,
        LocalIsDarkTheme provides darkTheme,
    ) {
        MaterialTheme(
            colorScheme = animatedScheme,
            typography = BharatiyaTypography,
            shapes = BharatiyaShapes,
            content = content,
        )
    }
}
