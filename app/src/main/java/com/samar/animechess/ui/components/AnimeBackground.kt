package com.samar.animechess.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.samar.animechess.ui.theme.GameColors
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-bleed dark anime strategy backdrop.
 *
 * When [showHeroArt] is true (Home screen), renders a quiet celestial astrolabe,
 * subtle crescent moon, and fading 2D chess floor perspective.
 * When [showHeroArt] is false (Game / Settings screens), keeps surfaces calm and
 * distraction-free so the chessboard stays the focal point.
 */
@Composable
fun AnimeBackground(
    modifier: Modifier = Modifier,
    showHeroArt: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        GameColors.Background,
                        GameColors.BackgroundSecondary,
                        GameColors.Background
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            if (showHeroArt) {
                // Restrained celestial light wash near upper center
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            GameColors.Primary.copy(alpha = 0.14f),
                            GameColors.Primary.copy(alpha = 0.03f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.5f, h * 0.27f),
                        radius = w * 0.72f
                    ),
                    radius = w * 0.72f,
                    center = Offset(w * 0.5f, h * 0.27f)
                )

                // Architectural celestial astrolabe rings behind the crest
                val astrolabeCenter = Offset(w * 0.5f, h * 0.27f)
                val outerRadius = w * 0.42f
                val innerRadius = w * 0.29f

                drawCircle(
                    color = GameColors.Hairline,
                    radius = outerRadius,
                    center = astrolabeCenter,
                    style = Stroke(width = 1.2f)
                )
                drawCircle(
                    color = GameColors.Highlight.copy(alpha = 0.16f),
                    radius = innerRadius,
                    center = astrolabeCenter,
                    style = Stroke(width = 1f)
                )

                // Partial golden orbital arc
                drawArc(
                    color = GameColors.Highlight.copy(alpha = 0.42f),
                    startAngle = 210f,
                    sweepAngle = 72f,
                    useCenter = false,
                    topLeft = Offset(
                        astrolabeCenter.x - outerRadius,
                        astrolabeCenter.y - outerRadius
                    ),
                    size = Size(outerRadius * 2f, outerRadius * 2f),
                    style = Stroke(width = 1.8f, cap = StrokeCap.Round)
                )

                // Subtle compass ticks around outer astrolabe ring
                for (i in 0 until 24) {
                    val angle = Math.toRadians(i * 15.0)
                    val isCardinal = i % 6 == 0
                    val tickLen = if (isCardinal) 14f else 6f
                    val rStart = outerRadius - tickLen * 0.5f
                    val rEnd = outerRadius + tickLen * 0.5f
                    val cosA = cos(angle).toFloat()
                    val sinA = sin(angle).toFloat()
                    drawLine(
                        color = if (isCardinal) {
                            GameColors.Highlight.copy(alpha = 0.36f)
                        } else {
                            GameColors.Hairline
                        },
                        start = Offset(astrolabeCenter.x + rStart * cosA, astrolabeCenter.y + rStart * sinA),
                        end = Offset(astrolabeCenter.x + rEnd * cosA, astrolabeCenter.y + rEnd * sinA),
                        strokeWidth = if (isCardinal) 1.6f else 1f
                    )
                }

                // Vertical axis hairlines (Japanese fantasy menu symmetry)
                drawLine(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            GameColors.Hairline,
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = h * 0.56f
                    ),
                    start = Offset(w * 0.5f, 0f),
                    end = Offset(w * 0.5f, h * 0.56f),
                    strokeWidth = 1f
                )

                // Minimal twinkling star specks (fixed deterministic coordinates)
                val stars = listOf(
                    Offset(0.14f, 0.11f) to 1.8f,
                    Offset(0.24f, 0.21f) to 1.2f,
                    Offset(0.83f, 0.14f) to 2.0f,
                    Offset(0.76f, 0.29f) to 1.3f,
                    Offset(0.18f, 0.38f) to 1.4f,
                    Offset(0.88f, 0.40f) to 1.2f,
                    Offset(0.32f, 0.08f) to 1.2f,
                    Offset(0.68f, 0.09f) to 1.5f
                )
                stars.forEach { (pt, radius) ->
                    drawCircle(
                        color = GameColors.TextPrimary.copy(alpha = 0.28f),
                        radius = radius,
                        center = Offset(w * pt.x, h * pt.y)
                    )
                }

                // Horizon hairline + subtle fading 2D perspective chess floor
                val horizonY = h * 0.66f
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            GameColors.Highlight.copy(alpha = 0.28f),
                            Color.Transparent
                        )
                    ),
                    start = Offset(0f, horizonY),
                    end = Offset(w, horizonY),
                    strokeWidth = 1f
                )

                val boardRows = 6
                val boardCols = 8
                val topHalfWidth = w * 0.46f
                val bottomHalfWidth = w * 0.98f
                val centerX = w * 0.5f

                for (row in 0 until boardRows) {
                    val t0 = row.toFloat() / boardRows
                    val t1 = (row + 1).toFloat() / boardRows
                    val e0 = t0 * t0
                    val e1 = t1 * t1

                    val y0 = horizonY + (h - horizonY) * e0
                    val y1 = horizonY + (h - horizonY) * e1
                    val hw0 = topHalfWidth + (bottomHalfWidth - topHalfWidth) * e0
                    val hw1 = topHalfWidth + (bottomHalfWidth - topHalfWidth) * e1
                    val rowAlpha = (0.04f + 0.36f * e1).coerceAtMost(0.40f)

                    for (col in 0 until boardCols) {
                        val f0 = col.toFloat() / boardCols
                        val f1 = (col + 1).toFloat() / boardCols

                        val x00 = (centerX - hw0) + (2f * hw0) * f0
                        val x01 = (centerX - hw0) + (2f * hw0) * f1
                        val x10 = (centerX - hw1) + (2f * hw1) * f0
                        val x11 = (centerX - hw1) + (2f * hw1) * f1

                        val tileColor = if ((row + col) % 2 == 0) {
                            Color(0xFF232840)
                        } else {
                            Color(0xFF121626)
                        }

                        val path = Path().apply {
                            moveTo(x00, y0)
                            lineTo(x01, y0)
                            lineTo(x11, y1)
                            lineTo(x10, y1)
                            close()
                        }
                        drawPath(path = path, color = tileColor.copy(alpha = rowAlpha))
                    }
                }

                // Soft atmospheric fade over the bottom chessboard edge
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            GameColors.Background.copy(alpha = 0.78f)
                        ),
                        startY = horizonY + (h - horizonY) * 0.25f,
                        endY = h
                    )
                )
            } else {
                // Subtle calm vignette for gameplay and settings screens
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            GameColors.Surface.copy(alpha = 0.38f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.5f, h * 0.45f),
                        radius = w * 0.9f
                    ),
                    radius = w * 0.9f,
                    center = Offset(w * 0.5f, h * 0.45f)
                )
            }
        }

        content()
    }
}

/**
 * Refined geometric chess crest emblem used as the AnimeChess brand mark.
 */
@Composable
fun AnimeCrownEmblem(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Outer crisp diamond frame
        val diamond = Path().apply {
            moveTo(w * 0.5f, h * 0.05f)
            lineTo(w * 0.95f, h * 0.5f)
            lineTo(w * 0.5f, h * 0.95f)
            lineTo(w * 0.05f, h * 0.5f)
            close()
        }
        drawPath(
            path = diamond,
            color = GameColors.BackgroundSecondary.copy(alpha = 0.85f)
        )
        drawPath(
            path = diamond,
            color = GameColors.Highlight.copy(alpha = 0.48f),
            style = Stroke(width = 2f)
        )

        // Subtle inner inset diamond
        val innerDiamond = Path().apply {
            moveTo(w * 0.5f, h * 0.14f)
            lineTo(w * 0.86f, h * 0.5f)
            lineTo(w * 0.5f, h * 0.86f)
            lineTo(w * 0.14f, h * 0.5f)
            close()
        }
        drawPath(
            path = innerDiamond,
            color = GameColors.Hairline,
            style = Stroke(width = 1.2f)
        )

        // Stylized tactical king crown silhouette
        val crown = Path().apply {
            moveTo(w * 0.29f, h * 0.64f)
            lineTo(w * 0.24f, h * 0.40f)
            lineTo(w * 0.40f, h * 0.50f)
            lineTo(w * 0.50f, h * 0.28f)
            lineTo(w * 0.60f, h * 0.50f)
            lineTo(w * 0.76f, h * 0.40f)
            lineTo(w * 0.71f, h * 0.64f)
            close()
        }
        drawPath(
            path = crown,
            brush = Brush.verticalGradient(
                colors = listOf(GameColors.Highlight, Color(0xFFB8964A)),
                startY = h * 0.28f,
                endY = h * 0.64f
            )
        )

        // Subtle violet center facet
        val facet = Path().apply {
            moveTo(w * 0.50f, h * 0.37f)
            lineTo(w * 0.56f, h * 0.52f)
            lineTo(w * 0.50f, h * 0.60f)
            lineTo(w * 0.44f, h * 0.52f)
            close()
        }
        drawPath(path = facet, color = GameColors.Primary)

        // Base plinth
        val base = Path().apply {
            moveTo(w * 0.31f, h * 0.69f)
            lineTo(w * 0.69f, h * 0.69f)
            lineTo(w * 0.66f, h * 0.74f)
            lineTo(w * 0.34f, h * 0.74f)
            close()
        }
        drawPath(path = base, color = GameColors.Highlight)

        // Minimal apex star diamond above center spike
        drawCircle(
            color = GameColors.TextPrimary,
            radius = w * 0.030f,
            center = Offset(w * 0.50f, h * 0.21f)
        )
    }
}
