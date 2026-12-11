package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview

/** Calculator-style readout: big numerals over a status caption slot. */
@Composable
fun DisplayValue(
    value: String,
    caption: String,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
) {
    val tokens = LocalCalistirTokens.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(tokens.metrics.radius))
            .background(tokens.colors.surface)
            .border(tokens.metrics.bracketWidth, tokens.colors.bracket, RoundedCornerShape(tokens.metrics.radius))
            .padding(horizontal = tokens.metrics.gutter, vertical = tokens.metrics.space12),
        verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
    ) {
        NumeralText(value, display = true, state = state, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.End)
        MicroLabel(caption, state = state)
    }
}

@Preview(name = "display-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun DisplayWire() = DisplayPreview(Theme.Wire)

@Preview(name = "display-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun DisplayAtlas() = DisplayPreview(Theme.Atlas)

@Preview(name = "display-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun DisplayContrast() = DisplayPreview(Theme.HighContrast)

@Preview(name = "display-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun DisplayDim() = DisplayPreview(Theme.Dim)

@Preview(name = "display-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun DisplayMiami() = DisplayPreview(Theme.Miami)

@Preview(name = "display-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun DisplayMono() = DisplayPreview(Theme.Mono)

@Composable
private fun DisplayPreview(theme: Theme) {
    ComponentPreview(theme) { state -> DisplayValue("42.00", "DEG", state = state) }
}
