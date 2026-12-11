package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview

/** The single filled action of a screen. One per screen, bottom third. */
@Composable
fun PrimaryAction(
    label: String,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    onClick: (() -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(tokens.metrics.space48)
            .hardShadow(color = tokens.colors.bracket)
            .controlFrame(tokens, state, onClick, tone = SurfaceTone.ACTION)
            .padding(horizontal = tokens.metrics.gutter),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label.uppercase(),
            style = TextStyle(
                fontFamily = tokens.fontDisplay,
                fontSize = tokens.metrics.type.meta.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.12f.em(),
            ),
            color = tokens.colors.bg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(name = "primary-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun PrimaryWire() = PrimaryPreview(Theme.Wire)

@Preview(name = "primary-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun PrimaryAtlas() = PrimaryPreview(Theme.Atlas)

@Preview(name = "primary-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun PrimaryContrast() = PrimaryPreview(Theme.HighContrast)

@Preview(name = "primary-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun PrimaryDim() = PrimaryPreview(Theme.Dim)

@Preview(name = "primary-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun PrimaryMiami() = PrimaryPreview(Theme.Miami)

@Preview(name = "primary-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun PrimaryMono() = PrimaryPreview(Theme.Mono)

@Composable
private fun PrimaryPreview(theme: Theme) {
    ComponentPreview(theme) { state -> PrimaryAction("ACKNOWLEDGE", state = state) }
}
