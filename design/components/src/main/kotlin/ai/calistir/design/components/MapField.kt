package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * Deterministic WIRE ground: ink blocks, a three-class road ramp, water,
 * dashed rail, corridor buffer, route, range rings, hollow candidates and a
 * bracketed target. No renderer sits here; the canvas is the fallback look
 * and the frame every map screen composes over.
 */
@Composable
fun MapField(
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    corridor: Boolean = true,
    rings: Boolean = true,
    target: Boolean = true,
    candidates: Int = 2,
    labels: Boolean = true,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val tokens = LocalCalistirTokens.current
    val ink = if (state.isEnabled()) 1f else DISABLED_MAP_ALPHA
    val radius = RoundedCornerShape(tokens.metrics.radius)
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(radius)
            .background(tokens.colors.sunken)
            .border(tokens.metrics.rule, tokens.colors.bracket.copy(alpha = 0.6f), radius)
            .semantics { contentDescription = "map field" },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawBlocks(tokens.colors.surface, ink)
            drawWater(tokens.colors.bg, tokens.colors.motion.copy(alpha = WATER_EDGE * ink))
            drawRoads(tokens.colors.bracket.copy(alpha = ink), tokens.colors.textMuted.copy(alpha = ink))
            drawRail(tokens.colors.textMuted.copy(alpha = ink))
            if (corridor) drawCorridor(tokens.colors.motion, ink)
            if (rings) drawRings(tokens.colors.action, ink)
            drawCandidates(tokens.colors.motion, ink, candidates)
            if (target) drawTarget(tokens.colors.action, ink)
            drawNorth(tokens.colors.textDim, ink)
            if (labels) drawLabels(tokens.colors.textDim, ink)
        }
        content()
    }
}

private fun DrawScope.drawBlocks(ink: Color, alpha: Float) {
    val gap = size.width * BLOCK_GAP
    for (row in BLOCKS.indices) {
        for (col in BLOCKS[row].indices) {
            val cell = BLOCKS[row][col]
            if (cell == 0) continue
            val left = size.width * COL_X[col] + gap / 2f
            val top = size.height * ROW_Y[row] + gap / 2f
            val width = size.width * (COL_X[col + 1] - COL_X[col]) - gap
            val height = size.height * (ROW_Y[row + 1] - ROW_Y[row]) - gap
            drawRect(
                ink.copy(alpha = ink.alpha * alpha),
                topLeft = Offset(left, top),
                size = Size(width.coerceAtLeast(0f), height.coerceAtLeast(0f)),
            )
        }
    }
}

private fun DrawScope.drawWater(fill: Color, edge: Color) {
    val path = Path().apply {
        moveTo(0f, size.height * WATER_TOP)
        lineTo(size.width * WATER_MID, size.height * WATER_TOP)
        lineTo(size.width * WATER_MID, size.height)
        lineTo(0f, size.height)
        close()
    }
    drawPath(path, fill)
    drawPath(path, edge, style = Stroke(width = size.width * WATER_STROKE))
    clipPath(path) {
        val step = size.width * WATER_HATCH
        var x = -size.height
        while (x < size.width) {
            drawLine(edge.copy(alpha = edge.alpha * HATCH_ALPHA), Offset(x, size.height), Offset(x + size.height, 0f), strokeWidth = 1f)
            x += step
        }
    }
}

private fun DrawScope.drawRoads(major: Color, minor: Color) {
    COL_X.forEachIndexed { index, x ->
        val width = when (index) {
            1, MAIN_ROAD_INDEX -> size.width * ROAD_MAJOR
            else -> size.width * ROAD_MINOR
        }
        drawLine(major.copy(alpha = major.alpha * ROAD_INK), Offset(size.width * x, 0f), Offset(size.width * x, size.height), strokeWidth = width)
    }
    ROW_Y.forEachIndexed { index, y ->
        val width = when (index) {
            1, MAIN_ROW_INDEX -> size.height * ROAD_MAJOR
            else -> size.height * ROAD_MINOR
        }
        drawLine(minor.copy(alpha = minor.alpha * ROAD_INK), Offset(0f, size.height * y), Offset(size.width, size.height * y), strokeWidth = width)
    }
    drawLine(
        major.copy(alpha = major.alpha * ROAD_INK),
        Offset(size.width * AVENUE_FROM.x, size.height * AVENUE_FROM.y),
        Offset(size.width * AVENUE_TO.x, size.height * AVENUE_TO.y),
        strokeWidth = size.width * ROAD_MAJOR,
    )
}

private fun DrawScope.drawRail(ink: Color) {
    val dash = PathEffect.dashPathEffect(floatArrayOf(size.width * RAIL_DASH, size.width * RAIL_GAP))
    drawLine(
        ink.copy(alpha = ink.alpha * RAIL_INK),
        Offset(size.width * RAIL_FROM.x, size.height * RAIL_FROM.y),
        Offset(size.width * RAIL_TO.x, size.height * RAIL_TO.y),
        strokeWidth = 2f,
        pathEffect = dash,
    )
}

private fun DrawScope.drawCorridor(tint: Color, alpha: Float) {
    val path = Path().apply {
        moveTo(size.width * ROUTE_START.x, size.height * ROUTE_START.y)
        ROUTE_POINTS.forEach { p -> lineTo(size.width * p.x, size.height * p.y) }
    }
    drawPath(path, tint.copy(alpha = CORRIDOR_FILL * alpha), style = Stroke(width = size.width * CORRIDOR_WIDTH))
    drawPath(path, tint.copy(alpha = alpha), style = Stroke(width = 2f))
    val dash = PathEffect.dashPathEffect(floatArrayOf(size.width * ROUTE_DASH, size.width * ROUTE_GAP))
    drawPath(path, tint.copy(alpha = ROUTE_EDGE * alpha), style = Stroke(width = 1f, pathEffect = dash))
}

private fun DrawScope.drawRings(tint: Color, alpha: Float) {
    val centre = Offset(size.width * TARGET.x, size.height * TARGET.y)
    drawCircle(tint.copy(alpha = RING_OUTER * alpha), size.minDimension * RING_OUTER_RADIUS, centre, style = Stroke(width = 1f))
    drawCircle(tint.copy(alpha = RING_INNER * alpha), size.minDimension * RING_INNER_RADIUS, centre, style = Stroke(width = 1f))
}

private fun DrawScope.drawCandidates(tint: Color, alpha: Float, count: Int) {
    CANDIDATES.take(count).forEach { p ->
        val side = size.minDimension * CANDIDATE_SIDE
        drawRect(
            tint.copy(alpha = CANDIDATE_INK * alpha),
            topLeft = Offset(size.width * p.x - side / 2f, size.height * p.y - side / 2f),
            size = Size(side, side),
            style = Stroke(width = 2f),
        )
    }
}

private fun DrawScope.drawTarget(tint: Color, alpha: Float) {
    val centre = Offset(size.width * TARGET.x, size.height * TARGET.y)
    val arm = size.minDimension * TARGET_ARM
    val w = 2f
    bracketLines(tint.copy(alpha = alpha), centre, arm, w)
    drawCircle(tint.copy(alpha = TARGET_DOT * alpha), w * 1.6f, centre)
}

private fun DrawScope.bracketLines(ink: Color, centre: Offset, arm: Float, w: Float) {
    drawLine(ink, Offset(centre.x - arm, centre.y - arm), Offset(centre.x - arm + arm / 2f, centre.y - arm), strokeWidth = w)
    drawLine(ink, Offset(centre.x - arm, centre.y - arm), Offset(centre.x - arm, centre.y - arm + arm / 2f), strokeWidth = w)
    drawLine(ink, Offset(centre.x + arm, centre.y - arm), Offset(centre.x + arm, centre.y - arm + arm / 2f), strokeWidth = w)
    drawLine(ink, Offset(centre.x + arm, centre.y - arm), Offset(centre.x + arm - arm / 2f, centre.y - arm), strokeWidth = w)
    drawLine(ink, Offset(centre.x - arm, centre.y + arm), Offset(centre.x - arm + arm / 2f, centre.y + arm), strokeWidth = w)
    drawLine(ink, Offset(centre.x - arm, centre.y + arm), Offset(centre.x - arm, centre.y + arm - arm / 2f), strokeWidth = w)
    drawLine(ink, Offset(centre.x + arm, centre.y + arm), Offset(centre.x + arm - arm / 2f, centre.y + arm), strokeWidth = w)
    drawLine(ink, Offset(centre.x + arm, centre.y + arm), Offset(centre.x + arm, centre.y + arm - arm / 2f), strokeWidth = w)
}

private fun DrawScope.drawNorth(ink: Color, alpha: Float) {
    val x = size.width - NORTH_INSET * size.width
    drawLine(ink.copy(alpha = alpha), Offset(x, size.height * NORTH_TOP), Offset(x, size.height * NORTH_BOTTOM), strokeWidth = 1f)
    drawLine(ink.copy(alpha = alpha), Offset(x, size.height * NORTH_TOP), Offset(x - 4f, size.height * NORTH_TOP + 6f), strokeWidth = 1f)
    drawLine(ink.copy(alpha = alpha), Offset(x, size.height * NORTH_TOP), Offset(x + 4f, size.height * NORTH_TOP + 6f), strokeWidth = 1f)
}

private fun DrawScope.drawLabels(ink: Color, alpha: Float) {
    val paint = android.graphics.Paint().apply {
        isAntiAlias = true
        color = ink.copy(alpha = LABEL_INK * alpha).toArgb()
        textSize = size.minDimension * LABEL_SIZE
        letterSpacing = LABEL_TRACKING
        typeface = android.graphics.Typeface.MONOSPACE
    }
    LABELS.forEach { label ->
        drawContext.canvas.nativeCanvas.drawText(label.text, size.width * label.x, size.height * label.y, paint)
    }
    val scale = android.graphics.Paint().apply {
        isAntiAlias = true
        color = ink.copy(alpha = LABEL_INK * alpha).toArgb()
        textSize = size.minDimension * SCALE_SIZE
        typeface = android.graphics.Typeface.MONOSPACE
    }
    drawLine(ink.copy(alpha = alpha), Offset(size.width * SCALE_X, size.height * SCALE_Y), Offset(size.width * (SCALE_X + SCALE_W), size.height * SCALE_Y), strokeWidth = 2f)
    drawContext.canvas.nativeCanvas.drawText("200 m", size.width * SCALE_X, size.height * (SCALE_Y - SCALE_TEXT), scale)
}

private data class Point(val x: Float, val y: Float)
private data class Label(val text: String, val x: Float, val y: Float)

private val COL_X = floatArrayOf(0.04f, 0.22f, 0.48f, 0.72f, 0.96f)
private val ROW_Y = floatArrayOf(0.06f, 0.3f, 0.56f, 0.82f, 0.98f)
private val BLOCKS = arrayOf(
    intArrayOf(1, 1, 0, 1),
    intArrayOf(1, 0, 1, 1),
    intArrayOf(1, 1, 1, 0),
    intArrayOf(1, 1, 1, 1),
)
private val AVENUE_FROM = Point(0.02f, 0.98f)
private val AVENUE_TO = Point(0.62f, 0.02f)
private val RAIL_FROM = Point(0.0f, 0.66f)
private val RAIL_TO = Point(1.0f, 0.44f)
private val TARGET = Point(0.66f, 0.36f)
private val ROUTE_START = Point(0.1f, 0.92f)
private val ROUTE_POINTS = listOf(Point(0.26f, 0.68f), Point(0.44f, 0.62f), Point(0.56f, 0.44f), TARGET)
private val CANDIDATES = listOf(Point(0.22f, 0.24f), Point(0.42f, 0.8f), Point(0.84f, 0.64f), Point(0.78f, 0.2f))
private val LABELS = listOf(
    Label("KADIKÖY", 0.05f, 0.19f),
    Label("MODA", 0.5f, 0.75f),
    Label("HASANPAŞA", 0.74f, 0.95f),
)

private const val BLOCK_GAP = 0.012f
private const val ROAD_MAJOR = 0.0022f
private const val ROAD_MINOR = 0.0014f
private const val ROAD_INK = 0.75f
private const val MAIN_ROAD_INDEX = 2
private const val MAIN_ROW_INDEX = 2
private const val WATER_TOP = 0.7f
private const val WATER_MID = 0.26f
private const val WATER_STROKE = 0.0020f
private const val WATER_EDGE = 0.7f
private const val WATER_HATCH = 0.05f
private const val HATCH_ALPHA = 0.4f
private const val RAIL_DASH = 0.022f
private const val RAIL_GAP = 0.014f
private const val RAIL_INK = 0.9f
private const val CORRIDOR_FILL = 0.16f
private const val CORRIDOR_WIDTH = 0.06f
private const val ROUTE_DASH = 0.03f
private const val ROUTE_GAP = 0.016f
private const val ROUTE_EDGE = 0.7f
private const val RING_OUTER = 0.5f
private const val RING_INNER = 0.8f
private const val RING_OUTER_RADIUS = 0.20f
private const val RING_INNER_RADIUS = 0.06f
private const val CANDIDATE_SIDE = 0.028f
private const val CANDIDATE_INK = 0.9f
private const val TARGET_ARM = 0.035f
private const val TARGET_DOT = 1f
private const val NORTH_INSET = 0.06f
private const val NORTH_TOP = 0.1f
private const val NORTH_BOTTOM = 0.17f
private const val LABEL_INK = 0.9f
private const val LABEL_SIZE = 0.032f
private const val LABEL_TRACKING = 0.12f
private const val SCALE_X = 0.06f
private const val SCALE_Y = 0.92f
private const val SCALE_W = 0.1f
private const val SCALE_SIZE = 0.026f
private const val SCALE_TEXT = 0.07f
private const val DISABLED_MAP_ALPHA = 0.45f

@Preview(name = "map-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MapWire() = MapPreview(Theme.Wire)

@Preview(name = "map-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MapAtlas() = MapPreview(Theme.Atlas)

@Preview(name = "map-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MapContrast() = MapPreview(Theme.HighContrast)

@Preview(name = "map-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MapDim() = MapPreview(Theme.Dim)

@Preview(name = "map-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MapMiami() = MapPreview(Theme.Miami)

@Preview(name = "map-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MapMono() = MapPreview(Theme.Mono)

@Composable
private fun MapPreview(theme: Theme) {
    PreviewFrame(theme) {
        val tokens = LocalCalistirTokens.current
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(tokens.metrics.space8),
        ) {
            ControlState.entries.forEach { state ->
                MapField(Modifier.fillMaxWidth().weight(1f), state = state)
            }
        }
    }
}
