package com.poc.appcomponents.invertedtext.viewmodel

import androidx.lifecycle.ViewModel
import com.poc.appcomponents.invertedtext.mvi.InvertedTextAction
import com.poc.appcomponents.invertedtext.mvi.InvertedTextState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ViewModel for Inverted Text feature managing UI state and user actions.
 */
class InvertedTextViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(InvertedTextState())
    val uiState: StateFlow<InvertedTextState> = _uiState.asStateFlow()

    fun onAction(action: InvertedTextAction) {
        when (action) {
            is InvertedTextAction.OnInputTextChanged -> {
                _uiState.update { it.copy(inputText = action.text) }
            }
            is InvertedTextAction.ClearInput -> {
                _uiState.update { it.copy(inputText = "") }
            }
        }
    }
}
