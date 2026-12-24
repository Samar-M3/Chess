package com.samar.animechess.ui.game

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samar.animechess.R
import com.samar.animechess.chess.ChessSide
import com.samar.animechess.chess.DrawReason
import com.samar.animechess.chess.GameStatus
import com.samar.animechess.ui.theme.GameColors
import com.samar.animechess.ui.theme.GameTypography

/**
 * Minimal tactical turn & status strip with fading accent hairlines.
 * Avoids clunky filled card chrome so the board remains the hero visual.
 */
@Composable
fun GameStatusBar(
    sideToMove: ChessSide,
    status: GameStatus,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val (message, accentColor) = when (status) {
        GameStatus.Active -> {
            val text = if (sideToMove == ChessSide.WHITE) {
                stringResource(R.string.turn_white)
            } else {
                stringResource(R.string.turn_black)
            }
            val color = if (sideToMove == ChessSide.WHITE) GameColors.Highlight else GameColors.Secondary
            text to color
        }
        is GameStatus.Check -> {
            val text = if (status.sideInCheck == ChessSide.WHITE) {
                stringResource(R.string.status_check_white)
            } else {
                stringResource(R.string.status_check_black)
            }
            text to GameColors.Danger
        }
        is GameStatus.Checkmate -> {
            val text = if (status.winner == ChessSide.WHITE) {
                stringResource(R.string.status_checkmate_white)
            } else {
                stringResource(R.string.status_checkmate_black)
            }
            text to GameColors.Highlight
        }
        GameStatus.Stalemate -> stringResource(R.string.status_stalemate) to GameColors.Secondary
        is GameStatus.Draw -> {
            val text = when (status.reason) {
                DrawReason.INSUFFICIENT_MATERIAL -> stringResource(R.string.status_draw_insufficient)
                DrawReason.THREEFOLD_REPETITION -> stringResource(R.string.status_draw_repetition)
                DrawReason.FIFTY_MOVE_RULE -> stringResource(R.string.status_draw_fifty_move)
                DrawReason.OTHER -> stringResource(R.string.status_draw_generic)
            }
            text to GameColors.Secondary
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, accentColor.copy(alpha = 0.45f))
                    )
                )
        )

        Spacer(modifier = Modifier.width(12.dp))

        if (animationsEnabled) {
            AnimatedContent(
                targetState = message to accentColor,
                transitionSpec = {
                    fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                },
                label = "gameStatusTransition"
            ) { (text, color) ->
                Text(
                    text = text,
                    style = GameTypography.SectionTitle.copy(
                        fontWeight = if (status is GameStatus.Check || status.isGameOver) {
                            FontWeight.SemiBold
                        } else {
                            FontWeight.Medium
                        },
                        fontSize = 13.sp
                    ),
                    color = color,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Text(
                text = message,
                style = GameTypography.SectionTitle.copy(
                    fontWeight = if (status is GameStatus.Check || status.isGameOver) {
                        FontWeight.SemiBold
                    } else {
                        FontWeight.Medium
                    },
                    fontSize = 13.sp
                ),
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(accentColor.copy(alpha = 0.45f), Color.Transparent)
                    )
                )
        )
    }
}
