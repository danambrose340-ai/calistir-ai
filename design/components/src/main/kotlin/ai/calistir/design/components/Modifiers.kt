package ai.calistir.design.components

import ai.calistir.design.tokens.TokenMetricsDefaults
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp

/**
 * Hard offset shadow. The only sanctioned shadow: never Modifier.shadow.
 */
fun Modifier.hardShadow(
    x: Dp = TokenMetricsDefaults.Default.shadowFar.x,
    y: Dp = TokenMetricsDefaults.Default.shadowFar.y,
    color: Color,
): Modifier = drawBehind {
    drawRect(color = color, topLeft = Offset(x.toPx(), y.toPx()), size = size)
}

/**
 * CRT scanline overlay. One Canvas layer at 4%, off under reduce-motion.
 */
fun Modifier.scanlines(
    alpha: Float = TokenMetricsDefaults.Default.scanlineAlpha,
    step: Dp = TokenMetricsDefaults.Default.scanlineStep,
): Modifier = drawWithContent {
    drawContent()
    val stride = step.toPx()
    var y = 0f
    while (y < size.height) {
        drawLine(Color.Black.copy(alpha = alpha), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        y += stride
    }
}

/**
 * Four L-shaped corner brackets. Length and weight are theme tokens.
 */
fun Modifier.cornerBrackets(
    color: Color,
    len: Dp = TokenMetricsDefaults.Default.bracketLen,
    w: Dp = TokenMetricsDefaults.Default.bracketWidth,
): Modifier = drawWithContent {
    drawContent()
    val arm = len.toPx()
    val weight = w.toPx()
    bracket(color, Offset(0f, 0f), arm, weight, 1f, 1f)
    bracket(color, Offset(size.width, 0f), arm, weight, -1f, 1f)
    bracket(color, Offset(0f, size.height), arm, weight, 1f, -1f)
    bracket(color, Offset(size.width, size.height), arm, weight, -1f, -1f)
}

/** Bloom: a radial gradient behind content, capped at 12% over readable text. */
fun Modifier.bloom(
    color: Color,
    cap: Float = TokenMetricsDefaults.Default.bloomCap,
): Modifier = drawBehind {
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = cap), Color.Transparent),
            center = center,
            radius = size.maxDimension / 2f,
        ),
        size = size,
    )
}

private fun DrawScope.bracket(
    color: Color,
    corner: Offset,
    arm: Float,
    weight: Float,
    dx: Float,
    dy: Float,
) {
    drawLine(color, corner, Offset(corner.x + arm * dx, corner.y), strokeWidth = weight)
    drawLine(color, corner, Offset(corner.x, corner.y + arm * dy), strokeWidth = weight)
}
