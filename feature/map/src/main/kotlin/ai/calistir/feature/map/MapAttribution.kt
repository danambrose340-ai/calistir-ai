package ai.calistir.feature.map

import ai.calistir.design.components.MicroLabel
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import ai.calistir.design.components.dp
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/**
 * Attribution plate. Always visible, in the renderer's own words: ODbL on
 * WIRE, the Google + online-only notice on ATLAS.
 */
@Composable
fun MapAttribution(text: String, modifier: Modifier = Modifier) {
    if (text.isBlank()) return
    val tokens = LocalCalistirTokens.current
    Box(
        modifier = modifier
            .background(tokens.colors.bg)
            .padding(horizontal = tokens.metrics.gutter / 2, vertical = tokens.metrics.grid.dp / 2)
            .semantics { contentDescription = "map attribution" },
        contentAlignment = Alignment.CenterStart,
    ) {
        MicroLabel(text)
    }
}
