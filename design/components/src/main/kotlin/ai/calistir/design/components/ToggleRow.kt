package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.sp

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
            .controlFrame(tokens, state, onClick = { onCheckedChange?.invoke(!checked) }, tone = SurfaceTone.SURFACE, role = Role.Switch)
            .semantics {
                toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
            }
            .padding(horizontal = tokens.metrics.gutter),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = TextStyle(
                fontFamily = tokens.fontBody,
                fontSize = tokens.metrics.type.body.sp,
                lineHeight = (tokens.metrics.type.body * BODY_LINE).sp,
            ),
            color = if (state.isEnabled()) tokens.colors.text else tokens.colors.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Canvas(Modifier.size(tokens.metrics.space48, tokens.metrics.space24)) {
            val stroke = tokens.metrics.hairline.toPx()
            val rail = if (state.isEnabled()) tokens.colors.bracket else tokens.colors.textMuted
            val fill = if (state.isEnabled()) tokens.colors.action else tokens.colors.textMuted
            drawRect(
                color = rail,
                topLeft = Offset(stroke / 2f, stroke / 2f),
                size = Size(size.width - stroke, size.height - stroke),
                style = androidx.compose.ui.graphics.drawscope.Stroke(stroke),
            )
            if (checked) {
                drawRect(
                    color = fill,
                    topLeft = Offset(size.width / 2f, 0f),
                    size = Size(size.width / 2f, size.height),
                )
            }
            val knob = size.height - stroke
            val knobX = if (checked) size.width - knob - stroke / 2f else stroke / 2f
            drawRect(
                color = if (checked) tokens.colors.bg else fill,
                topLeft = Offset(knobX, stroke / 2f),
                size = Size(knob, knob),
            )
        }
    }
}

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
