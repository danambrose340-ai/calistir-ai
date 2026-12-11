package ai.calistir.design.components

import ai.calistir.core.model.Theme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

/** One component in all four control states, on the active theme. */
@Composable
fun ComponentPreview(theme: Theme, content: @Composable (ControlState) -> Unit) {
    PreviewFrame(theme) {
        val tokens = ai.calistir.design.themes.LocalCalistirTokens.current
        Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.grid.dp)) {
            ControlState.entries.forEach { state -> content(state) }
        }
    }
}

/** Six theme previews per component; every file repeats this shape. */
internal const val PREVIEW_W = 320
internal const val PREVIEW_H = 640

internal fun Theme.themePreviewName(): String = name.lowercase()
