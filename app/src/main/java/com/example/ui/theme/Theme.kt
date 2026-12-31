package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ElecDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = ObsidianBase,
    primaryContainer = ObsidianCard,
    onPrimaryContainer = GlacialAzure,
    secondary = PrismViolet,
    onSecondary = ObsidianBase,
    secondaryContainer = ObsidianSurface,
    onSecondaryContainer = MistWhite,
    tertiary = MintSignal,
    onTertiary = ObsidianBase,
    background = ObsidianBase,
    onBackground = MistWhite,
    surface = ObsidianSurface,
    onSurface = MistWhite,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = MistSecondary,
    outline = GlassStrokeSoft,
    error = CoralAlert,
)

private val ElecLightColorScheme = lightColorScheme(
    primary = ElectricCyan,
    onPrimary = LightInk,
    primaryContainer = LightCard,
    onPrimaryContainer = LightInk,
    secondary = PrismViolet,
    onSecondary = MistWhite,
    background = LightSurface,
    onBackground = LightInk,
    surface = LightCard,
    onSurface = LightInk,
    surfaceVariant = LightSurface,
    onSurfaceVariant = LightInkSecondary,
    outline = GlassStrokeSoft,
    error = CoralAlert,
)

val ElecShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun ElecLauchTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) ElecDarkColorScheme else ElecLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = ElecTypography,
        shapes = ElecShapes,
        content = content,
    )
}
