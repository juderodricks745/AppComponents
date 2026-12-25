package com.poc.appcomponents.expandablesearch.viewmodel

import androidx.lifecycle.ViewModel
import com.poc.appcomponents.expandablesearch.mvi.ExpandableSearchUiAction
import com.poc.appcomponents.expandablesearch.mvi.ExpandableSearchUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ExpandableSearchViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ExpandableSearchUiState())
    val uiState: StateFlow<ExpandableSearchUiState> = _uiState.asStateFlow()

    fun onAction(action: ExpandableSearchUiAction) {
        when (action) {
            is ExpandableSearchUiAction.ToggleExpand -> {
                _uiState.update { state ->
                    val newExpanded = !state.isExpanded
                    state.copy(
                        isExpanded = newExpanded,
                        query = if (!newExpanded) "" else state.query,
                        filteredItems = if (!newExpanded) state.items else state.filteredItems
                    )
                }
            }
            is ExpandableSearchUiAction.UpdateQuery -> {
                val q = action.query
                _uiState.update { state ->
                    val filtered = if (q.isBlank()) {
                        state.items
                    } else {
                        state.items.filter {
                            it.title.contains(q, ignoreCase = true) ||
                                    it.description.contains(q, ignoreCase = true) ||
                                    it.category.contains(q, ignoreCase = true)
                        }
                    }
                    state.copy(query = q, filteredItems = filtered)
                }
            }
            is ExpandableSearchUiAction.ClearQuery -> {
                _uiState.update { state ->
                    state.copy(query = "", filteredItems = state.items)
                }
            }
        }
    }
}
