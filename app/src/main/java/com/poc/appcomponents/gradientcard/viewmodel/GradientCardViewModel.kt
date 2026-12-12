package com.poc.appcomponents.gradientcard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poc.appcomponents.gradientcard.mvi.GradientCardUiAction
import com.poc.appcomponents.gradientcard.mvi.GradientCardUiEffect
import com.poc.appcomponents.gradientcard.mvi.GradientCardUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel managing active state and actions for the Gradient Border Card showcase.
 */
class GradientCardViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GradientCardUiState())
    val uiState: StateFlow<GradientCardUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<GradientCardUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<GradientCardUiEffect> = _uiEffect.receiveAsFlow()

    fun onAction(action: GradientCardUiAction) {
        when (action) {
            is GradientCardUiAction.OnExampleSelected -> _uiState.update { it.copy(selectedExampleIndex = action.index) }
            is GradientCardUiAction.OnCardClicked -> handleCardClick(action.exampleTitle)
        }
    }

    private fun handleCardClick(title: String) {
        viewModelScope.launch {
            _uiEffect.send(GradientCardUiEffect.ShowToast("Clicked $title"))
        }
    }
}
