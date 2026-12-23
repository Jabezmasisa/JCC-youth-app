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

private val JccLightColorScheme = lightColorScheme(
    primary = MidnightNavy,
    onPrimary = Color.White,
    primaryContainer = SoftAmber,
    onPrimaryContainer = MidnightNavy,
    secondary = MarigoldAmber,
    onSecondary = MidnightNavy,
    secondaryContainer = Color(0xFFFFF0D9),
    onSecondaryContainer = WarmAmberDark,
    tertiary = CoralTerracotta,
    onTertiary = Color.White,
    tertiaryContainer = SoftTerracotta,
    onTertiaryContainer = Color(0xFF7D2A13),
    background = AlabasterCanvas,
    onBackground = InkPrimary,
    surface = WarmPaper,
    onSurface = InkPrimary,
    surfaceVariant = SoftSand,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = WarmPaper,
    surfaceContainerLow = Color(0xFFF6F2EC),
    surfaceContainer = SoftSand,
    surfaceContainerHigh = Color(0xFFECE5DB),
    surfaceContainerHighest = Color(0xFFE5DDD1),
    outline = SandBorder,
    outlineVariant = Color(0xFFEBE4DA),
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
)

private val JccDarkColorScheme = darkColorScheme(
    primary = AmberLight,
    onPrimary = MidnightNavy,
    primaryContainer = DeepSlate,
    onPrimaryContainer = AmberLight,
    secondary = SageLight,
    onSecondary = Color(0xFF0A2A1E),
    secondaryContainer = Color(0xFF1F3B31),
    onSecondaryContainer = SageLight,
    tertiary = TerracottaLight,
    onTertiary = Color(0xFF411206),
    tertiaryContainer = Color(0xFF4A251B),
    onTertiaryContainer = TerracottaLight,
    background = NightCanvas,
    onBackground = NightInkPrimary,
    surface = NightSurface,
    onSurface = NightInkPrimary,
    surfaceVariant = NightSurfaceElevated,
    onSurfaceVariant = NightInkSecondary,
    surfaceContainerLowest = Color(0xFF0B101A),
    surfaceContainerLow = Color(0xFF141B2B),
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightSurfaceElevated,
    surfaceContainerHighest = Color(0xFF2B3754),
    outline = NightBorder,
    outlineVariant = Color(0xFF232E47),
    error = ErrorCrimsonDark,
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

val JccShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun JccYouthTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) JccDarkColorScheme else JccLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = JccTypography,
        shapes = JccShapes,
        content = content,
    )
}
