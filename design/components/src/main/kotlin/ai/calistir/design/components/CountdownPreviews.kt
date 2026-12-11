package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

private const val W = 320
private const val H = 640

@Preview(name = "wire-countdown", widthDp = W, heightDp = H)
@Composable
fun CountdownWire() = CountdownPreview(Theme.Wire)

@Preview(name = "atlas-countdown", widthDp = W, heightDp = H)
@Composable
fun CountdownAtlas() = CountdownPreview(Theme.Atlas)

@Preview(name = "contrast-countdown", widthDp = W, heightDp = H)
@Composable
fun CountdownContrast() = CountdownPreview(Theme.HighContrast)

@Preview(name = "dim-countdown", widthDp = W, heightDp = H)
@Composable
fun CountdownDim() = CountdownPreview(Theme.Dim)

@Preview(name = "miami-countdown", widthDp = W, heightDp = H)
@Composable
fun CountdownMiami() = CountdownPreview(Theme.Miami)

@Preview(name = "mono-countdown", widthDp = W, heightDp = H)
@Composable
fun CountdownMono() = CountdownPreview(Theme.Mono)

@Composable
private fun CountdownPreview(theme: Theme) {
    PreviewFrame(theme) {
        val tokens = LocalCalistirTokens.current
        SegmentedCountdown(
            value = "14:59",
            modifier = Modifier.size(tokens.metrics.touchMin * 4, tokens.metrics.touchMin),
        )
    }
}
