package com.samar.animechess.ui.game

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samar.animechess.R
import com.samar.animechess.chess.ChessPiece
import com.samar.animechess.chess.ChessSide
import com.samar.animechess.settings.PieceTheme
import com.samar.animechess.ui.components.PlayerCrestAvatar
import com.samar.animechess.ui.theme.GameColors
import com.samar.animechess.ui.theme.GameTypography

/**
 * Compact player header/footer strip showing avatar crest, name, turn status,
 * check badge, captured pieces, and tabular material advantage.
 */
@Composable
fun PlayerPanel(
    side: ChessSide,
    displayName: String,
    isActiveTurn: Boolean,
    isInCheck: Boolean,
    capturedPieces: List<ChessPiece>,
    materialAdvantage: Int,
    pieceTheme: PieceTheme,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val activeAccent = if (side == ChessSide.WHITE) GameColors.Highlight else GameColors.Secondary
    val targetBorder = when {
        isInCheck -> GameColors.Danger.copy(alpha = 0.8f)
        isActiveTurn -> activeAccent.copy(alpha = 0.55f)
        else -> GameColors.Hairline
    }
    val borderColor by animateColorAsState(
        targetValue = targetBorder,
        animationSpec = tween(durationMillis = if (animationsEnabled) 180 else 0),
        label = "playerBorderColor"
    )

    val dotColor by animateColorAsState(
        targetValue = when {
            isInCheck -> GameColors.Danger
            isActiveTurn -> activeAccent
            else -> GameColors.TextMuted.copy(alpha = 0.35f)
        },
        animationSpec = tween(durationMillis = if (animationsEnabled) 180 else 0),
        label = "playerDotColor"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = GameColors.BackgroundSecondary.copy(alpha = if (isActiveTurn) 0.96f else 0.78f),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlayerCrestAvatar(
                side = side,
                isActive = isActiveTurn,
                size = 42.dp
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = displayName,
                        style = GameTypography.Title.copy(fontSize = 15.sp),
                        color = if (isActiveTurn) GameColors.TextPrimary else GameColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (isInCheck) {
                        Box(
                            modifier = Modifier
                                .background(
                                    color = GameColors.DangerSurface,
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.badge_check),
                                style = GameTypography.Figure.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = GameColors.Danger
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (capturedPieces.isEmpty()) {
                        Text(
                            text = if (isActiveTurn) {
                                stringResource(R.string.turn_indicator_active)
                            } else {
                                stringResource(R.string.label_captured_empty)
                            },
                            style = GameTypography.BodyMuted,
                            color = GameColors.TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        LazyRow(
                            modifier = Modifier.weight(1f, fill = false),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy((-2).dp)
                        ) {
                            itemsIndexed(capturedPieces) { _, piece ->
                                ChessPieceGlyph(
                                    piece = piece,
                                    fontSize = 16.sp,
                                    pieceTheme = pieceTheme
                                )
                            }
                        }

                        if (materialAdvantage > 0) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "+$materialAdvantage",
                                style = GameTypography.Figure.copy(fontSize = 11.sp),
                                color = GameColors.Highlight
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Restrained active turn beacon dot
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(dotColor, CircleShape)
            )
        }
    }
}
