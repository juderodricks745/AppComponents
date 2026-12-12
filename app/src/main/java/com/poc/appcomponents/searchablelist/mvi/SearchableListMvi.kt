package com.poc.appcomponents.searchablelist.mvi

/**
 * Immutable UI State for generic searchable list component.
 */
data class SearchUiState<T>(
    val query: String = "",
    val items: List<T> = emptyList(),
    val totalItemCount: Int = 0,
    val isSearching: Boolean = false,
    val isLoadingData: Boolean = false,
    val errorMessage: String? = null
) {
    val isFiltered: Boolean get() = query.isNotBlank()
    val isResultEmpty: Boolean get() = !isLoadingData && items.isEmpty()
}

/**
 * User actions in MVI architecture for search operations.
 */
sealed interface SearchUiAction {
    data class OnQueryChanged(val newQuery: String) : SearchUiAction
    data object OnClearQuery : SearchUiAction
    data object OnRefreshData : SearchUiAction
}

/**
 * One-time side effects emitted by the Search ViewModel.
 */
sealed interface SearchUiEffect {
    data class ShowToast(val message: String) : SearchUiEffect
}
