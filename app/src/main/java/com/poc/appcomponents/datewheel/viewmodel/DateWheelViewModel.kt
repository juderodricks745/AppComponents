package com.poc.appcomponents.datewheel.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poc.appcomponents.datewheel.mvi.DateRangeConstraintPreset
import com.poc.appcomponents.datewheel.mvi.DateWheelUiAction
import com.poc.appcomponents.datewheel.mvi.DateWheelUiEffect
import com.poc.appcomponents.datewheel.mvi.DateWheelUiState
import com.poc.appcomponents.datewheel.ui.clampLocalDate
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * ViewModel managing active Date Wheel selection state and MVI actions.
 */
class DateWheelViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DateWheelUiState())
    val uiState: StateFlow<DateWheelUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<DateWheelUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<DateWheelUiEffect> = _uiEffect.receiveAsFlow()

    private val dateFormatter = DateTimeFormatter.ofPattern("EEE, MMM d, ''yy", Locale.US)

    fun onAction(action: DateWheelUiAction) {
        when (action) {
            is DateWheelUiAction.OnOpenRangeDialog -> _uiState.update { it.copy(showRangeDialog = action.open) }
            is DateWheelUiAction.OnOpenSingleDialog -> _uiState.update { it.copy(showSingleDialog = action.open) }
            is DateWheelUiAction.OnConfirmRange -> confirmRange(action.fromDate, action.toDate)
            is DateWheelUiAction.OnConfirmSingle -> confirmSingle(action.date)
            is DateWheelUiAction.OnToggleSelectionBehavior -> _uiState.update { it.copy(continueWithPreviousSelection = action.continuePrevious) }
            is DateWheelUiAction.OnSelectRangeConstraint -> updateRangeConstraint(action.preset)
        }
    }

    private fun updateRangeConstraint(preset: DateRangeConstraintPreset) {
        val today = LocalDate.now()
        val (minD, maxD) = when (preset) {
            DateRangeConstraintPreset.LAST_5_YEARS_TILL_TODAY -> Pair(today.minusYears(5), today)
            DateRangeConstraintPreset.LAST_3_NEXT_2_YEARS -> Pair(today.minusYears(3), today.plusYears(2))
            DateRangeConstraintPreset.CUSTOM_2020_2035 -> Pair(LocalDate.of(2020, 1, 1), LocalDate.of(2035, 12, 31))
        }

        val clampedFrom = clampLocalDate(_uiState.value.selectedFromDate, minD, maxD)
        val clampedTo = clampLocalDate(_uiState.value.selectedToDate, minD, maxD)
        val clampedSingle = clampLocalDate(_uiState.value.singleSelectedDate, minD, maxD)

        val updatedFrom = if (clampedFrom.isAfter(clampedTo)) clampedTo else clampedFrom

        _uiState.update {
            it.copy(
                rangeConstraintPreset = preset,
                minDate = minD,
                maxDate = maxD,
                selectedFromDate = updatedFrom,
                selectedToDate = clampedTo,
                singleSelectedDate = clampedSingle,
                confirmedRangeText = "${updatedFrom.format(dateFormatter)} - ${clampedTo.format(dateFormatter)}"
            )
        }
    }

    private fun confirmRange(from: LocalDate, to: LocalDate) {
        val rangeStr = "${from.format(dateFormatter)} - ${to.format(dateFormatter)}"
        _uiState.update {
            it.copy(
                selectedFromDate = from,
                selectedToDate = to,
                confirmedRangeText = rangeStr,
                showRangeDialog = false
            )
        }
        viewModelScope.launch {
            _uiEffect.send(DateWheelUiEffect.ShowToast("Confirmed Range: $rangeStr"))
        }
    }

    private fun confirmSingle(date: LocalDate) {
        val dateStr = date.format(dateFormatter)
        _uiState.update {
            it.copy(
                singleSelectedDate = date,
                confirmedSingleText = dateStr,
                showSingleDialog = false
            )
        }
        viewModelScope.launch {
            _uiEffect.send(DateWheelUiEffect.ShowToast("Confirmed Date: $dateStr"))
        }
    }
}
