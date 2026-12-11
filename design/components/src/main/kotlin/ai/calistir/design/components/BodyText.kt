package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview

/** Body copy. The only style that follows system dynamic type. */
@Composable
fun BodyText(text: String, modifier: Modifier = Modifier, state: ControlState = ControlState.Idle) {
    val tokens = LocalCalistirTokens.current
    Text(
        text = text,
        modifier = modifier,
        style = TextStyle(
            fontFamily = tokens.fontBody,
            fontSize = tokens.metrics.type.body.sp,
            lineHeight = (tokens.metrics.type.body * tokens.metrics.leadingBody).sp,
        ),
        color = if (state.isEnabled()) tokens.colors.text else tokens.colors.textMuted,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
    )
}

internal const val BODY_LINE = 1.5f

@Preview(name = "body-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BodyWire() = BodyPreview(Theme.Wire)

@Preview(name = "body-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BodyAtlas() = BodyPreview(Theme.Atlas)

@Preview(name = "body-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BodyContrast() = BodyPreview(Theme.HighContrast)

@Preview(name = "body-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BodyDim() = BodyPreview(Theme.Dim)

@Preview(name = "body-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BodyMiami() = BodyPreview(Theme.Miami)

@Preview(name = "body-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BodyMono() = BodyPreview(Theme.Mono)

@Composable
private fun BodyPreview(theme: Theme) {
    ComponentPreview(theme) { state ->
        BodyText("Two tenths at the floor, counters at 120.", state = state)
    }
}
