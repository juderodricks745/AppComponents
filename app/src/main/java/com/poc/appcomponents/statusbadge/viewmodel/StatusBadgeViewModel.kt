package com.poc.appcomponents.statusbadge.viewmodel

import androidx.lifecycle.ViewModel
import com.poc.appcomponents.statusbadge.mvi.StatusBadgeUiAction
import com.poc.appcomponents.statusbadge.mvi.StatusBadgeUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class StatusBadgeViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(StatusBadgeUiState())
    val uiState: StateFlow<StatusBadgeUiState> = _uiState.asStateFlow()

    fun onAction(action: StatusBadgeUiAction) {
        when (action) {
            is StatusBadgeUiAction.TogglePulsing -> {
                _uiState.update { it.copy(isPulsingEnabled = !it.isPulsingEnabled) }
            }
            is StatusBadgeUiAction.UpdateStatusVariant -> {
                _uiState.update { state ->
                    state.copy(
                        items = state.items.map {
                            if (it.id == action.id) it.copy(variant = action.newVariant) else it
                        }
                    )
                }
            }
        }
    }
}
