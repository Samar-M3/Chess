package com.samar.animechess.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Centralized color tokens for AnimeChess.
 * Restrained dark anime strategy palette anchored in midnight navy,
 * crisp neutral ivory/slate board tones, and sparing violet/cyan/gold accents.
 */
object GameColors {
    // Core surfaces
    val Background = Color(0xFF0B0D18)
    val BackgroundSecondary = Color(0xFF141827)
    val Surface = Color(0xFF1B2033)
    val SurfaceElevated = Color(0xFF232942)
    val SurfaceSubtle = Color(0xFF121626)

    // Accents (used with restraint)
    val Primary = Color(0xFF8B5CF6)          // Electric violet
    val PrimarySoft = Color(0xFFA78BFA)
    val PrimaryMuted = Color(0xFF2A214A)
    val Secondary = Color(0xFF45D9E8)        // Cyan
    val Highlight = Color(0xFFE8C879)        // Soft gold
    val HighlightMuted = Color(0xFF9E8349)

    // Typography
    val TextPrimary = Color(0xFFF4F4FA)
    val TextSecondary = Color(0xFF929AB3)
    val TextMuted = Color(0xFF66708E)

    // Structural hairlines
    val Hairline = Color(0x1FF4F4FA)         // ~12% white hairline
    val HairlineStrong = Color(0x33F4F4FA)   // ~20% white hairline
    val HairlineGold = Color(0x52E8C879)     // ~32% soft gold

    // Semantic danger (refined crimson for check & checkmate)
    val Danger = Color(0xFFE5485D)
    val DangerSurface = Color(0x2EE5485D)
}
