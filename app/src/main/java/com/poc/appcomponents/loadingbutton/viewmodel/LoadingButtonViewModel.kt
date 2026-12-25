package com.poc.appcomponents.loadingbutton.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poc.appcomponents.loadingbutton.mvi.ButtonLoadingState
import com.poc.appcomponents.loadingbutton.mvi.LoadingButtonUiAction
import com.poc.appcomponents.loadingbutton.mvi.LoadingButtonUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoadingButtonViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(LoadingButtonUiState())
    val uiState: StateFlow<LoadingButtonUiState> = _uiState.asStateFlow()

    fun onAction(action: LoadingButtonUiAction) {
        when (action) {
            is LoadingButtonUiAction.SimulateAction -> {
                viewModelScope.launch {
                    updateButtonState(action.buttonIndex, ButtonLoadingState.LOADING)
                    delay(1500) // Simulate network work
                    updateButtonState(action.buttonIndex, action.outcome)
                }
            }
            is LoadingButtonUiAction.ResetButton -> {
                updateButtonState(action.buttonIndex, ButtonLoadingState.IDLE)
            }
        }
    }

    private fun updateButtonState(index: Int, state: ButtonLoadingState) {
        _uiState.update { current ->
            when (index) {
                1 -> current.copy(state1 = state)
                2 -> current.copy(state2 = state)
                3 -> current.copy(state3 = state)
                else -> current
            }
        }
    }
}
