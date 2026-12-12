package com.poc.appcomponents.numbercounter.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poc.appcomponents.numbercounter.mvi.CounterUiAction
import com.poc.appcomponents.numbercounter.mvi.CounterUiEffect
import com.poc.appcomponents.numbercounter.mvi.CounterUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.pow

/**
 * ViewModel managing the state and actions for the Animated Number Counter showcase.
 */
class NumberCounterViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CounterUiState())
    val uiState: StateFlow<CounterUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<CounterUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<CounterUiEffect> = _uiEffect.receiveAsFlow()

    private var autoIncrementJob: Job? = null

    fun onAction(action: CounterUiAction) {
        when (action) {
            is CounterUiAction.OnValueChange -> updateValue(action.newValue)
            is CounterUiAction.OnIncrement -> updateValue(_uiState.value.currentValue + 1)
            is CounterUiAction.OnDecrement -> updateValue(_uiState.value.currentValue - 1)
            is CounterUiAction.OnSetDigitCount -> setDigitCount(action.count)
            is CounterUiAction.OnToggleLeadingZeros -> toggleLeadingZeros(action.enabled)
            is CounterUiAction.OnToggleAutoCounter -> toggleAutoCounter()
            is CounterUiAction.OnReset -> resetCounter()
        }
    }

    private fun updateValue(newValue: Int) {
        val maxVal = (10.0.pow(_uiState.value.digitCount.toDouble()) - 1).toInt()
        val safeValue = newValue.coerceIn(0, maxVal)

        _uiState.update { it.copy(currentValue = safeValue) }
    }

    private fun setDigitCount(count: Int) {
        val newCount = count.coerceIn(1, 8)
        val maxVal = (10.0.pow(newCount.toDouble()) - 1).toInt()

        _uiState.update {
            it.copy(
                digitCount = newCount,
                currentValue = it.currentValue.coerceAtMost(maxVal)
            )
        }
    }

    private fun toggleLeadingZeros(enabled: Boolean) {
        _uiState.update { it.copy(padLeadingZeros = enabled) }
    }

    private fun toggleAutoCounter() {
        val isAuto = !_uiState.value.isAutoIncrementing
        _uiState.update { it.copy(isAutoIncrementing = isAuto) }

        autoIncrementJob?.cancel()
        if (isAuto) {
            autoIncrementJob = viewModelScope.launch {
                while (isActive) {
                    delay(700L)
                    val maxVal = (10.0.pow(_uiState.value.digitCount.toDouble()) - 1).toInt()
                    val nextValue = (_uiState.value.currentValue + 1) % (maxVal + 1)
                    _uiState.update { it.copy(currentValue = nextValue) }
                }
            }
        }
    }

    private fun resetCounter() {
        autoIncrementJob?.cancel()
        _uiState.update {
            CounterUiState()
        }
    }

    override fun onCleared() {
        super.onCleared()
        autoIncrementJob?.cancel()
    }
}
