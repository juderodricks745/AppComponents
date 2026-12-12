package com.poc.appcomponents.search.mvi

/**
 * Sealed interface representing the current state of a search request.
 */
sealed interface SearchState<out T> {
    data object Idle : SearchState<Nothing>
    data object Loading : SearchState<Nothing>
    data class Success<out T>(val results: List<T>) : SearchState<T>
    data class Error(val message: String) : SearchState<Nothing>
}

/**
 * MVI UI State holding active search query and SearchState.
 */
data class SearchUiState<T>(
    val query: String = "",
    val searchState: SearchState<T> = SearchState.Idle
)

/**
 * MVI Actions / Intents for search operations.
 */
sealed interface SearchUiAction {
    data class OnQueryChanged(val newQuery: String) : SearchUiAction
    data object OnClearQuery : SearchUiAction
    data object OnRetry : SearchUiAction
}

/**
 * One-time side effects emitted during search operations.
 */
sealed interface SearchUiEffect {
    data class ShowToast(val message: String) : SearchUiEffect
}
