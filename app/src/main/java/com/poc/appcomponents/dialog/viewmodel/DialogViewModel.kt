package com.poc.appcomponents.dialog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poc.appcomponents.dialog.mvi.DialogType
import com.poc.appcomponents.dialog.mvi.DialogUiAction
import com.poc.appcomponents.dialog.mvi.DialogUiEffect
import com.poc.appcomponents.dialog.mvi.DialogUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel managing active dialog presentation and user actions.
 */
class DialogViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DialogUiState())
    val uiState: StateFlow<DialogUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<DialogUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<DialogUiEffect> = _uiEffect.receiveAsFlow()

    fun onAction(action: DialogUiAction) {
        when (action) {
            is DialogUiAction.ShowDialog -> _uiState.update { it.copy(activeDialog = action.type) }
            is DialogUiAction.DismissDialog -> _uiState.update { it.copy(activeDialog = DialogType.None) }
            is DialogUiAction.OnConfirmClicked -> handleConfirm()
            is DialogUiAction.OnRetryClicked -> handleRetry()
            is DialogUiAction.OnActionOptionClicked -> handleOptionClicked(action.optionIndex)
        }
    }

    private fun handleConfirm() {
        _uiState.update { it.copy(activeDialog = DialogType.None) }
        viewModelScope.launch {
            _uiEffect.send(DialogUiEffect.ShowToast("Confirmed action successfully!"))
        }
    }

    private fun handleRetry() {
        _uiState.update { it.copy(activeDialog = DialogType.None) }
        viewModelScope.launch {
            _uiEffect.send(DialogUiEffect.ShowToast("Retrying operation..."))
        }
    }

    private fun handleOptionClicked(index: Int) {
        _uiState.update { it.copy(activeDialog = DialogType.None) }
        viewModelScope.launch {
            _uiEffect.send(DialogUiEffect.ShowToast("Option $index selected!"))
        }
    }
}
