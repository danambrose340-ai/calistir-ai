package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.CalistirTheme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Preview harness: theme, ground, gutter. Previews size themselves with
 * `widthDp` so no dp literal appears in the body.
 */
@Composable
fun PreviewFrame(theme: Theme, content: @Composable BoxScope.() -> Unit) {
    CalistirTheme(theme = theme) {
        val tokens = LocalCalistirTokens.current
        Box(
            modifier = Modifier.fillMaxSize().background(tokens.colors.bg).padding(tokens.metrics.gutter),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}
