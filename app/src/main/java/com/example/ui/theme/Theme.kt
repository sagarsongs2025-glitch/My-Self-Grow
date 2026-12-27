package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = ForestMain,
    onPrimary = Color.White,
    primaryContainer = ForestTint,
    onPrimaryContainer = ForestDark,
    secondary = ForestSoft,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8E8DF),
    onSecondaryContainer = ForestDark,
    tertiary = BurnishedGold,
    onTertiary = ForestDark,
    tertiaryContainer = GoldSoft,
    onTertiaryContainer = GoldDeepText,
    background = WarmBeigeBg,
    onBackground = InkMain,
    surface = WarmIvoryCard,
    onSurface = InkMain,
    surfaceVariant = WarmChipBg,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = WarmIvoryCard,
    surfaceContainer = WarmChipBg,
    surfaceContainerHigh = WarmTrackBg,
    outline = WarmParchmentBorder,
    outlineVariant = Color(0xFFEDE6D9),
    error = DangerTerracotta,
    onError = Color.White,
    errorContainer = DangerSoft,
    onErrorContainer = DangerTerracotta,
)

private val DarkColorScheme = darkColorScheme(
    primary = ForestLeaf,
    onPrimary = NightBg,
    primaryContainer = Color(0xFF1F4535),
    onPrimaryContainer = Color(0xFFCDE5D8),
    secondary = GoldBright,
    onSecondary = NightBg,
    secondaryContainer = Color(0xFF3A3010),
    onSecondaryContainer = Color(0xFFF6E4A4),
    tertiary = GoldBright,
    onTertiary = NightBg,
    tertiaryContainer = Color(0xFF3E3314),
    onTertiaryContainer = Color(0xFFF5E29C),
    background = NightBg,
    onBackground = NightInkMain,
    surface = NightSurface,
    onSurface = NightInkMain,
    surfaceVariant = NightSurfaceHigh,
    onSurfaceVariant = NightInkMuted,
    surfaceContainerLowest = NightBg,
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightSurfaceHigh,
    surfaceContainerHigh = Color(0xFF234133),
    outline = NightBorder,
    outlineVariant = Color(0xFF213A2E),
    error = NightDanger,
    onError = NightBg,
    errorContainer = NightDangerContainer,
    onErrorContainer = Color(0xFFFFDAD8),
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

enum class ThemeMode { SYSTEM, LIGHT, DARK }

@Composable
fun MyBetterSelfTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    isHindi: Boolean = false,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = appTypography(isHindi),
        shapes = AppShapes,
        content = content,
    )
}
