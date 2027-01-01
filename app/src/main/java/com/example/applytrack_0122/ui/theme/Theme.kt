package com.example.applytrack_0122.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ApplyTrackLightColorScheme = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = Color.White,
    primaryContainer = BrandContainer,
    onPrimaryContainer = OnBrandContainer,
    secondary = BrandCoral,
    onSecondary = Color.White,
    secondaryContainer = BrandCoralSoft,
    onSecondaryContainer = OnBrandCoralSoft,
    tertiary = SkySecondary,
    onTertiary = Color.White,
    tertiaryContainer = SkyContainer,
    onTertiaryContainer = OnSkyContainer,
    background = CanvasBackground,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = TextSecondary,
    outline = OutlineStrong,
    outlineVariant = HairlineBorder,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer
)

@Composable
fun ApplyTrackTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ApplyTrackLightColorScheme,
        typography = ApplyTrackTypography,
        shapes = ApplyTrackShapes,
        content = content
    )
}
