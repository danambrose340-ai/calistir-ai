package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

/** Bottom-third action row. Slots only; action order is caller-owned. */
@Composable
fun ActionBar(
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    content: @Composable RowScope.() -> Unit,
) {
    val tokens = LocalCalistirTokens.current
    Row(
        modifier = modifier.height(tokens.metrics.space48),
        horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Preview(name = "bar-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BarWire() = BarPreview(Theme.Wire)

@Preview(name = "bar-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BarAtlas() = BarPreview(Theme.Atlas)

@Preview(name = "bar-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BarContrast() = BarPreview(Theme.HighContrast)

@Preview(name = "bar-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BarDim() = BarPreview(Theme.Dim)

@Preview(name = "bar-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BarMiami() = BarPreview(Theme.Miami)

@Preview(name = "bar-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BarMono() = BarPreview(Theme.Mono)

@Composable
private fun BarPreview(theme: Theme) {
    ComponentPreview(theme) { state ->
        ActionBar {
            GhostAction("SKIP", state = state)
            SecondaryAction("HOLD", state = state, modifier = Modifier.weight(1f))
        }
    }
}
