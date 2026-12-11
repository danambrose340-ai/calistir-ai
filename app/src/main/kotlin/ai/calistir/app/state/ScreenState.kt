package ai.calistir.app.state

import ai.calistir.core.common.UiState
import androidx.compose.runtime.Immutable

/** Stub payload. Every real screen replaces this with its own immutable model. */
@Immutable
data class StubModel(val route: String, val tick: Int = 0)

/** One-shot effects travel here, never through state. */
sealed interface ScreenEffect {
    data class Toast(val message: String) : ScreenEffect
}

internal fun stubState(route: String, kind: String): UiState<StubModel> = when (kind) {
    "empty" -> UiState.Empty
    "loading" -> UiState.Loading
    "error" -> UiState.Error("stub error on $route")
    else -> UiState.Content(StubModel(route))
}
