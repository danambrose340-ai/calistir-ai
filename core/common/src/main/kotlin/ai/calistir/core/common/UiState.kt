package ai.calistir.core.common

/**
 * The one state shape every screen exposes. Four states, always all four,
 * even while the feature behind it is a stub.
 */
sealed interface UiState<out T> {
    data object Empty : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Error(val message: String) : UiState<Nothing>
    data class Content<T>(val value: T) : UiState<T>
}
