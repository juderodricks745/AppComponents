package com.poc.appcomponents.calendar.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poc.appcomponents.calendar.data.MonthData
import com.poc.appcomponents.calendar.data.SelectionMode
import com.poc.appcomponents.calendar.util.Java7DateUtils
import java.util.Date

/**
 * Production-ready reusable Travel Calendar Date Picker composable.
 *
 * Features:
 * - Java 7-compatible Date, Calendar, SimpleDateFormat implementation.
 * - Single (One-Way) and Range (Round-Trip) selection modes.
 * - Dynamic date-wise pricing formatted in Indian Rupees (₹).
 * - Vertically scrolling months with fixed weekday header.
 * - Highlights selected departure date, return date, and range in-between.
 * - Stateless and independent of specific business logic.
 */
@Composable
fun TravelDatePicker(
    selectionMode: SelectionMode,
    departureDate: Date?,
    returnDate: Date?,
    months: List<MonthData>,
    onDateSelected: (Date) -> Unit,
    onSelectionModeChanged: (SelectionMode) -> Unit,
    onConfirmSelection: () -> Unit,
    modifier: Modifier = Modifier,
    isLoadingPrices: Boolean = false
) {
    val listState = rememberLazyListState()

    // Smooth scroll to month containing departure date on initial render
    LaunchedEffect(departureDate) {
        if (departureDate != null && months.isNotEmpty()) {
            val monthIndex = months.indexOfFirst { month ->
                month.days.any { day ->
                    day.date != null && Java7DateUtils.isSameDay(day.date, departureDate)
                }
            }
            if (monthIndex >= 0) {
                listState.animateScrollToItem(monthIndex)
            }
        }
    }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Departure & Return Header with Mode Selector
        TravelDateHeader(
            selectionMode = selectionMode,
            departureDate = departureDate,
            returnDate = returnDate,
            onSelectionModeChanged = onSelectionModeChanged
        )

        // Fixed Weekday Header (Mon-Sun)
        WeekdayHeader()

        // Loading Bar for API price updates
        if (isLoadingPrices) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Vertically Scrolling Months
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (months.isEmpty() && isLoadingPrices) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(
                        items = months,
                        key = { _, month -> "${month.year}-${month.month}" }
                    ) { _, month ->
                        CalendarMonth(
                            monthData = month,
                            departureDate = departureDate,
                            returnDate = returnDate,
                            onDateSelected = onDateSelected
                        )
                    }
                }
            }
        }

        // Bottom Confirmation Button Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shadowElevation = 8.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                val buttonText = when (selectionMode) {
                    SelectionMode.SINGLE -> {
                        if (departureDate != null) "Confirm Departure (${Java7DateUtils.formatDateShort(departureDate)})"
                        else "Select Departure Date"
                    }
                    SelectionMode.RANGE -> {
                        when {
                            departureDate != null && returnDate != null ->
                                "Confirm Flight Dates (${Java7DateUtils.formatDateShort(departureDate)} - ${Java7DateUtils.formatDateShort(returnDate)})"
                            departureDate != null -> "Select Return Date"
                            else -> "Select Travel Dates"
                        }
                    }
                }

                val isButtonEnabled = when (selectionMode) {
                    SelectionMode.SINGLE -> departureDate != null
                    SelectionMode.RANGE -> departureDate != null && returnDate != null
                }

                Button(
                    onClick = onConfirmSelection,
                    enabled = isButtonEnabled,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = buttonText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
