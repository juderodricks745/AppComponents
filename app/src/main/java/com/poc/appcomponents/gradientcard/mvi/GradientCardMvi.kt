package com.poc.appcomponents.gradientcard.mvi

/**
 * Immutable state for Gradient Border Card showcase screen.
 */
data class GradientCardUiState(
    val selectedExampleIndex: Int = 0,
    val isDarkThemeActive: Boolean = false
)

/**
 * MVI Actions for Gradient Border Card screen.
 */
sealed interface GradientCardUiAction {
    data class OnExampleSelected(val index: Int) : GradientCardUiAction
    data class OnCardClicked(val exampleTitle: String) : GradientCardUiAction
}

/**
 * One-time side effects.
 */
sealed interface GradientCardUiEffect {
    data class ShowToast(val message: String) : GradientCardUiEffect
}
