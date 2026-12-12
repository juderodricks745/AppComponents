package com.poc.appcomponents.calendar.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Strict Java 7-compatible Date Utilities using java.util.Date, Calendar, and SimpleDateFormat.
 */
object Java7DateUtils {

    /**
     * Strips time component (hours, minutes, seconds, milliseconds) from a Date.
     */
    fun stripTime(date: Date): Date {
        val cal = Calendar.getInstance()
        cal.time = date
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.time
    }

    /**
     * Checks if two dates fall on the exact same day.
     */
    fun isSameDay(date1: Date?, date2: Date?): Boolean {
        if (date1 == null || date2 == null) return false
        val cal1 = Calendar.getInstance().apply { time = date1 }
        val cal2 = Calendar.getInstance().apply { time = date2 }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    /**
     * Checks if date1 is strictly before date2 (ignoring time).
     */
    fun isBeforeDay(date1: Date, date2: Date): Boolean {
        return stripTime(date1).before(stripTime(date2))
    }

    /**
     * Checks if date1 is strictly after date2 (ignoring time).
     */
    fun isAfterDay(date1: Date, date2: Date): Boolean {
        return stripTime(date1).after(stripTime(date2))
    }

    /**
     * Checks if date falls strictly between start and end dates (exclusive of bounds).
     */
    fun isDateInRange(date: Date, startDate: Date?, endDate: Date?): Boolean {
        if (startDate == null || endDate == null) return false
        val d = stripTime(date)
        val start = stripTime(startDate)
        val end = stripTime(endDate)
        return d.after(start) && d.before(end)
    }

    /**
     * Adds specified number of days to a Date.
     */
    fun addDays(date: Date, days: Int): Date {
        val cal = Calendar.getInstance().apply { time = date }
        cal.add(Calendar.DAY_OF_MONTH, days)
        return cal.time
    }

    /**
     * Adds specified number of months to a Date.
     */
    fun addMonths(date: Date, months: Int): Date {
        val cal = Calendar.getInstance().apply { time = date }
        cal.add(Calendar.MONTH, months)
        return cal.time
    }

    /**
     * Formats Date to readable string (e.g. "Mon, 14 Oct").
     */
    fun formatDateShort(date: Date?): String {
        if (date == null) return "Select Date"
        val sdf = SimpleDateFormat("EEE, d MMM", Locale.getDefault())
        return sdf.format(date)
    }

    /**
     * Formats Month and Year (e.g. "October 2025").
     */
    fun formatMonthYear(year: Int, month: Int): String {
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, month)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val sdf = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        return sdf.format(cal.time)
    }

    /**
     * Formats date key for map lookup (e.g. "2025-10-14").
     */
    fun formatDateKey(date: Date): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(date)
    }

    /**
     * Formats Indian Rupee currency (e.g. ₹2,499).
     */
    fun formatIndianCurrency(amount: Long?): String {
        if (amount == null) return ""
        val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
        formatter.maximumFractionDigits = 0
        return formatter.format(amount)
    }
}
