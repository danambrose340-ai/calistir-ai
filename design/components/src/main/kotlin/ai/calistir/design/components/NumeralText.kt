package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp

/**
 * Tabular-figure numeral run. The only sanctioned numeric text: tnum always,
 * mono always, size from the type scale.
 */
@Composable
fun NumeralText(
    value: String,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    display: Boolean = false,
    color: Color? = null,
    textAlign: androidx.compose.ui.text.style.TextAlign = androidx.compose.ui.text.style.TextAlign.Start,
) {
    val tokens = LocalCalistirTokens.current
    val size = if (display) tokens.metrics.type.display else tokens.metrics.type.meta
    val ink = color ?: if (state.isEnabled()) tokens.colors.text else tokens.colors.textMuted
    val weight = if (display) FontWeight.SemiBold else FontWeight.Medium
    val tracking = if (display) tokens.metrics.trackingDisplay else 0.02f
    Text(
        text = value,
        modifier = modifier,
        style = TextStyle(
            fontFamily = tokens.fontDisplay,
            fontSize = size.sp,
            lineHeight = size.sp,
            fontFeatureSettings = "tnum",
            fontWeight = weight,
            letterSpacing = tracking.em(),
        ),
        color = ink,
        textAlign = textAlign,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Preview(name = "num-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun NumeralWire() = NumeralPreview(Theme.Wire)

@Preview(name = "num-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun NumeralAtlas() = NumeralPreview(Theme.Atlas)

@Preview(name = "num-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun NumeralContrast() = NumeralPreview(Theme.HighContrast)

@Preview(name = "num-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun NumeralDim() = NumeralPreview(Theme.Dim)

@Preview(name = "num-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun NumeralMiami() = NumeralPreview(Theme.Miami)

@Preview(name = "num-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun NumeralMono() = NumeralPreview(Theme.Mono)

@Composable
private fun NumeralPreview(theme: Theme) {
    ComponentPreview(theme) { state -> NumeralText("1 204.50", state = state) }
}
