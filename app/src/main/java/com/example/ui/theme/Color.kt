package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.model.AccentColorOption

// Raw FitStreak V2 Deep Cosmic Navy Glassmorphism Tokens
val DarkDeepBlackNavy = Color(0xFF080D1C)
val DarkNavyBase = Color(0xFF0B1228)
val DarkNavySurface = Color(0xFF101936)
val DarkNavySurfaceElevated = Color(0xFF182447)

val DarkGlassCardFill = Color(0x1EFFFFFF)
val DarkGlassCardFillDeep = Color(0x280E1838)
val DarkGlassCardFillHover = Color(0x2DFFFFFF)
val DarkGlassCardHighlight = Color(0x36FFFFFF)
val DarkGlassBorder = Color(0x2BFFFFFF)
val DarkGlassBorderSubtle = Color(0x1FFFFFFF)
val DarkGlassBorderBright = Color(0x4DFFFFFF)
val DarkGlassButtonFill = Color(0x24FFFFFF)
val DarkGlassNavFill = Color(0x290C1530)

val DarkTextPrimary = Color(0xFFFFFFFF)
val DarkTextSecondary = Color(0xFFE2E8F0)
val DarkTextMuted = Color(0xFF94A3B8)

// Raw FitStreak V4 Daylight Frosted Slate Tokens
val LightSlateBg = Color(0xFFF1F5FF)
val LightSlateBase = Color(0xFFE7EEFF)
val LightSlateSurface = Color(0xFFF8FAFF)
val LightSlateSurfaceElevated = Color(0xFFFFFFFF)

val LightGlassCardFill = Color(0xCCFFFFFF)
val LightGlassCardFillDeep = Color(0xD9F4F7FF)
val LightGlassCardFillHover = Color(0xEBFFFFFF)
val LightGlassCardHighlight = Color(0xFFFFFFFF)
val LightGlassBorder = Color(0x4D64748B)
val LightGlassBorderSubtle = Color(0x2E64748B)
val LightGlassBorderBright = Color(0x803B82F6)
val LightGlassButtonFill = Color(0xB8FFFFFF)
val LightGlassNavFill = Color(0xDDF4F7FF)

val LightTextPrimary = Color(0xFF0F172A)
val LightTextSecondary = Color(0xFF334155)
val LightTextMuted = Color(0xFF64748B)

// V2/V4 Core Accent Tokens
val PurplePrimary = Color(0xFF8B5CF6)
val PurpleGlow = Color(0xFFA855F7)
val PurpleSoft = Color(0x2E8B5CF6)
val PurpleOnLight = Color(0xFF6D28D9)

val ElectricBlue = Color(0xFF3B82F6)
val ElectricBlueBright = Color(0xFF60A5FA)
val ElectricBlueSoft = Color(0x2E3B82F6)
val BlueOnLight = Color(0xFF1D4ED8)

val CyanElectric = Color(0xFF22D3EE)
val CyanSoft = Color(0x2E22D3EE)
val CyanOnLight = Color(0xFF0E7490)

// Supporting Semantic Accents
val EmeraldPulse = Color(0xFF10B981)
val EmeraldSoft = Color(0x2E10B981)
val VioletMotion = Color(0xFFA78BFA)
val AmberStreak = Color(0xFFF59E0B)
val AmberSoft = Color(0x2EF59E0B)
val CoralAlert = Color(0xFFFB7185)
val CoralSoft = Color(0x2EFB7185)
val BlueSky = Color(0xFF38BDF8)
val PinkEnergy = Color(0xFFF472B6)
val LimeFresh = Color(0xFF84CC16)
val IndigoAccent = Color(0xFF818CF8)

val TextOnAccent = Color(0xFFFFFFFF)
val TextOnCyan = Color(0xFF04101B)

@Immutable
data class FitStreakPalette(
    val isDark: Boolean,
    val accentOption: AccentColorOption,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val accentOnSurface: Color,
    val backgroundBase: Color,
    val backgroundSecondary: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val glassCardFill: Color,
    val glassCardFillDeep: Color,
    val glassCardFillHover: Color,
    val glassCardHighlight: Color,
    val glassBorder: Color,
    val glassBorderSubtle: Color,
    val glassBorderBright: Color,
    val glassButtonFill: Color,
    val glassNavFill: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val dividerSubtle: Color,
    val rowPressedOverlay: Color,
    val switchTrackOff: Color
)

fun buildFitStreakPalette(
    isDark: Boolean,
    accentOption: AccentColorOption
): FitStreakPalette {
    val accentPrimary = when (accentOption) {
        AccentColorOption.PURPLE -> PurplePrimary
        AccentColorOption.BLUE -> ElectricBlue
        AccentColorOption.CYAN -> CyanElectric
    }
    val accentSecondary = when (accentOption) {
        AccentColorOption.PURPLE -> ElectricBlue
        AccentColorOption.BLUE -> CyanElectric
        AccentColorOption.CYAN -> ElectricBlue
    }
    val accentOnSurface = if (isDark) {
        when (accentOption) {
            AccentColorOption.PURPLE -> PurpleGlow
            AccentColorOption.BLUE -> ElectricBlueBright
            AccentColorOption.CYAN -> CyanElectric
        }
    } else {
        when (accentOption) {
            AccentColorOption.PURPLE -> PurpleOnLight
            AccentColorOption.BLUE -> BlueOnLight
            AccentColorOption.CYAN -> CyanOnLight
        }
    }

    return if (isDark) {
        FitStreakPalette(
            isDark = true,
            accentOption = accentOption,
            accentPrimary = accentPrimary,
            accentSecondary = accentSecondary,
            accentOnSurface = accentOnSurface,
            backgroundBase = DarkDeepBlackNavy,
            backgroundSecondary = DarkNavyBase,
            surface = DarkNavySurface,
            surfaceElevated = DarkNavySurfaceElevated,
            glassCardFill = DarkGlassCardFill,
            glassCardFillDeep = DarkGlassCardFillDeep,
            glassCardFillHover = DarkGlassCardFillHover,
            glassCardHighlight = DarkGlassCardHighlight,
            glassBorder = DarkGlassBorder,
            glassBorderSubtle = DarkGlassBorderSubtle,
            glassBorderBright = DarkGlassBorderBright,
            glassButtonFill = DarkGlassButtonFill,
            glassNavFill = DarkGlassNavFill,
            textPrimary = DarkTextPrimary,
            textSecondary = DarkTextSecondary,
            textMuted = DarkTextMuted,
            dividerSubtle = Color(0x1CFFFFFF),
            rowPressedOverlay = Color(0x14FFFFFF),
            switchTrackOff = Color(0x28FFFFFF)
        )
    } else {
        FitStreakPalette(
            isDark = false,
            accentOption = accentOption,
            accentPrimary = accentPrimary,
            accentSecondary = accentSecondary,
            accentOnSurface = accentOnSurface,
            backgroundBase = LightSlateBg,
            backgroundSecondary = LightSlateBase,
            surface = LightSlateSurface,
            surfaceElevated = LightSlateSurfaceElevated,
            glassCardFill = LightGlassCardFill,
            glassCardFillDeep = LightGlassCardFillDeep,
            glassCardFillHover = LightGlassCardFillHover,
            glassCardHighlight = LightGlassCardHighlight,
            glassBorder = LightGlassBorder,
            glassBorderSubtle = LightGlassBorderSubtle,
            glassBorderBright = LightGlassBorderBright,
            glassButtonFill = LightGlassButtonFill,
            glassNavFill = LightGlassNavFill,
            textPrimary = LightTextPrimary,
            textSecondary = LightTextSecondary,
            textMuted = LightTextMuted,
            dividerSubtle = Color(0x1F0F172A),
            rowPressedOverlay = Color(0x0D0F172A),
            switchTrackOff = Color(0x2E64748B)
        )
    }
}

val DefaultDarkPalette = buildFitStreakPalette(isDark = true, accentOption = AccentColorOption.PURPLE)

val LocalFitStreakPalette = staticCompositionLocalOf { DefaultDarkPalette }

// Theme-reactive @Composable getters preserving existing token names across all screens
val DeepBlackNavy: Color
    @Composable @ReadOnlyComposable get() = LocalFitStreakPalette.current.backgroundBase

val NavyAbyss: Color
    @Composable @ReadOnlyComposable get() = LocalFitStreakPalette.current.backgroundBase

val NavyBase: Color
    @Composable @ReadOnlyComposable get() = LocalFitStreakPalette.current.backgroundSecondary

val NavySurface: Color
    @Composable @ReadOnlyComposable get() = LocalFitStreakPalette.current.surface

val NavySurfaceElevated: Color
    @Composable @ReadOnlyComposable get() = LocalFitStreakPalette.current.surfaceElevated

val GlassCardFill: Color
    @Composable @ReadOnlyComposable get() = LocalFitStreakPalette.current.glassCardFill

val GlassCardFillDeep: Color
    @Composable @ReadOnlyComposable get() = LocalFitStreakPalette.current.glassCardFillDeep

val GlassCardFillHover: Color
    @Composable @ReadOnlyComposable get() = LocalFitStreakPalette.current.glassCardFillHover

val GlassCardHighlight: Color
    @Composable @ReadOnlyComposable get() = LocalFitStreakPalette.current.glassCardHighlight

val GlassBorder: Color
    @Composable @ReadOnlyComposable get() = LocalFitStreakPalette.current.glassBorder

val GlassBorderSubtle: Color
    @Composable @ReadOnlyComposable get() = LocalFitStreakPalette.current.glassBorderSubtle

val GlassBorderBright: Color
    @Composable @ReadOnlyComposable get() = LocalFitStreakPalette.current.glassBorderBright

val GlassButtonFill: Color
    @Composable @ReadOnlyComposable get() = LocalFitStreakPalette.current.glassButtonFill

val GlassNavFill: Color
    @Composable @ReadOnlyComposable get() = LocalFitStreakPalette.current.glassNavFill

val TextPrimary: Color
    @Composable @ReadOnlyComposable get() = LocalFitStreakPalette.current.textPrimary

val TextSecondary: Color
    @Composable @ReadOnlyComposable get() = LocalFitStreakPalette.current.textSecondary

val TextMuted: Color
    @Composable @ReadOnlyComposable get() = LocalFitStreakPalette.current.textMuted
