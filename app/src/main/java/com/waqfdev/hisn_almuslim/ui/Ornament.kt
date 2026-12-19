package com.waqfdev.hisn_almuslim.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Geometric Islamic ornament background, drawn procedurally with Canvas
 * (no image assets). Mohamed asked (2026-12-19) for gray geometric
 * patterns like another app's ornament picker, blending into the UI
 * with a gradual fade-out instead of a hard edge.
 *
 * Styles: 0 = none, 1..8 = patterns below. Lines are always gray
 * (onSurface at low alpha, so light/dark both read gray, never the
 * accent color), strongest at the bottom-left corner and fading
 * diagonally toward the top-right via a radial-gradient alpha mask.
 */
@Composable
fun CornerDecoration(style: Int, modifier: Modifier = Modifier) {
    if (style !in 1..8) return
    val lineColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.20f)
    Canvas(modifier = modifier.fillMaxSize()) {
        val tile = 84.dp.toPx()
        val stroke = 1.2.dp.toPx()
        // Draw the pattern into an offscreen layer, then mask it with a
        // radial gradient (opaque at bottom-left -> transparent) using
        // DstIn, so the ornament dissolves gradually into the background.
        drawIntoCanvas { canvas ->
            canvas.saveLayer(Rect(Offset.Zero, size), Paint())
            drawOrnamentPattern(style, lineColor, tile, stroke)
            val radius = hypot(size.width, size.height) * 0.92f
            drawRect(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to Color.Black,
                        0.45f to Color.Black.copy(alpha = 0.62f),
                        0.78f to Color.Black.copy(alpha = 0.18f),
                        1.0f to Color.Transparent
                    ),
                    center = Offset(0f, size.height),
                    radius = radius
                ),
                blendMode = BlendMode.DstIn
            )
            canvas.restore()
        }
    }
}

/** Mini live preview of a pattern, used by the settings picker tiles. */
@Composable
fun OrnamentPreview(style: Int, modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
    Canvas(modifier = modifier) {
        drawOrnamentPattern(style, lineColor, tile = 30.dp.toPx(), stroke = 1.dp.toPx())
    }
}

/** Tiles [style]'s motif across the whole canvas. */
fun DrawScope.drawOrnamentPattern(style: Int, color: Color, tile: Float, stroke: Float) {
    if (style !in 1..8 || tile <= 0f) return
    val cols = ceil(size.width / tile).toInt() + 1
    val rows = ceil(size.height / tile).toInt() + 1
    for (row in 0 until rows) {
        for (col in 0 until cols) {
            var cx = col * tile
            val cy = row * tile
            // Mihrab arches stagger alternate rows like a real arcade.
            if (style == 8 && row % 2 == 1) cx += tile / 2f
            drawMotif(style, cx, cy, tile, color, stroke)
        }
    }
}

private fun DrawScope.drawMotif(
    style: Int,
    cx: Float,
    cy: Float,
    s: Float,
    color: Color,
    stroke: Float
) {
    when (style) {
        1 -> {
            // Eight-pointed star lattice with small diamonds between stars.
            drawPolygon(starPoints(cx, cy, 8, s * 0.40f, s * 0.22f), color, stroke)
            drawPolygon(regularPoints(cx, cy, 8, s * 0.15f), color, stroke)
            for (dx in floatArrayOf(-0.5f, 0.5f)) {
                for (dy in floatArrayOf(-0.5f, 0.5f)) {
                    drawPolygon(
                        regularPoints(cx + dx * s, cy + dy * s, 4, s * 0.13f),
                        color, stroke
                    )
                }
            }
        }
        2 -> {
            // Octagon-and-cross lattice.
            drawPolygon(regularPoints(cx, cy, 8, s * 0.36f), color, stroke)
            drawPolygon(regularPoints(cx, cy, 8, s * 0.36f, rot = PI / 8), color, stroke)
            for (dx in floatArrayOf(-0.5f, 0.5f)) {
                for (dy in floatArrayOf(-0.5f, 0.5f)) {
                    val px = cx + dx * s
                    val py = cy + dy * s
                    val arm = s * 0.16f
                    val w = s * 0.055f
                    // Plus/cross outline at each cell corner.
                    drawPolygon(
                        listOf(
                            Offset(px - w, py - arm), Offset(px + w, py - arm),
                            Offset(px + w, py - w), Offset(px + arm, py - w),
                            Offset(px + arm, py + w), Offset(px + w, py + w),
                            Offset(px + w, py + arm), Offset(px - w, py + arm),
                            Offset(px - w, py + w), Offset(px - arm, py + w),
                            Offset(px - arm, py - w), Offset(px - w, py - w)
                        ),
                        color, stroke
                    )
                }
            }
        }
        3 -> {
            // Sunburst rosette / shamsa medallion.
            drawCircle(color, s * 0.13f, Offset(cx, cy), style = Stroke(stroke))
            drawCircle(color, s * 0.30f, Offset(cx, cy), style = Stroke(stroke))
            for (i in 0 until 16) {
                val a = i * PI / 8
                val inner = if (i % 2 == 0) s * 0.30f else s * 0.34f
                val outer = if (i % 2 == 0) s * 0.47f else s * 0.40f
                drawLine(
                    color,
                    Offset(cx + inner * cos(a).toFloat(), cy + inner * sin(a).toFloat()),
                    Offset(cx + outer * cos(a).toFloat(), cy + outer * sin(a).toFloat()),
                    stroke
                )
            }
        }
        4 -> {
            // Eight-pointed stars grid.
            drawPolygon(starPoints(cx, cy, 8, s * 0.46f, s * 0.25f), color, stroke)
            drawPolygon(regularPoints(cx, cy, 8, s * 0.17f), color, stroke)
            drawCircle(color, s * 0.05f, Offset(cx, cy), style = Stroke(stroke))
        }
        5 -> {
            // Hexagon-and-dot lattice.
            drawPolygon(regularPoints(cx, cy, 6, s * 0.44f, rot = PI / 2), color, stroke)
            drawPolygon(regularPoints(cx, cy, 6, s * 0.30f, rot = PI / 2), color, stroke)
            drawCircle(color, s * 0.07f, Offset(cx, cy), style = Stroke(stroke))
            for (dx in floatArrayOf(-0.5f, 0.5f)) {
                for (dy in floatArrayOf(-0.5f, 0.5f)) {
                    drawCircle(
                        color, s * 0.06f,
                        Offset(cx + dx * s, cy + dy * s),
                        style = Stroke(stroke)
                    )
                }
            }
        }
        6 -> {
            // Girih decagon-and-pentagon lattice: ten-pointed star with
            // pentagons in the gaps between stars.
            drawPolygon(starPoints(cx, cy, 10, s * 0.42f, s * 0.28f), color, stroke)
            drawPolygon(regularPoints(cx, cy, 10, s * 0.18f), color, stroke)
            for (dx in floatArrayOf(-0.5f, 0.5f)) {
                for (dy in floatArrayOf(-0.5f, 0.5f)) {
                    drawPolygon(
                        regularPoints(cx + dx * s, cy + dy * s, 5, s * 0.15f, rot = -PI / 2),
                        color, stroke
                    )
                }
            }
        }
        7 -> {
            // Interlaced knot / hasir weave: overlapping axis-aligned and
            // rotated squares with strap bands running between cells.
            val half = s * 0.34f
            drawPolygon(
                listOf(
                    Offset(cx - half, cy - half), Offset(cx + half, cy - half),
                    Offset(cx + half, cy + half), Offset(cx - half, cy + half)
                ),
                color, stroke
            )
            drawPolygon(regularPoints(cx, cy, 4, s * 0.48f), color, stroke)
            drawPolygon(
                listOf(
                    Offset(cx - half * 0.55f, cy - half * 0.55f),
                    Offset(cx + half * 0.55f, cy - half * 0.55f),
                    Offset(cx + half * 0.55f, cy + half * 0.55f),
                    Offset(cx - half * 0.55f, cy + half * 0.55f)
                ),
                color, stroke
            )
            // Strap bands to neighbouring cells (double lines).
            val band = s * 0.09f
            for (sign in floatArrayOf(-1f, 1f)) {
                drawLine(
                    color,
                    Offset(cx + sign * half, cy - band),
                    Offset(cx + sign * s * 0.5f, cy - band),
                    stroke
                )
                drawLine(
                    color,
                    Offset(cx + sign * half, cy + band),
                    Offset(cx + sign * s * 0.5f, cy + band),
                    stroke
                )
                drawLine(
                    color,
                    Offset(cx - band, cy + sign * half),
                    Offset(cx - band, cy + sign * s * 0.5f),
                    stroke
                )
                drawLine(
                    color,
                    Offset(cx + band, cy + sign * half),
                    Offset(cx + band, cy + sign * s * 0.5f),
                    stroke
                )
            }
        }
        8 -> {
            // Mihrab arch lattice: rows of pointed horseshoe arches.
            drawArch(cx, cy, s * 0.74f, s * 0.94f, color, stroke)
            drawArch(cx, cy, s * 0.52f, s * 0.76f, color, stroke)
            drawCircle(
                color, s * 0.05f,
                Offset(cx, cy - s * 0.10f),
                style = Stroke(stroke)
            )
        }
    }
}

/** Pointed arch outline: vertical jambs curving to an apex. */
private fun DrawScope.drawArch(
    cx: Float,
    cy: Float,
    width: Float,
    height: Float,
    color: Color,
    stroke: Float
) {
    val left = cx - width / 2f
    val right = cx + width / 2f
    val bottom = cy + height / 2f
    val springY = cy - height * 0.08f
    val apexY = cy - height / 2f
    val path = Path().apply {
        moveTo(left, bottom)
        lineTo(left, springY)
        quadraticBezierTo(left, apexY + height * 0.10f, cx, apexY)
        quadraticBezierTo(right, apexY + height * 0.10f, right, springY)
        lineTo(right, bottom)
    }
    drawPath(path, color, style = Stroke(stroke))
}

private fun DrawScope.drawPolygon(points: List<Offset>, color: Color, stroke: Float) {
    if (points.isEmpty()) return
    val path = Path().apply {
        moveTo(points[0].x, points[0].y)
        for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
        close()
    }
    drawPath(path, color, style = Stroke(stroke))
}

private fun regularPoints(
    cx: Float,
    cy: Float,
    sides: Int,
    radius: Float,
    rot: Double = -PI / 2
): List<Offset> = (0 until sides).map { i ->
    val a = rot + i * 2 * PI / sides
    Offset(cx + radius * cos(a).toFloat(), cy + radius * sin(a).toFloat())
}

private fun starPoints(
    cx: Float,
    cy: Float,
    points: Int,
    outer: Float,
    inner: Float,
    rot: Double = -PI / 2
): List<Offset> = (0 until points * 2).map { i ->
    val a = rot + i * PI / points
    val r = if (i % 2 == 0) outer else inner
    Offset(cx + r * cos(a).toFloat(), cy + r * sin(a).toFloat())
}
