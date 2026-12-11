package ai.calistir.app.scaffold

import ai.calistir.design.components.IconAction
import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.Panel
import ai.calistir.design.components.ScanlineLayer
import ai.calistir.design.components.Severity
import ai.calistir.design.components.SeverityTag
import ai.calistir.design.components.cornerBrackets
import ai.calistir.design.components.dp
import ai.calistir.design.themes.LocalCalistirTokens
import ai.calistir.design.themes.LocalReduceMotion
import ai.calistir.design.themes.LocalThemeSpec
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics

/**
 * The base scaffold: insets, gutter, header chrome, optional rail, brackets,
 * scanlines, one action slot. Landscape turns the chrome into a left rail so
 * short screens keep their height.
 */
@Composable
fun BaseScreen(
    title: String,
    modifier: Modifier = Modifier,
    rail: Boolean = true,
    status: String? = null,
    statusSeverity: Severity = Severity.INFO,
    onBack: (() -> Unit)? = null,
    header: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = LocalCalistirTokens.current
    val spec = LocalThemeSpec.current
    val reduce = LocalReduceMotion.current
    val framed = if (spec.brackets) Modifier.cornerBrackets(tokens.colors.bracket) else Modifier
    ScanlineLayer(enabled = spec.scanlines && !reduce) {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxSize()
                .background(tokens.colors.bg)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(tokens.metrics.gutter),
        ) {
            val landscape = maxWidth > maxHeight
            if (landscape && rail && spec.chromeRail) {
                Row(horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8)) {
                    RailTitle(title, Modifier.fillMaxHeight())
                    BodyColumn(framed, header, action, content)
                }
            } else {
                BodyColumn(framed, header, action, content, title, status, statusSeverity, onBack)
            }
        }
    }
}

@Composable
private fun BodyColumn(
    framed: Modifier,
    header: (@Composable () -> Unit)?,
    action: (@Composable () -> Unit)?,
    content: @Composable ColumnScope.() -> Unit,
    title: String? = null,
    status: String? = null,
    severity: Severity = Severity.INFO,
    onBack: (() -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    Column(
        modifier = Modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
    ) {
        if (title != null) Header(title, status, severity, onBack, header)
        if (title == null && header != null) Box(Modifier.fillMaxWidth().testTag(HEADER_TAG)) { header() }
        Box(Modifier.fillMaxWidth().weight(1f).then(framed).testTag(CONTENT_TAG)) { Column(Modifier.fillMaxWidth(), content = content) }
        if (action != null) {
            Box(Modifier.fillMaxWidth().heightIn(min = tokens.metrics.space48).testTag(ACTION_TAG), Alignment.BottomCenter) { action() }
        }
    }
}

@Composable
private fun RailTitle(title: String, modifier: Modifier) {
    val tokens = LocalCalistirTokens.current
    Panel(modifier.width(tokens.metrics.space48).testTag(RAIL_TAG).semantics { contentDescription = RAIL_LABEL }) {
        Box(
            Modifier.fillMaxHeight().requiredWidth(tokens.metrics.space48 - tokens.metrics.gutter),
            contentAlignment = Alignment.Center,
        ) {
            MicroLabel(title, Modifier.rotate(-90f))
        }
    }
}

@Composable
private fun Header(
    title: String,
    status: String?,
    severity: Severity,
    onBack: (() -> Unit)?,
    header: (@Composable () -> Unit)?,
) {
    val tokens = LocalCalistirTokens.current
    Panel(Modifier.fillMaxWidth().testTag(RAIL_TAG).semantics { contentDescription = RAIL_LABEL }) {
        Row(
            modifier = Modifier.fillMaxWidth().testTag(HEADER_TAG),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        ) {
            if (onBack != null) IconAction("←", "back", onClick = onBack)
            MicroLabel(title)
            if (header != null) Box(Modifier.weight(1f)) { header() } else Spacer(Modifier.weight(1f))
            if (status != null) SeverityTag(severity, status)
        }
    }
}

internal const val RAIL_TAG = "rail"
internal const val RAIL_LABEL = "rail"
internal const val HEADER_TAG = "header"
internal const val CONTENT_TAG = "content"
internal const val ACTION_TAG = "action"

/** Non-scrolling body gap, the one sanctioned spacer height. */
@Composable
fun ScreenGap(modifier: Modifier = Modifier) {
    val tokens = LocalCalistirTokens.current
    Spacer(modifier.padding(top = tokens.metrics.space4))
}

/** Full-width hit area that looks like the console: used only where a whole
 * block is the target. */
@Composable
fun ScreenClickable(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth().clickable(onClick = onClick)) { content() }
}
