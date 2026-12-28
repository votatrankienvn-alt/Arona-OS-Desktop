package com.kienpapai.aronaos.launcher.ui.theme

import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Blue Archive signature slanted parallelogram shape.
 */
fun SlantedPanelShape(skewDp: Dp = 12.dp): Shape = GenericShape { size, _ ->
    val skewPx = (skewDp.value * 2.5f).coerceAtMost(size.width * 0.18f)
    moveTo(skewPx, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width - skewPx, size.height)
    lineTo(0f, size.height)
    close()
}

/**
 * Tactical chamfered corner shape for Shittim Chest cards & modals.
 */
fun ChamferedPanelShape(cutDp: Dp = 14.dp): Shape = GenericShape { size, _ ->
    val cut = (cutDp.value * 2.5f).coerceAtMost(minOf(size.width, size.height) * 0.25f)
    moveTo(cut, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width, size.height - cut)
    lineTo(size.width - cut, size.height)
    lineTo(0f, size.height)
    lineTo(0f, cut)
    close()
}

fun DrawScope.drawSchaleGridOverlay(
    lineColor: Color,
    dotColor: Color,
    stepPx: Float = 56f
) {
    val cols = (size.width / stepPx).toInt() + 1
    val rows = (size.height / stepPx).toInt() + 1

    for (i in 0..cols) {
        val x = i * stepPx
        drawLine(
            color = lineColor,
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = 1f
        )
    }
    for (j in 0..rows) {
        val y = j * stepPx
        drawLine(
            color = lineColor,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1f
        )
    }
    for (i in 0..cols) {
        for (j in 0..rows) {
            if ((i + j) % 2 == 0) {
                drawCircle(
                    color = dotColor,
                    radius = 2f,
                    center = Offset(i * stepPx, j * stepPx)
                )
            }
        }
    }
}
