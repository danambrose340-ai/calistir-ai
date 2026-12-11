package ai.calistir.app.boot

import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.NumeralText
import ai.calistir.design.themes.CalistirTheme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * 400 ms hard-cut boot: wordmark, one rule, then the app. Skipped entirely
 * under reduce-motion.
 */
@Composable
fun BootGate(
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    var booted by remember { mutableStateOf(reduceMotion) }
    LaunchedEffect(reduceMotion) {
        if (!reduceMotion) {
            delay(BOOT_MS)
            booted = true
        }
    }
    if (booted) {
        content()
    } else {
        BootSplash(modifier)
    }
}

@Composable
private fun BootSplash(modifier: Modifier = Modifier) {
    val tokens = LocalCalistirTokens.current
    val alpha by animateFloatAsState(1f, tween(durationMillis = 1), label = "boot")
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.colors.bg)
            .padding(tokens.metrics.gutter)
            .graphicsLayer { this.alpha = alpha },
        verticalArrangement = Arrangement.spacedBy(tokens.metrics.grid.dp),
    ) {
        NumeralText("CALISTIR", display = true)
        MicroLabel("AI")
        CalistirBars(tokens.colors.motion)
    }
}

@Composable
private fun CalistirBars(colour: androidx.compose.ui.graphics.Color) {
    androidx.compose.foundation.Canvas(
        Modifier
            .fillMaxSize()
            .padding(top = 4.dp),
    ) {
        drawRect(colour, size = androidx.compose.ui.geometry.Size(size.width * 0.4f, size.height * 0.01f))
    }
}

const val BOOT_MS = 400L
