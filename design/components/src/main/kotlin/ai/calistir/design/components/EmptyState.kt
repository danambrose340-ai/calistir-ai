package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview

/** First of the four states: nothing to show yet, with a way forward. */
@Composable
fun EmptyState(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    action: @Composable (() -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    Column(
        modifier = modifier.fillMaxWidth().padding(tokens.metrics.gutter),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(tokens.metrics.grid.dp),
    ) {
        Text(
            text = EMPTY_MARK,
            style = TextStyle(
                fontFamily = tokens.fontDisplay,
                fontSize = tokens.metrics.type.display.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = tokens.colors.bracket,
        )
        MicroLabel(title, state = state)
        MetaText(body, state = state)
        Row(horizontalArrangement = Arrangement.Center) { action?.invoke() }
    }
}

private const val EMPTY_MARK = "--"

@Preview(name = "empty-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun EmptyWire() = EmptyPreview(Theme.Wire)

@Preview(name = "empty-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun EmptyAtlas() = EmptyPreview(Theme.Atlas)

@Preview(name = "empty-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun EmptyContrast() = EmptyPreview(Theme.HighContrast)

@Preview(name = "empty-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun EmptyDim() = EmptyPreview(Theme.Dim)

@Preview(name = "empty-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun EmptyMiami() = EmptyPreview(Theme.Miami)

@Preview(name = "empty-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun EmptyMono() = EmptyPreview(Theme.Mono)

@Composable
private fun EmptyPreview(theme: Theme) {
    ComponentPreview(theme) { state ->
        EmptyState("NO CARDS", "The deck is quiet.", state = state, action = { GhostAction("REFRESH") })
    }
}
