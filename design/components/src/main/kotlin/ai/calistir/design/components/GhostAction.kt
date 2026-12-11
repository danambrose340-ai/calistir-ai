package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview

/** Borderless tertiary action. */
@Composable
fun GhostAction(
    label: String,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    onClick: (() -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    val ink = when (state) {
        ControlState.Press, ControlState.Focus -> tokens.colors.text
        ControlState.Disabled -> tokens.colors.textMuted
        ControlState.Idle -> tokens.colors.textDim
    }
    Box(
        modifier = modifier
            .controlFrame(tokens, state, onClick, tone = SurfaceTone.FLAT)
            .padding(horizontal = tokens.metrics.space8),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label.uppercase(),
            style = TextStyle(
                fontFamily = tokens.fontDisplay,
                fontSize = tokens.metrics.type.micro.sp,
                letterSpacing = 0.12f.em(),
            ),
            color = ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(name = "ghost-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun GhostWire() = GhostPreview(Theme.Wire)

@Preview(name = "ghost-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun GhostAtlas() = GhostPreview(Theme.Atlas)

@Preview(name = "ghost-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun GhostContrast() = GhostPreview(Theme.HighContrast)

@Preview(name = "ghost-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun GhostDim() = GhostPreview(Theme.Dim)

@Preview(name = "ghost-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun GhostMiami() = GhostPreview(Theme.Miami)

@Preview(name = "ghost-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun GhostMono() = GhostPreview(Theme.Mono)

@Composable
private fun GhostPreview(theme: Theme) {
    ComponentPreview(theme) { state -> GhostAction("SKIP", state = state) }
}
