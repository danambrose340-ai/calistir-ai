package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview

/**
 * Labelled horizontal slider. Range, label copy and commit behaviour belong to
 * the caller; drag reports fraction 0..1.
 */
@Composable
fun SliderRow(
    label: String,
    fraction: Float,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    valueText: String = "${(fraction * 100).toInt()}%",
    onFraction: ((Float) -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .controlFrame(tokens, state)
            .padding(horizontal = tokens.metrics.gutter),
        verticalArrangement = Arrangement.spacedBy(tokens.metrics.grid.dp),
    ) {
        BodyText(label, state = state)
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(tokens.metrics.touchMin / 2)
                .semantics { progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f) }
                .pointerInput(state) {
                    if (!state.isEnabled()) return@pointerInput
                    detectHorizontalDragGestures { change, _ ->
                        val local = change.position.x / size.width.toFloat()
                        onFraction?.invoke(local.coerceIn(0f, 1f))
                    }
                },
        ) {
            val y = size.height / 2f
            drawLine(tokens.colors.bracket, Offset(0f, y), Offset(size.width, y), strokeWidth = 2f)
            drawLine(tokens.colors.action, Offset(0f, y), Offset(size.width * fraction, y), strokeWidth = 2f)
            drawRect(
                color = tokens.colors.action,
                topLeft = Offset(size.width * fraction - size.height / 2f, 0f),
                size = androidx.compose.ui.geometry.Size(size.height, size.height),
            )
        }
        MicroLabel(valueText, state = state)
    }
}

@Preview(name = "slider-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SliderWire() = SliderPreview(Theme.Wire)

@Preview(name = "slider-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SliderAtlas() = SliderPreview(Theme.Atlas)

@Preview(name = "slider-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SliderContrast() = SliderPreview(Theme.HighContrast)

@Preview(name = "slider-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SliderDim() = SliderPreview(Theme.Dim)

@Preview(name = "slider-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SliderMiami() = SliderPreview(Theme.Miami)

@Preview(name = "slider-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SliderMono() = SliderPreview(Theme.Mono)

@Composable
private fun SliderPreview(theme: Theme) {
    ComponentPreview(theme) { state -> SliderRow("Detour cap", fraction = 0.6f, state = state) }
}
