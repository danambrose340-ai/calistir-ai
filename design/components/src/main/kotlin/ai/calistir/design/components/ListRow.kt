package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

/** Two-line tappable row with a trailing slot. */
@Composable
fun ListRow(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .controlFrame(tokens, state, onClick)
            .padding(horizontal = tokens.metrics.gutter),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.grid.dp / 2)) {
            BodyText(title, state = state)
            MetaText(subtitle, state = state)
        }
        trailing?.invoke()
    }
}

@Preview(name = "row-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ListRowWire() = ListRowPreview(Theme.Wire)

@Preview(name = "row-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ListRowAtlas() = ListRowPreview(Theme.Atlas)

@Preview(name = "row-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ListRowContrast() = ListRowPreview(Theme.HighContrast)

@Preview(name = "row-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ListRowDim() = ListRowPreview(Theme.Dim)

@Preview(name = "row-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ListRowMiami() = ListRowPreview(Theme.Miami)

@Preview(name = "row-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ListRowMono() = ListRowPreview(Theme.Mono)

@Composable
private fun ListRowPreview(theme: Theme) {
    ComponentPreview(theme) { state ->
        ListRow("Rob", "Tenth, two streets over", state = state, trailing = { NumeralText("120") })
    }
}
