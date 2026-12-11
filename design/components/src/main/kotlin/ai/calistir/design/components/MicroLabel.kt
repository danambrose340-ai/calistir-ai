package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp

/** UPPERCASE micro label with wide tracking. */
@Composable
fun MicroLabel(text: String, modifier: Modifier = Modifier, state: ControlState = ControlState.Idle) {
    val tokens = LocalCalistirTokens.current
    Text(
        text = text.uppercase(),
        modifier = modifier,
        style = TextStyle(
            fontFamily = tokens.fontDisplay,
            fontSize = tokens.metrics.type.micro.sp,
            letterSpacing = tokens.metrics.trackingMicro.em(),
            fontWeight = FontWeight.Medium,
        ),
        color = if (state.isEnabled()) tokens.colors.textDim else tokens.colors.textMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Preview(name = "micro-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MicroWire() = MicroPreview(Theme.Wire)

@Preview(name = "micro-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MicroAtlas() = MicroPreview(Theme.Atlas)

@Preview(name = "micro-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MicroContrast() = MicroPreview(Theme.HighContrast)

@Preview(name = "micro-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MicroDim() = MicroPreview(Theme.Dim)

@Preview(name = "micro-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MicroMiami() = MicroPreview(Theme.Miami)

@Preview(name = "micro-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MicroMono() = MicroPreview(Theme.Mono)

@Composable
private fun MicroPreview(theme: Theme) {
    ComponentPreview(theme) { state -> MicroLabel("STOCK / UNIT", state = state) }
}
