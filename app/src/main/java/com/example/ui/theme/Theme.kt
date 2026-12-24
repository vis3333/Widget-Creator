package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkStudioColorScheme = darkColorScheme(
    primary = StudioCyan,
    onPrimary = StudioOnCyan,
    primaryContainer = StudioCyanDim,
    onPrimaryContainer = StudioOnDark,
    secondary = StudioIndigo,
    onSecondary = StudioOnDark,
    secondaryContainer = StudioIndigoDeep,
    onSecondaryContainer = StudioOnDark,
    tertiary = StudioAmber,
    onTertiary = StudioOnCyan,
    background = ObsidianBg,
    onBackground = StudioOnDark,
    surface = ObsidianSurface,
    onSurface = StudioOnDark,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = StudioOnDarkMuted,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceHigh,
    surfaceContainerHigh = ObsidianSurfaceHighest,
    surfaceContainerHighest = ObsidianOutline,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineSoft,
    error = StudioRose,
    onError = ObsidianBg
)

private val LightStudioColorScheme = lightColorScheme(
    primary = DaylightCyan,
    onPrimary = DaylightSurface,
    primaryContainer = DaylightSurfaceHighest,
    onPrimaryContainer = DaylightOnLight,
    secondary = DaylightIndigo,
    onSecondary = DaylightSurface,
    secondaryContainer = DaylightSurfaceHighest,
    onSecondaryContainer = DaylightOnLight,
    tertiary = StudioAmber,
    onTertiary = DaylightOnLight,
    background = DaylightBg,
    onBackground = DaylightOnLight,
    surface = DaylightSurface,
    onSurface = DaylightOnLight,
    surfaceVariant = DaylightSurfaceHigh,
    onSurfaceVariant = DaylightOnLightMuted,
    surfaceContainerLowest = DaylightSurface,
    surfaceContainerLow = DaylightBg,
    surfaceContainer = DaylightSurfaceHigh,
    surfaceContainerHigh = DaylightSurfaceHighest,
    surfaceContainerHighest = DaylightOutline,
    outline = DaylightOutline,
    outlineVariant = DaylightSurfaceHighest,
    error = StudioRose,
    onError = DaylightSurface
)

val StudioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun WidgetForgeTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkStudioColorScheme else LightStudioColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = StudioShapes,
        content = content
    )
}
