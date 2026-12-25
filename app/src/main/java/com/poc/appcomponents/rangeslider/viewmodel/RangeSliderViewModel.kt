package com.poc.appcomponents.rangeslider.viewmodel

import androidx.lifecycle.ViewModel
import com.poc.appcomponents.rangeslider.mvi.RangeSliderUiAction
import com.poc.appcomponents.rangeslider.mvi.RangeSliderUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class RangeSliderViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(RangeSliderUiState())
    val uiState: StateFlow<RangeSliderUiState> = _uiState.asStateFlow()

    fun onAction(action: RangeSliderUiAction) {
        when (action) {
            is RangeSliderUiAction.UpdatePriceRange -> {
                _uiState.update { it.copy(priceRange = action.newRange) }
            }
            is RangeSliderUiAction.UpdateAgeRange -> {
                _uiState.update { it.copy(ageRange = action.newRange) }
            }
            is RangeSliderUiAction.SetSteps -> {
                _uiState.update { it.copy(selectedSteps = action.steps) }
            }
            is RangeSliderUiAction.ResetRanges -> {
                _uiState.update {
                    it.copy(
                        priceRange = 1000f..25000f,
                        ageRange = 18f..65f,
                        selectedSteps = 0
                    )
                }
            }
        }
    }
}
