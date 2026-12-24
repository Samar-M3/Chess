package com.samar.animechess.ui.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.samar.animechess.R
import com.samar.animechess.chess.ChessPiece
import com.samar.animechess.chess.ChessSide
import com.samar.animechess.chess.PromotionChoice
import com.samar.animechess.settings.PieceTheme
import com.samar.animechess.ui.theme.GameColors
import com.samar.animechess.ui.theme.GameTypography

@Composable
fun PromotionDialog(
    side: ChessSide,
    pieceTheme: PieceTheme,
    onSelect: (PromotionChoice) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = GameColors.BackgroundSecondary,
            border = BorderStroke(1.dp, GameColors.HairlineGold),
            shadowElevation = 14.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.promotion_title),
                    style = GameTypography.ScreenTitle.copy(fontSize = 20.sp),
                    color = GameColors.TextPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = stringResource(R.string.promotion_subtitle),
                    style = GameTypography.BodyMuted,
                    color = GameColors.TextSecondary
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PromotionChoice.entries.forEach { choice ->
                        val labelRes = when (choice) {
                            PromotionChoice.QUEEN -> R.string.piece_queen
                            PromotionChoice.ROOK -> R.string.piece_rook
                            PromotionChoice.BISHOP -> R.string.piece_bishop
                            PromotionChoice.KNIGHT -> R.string.piece_knight
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelect(choice) },
                            shape = RoundedCornerShape(10.dp),
                            color = GameColors.Surface,
                            border = BorderStroke(1.dp, GameColors.Hairline)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier.size(44.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    ChessPieceGlyph(
                                        piece = ChessPiece(side = side, type = choice.pieceType),
                                        fontSize = 30.sp,
                                        pieceTheme = pieceTheme
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(labelRes),
                                    style = GameTypography.BodyMuted.copy(color = GameColors.TextPrimary),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                TextButton(onClick = onDismiss) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        style = GameTypography.ButtonCompact,
                        color = GameColors.TextSecondary
                    )
                }
            }
        }
    }
}
