package ai.calistir.feature.corridor.overlay

import ai.calistir.design.components.BodyText
import ai.calistir.design.components.Chip
import ai.calistir.design.components.GhostAction
import ai.calistir.design.components.KeyValueRow
import ai.calistir.design.components.MetaText
import ai.calistir.design.components.Panel
import ai.calistir.design.components.PrimaryAction
import ai.calistir.design.components.dp
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput

/** Pill contents. Collapsed shows place+ETA; expanded shows the deal. */
@Composable
fun OverlayContent(
    controller: OverlayController,
    modifier: Modifier = Modifier,
    onAccept: () -> Unit = {},
    onCounter: () -> Unit = {},
    onDone: () -> Unit = {},
) {
    val tokens = LocalCalistirTokens.current
    Column(
        modifier = modifier
            .pointerInput(Unit) {
                detectDragGestures { _, drag ->
                    controller.dragBy(drag.x.toInt(), drag.y.toInt())
                }
            }
            .padding(tokens.metrics.grid.dp),
        verticalArrangement = Arrangement.spacedBy(tokens.metrics.grid.dp / 2),
    ) {
        Panel {
            Column(Modifier.padding(tokens.metrics.grid.dp)) {
                if (controller.state.expanded) {
                    controller.expandedLines().forEach { (key, value) -> KeyValueRow(key, value) }
                    PrimaryAction("ACCEPT", onClick = onAccept)
                    GhostAction("COUNTER", onClick = onCounter)
                    GhostAction("DONE", onClick = onDone)
                } else {
                    BodyText(controller.collapsedText())
                    MetaText("NEXT STOP")
                }
            }
        }
        Chip(if (controller.state.redacted) "REDACTED" else "OPEN", selected = controller.state.redacted) {
            controller.toggleRedacted()
        }
    }
}
