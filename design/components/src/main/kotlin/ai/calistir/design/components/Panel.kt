package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/** Plain content surface: token ground, 2 px radius, optional hard shadow. */
@Composable
fun Panel(
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    shadow: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val tokens = LocalCalistirTokens.current
    val radius = RoundedCornerShape(tokens.metrics.radius)
    val ground = if (state.isEnabled()) tokens.colors.surface else tokens.colors.surface.copy(alpha = DISABLED_ALPHA)
    val weight = if (state == ControlState.Focus) tokens.metrics.rule else tokens.metrics.hairline
    val ink = if (state == ControlState.Focus) tokens.colors.action else tokens.colors.bracket
    Box(
        modifier = modifier
            .clip(radius)
            .then(if (shadow) Modifier.hardShadow(color = tokens.colors.bracket) else Modifier)
            .background(ground)
            .border(weight, ink, radius)
            .padding(tokens.metrics.grid.dp),
        content = content,
    )
}

@Preview(name = "panel-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun PanelWire() = PanelPreview(Theme.Wire)

@Preview(name = "panel-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun PanelAtlas() = PanelPreview(Theme.Atlas)

@Preview(name = "panel-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun PanelContrast() = PanelPreview(Theme.HighContrast)

@Preview(name = "panel-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun PanelDim() = PanelPreview(Theme.Dim)

@Preview(name = "panel-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun PanelMiami() = PanelPreview(Theme.Miami)

@Preview(name = "panel-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun PanelMono() = PanelPreview(Theme.Mono)

@Composable
private fun PanelPreview(theme: Theme) {
    ComponentPreview(theme) { state ->
        Panel(state = state, shadow = true) { BodyText("PANEL") }
    }
}
