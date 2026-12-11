package ai.calistir.app.scaffold

import ai.design.components.R
import ai.calistir.app.state.stubState
import ai.calistir.design.components.ControlState
import ai.calistir.design.components.PrimaryAction
import ai.calistir.design.components.SegmentedControl
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource

private val KINDS = listOf("empty", "loading", "error", "content")
private val KIND_LABELS = listOf(
    R.string.stub_kind_empty,
    R.string.stub_kind_loading,
    R.string.stub_kind_error,
    R.string.stub_kind_content,
)

/**
 * Every route is this until its phase lands. All four states, switchable in
 * the header row, so the shell and the snapshots can prove them.
 */
@Composable
fun StubScreen(title: String) {
    var kind by rememberSaveable { mutableIntStateOf(KIND_CONTENT) }
    val state = stubState(title, KINDS[kind])
    val tokens = LocalCalistirTokens.current
    BaseScreen(
        title = title,
        header = {
            SegmentedControl(
                options = KINDS.mapIndexed { index, _ -> stringResource(KIND_LABELS[index]) },
                selectedIndex = kind,
                onSelect = { kind = it },
            )
        },
        action = {
            val label = stringResource(KIND_LABELS[kind])
            PrimaryAction(
                stringResource(R.string.stub_action, label.uppercase()),
                state = ControlState.Idle,
                onClick = { kind = (kind + 1) % KINDS.size },
            )
        },
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = tokens.metrics.space48 * CONTENT_MAX_UNITS)
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally)
                .testTag(STUB_CONTENT_TAG),
        ) {
            StateBody(state = state, onRetry = { kind = KIND_CONTENT }) { model ->
                StubContent(model)
            }
        }
    }
}

@Composable
internal fun LeftAligned(content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.Box(contentAlignment = Alignment.CenterStart) { content() }
}

private const val CONTENT_MAX_UNITS = 12
private const val KIND_CONTENT = 3

internal const val STUB_CONTENT_TAG = "stub-content"
