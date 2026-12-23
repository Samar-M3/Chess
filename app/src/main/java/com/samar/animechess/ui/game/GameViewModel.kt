package com.samar.animechess.ui.game

import androidx.lifecycle.ViewModel
import com.samar.animechess.chess.BoardSquare
import com.samar.animechess.chess.ChessEngine
import com.samar.animechess.chess.MoveOutcome
import com.samar.animechess.chess.PromotionChoice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Holds the active [ChessEngine] instance and translates user taps into
 * immutable [GameUiState] updates exposed over [StateFlow].
 */
class GameViewModel(
    private val engine: ChessEngine = ChessEngine()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        GameUiState(board = engine.snapshot())
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    fun onSquareTapped(square: BoardSquare) {
        val current = _uiState.value

        // Block further moves once checkmate, stalemate, or draw is reached.
        if (current.isGameOver) {
            if (current.selectedSquare != null || current.legalDestinations.isNotEmpty()) {
                _uiState.value = current.copy(
                    selectedSquare = null,
                    legalDestinations = emptySet()
                )
            }
            return
        }

        // Ignore board taps while waiting for the player to pick a promotion piece.
        if (current.pendingPromotion != null) return

        val tappedPiece = current.pieces[square]
        val currentSelection = current.selectedSquare

        // Clicking the currently selected piece deselects it.
        if (currentSelection == square) {
            clearSelection()
            return
        }

        // If a piece is already selected and the tap lands on a legal destination, move.
        if (currentSelection != null && square in current.legalDestinations) {
            attemptMove(from = currentSelection, to = square)
            return
        }

        // Tapping any friendly piece selects it (or switches selection).
        if (tappedPiece != null && tappedPiece.side == current.sideToMove) {
            val destinations = engine.legalDestinationsFrom(square)
            _uiState.value = current.copy(
                selectedSquare = square,
                legalDestinations = destinations
            )
            return
        }

        // Otherwise clear selection and reject the illegal tap silently.
        if (currentSelection != null) {
            clearSelection()
        }
    }

    fun onPromotionSelected(choice: PromotionChoice) {
        val pending = _uiState.value.pendingPromotion ?: return
        when (val outcome = engine.makeMove(pending.from, pending.to, choice)) {
            is MoveOutcome.Success -> {
                _uiState.value = GameUiState(
                    board = outcome.snapshot,
                    selectedSquare = null,
                    legalDestinations = emptySet(),
                    pendingPromotion = null
                )
            }
            is MoveOutcome.RequiresPromotion,
            is MoveOutcome.Rejected -> {
                _uiState.value = _uiState.value.copy(
                    selectedSquare = null,
                    legalDestinations = emptySet(),
                    pendingPromotion = null
                )
            }
        }
    }

    fun onPromotionDismissed() {
        _uiState.value = _uiState.value.copy(
            selectedSquare = null,
            legalDestinations = emptySet(),
            pendingPromotion = null
        )
    }

    fun onUndoMove() {
        val previousSnapshot = engine.undoLastMove() ?: return
        _uiState.value = GameUiState(
            board = previousSnapshot,
            selectedSquare = null,
            legalDestinations = emptySet(),
            pendingPromotion = null
        )
    }

    fun onRestartGame() {
        val freshSnapshot = engine.reset()
        _uiState.value = GameUiState(
            board = freshSnapshot,
            selectedSquare = null,
            legalDestinations = emptySet(),
            pendingPromotion = null
        )
    }

    private fun attemptMove(from: BoardSquare, to: BoardSquare) {
        when (val outcome = engine.makeMove(from, to)) {
            is MoveOutcome.Success -> {
                _uiState.value = GameUiState(
                    board = outcome.snapshot,
                    selectedSquare = null,
                    legalDestinations = emptySet(),
                    pendingPromotion = null
                )
            }
            is MoveOutcome.RequiresPromotion -> {
                _uiState.value = _uiState.value.copy(
                    pendingPromotion = PendingPromotion(
                        from = from,
                        to = to,
                        side = _uiState.value.sideToMove
                    )
                )
            }
            is MoveOutcome.Rejected -> {
                clearSelection()
            }
        }
    }

    private fun clearSelection() {
        _uiState.value = _uiState.value.copy(
            selectedSquare = null,
            legalDestinations = emptySet()
        )
    }
}
