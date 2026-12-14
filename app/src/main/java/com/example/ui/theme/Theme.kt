package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ArcadeDarkColorScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = ArcadeVoid,
    primaryContainer = PhosphorGreenDim,
    onPrimaryContainer = NeonGreen,
    secondary = ArcadeViolet,
    onSecondary = ArcadeTextPrimary,
    secondaryContainer = ArcadeVioletDim,
    onSecondaryContainer = ElectricPurple,
    tertiary = ArcadeCyan,
    onTertiary = ArcadeVoid,
    background = ArcadeVoid,
    onBackground = ArcadeTextPrimary,
    surface = ArcadeSurface,
    onSurface = ArcadeTextPrimary,
    surfaceVariant = ArcadeSurfaceElevated,
    onSurfaceVariant = ArcadeTextSecondary,
    error = ArcadeCrimson,
    onError = ArcadeTextPrimary,
    errorContainer = ArcadeCrimsonDim,
    onErrorContainer = ArcadeCrimson,
    outline = ArcadeBorderSubtle,
    outlineVariant = ArcadeViolet.copy(alpha = 0.45f)
)

private val ArcadeShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(18.dp)
)

@Composable
fun RaceTypeTheme(
    isPersianUi: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ArcadeDarkColorScheme,
        typography = buildArcadeTypography(isPersianUi),
        shapes = ArcadeShapes,
        content = content
    )
}
