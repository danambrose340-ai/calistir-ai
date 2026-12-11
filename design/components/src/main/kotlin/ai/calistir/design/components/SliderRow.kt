package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.sp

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
    val dim = if (state.isEnabled()) tokens.colors.action else tokens.colors.textMuted
    Column(
        modifier = modifier
            .fillMaxWidth()
            .controlFrame(tokens, state)
            .padding(horizontal = tokens.metrics.gutter),
        verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
    ) {
        Text(
            text = label,
            modifier = Modifier.fillMaxWidth(),
            style = TextStyle(
                fontFamily = tokens.fontBody,
                fontSize = tokens.metrics.type.body.sp,
                lineHeight = (tokens.metrics.type.body * BODY_LINE).sp,
            ),
            color = if (state.isEnabled()) tokens.colors.text else tokens.colors.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(tokens.metrics.space24)
                .semantics {
                    progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f)
                    setProgress { target ->
                        onFraction?.invoke(target.coerceIn(0f, 1f))
                        true
                    }
                }
                .pointerInput(state) {
                    if (!state.isEnabled()) return@pointerInput
                    detectTapGestures { offset ->
                        onFraction?.invoke((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
                    }
                }
                .pointerInput(state) {
                    if (!state.isEnabled()) return@pointerInput
                    detectHorizontalDragGestures { change, _ ->
                        val local = change.position.x / size.width.toFloat()
                        onFraction?.invoke(local.coerceIn(0f, 1f))
                    }
                },
        ) {
            val y = size.height / 2f
            val hair = tokens.metrics.hairline.toPx()
            val active = tokens.metrics.rule.toPx()
            val thumb = tokens.metrics.heavy.toPx()
            val x = (size.width * fraction).coerceIn(thumb / 2f, size.width - thumb / 2f)
            drawLine(tokens.colors.bracket, Offset(0f, y), Offset(size.width, y), strokeWidth = hair)
            drawLine(dim, Offset(0f, y), Offset(size.width * fraction, y), strokeWidth = active)
            drawLine(dim, Offset(x, 0f), Offset(x, size.height), strokeWidth = thumb)
        }
        Text(
            text = valueText,
            modifier = Modifier.fillMaxWidth(),
            style = TextStyle(
                fontFamily = tokens.fontDisplay,
                fontSize = tokens.metrics.type.micro.sp,
                letterSpacing = 0.14f.em(),
            ),
            color = if (state.isEnabled()) tokens.colors.textDim else tokens.colors.textMuted,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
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
