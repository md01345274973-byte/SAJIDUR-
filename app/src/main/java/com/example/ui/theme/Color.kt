package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Clean Light Theme Brand Gradient Constants
val BrandBlue = Color(0xFF2563EB)
val BrandCyan = Color(0xFF06B6D4)
val BrandAmber = Color(0xFFF97316)
val BrandViolet = Color(0xFF7C3AED)
val BrandRose = Color(0xFFEC4899)
val BrandEmerald = Color(0xFF059669)

// Fixed fallback accent references (used where explicit vivid brand accents are desired)
val ElectricCyan = Color(0xFF0891B2)
val ElectricCyanGlow = Color(0x1F06B6D4)
val MoltenAmber = Color(0xFFF59E0B)
val StudioRose = Color(0xFFE11D48)
val TrackEmerald = Color(0xFF10B981)
val TrackViolet = Color(0xFF7C3AED)

// Dark Theme Static Values
val ObsidianCanvas = Color(0xFF090B10)
val StudioSurfaceDark = Color(0xFF11151E)
val StudioSurfaceHighDark = Color(0xFF191F2C)
val StudioSurfaceHighestDark = Color(0xFF232B3B)
val StudioOutlineDark = Color(0xFF2A3347)

// Light Theme Static Values (Default Premium Clean White Studio)
val AlabasterCanvas = Color(0xFFF6F8FC)
val PureWhiteSurface = Color(0xFFFFFFFF)
val PearlSurfaceHigh = Color(0xFFEEF2F8)
val PearlSurfaceHighest = Color(0xFFE2E8F0)
val LightOutline = Color(0xFFDAE2EE)
val LightOutlineSubtle = Color(0xFFEBF0F6)
val InkPrimary = Color(0xFF0F172A)
val InkSecondary = Color(0xFF475569)
val InkTertiary = Color(0xFF64748B)

@Immutable
data class StudioPalette(
    val isDark: Boolean,
    val canvas: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val surfaceHighest: Color,
    val outline: Color,
    val outlineSubtle: Color,
    val primary: Color,
    val primaryGlow: Color,
    val onPrimaryAccent: Color,
    val secondary: Color,
    val secondaryGlow: Color,
    val rose: Color,
    val emerald: Color,
    val violet: Color,
    val pink: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val brandGradient: List<Color>,
    val warmGradient: List<Color>,
    val funnyGradient: List<Color>
)

val LightStudioPalette = StudioPalette(
    isDark = false,
    canvas = AlabasterCanvas,
    surface = PureWhiteSurface,
    surfaceHigh = PearlSurfaceHigh,
    surfaceHighest = PearlSurfaceHighest,
    outline = LightOutline,
    outlineSubtle = LightOutlineSubtle,
    primary = BrandBlue,
    primaryGlow = Color(0x1C2563EB),
    onPrimaryAccent = Color.White,
    secondary = BrandAmber,
    secondaryGlow = Color(0x1CF97316),
    rose = Color(0xFFE11D48),
    emerald = Color(0xFF059669),
    violet = Color(0xFF7C3AED),
    pink = Color(0xFFEC4899),
    textPrimary = InkPrimary,
    textSecondary = InkSecondary,
    textTertiary = InkTertiary,
    brandGradient = listOf(BrandBlue, BrandCyan),
    warmGradient = listOf(Color(0xFFF59E0B), BrandAmber),
    funnyGradient = listOf(BrandRose, BrandAmber)
)

val DarkStudioPalette = StudioPalette(
    isDark = true,
    canvas = ObsidianCanvas,
    surface = StudioSurfaceDark,
    surfaceHigh = StudioSurfaceHighDark,
    surfaceHighest = StudioSurfaceHighestDark,
    outline = StudioOutlineDark,
    outlineSubtle = Color(0xFF1D2433),
    primary = Color(0xFF00E5FF),
    primaryGlow = Color(0x3300E5FF),
    onPrimaryAccent = Color(0xFF002026),
    secondary = Color(0xFFFFB300),
    secondaryGlow = Color(0x33FFB300),
    rose = Color(0xFFFF4D6D),
    emerald = Color(0xFF10B981),
    violet = Color(0xFF8B5CF6),
    pink = Color(0xFFFF4081),
    textPrimary = Color(0xFFF4F7FB),
    textSecondary = Color(0xFF9BA6BA),
    textTertiary = Color(0xFF647088),
    brandGradient = listOf(Color(0xFF00E5FF), Color(0xFF3B82F6)),
    warmGradient = listOf(Color(0xFFFFB300), Color(0xFFF97316)),
    funnyGradient = listOf(Color(0xFFFF4081), Color(0xFFFFB300))
)

fun StudioPalette.primaryBrush(): Brush = Brush.horizontalGradient(brandGradient)
fun StudioPalette.heroAccentBrush(): Brush = Brush.horizontalGradient(listOf(BrandBlue, BrandCyan, BrandAmber))

val LocalStudioPalette = staticCompositionLocalOf { LightStudioPalette }
