package com.kienpapai.aronaos.launcher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.kienpapai.aronaos.launcher.ui.theme.LocalShittimPalette
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Interactive 3x3 pattern pad supporting both smooth drag gestures and individual
 * 48.dp tap targets for accessibility and automated verification.
 */
@Composable
fun PatternLockView(
    selectedNodes: List<Int>,
    onNodesChanged: (List<Int>) -> Unit,
    onPatternFinished: (List<Int>) -> Unit,
    isError: Boolean = false,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val density = LocalDensity.current
    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var activeDragPoint by remember { mutableStateOf<Offset?>(null) }
    val draftNodes = remember { mutableStateListOf<Int>() }

    val displayNodes = if (activeDragPoint != null) draftNodes.toList() else selectedNodes
    val lineColor = if (isError) palette.hudPink else palette.hudAccent

    fun nodeCenter(index: Int, size: IntSize): Offset {
        val row = index / 3
        val col = index % 3
        val cellW = size.width / 3f
        val cellH = size.height / 3f
        return Offset(cellW * col + cellW / 2f, cellH * row + cellH / 2f)
    }

    fun findHitNode(point: Offset, size: IntSize): Int? {
        if (size.width <= 0 || size.height <= 0) return null
        val hitRadius = minOf(size.width, size.height) / 7.2f
        for (i in 0..8) {
            val center = nodeCenter(i, size)
            if (hypot(point.x - center.x, point.y - center.y) <= hitRadius) {
                return i
            }
        }
        return null
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .onSizeChanged { containerSize = it }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectDragGestures(
                    onDragStart = { startOffset ->
                        draftNodes.clear()
                        activeDragPoint = startOffset
                        findHitNode(startOffset, containerSize)?.let { node ->
                            draftNodes.add(node)
                            onNodesChanged(draftNodes.toList())
                        }
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        activeDragPoint = change.position
                        findHitNode(change.position, containerSize)?.let { node ->
                            if (node !in draftNodes) {
                                draftNodes.add(node)
                                onNodesChanged(draftNodes.toList())
                            }
                        }
                    },
                    onDragEnd = {
                        val completed = draftNodes.toList()
                        activeDragPoint = null
                        draftNodes.clear()
                        if (completed.isNotEmpty()) {
                            onPatternFinished(completed)
                        }
                    },
                    onDragCancel = {
                        activeDragPoint = null
                        draftNodes.clear()
                        onNodesChanged(emptyList())
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val intSize = IntSize(size.width.roundToInt(), size.height.roundToInt())
            val centers = List(9) { nodeCenter(it, intSize) }

            // Draw connecting segments
            if (displayNodes.size >= 2) {
                for (i in 0 until displayNodes.lastIndex) {
                    val start = centers[displayNodes[i]]
                    val end = centers[displayNodes[i + 1]]
                    drawLine(
                        color = lineColor.copy(alpha = 0.35f),
                        start = start,
                        end = end,
                        strokeWidth = 12.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = lineColor,
                        start = start,
                        end = end,
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            // Active trailing line while dragging
            val tail = activeDragPoint
            if (tail != null && displayNodes.isNotEmpty()) {
                drawLine(
                    color = lineColor.copy(alpha = 0.65f),
                    start = centers[displayNodes.last()],
                    end = tail,
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Draw 9 grid nodes
            centers.forEachIndexed { index, center ->
                val isSelected = index in displayNodes
                val ringColor = when {
                    isSelected && isError -> palette.hudPink
                    isSelected -> palette.hudAccent
                    else -> palette.panelBorder
                }
                val outerRadius = if (isSelected) 22.dp.toPx() else 16.dp.toPx()
                val innerRadius = if (isSelected) 9.dp.toPx() else 6.dp.toPx()

                if (isSelected) {
                    drawCircle(
                        color = ringColor.copy(alpha = 0.18f),
                        radius = outerRadius,
                        center = center
                    )
                }
                drawCircle(
                    color = ringColor,
                    radius = outerRadius,
                    center = center,
                    style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round)
                )
                drawCircle(
                    color = if (isSelected) ringColor else palette.textSecondary.copy(alpha = 0.7f),
                    radius = innerRadius,
                    center = center
                )
            }
        }

        // Accessible 48.dp tap targets overlaid on each node
        if (containerSize.width > 0 && containerSize.height > 0) {
            val touchSizePx = with(density) { 48.dp.roundToPx() }
            for (index in 0..8) {
                val center = nodeCenter(index, containerSize)
                val x = (center.x - touchSizePx / 2f).roundToInt()
                val y = (center.y - touchSizePx / 2f).roundToInt()
                Box(
                    modifier = Modifier
                        .offset { IntOffset(x, y) }
                        .size(48.dp)
                        .semantics {
                            contentDescription = "Pattern dot ${index + 1}"
                        }
                        .clickable(
                            enabled = enabled,
                            role = Role.Button,
                            onClick = {
                                if (index !in selectedNodes) {
                                    onNodesChanged(selectedNodes + index)
                                }
                            }
                        )
                        .testTag("pattern_node_$index")
                )
            }
        }
    }
}
