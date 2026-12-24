package com.samar.animechess.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.samar.animechess.chess.ChessSide
import com.samar.animechess.ui.theme.GameColors

/**
 * Stylized geometric anime-RPG commander portrait placeholder.
 * White represents the Solar Tactician (ivory & soft gold motif).
 * Black represents the Lunar Strategist (obsidian, violet & cyan motif).
 * Designed to be cleanly swapped for 3D character portraits in a later milestone.
 */
@Composable
fun PlayerCrestAvatar(
    side: ChessSide,
    isActive: Boolean,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    val borderColor = when {
        isActive && side == ChessSide.WHITE -> GameColors.Highlight
        isActive && side == ChessSide.BLACK -> GameColors.Secondary
        else -> GameColors.Hairline
    }

    val backgroundBrush = if (side == ChessSide.WHITE) {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF2B2A33), Color(0xFF1A1B26))
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF1E1A38), Color(0xFF101324))
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(backgroundBrush)
            .border(
                width = if (isActive) 1.5.dp else 1.dp,
                color = borderColor,
                shape = shape
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            if (side == ChessSide.WHITE) {
                // Soft solar halo arc
                drawCircle(
                    color = GameColors.Highlight.copy(alpha = 0.22f),
                    radius = w * 0.36f,
                    center = Offset(w * 0.5f, h * 0.38f)
                )
                // Cloak / shoulders silhouette
                val shoulders = Path().apply {
                    moveTo(w * 0.14f, h * 1.0f)
                    lineTo(w * 0.28f, h * 0.66f)
                    lineTo(w * 0.72f, h * 0.66f)
                    lineTo(w * 0.86f, h * 1.0f)
                    close()
                }
                drawPath(path = shoulders, color = Color(0xFFE7E2D6))
                // Collar gold trim
                drawLine(
                    color = GameColors.Highlight,
                    start = Offset(w * 0.36f, h * 0.67f),
                    end = Offset(w * 0.50f, h * 0.84f),
                    strokeWidth = 2.2f
                )
                drawLine(
                    color = GameColors.Highlight,
                    start = Offset(w * 0.64f, h * 0.67f),
                    end = Offset(w * 0.50f, h * 0.84f),
                    strokeWidth = 2.2f
                )
                // Head & crown silhouette
                drawCircle(
                    color = Color(0xFFF5F1E8),
                    radius = w * 0.16f,
                    center = Offset(w * 0.50f, h * 0.44f)
                )
                val tiara = Path().apply {
                    moveTo(w * 0.34f, h * 0.31f)
                    lineTo(w * 0.40f, h * 0.20f)
                    lineTo(w * 0.50f, h * 0.26f)
                    lineTo(w * 0.60f, h * 0.20f)
                    lineTo(w * 0.66f, h * 0.31f)
                    close()
                }
                drawPath(path = tiara, color = GameColors.Highlight)
            } else {
                // Crescent lunar aura
                drawCircle(
                    color = GameColors.Primary.copy(alpha = 0.25f),
                    radius = w * 0.36f,
                    center = Offset(w * 0.5f, h * 0.38f)
                )
                drawCircle(
                    color = GameColors.Secondary.copy(alpha = 0.30f),
                    radius = w * 0.26f,
                    center = Offset(w * 0.5f, h * 0.36f),
                    style = Stroke(width = 1.4f)
                )
                // Dark mantle shoulders
                val mantle = Path().apply {
                    moveTo(w * 0.12f, h * 1.0f)
                    lineTo(w * 0.24f, h * 0.64f)
                    lineTo(w * 0.50f, h * 0.72f)
                    lineTo(w * 0.76f, h * 0.64f)
                    lineTo(w * 0.88f, h * 1.0f)
                    close()
                }
                drawPath(path = mantle, color = Color(0xFF282442))
                // High collar cyan edge
                drawLine(
                    color = GameColors.Secondary.copy(alpha = 0.75f),
                    start = Offset(w * 0.26f, h * 0.65f),
                    end = Offset(w * 0.50f, h * 0.76f),
                    strokeWidth = 1.8f
                )
                drawLine(
                    color = GameColors.Secondary.copy(alpha = 0.75f),
                    start = Offset(w * 0.74f, h * 0.65f),
                    end = Offset(w * 0.50f, h * 0.76f),
                    strokeWidth = 1.8f
                )
                // Head & horned helm silhouette
                drawCircle(
                    color = Color(0xFF131527),
                    radius = w * 0.155f,
                    center = Offset(w * 0.50f, h * 0.44f)
                )
                drawCircle(
                    color = Color(0xFF9F96C9),
                    radius = w * 0.155f,
                    center = Offset(w * 0.50f, h * 0.44f),
                    style = Stroke(width = 1.4f)
                )
                val horns = Path().apply {
                    moveTo(w * 0.36f, h * 0.36f)
                    lineTo(w * 0.29f, h * 0.17f)
                    lineTo(w * 0.44f, h * 0.31f)
                    moveTo(w * 0.64f, h * 0.36f)
                    lineTo(w * 0.71f, h * 0.17f)
                    lineTo(w * 0.56f, h * 0.31f)
                }
                drawPath(
                    path = horns,
                    color = GameColors.Secondary,
                    style = Stroke(width = 2f)
                )
            }
        }
    }
}
