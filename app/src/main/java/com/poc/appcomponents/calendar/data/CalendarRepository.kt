package com.poc.appcomponents.calendar.data

import com.poc.appcomponents.calendar.util.Java7DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Date
import kotlin.random.Random

/**
 * Interface for fetching date-wise pricing for travel bookings.
 */
interface CalendarRepository {
    suspend fun fetchDatePrices(startDate: Date, endDate: Date): Map<String, DatePriceInfo>
}

/**
 * Mock implementation generating realistic flight/train ticket prices.
 */
class MockCalendarRepository : CalendarRepository {

    override suspend fun fetchDatePrices(startDate: Date, endDate: Date): Map<String, DatePriceInfo> = withContext(Dispatchers.IO) {
        delay(600) // Simulate network latency

        val priceMap = mutableMapOf<String, DatePriceInfo>()
        val cal = Calendar.getInstance().apply { time = startDate }
        val endCal = Calendar.getInstance().apply { time = endDate }

        val random = Random(42) // Fixed seed for reproducible sample pricing

        while (!cal.after(endCal)) {
            val currentDate = cal.time
            val dateKey = Java7DateUtils.formatDateKey(currentDate)
            val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)

            // Weekend prices higher than weekday prices
            val basePrice = if (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY) {
                3499L + random.nextInt(0, 1500)
            } else {
                1850L + random.nextInt(0, 1000)
            }

            // Mark some dates as unavailable or missing price for realistic variation
            val isAvailable = random.nextInt(100) > 5

            priceMap[dateKey] = DatePriceInfo(
                date = currentDate,
                price = if (isAvailable) basePrice else null,
                isAvailable = isAvailable
            )

            cal.add(Calendar.DAY_OF_MONTH, 1)
        }

        return@withContext priceMap
    }
}
