package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val SajidurLightColorScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = BrandAmber,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFEDD5),
    onSecondaryContainer = Color(0xFF7C2D12),
    tertiary = BrandRose,
    onTertiary = Color.White,
    background = AlabasterCanvas,
    onBackground = InkPrimary,
    surface = PureWhiteSurface,
    onSurface = InkPrimary,
    surfaceVariant = PearlSurfaceHigh,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = PureWhiteSurface,
    surfaceContainerLow = AlabasterCanvas,
    surfaceContainer = PearlSurfaceHigh,
    surfaceContainerHigh = PearlSurfaceHighest,
    surfaceContainerHighest = PearlSurfaceHighest,
    outline = LightOutline,
    outlineVariant = LightOutlineSubtle,
    error = Color(0xFFE11D48),
    onError = Color.White
)

private val SajidurDarkColorScheme = darkColorScheme(
    primary = Color(0xFF00E5FF),
    onPrimary = Color(0xFF002026),
    primaryContainer = Color(0x3300E5FF),
    onPrimaryContainer = Color(0xFF00E5FF),
    secondary = Color(0xFFFFB300),
    onSecondary = Color(0xFF2A1B00),
    secondaryContainer = Color(0x33FFB300),
    onSecondaryContainer = Color(0xFFFFB300),
    tertiary = Color(0xFFFF4D6D),
    onTertiary = Color(0xFFF4F7FB),
    background = ObsidianCanvas,
    onBackground = Color(0xFFF4F7FB),
    surface = StudioSurfaceDark,
    onSurface = Color(0xFFF4F7FB),
    surfaceVariant = StudioSurfaceHighDark,
    onSurfaceVariant = Color(0xFF9BA6BA),
    surfaceContainerLowest = ObsidianCanvas,
    surfaceContainerLow = StudioSurfaceDark,
    surfaceContainer = StudioSurfaceHighDark,
    surfaceContainerHigh = StudioSurfaceHighestDark,
    surfaceContainerHighest = StudioSurfaceHighestDark,
    outline = StudioOutlineDark,
    outlineVariant = Color(0xFF1D2433),
    error = Color(0xFFFF4D6D),
    onError = Color(0xFFF4F7FB)
)

private val SajidurShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object StudioTheme {
    val palette: StudioPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalStudioPalette.current
}

@Composable
fun SajidurProTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkStudioPalette else LightStudioPalette
    val colorScheme = if (darkTheme) SajidurDarkColorScheme else SajidurLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    CompositionLocalProvider(LocalStudioPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = SajidurShapes,
            content = content
        )
    }
}
