package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview

/** Secondary metadata line. */
@Composable
fun MetaText(text: String, modifier: Modifier = Modifier, state: ControlState = ControlState.Idle) {
    val tokens = LocalCalistirTokens.current
    Text(
        text = text,
        modifier = modifier,
        style = TextStyle(
            fontFamily = tokens.fontBody,
            fontSize = tokens.metrics.type.meta.sp,
            lineHeight = (tokens.metrics.type.meta * tokens.metrics.leadingTight).sp,
        ),
        color = if (state.isEnabled()) tokens.colors.textDim else tokens.colors.textMuted,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

@Preview(name = "meta-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MetaWire() = MetaPreview(Theme.Wire)

@Preview(name = "meta-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MetaAtlas() = MetaPreview(Theme.Atlas)

@Preview(name = "meta-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MetaContrast() = MetaPreview(Theme.HighContrast)

@Preview(name = "meta-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MetaDim() = MetaPreview(Theme.Dim)

@Preview(name = "meta-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MetaMiami() = MetaPreview(Theme.Miami)

@Preview(name = "meta-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MetaMono() = MetaPreview(Theme.Mono)

@Composable
private fun MetaPreview(theme: Theme) {
    ComponentPreview(theme) { state -> MetaText("STATIONARY HOLD / 3 min", state = state) }
}
