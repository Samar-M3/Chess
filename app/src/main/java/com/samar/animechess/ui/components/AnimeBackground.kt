package com.samar.animechess.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.samar.animechess.ui.theme.ChessTileDark
import com.samar.animechess.ui.theme.ChessTileLight
import com.samar.animechess.ui.theme.CrimsonPrimary
import com.samar.animechess.ui.theme.DeepIndigo
import com.samar.animechess.ui.theme.MoonlightGold
import com.samar.animechess.ui.theme.NightInk

/**
 * Full-bleed dark anime-inspired atmospheric backdrop featuring a subtle
 * crimson/moonlight horizon glow and a faded 2D chessboard floor silhouette.
 */
@Composable
fun AnimeBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        NightInk,
                        DeepIndigo,
                        NightInk
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Soft crimson aura behind the title emblem
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CrimsonPrimary.copy(alpha = 0.24f),
                        CrimsonPrimary.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = Offset(width * 0.5f, height * 0.30f),
                    radius = width * 0.85f
                ),
                radius = width * 0.85f,
                center = Offset(width * 0.5f, height * 0.30f)
            )

            // Subtle moonlight-gold rim accent from top-right
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        MoonlightGold.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = Offset(width * 0.90f, height * 0.12f),
                    radius = width * 0.55f
                ),
                radius = width * 0.55f,
                center = Offset(width * 0.90f, height * 0.12f)
            )

            // Delicate diagonal katana-like slash lines for anime dynamism
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        CrimsonPrimary.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    start = Offset(0f, height * 0.26f),
                    end = Offset(width, height * 0.08f)
                ),
                start = Offset(0f, height * 0.26f),
                end = Offset(width, height * 0.08f),
                strokeWidth = 2f
            )
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        MoonlightGold.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    start = Offset(width * 0.1f, height * 0.44f),
                    end = Offset(width * 1.05f, height * 0.24f)
                ),
                start = Offset(width * 0.1f, height * 0.44f),
                end = Offset(width * 1.05f, height * 0.24f),
                strokeWidth = 1.5f
            )

            // Faded 2D perspective chessboard floor at the bottom
            val horizonY = height * 0.62f
            val bottomY = height
            val boardRows = 6
            val boardCols = 8
            val topHalfWidth = width * 0.42f
            val bottomHalfWidth = width * 0.95f
            val centerX = width * 0.5f

            for (row in 0 until boardRows) {
                val t0 = row.toFloat() / boardRows
                val t1 = (row + 1).toFloat() / boardRows
                // Slight easing for perspective depth
                val e0 = t0 * t0
                val e1 = t1 * t1

                val y0 = horizonY + (bottomY - horizonY) * e0
                val y1 = horizonY + (bottomY - horizonY) * e1
                val hw0 = topHalfWidth + (bottomHalfWidth - topHalfWidth) * e0
                val hw1 = topHalfWidth + (bottomHalfWidth - topHalfWidth) * e1
                val rowAlpha = (0.04f + 0.42f * e1).coerceAtMost(0.45f)

                for (col in 0 until boardCols) {
                    val f0 = col.toFloat() / boardCols
                    val f1 = (col + 1).toFloat() / boardCols

                    val x00 = (centerX - hw0) + (2f * hw0) * f0
                    val x01 = (centerX - hw0) + (2f * hw0) * f1
                    val x10 = (centerX - hw1) + (2f * hw1) * f0
                    val x11 = (centerX - hw1) + (2f * hw1) * f1

                    val tileColor = if ((row + col) % 2 == 0) ChessTileLight else ChessTileDark
                    val tilePath = Path().apply {
                        moveTo(x00, y0)
                        lineTo(x01, y0)
                        lineTo(x11, y1)
                        lineTo(x10, y1)
                        close()
                    }
                    drawPath(
                        path = tilePath,
                        color = tileColor.copy(alpha = rowAlpha)
                    )
                }
            }

            // Soft vignette overlay over the chessboard horizon seam
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        NightInk.copy(alpha = 0f),
                        NightInk.copy(alpha = 0.72f),
                        NightInk.copy(alpha = 0f),
                        NightInk.copy(alpha = 0.45f)
                    ),
                    startY = horizonY - height * 0.08f,
                    endY = bottomY
                )
            )
        }

        content()
    }
}

/**
 * Stylized geometric chess crown emblem rendered sharply at any screen density.
 */
@Composable
fun AnimeCrownEmblem(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Subtle outer diamond halo
        val diamond = Path().apply {
            moveTo(w * 0.5f, h * 0.04f)
            lineTo(w * 0.96f, h * 0.5f)
            lineTo(w * 0.5f, h * 0.96f)
            lineTo(w * 0.04f, h * 0.5f)
            close()
        }
        drawPath(
            path = diamond,
            color = MoonlightGold.copy(alpha = 0.28f),
            style = Stroke(width = 2.5f)
        )

        // Crown body
        val crown = Path().apply {
            moveTo(w * 0.26f, h * 0.67f)
            lineTo(w * 0.21f, h * 0.36f)
            lineTo(w * 0.38f, h * 0.48f)
            lineTo(w * 0.50f, h * 0.24f)
            lineTo(w * 0.62f, h * 0.48f)
            lineTo(w * 0.79f, h * 0.36f)
            lineTo(w * 0.74f, h * 0.67f)
            close()
        }
        drawPath(
            path = crown,
            brush = Brush.verticalGradient(
                colors = listOf(CrimsonPrimary, Color(0xFF9F1D3A)),
                startY = h * 0.24f,
                endY = h * 0.67f
            )
        )
        drawPath(
            path = crown,
            color = MoonlightGold.copy(alpha = 0.65f),
            style = Stroke(width = 2f)
        )

        // Gold base pedestal
        val base = Path().apply {
            moveTo(w * 0.28f, h * 0.72f)
            lineTo(w * 0.72f, h * 0.72f)
            lineTo(w * 0.69f, h * 0.79f)
            lineTo(w * 0.31f, h * 0.79f)
            close()
        }
        drawPath(path = base, color = MoonlightGold)

        // Center jewel above crown peak
        drawCircle(
            color = MoonlightGold,
            radius = w * 0.045f,
            center = Offset(w * 0.50f, h * 0.16f)
        )
    }
}
