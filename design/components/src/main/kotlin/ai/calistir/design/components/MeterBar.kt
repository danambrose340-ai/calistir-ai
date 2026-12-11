package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/** One stock bucket in a [MeterBar]. */
enum class MeterTone { ON_HAND, RESERVED, FREE, ALARM }

/** Bucket sizes, in units. Order is display order. */
data class MeterSegment(val tone: MeterTone, val units: Int)

/**
 * Segmented stock strip: on-hand, reserved and free are one bar, so the split
 * is readable at a glance. Free is signal ink because it is the sellable
 * number; a negative free reads as alarm.
 */
@Composable
fun MeterBar(
    segments: List<MeterSegment>,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    description: String? = null,
) {
    val tokens = LocalCalistirTokens.current
    val total = segments.sumOf { it.units.coerceAtLeast(0) }.coerceAtLeast(1)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(tokens.metrics.space12)
            .semantics { contentDescription = description ?: "stock split" },
    ) {
        val gap = tokens.metrics.hairline.toPx()
        val usable = size.width - gap * (segments.size - 1).coerceAtLeast(0)
        var x = 0f
        segments.forEach { segment ->
            val width = usable * (segment.units.coerceAtLeast(0).toFloat() / total)
            if (width <= 0f) return@forEach
            drawRect(
                colour(tokens.colors, segment.tone, state),
                topLeft = Offset(x, 0f),
                size = Size(width, size.height),
            )
            x += width + gap
        }
        if (segments.all { it.units <= 0 }) {
            drawLine(tokens.colors.bracket, Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), strokeWidth = gap)
        }
    }
}

private fun colour(colors: ai.calistir.design.tokens.TokenColors, tone: MeterTone, state: ControlState): Color {
    if (!state.isEnabled()) return colors.textMuted
    return when (tone) {
        MeterTone.ON_HAND -> colors.textDim
        MeterTone.RESERVED -> colors.action
        MeterTone.FREE -> colors.motion
        MeterTone.ALARM -> colors.alarm
    }
}

@Preview(name = "meter-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MeterWire() = MeterPreview(Theme.Wire)

@Preview(name = "meter-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MeterAtlas() = MeterPreview(Theme.Atlas)

@Preview(name = "meter-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MeterContrast() = MeterPreview(Theme.HighContrast)

@Preview(name = "meter-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MeterDim() = MeterPreview(Theme.Dim)

@Preview(name = "meter-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MeterMiami() = MeterPreview(Theme.Miami)

@Preview(name = "meter-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun MeterMono() = MeterPreview(Theme.Mono)

@Composable
private fun MeterPreview(theme: Theme) {
    ComponentPreview(theme) { state ->
        val tokens = ai.calistir.design.themes.LocalCalistirTokens.current
        Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8)) {
            MeterBar(
                segments = listOf(MeterSegment(MeterTone.ON_HAND, 12), MeterSegment(MeterTone.RESERVED, 3), MeterSegment(MeterTone.FREE, 5)),
                state = state,
            )
            MeterBar(segments = listOf(MeterSegment(MeterTone.ALARM, 1), MeterSegment(MeterTone.FREE, 8)), state = state)
        }
    }
}
