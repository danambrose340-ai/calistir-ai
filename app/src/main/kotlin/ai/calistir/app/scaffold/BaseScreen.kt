package ai.calistir.app.scaffold

import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.Panel
import ai.calistir.design.components.ScanlineLayer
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
 * The base scaffold: insets, gutter, optional rail, brackets and scanlines,
 * one action slot in the bottom third. Every route renders through this.
 */
@Composable
fun BaseScreen(
    title: String,
    modifier: Modifier = Modifier,
    rail: Boolean = true,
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
            if (rail && spec.chromeRail) {
                Panel(Modifier.fillMaxWidth()) {
                    MicroLabel(title, Modifier.align(Alignment.CenterStart))
                }
            } else {
                MicroLabel(title)
            }
            Box(modifier = Modifier.fillMaxWidth().weight(CONTENT_WEIGHT).then(framed)) {
                Column(content = content)
            }
            if (action != null) {
                Box(modifier = Modifier.fillMaxWidth().weight(ACTION_WEIGHT), contentAlignment = Alignment.BottomCenter) {
                    action()
                }
            }
        }
    }
}

private const val CONTENT_WEIGHT = 0.66f
private const val ACTION_WEIGHT = 0.34f
