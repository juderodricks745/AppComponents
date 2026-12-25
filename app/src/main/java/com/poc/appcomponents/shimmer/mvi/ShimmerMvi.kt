package com.poc.appcomponents.shimmer.mvi

data class ShimmerUiState(
    val isLoading: Boolean = true
)

sealed interface ShimmerUiAction {
    data object ToggleLoadingState : ShimmerUiAction
}
