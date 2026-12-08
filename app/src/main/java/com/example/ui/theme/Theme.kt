package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MindcraftDarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = BevelDark,
    primaryContainer = EmeraldDark,
    onPrimaryContainer = TextPrimary,
    secondary = AmberOak,
    onSecondary = BevelDark,
    secondaryContainer = SlateCard,
    onSecondaryContainer = TextPrimary,
    tertiary = DiamondCyan,
    onTertiary = BevelDark,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateElevated,
    onSurfaceVariant = TextSecondary,
    outline = BevelLight,
    outlineVariant = SlateCard,
    error = HealthRed,
    onError = TextPrimary
)

val MindcraftShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(18.dp)
)

@Composable
fun Mindcraft3DTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MindcraftDarkColorScheme,
        typography = MindcraftTypography,
        shapes = MindcraftShapes,
        content = content
    )
}
