package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.SurfaceContrast
import com.example.data.ThemeConfig
import com.example.data.ThemePreset

@Immutable
data class PanelExtendedColors(
    val primaryAccent: Color = CrimsonPrimary,
    val secondaryAccent: Color = CrimsonAccent,
    val voidBackground: Color = ObsidianVoid,
    val cardBackground: Color = ObsidianSurface,
    val cardElevated: Color = ObsidianElevated,
    val borderSubtle: Color = OutlineSubtle,
    val statusOnline: Color = ShizukuOnlineGreen,
    val statusOffline: Color = ShizukuOfflineRed,
    val warning: Color = WarningAmber,
    val gridIntensity: Float = 0.65f
)

val LocalPanelColors = staticCompositionLocalOf { PanelExtendedColors() }

private val PanelShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun FFPanelTheme(
    themeConfig: ThemeConfig = ThemeConfig(),
    content: @Composable () -> Unit
) {
    val primary = Color(themeConfig.preset.primaryHex)
    val accent = Color(themeConfig.preset.accentHex)

    val (bg, surface, container, elevated) = when (themeConfig.contrast) {
        SurfaceContrast.OBSIDIAN -> listOf(
            ObsidianVoid,
            ObsidianSurface,
            ObsidianContainer,
            ObsidianElevated
        )
        SurfaceContrast.CARBON -> listOf(
            CarbonVoid,
            CarbonSurface,
            CarbonContainer,
            CarbonElevated
        )
    }

    val colorScheme = darkColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = primary.copy(alpha = 0.18f),
        onPrimaryContainer = accent,
        secondary = accent,
        onSecondary = Color.White,
        secondaryContainer = container,
        onSecondaryContainer = TextPrimary,
        tertiary = ShizukuOnlineGreen,
        onTertiary = ObsidianVoid,
        background = bg,
        onBackground = TextPrimary,
        surface = surface,
        onSurface = TextPrimary,
        surfaceVariant = container,
        onSurfaceVariant = TextSecondary,
        surfaceContainerLowest = bg,
        surfaceContainerLow = surface,
        surfaceContainer = container,
        surfaceContainerHigh = elevated,
        surfaceContainerHighest = elevated,
        outline = OutlineSubtle,
        outlineVariant = primary.copy(alpha = 0.35f),
        error = ShizukuOfflineRed,
        onError = Color.White
    )

    val extended = PanelExtendedColors(
        primaryAccent = primary,
        secondaryAccent = accent,
        voidBackground = bg,
        cardBackground = surface,
        cardElevated = elevated,
        borderSubtle = OutlineSubtle,
        statusOnline = ShizukuOnlineGreen,
        statusOffline = ShizukuOfflineRed,
        warning = WarningAmber,
        gridIntensity = themeConfig.gridIntensity
    )

    CompositionLocalProvider(LocalPanelColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = PanelShapes,
            content = content
        )
    }
}
