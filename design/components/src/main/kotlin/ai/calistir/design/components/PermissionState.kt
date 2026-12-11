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

/** Permission wall with the reason stated before the request. */
@Composable
fun PermissionState(
    title: String = stringResource(R.string.state_permission_title),
    reason: String = stringResource(R.string.state_permission_reason),
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    request: (() -> Unit)? = null,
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
            MicroLabel(title, state = state)
            Text(
                text = reason,
                style = TextStyle(
                    fontFamily = tokens.fontBody,
                    fontSize = tokens.metrics.type.body.sp,
                    lineHeight = (tokens.metrics.type.body * BODY_LINE).sp,
                ),
                color = if (state.isEnabled()) tokens.colors.text else tokens.colors.textMuted,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            PrimaryAction(stringResource(R.string.action_allow), modifier = Modifier.fillMaxWidth(), state = state, onClick = request)
        }
    }
}

@Preview(name = "permission-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun PermissionWire() = PermissionPreview(Theme.Wire)

@Preview(name = "permission-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun PermissionAtlas() = PermissionPreview(Theme.Atlas)

@Preview(name = "permission-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun PermissionContrast() = PermissionPreview(Theme.HighContrast)

@Preview(name = "permission-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun PermissionDim() = PermissionPreview(Theme.Dim)

@Preview(name = "permission-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun PermissionMiami() = PermissionPreview(Theme.Miami)

@Preview(name = "permission-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun PermissionMono() = PermissionPreview(Theme.Mono)

@Composable
private fun PermissionPreview(theme: Theme) {
    ComponentPreview(theme) { state ->
        PermissionState(state = state)
    }
}
