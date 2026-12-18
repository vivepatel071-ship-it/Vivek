package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.ThemeMode

private val LightColorScheme = lightColorScheme(
    primary = Navy900,
    onPrimary = Color.White,
    primaryContainer = Teal50,
    onPrimaryContainer = Teal600,
    secondary = Teal600,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Navy900,
    tertiary = Indigo600,
    onTertiary = Color.White,
    background = Slate50,
    onBackground = Navy900,
    surface = Color.White,
    onSurface = Navy900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate700,
    outline = Slate200,
    outlineVariant = Slate300,
    error = TierRedLight,
    onError = Color.White,
    errorContainer = TierRedBgLight,
    onErrorContainer = TierRedLight
)

private val DarkColorScheme = darkColorScheme(
    primary = Teal400,
    onPrimary = Navy950,
    primaryContainer = Slate800,
    onPrimaryContainer = Teal400,
    secondary = Teal500,
    onSecondary = Navy950,
    secondaryContainer = Slate850,
    onSecondaryContainer = Color.White,
    tertiary = Indigo400,
    onTertiary = Navy950,
    background = Navy950,
    onBackground = Color(0xFFF8FAFC),
    surface = Slate850,
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Slate800,
    onSurfaceVariant = Slate300,
    outline = Slate700,
    outlineVariant = Color(0xFF293548),
    error = TierRedDark,
    onError = Navy950,
    errorContainer = TierRedBgDark,
    onErrorContainer = TierRedDark
)

val RiderShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Immutable
data class TierColors(
    val greenText: Color,
    val greenBg: Color,
    val greenBorder: Color,
    val yellowText: Color,
    val yellowBg: Color,
    val yellowBorder: Color,
    val redText: Color,
    val redBg: Color,
    val redBorder: Color,
    val isDark: Boolean
)

val LocalTierColors = staticCompositionLocalOf {
    TierColors(
        greenText = TierGreenLight,
        greenBg = TierGreenBgLight,
        greenBorder = TierGreenBorderLight,
        yellowText = TierYellowLight,
        yellowBg = TierYellowBgLight,
        yellowBorder = TierYellowBorderLight,
        redText = TierRedLight,
        redBg = TierRedBgLight,
        redBorder = TierRedBorderLight,
        isDark = false
    )
}

@Composable
fun RiderManagementTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (useDark) DarkColorScheme else LightColorScheme
    val tierColors = if (useDark) {
        TierColors(
            greenText = TierGreenDark,
            greenBg = TierGreenBgDark,
            greenBorder = TierGreenBorderDark,
            yellowText = TierYellowDark,
            yellowBg = TierYellowBgDark,
            yellowBorder = TierYellowBorderDark,
            redText = TierRedDark,
            redBg = TierRedBgDark,
            redBorder = TierRedBorderDark,
            isDark = true
        )
    } else {
        TierColors(
            greenText = TierGreenLight,
            greenBg = TierGreenBgLight,
            greenBorder = TierGreenBorderLight,
            yellowText = TierYellowLight,
            yellowBg = TierYellowBgLight,
            yellowBorder = TierYellowBorderLight,
            redText = TierRedLight,
            redBg = TierRedBgLight,
            redBorder = TierRedBorderLight,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalTierColors provides tierColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RiderTypography,
            shapes = RiderShapes,
            content = content
        )
    }
}
