package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/** Labelled section divider: micro label over a hard 1 px rule. */
@Composable
fun SectionRule(label: String, modifier: Modifier = Modifier, state: ControlState = ControlState.Idle) {
    val tokens = LocalCalistirTokens.current
    val ink = if (state.isEnabled()) tokens.colors.bracket else tokens.colors.bracket.copy(alpha = DISABLED_ALPHA)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
        MicroLabel(label, state = state)
        Canvas(Modifier.fillMaxWidth().height(tokens.metrics.hairline)) {
            drawLine(
                ink,
                Offset(0f, size.height / 2f),
                Offset(size.width, size.height / 2f),
                strokeWidth = tokens.metrics.hairline.toPx(),
            )
        }
    }
}

@Preview(name = "rule-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SectionRuleWire() = SectionRulePreview(Theme.Wire)

@Preview(name = "rule-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SectionRuleAtlas() = SectionRulePreview(Theme.Atlas)

@Preview(name = "rule-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SectionRuleContrast() = SectionRulePreview(Theme.HighContrast)

@Preview(name = "rule-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SectionRuleDim() = SectionRulePreview(Theme.Dim)

@Preview(name = "rule-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SectionRuleMiami() = SectionRulePreview(Theme.Miami)

@Preview(name = "rule-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SectionRuleMono() = SectionRulePreview(Theme.Mono)

@Composable
private fun SectionRulePreview(theme: Theme) {
    ComponentPreview(theme) { state -> SectionRule(label = "SECTION", state = state) }
}
