package com.poc.appcomponents.calendar.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.poc.appcomponents.calendar.data.DayCellData
import com.poc.appcomponents.calendar.data.MonthData
import java.util.Date

/**
 * Calendar Month Composable displaying month title and 7-column grid of Day cells.
 */
@Composable
fun CalendarMonth(
    monthData: MonthData,
    departureDate: Date?,
    returnDate: Date?,
    onDateSelected: (Date) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        // Month Title (e.g., "October 2025")
        Text(
            text = monthData.title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(4.dp))

        // 7-Column Grid Layout
        val days = monthData.days
        val rowCount = (days.size + 6) / 7

        for (rowIndex in 0 until rowCount) {
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                for (colIndex in 0 until 7) {
                    val index = rowIndex * 7 + colIndex
                    val dayCell: DayCellData? = days.getOrNull(index)

                    if (dayCell != null) {
                        CalendarDayCell(
                            cell = dayCell,
                            departureDate = departureDate,
                            returnDate = returnDate,
                            onClick = {
                                dayCell.date?.let { onDateSelected(it) }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
