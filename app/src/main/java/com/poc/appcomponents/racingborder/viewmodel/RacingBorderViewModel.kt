package com.poc.appcomponents.racingborder.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poc.appcomponents.racingborder.mvi.RacingBorderUiAction
import com.poc.appcomponents.racingborder.mvi.RacingBorderUiEffect
import com.poc.appcomponents.racingborder.mvi.RacingBorderUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel managing active state and actions for the Racing Border Card showcase.
 */
class RacingBorderViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RacingBorderUiState())
    val uiState: StateFlow<RacingBorderUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<RacingBorderUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<RacingBorderUiEffect> = _uiEffect.receiveAsFlow()

    fun onAction(action: RacingBorderUiAction) {
        when (action) {
            is RacingBorderUiAction.OnToggleAnimation -> {
                _uiState.update { it.copy(isAnimating = !it.isAnimating) }
            }

            is RacingBorderUiAction.OnSpeedChanged -> {
                _uiState.update { it.copy(speedMs = action.speedMs) }
            }

            is RacingBorderUiAction.OnTrailLengthChanged -> {
                _uiState.update { it.copy(trailLengthFraction = action.fraction) }
            }

            is RacingBorderUiAction.OnDirectionChanged -> {
                _uiState.update { it.copy(direction = action.direction) }
            }

            is RacingBorderUiAction.OnThemeSelected -> {
                _uiState.update { it.copy(selectedThemeIndex = action.index) }
            }

            is RacingBorderUiAction.OnCardClicked -> {
                handleCardClick(action.cardTitle)
            }
        }
    }

    private fun handleCardClick(cardTitle: String) {
        viewModelScope.launch {
            _uiEffect.send(RacingBorderUiEffect.ShowToast("Clicked $cardTitle"))
        }
    }
}
