package com.poc.appcomponents.datewheel.mvi

import java.time.LocalDate

/**
 * Preset options for restricting selectable Date Ranges (e.g., Last 5 Yrs, Last 3 / Next 2 Yrs).
 */
enum class DateRangeConstraintPreset(val label: String) {
    LAST_5_YEARS_TILL_TODAY("Last 5 Yrs till Today"),
    LAST_3_NEXT_2_YEARS("Last 3 Yrs & Next 2 Yrs"),
    CUSTOM_2020_2035("2020 to 2035 (Default)")
}

/**
 * Immutable state for Date Wheel Picker dialog showcase.
 */
data class DateWheelUiState(
    val selectedFromDate: LocalDate = LocalDate.of(2026, 11, 19),
    val selectedToDate: LocalDate = LocalDate.of(2026, 11, 26),
    val singleSelectedDate: LocalDate = LocalDate.now(),
    val showRangeDialog: Boolean = false,
    val showSingleDialog: Boolean = false,
    val continueWithPreviousSelection: Boolean = true,
    val rangeConstraintPreset: DateRangeConstraintPreset = DateRangeConstraintPreset.CUSTOM_2020_2035,
    val minDate: LocalDate = LocalDate.of(2020, 1, 1),
    val maxDate: LocalDate = LocalDate.of(2035, 12, 31),
    val confirmedRangeText: String? = "Thu, Nov 19, '26 - Thu, Nov 26, '26",
    val confirmedSingleText: String? = null
) {
    val isRangeValid: Boolean
        get() = !selectedFromDate.isAfter(selectedToDate)
}

/**
 * MVI Actions / Intents for Date Wheel Picker.
 */
sealed interface DateWheelUiAction {
    data class OnOpenRangeDialog(val open: Boolean) : DateWheelUiAction
    data class OnOpenSingleDialog(val open: Boolean) : DateWheelUiAction
    data class OnConfirmRange(val fromDate: LocalDate, val toDate: LocalDate) : DateWheelUiAction
    data class OnConfirmSingle(val date: LocalDate) : DateWheelUiAction
    data class OnToggleSelectionBehavior(val continuePrevious: Boolean) : DateWheelUiAction
    data class OnSelectRangeConstraint(val preset: DateRangeConstraintPreset) : DateWheelUiAction
}

/**
 * One-time side effects emitted by ViewModel.
 */
sealed interface DateWheelUiEffect {
    data class ShowToast(val message: String) : DateWheelUiEffect
}
