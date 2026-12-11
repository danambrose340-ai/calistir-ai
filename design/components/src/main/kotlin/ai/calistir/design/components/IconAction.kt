package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp

/** Square glyph action. No Material icon set: the glyph is caller-supplied text. */
@Composable
fun IconAction(
    glyph: String,
    label: String,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    onClick: (() -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    Box(
        modifier = modifier
            .controlFrame(tokens, state, onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = glyph,
            style = TextStyle(fontFamily = tokens.fontDisplay, fontSize = tokens.metrics.type.body.sp),
            color = if (state.isEnabled()) tokens.colors.action else tokens.colors.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(name = "icon-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun IconWire() = IconPreview(Theme.Wire)

@Preview(name = "icon-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun IconAtlas() = IconPreview(Theme.Atlas)

@Preview(name = "icon-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun IconContrast() = IconPreview(Theme.HighContrast)

@Preview(name = "icon-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun IconDim() = IconPreview(Theme.Dim)

@Preview(name = "icon-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun IconMiami() = IconPreview(Theme.Miami)

@Preview(name = "icon-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun IconMono() = IconPreview(Theme.Mono)

@Composable
private fun IconPreview(theme: Theme) {
    ComponentPreview(theme) { state -> IconAction("×", "Clear", state = state) }
}
