package com.samar.animechess.ui.game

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samar.animechess.chess.BoardSquare
import com.samar.animechess.chess.ChessMove
import com.samar.animechess.chess.ChessPiece
import com.samar.animechess.chess.ChessSide
import com.samar.animechess.ui.theme.BoardBorderGold
import com.samar.animechess.ui.theme.BoardHighlightCaptureRing
import com.samar.animechess.ui.theme.BoardHighlightCheck
import com.samar.animechess.ui.theme.BoardHighlightLastMove
import com.samar.animechess.ui.theme.BoardHighlightLegalDot
import com.samar.animechess.ui.theme.BoardHighlightSelected
import com.samar.animechess.ui.theme.BoardSquareDark
import com.samar.animechess.ui.theme.BoardSquareLight
import com.samar.animechess.ui.theme.NightInk
import com.samar.animechess.ui.theme.PieceBlackFill
import com.samar.animechess.ui.theme.PieceBlackOutline
import com.samar.animechess.ui.theme.PieceWhiteFill
import com.samar.animechess.ui.theme.PieceWhiteOutline

/**
 * Responsive 8x8 2D chessboard centered inside its parent constraints.
 * White is displayed at the bottom (rank 1 = row 7).
 */
@Composable
fun ChessboardView(
    pieces: Map<BoardSquare, ChessPiece>,
    selectedSquare: BoardSquare?,
    legalDestinations: Set<BoardSquare>,
    lastMove: ChessMove?,
    checkedKingSquare: BoardSquare?,
    onSquareTapped: (BoardSquare) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        val boardSize = minOf(maxWidth, maxHeight)
        val density = LocalDensity.current
        val squareSize = (boardSize - 8.dp) / 8f
        val pieceFontSize = with(density) { (squareSize * 0.68f).toSp() }
        val coordFontSize = with(density) { (squareSize * 0.21f).coerceAtLeast(8.dp).toSp() }

        Surface(
            modifier = Modifier.size(boardSize),
            shape = RoundedCornerShape(10.dp),
            color = NightInk,
            border = BorderStroke(2.dp, BoardBorderGold.copy(alpha = 0.72f)),
            shadowElevation = 14.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(3.dp)
                    .clip(RoundedCornerShape(7.dp))
            ) {
                for (row in 0..7) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        for (col in 0..7) {
                            val square = BoardSquare(row = row, col = col)
                            val piece = pieces[square]
                            val isSelected = selectedSquare == square
                            val isLegalDestination = square in legalDestinations
                            val isLastMoveSquare = lastMove != null &&
                                (lastMove.from == square || lastMove.to == square)
                            val isCheckSquare = checkedKingSquare == square

                            ChessSquareCell(
                                square = square,
                                piece = piece,
                                isSelected = isSelected,
                                isLegalDestination = isLegalDestination,
                                isLastMoveSquare = isLastMoveSquare,
                                isCheckSquare = isCheckSquare,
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
        }
    }
}

@Composable
private fun ChessSquareCell(
    square: BoardSquare,
    piece: ChessPiece?,
    isSelected: Boolean,
    isLegalDestination: Boolean,
    isLastMoveSquare: Boolean,
    isCheckSquare: Boolean,
    pieceFontSize: TextUnit,
    coordFontSize: TextUnit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val baseColor = if (square.isLightSquare) BoardSquareLight else BoardSquareDark
    val interactionSource = remember { MutableInteractionSource() }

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
        // Highlight previous move (subtle warm gold wash)
        if (isLastMoveSquare) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BoardHighlightLastMove.copy(alpha = 0.24f))
            )
        }

        // Highlight king in check / checkmate (dramatic crimson radial glow)
        if (isCheckSquare) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                BoardHighlightCheck.copy(alpha = 0.72f),
                                BoardHighlightCheck.copy(alpha = 0.26f)
                            )
                        )
                    )
            )
        }

        // Highlight currently selected piece square
        if (isSelected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BoardHighlightSelected.copy(alpha = 0.36f))
                    .border(2.dp, BoardHighlightSelected)
            )
        }

        // Rank label along the left edge (file 'a')
        if (square.col == 0) {
            Text(
                text = (8 - square.row).toString(),
                color = if (square.isLightSquare) {
                    NightInk.copy(alpha = 0.62f)
                } else {
                    Color.White.copy(alpha = 0.45f)
                },
                fontSize = coordFontSize,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 2.dp, top = 1.dp)
            )
        }

        // File label along the bottom edge (rank '1')
        if (square.row == 7) {
            Text(
                text = ('a' + square.col).toString(),
                color = if (square.isLightSquare) {
                    NightInk.copy(alpha = 0.62f)
                } else {
                    Color.White.copy(alpha = 0.45f)
                },
                fontSize = coordFontSize,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 2.dp, bottom = 1.dp)
            )
        }

        // Piece glyph
        if (piece != null) {
            ChessPieceGlyph(
                piece = piece,
                fontSize = pieceFontSize
            )
        }

        // Valid destination indicators
        if (isLegalDestination) {
            if (piece != null) {
                // Capture highlight ring around enemy piece
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.88f)
                        .border(
                            width = 3.dp,
                            color = BoardHighlightCaptureRing.copy(alpha = 0.88f),
                            shape = CircleShape
                        )
                )
            } else {
                // Empty destination dot
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.30f)
                        .background(
                            color = BoardHighlightLegalDot.copy(alpha = 0.82f),
                            shape = CircleShape
                        )
                        .border(
                            width = 1.dp,
                            color = NightInk.copy(alpha = 0.45f),
                            shape = CircleShape
                        )
                )
            }
        }
    }
}

/**
 * Draws a solid Unicode chess glyph with a crisp contrasting outline so
 * White and Black pieces remain unmistakably distinct on every square.
 */
@Composable
fun ChessPieceGlyph(
    piece: ChessPiece,
    fontSize: TextUnit,
    modifier: Modifier = Modifier
) {
    val fillColor = if (piece.side == ChessSide.WHITE) PieceWhiteFill else PieceBlackFill
    val outlineColor = if (piece.side == ChessSide.WHITE) PieceWhiteOutline else PieceBlackOutline
    val strokeWidth = if (fontSize.value >= 24f) 3.4f else 2.0f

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
