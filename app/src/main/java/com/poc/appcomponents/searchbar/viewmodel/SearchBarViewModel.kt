package com.poc.appcomponents.searchbar.viewmodel

import androidx.lifecycle.ViewModel
import com.poc.appcomponents.searchbar.mvi.SearchBarUiAction
import com.poc.appcomponents.searchbar.mvi.SearchBarUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SearchBarViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SearchBarUiState())
    val uiState: StateFlow<SearchBarUiState> = _uiState.asStateFlow()

    fun onAction(action: SearchBarUiAction) {
        when (action) {
            is SearchBarUiAction.UpdateQuery -> {
                val q = action.newQuery
                _uiState.update { state ->
                    val filtered = if (q.isBlank()) {
                        state.allItems
                    } else {
                        state.allItems.filter {
                            it.title.contains(q, ignoreCase = true) ||
                                    it.subtitle.contains(q, ignoreCase = true) ||
                                    it.category.contains(q, ignoreCase = true)
                        }
                    }
                    state.copy(query = q, filteredItems = filtered)
                }
            }
            is SearchBarUiAction.ClearQuery -> {
                _uiState.update { state ->
                    state.copy(query = "", filteredItems = state.allItems)
                }
            }
            is SearchBarUiAction.ToggleFilter -> {
                _uiState.update { state ->
                    state.copy(isFilterEnabled = !state.isFilterEnabled)
                }
            }
        }
    }
}
