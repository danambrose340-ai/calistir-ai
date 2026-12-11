package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview

/** Outlined action for the second decision on a screen. */
@Composable
fun SecondaryAction(
    label: String,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    onClick: (() -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .sizeIn(minHeight = tokens.metrics.space48)
            .controlFrame(tokens, state, onClick, tone = SurfaceTone.SURFACE)
            .padding(horizontal = tokens.metrics.gutter),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label.uppercase(),
            style = TextStyle(
                fontFamily = tokens.fontDisplay,
                fontSize = tokens.metrics.type.meta.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.12f.em(),
            ),
            color = tokens.colors.action,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(name = "secondary-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SecondaryWire() = SecondaryPreview(Theme.Wire)

@Preview(name = "secondary-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SecondaryAtlas() = SecondaryPreview(Theme.Atlas)

@Preview(name = "secondary-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SecondaryContrast() = SecondaryPreview(Theme.HighContrast)

@Preview(name = "secondary-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SecondaryDim() = SecondaryPreview(Theme.Dim)

@Preview(name = "secondary-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SecondaryMiami() = SecondaryPreview(Theme.Miami)

@Preview(name = "secondary-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SecondaryMono() = SecondaryPreview(Theme.Mono)

@Composable
private fun SecondaryPreview(theme: Theme) {
    ComponentPreview(theme) { state -> SecondaryAction("COUNTER", state = state) }
}
