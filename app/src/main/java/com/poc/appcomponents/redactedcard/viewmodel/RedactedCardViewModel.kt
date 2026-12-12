package com.poc.appcomponents.redactedcard.viewmodel

import androidx.lifecycle.ViewModel
import com.poc.appcomponents.redactedcard.mvi.RedactedCardAction
import com.poc.appcomponents.redactedcard.mvi.RedactedCardState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ViewModel for iOS-Style Redacted Card feature.
 */
class RedactedCardViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RedactedCardState())
    val uiState: StateFlow<RedactedCardState> = _uiState.asStateFlow()

    fun onAction(action: RedactedCardAction) {
        when (action) {
            is RedactedCardAction.SetRedacted -> {
                _uiState.update { it.copy(isRedacted = action.redacted) }
            }
            is RedactedCardAction.ToggleRedacted -> {
                _uiState.update { it.copy(isRedacted = !it.isRedacted) }
            }
        }
    }
}
