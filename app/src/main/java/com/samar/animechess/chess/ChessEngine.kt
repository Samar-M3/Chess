package com.samar.animechess.chess

import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.PieceType
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square
import com.github.bhlangonijr.chesslib.move.Move

/**
 * Wrapper around the chesslib [Board] engine.
 *
 * Delegates all chess rules (legal moves, castling, en passant, promotion,
 * check, checkmate, stalemate, insufficient material, threefold repetition,
 * fifty-move rule, and undo) to chesslib.
 */
class ChessEngine {

    private var board: Board = Board()
    private val history: MutableList<MoveHistoryEntry> = mutableListOf()

    private data class MoveHistoryEntry(
        val move: ChessMove,
        val capturedPiece: ChessPiece?,
        val capturerSide: ChessSide
    )

    fun reset(): BoardSnapshot {
        board = Board()
        history.clear()
        return snapshot()
    }

    /**
     * Loads a FEN position and clears local move history.
     * Useful for testing edge cases such as castling, en passant, promotion, and draws.
     */
    fun loadFen(fen: String): BoardSnapshot {
        board = Board()
        board.loadFromFen(fen)
        history.clear()
        return snapshot()
    }

    fun getPieceAt(square: BoardSquare): ChessPiece? {
        return board.getPiece(square.toChesslibSquare()).toDomainPiece()
    }

    fun sideToMove(): ChessSide = board.sideToMove.toDomainSide()

    fun getStatus(): GameStatus = evaluateStatus()

    /**
     * Returns all distinct legal destination squares for the piece on [from].
     * Returns an empty set if the game is already over or [from] has no movable friendly piece.
     */
    fun legalDestinationsFrom(from: BoardSquare): Set<BoardSquare> {
        if (evaluateStatus().isGameOver) return emptySet()
        val source = from.toChesslibSquare()
        val piece = board.getPiece(source)
        if (piece == Piece.NONE || piece.pieceSide != board.sideToMove) return emptySet()

        return board.legalMoves()
            .asSequence()
            .filter { it.from == source }
            .map { it.to.toDomainSquare() }
            .toSet()
    }

    /**
     * Returns true when moving from [from] to [to] is legal and requires choosing a promotion piece.
     */
    fun isPromotionMove(from: BoardSquare, to: BoardSquare): Boolean {
        if (evaluateStatus().isGameOver) return false
        val matching = findMatchingLegalMoves(from, to)
        return matching.isNotEmpty() && matching.any { it.promotion != Piece.NONE }
    }

    /**
     * Attempts to execute a move validated strictly against chesslib's legal moves.
     */
    fun makeMove(
        from: BoardSquare,
        to: BoardSquare,
        promotion: PromotionChoice? = null
    ): MoveOutcome {
        if (evaluateStatus().isGameOver) {
            return MoveOutcome.Rejected("Game is already over.")
        }

        val matchingMoves = findMatchingLegalMoves(from, to)
        if (matchingMoves.isEmpty()) {
            return MoveOutcome.Rejected("Illegal move from ${from.algebraic} to ${to.algebraic}.")
        }

        val needsPromotion = matchingMoves.any { it.promotion != Piece.NONE }
        if (needsPromotion && promotion == null) {
            return MoveOutcome.RequiresPromotion(from = from, to = to)
        }

        val sideBeforeMove = board.sideToMove
        val selectedMove: Move = if (needsPromotion) {
            val expectedPiece = promotion!!.toChesslibPiece(sideBeforeMove)
            matchingMoves.firstOrNull { it.promotion == expectedPiece }
                ?: return MoveOutcome.Rejected("Invalid promotion piece.")
        } else {
            matchingMoves.first()
        }

        val capturedPiece = detectCapturedPiece(selectedMove)
        val executed = board.doMove(selectedMove, true)
        if (!executed) {
            return MoveOutcome.Rejected("Move rejected by chess engine.")
        }

        val domainMove = ChessMove(
            from = from,
            to = to,
            promotion = if (needsPromotion) promotion else null
        )
        history.add(
            MoveHistoryEntry(
                move = domainMove,
                capturedPiece = capturedPiece,
                capturerSide = sideBeforeMove.toDomainSide()
            )
        )

        return MoveOutcome.Success(move = domainMove, snapshot = snapshot())
    }

    /**
     * Reverts the most recent move using chesslib's undo stack.
     * Returns null if there are no moves to undo.
     */
    fun undoLastMove(): BoardSnapshot? {
        if (history.isEmpty()) return null
        board.undoMove()
        history.removeAt(history.lastIndex)
        return snapshot()
    }

    fun snapshot(): BoardSnapshot {
        val pieces = buildMap<BoardSquare, ChessPiece> {
            for (row in 0..7) {
                for (col in 0..7) {
                    val square = BoardSquare(row = row, col = col)
                    val piece = board.getPiece(square.toChesslibSquare()).toDomainPiece()
                    if (piece != null) {
                        put(square, piece)
                    }
                }
            }
        }

        val status = evaluateStatus()
        val checkedKingSquare = when (status) {
            is GameStatus.Check -> board.getKingSquare(status.sideInCheck.toChesslibSide()).toDomainSquare()
            is GameStatus.Checkmate -> board.getKingSquare(status.winner.opposite().toChesslibSide()).toDomainSquare()
            else -> null
        }

        val capturedByWhite = history
            .filter { it.capturerSide == ChessSide.WHITE && it.capturedPiece != null }
            .map { it.capturedPiece!! }
            .sortedByDescending { it.type.materialValue }

        val capturedByBlack = history
            .filter { it.capturerSide == ChessSide.BLACK && it.capturedPiece != null }
            .map { it.capturedPiece!! }
            .sortedByDescending { it.type.materialValue }

        return BoardSnapshot(
            pieces = pieces,
            sideToMove = board.sideToMove.toDomainSide(),
            status = status,
            checkedKingSquare = checkedKingSquare,
            lastMove = history.lastOrNull()?.move,
            capturedByWhite = capturedByWhite,
            capturedByBlack = capturedByBlack,
            canUndo = history.isNotEmpty(),
            moveCount = history.size,
            fen = board.fen
        )
    }

    private fun findMatchingLegalMoves(from: BoardSquare, to: BoardSquare): List<Move> {
        val fromSq = from.toChesslibSquare()
        val toSq = to.toChesslibSquare()
        return board.legalMoves().filter { it.from == fromSq && it.to == toSq }
    }

    private fun detectCapturedPiece(move: Move): ChessPiece? {
        val targetPiece = board.getPiece(move.to)
        if (targetPiece != Piece.NONE) {
            return targetPiece.toDomainPiece()
        }

        // Handle en passant: moving pawn lands on the empty en passant target square.
        val movingPiece = board.getPiece(move.from)
        if (movingPiece.pieceType == PieceType.PAWN && move.to == board.enPassant) {
            val capturedSide = movingPiece.pieceSide.flip()
            return ChessPiece(
                side = capturedSide.toDomainSide(),
                type = ChessPieceType.PAWN
            )
        }

        return null
    }

    private fun evaluateStatus(): GameStatus {
        return when {
            board.isMated -> GameStatus.Checkmate(winner = board.sideToMove.flip().toDomainSide())
            board.isStaleMate -> GameStatus.Stalemate
            board.isInsufficientMaterial -> GameStatus.Draw(DrawReason.INSUFFICIENT_MATERIAL)
            board.isRepetition -> GameStatus.Draw(DrawReason.THREEFOLD_REPETITION)
            board.halfMoveCounter >= 100 -> GameStatus.Draw(DrawReason.FIFTY_MOVE_RULE)
            board.isDraw -> GameStatus.Draw(DrawReason.OTHER)
            board.isKingAttacked -> GameStatus.Check(sideInCheck = board.sideToMove.toDomainSide())
            else -> GameStatus.Active
        }
    }

    private fun BoardSquare.toChesslibSquare(): Square = Square.fromValue(algebraic.uppercase())

    private fun Square.toDomainSquare(): BoardSquare = BoardSquare.fromAlgebraic(value())

    private fun Side.toDomainSide(): ChessSide = when (this) {
        Side.WHITE -> ChessSide.WHITE
        Side.BLACK -> ChessSide.BLACK
    }

    private fun ChessSide.toChesslibSide(): Side = when (this) {
        ChessSide.WHITE -> Side.WHITE
        ChessSide.BLACK -> Side.BLACK
    }

    private fun Piece.toDomainPiece(): ChessPiece? {
        if (this == Piece.NONE) return null
        val type = when (pieceType) {
            PieceType.KING -> ChessPieceType.KING
            PieceType.QUEEN -> ChessPieceType.QUEEN
            PieceType.ROOK -> ChessPieceType.ROOK
            PieceType.BISHOP -> ChessPieceType.BISHOP
            PieceType.KNIGHT -> ChessPieceType.KNIGHT
            PieceType.PAWN -> ChessPieceType.PAWN
            else -> return null
        }
        return ChessPiece(side = pieceSide.toDomainSide(), type = type)
    }

    private fun PromotionChoice.toChesslibPiece(side: Side): Piece {
        return when (side) {
            Side.WHITE -> when (this) {
                PromotionChoice.QUEEN -> Piece.WHITE_QUEEN
                PromotionChoice.ROOK -> Piece.WHITE_ROOK
                PromotionChoice.BISHOP -> Piece.WHITE_BISHOP
                PromotionChoice.KNIGHT -> Piece.WHITE_KNIGHT
            }
            Side.BLACK -> when (this) {
                PromotionChoice.QUEEN -> Piece.BLACK_QUEEN
                PromotionChoice.ROOK -> Piece.BLACK_ROOK
                PromotionChoice.BISHOP -> Piece.BLACK_BISHOP
                PromotionChoice.KNIGHT -> Piece.BLACK_KNIGHT
            }
        }
    }
}
