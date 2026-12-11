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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview

/** Third state: the call failed and says why. Announced to TalkBack. */
@Composable
fun ErrorState(
    message: String,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    retry: (() -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(tokens.metrics.gutter)
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(tokens.metrics.grid.dp),
    ) {
        SeverityTag(Severity.ALARM, "ERROR", state = state)
        MetaText(message, state = state)
        Row(horizontalArrangement = Arrangement.Center) {
            if (retry != null) SecondaryAction("RETRY", state = state, onClick = retry)
        }
    }
}

@Preview(name = "error-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ErrorWire() = ErrorPreview(Theme.Wire)

@Preview(name = "error-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ErrorAtlas() = ErrorPreview(Theme.Atlas)

@Preview(name = "error-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ErrorContrast() = ErrorPreview(Theme.HighContrast)

@Preview(name = "error-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ErrorDim() = ErrorPreview(Theme.Dim)

@Preview(name = "error-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ErrorMiami() = ErrorPreview(Theme.Miami)

@Preview(name = "error-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ErrorMono() = ErrorPreview(Theme.Mono)

@Composable
private fun ErrorPreview(theme: Theme) {
    ComponentPreview(theme) { state -> ErrorState("Ledger write refused.", state = state, retry = {}) }
}
