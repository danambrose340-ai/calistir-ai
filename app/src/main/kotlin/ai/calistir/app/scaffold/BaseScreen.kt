package ai.calistir.app.scaffold

import ai.calistir.design.components.IconAction
import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.Panel
import ai.calistir.design.components.ScanlineLayer
import ai.calistir.design.components.Severity
import ai.calistir.design.components.SeverityTag
import ai.calistir.design.components.controlFrame
import ai.calistir.design.components.cornerBrackets
import ai.calistir.design.components.dp
import ai.calistir.design.themes.LocalCalistirTokens
import ai.calistir.design.themes.LocalReduceMotion
import ai.calistir.design.themes.LocalThemeSpec
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * The base scaffold: insets, gutter, header chrome, optional rail, brackets
 * and scanlines, one action slot in the bottom third. Every route renders
 * through this. Content owns its scrolling; the scaffold never nests one.
 */
@Composable
fun BaseScreen(
    title: String,
    modifier: Modifier = Modifier,
    rail: Boolean = true,
    status: String? = null,
    statusSeverity: Severity = Severity.INFO,
    onBack: (() -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = LocalCalistirTokens.current
    val spec = LocalThemeSpec.current
    val reduce = LocalReduceMotion.current
    val framed = if (spec.brackets) {
        Modifier.cornerBrackets(tokens.colors.bracket)
    } else {
        Modifier
    }
    ScanlineLayer(enabled = spec.scanlines && !reduce) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(tokens.colors.bg)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(tokens.metrics.gutter),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.grid.dp),
        ) {
            Header(title = title, status = status, severity = statusSeverity, onBack = onBack)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(CONTENT_WEIGHT)
                    .then(framed)
                    .padding(top = tokens.metrics.space8, start = tokens.metrics.space4),
            ) {
                Column(content = content)
            }
            if (action != null) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) { action() }
            }
        }
    }
}

@Composable
private fun Header(title: String, status: String?, severity: Severity, onBack: (() -> Unit)?) {
    val tokens = LocalCalistirTokens.current
    Panel(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        ) {
            if (onBack != null) {
                IconAction("←", "back", onClick = onBack)
            }
            MicroLabel(title, Modifier.weight(1f))
            if (status != null) {
                SeverityTag(severity, status)
            }
        }
    }
}

/** Non-scrolling body gap, the one sanctioned spacer height. */
@Composable
fun ScreenGap(modifier: Modifier = Modifier) {
    val tokens = LocalCalistirTokens.current
    Spacer(modifier.padding(top = tokens.metrics.space4))
}

/**
 * Full-width hit area that looks like the console: used only where a whole
 * block is tappable and a ListRow would over-specify it.
 */
@Composable
fun SurfaceBlock(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = LocalCalistirTokens.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .controlFrame(tokens, ai.calistir.design.components.ControlState.Idle, onClick)
            .padding(tokens.metrics.space12),
        verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
        content = content,
    )
}

private const val CONTENT_WEIGHT = 1f
