package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.tooling.preview.Preview

/** Modal frame: title, body slot, action slot. Scrim stays with the host. */
@Composable
fun DialogFrame(
    title: String,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    actions: @Composable (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = LocalCalistirTokens.current
    Panel(modifier.fillMaxWidth(), state = state, shadow = true) {
        Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.grid.dp)) {
            MicroLabel(title, state = state)
            content()
            if (actions != null) {
                HairlineDivider(state)
                actions()
            }
        }
    }
}

/** SectionRule-style hairline in bracket ink, no label. */
@Composable
private fun HairlineDivider(state: ControlState) {
    val tokens = LocalCalistirTokens.current
    val ink = if (state.isEnabled()) tokens.colors.bracket else tokens.colors.bracket.copy(alpha = DISABLED_ALPHA)
    Canvas(Modifier.fillMaxWidth().height(tokens.metrics.hairline)) {
        drawLine(
            ink,
            Offset(0f, size.height / 2f),
            Offset(size.width, size.height / 2f),
            strokeWidth = tokens.metrics.hairline.toPx(),
        )
    }
}

@Preview(name = "dialog-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun DialogWire() = DialogPreview(Theme.Wire)

@Preview(name = "dialog-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun DialogAtlas() = DialogPreview(Theme.Atlas)

@Preview(name = "dialog-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun DialogContrast() = DialogPreview(Theme.HighContrast)

@Preview(name = "dialog-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun DialogDim() = DialogPreview(Theme.Dim)

@Preview(name = "dialog-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun DialogMiami() = DialogPreview(Theme.Miami)

@Preview(name = "dialog-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun DialogMono() = DialogPreview(Theme.Mono)

@Composable
private fun DialogPreview(theme: Theme) {
    ComponentPreview(theme) { state ->
        DialogFrame("BURN VOLUME", state = state, actions = { PrimaryAction("BURN", state = state) }) {
            BodyText("The real volume is destroyed. The decoy stays.", state = state)
        }
    }
}
