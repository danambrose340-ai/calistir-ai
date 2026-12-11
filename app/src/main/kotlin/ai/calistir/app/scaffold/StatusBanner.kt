package ai.calistir.app.scaffold

import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.dp
import ai.calistir.design.components.Severity
import ai.calistir.design.components.SeverityTag
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/** Global status line: offline, adapter down, relay queued. Empty hides. */
@Composable
fun StatusBanner(text: String, severity: Severity = Severity.WARN, modifier: Modifier = Modifier) {
    if (text.isBlank()) return
    val tokens = LocalCalistirTokens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(tokens.colors.surface)
            .padding(horizontal = tokens.metrics.gutter, vertical = tokens.metrics.grid.dp / 2),
        horizontalArrangement = Arrangement.spacedBy(tokens.metrics.grid.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SeverityTag(severity, severity.name)
        MicroLabel(text)
    }
}
