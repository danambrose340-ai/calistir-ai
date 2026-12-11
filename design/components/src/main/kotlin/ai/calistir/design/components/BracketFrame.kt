package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/** Bracketed content frame. Brackets come from tokens, inset stays inside. */
@Composable
fun BracketFrame(
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    content: @Composable BoxScope.() -> Unit,
) {
    val tokens = LocalCalistirTokens.current
    val ink = when (state) {
        ControlState.Focus, ControlState.Press -> tokens.colors.action
        ControlState.Disabled -> tokens.colors.textMuted.copy(alpha = DISABLED_ALPHA)
        ControlState.Idle -> tokens.colors.textMuted
    }
    Box(
        modifier = modifier
            .cornerBrackets(ink)
            .padding(tokens.metrics.space8),
        content = content,
    )
}

@Preview(name = "frame-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BracketFrameWire() = BracketFramePreview(Theme.Wire)

@Preview(name = "frame-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BracketFrameAtlas() = BracketFramePreview(Theme.Atlas)

@Preview(name = "frame-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BracketFrameContrast() = BracketFramePreview(Theme.HighContrast)

@Preview(name = "frame-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BracketFrameDim() = BracketFramePreview(Theme.Dim)

@Preview(name = "frame-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BracketFrameMiami() = BracketFramePreview(Theme.Miami)

@Preview(name = "frame-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BracketFrameMono() = BracketFramePreview(Theme.Mono)

@Composable
private fun BracketFramePreview(theme: Theme) {
    ComponentPreview(theme) { state ->
        BracketFrame(state = state) {
            NumeralText("12:04")
        }
    }
}
