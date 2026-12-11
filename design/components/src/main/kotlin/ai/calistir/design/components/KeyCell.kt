package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview

/**
 * Calculator key. Shape is the component's; action and label belong to the
 * caller. Minimum target is enforced in controlFrame.
 */
@Composable
fun KeyCell(
    label: String,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    hint: String? = null,
    accent: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    Column(
        modifier = modifier
            .controlFrame(tokens, state, onClick)
            .semantics { contentDescription = hint ?: label },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        NumeralText(label, state = state, color = if (accent) tokens.colors.action else null)
        if (hint != null) MicroLabel(hint, state = state)
    }
}

@Preview(name = "key-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeyWire() = KeyPreview(Theme.Wire)

@Preview(name = "key-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeyAtlas() = KeyPreview(Theme.Atlas)

@Preview(name = "key-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeyContrast() = KeyPreview(Theme.HighContrast)

@Preview(name = "key-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeyDim() = KeyPreview(Theme.Dim)

@Preview(name = "key-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeyMiami() = KeyPreview(Theme.Miami)

@Preview(name = "key-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeyMono() = KeyPreview(Theme.Mono)

@Composable
private fun KeyPreview(theme: Theme) {
    ComponentPreview(theme) { state -> KeyCell("7", hint = "seven", accent = true, state = state) }
}
