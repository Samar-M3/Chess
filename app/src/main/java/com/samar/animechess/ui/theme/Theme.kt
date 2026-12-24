package com.samar.animechess.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AnimeChessDarkColorScheme = darkColorScheme(
    primary = GameColors.Primary,
    onPrimary = GameColors.TextPrimary,
    secondary = GameColors.Secondary,
    onSecondary = GameColors.Background,
    tertiary = GameColors.Highlight,
    onTertiary = GameColors.Background,
    background = GameColors.Background,
    onBackground = GameColors.TextPrimary,
    surface = GameColors.Surface,
    onSurface = GameColors.TextPrimary,
    surfaceVariant = GameColors.SurfaceElevated,
    onSurfaceVariant = GameColors.TextSecondary,
    outline = GameColors.Hairline,
    error = GameColors.Danger,
    onError = GameColors.TextPrimary
)

@Composable
fun AnimeChessTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AnimeChessDarkColorScheme,
        typography = GameTypography.MaterialTypography,
        content = content
    )
}
