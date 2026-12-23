package com.samar.animechess.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AnimeChessDarkColorScheme = darkColorScheme(
    primary = CrimsonPrimary,
    onPrimary = TextPrimary,
    secondary = MoonlightGold,
    onSecondary = NightInk,
    tertiary = SakuraGlow,
    background = NightInk,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedSurface,
    onSurfaceVariant = TextSecondary,
    outline = HairlineBorder
)

@Composable
fun AnimeChessTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AnimeChessDarkColorScheme,
        typography = AnimeChessTypography,
        content = content
    )
}
