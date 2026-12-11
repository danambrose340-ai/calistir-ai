package ai.calistir.design.components

import ai.calistir.design.themes.LocalCalistirTokens
import ai.calistir.design.themes.LocalFreezeMotion
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import ai.calistir.design.tokens.TokenMetricsDefaults
import kotlin.time.Duration.Companion.milliseconds

/** 7-segment masks for 0-9. Bit n is segment n. */
private val SEGMENT_MASKS = intArrayOf(
    0b0111111, 0b0000110, 0b1011011, 0b1001111, 0b1100110,
    0b1101101, 0b1111101, 0b0000111, 0b1111111, 0b1101111,
)

/** Segment start/end in cell-normalised coordinates. Order: a b c d e f g. */
private val SEGMENTS = arrayOf(
    floatArrayOf(0.2f, 0.08f, 0.8f, 0.08f),
    floatArrayOf(0.82f, 0.1f, 0.82f, 0.48f),
    floatArrayOf(0.82f, 0.52f, 0.82f, 0.9f),
    floatArrayOf(0.2f, 0.92f, 0.8f, 0.92f),
    floatArrayOf(0.18f, 0.52f, 0.18f, 0.9f),
    floatArrayOf(0.18f, 0.1f, 0.18f, 0.48f),
    floatArrayOf(0.2f, 0.5f, 0.8f, 0.5f),
)

private const val INACTIVE_ALPHA = 0.12f
private const val SEGMENT_THICKNESS = 0.16f
private const val COLON_WIDTH = 0.5f

/**
 * LED countdown readout. No easing: one redraw per second, segments switch.
 * Inactive segments stay visible at 12% so the digit cell keeps its shape.
 */
@Composable
fun SegmentedCountdown(
    value: String,
    modifier: Modifier = Modifier,
    description: String = value,
) {
    val tokens = LocalCalistirTokens.current
    val active = tokens.colors.alarm
    val inactive = active.copy(alpha = INACTIVE_ALPHA)
    var tick by remember { mutableIntStateOf(0) }

    val frozen = LocalFreezeMotion.current
    LaunchedEffect(tokens.metrics.motion.tick, frozen) {
        if (frozen) return@LaunchedEffect
        while (true) {
            kotlinx.coroutines.delay(tokens.metrics.motion.tick.milliseconds)
            tick++
        }
    }

    Canvas(
        modifier = modifier.semantics { contentDescription = description },
    ) {
        val cells = value.count { it.isDigit() || it == ':' }
        if (cells == 0) return@Canvas
        val cellWidth = size.width / cells
        val cellHeight = size.height
        val thickness = cellHeight * SEGMENT_THICKNESS
        var index = 0
        value.forEach { char ->
            val left = index * cellWidth
            if (char == ':') {
                val x = left + cellWidth * COLON_WIDTH
                drawCircle(if (tick >= 0) active else inactive, thickness * 0.5f, Offset(x, cellHeight * 0.35f))
                drawCircle(active, thickness * 0.5f, Offset(x, cellHeight * 0.65f))
            } else {
                val digit = char.digitToIntOrNull() ?: 0
                val mask = SEGMENT_MASKS[digit]
                SEGMENTS.forEachIndexed { segment, coords ->
                    val lit = mask and (1 shl segment) != 0
                    drawLine(
                        color = if (lit) active else inactive,
                        start = Offset(left + coords[0] * cellWidth, coords[1] * cellHeight),
                        end = Offset(left + coords[2] * cellWidth, coords[3] * cellHeight),
                        strokeWidth = thickness,
                        cap = StrokeCap.Butt,
                    )
                }
            }
            index++
        }
    }
}

/** Exposed for tests: which segments a digit lights. */
fun litSegments(digit: Int): Int = SEGMENT_MASKS[digit.coerceIn(0, 9)]

/** Preview-only: dp literal lives here, not at call sites. */
internal val countdownHeight = TokenMetricsDefaults.Default.touchMin
