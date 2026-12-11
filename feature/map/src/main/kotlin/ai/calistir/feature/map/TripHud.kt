package ai.calistir.feature.map

import ai.calistir.design.components.Badge
import ai.calistir.design.components.BodyText
import ai.calistir.design.components.Chip
import ai.calistir.design.components.MetaText
import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.Panel
import ai.calistir.design.components.dp
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/** HUD over the map: next stop, ETA, queue and corridor state. Mono only. */
@Composable
fun TripHud(
    nextStop: String,
    etaLabel: String,
    queued: Int,
    corridorActive: Boolean,
    modifier: Modifier = Modifier,
    onExpand: (() -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    Panel(modifier = modifier.fillMaxWidth().semantics { contentDescription = "hud" }) {
        Column(
            Modifier.padding(tokens.metrics.gutter),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.grid.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(tokens.metrics.grid.dp)) {
                MicroLabel("NEXT")
                Badge(queued, "QUEUED")
                if (corridorActive) Chip("CORRIDOR", selected = true, onClick = {})
            }
            BodyText(nextStop)
            MetaText("ETA $etaLabel")
            onExpand?.let { Chip("OPEN", selected = false, onClick = it) }
        }
    }
}
