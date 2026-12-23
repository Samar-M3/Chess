package com.samar.animechess.ui.game

import com.samar.animechess.chess.BoardSnapshot
import com.samar.animechess.chess.BoardSquare
import com.samar.animechess.chess.ChessMove
import com.samar.animechess.chess.ChessPiece
import com.samar.animechess.chess.ChessSide
import com.samar.animechess.chess.GameStatus

data class PendingPromotion(
    val from: BoardSquare,
    val to: BoardSquare,
    val side: ChessSide
)

/**
 * Immutable UI state emitted by [GameViewModel] and observed by [GameScreen].
 */
data class GameUiState(
    val board: BoardSnapshot,
    val selectedSquare: BoardSquare? = null,
    val legalDestinations: Set<BoardSquare> = emptySet(),
    val pendingPromotion: PendingPromotion? = null
) {
    val pieces: Map<BoardSquare, ChessPiece> get() = board.pieces
    val sideToMove: ChessSide get() = board.sideToMove
    val status: GameStatus get() = board.status
    val checkedKingSquare: BoardSquare? get() = board.checkedKingSquare
    val lastMove: ChessMove? get() = board.lastMove
    val capturedByWhite: List<ChessPiece> get() = board.capturedByWhite
    val capturedByBlack: List<ChessPiece> get() = board.capturedByBlack
    val canUndo: Boolean get() = board.canUndo
    val moveCount: Int get() = board.moveCount
    val isGameOver: Boolean get() = board.status.isGameOver

    val whiteMaterialAdvantage: Int
        get() {
            val whiteCapturedValue = capturedByWhite.sumOf { it.type.materialValue }
            val blackCapturedValue = capturedByBlack.sumOf { it.type.materialValue }
            return whiteCapturedValue - blackCapturedValue
        }
}
