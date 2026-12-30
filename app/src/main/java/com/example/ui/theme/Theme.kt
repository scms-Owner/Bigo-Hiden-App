package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ObserverDarkColorScheme = darkColorScheme(
    primary = NeonViolet,
    onPrimary = ObsidianBlack,
    primaryContainer = RoyalPurple,
    onPrimaryContainer = ElectricOrchid,
    secondary = BrightViolet,
    onSecondary = ObsidianBlack,
    secondaryContainer = DeepRoyalPurple,
    onSecondaryContainer = ElectricOrchid,
    tertiary = ElectricOrchid,
    onTertiary = ObsidianBlack,
    tertiaryContainer = GlassCardHigh,
    onTertiaryContainer = PureWhite,
    background = ObsidianBlack,
    onBackground = PureWhite,
    surface = VoidSurface,
    onSurface = PureWhite,
    surfaceVariant = GlassCardElevated,
    onSurfaceVariant = SoftLavender,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = VoidSurface,
    surfaceContainer = GlassCardBase,
    surfaceContainerHigh = GlassCardElevated,
    surfaceContainerHighest = GlassCardHigh,
    outline = GlassBorderViolet,
    outlineVariant = GlassBorderSubtle,
    error = StatusErrorRose,
    onError = ObsidianBlack,
    errorContainer = StatusErrorContainer,
    onErrorContainer = ColorTokens.ErrorTint,
)

private object ColorTokens {
    val ErrorTint = androidx.compose.ui.graphics.Color(0xFFFFD9DF)
}

val ObserverShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun ObserverTheme(
    content: @Composable () -> Unit,
) {
    // Deliberately enforces the signature Obsidian Black + Royal Purple + Neon Violet dark theme
    MaterialTheme(
        colorScheme = ObserverDarkColorScheme,
        typography = Typography,
        shapes = ObserverShapes,
        content = content,
    )
}
