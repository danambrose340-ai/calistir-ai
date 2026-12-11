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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp

/** Third state: the call failed and says why. Announced to TalkBack. */
@Composable
fun ErrorState(
    message: String = stringResource(R.string.state_error_body),
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    retry: (() -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(tokens.metrics.gutter)
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        ) {
            SeverityTag(Severity.ALARM, stringResource(R.string.state_error_title), state = state)
            Text(
                text = message,
                style = TextStyle(
                    fontFamily = tokens.fontBody,
                    fontSize = tokens.metrics.type.meta.sp,
                    lineHeight = (tokens.metrics.type.meta * BODY_LINE).sp,
                ),
                color = if (state.isEnabled()) tokens.colors.textDim else tokens.colors.textMuted,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            if (retry != null) GhostAction(stringResource(R.string.action_retry), state = state, onClick = retry)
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
    ComponentPreview(theme) { state -> ErrorState(state = state, retry = {}) }
}
