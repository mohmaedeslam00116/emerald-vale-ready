package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val EmeraldValeColorScheme = darkColorScheme(
    primary = EmeraldCrest,
    onPrimary = PixelInk,
    primaryContainer = EmeraldDeep,
    onPrimaryContainer = SoftCream,
    secondary = HarvestGold,
    onSecondary = PixelInk,
    secondaryContainer = WarmWood,
    onSecondaryContainer = Parchment,
    tertiary = CeruleanGem,
    onTertiary = PixelInk,
    tertiaryContainer = CeruleanDark,
    onTertiaryContainer = SoftCream,
    background = DeepPine,
    onBackground = SoftCream,
    surface = MossSlate,
    onSurface = SoftCream,
    surfaceVariant = MossCard,
    onSurfaceVariant = MutedSage,
    outline = MossBorder,
    outlineVariant = DarkWood,
    error = CrimsonHeart,
    onError = SoftCream,
    errorContainer = CrimsonDark,
    onErrorContainer = SoftCream
)

private val RetroPixelShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(12.dp)
)

@Composable
fun EmeraldValeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EmeraldValeColorScheme,
        typography = AppTypography,
        shapes = RetroPixelShapes,
        content = content
    )
}
