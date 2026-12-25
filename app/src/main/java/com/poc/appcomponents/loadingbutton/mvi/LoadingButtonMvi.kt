package com.poc.appcomponents.loadingbutton.mvi

enum class ButtonLoadingState {
    IDLE, LOADING, SUCCESS, ERROR
}

data class LoadingButtonUiState(
    val state1: ButtonLoadingState = ButtonLoadingState.IDLE,
    val state2: ButtonLoadingState = ButtonLoadingState.IDLE,
    val state3: ButtonLoadingState = ButtonLoadingState.IDLE
)

sealed interface LoadingButtonUiAction {
    data class SimulateAction(val buttonIndex: Int, val outcome: ButtonLoadingState) : LoadingButtonUiAction
    data class ResetButton(val buttonIndex: Int) : LoadingButtonUiAction
}
