package ai.calistir.app.boot

import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.NumeralText
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import kotlinx.coroutines.delay

/**
 * 400 ms hard-cut mark: wordmark, slash label and a hairline rule that snaps
 * left-to-right in eight steps. No fade. Skipped entirely under reduce-motion.
 */
@Composable
fun BootSplash(
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    var booted by remember(reduceMotion) { mutableStateOf(reduceMotion) }
    if (booted) {
        content()
        return
    }
    val tokens = LocalCalistirTokens.current
    var step by remember { mutableIntStateOf(0) }
    val stepMs = tokens.metrics.motion.boot / RULE_STEPS
    LaunchedEffect(reduceMotion) {
        repeat(RULE_STEPS) {
            delay(stepMs.toLong())
            step++
        }
        booted = true
    }
    BootMark(step = step, modifier = modifier)
}

/** The mark itself, centred on the ground. [step] is 0..[RULE_STEPS]. */
@Composable
private fun BootMark(step: Int, modifier: Modifier = Modifier) {
    val tokens = LocalCalistirTokens.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.colors.bg)
            .padding(tokens.metrics.gutter),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            tokens.metrics.space8,
            Alignment.CenterVertically,
        ),
    ) {
        NumeralText("CALISTIR", display = true)
        MicroLabel("AI")
        Rule(progress = step / RULE_STEPS.toFloat())
    }
}

@Composable
private fun Rule(progress: Float) {
    val tokens = LocalCalistirTokens.current
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(tokens.metrics.hairline),
    ) {
        drawRect(
            tokens.colors.motion,
            size = Size(size.width * progress, size.height),
        )
    }
}

/** Eight discrete steps over the 400 ms boot window. */
private const val RULE_STEPS = 8
