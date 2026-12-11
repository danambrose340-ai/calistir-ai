package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

/** Read-only key/value line for sheets and summaries. */
@Composable
fun KeyValueRow(
    key: String,
    value: String,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
) {
    val tokens = LocalCalistirTokens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = tokens.metrics.grid.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MetaText(key, state = state)
        NumeralText(value, state = state)
    }
}

@Preview(name = "kv-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeyValueWire() = KeyValuePreview(Theme.Wire)

@Preview(name = "kv-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeyValueAtlas() = KeyValuePreview(Theme.Atlas)

@Preview(name = "kv-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeyValueContrast() = KeyValuePreview(Theme.HighContrast)

@Preview(name = "kv-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeyValueDim() = KeyValuePreview(Theme.Dim)

@Preview(name = "kv-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeyValueMiami() = KeyValuePreview(Theme.Miami)

@Preview(name = "kv-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeyValueMono() = KeyValuePreview(Theme.Mono)

@Composable
private fun KeyValuePreview(theme: Theme) {
    ComponentPreview(theme) { state -> KeyValueRow(key = "UNITS", value = "18", state = state) }
}
