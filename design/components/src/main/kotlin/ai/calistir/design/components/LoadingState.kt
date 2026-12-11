package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import ai.design.components.R
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import kotlin.time.Duration.Companion.milliseconds

/** Second state: indeterminate activity, mechanical steps only. */
@Composable
fun LoadingState(modifier: Modifier = Modifier, state: ControlState = ControlState.Idle) {
    val tokens = LocalCalistirTokens.current
    val reduce = ai.calistir.design.themes.LocalReduceMotion.current
    var phase by remember { mutableFloatStateOf(0.5f) }
    LaunchedEffect(reduce) {
        if (reduce) return@LaunchedEffect
        while (true) {
            kotlinx.coroutines.delay(tokens.metrics.motion.transition.milliseconds)
            phase = (phase + 0.1f) % 1f
        }
    }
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
    ComponentPreview(theme) { state -> LoadingState(state = state) }
}
