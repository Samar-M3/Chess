package com.samar.animechess.ui.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.samar.animechess.R
import com.samar.animechess.chess.ChessEngine
import com.samar.animechess.chess.ChessPiece
import com.samar.animechess.chess.ChessSide
import com.samar.animechess.chess.DrawReason
import com.samar.animechess.chess.GameStatus
import com.samar.animechess.ui.components.AnimeBackground
import com.samar.animechess.ui.theme.AnimeChessTheme
import com.samar.animechess.ui.theme.CrimsonBright
import com.samar.animechess.ui.theme.CrimsonDeep
import com.samar.animechess.ui.theme.CrimsonPrimary
import com.samar.animechess.ui.theme.ElevatedSurface
import com.samar.animechess.ui.theme.HairlineBorder
import com.samar.animechess.ui.theme.MoonlightGold
import com.samar.animechess.ui.theme.PieceBlackFill
import com.samar.animechess.ui.theme.PieceBlackOutline
import com.samar.animechess.ui.theme.PieceWhiteFill
import com.samar.animechess.ui.theme.PieceWhiteOutline
import com.samar.animechess.ui.theme.SlateSurface
import com.samar.animechess.ui.theme.TextPrimary
import com.samar.animechess.ui.theme.TextSecondary

@Composable
fun GameScreen(
    onBackClick: () -> Unit,
    viewModel: GameViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    GameScreenContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onSquareTapped = viewModel::onSquareTapped,
        onUndoClick = viewModel::onUndoMove,
        onRestartClick = viewModel::onRestartGame,
        onPromotionSelected = viewModel::onPromotionSelected,
        onPromotionDismissed = viewModel::onPromotionDismissed
    )
}

@Composable
private fun GameScreenContent(
    uiState: GameUiState,
    onBackClick: () -> Unit,
    onSquareTapped: (com.samar.animechess.chess.BoardSquare) -> Unit,
    onUndoClick: () -> Unit,
    onRestartClick: () -> Unit,
    onPromotionSelected: (com.samar.animechess.chess.PromotionChoice) -> Unit,
    onPromotionDismissed: () -> Unit
) {
    AnimeBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top navigation header
                GameTopBar(
                    moveCount = uiState.moveCount,
                    onBackClick = onBackClick
                )

                // Status & turn indicator banner
                StatusBanner(
                    sideToMove = uiState.sideToMove,
                    status = uiState.status
                )

                // Opponent (Black) captured tray + centered 8x8 board + White captured tray
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CapturedPiecesBar(
                        side = ChessSide.BLACK,
                        isActiveTurn = uiState.sideToMove == ChessSide.BLACK && !uiState.isGameOver,
                        capturedPieces = uiState.capturedByBlack,
                        materialAdvantage = (-uiState.whiteMaterialAdvantage).coerceAtLeast(0)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ChessboardView(
                        pieces = uiState.pieces,
                        selectedSquare = uiState.selectedSquare,
                        legalDestinations = uiState.legalDestinations,
                        lastMove = uiState.lastMove,
                        checkedKingSquare = uiState.checkedKingSquare,
                        onSquareTapped = onSquareTapped,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    CapturedPiecesBar(
                        side = ChessSide.WHITE,
                        isActiveTurn = uiState.sideToMove == ChessSide.WHITE && !uiState.isGameOver,
                        capturedPieces = uiState.capturedByWhite,
                        materialAdvantage = uiState.whiteMaterialAdvantage.coerceAtLeast(0)
                    )
                }

                // Bottom action controls (Undo & Restart)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GameControlButton(
                        text = stringResource(R.string.action_undo),
                        enabled = uiState.canUndo,
                        isPrimary = false,
                        onClick = onUndoClick,
                        modifier = Modifier.weight(1f)
                    )
                    GameControlButton(
                        text = stringResource(R.string.action_restart),
                        enabled = true,
                        isPrimary = uiState.isGameOver,
                        onClick = onRestartClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Pawn promotion modal dialog
        uiState.pendingPromotion?.let { pending ->
            PromotionDialog(
                side = pending.side,
                onSelect = onPromotionSelected,
                onDismiss = onPromotionDismissed
            )
        }
    }
}

@Composable
private fun GameTopBar(
    moveCount: Int,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onBackClick),
            shape = RoundedCornerShape(10.dp),
            color = SlateSurface.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, HairlineBorder)
        ) {
            Text(
                text = "\u2190  ${stringResource(R.string.action_back).uppercase()}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    fontSize = 12.sp
                ),
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                color = TextPrimary
            )
            Text(
                text = stringResource(R.string.move_count_format, (moveCount / 2) + 1),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun StatusBanner(
    sideToMove: ChessSide,
    status: GameStatus
) {
    val (label, accentColor, isHighlighted) = when (status) {
        GameStatus.Active -> {
            val text = if (sideToMove == ChessSide.WHITE) {
                stringResource(R.string.turn_white)
            } else {
                stringResource(R.string.turn_black)
            }
            Triple(text, MoonlightGold, false)
        }
        is GameStatus.Check -> {
            val text = if (status.sideInCheck == ChessSide.WHITE) {
                stringResource(R.string.status_check_white)
            } else {
                stringResource(R.string.status_check_black)
            }
            Triple(text, CrimsonPrimary, true)
        }
        is GameStatus.Checkmate -> {
            val text = if (status.winner == ChessSide.WHITE) {
                stringResource(R.string.status_checkmate_white)
            } else {
                stringResource(R.string.status_checkmate_black)
            }
            Triple(text, CrimsonBright, true)
        }
        GameStatus.Stalemate -> Triple(stringResource(R.string.status_stalemate), MoonlightGold, true)
        is GameStatus.Draw -> {
            val text = when (status.reason) {
                DrawReason.INSUFFICIENT_MATERIAL -> stringResource(R.string.status_draw_insufficient)
                DrawReason.THREEFOLD_REPETITION -> stringResource(R.string.status_draw_repetition)
                DrawReason.FIFTY_MOVE_RULE -> stringResource(R.string.status_draw_fifty_move)
                DrawReason.OTHER -> stringResource(R.string.status_draw_generic)
            }
            Triple(text, MoonlightGold, true)
        }
    }

    val dotFill = if (sideToMove == ChessSide.WHITE) PieceWhiteFill else PieceBlackFill
    val dotBorder = if (sideToMove == ChessSide.WHITE) PieceWhiteOutline else PieceBlackOutline

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        shape = RoundedCornerShape(10.dp),
        color = if (isHighlighted) accentColor.copy(alpha = 0.16f) else SlateSurface.copy(alpha = 0.85f),
        border = BorderStroke(
            width = 1.dp,
            color = if (isHighlighted) accentColor.copy(alpha = 0.75f) else HairlineBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (!status.isGameOver) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(dotFill, CircleShape)
                        .border(1.5.dp, dotBorder, CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }

            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    fontSize = 13.sp
                ),
                color = if (isHighlighted) accentColor else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CapturedPiecesBar(
    side: ChessSide,
    isActiveTurn: Boolean,
    capturedPieces: List<ChessPiece>,
    materialAdvantage: Int
) {
    val sideLabel = stringResource(
        if (side == ChessSide.WHITE) R.string.label_white_side else R.string.label_black_side
    )
    val badgeFill = if (side == ChessSide.WHITE) PieceWhiteFill else PieceBlackFill
    val badgeBorder = if (side == ChessSide.WHITE) PieceWhiteOutline else PieceBlackOutline

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = SlateSurface.copy(alpha = 0.78f),
        border = BorderStroke(
            width = if (isActiveTurn) 1.5.dp else 1.dp,
            color = if (isActiveTurn) MoonlightGold.copy(alpha = 0.72f) else HairlineBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .background(badgeFill, CircleShape)
                    .border(1.5.dp, badgeBorder, CircleShape)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = sideLabel.uppercase(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    fontSize = 12.sp
                ),
                color = if (isActiveTurn) MoonlightGold else TextPrimary
            )

            Spacer(modifier = Modifier.width(10.dp))

            if (capturedPieces.isEmpty()) {
                Text(
                    text = stringResource(R.string.label_captured_empty),
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = TextSecondary.copy(alpha = 0.65f),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy((-2).dp)
                ) {
                    itemsIndexed(capturedPieces) { _, piece ->
                        ChessPieceGlyph(
                            piece = piece,
                            fontSize = 18.sp
                        )
                    }
                }
            }

            if (materialAdvantage > 0) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "+$materialAdvantage",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    color = MoonlightGold
                )
            }
        }
    }
}

@Composable
private fun GameControlButton(
    text: String,
    enabled: Boolean,
    isPrimary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    Surface(
        modifier = modifier
            .height(50.dp)
            .alpha(if (enabled) 1f else 0.42f)
            .clip(shape)
            .clickable(enabled = enabled, onClick = onClick),
        shape = shape,
        color = if (isPrimary) Color.Transparent else ElevatedSurface.copy(alpha = 0.90f),
        border = BorderStroke(
            width = 1.dp,
            color = if (isPrimary) MoonlightGold.copy(alpha = 0.55f) else HairlineBorder
        )
    ) {
        Box(
            modifier = if (isPrimary) {
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(CrimsonDeep, CrimsonBright, CrimsonDeep)
                        )
                    )
            } else {
                Modifier.fillMaxSize()
            },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    letterSpacing = 1.2.sp
                ),
                color = TextPrimary
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun GameScreenPreview() {
    AnimeChessTheme {
        GameScreenContent(
            uiState = GameUiState(board = ChessEngine().snapshot()),
            onBackClick = {},
            onSquareTapped = {},
            onUndoClick = {},
            onRestartClick = {},
            onPromotionSelected = {},
            onPromotionDismissed = {}
        )
    }
}
