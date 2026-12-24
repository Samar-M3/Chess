package com.samar.animechess.ui.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.samar.animechess.chess.BoardSquare
import com.samar.animechess.chess.ChessMove
import com.samar.animechess.chess.ChessPiece
import com.samar.animechess.chess.ChessSide
import com.samar.animechess.settings.BoardTheme
import com.samar.animechess.settings.PieceTheme
import com.samar.animechess.ui.theme.GameColors
import com.samar.animechess.ui.theme.GameTypography
import kotlin.math.roundToInt

/**
 * Responsive 8x8 2D chessboard with a restrained studio frame, crisp piece
 * rendering, distinct move vs. capture indicators, and optional smooth glide
 * transitions on forward moves.
 */
@Composable
fun ChessboardView(
    pieces: Map<BoardSquare, ChessPiece>,
    selectedSquare: BoardSquare?,
    legalDestinations: Set<BoardSquare>,
    lastMove: ChessMove?,
    checkedKingSquare: BoardSquare?,
    moveCount: Int,
    boardTheme: BoardTheme,
    pieceTheme: PieceTheme,
    animationsEnabled: Boolean,
    onSquareTapped: (BoardSquare) -> Unit,
    modifier: Modifier = Modifier
) {
    // Track visual slide animation strictly on forward moves (never on undo/restart).
    var previousMoveCount by remember { mutableIntStateOf(moveCount) }
    var animatingPiece by remember { mutableStateOf<ChessPiece?>(null) }
    var animatingFrom by remember { mutableStateOf<BoardSquare?>(null) }
    var animatingTo by remember { mutableStateOf<BoardSquare?>(null) }
    val slideProgress = remember { Animatable(1f) }

    LaunchedEffect(moveCount, lastMove, animationsEnabled) {
        val isForwardMove = moveCount == previousMoveCount + 1 && lastMove != null
        previousMoveCount = moveCount

        if (isForwardMove && animationsEnabled) {
            val moved = pieces[lastMove.to]
            if (moved != null) {
                animatingPiece = moved
                animatingFrom = lastMove.from
                animatingTo = lastMove.to
                slideProgress.snapTo(0f)
                slideProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 185, easing = FastOutSlowInEasing)
                )
                animatingPiece = null
                animatingFrom = null
                animatingTo = null
            }
        } else {
            slideProgress.snapTo(1f)
            animatingPiece = null
            animatingFrom = null
            animatingTo = null
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        val boardSize = minOf(maxWidth, maxHeight)
        val density = LocalDensity.current
        val framePadding = 6.dp
        val innerBoardSize = boardSize - (framePadding * 2)
        val squareSize = innerBoardSize / 8f
        val squarePx = with(density) { squareSize.toPx() }
        val pieceFontSize = with(density) { (squareSize * 0.68f).toSp() }
        val coordFontSize = with(density) { (squareSize * 0.19f).coerceAtLeast(8.dp).toSp() }

        Surface(
            modifier = Modifier.size(boardSize),
            shape = RoundedCornerShape(10.dp),
            color = GameColors.BackgroundSecondary,
            border = BorderStroke(1.dp, boardTheme.frameAccent.copy(alpha = 0.42f)),
            shadowElevation = 10.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(framePadding)
                    .clip(RoundedCornerShape(6.dp))
                    .border(
                        width = 1.dp,
                        color = GameColors.Hairline,
                        shape = RoundedCornerShape(6.dp)
                    )
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    for (row in 0..7) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            for (col in 0..7) {
                                val square = BoardSquare(row = row, col = col)
                                val piece = pieces[square]
                                val hideForSlide = animatingTo == square && slideProgress.value < 1f
                                val isSelected = selectedSquare == square
                                val isLegalDestination = square in legalDestinations
                                val isLastMoveSquare = lastMove != null &&
                                    (lastMove.from == square || lastMove.to == square)
                                val isCheckSquare = checkedKingSquare == square

                                ChessSquareCell(
                                    square = square,
                                    piece = if (hideForSlide) null else piece,
                                    isOccupied = piece != null,
                                    isSelected = isSelected,
                                    isLegalDestination = isLegalDestination,
                                    isLastMoveSquare = isLastMoveSquare,
                                    isCheckSquare = isCheckSquare,
                                    boardTheme = boardTheme,
                                    pieceTheme = pieceTheme,
                                    pieceFontSize = pieceFontSize,
                                    coordFontSize = coordFontSize,
                                    onClick = { onSquareTapped(square) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                )
                            }
                        }
                    }
                }

                // Sliding piece overlay rendered smoothly above squares during forward move
                val slidePiece = animatingPiece
                val fromSq = animatingFrom
                val toSq = animatingTo
                if (slidePiece != null && fromSq != null && toSq != null && slideProgress.value < 1f) {
                    val p = slideProgress.value
                    val curCol = fromSq.col + (toSq.col - fromSq.col) * p
                    val curRow = fromSq.row + (toSq.row - fromSq.row) * p
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (curCol * squarePx).roundToInt(),
                                    y = (curRow * squarePx).roundToInt()
                                )
                            }
                            .size(squareSize),
                        contentAlignment = Alignment.Center
                    ) {
                        ChessPieceGlyph(
                            piece = slidePiece,
                            fontSize = pieceFontSize,
                            pieceTheme = pieceTheme
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChessSquareCell(
    square: BoardSquare,
    piece: ChessPiece?,
    isOccupied: Boolean,
    isSelected: Boolean,
    isLegalDestination: Boolean,
    isLastMoveSquare: Boolean,
    isCheckSquare: Boolean,
    boardTheme: BoardTheme,
    pieceTheme: PieceTheme,
    pieceFontSize: TextUnit,
    coordFontSize: TextUnit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val baseColor = if (square.isLightSquare) boardTheme.lightSquare else boardTheme.darkSquare
    val interactionSource = remember { MutableInteractionSource() }
    val coordColor = if (square.isLightSquare) {
        boardTheme.darkSquare.copy(alpha = 0.72f)
    } else {
        boardTheme.lightSquare.copy(alpha = 0.62f)
    }

    Box(
        modifier = modifier
            .background(baseColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        // Previous move subtle tint
        if (isLastMoveSquare) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(boardTheme.lastMoveTint.copy(alpha = 0.28f))
            )
        }

        // Threatened king check highlight
        if (isCheckSquare) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                GameColors.Danger.copy(alpha = 0.76f),
                                GameColors.Danger.copy(alpha = 0.22f)
                            )
                        )
                    )
            )
        }

        // Selected piece highlight (restrained electric violet wash + crisp border)
        if (isSelected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(GameColors.Primary.copy(alpha = 0.32f))
                    .border(2.dp, GameColors.Primary)
            )
        }

        // Subtle rank coordinate along file 'a'
        if (square.col == 0) {
            Text(
                text = (8 - square.row).toString(),
                style = GameTypography.Coordinate.copy(fontSize = coordFontSize),
                color = coordColor,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 2.dp, top = 2.dp)
            )
        }

        // Subtle file coordinate along rank '1'
        if (square.row == 7) {
            Text(
                text = ('a' + square.col).toString(),
                style = GameTypography.Coordinate.copy(fontSize = coordFontSize),
                color = coordColor,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 2.dp, bottom = 2.dp)
            )
        }

        // Chess piece glyph (temporary 2D representation before 3D character models)
        if (piece != null) {
            ChessPieceGlyph(
                piece = piece,
                fontSize = pieceFontSize,
                pieceTheme = pieceTheme
            )
        }

        // Distinct legal move vs capture indicators
        if (isLegalDestination) {
            if (isOccupied) {
                // Capture destination: crisp crimson targeting ring
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.88f)
                        .border(
                            width = 2.5.dp,
                            color = GameColors.Danger.copy(alpha = 0.88f),
                            shape = CircleShape
                        )
                )
            } else {
                // Empty destination: calm centered tactical dot
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.28f)
                        .background(
                            color = GameColors.Background.copy(alpha = 0.42f),
                            shape = CircleShape
                        )
                        .border(
                            width = 1.dp,
                            color = GameColors.TextPrimary.copy(alpha = 0.35f),
                            shape = CircleShape
                        )
                )
            }
        }
    }
}

/**
 * Renders a solid Unicode chess glyph with a crisp contrasting outline
 * derived from the active [PieceTheme] so pieces read cleanly on every square.
 */
@Composable
fun ChessPieceGlyph(
    piece: ChessPiece,
    fontSize: TextUnit,
    pieceTheme: PieceTheme = PieceTheme.IVORY_OBSIDIAN,
    modifier: Modifier = Modifier
) {
    val fillColor = if (piece.side == ChessSide.WHITE) pieceTheme.whiteFill else pieceTheme.blackFill
    val outlineColor = if (piece.side == ChessSide.WHITE) pieceTheme.whiteOutline else pieceTheme.blackOutline
    val strokeWidth = if (fontSize.value >= 24f) 3.4f else 1.8f

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = piece.glyph,
            color = outlineColor,
            fontSize = fontSize,
            textAlign = TextAlign.Center,
            style = TextStyle(
                drawStyle = Stroke(
                    width = strokeWidth,
                    join = StrokeJoin.Round
                )
            ),
            maxLines = 1
        )
        Text(
            text = piece.glyph,
            color = fillColor,
            fontSize = fontSize,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
