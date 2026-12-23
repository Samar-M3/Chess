package com.samar.animechess.chess

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessEngineTest {

    private fun sq(algebraic: String) = BoardSquare.fromAlgebraic(algebraic)

    @Test
    fun initialPositionHasAll32PiecesOnStandardSquares() {
        val engine = ChessEngine()
        val snap = engine.snapshot()

        assertEquals(32, snap.pieces.size)
        assertEquals(ChessSide.WHITE, snap.sideToMove)
        assertEquals(GameStatus.Active, snap.status)
        assertFalse(snap.canUndo)
        assertNull(snap.lastMove)
        assertTrue(snap.capturedByWhite.isEmpty())
        assertTrue(snap.capturedByBlack.isEmpty())

        // Verify White back rank
        assertEquals(ChessPiece(ChessSide.WHITE, ChessPieceType.ROOK), snap.pieces[sq("a1")])
        assertEquals(ChessPiece(ChessSide.WHITE, ChessPieceType.KNIGHT), snap.pieces[sq("b1")])
        assertEquals(ChessPiece(ChessSide.WHITE, ChessPieceType.BISHOP), snap.pieces[sq("c1")])
        assertEquals(ChessPiece(ChessSide.WHITE, ChessPieceType.QUEEN), snap.pieces[sq("d1")])
        assertEquals(ChessPiece(ChessSide.WHITE, ChessPieceType.KING), snap.pieces[sq("e1")])
        assertEquals(ChessPiece(ChessSide.WHITE, ChessPieceType.BISHOP), snap.pieces[sq("f1")])
        assertEquals(ChessPiece(ChessSide.WHITE, ChessPieceType.KNIGHT), snap.pieces[sq("g1")])
        assertEquals(ChessPiece(ChessSide.WHITE, ChessPieceType.ROOK), snap.pieces[sq("h1")])

        // Verify Black back rank
        assertEquals(ChessPiece(ChessSide.BLACK, ChessPieceType.ROOK), snap.pieces[sq("a8")])
        assertEquals(ChessPiece(ChessSide.BLACK, ChessPieceType.QUEEN), snap.pieces[sq("d8")])
        assertEquals(ChessPiece(ChessSide.BLACK, ChessPieceType.KING), snap.pieces[sq("e8")])
        assertEquals(ChessPiece(ChessSide.BLACK, ChessPieceType.ROOK), snap.pieces[sq("h8")])

        // Verify pawns
        for (file in 'a'..'h') {
            assertEquals(ChessPiece(ChessSide.WHITE, ChessPieceType.PAWN), snap.pieces[sq("${file}2")])
            assertEquals(ChessPiece(ChessSide.BLACK, ChessPieceType.PAWN), snap.pieces[sq("${file}7")])
        }
    }

    @Test
    fun legalMovesAndTurnManagementWorkProperly() {
        val engine = ChessEngine()

        assertEquals(setOf(sq("e3"), sq("e4")), engine.legalDestinationsFrom(sq("e2")))
        assertEquals(setOf(sq("a3"), sq("c3")), engine.legalDestinationsFrom(sq("b1")))
        assertTrue(engine.legalDestinationsFrom(sq("e7")).isEmpty())

        val result = engine.makeMove(sq("e2"), sq("e4"))
        assertTrue(result is MoveOutcome.Success)
        val snap = (result as MoveOutcome.Success).snapshot
        assertEquals(ChessSide.BLACK, snap.sideToMove)
        assertEquals(ChessMove(sq("e2"), sq("e4")), snap.lastMove)
        assertNull(snap.pieces[sq("e2")])
        assertEquals(ChessPiece(ChessSide.WHITE, ChessPieceType.PAWN), snap.pieces[sq("e4")])
    }

    @Test
    fun illegalMovesAreRejected() {
        val engine = ChessEngine()

        // Moving pawn 3 squares forward
        assertTrue(engine.makeMove(sq("e2"), sq("e5")) is MoveOutcome.Rejected)
        // Moving opponent piece on White's turn
        assertTrue(engine.makeMove(sq("e7"), sq("e5")) is MoveOutcome.Rejected)
        // Moving empty square
        assertTrue(engine.makeMove(sq("e4"), sq("e5")) is MoveOutcome.Rejected)
        // Moving blocked rook
        assertTrue(engine.makeMove(sq("a1"), sq("a4")) is MoveOutcome.Rejected)
    }

    @Test
    fun foolsMateTriggersCheckmateAndBlocksFurtherMoves() {
        val engine = ChessEngine()

        assertTrue(engine.makeMove(sq("f2"), sq("f3")) is MoveOutcome.Success)
        assertTrue(engine.makeMove(sq("e7"), sq("e5")) is MoveOutcome.Success)
        assertTrue(engine.makeMove(sq("g2"), sq("g4")) is MoveOutcome.Success)
        val mateOutcome = engine.makeMove(sq("d8"), sq("h4")) as MoveOutcome.Success

        assertEquals(GameStatus.Checkmate(winner = ChessSide.BLACK), mateOutcome.snapshot.status)
        assertEquals(sq("e1"), mateOutcome.snapshot.checkedKingSquare)
        assertTrue(engine.legalDestinationsFrom(sq("e2")).isEmpty())
        assertTrue(engine.makeMove(sq("e2"), sq("e3")) is MoveOutcome.Rejected)
    }

    @Test
    fun checkIsDetectedAndHighlighted() {
        val engine = ChessEngine()
        engine.loadFen("4k3/8/8/8/8/8/4Q3/4K3 w - - 0 1")

        val outcome = engine.makeMove(sq("e2"), sq("e6")) as MoveOutcome.Success
        assertEquals(GameStatus.Check(sideInCheck = ChessSide.BLACK), outcome.snapshot.status)
        assertEquals(sq("e8"), outcome.snapshot.checkedKingSquare)
    }

    @Test
    fun stalemateIsDetected() {
        val engine = ChessEngine()
        // White Queen moves from d6 to c7 stalemate: Black King on a8 has no legal moves and is not in check.
        engine.loadFen("k7/8/1Q6/8/8/8/8/7K b - - 0 1")
        // Actually b6/a8 puts king in check? No, b6 attacks b7, b8, a7, a6. King on a8 has NO moves and is not in check -> stalemate!
        val snap = engine.snapshot()
        assertEquals(GameStatus.Stalemate, snap.status)
        assertTrue(snap.status.isGameOver)
    }

    @Test
    fun castlingKingsideAndQueensideWork() {
        val engine = ChessEngine()
        engine.loadFen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")

        val kingDestinations = engine.legalDestinationsFrom(sq("e1"))
        assertTrue(sq("g1") in kingDestinations)
        assertTrue(sq("c1") in kingDestinations)

        val whiteCastle = engine.makeMove(sq("e1"), sq("g1")) as MoveOutcome.Success
        assertEquals(ChessPiece(ChessSide.WHITE, ChessPieceType.KING), whiteCastle.snapshot.pieces[sq("g1")])
        assertEquals(ChessPiece(ChessSide.WHITE, ChessPieceType.ROOK), whiteCastle.snapshot.pieces[sq("f1")])

        val blackCastle = engine.makeMove(sq("e8"), sq("c8")) as MoveOutcome.Success
        assertEquals(ChessPiece(ChessSide.BLACK, ChessPieceType.KING), blackCastle.snapshot.pieces[sq("c8")])
        assertEquals(ChessPiece(ChessSide.BLACK, ChessPieceType.ROOK), blackCastle.snapshot.pieces[sq("d8")])
    }

    @Test
    fun enPassantCaptureAndUndoWork() {
        val engine = ChessEngine()
        assertTrue(engine.makeMove(sq("e2"), sq("e4")) is MoveOutcome.Success)
        assertTrue(engine.makeMove(sq("a7"), sq("a6")) is MoveOutcome.Success)
        assertTrue(engine.makeMove(sq("e4"), sq("e5")) is MoveOutcome.Success)
        assertTrue(engine.makeMove(sq("d7"), sq("d5")) is MoveOutcome.Success)

        val enPassantDestinations = engine.legalDestinationsFrom(sq("e5"))
        assertTrue(sq("d6") in enPassantDestinations)

        val captureOutcome = engine.makeMove(sq("e5"), sq("d6")) as MoveOutcome.Success
        assertNull(captureOutcome.snapshot.pieces[sq("d5")])
        assertEquals(ChessPiece(ChessSide.WHITE, ChessPieceType.PAWN), captureOutcome.snapshot.pieces[sq("d6")])
        assertEquals(listOf(ChessPiece(ChessSide.BLACK, ChessPieceType.PAWN)), captureOutcome.snapshot.capturedByWhite)

        val undone = engine.undoLastMove()
        assertNotNull(undone)
        assertEquals(ChessPiece(ChessSide.BLACK, ChessPieceType.PAWN), undone!!.pieces[sq("d5")])
        assertEquals(ChessPiece(ChessSide.WHITE, ChessPieceType.PAWN), undone.pieces[sq("e5")])
        assertTrue(undone.capturedByWhite.isEmpty())
    }

    @Test
    fun pawnPromotionRequiresChoiceAndPromotesCorrectly() {
        val engine = ChessEngine()
        engine.loadFen("4k3/P7/8/8/8/8/8/4K3 w - - 0 1")

        val pending = engine.makeMove(sq("a7"), sq("a8"))
        assertTrue(pending is MoveOutcome.RequiresPromotion)

        val promoted = engine.makeMove(sq("a7"), sq("a8"), PromotionChoice.KNIGHT) as MoveOutcome.Success
        assertEquals(ChessPiece(ChessSide.WHITE, ChessPieceType.KNIGHT), promoted.snapshot.pieces[sq("a8")])
        assertEquals(PromotionChoice.KNIGHT, promoted.move.promotion)
    }

    @Test
    fun insufficientMaterialDrawIsDetected() {
        val engine = ChessEngine()
        engine.loadFen("4k3/8/8/8/8/8/8/4K3 w - - 0 1")
        assertEquals(GameStatus.Draw(DrawReason.INSUFFICIENT_MATERIAL), engine.getStatus())
    }

    @Test
    fun threefoldRepetitionDrawIsDetected() {
        val engine = ChessEngine()
        // Repeat starting position 3 times via knight moves
        repeat(2) {
            assertTrue(engine.makeMove(sq("g1"), sq("f3")) is MoveOutcome.Success)
            assertTrue(engine.makeMove(sq("g8"), sq("f6")) is MoveOutcome.Success)
            assertTrue(engine.makeMove(sq("f3"), sq("g1")) is MoveOutcome.Success)
            assertTrue(engine.makeMove(sq("f6"), sq("g8")) is MoveOutcome.Success)
        }
        assertEquals(GameStatus.Draw(DrawReason.THREEFOLD_REPETITION), engine.getStatus())
    }

    @Test
    fun fiftyMoveRuleDrawIsDetected() {
        val engine = ChessEngine()
        engine.loadFen("4k3/8/8/8/8/8/4R3/4K3 w - - 99 60")
        val drawOutcome = engine.makeMove(sq("e2"), sq("d2")) as MoveOutcome.Success
        assertEquals(GameStatus.Draw(DrawReason.FIFTY_MOVE_RULE), drawOutcome.snapshot.status)
    }

    @Test
    fun resetRestoresFreshStartingGame() {
        val engine = ChessEngine()
        engine.makeMove(sq("e2"), sq("e4"))
        engine.makeMove(sq("d7"), sq("d5"))
        engine.makeMove(sq("e4"), sq("d5"))

        val reset = engine.reset()
        assertEquals(32, reset.pieces.size)
        assertEquals(ChessSide.WHITE, reset.sideToMove)
        assertFalse(reset.canUndo)
        assertNull(reset.lastMove)
        assertTrue(reset.capturedByWhite.isEmpty())
    }
}
