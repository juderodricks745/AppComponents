package com.poc.appcomponents.privacytext.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poc.appcomponents.privacytext.mvi.PrivacyTextAction
import com.poc.appcomponents.privacytext.mvi.PrivacyTextState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel managing state and timer logic for PrivacyText showcase.
 */
class PrivacyTextViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(PrivacyTextState())
    val uiState: StateFlow<PrivacyTextState> = _uiState.asStateFlow()

    private var autoHideJob: Job? = null

    fun onAction(action: PrivacyTextAction) {
        when (action) {
            is PrivacyTextAction.ToggleGlobalPrivacy -> {
                _uiState.update { it.copy(globalPrivacyMode = action.enabled) }
            }
            is PrivacyTextAction.SelectStyle -> {
                _uiState.update { it.copy(selectedStyle = action.style) }
            }
            is PrivacyTextAction.SelectAnimation -> {
                _uiState.update { it.copy(selectedAnimation = action.animation) }
            }
            is PrivacyTextAction.ToggleTemporaryReveal -> {
                val willBeRevealed = !_uiState.value.isTemporarilyRevealed
                _uiState.update { it.copy(isTemporarilyRevealed = willBeRevealed, remainingAutoHideSeconds = 5) }
                if (willBeRevealed) {
                    startAutoHideTimer()
                } else {
                    autoHideJob?.cancel()
                }
            }
            is PrivacyTextAction.UpdateCustomInput -> {
                _uiState.update { it.copy(customInputText = action.text) }
            }
            is PrivacyTextAction.Reset -> {
                autoHideJob?.cancel()
                _uiState.value = PrivacyTextState()
            }
        }
    }

    private fun startAutoHideTimer() {
        autoHideJob?.cancel()
        autoHideJob = viewModelScope.launch {
            for (i in 5 downTo 1) {
                _uiState.update { it.copy(remainingAutoHideSeconds = i) }
                delay(1000L)
            }
            _uiState.update { it.copy(isTemporarilyRevealed = false, remainingAutoHideSeconds = 5) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        autoHideJob?.cancel()
    }
}
