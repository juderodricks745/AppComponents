package com.poc.appcomponents.numbercounter.mvi

/**
 * Immutable state for the Animated Number Counter showcase screen.
 */
data class CounterUiState(
    val currentValue: Int = 25,
    val digitCount: Int = 4,
    val padLeadingZeros: Boolean = true,
    val animationDurationMillis: Int = 400,
    val isAutoIncrementing: Boolean = false
)

/**
 * MVI Actions / Intents for controlling counter value and configuration.
 */
sealed interface CounterUiAction {
    data class OnValueChange(val newValue: Int) : CounterUiAction
    data object OnIncrement : CounterUiAction
    data object OnDecrement : CounterUiAction
    data class OnSetDigitCount(val count: Int) : CounterUiAction
    data class OnToggleLeadingZeros(val enabled: Boolean) : CounterUiAction
    data object OnToggleAutoCounter : CounterUiAction
    data object OnReset : CounterUiAction
}

/**
 * One-time side effects emitted by the Counter ViewModel.
 */
sealed interface CounterUiEffect {
    data class ShowSnackbar(val message: String) : CounterUiEffect
}
