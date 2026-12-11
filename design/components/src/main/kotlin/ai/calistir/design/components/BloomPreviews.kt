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

@Preview(name = "wire-bloom", widthDp = W, heightDp = H)
@Composable
fun BloomWire() = BloomPreview(Theme.Wire)

@Preview(name = "atlas-bloom", widthDp = W, heightDp = H)
@Composable
fun BloomAtlas() = BloomPreview(Theme.Atlas)

@Preview(name = "contrast-bloom", widthDp = W, heightDp = H)
@Composable
fun BloomHighContrast() = BloomPreview(Theme.HighContrast)

@Preview(name = "dim-bloom", widthDp = W, heightDp = H)
@Composable
fun BloomDim() = BloomPreview(Theme.Dim)

@Preview(name = "miami-bloom", widthDp = W, heightDp = H)
@Composable
fun BloomMiami() = BloomPreview(Theme.Miami)

@Preview(name = "mono-bloom", widthDp = W, heightDp = H)
@Composable
fun BloomMono() = BloomPreview(Theme.Mono)

@Composable
private fun BloomPreview(theme: Theme) {
    PreviewFrame(theme) {
        val tokens = LocalCalistirTokens.current
        Box(Modifier.size(tokens.metrics.touchMin * 4).background(tokens.colors.surface).bloom(tokens.colors.bloom))
    }
}
