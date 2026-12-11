package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview

/** Counter bubble on the action ink. */
@Composable
fun Badge(
    count: Int,
    label: String,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
) {
    val tokens = LocalCalistirTokens.current
    Box(
        modifier = modifier
            .sizeIn(minWidth = tokens.metrics.space24, minHeight = tokens.metrics.space24)
            .background(if (state.isEnabled()) tokens.colors.action else tokens.colors.bracket)
            .semantics { contentDescription = "$label: $count" },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (count > BADGE_CAP) "$BADGE_CAP+" else count.toString(),
            style = TextStyle(
                fontFamily = tokens.fontDisplay,
                fontSize = tokens.metrics.type.micro.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = tokens.colors.bg,
            maxLines = 1,
            overflow = TextOverflow.Clip,
        )
    }
}

private const val BADGE_CAP = 99

@Preview(name = "badge-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BadgeWire() = BadgePreview(Theme.Wire)

@Preview(name = "badge-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BadgeAtlas() = BadgePreview(Theme.Atlas)

@Preview(name = "badge-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BadgeContrast() = BadgePreview(Theme.HighContrast)

@Preview(name = "badge-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BadgeDim() = BadgePreview(Theme.Dim)

@Preview(name = "badge-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BadgeMiami() = BadgePreview(Theme.Miami)

@Preview(name = "badge-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun BadgeMono() = BadgePreview(Theme.Mono)

@Composable
private fun BadgePreview(theme: Theme) {
    ComponentPreview(theme) { state -> Badge(count = 3, label = "New cards", state = state) }
}
