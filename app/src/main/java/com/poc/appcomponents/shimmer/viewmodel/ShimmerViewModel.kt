package com.poc.appcomponents.shimmer.viewmodel

import androidx.lifecycle.ViewModel
import com.poc.appcomponents.shimmer.mvi.ShimmerUiAction
import com.poc.appcomponents.shimmer.mvi.ShimmerUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ShimmerViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ShimmerUiState())
    val uiState: StateFlow<ShimmerUiState> = _uiState.asStateFlow()

    fun onAction(action: ShimmerUiAction) {
        when (action) {
            is ShimmerUiAction.ToggleLoadingState -> {
                _uiState.update { it.copy(isLoading = !it.isLoading) }
            }
        }
    }
}
