package com.samar.animechess.ui.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.samar.animechess.R
import com.samar.animechess.chess.BoardSquare
import com.samar.animechess.chess.ChessEngine
import com.samar.animechess.chess.ChessSide
import com.samar.animechess.chess.GameStatus
import com.samar.animechess.chess.PromotionChoice
import com.samar.animechess.settings.GameSettings
import com.samar.animechess.settings.SoundCue
import com.samar.animechess.ui.components.AnimeBackground
import com.samar.animechess.ui.components.AnimePrimaryButton
import com.samar.animechess.ui.components.AnimeSecondaryButton
import com.samar.animechess.ui.components.GameHeaderIconButton
import com.samar.animechess.ui.components.GameIcons
import com.samar.animechess.ui.theme.AnimeChessTheme
import com.samar.animechess.ui.theme.GameColors
import com.samar.animechess.ui.theme.GameTypography

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    settings: GameSettings,
    onFeedbackCue: (SoundCue) -> Unit,
    onBackClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showRestartDialog by remember { mutableStateOf(false) }

    // Trigger subtle sound/haptic feedback on forward moves without coupling UI feedback into ChessEngine.
    var observedMoveCount by remember { mutableIntStateOf(uiState.moveCount) }
    var observedCapturedTotal by remember {
        mutableIntStateOf(uiState.capturedByWhite.size + uiState.capturedByBlack.size)
    }

    LaunchedEffect(uiState.moveCount, uiState.status) {
        val totalCaptures = uiState.capturedByWhite.size + uiState.capturedByBlack.size
        if (uiState.moveCount > observedMoveCount) {
            val cue = when {
                uiState.status.isGameOver -> SoundCue.GAME_OVER
                uiState.status is GameStatus.Check -> SoundCue.CHECK
                totalCaptures > observedCapturedTotal -> SoundCue.CAPTURE
                else -> SoundCue.MOVE
            }
            onFeedbackCue(cue)
        }
        observedMoveCount = uiState.moveCount
        observedCapturedTotal = totalCaptures
    }

    GameScreenContent(
        uiState = uiState,
        settings = settings,
        onBackClick = {
            onFeedbackCue(SoundCue.BUTTON)
            onBackClick()
        },
        onSettingsClick = {
            onFeedbackCue(SoundCue.BUTTON)
            onSettingsClick()
        },
        onSquareTapped = viewModel::onSquareTapped,
        onUndoClick = {
            onFeedbackCue(SoundCue.BUTTON)
            viewModel.onUndoMove()
        },
        onRestartClick = {
            onFeedbackCue(SoundCue.BUTTON)
            if (uiState.moveCount > 0 && !uiState.isGameOver) {
                showRestartDialog = true
            } else {
                viewModel.onRestartGame()
            }
        },
        onPromotionSelected = viewModel::onPromotionSelected,
        onPromotionDismissed = viewModel::onPromotionDismissed
    )

    if (showRestartDialog) {
        RestartConfirmDialog(
            onConfirm = {
                showRestartDialog = false
                onFeedbackCue(SoundCue.BUTTON)
                viewModel.onRestartGame()
            },
            onDismiss = { showRestartDialog = false }
        )
    }
}

@Composable
private fun GameScreenContent(
    uiState: GameUiState,
    settings: GameSettings,
    onBackClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSquareTapped: (BoardSquare) -> Unit,
    onUndoClick: () -> Unit,
    onRestartClick: () -> Unit,
    onPromotionSelected: (PromotionChoice) -> Unit,
    onPromotionDismissed: () -> Unit
) {
    val whiteInCheck = (uiState.status as? GameStatus.Check)?.sideInCheck == ChessSide.WHITE ||
        (uiState.status as? GameStatus.Checkmate)?.winner == ChessSide.BLACK
    val blackInCheck = (uiState.status as? GameStatus.Check)?.sideInCheck == ChessSide.BLACK ||
        (uiState.status as? GameStatus.Checkmate)?.winner == ChessSide.WHITE

    AnimeBackground(showHeroArt = false) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 540.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Minimal top bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    GameHeaderIconButton(
                        icon = GameIcons.Back,
                        contentDescription = stringResource(R.string.action_back),
                        onClick = onBackClick
                    )

                    Text(
                        text = stringResource(R.string.app_name),
                        style = GameTypography.ScreenTitle.copy(fontSize = 20.sp),
                        color = GameColors.TextPrimary
                    )

                    Text(
                        text = stringResource(R.string.move_count_format, (uiState.moveCount / 2) + 1),
                        style = GameTypography.Figure,
                        color = GameColors.TextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Main board focus area
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    PlayerPanel(
                        side = ChessSide.BLACK,
                        displayName = stringResource(R.string.player_black_name),
                        isActiveTurn = uiState.sideToMove == ChessSide.BLACK && !uiState.isGameOver,
                        isInCheck = blackInCheck,
                        capturedPieces = uiState.capturedByBlack,
                        materialAdvantage = (-uiState.whiteMaterialAdvantage).coerceAtLeast(0),
                        pieceTheme = settings.pieceTheme,
                        animationsEnabled = settings.animationsEnabled
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    GameStatusBar(
                        sideToMove = uiState.sideToMove,
                        status = uiState.status,
                        animationsEnabled = settings.animationsEnabled
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    ChessboardView(
                        pieces = uiState.pieces,
                        selectedSquare = uiState.selectedSquare,
                        legalDestinations = uiState.legalDestinations,
                        lastMove = uiState.lastMove,
                        checkedKingSquare = uiState.checkedKingSquare,
                        moveCount = uiState.moveCount,
                        boardTheme = settings.boardTheme,
                        pieceTheme = settings.pieceTheme,
                        animationsEnabled = settings.animationsEnabled,
                        onSquareTapped = onSquareTapped,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    PlayerPanel(
                        side = ChessSide.WHITE,
                        displayName = stringResource(R.string.player_white_name),
                        isActiveTurn = uiState.sideToMove == ChessSide.WHITE && !uiState.isGameOver,
                        isInCheck = whiteInCheck,
                        capturedPieces = uiState.capturedByWhite,
                        materialAdvantage = uiState.whiteMaterialAdvantage.coerceAtLeast(0),
                        pieceTheme = settings.pieceTheme,
                        animationsEnabled = settings.animationsEnabled
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Compact gameplay controls
                GameControlBar(
                    canUndo = uiState.canUndo,
                    isGameOver = uiState.isGameOver,
                    onUndoClick = onUndoClick,
                    onRestartClick = onRestartClick,
                    onSettingsClick = onSettingsClick
                )
            }
        }

        uiState.pendingPromotion?.let { pending ->
            PromotionDialog(
                side = pending.side,
                pieceTheme = settings.pieceTheme,
                onSelect = onPromotionSelected,
                onDismiss = onPromotionDismissed
            )
        }
    }
}

@Composable
private fun RestartConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = GameColors.BackgroundSecondary,
            border = BorderStroke(1.dp, GameColors.HairlineStrong),
            shadowElevation = 14.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.restart_confirm_title),
                    style = GameTypography.ScreenTitle.copy(fontSize = 20.sp),
                    color = GameColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.restart_confirm_body),
                    style = GameTypography.Body,
                    color = GameColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnimeSecondaryButton(
                        text = stringResource(R.string.action_cancel),
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )
                    AnimePrimaryButton(
                        text = stringResource(R.string.action_restart),
                        onClick = onConfirm,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun GameScreenPreview() {
    AnimeChessTheme {
        GameScreenContent(
            uiState = GameUiState(board = ChessEngine().snapshot()),
            settings = GameSettings(),
            onBackClick = {},
            onSettingsClick = {},
            onSquareTapped = {},
            onUndoClick = {},
            onRestartClick = {},
            onPromotionSelected = {},
            onPromotionDismissed = {}
        )
    }
}
