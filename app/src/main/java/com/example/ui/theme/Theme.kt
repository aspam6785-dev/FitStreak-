package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.unit.dp
import com.example.model.AccentColorOption
import com.example.model.ThemeMode

val FitStreakShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

val MaterialTheme.fitStreakTypography: FitStreakTextScale
    @Composable
    @ReadOnlyComposable
    get() = LocalFitStreakTextStyles.current

val MaterialTheme.fitStreakPalette: FitStreakPalette
    @Composable
    @ReadOnlyComposable
    get() = LocalFitStreakPalette.current

@Composable
fun resolveDarkTheme(themeMode: ThemeMode): Boolean {
    return when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
}

@Composable
fun FitStreakTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    accentColor: AccentColorOption = AccentColorOption.PURPLE,
    content: @Composable () -> Unit
) {
    val isDark = resolveDarkTheme(themeMode)
    val palette = buildFitStreakPalette(isDark = isDark, accentOption = accentColor)

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = palette.accentPrimary,
            onPrimary = TextOnAccent,
            primaryContainer = DarkNavySurfaceElevated,
            onPrimaryContainer = palette.accentOnSurface,
            secondary = palette.accentSecondary,
            onSecondary = TextOnAccent,
            secondaryContainer = DarkNavySurfaceElevated,
            onSecondaryContainer = ElectricBlueBright,
            tertiary = CyanElectric,
            onTertiary = TextOnCyan,
            background = DarkDeepBlackNavy,
            onBackground = DarkTextPrimary,
            surface = DarkNavySurface,
            onSurface = DarkTextPrimary,
            surfaceVariant = DarkNavySurfaceElevated,
            onSurfaceVariant = DarkTextSecondary,
            outline = DarkGlassBorder,
            outlineVariant = DarkGlassBorderBright,
            error = CoralAlert,
            onError = TextOnAccent
        )
    } else {
        lightColorScheme(
            primary = palette.accentOnSurface,
            onPrimary = TextOnAccent,
            primaryContainer = LightSlateBase,
            onPrimaryContainer = LightTextPrimary,
            secondary = palette.accentSecondary,
            onSecondary = TextOnAccent,
            secondaryContainer = LightSlateBase,
            onSecondaryContainer = LightTextPrimary,
            tertiary = CyanOnLight,
            onTertiary = TextOnAccent,
            background = LightSlateBg,
            onBackground = LightTextPrimary,
            surface = LightSlateSurface,
            onSurface = LightTextPrimary,
            surfaceVariant = LightSlateBase,
            onSurfaceVariant = LightTextSecondary,
            outline = LightGlassBorder,
            outlineVariant = LightGlassBorderBright,
            error = CoralAlert,
            onError = TextOnAccent
        )
    }

    CompositionLocalProvider(
        LocalFitStreakTextStyles provides FitStreakTextStyles,
        LocalFitStreakPalette provides palette
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FitStreakTypography,
            shapes = FitStreakShapes,
            content = content
        )
    }
}
