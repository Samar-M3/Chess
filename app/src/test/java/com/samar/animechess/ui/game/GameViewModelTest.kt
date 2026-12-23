package com.samar.animechess.ui.game

import com.samar.animechess.chess.BoardSquare
import com.samar.animechess.chess.ChessEngine
import com.samar.animechess.chess.ChessPiece
import com.samar.animechess.chess.ChessPieceType
import com.samar.animechess.chess.ChessSide
import com.samar.animechess.chess.GameStatus
import com.samar.animechess.chess.PromotionChoice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameViewModelTest {

    private fun sq(algebraic: String) = BoardSquare.fromAlgebraic(algebraic)

    @Test
    fun selectingAndSwitchingFriendlyPiecesUpdatesHighlights() {
        val viewModel = GameViewModel()

        viewModel.onSquareTapped(sq("e2"))
        assertEquals(sq("e2"), viewModel.uiState.value.selectedSquare)
        assertEquals(setOf(sq("e3"), sq("e4")), viewModel.uiState.value.legalDestinations)

        // Switch selection to another friendly piece
        viewModel.onSquareTapped(sq("g1"))
        assertEquals(sq("g1"), viewModel.uiState.value.selectedSquare)
        assertEquals(setOf(sq("f3"), sq("h3")), viewModel.uiState.value.legalDestinations)

        // Tapping an illegal destination clears selection
        viewModel.onSquareTapped(sq("e5"))
        assertNull(viewModel.uiState.value.selectedSquare)
        assertTrue(viewModel.uiState.value.legalDestinations.isEmpty())
    }

    @Test
    fun pawnPromotionFlowOpensDialogAndCompletesMove() {
        val engine = ChessEngine().apply {
            loadFen("4k3/P7/8/8/8/8/8/4K3 w - - 0 1")
        }
        val viewModel = GameViewModel(engine)

        viewModel.onSquareTapped(sq("a7"))
        viewModel.onSquareTapped(sq("a8"))

        val pending = viewModel.uiState.value.pendingPromotion
        assertNotNull(pending)
        assertEquals(sq("a7"), pending!!.from)
        assertEquals(sq("a8"), pending.to)

        // Dismiss cancels promotion without changing the board
        viewModel.onPromotionDismissed()
        assertNull(viewModel.uiState.value.pendingPromotion)
        assertEquals(ChessPiece(ChessSide.WHITE, ChessPieceType.PAWN), viewModel.uiState.value.pieces[sq("a7")])

        // Retry and promote to Queen
        viewModel.onSquareTapped(sq("a7"))
        viewModel.onSquareTapped(sq("a8"))
        viewModel.onPromotionSelected(PromotionChoice.QUEEN)

        assertNull(viewModel.uiState.value.pendingPromotion)
        assertEquals(ChessPiece(ChessSide.WHITE, ChessPieceType.QUEEN), viewModel.uiState.value.pieces[sq("a8")])
        assertEquals(ChessSide.BLACK, viewModel.uiState.value.sideToMove)
    }

    @Test
    fun undoAndRestartUpdateStateFlowCorrectly() {
        val viewModel = GameViewModel()

        viewModel.onSquareTapped(sq("e2"))
        viewModel.onSquareTapped(sq("e4"))
        assertEquals(ChessSide.BLACK, viewModel.uiState.value.sideToMove)
        assertTrue(viewModel.uiState.value.canUndo)

        viewModel.onUndoMove()
        assertEquals(ChessSide.WHITE, viewModel.uiState.value.sideToMove)
        assertEquals(ChessPiece(ChessSide.WHITE, ChessPieceType.PAWN), viewModel.uiState.value.pieces[sq("e2")])
        assertNull(viewModel.uiState.value.lastMove)

        viewModel.onSquareTapped(sq("d2"))
        viewModel.onSquareTapped(sq("d4"))
        viewModel.onRestartGame()
        assertEquals(ChessSide.WHITE, viewModel.uiState.value.sideToMove)
        assertEquals(32, viewModel.uiState.value.pieces.size)
        assertNull(viewModel.uiState.value.lastMove)
    }

    @Test
    fun checkmatePreventsFurtherMovesUntilRestart() {
        val viewModel = GameViewModel()

        // Fool's mate
        listOf(
            "f2" to "f3",
            "e7" to "e5",
            "g2" to "g4",
            "d8" to "h4"
        ).forEach { (from, to) ->
            viewModel.onSquareTapped(sq(from))
            viewModel.onSquareTapped(sq(to))
        }

        assertEquals(GameStatus.Checkmate(ChessSide.BLACK), viewModel.uiState.value.status)

        // Try tapping another piece after checkmate
        viewModel.onSquareTapped(sq("e2"))
        assertNull(viewModel.uiState.value.selectedSquare)
        assertTrue(viewModel.uiState.value.legalDestinations.isEmpty())

        // Restart restores playability
        viewModel.onRestartGame()
        assertEquals(GameStatus.Active, viewModel.uiState.value.status)
    }
}
