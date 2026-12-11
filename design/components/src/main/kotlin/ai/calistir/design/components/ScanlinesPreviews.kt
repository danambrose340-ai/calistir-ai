package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

private const val W = 320
private const val H = 640

@Preview(name = "wire-scan", widthDp = W, heightDp = H)
@Composable
fun ScanlinesWire() = ScanlinesPreview(Theme.Wire)

@Preview(name = "atlas-scan", widthDp = W, heightDp = H)
@Composable
fun ScanlinesAtlas() = ScanlinesPreview(Theme.Atlas)

@Preview(name = "contrast-scan", widthDp = W, heightDp = H)
@Composable
fun ScanlinesHighContrast() = ScanlinesPreview(Theme.HighContrast)

@Preview(name = "dim-scan", widthDp = W, heightDp = H)
@Composable
fun ScanlinesDim() = ScanlinesPreview(Theme.Dim)

@Preview(name = "miami-scan", widthDp = W, heightDp = H)
@Composable
fun ScanlinesMiami() = ScanlinesPreview(Theme.Miami)

@Preview(name = "mono-scan", widthDp = W, heightDp = H)
@Composable
fun ScanlinesMono() = ScanlinesPreview(Theme.Mono)

@Composable
private fun ScanlinesPreview(theme: Theme) {
    PreviewFrame(theme) {
        val tokens = LocalCalistirTokens.current
        Box(Modifier.size(tokens.metrics.touchMin * 4).background(tokens.colors.surface).scanlines())
    }
}
