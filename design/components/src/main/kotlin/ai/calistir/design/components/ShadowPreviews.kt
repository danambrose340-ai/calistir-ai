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

@Preview(name = "wire-shadow", widthDp = W, heightDp = H)
@Composable
fun ShadowWire() = ShadowPreview(Theme.Wire)

@Preview(name = "atlas-shadow", widthDp = W, heightDp = H)
@Composable
fun ShadowAtlas() = ShadowPreview(Theme.Atlas)

@Preview(name = "contrast-shadow", widthDp = W, heightDp = H)
@Composable
fun ShadowHighContrast() = ShadowPreview(Theme.HighContrast)

@Preview(name = "dim-shadow", widthDp = W, heightDp = H)
@Composable
fun ShadowDim() = ShadowPreview(Theme.Dim)

@Preview(name = "miami-shadow", widthDp = W, heightDp = H)
@Composable
fun ShadowMiami() = ShadowPreview(Theme.Miami)

@Preview(name = "mono-shadow", widthDp = W, heightDp = H)
@Composable
fun ShadowMono() = ShadowPreview(Theme.Mono)

@Composable
private fun ShadowPreview(theme: Theme) {
    PreviewFrame(theme) {
        val tokens = LocalCalistirTokens.current
        Box(Modifier.size(tokens.metrics.touchMin * 4).background(tokens.colors.surface).hardShadow(color = tokens.colors.bracket))
    }
}
