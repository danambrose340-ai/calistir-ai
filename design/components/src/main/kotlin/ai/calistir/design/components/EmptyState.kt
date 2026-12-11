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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp

/** First of the four states: nothing to show yet, with a way forward. */
@Composable
fun EmptyState(
    title: String = stringResource(R.string.state_empty_title),
    body: String = stringResource(R.string.state_empty_body),
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    action: @Composable (() -> Unit)? = null,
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
            Text(
                text = stringResource(R.string.state_empty_mark),
                style = TextStyle(
                    fontFamily = tokens.fontDisplay,
                    fontSize = tokens.metrics.type.display.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = tokens.colors.bracket,
                maxLines = 1,
                overflow = TextOverflow.Clip,
            )
            MicroLabel(title, state = state)
            Text(
                text = body,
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
            action?.invoke()
        }
    }
}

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
        EmptyState(state = state, action = { GhostAction(stringResource(R.string.action_refresh)) })
    }
}
