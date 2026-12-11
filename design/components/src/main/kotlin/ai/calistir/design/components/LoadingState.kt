package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import ai.calistir.design.themes.LocalReduceMotion
import ai.calistir.design.tokens.CalistirTokens
import ai.design.components.R
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import kotlin.time.Duration.Companion.milliseconds

private val SKELETON_WIDTHS = listOf(1f, 0.72f, 0.48f)

/**
 * Second state: indeterminate activity, mechanical steps only. The skeleton
 * path draws the shape of the waiting content instead of the travel line.
 */
@Composable
fun LoadingState(
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    skeleton: Boolean = false,
) {
    val tokens = LocalCalistirTokens.current
    val reduce = LocalReduceMotion.current
    var phase by remember { mutableFloatStateOf(0.5f) }
    LaunchedEffect(reduce) {
        if (reduce) {
            phase = 0.5f
            return@LaunchedEffect
        }
        while (true) {
            kotlinx.coroutines.delay(tokens.metrics.motion.transition.milliseconds)
            phase = (phase + SKELETON_STEP) % 1f
        }
    }
    if (skeleton) {
        Column(
            modifier = modifier.fillMaxSize().padding(tokens.metrics.gutter),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space12, Alignment.CenterVertically),
            horizontalAlignment = Alignment.Start,
        ) {
            SKELETON_WIDTHS.forEach { fraction -> SkeletonRow(tokens, fraction, phase, state) }
        }
    } else {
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
                Canvas(Modifier.fillMaxWidth().height(tokens.metrics.rule)) {
                    val band = tokens.metrics.space48.toPx()
                    val x = (size.width + band) * phase - band
                    val y = size.height / 2f
                    drawLine(
                        tokens.colors.textMuted,
                        Offset(0f, y),
                        Offset(size.width, y),
                        strokeWidth = tokens.metrics.hairline.toPx(),
                    )
                    drawLine(
                        tokens.colors.action,
                        Offset(x.coerceAtLeast(0f), y),
                        Offset((x + band).coerceAtMost(size.width), y),
                        strokeWidth = tokens.metrics.hairline.toPx(),
                    )
                }
                MicroLabel(stringResource(R.string.state_loading_title), state = state)
            }
        }
    }
}

@Composable
private fun SkeletonRow(
    tokens: CalistirTokens,
    widthFraction: Float,
    phase: Float,
    state: ControlState,
) {
    val edge = if (state.isEnabled()) tokens.colors.bracket else tokens.colors.textMuted
    Box(
        modifier = Modifier
            .fillMaxWidth(widthFraction)
            .height(tokens.metrics.space48)
            .background(tokens.colors.surface)
            .border(tokens.metrics.hairline, edge, RoundedCornerShape(tokens.metrics.radius))
            .testTag(SKELETON_ROW_TAG),
    ) {
        Canvas(Modifier.fillMaxSize().padding(tokens.metrics.hairline)) {
            val band = tokens.metrics.space48.toPx()
            val start = ((size.width + band) * phase - band).coerceIn(0f, size.width)
            val end = (start + band).coerceAtMost(size.width)
            drawRect(
                color = tokens.colors.action.copy(alpha = SKELETON_TINT),
                topLeft = Offset(start, 0f),
                size = Size(end - start, size.height),
            )
        }
    }
}

internal const val SKELETON_ROW_TAG = "loading-skeleton-row"
internal const val SKELETON_TINT = 0.18f
internal const val SKELETON_STEP = 0.1f

@Preview(name = "loading-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun LoadingWire() = LoadingPreview(Theme.Wire)

@Preview(name = "loading-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun LoadingAtlas() = LoadingPreview(Theme.Atlas)

@Preview(name = "loading-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun LoadingContrast() = LoadingPreview(Theme.HighContrast)

@Preview(name = "loading-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun LoadingDim() = LoadingPreview(Theme.Dim)

@Preview(name = "loading-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun LoadingMiami() = LoadingPreview(Theme.Miami)

@Preview(name = "loading-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun LoadingMono() = LoadingPreview(Theme.Mono)

@Composable
private fun LoadingPreview(theme: Theme) {
    ComponentPreview(theme) { state -> LoadingState(state = state, skeleton = true) }
}
