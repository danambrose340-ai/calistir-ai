package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

/** Fourth state: local data only until the relay returns. */
@Composable
fun OfflineState(
    detail: String,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    retry: (() -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    Column(
        modifier = modifier.fillMaxWidth().padding(tokens.metrics.gutter),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(tokens.metrics.grid.dp),
    ) {
        MicroLabel("OFFLINE / LOCAL ONLY", state = state)
        MetaText(detail, state = state)
        if (retry != null) GhostAction("RETRY SYNC", state = state, onClick = retry)
    }
}

@Preview(name = "offline-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun OfflineWire() = OfflinePreview(Theme.Wire)

@Preview(name = "offline-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun OfflineAtlas() = OfflinePreview(Theme.Atlas)

@Preview(name = "offline-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun OfflineContrast() = OfflinePreview(Theme.HighContrast)

@Preview(name = "offline-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun OfflineDim() = OfflinePreview(Theme.Dim)

@Preview(name = "offline-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun OfflineMiami() = OfflinePreview(Theme.Miami)

@Preview(name = "offline-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun OfflineMono() = OfflinePreview(Theme.Mono)

@Composable
private fun OfflinePreview(theme: Theme) {
    ComponentPreview(theme) { state -> OfflineState("Last sync 14 min ago.", state = state) }
}
