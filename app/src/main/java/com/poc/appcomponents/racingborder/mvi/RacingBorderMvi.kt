package com.poc.appcomponents.racingborder.mvi

import com.poc.appcomponents.racingborder.ui.RacingBorderDirection

/**
 * Immutable UI State for Racing Border Showcase.
 */
data class RacingBorderUiState(
    val isAnimating: Boolean = true,
    val speedMs: Int = 2500,
    val trailLengthFraction: Float = 0.30f,
    val direction: RacingBorderDirection = RacingBorderDirection.Clockwise,
    val selectedThemeIndex: Int = 0
)

/**
 * MVI Actions for Racing Border screen.
 */
sealed interface RacingBorderUiAction {
    data object OnToggleAnimation : RacingBorderUiAction
    data class OnSpeedChanged(val speedMs: Int) : RacingBorderUiAction
    data class OnTrailLengthChanged(val fraction: Float) : RacingBorderUiAction
    data class OnDirectionChanged(val direction: RacingBorderDirection) : RacingBorderUiAction
    data class OnThemeSelected(val index: Int) : RacingBorderUiAction
    data class OnCardClicked(val cardTitle: String) : RacingBorderUiAction
}

/**
 * One-time side effects for Racing Border screen.
 */
sealed interface RacingBorderUiEffect {
    data class ShowToast(val message: String) : RacingBorderUiEffect
}
