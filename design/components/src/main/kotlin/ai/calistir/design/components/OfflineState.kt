package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import ai.design.components.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp

/** Fourth state: local data only until the relay returns. */
@Composable
fun OfflineState(
    detail: String = stringResource(R.string.state_offline_body),
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    retry: (() -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    Column(
        modifier = modifier.fillMaxSize().padding(tokens.metrics.gutter),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        ) {
            MicroLabel(stringResource(R.string.state_offline_title), state = state)
            Text(
                text = detail,
                style = TextStyle(
                    fontFamily = tokens.fontBody,
                    fontSize = tokens.metrics.type.meta.sp,
                    lineHeight = (tokens.metrics.type.meta * BODY_LINE).sp,
                ),
                color = if (state.isEnabled()) tokens.colors.textDim else tokens.colors.textMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            if (retry != null) GhostAction(stringResource(R.string.action_retry_sync), state = state, onClick = retry)
        }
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
    ComponentPreview(theme) { state -> OfflineState(state = state) }
}
