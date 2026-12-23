package com.samar.animechess.chess

/**
 * Pure Kotlin chess domain models.
 * Kept free of Android and UI dependencies so chess logic can be unit tested on the JVM.
 */
enum class ChessSide {
    WHITE,
    BLACK;

    fun opposite(): ChessSide = when (this) {
        WHITE -> BLACK
        BLACK -> WHITE
    }
}

enum class ChessPieceType(val materialValue: Int, val solidSymbol: String) {
    KING(0, "\u265A\uFE0E"),
    QUEEN(9, "\u265B\uFE0E"),
    ROOK(5, "\u265C\uFE0E"),
    BISHOP(3, "\u265D\uFE0E"),
    KNIGHT(3, "\u265E\uFE0E"),
    PAWN(1, "\u265F\uFE0E")
}

data class ChessPiece(
    val side: ChessSide,
    val type: ChessPieceType
) {
    val glyph: String
        get() = type.solidSymbol
}

enum class PromotionChoice(val pieceType: ChessPieceType) {
    QUEEN(ChessPieceType.QUEEN),
    ROOK(ChessPieceType.ROOK),
    BISHOP(ChessPieceType.BISHOP),
    KNIGHT(ChessPieceType.KNIGHT)
}

/**
 * Board coordinate indexed visually from top-left:
 * - row 0 = rank 8 (Black's back rank)
 * - row 7 = rank 1 (White's back rank)
 * - col 0 = file 'a'
 * - col 7 = file 'h'
 */
data class BoardSquare(
    val row: Int,
    val col: Int
) {
    init {
        require(row in 0..7 && col in 0..7) {
            "BoardSquare out of bounds: row=$row, col=$col"
        }
    }

    val isLightSquare: Boolean
        get() = (row + col) % 2 == 0

    val algebraic: String
        get() = "${'a' + col}${8 - row}"

    companion object {
        fun fromAlgebraic(value: String): BoardSquare {
            require(value.length == 2) { "Invalid square notation: $value" }
            val file = value[0].lowercaseChar()
            val rank = value[1]
            return BoardSquare(
                row = 8 - (rank - '0'),
                col = file - 'a'
            )
        }
    }
}

data class ChessMove(
    val from: BoardSquare,
    val to: BoardSquare,
    val promotion: PromotionChoice? = null
)

enum class DrawReason {
    INSUFFICIENT_MATERIAL,
    THREEFOLD_REPETITION,
    FIFTY_MOVE_RULE,
    OTHER
}

sealed interface GameStatus {
    data object Active : GameStatus
    data class Check(val sideInCheck: ChessSide) : GameStatus
    data class Checkmate(val winner: ChessSide) : GameStatus
    data object Stalemate : GameStatus
    data class Draw(val reason: DrawReason) : GameStatus

    val isGameOver: Boolean
        get() = this is Checkmate || this is Stalemate || this is Draw
}

/**
 * Complete read-only snapshot of the board position for UI rendering or tests.
 */
data class BoardSnapshot(
    val pieces: Map<BoardSquare, ChessPiece>,
    val sideToMove: ChessSide,
    val status: GameStatus,
    val checkedKingSquare: BoardSquare?,
    val lastMove: ChessMove?,
    val capturedByWhite: List<ChessPiece>,
    val capturedByBlack: List<ChessPiece>,
    val canUndo: Boolean,
    val moveCount: Int,
    val fen: String
)

sealed interface MoveOutcome {
    data class Success(val move: ChessMove, val snapshot: BoardSnapshot) : MoveOutcome
    data class RequiresPromotion(val from: BoardSquare, val to: BoardSquare) : MoveOutcome
    data class Rejected(val reason: String) : MoveOutcome
}
