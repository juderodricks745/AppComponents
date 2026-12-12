package com.poc.appcomponents.datewheel.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import java.time.LocalDate
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

/**
 * 3-Wheel Date Picker composable rendering Month, Day, and Year wheels side by side.
 * Dynamic range bounding enforces that selection remains within minDate..maxDate.
 * Automatically adjusts day of month when month or year changes (e.g. Feb leap year handling).
 */
@Composable
fun DateWheelPicker(
    date: LocalDate,
    onDateChanged: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    minDate: LocalDate = LocalDate.of(2020, 1, 1),
    maxDate: LocalDate = LocalDate.of(2035, 12, 31)
) {
    // 1. Ensure date is clamped within minDate..maxDate
    val clampedDate = remember(date, minDate, maxDate) {
        clampLocalDate(date, minDate, maxDate)
    }

    // 2. Years list restricted to minDate.year..maxDate.year
    val years = remember(minDate, maxDate) {
        (minDate.year..maxDate.year).toList()
    }

    // 3. Months list restricted for min and max years
    val availableMonths = remember(clampedDate.year, minDate, maxDate) {
        val minM = if (clampedDate.year == minDate.year) minDate.monthValue else 1
        val maxM = if (clampedDate.year == maxDate.year) maxDate.monthValue else 12
        (minM..maxM).toList()
    }

    // 4. Days list restricted for min and max month/year
    val availableDays = remember(clampedDate.year, clampedDate.monthValue, minDate, maxDate) {
        val maxDaysInMonth = LocalDate.of(clampedDate.year, clampedDate.monthValue, 1).lengthOfMonth()
        val minD = if (clampedDate.year == minDate.year && clampedDate.monthValue == minDate.monthValue) minDate.dayOfMonth else 1
        val maxD = if (clampedDate.year == maxDate.year && clampedDate.monthValue == maxDate.monthValue) maxDate.dayOfMonth else maxDaysInMonth
        (minD..maxD).toList()
    }

    Row(
        modifier = modifier.fillMaxWidth()
    ) {
        // Month Wheel
        SingleWheelPicker(
            items = availableMonths,
            selectedItem = clampedDate.monthValue.coerceIn(availableMonths.first(), availableMonths.last()),
            onItemSelected = { newMonth ->
                val newDate = clampLocalDate(
                    LocalDate.of(clampedDate.year, newMonth, clampedDate.dayOfMonth.coerceIn(1, 28)),
                    minDate,
                    maxDate
                )
                onDateChanged(newDate)
            },
            itemLabel = { m -> Month.of(m).getDisplayName(TextStyle.SHORT, Locale.US) },
            modifier = Modifier.weight(1.2f)
        )

        // Day Wheel
        SingleWheelPicker(
            items = availableDays,
            selectedItem = clampedDate.dayOfMonth.coerceIn(availableDays.first(), availableDays.last()),
            onItemSelected = { newDay ->
                val newDate = clampLocalDate(
                    LocalDate.of(clampedDate.year, clampedDate.monthValue, newDay),
                    minDate,
                    maxDate
                )
                onDateChanged(newDate)
            },
            itemLabel = { d -> String.format(Locale.US, "%02d", d) },
            modifier = Modifier.weight(1.0f)
        )

        // Year Wheel
        SingleWheelPicker(
            items = years,
            selectedItem = clampedDate.year.coerceIn(years.first(), years.last()),
            onItemSelected = { newYear ->
                val newDate = clampLocalDate(
                    LocalDate.of(newYear, clampedDate.monthValue, clampedDate.dayOfMonth.coerceIn(1, 28)),
                    minDate,
                    maxDate
                )
                onDateChanged(newDate)
            },
            itemLabel = { y -> y.toString() },
            modifier = Modifier.weight(1.2f)
        )
    }
}

/**
 * Clamps a LocalDate to strictly stay within minDate..maxDate.
 */
fun clampLocalDate(date: LocalDate, minDate: LocalDate, maxDate: LocalDate): LocalDate {
    return when {
        date.isBefore(minDate) -> minDate
        date.isAfter(maxDate) -> maxDate
        else -> {
            val maxDaysInMonth = LocalDate.of(date.year, date.monthValue, 1).lengthOfMonth()
            if (date.dayOfMonth > maxDaysInMonth) {
                LocalDate.of(date.year, date.monthValue, maxDaysInMonth)
            } else {
                date
            }
        }
    }
}
