package ai.calistir.app.scaffold

import ai.calistir.app.R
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
import androidx.compose.ui.res.stringResource

private val KINDS = listOf("empty", "loading", "error", "content")
private val KIND_LABELS = listOf(
    R.string.stub_kind_empty,
    R.string.stub_kind_loading,
    R.string.stub_kind_error,
    R.string.stub_kind_content,
)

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
            val label = stringResource(KIND_LABELS[kind])
            PrimaryAction(
                stringResource(R.string.stub_action, label.uppercase()),
                state = ControlState.Idle,
                onClick = { kind = (kind + 1) % KINDS.size },
            )
        },
    ) {
        SegmentedControl(
            options = KINDS.mapIndexed { index, _ -> stringResource(KIND_LABELS[index]) },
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
