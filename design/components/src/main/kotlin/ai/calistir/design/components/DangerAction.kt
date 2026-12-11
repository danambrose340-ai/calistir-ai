package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview

/** Alarm-bordered destructive action. */
@Composable
fun DangerAction(
    label: String,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    onClick: (() -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    val radius = RoundedCornerShape(tokens.metrics.radius)
    Box(
        modifier = modifier
            .sizeTarget(tokens)
            .clip(radius)
            .border(tokens.metrics.bracketWidth, tokens.colors.alarm, radius)
            .disabledDim(state)
            .clickableControl(state, onClick)
            .padding(horizontal = tokens.metrics.gutter),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label.uppercase(),
            style = TextStyle(
                fontFamily = tokens.fontDisplay,
                fontSize = tokens.metrics.type.meta.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.12f.em(),
            ),
            color = tokens.colors.alarm,
        )
    }
}

@Preview(name = "danger-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun DangerWire() = DangerPreview(Theme.Wire)

@Preview(name = "danger-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun DangerAtlas() = DangerPreview(Theme.Atlas)

@Preview(name = "danger-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun DangerContrast() = DangerPreview(Theme.HighContrast)

@Preview(name = "danger-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun DangerDim() = DangerPreview(Theme.Dim)

@Preview(name = "danger-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun DangerMiami() = DangerPreview(Theme.Miami)

@Preview(name = "danger-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun DangerMono() = DangerPreview(Theme.Mono)

@Composable
private fun DangerPreview(theme: Theme) {
    ComponentPreview(theme) { state -> DangerAction("BURN", state = state) }
}
