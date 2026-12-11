package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview

/** Finding severity marker. */
enum class Severity { INFO, WARN, ALARM }

/** Bordered severity label. */
@Composable
fun SeverityTag(
    severity: Severity,
    label: String,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
) {
    val tokens = LocalCalistirTokens.current
    val ink = when (severity) {
        Severity.INFO -> tokens.colors.motion
        Severity.WARN -> tokens.colors.action
        Severity.ALARM -> tokens.colors.alarm
    }
    val marks = when (severity) {
        Severity.INFO -> tokens.colors.motion
        Severity.WARN -> tokens.colors.action
        Severity.ALARM -> tokens.colors.alarm
    }
    Text(
        text = label.uppercase(),
        modifier = modifier
            .sizeTarget(tokens)
            .cornerBrackets(marks)
            .padding(horizontal = tokens.metrics.gutter),
        style = TextStyle(
            fontFamily = tokens.fontDisplay,
            fontSize = tokens.metrics.type.micro.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.1f.em(),
        ),
        color = if (state.isEnabled()) ink else tokens.colors.textMuted,
    )
}

@Preview(name = "severity-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SeverityWire() = SeverityPreview(Theme.Wire)

@Preview(name = "severity-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SeverityAtlas() = SeverityPreview(Theme.Atlas)

@Preview(name = "severity-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SeverityContrast() = SeverityPreview(Theme.HighContrast)

@Preview(name = "severity-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SeverityDim() = SeverityPreview(Theme.Dim)

@Preview(name = "severity-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SeverityMiami() = SeverityPreview(Theme.Miami)

@Preview(name = "severity-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun SeverityMono() = SeverityPreview(Theme.Mono)

@Composable
private fun SeverityPreview(theme: Theme) {
    ComponentPreview(theme) { state -> SeverityTag(Severity.WARN, "drift", state = state) }
}
