package com.samar.animechess.settings

import androidx.compose.ui.graphics.Color

enum class BoardTheme(
    val id: String,
    val displayName: String,
    val lightSquare: Color,
    val darkSquare: Color,
    val frameAccent: Color,
    val lastMoveTint: Color
) {
    CLASSIC_SLATE(
        id = "classic_slate",
        displayName = "Midnight Stone",
        lightSquare = Color(0xFFD7D3C8),
        darkSquare = Color(0xFF434B63),
        frameAccent = Color(0xFFE8C879),
        lastMoveTint = Color(0xFFE8C879)
    ),
    ASTRAL_VIOLET(
        id = "astral_violet",
        displayName = "Astral Violet",
        lightSquare = Color(0xFFCEC9DA),
        darkSquare = Color(0xFF3E3858),
        frameAccent = Color(0xFF8B5CF6),
        lastMoveTint = Color(0xFF8B5CF6)
    ),
    DEEP_CYAN(
        id = "deep_cyan",
        displayName = "Tideglass",
        lightSquare = Color(0xFFC8D5D8),
        darkSquare = Color(0xFF314854),
        frameAccent = Color(0xFF45D9E8),
        lastMoveTint = Color(0xFF45D9E8)
    ),
    ROYAL_WALNUT(
        id = "royal_walnut",
        displayName = "Warm Timber",
        lightSquare = Color(0xFFDCD1BE),
        darkSquare = Color(0xFF5D483B),
        frameAccent = Color(0xFFE8C879),
        lastMoveTint = Color(0xFFE8C879)
    );

    companion object {
        fun fromId(id: String?): BoardTheme = entries.firstOrNull { it.id == id } ?: CLASSIC_SLATE
    }
}

enum class PieceTheme(
    val id: String,
    val displayName: String,
    val whiteFill: Color,
    val whiteOutline: Color,
    val blackFill: Color,
    val blackOutline: Color
) {
    IVORY_OBSIDIAN(
        id = "ivory_obsidian",
        displayName = "Ivory & Ink",
        whiteFill = Color(0xFFFAF6EE),
        whiteOutline = Color(0xFF141827),
        blackFill = Color(0xFF141827),
        blackOutline = Color(0xFFD7D3C8)
    ),
    ASTRAL_DUEL(
        id = "astral_duel",
        displayName = "Gold & Violet",
        whiteFill = Color(0xFFF3DFA6),
        whiteOutline = Color(0xFF231D12),
        blackFill = Color(0xFF221A3D),
        blackOutline = Color(0xFFC4B5FD)
    ),
    CYBER_CHROME(
        id = "cyber_chrome",
        displayName = "Silver & Cyan",
        whiteFill = Color(0xFFEBF1F8),
        whiteOutline = Color(0xFF13222E),
        blackFill = Color(0xFF0E1B24),
        blackOutline = Color(0xFF67E8F9)
    ),
    IMPERIAL_SEAL(
        id = "imperial_seal",
        displayName = "Pearl & Crimson",
        whiteFill = Color(0xFFF7F2F4),
        whiteOutline = Color(0xFF25121B),
        blackFill = Color(0xFF2C131E),
        blackOutline = Color(0xFFFDA4AF)
    );

    companion object {
        fun fromId(id: String?): PieceTheme = entries.firstOrNull { it.id == id } ?: IVORY_OBSIDIAN
    }
}

data class GameSettings(
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val animationsEnabled: Boolean = true,
    val boardTheme: BoardTheme = BoardTheme.CLASSIC_SLATE,
    val pieceTheme: PieceTheme = PieceTheme.IVORY_OBSIDIAN
)
