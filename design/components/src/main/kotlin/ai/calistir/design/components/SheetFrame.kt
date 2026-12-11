package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.tooling.preview.Preview

/** Bottom sheet frame: grab rule, title, body slot. */
@Composable
fun SheetFrame(
    title: String,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = LocalCalistirTokens.current
    val grabInk = if (state.isEnabled()) tokens.colors.bracket else tokens.colors.bracket.copy(alpha = DISABLED_ALPHA)
    Panel(modifier.fillMaxWidth(), state = state, shadow = true) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.grid.dp),
        ) {
            Canvas(
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(width = tokens.metrics.space32, height = tokens.metrics.rule),
            ) {
                drawLine(
                    grabInk,
                    Offset(0f, center.y),
                    Offset(size.width, center.y),
                    strokeWidth = size.height,
                )
            }
            MicroLabel(title, state = state)
            content()
        }
    }
}

@Preview(name = "sheet-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SheetWire() = SheetPreview(Theme.Wire)

@Preview(name = "sheet-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SheetAtlas() = SheetPreview(Theme.Atlas)

@Preview(name = "sheet-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SheetContrast() = SheetPreview(Theme.HighContrast)

@Preview(name = "sheet-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SheetDim() = SheetPreview(Theme.Dim)

@Preview(name = "sheet-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SheetMiami() = SheetPreview(Theme.Miami)

@Preview(name = "sheet-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SheetMono() = SheetPreview(Theme.Mono)

@Composable
private fun SheetPreview(theme: Theme) {
    ComponentPreview(theme) { state ->
        SheetFrame("LOG OUT", state = state) { MetaText("Unsaved replies stay queued.", state = state) }
    }
}
