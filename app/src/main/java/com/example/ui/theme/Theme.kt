package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FitStreakV2ColorScheme = darkColorScheme(
    primary = PurplePrimary,
    onPrimary = TextOnAccent,
    primaryContainer = NavySurfaceElevated,
    onPrimaryContainer = PurpleGlow,
    secondary = ElectricBlue,
    onSecondary = TextOnAccent,
    secondaryContainer = NavySurfaceElevated,
    onSecondaryContainer = ElectricBlueBright,
    tertiary = CyanElectric,
    onTertiary = TextOnCyan,
    background = DeepBlackNavy,
    onBackground = TextPrimary,
    surface = NavySurface,
    onSurface = TextPrimary,
    surfaceVariant = NavySurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    outlineVariant = GlassBorderBright,
    error = CoralAlert,
    onError = TextOnAccent
)

val FitStreakShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun FitStreakTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FitStreakV2ColorScheme,
        typography = FitStreakTypography,
        shapes = FitStreakShapes,
        content = content
    )
}
