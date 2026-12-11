package ai.calistir.app.scaffold

import ai.calistir.app.state.stubState
import ai.calistir.design.components.ControlState
import ai.calistir.design.components.PrimaryAction
import ai.calistir.design.components.SegmentedControl
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment

private val KINDS = listOf("empty", "loading", "error", "content")

/**
 * Every route is this until its phase lands. All four states, switchable, so
 * the shell and the snapshots can prove them.
 */
@Composable
fun StubScreen(title: String) {
    var kind by rememberSaveable { mutableIntStateOf(3) }
    val state = stubState(title, KINDS[kind])
    BaseScreen(
        title = title,
        action = {
            PrimaryAction("STUB / ${KINDS[kind].uppercase()}", state = ControlState.Idle, onClick = { kind = (kind + 1) % KINDS.size })
        },
    ) {
        SegmentedControl(
            options = KINDS,
            selectedIndex = kind,
            onSelect = { kind = it },
        )
        StateBody(state = state, onRetry = { kind = 3 }) { model ->
            StubContent(model)
        }
    }
}

@Composable
internal fun LeftAligned(content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.Box(contentAlignment = Alignment.CenterStart) { content() }
}
