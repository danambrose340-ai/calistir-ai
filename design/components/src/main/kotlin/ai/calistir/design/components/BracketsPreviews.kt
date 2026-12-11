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

@Preview(name = "wire-bracket", widthDp = W, heightDp = H)
@Composable
fun BracketsWire() = BracketsPreview(Theme.Wire)

@Preview(name = "atlas-bracket", widthDp = W, heightDp = H)
@Composable
fun BracketsAtlas() = BracketsPreview(Theme.Atlas)

@Preview(name = "contrast-bracket", widthDp = W, heightDp = H)
@Composable
fun BracketsHighContrast() = BracketsPreview(Theme.HighContrast)

@Preview(name = "dim-bracket", widthDp = W, heightDp = H)
@Composable
fun BracketsDim() = BracketsPreview(Theme.Dim)

@Preview(name = "miami-bracket", widthDp = W, heightDp = H)
@Composable
fun BracketsMiami() = BracketsPreview(Theme.Miami)

@Preview(name = "mono-bracket", widthDp = W, heightDp = H)
@Composable
fun BracketsMono() = BracketsPreview(Theme.Mono)

@Composable
private fun BracketsPreview(theme: Theme) {
    PreviewFrame(theme) {
        val tokens = LocalCalistirTokens.current
        Box(Modifier.size(tokens.metrics.touchMin * 4).background(tokens.colors.surface).cornerBrackets(tokens.colors.bracket))
    }
}
