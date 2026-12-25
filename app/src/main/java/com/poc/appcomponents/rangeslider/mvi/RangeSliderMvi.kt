package com.poc.appcomponents.rangeslider.mvi

data class RangeSliderUiState(
    val priceRange: ClosedFloatingPointRange<Float> = 1000f..25000f,
    val priceBounds: ClosedFloatingPointRange<Float> = 0f..50000f,
    val ageRange: ClosedFloatingPointRange<Float> = 18f..65f,
    val ageBounds: ClosedFloatingPointRange<Float> = 10f..100f,
    val selectedSteps: Int = 0 // 0 = continuous, 5, 10
)

sealed interface RangeSliderUiAction {
    data class UpdatePriceRange(val newRange: ClosedFloatingPointRange<Float>) : RangeSliderUiAction
    data class UpdateAgeRange(val newRange: ClosedFloatingPointRange<Float>) : RangeSliderUiAction
    data class SetSteps(val steps: Int) : RangeSliderUiAction
    data object ResetRanges : RangeSliderUiAction
}
