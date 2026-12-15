package appcomponents.CalendarScreen

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.poc.appcomponents.calendar.data.DayCellData
import com.poc.appcomponents.calendar.data.MonthData
import com.poc.appcomponents.calendar.data.SelectionMode
import com.poc.appcomponents.calendar.ui.TravelDatePicker
import com.poc.appcomponents.ui.theme.AppComponentsTheme
import java.util.Date

@PreviewTest
@Preview(showBackground = true)
@Composable
fun CalendarScreenRoundTripPreviewTest() {
    val sampleDays = (1..31).map { day ->
        DayCellData(
            date = Date(),
            dayOfMonth = day,
            isCurrentMonth = true,
            isToday = day == 14,
            priceText = "₹${2000 + (day * 50)}",
            isDeparture = day == 14,
            isInRange = day in 15..20,
            isReturn = day == 21
        )
    }
    val sampleMonths = listOf(
        MonthData(year = 2025, month = 9, title = "October 2025", days = sampleDays),
        MonthData(year = 2025, month = 10, title = "November 2025", days = sampleDays)
    )

    AppComponentsTheme {
        TravelDatePicker(
            selectionMode = SelectionMode.RANGE,
            departureDate = Date(),
            returnDate = Date(),
            months = sampleMonths,
            isLoadingPrices = false,
            onDateSelected = {},
            onSelectionModeChanged = {},
            onConfirmSelection = {}
        )
    }
}

@PreviewTest
@Preview(showBackground = true)
@Composable
fun CalendarScreenSinglePreviewTest() {
    val sampleDays = (1..30).map { day ->
        DayCellData(
            date = Date(),
            dayOfMonth = day,
            isCurrentMonth = true,
            isToday = day == 10,
            priceText = "₹${1800 + (day * 40)}",
            isDeparture = day == 10,
            isInRange = false,
            isReturn = false
        )
    }
    val sampleMonths = listOf(
        MonthData(year = 2025, month = 9, title = "October 2025", days = sampleDays)
    )

    AppComponentsTheme {
        TravelDatePicker(
            selectionMode = SelectionMode.SINGLE,
            departureDate = Date(),
            returnDate = null,
            months = sampleMonths,
            isLoadingPrices = false,
            onDateSelected = {},
            onSelectionModeChanged = {},
            onConfirmSelection = {}
        )
    }
}
