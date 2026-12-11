package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.tooling.preview.Preview

/** Label plus a square token switch. */
@Composable
fun ToggleRow(
    label: String,
    checked: Boolean,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    onCheckedChange: ((Boolean) -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .controlFrame(tokens, state, onClick = { onCheckedChange?.invoke(!checked) }, role = Role.Switch)
            .semantics {
                toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
            }
            .padding(horizontal = tokens.metrics.gutter),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        BodyText(label, state = state)
        Canvas(Modifier.size(tokens.metrics.touchMin, tokens.metrics.touchMin / 2)) {
            val stroke = size.height * STROKE
            drawRect(
                color = tokens.colors.bracket,
                topLeft = Offset(stroke / 2f, stroke / 2f),
                size = Size(size.width - stroke, size.height - stroke),
                style = androidx.compose.ui.graphics.drawscope.Stroke(stroke),
            )
            if (checked) {
                drawRect(
                    color = tokens.colors.action,
                    topLeft = Offset(size.width / 2f + stroke, stroke),
                    size = Size(size.width / 2f - stroke * 1.5f, size.height - stroke * 2f),
                )
            }
        }
    }
}

private const val STROKE = 0.12f

@Preview(name = "toggle-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ToggleWire() = TogglePreview(Theme.Wire)

@Preview(name = "toggle-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ToggleAtlas() = TogglePreview(Theme.Atlas)

@Preview(name = "toggle-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ToggleContrast() = TogglePreview(Theme.HighContrast)

@Preview(name = "toggle-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ToggleDim() = TogglePreview(Theme.Dim)

@Preview(name = "toggle-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ToggleMiami() = TogglePreview(Theme.Miami)

@Preview(name = "toggle-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ToggleMono() = TogglePreview(Theme.Mono)

@Composable
private fun TogglePreview(theme: Theme) {
    ComponentPreview(theme) { state -> ToggleRow("Overlay alerts", checked = state == ControlState.Press, state = state) }
}
