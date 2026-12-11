package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/** Six rail placements. One variant per phase-5 screen chrome slot. */
enum class RailVariant { TOP, BOTTOM, LEFT, RIGHT, CORNER_TOP_LEFT, CORNER_BOTTOM_RIGHT }

/**
 * Hatched chrome rail. Decorative by default; the state only shifts its ink.
 */
@Composable
fun ChromeRail(
    variant: RailVariant,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    onClick: (() -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    val ink = when (state) {
        ControlState.Focus, ControlState.Press -> tokens.colors.action
        ControlState.Disabled -> tokens.colors.bracket.copy(alpha = DISABLED_ALPHA)
        ControlState.Idle -> tokens.colors.bracket
    }
    val min = tokens.metrics.touchMin
    Canvas(
        modifier = modifier
            .sizeIn(minWidth = min, minHeight = min)
            .controlFrame(tokens, state, onClick),
    ) {
        val stroke = tokens.metrics.rule.toPx()
        val dash = tokens.metrics.space8.toPx()
        val gap = tokens.metrics.space4.toPx()
        when (variant) {
            RailVariant.TOP, RailVariant.BOTTOM -> {
                val y = if (variant == RailVariant.TOP) 0f else size.height
                var x = 0f
                while (x < size.width) {
                    drawLine(ink, Offset(x, y), Offset(x + dash, y), strokeWidth = stroke)
                    x += dash + gap
                }
            }
            RailVariant.LEFT, RailVariant.RIGHT -> {
                val x = if (variant == RailVariant.LEFT) 0f else size.width
                var y = 0f
                while (y < size.height) {
                    drawLine(ink, Offset(x, y), Offset(x, y + dash), strokeWidth = stroke)
                    y += dash + gap
                }
            }
            RailVariant.CORNER_TOP_LEFT -> cornerHatch(ink, dash, stroke, 1f, 1f)
            RailVariant.CORNER_BOTTOM_RIGHT -> cornerHatch(ink, dash, stroke, -1f, -1f)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.cornerHatch(
    ink: Color,
    dash: Float,
    stroke: Float,
    dx: Float,
    dy: Float,
) {
    val originX = if (dx > 0) 0f else size.width
    val originY = if (dy > 0) 0f else size.height
    drawLine(ink, Offset(originX, originY), Offset(originX + dash * dx, originY), strokeWidth = stroke)
    drawLine(ink, Offset(originX, originY), Offset(originX, originY + dash * dy), strokeWidth = stroke)
}

@Preview(name = "rail-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ChromeRailWire() = ChromeRailPreview(Theme.Wire)

@Preview(name = "rail-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ChromeRailAtlas() = ChromeRailPreview(Theme.Atlas)

@Preview(name = "rail-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ChromeRailContrast() = ChromeRailPreview(Theme.HighContrast)

@Preview(name = "rail-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ChromeRailDim() = ChromeRailPreview(Theme.Dim)

@Preview(name = "rail-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ChromeRailMiami() = ChromeRailPreview(Theme.Miami)

@Preview(name = "rail-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ChromeRailMono() = ChromeRailPreview(Theme.Mono)

@Composable
private fun ChromeRailPreview(theme: Theme) {
    ComponentPreview(theme) { state ->
        val tokens = LocalCalistirTokens.current
        androidx.compose.foundation.layout.Box(Modifier.sizeIn(minWidth = tokens.metrics.touchMin * 2)) {
            ChromeRail(variant = RailVariant.TOP, state = state)
        }
    }
}
