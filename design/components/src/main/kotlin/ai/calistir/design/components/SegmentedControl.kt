package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.selectableGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview

/** Row of mutually exclusive segments. Selection is caller-owned. */
@Composable
fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    onSelect: ((Int) -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    val radius = RoundedCornerShape(tokens.metrics.radius)
    Row(
        modifier = modifier
            .height(tokens.metrics.touchMin)
            .clip(radius)
            .border(tokens.metrics.rule, tokens.colors.bracket, radius)
            .semantics { selectableGroup() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = index == selectedIndex
            val fill = when {
                isSelected -> tokens.colors.action
                state == ControlState.Press -> tokens.colors.action.copy(alpha = PRESS_TINT)
                else -> androidx.compose.ui.graphics.Color.Transparent
            }
            val ink = when {
                !state.isEnabled() -> tokens.colors.textMuted
                isSelected -> tokens.colors.bg
                else -> tokens.colors.textDim
            }
            Box(
                modifier = Modifier
                    .height(tokens.metrics.touchMin)
                    .widthIn(min = tokens.metrics.touchMin)
                    .background(fill)
                    .semantics { selected = isSelected }
                    .clickableControl(state) { onSelect?.invoke(index) }
                    .padding(horizontal = tokens.metrics.space12),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = option.uppercase(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        fontFamily = tokens.fontDisplay,
                        fontSize = tokens.metrics.type.micro.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.10f.em(),
                    ),
                    color = ink,
                )
            }
            if (index < options.lastIndex) {
                Canvas(
                    modifier = Modifier
                        .width(tokens.metrics.hairline)
                        .height(tokens.metrics.touchMin),
                ) {
                    drawRect(tokens.colors.bracket.copy(alpha = DIVIDER_ALPHA))
                }
            }
        }
    }
}

@Preview(name = "segmented-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SegmentedWire() = SegmentedPreview(Theme.Wire)

@Preview(name = "segmented-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SegmentedAtlas() = SegmentedPreview(Theme.Atlas)

@Preview(name = "segmented-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SegmentedContrast() = SegmentedPreview(Theme.HighContrast)

@Preview(name = "segmented-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SegmentedDim() = SegmentedPreview(Theme.Dim)

@Preview(name = "segmented-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SegmentedMiami() = SegmentedPreview(Theme.Miami)

@Preview(name = "segmented-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SegmentedMono() = SegmentedPreview(Theme.Mono)

@Composable
private fun SegmentedPreview(theme: Theme) {
    ComponentPreview(theme) { state ->
        SegmentedControl(listOf("Tenth", "Half", "Ball"), selectedIndex = 1, state = state)
    }
}

private const val DIVIDER_ALPHA = 0.6f
