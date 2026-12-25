package com.poc.appcomponents.filterchipgroup.viewmodel

import androidx.lifecycle.ViewModel
import com.poc.appcomponents.filterchipgroup.mvi.FilterChipGroupUiAction
import com.poc.appcomponents.filterchipgroup.mvi.FilterChipGroupUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FilterChipGroupViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(FilterChipGroupUiState())
    val uiState: StateFlow<FilterChipGroupUiState> = _uiState.asStateFlow()

    fun onAction(action: FilterChipGroupUiAction) {
        when (action) {
            is FilterChipGroupUiAction.ToggleSingleChip -> {
                _uiState.update { state ->
                    state.copy(
                        selectedSingleId = action.id,
                        singleSelectChips = state.singleSelectChips.map {
                            it.copy(isSelected = it.id == action.id)
                        }
                    )
                }
            }
            is FilterChipGroupUiAction.ToggleMultiChip -> {
                _uiState.update { state ->
                    state.copy(
                        multiSelectChips = state.multiSelectChips.map {
                            if (it.id == action.id) it.copy(isSelected = !it.isSelected) else it
                        }
                    )
                }
            }
            is FilterChipGroupUiAction.ResetFilters -> {
                _uiState.update { state ->
                    state.copy(
                        singleSelectChips = state.singleSelectChips.map { it.copy(isSelected = it.id == "all") },
                        selectedSingleId = "all",
                        multiSelectChips = state.multiSelectChips.map { it.copy(isSelected = false) }
                    )
                }
            }
        }
    }
}
