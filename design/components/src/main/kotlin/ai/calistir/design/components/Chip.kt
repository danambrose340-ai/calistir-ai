package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview

/** Compact selectable tag. */
@Composable
fun Chip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    onClick: (() -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    val ink = when {
        !state.isEnabled() -> tokens.colors.textMuted
        selected -> tokens.colors.bg
        else -> tokens.colors.textDim
    }
    Box(
        modifier = modifier
            .height(tokens.metrics.space32)
            .controlFrame(tokens, state, onClick)
            .then(if (selected) Modifier.background(tokens.colors.action) else Modifier)
            .semantics { this.selected = selected }
            .disabledDim(state)
            .padding(horizontal = tokens.metrics.space12),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label.uppercase(),
            style = TextStyle(
                fontFamily = tokens.fontDisplay,
                fontSize = tokens.metrics.type.micro.sp,
                letterSpacing = 0.12f.em(),
            ),
            color = ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(name = "chip-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ChipWire() = ChipPreview(Theme.Wire)

@Preview(name = "chip-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ChipAtlas() = ChipPreview(Theme.Atlas)

@Preview(name = "chip-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ChipContrast() = ChipPreview(Theme.HighContrast)

@Preview(name = "chip-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ChipDim() = ChipPreview(Theme.Dim)

@Preview(name = "chip-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ChipMiami() = ChipPreview(Theme.Miami)

@Preview(name = "chip-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ChipMono() = ChipPreview(Theme.Mono)

@Composable
private fun ChipPreview(theme: Theme) {
    ComponentPreview(theme) { state -> Chip("SOFT", selected = state == ControlState.Focus, state = state) }
}
