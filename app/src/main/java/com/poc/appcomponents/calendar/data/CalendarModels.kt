package com.poc.appcomponents.calendar.data

import java.util.Date

/**
 * Calendar Selection Mode: Single Date (One-Way) or Range Selection (Round-Trip).
 */
enum class SelectionMode {
    SINGLE,
    RANGE
}

/**
 * Price and availability information for a specific date.
 */
data class DatePriceInfo(
    val date: Date,
    val price: Long?,
    val isAvailable: Boolean = true
)

/**
 * Grid cell rendering state for an individual day in the calendar month.
 */
data class DayCellData(
    val date: Date?,
    val dayOfMonth: Int,
    val isCurrentMonth: Boolean = true,
    val isToday: Boolean = false,
    val isDisabled: Boolean = false,
    val priceText: String = "",
    val isDeparture: Boolean = false,
    val isReturn: Boolean = false,
    val isInRange: Boolean = false
)

/**
 * Month grid containing year, month index, display title, and 7-column grid days.
 */
data class MonthData(
    val year: Int,
    val month: Int,
    val title: String,
    val days: List<DayCellData>
)

/**
 * Immutable MVI UI state for Travel Calendar Date Picker.
 */
data class CalendarUiState(
    val selectionMode: SelectionMode = SelectionMode.RANGE,
    val departureDate: Date? = null,
    val returnDate: Date? = null,
    val months: List<MonthData> = emptyList(),
    val priceMap: Map<String, DatePriceInfo> = emptyMap(),
    val minDate: Date = Date(),
    val maxDate: Date = Date(),
    val isLoadingPrices: Boolean = false,
    val errorMessage: String? = null
) {
    val isSelectionValid: Boolean
        get() = when (selectionMode) {
            SelectionMode.SINGLE -> departureDate != null
            SelectionMode.RANGE -> departureDate != null
        }
}

/**
 * MVI Actions / Intents triggered by user interactions.
 */
sealed interface CalendarUiAction {
    data class OnDateSelected(val date: Date) : CalendarUiAction
    data class OnSelectionModeChanged(val mode: SelectionMode) : CalendarUiAction
    data object OnClearSelection : CalendarUiAction
    data object OnConfirmSelection : CalendarUiAction
}

/**
 * One-time side effects emitted by the ViewModel.
 */
sealed interface CalendarUiEffect {
    data class ShowToast(val message: String) : CalendarUiEffect
    data class OnSelectionConfirmed(val departureDate: Date, val returnDate: Date?) : CalendarUiEffect
}
