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

/** Permission wall with the reason stated before the request. */
@Composable
fun PermissionState(
    title: String,
    reason: String,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    request: (() -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    Column(
        modifier = modifier.fillMaxWidth().padding(tokens.metrics.gutter),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(tokens.metrics.grid.dp),
    ) {
        MicroLabel(title, state = state)
        BodyText(reason, state = state)
        PrimaryAction("ALLOW", state = state, onClick = request)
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
        PermissionState("NOTIFICATIONS", "Arrival reminders need them.", state = state)
    }
}
