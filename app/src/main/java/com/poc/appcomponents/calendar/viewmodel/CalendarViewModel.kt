package com.poc.appcomponents.calendar.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poc.appcomponents.calendar.data.CalendarRepository
import com.poc.appcomponents.calendar.data.CalendarUiAction
import com.poc.appcomponents.calendar.data.CalendarUiEffect
import com.poc.appcomponents.calendar.data.CalendarUiState
import com.poc.appcomponents.calendar.data.DatePriceInfo
import com.poc.appcomponents.calendar.data.DayCellData
import com.poc.appcomponents.calendar.data.MockCalendarRepository
import com.poc.appcomponents.calendar.data.MonthData
import com.poc.appcomponents.calendar.data.SelectionMode
import com.poc.appcomponents.calendar.util.Java7DateUtils
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date

/**
 * MVI ViewModel managing Calendar Date Picker state, Java 7 date computations,
 * price fetching, and date range selection logic.
 */
class CalendarViewModel(
    private val repository: CalendarRepository = MockCalendarRepository()
) : ViewModel() {

    private val minDate: Date = Java7DateUtils.stripTime(Date())
    private val maxDate: Date = Java7DateUtils.addMonths(minDate, 12)

    private val _uiState = MutableStateFlow(
        CalendarUiState(
            minDate = minDate,
            maxDate = maxDate,
            departureDate = Java7DateUtils.addDays(minDate, 2),
            returnDate = Java7DateUtils.addDays(minDate, 7)
        )
    )
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<CalendarUiEffect>(Channel.BUFFERED)
    val uiEffect: Flow<CalendarUiEffect> = _uiEffect.receiveAsFlow()

    init {
        loadMonthsAndPrices()
    }

    fun onAction(action: CalendarUiAction) {
        when (action) {
            is CalendarUiAction.OnDateSelected -> handleDateSelected(action.date)
            is CalendarUiAction.OnSelectionModeChanged -> handleSelectionModeChanged(action.mode)
            is CalendarUiAction.OnClearSelection -> handleClearSelection()
            is CalendarUiAction.OnConfirmSelection -> handleConfirmSelection()
        }
    }

    private fun handleDateSelected(date: Date) {
        val strippedDate = Java7DateUtils.stripTime(date)
        if (Java7DateUtils.isBeforeDay(strippedDate, minDate)) return

        val currentState = _uiState.value

        when (currentState.selectionMode) {
            SelectionMode.SINGLE -> {
                _uiState.update {
                    it.copy(
                        departureDate = strippedDate,
                        returnDate = null
                    )
                }
            }
            SelectionMode.RANGE -> {
                val dep = currentState.departureDate
                val ret = currentState.returnDate

                if (dep == null || (dep != null && ret != null)) {
                    // Start new range selection
                    _uiState.update {
                        it.copy(
                            departureDate = strippedDate,
                            returnDate = null
                        )
                    }
                } else {
                    // dep != null and ret == null
                    if (Java7DateUtils.isBeforeDay(strippedDate, dep)) {
                        // Tapped date before departure -> update departure date
                        _uiState.update { it.copy(departureDate = strippedDate) }
                    } else if (Java7DateUtils.isSameDay(strippedDate, dep)) {
                        // Tapped same date -> keep departure
                    } else {
                        // Tapped date after departure -> set return date
                        _uiState.update { it.copy(returnDate = strippedDate) }
                    }
                }
            }
        }
    }

    private fun handleSelectionModeChanged(mode: SelectionMode) {
        _uiState.update {
            it.copy(
                selectionMode = mode,
                returnDate = if (mode == SelectionMode.SINGLE) null else it.returnDate
            )
        }
    }

    private fun handleClearSelection() {
        _uiState.update {
            it.copy(
                departureDate = null,
                returnDate = null
            )
        }
    }

    private fun handleConfirmSelection() {
        val currentState = _uiState.value
        val dep = currentState.departureDate ?: return
        viewModelScope.launch {
            _uiEffect.send(CalendarUiEffect.OnSelectionConfirmed(dep, currentState.returnDate))
        }
    }

    private fun loadMonthsAndPrices() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingPrices = true) }

            val prices = repository.fetchDatePrices(minDate, maxDate)

            _uiState.update {
                it.copy(
                    priceMap = prices,
                    isLoadingPrices = false
                )
            }

            rebuildMonthGrid()
        }
    }

    private fun rebuildMonthGrid() {
        val currentState = _uiState.value
        val generatedMonths = generateMonths(
            minDate = currentState.minDate,
            monthCount = 12,
            priceMap = currentState.priceMap,
            departureDate = currentState.departureDate,
            returnDate = currentState.returnDate
        )

        _uiState.update { it.copy(months = generatedMonths) }
    }

    /**
     * Generates MonthData list for 12 months ahead using Calendar.
     */
    private fun generateMonths(
        minDate: Date,
        monthCount: Int,
        priceMap: Map<String, DatePriceInfo>,
        departureDate: Date?,
        returnDate: Date?
    ): List<MonthData> {
        val monthsList = mutableListOf<MonthData>()
        val cal = Calendar.getInstance().apply { time = minDate }

        for (i in 0 until monthCount) {
            val year = cal.get(Calendar.YEAR)
            val month = cal.get(Calendar.MONTH)
            val monthTitle = Java7DateUtils.formatMonthYear(year, month)

            val days = generateDaysForMonth(cal, priceMap, minDate, departureDate, returnDate)
            monthsList.add(
                MonthData(
                    year = year,
                    month = month,
                    title = monthTitle,
                    days = days
                )
            )

            cal.add(Calendar.MONTH, 1)
        }

        return monthsList
    }

    private fun generateDaysForMonth(
        monthCal: Calendar,
        priceMap: Map<String, DatePriceInfo>,
        minDate: Date,
        departureDate: Date?,
        returnDate: Date?
    ): List<DayCellData> {
        val daysList = mutableListOf<DayCellData>()
        val cal = monthCal.clone() as Calendar
        cal.set(Calendar.DAY_OF_MONTH, 1)

        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        // Convert DAY_OF_WEEK (Sunday=1, Monday=2..Saturday=7) to Monday-first offset (Monday=0..Sunday=6)
        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val leadingPadding = (firstDayOfWeek + 5) % 7

        // Add leading empty padding cells
        for (p in 0 until leadingPadding) {
            daysList.add(
                DayCellData(
                    date = null,
                    dayOfMonth = 0,
                    isCurrentMonth = false
                )
            )
        }

        // Add month days
        val today = Java7DateUtils.stripTime(Date())
        for (day in 1..daysInMonth) {
            cal.set(Calendar.DAY_OF_MONTH, day)
            val currentDate = Java7DateUtils.stripTime(cal.time)
            val dateKey = Java7DateUtils.formatDateKey(currentDate)

            val priceInfo = priceMap[dateKey]
            val isPast = Java7DateUtils.isBeforeDay(currentDate, minDate)
            val isDisabled = isPast || (priceInfo != null && !priceInfo.isAvailable)

            val isDeparture = Java7DateUtils.isSameDay(currentDate, departureDate)
            val isReturn = Java7DateUtils.isSameDay(currentDate, returnDate)
            val isInRange = Java7DateUtils.isDateInRange(currentDate, departureDate, returnDate)
            val isToday = Java7DateUtils.isSameDay(currentDate, today)

            val priceText = if (priceInfo?.price != null && !isDisabled) {
                Java7DateUtils.formatIndianCurrency(priceInfo.price)
            } else ""

            daysList.add(
                DayCellData(
                    date = currentDate,
                    dayOfMonth = day,
                    isCurrentMonth = true,
                    isToday = isToday,
                    isDisabled = isDisabled,
                    priceText = priceText,
                    isDeparture = isDeparture,
                    isReturn = isReturn,
                    isInRange = isInRange
                )
            )
        }

        return daysList
    }
}
