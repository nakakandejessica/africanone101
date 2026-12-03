package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BlackGoldColorScheme = darkColorScheme(
    primary = HeritageGold,
    onPrimary = ObsidianBlack,
    primaryContainer = DeepBronzeGold,
    onPrimaryContainer = WarmCream,
    secondary = KitengeOrange,
    onSecondary = WarmCream,
    secondaryContainer = RoyalIndigo,
    onSecondaryContainer = WarmCream,
    tertiary = EmeraldHeritage,
    onTertiary = WarmCream,
    background = ObsidianBlack,
    onBackground = WarmCream,
    surface = CharcoalSurface,
    onSurface = WarmCream,
    surfaceVariant = ElevatedCard,
    onSurfaceVariant = MutedSand,
    outline = GoldHairline,
    outlineVariant = SubtleSurface,
    error = CrimsonDispute,
    onError = WarmCream
)

val AfricanOneShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AfricanOneTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BlackGoldColorScheme,
        typography = AfricanOneTypography,
        shapes = AfricanOneShapes,
        content = content
    )
}
