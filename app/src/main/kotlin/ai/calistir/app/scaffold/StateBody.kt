package ai.calistir.app.scaffold

import ai.calistir.app.state.StubModel
import ai.calistir.core.common.UiState
import ai.calistir.design.components.BodyText
import ai.calistir.design.components.EmptyState
import ai.calistir.design.components.ErrorState
import ai.calistir.design.components.LoadingState
import ai.calistir.design.components.NumeralText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Renders the four states for any screen. Content is a slot. */
@Composable
fun <T> StateBody(
    state: UiState<T>,
    modifier: Modifier = Modifier,
    onRetry: () -> Unit = {},
    content: @Composable (T) -> Unit,
) {
    when (state) {
        is UiState.Empty -> EmptyState("NOTHING YET", "This route is a stub.", modifier)
        is UiState.Loading -> LoadingState(modifier)
        is UiState.Error -> ErrorState(state.message, modifier, retry = onRetry)
        is UiState.Content -> content(state.value)
    }
}

/** Stub content: the route path, nothing else. */
@Composable
fun StubContent(model: StubModel) {
    BodyText("Route reachable.")
    NumeralText(model.route)
}
