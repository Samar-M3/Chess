package com.samar.animechess.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Minimal, consistent single-weight line icons (24dp viewport, 1.75 stroke)
 * so AnimeChess never relies on emojis or heavy icon library dependencies.
 */
object GameIcons {

    val Back: ImageVector by lazy {
        strokeIcon("Back") {
            moveTo(15f, 5f)
            lineTo(8f, 12f)
            lineTo(15f, 19f)
        }
    }

    val Undo: ImageVector by lazy {
        strokeIcon("Undo") {
            moveTo(9f, 14f)
            lineTo(4f, 9f)
            lineTo(9f, 4f)
            moveTo(20f, 20f)
            verticalLineTo(13f)
            arcTo(4f, 4f, 0f, false, false, 16f, 9f)
            horizontalLineTo(4f)
        }
    }

    val Restart: ImageVector by lazy {
        strokeIcon("Restart") {
            moveTo(20f, 12f)
            arcTo(8f, 8f, 0f, true, true, 17.5f, 6.2f)
            moveTo(20f, 4f)
            verticalLineTo(9f)
            horizontalLineTo(15f)
        }
    }

    val Settings: ImageVector by lazy {
        strokeIcon("Settings") {
            // Sliders icon — crisp, minimal, fits tactical game menus
            moveTo(4f, 7f)
            horizontalLineTo(10f)
            moveTo(14f, 7f)
            horizontalLineTo(20f)
            moveTo(10f, 5f)
            verticalLineTo(9f)

            moveTo(4f, 12f)
            horizontalLineTo(15f)
            moveTo(19f, 12f)
            horizontalLineTo(20f)
            moveTo(15f, 10f)
            verticalLineTo(14f)

            moveTo(4f, 17f)
            horizontalLineTo(7f)
            moveTo(11f, 17f)
            horizontalLineTo(20f)
            moveTo(7f, 15f)
            verticalLineTo(19f)
        }
    }

    val Book: ImageVector by lazy {
        strokeIcon("Book") {
            moveTo(4f, 5.5f)
            arcTo(2.5f, 2.5f, 0f, false, true, 6.5f, 3f)
            horizontalLineTo(12f)
            verticalLineTo(20f)
            horizontalLineTo(6.5f)
            arcTo(2.5f, 2.5f, 0f, false, false, 4f, 21f)
            close()

            moveTo(20f, 5.5f)
            arcTo(2.5f, 2.5f, 0f, false, false, 17.5f, 3f)
            horizontalLineTo(12f)
            verticalLineTo(20f)
            horizontalLineTo(17.5f)
            arcTo(2.5f, 2.5f, 0f, false, true, 20f, 21f)
            close()
        }
    }

    val Info: ImageVector by lazy {
        strokeIcon("Info") {
            moveTo(21f, 12f)
            arcTo(9f, 9f, 0f, true, true, 3f, 12f)
            arcTo(9f, 9f, 0f, true, true, 21f, 12f)
            moveTo(12f, 11f)
            verticalLineTo(16f)
            moveTo(12f, 8f)
            verticalLineTo(8.1f)
        }
    }

    val Play: ImageVector by lazy {
        ImageVector.Builder(
            name = "Play",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.White),
                pathBuilder = {
                    moveTo(7f, 5f)
                    lineTo(19f, 12f)
                    lineTo(7f, 19f)
                    close()
                }
            )
        }.build()
    }

    val SoundOn: ImageVector by lazy {
        strokeIcon("SoundOn") {
            moveTo(11f, 5f)
            lineTo(6f, 9f)
            horizontalLineTo(3f)
            verticalLineTo(15f)
            horizontalLineTo(6f)
            lineTo(11f, 19f)
            close()
            moveTo(15.5f, 8.5f)
            arcTo(5f, 5f, 0f, false, true, 15.5f, 15.5f)
            moveTo(18.5f, 6f)
            arcTo(9f, 9f, 0f, false, true, 18.5f, 18f)
        }
    }

    val SoundOff: ImageVector by lazy {
        strokeIcon("SoundOff") {
            moveTo(11f, 5f)
            lineTo(6f, 9f)
            horizontalLineTo(3f)
            verticalLineTo(15f)
            horizontalLineTo(6f)
            lineTo(11f, 19f)
            close()
            moveTo(16f, 9f)
            lineTo(21f, 15f)
            moveTo(21f, 9f)
            lineTo(16f, 15f)
        }
    }

    val Vibrate: ImageVector by lazy {
        strokeIcon("Vibrate") {
            moveTo(8f, 5f)
            horizontalLineTo(16f)
            verticalLineTo(19f)
            horizontalLineTo(8f)
            close()
            moveTo(4.5f, 8.5f)
            verticalLineTo(15.5f)
            moveTo(19.5f, 8.5f)
            verticalLineTo(15.5f)
        }
    }

    val Motion: ImageVector by lazy {
        strokeIcon("Motion") {
            moveTo(4f, 16f)
            quadTo(9f, 6f, 14f, 12f)
            quadTo(17f, 16f, 20f, 8f)
            moveTo(17f, 8f)
            horizontalLineTo(20f)
            verticalLineTo(11f)
        }
    }

    val BoardGrid: ImageVector by lazy {
        strokeIcon("BoardGrid") {
            moveTo(4f, 4f)
            horizontalLineTo(20f)
            verticalLineTo(20f)
            horizontalLineTo(4f)
            close()
            moveTo(12f, 4f)
            verticalLineTo(20f)
            moveTo(4f, 12f)
            horizontalLineTo(20f)
        }
    }

    val Close: ImageVector by lazy {
        strokeIcon("Close") {
            moveTo(6f, 6f)
            lineTo(18f, 18f)
            moveTo(18f, 6f)
            lineTo(6f, 18f)
        }
    }

    val Check: ImageVector by lazy {
        strokeIcon("Check") {
            moveTo(5f, 12.5f)
            lineTo(9.5f, 17f)
            lineTo(19f, 7.5f)
        }
    }

    private fun strokeIcon(
        name: String,
        build: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit
    ): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathBuilder = build
            )
        }.build()
    }
}
