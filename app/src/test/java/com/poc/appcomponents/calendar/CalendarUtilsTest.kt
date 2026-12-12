package com.poc.appcomponents.calendar

import com.poc.appcomponents.calendar.util.Java7DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

/**
 * Comprehensive Unit Tests for Java 7-compatible Calendar date utilities and selection logic.
 */
class CalendarUtilsTest {

    @Test
    fun testStripTime_resetsTimeComponentsToZero() {
        val cal = Calendar.getInstance()
        cal.set(2025, Calendar.OCTOBER, 14, 15, 45, 30)
        val dateWithTime = cal.time

        val stripped = Java7DateUtils.stripTime(dateWithTime)
        val strippedCal = Calendar.getInstance().apply { time = stripped }

        assertEquals(2025, strippedCal.get(Calendar.YEAR))
        assertEquals(Calendar.OCTOBER, strippedCal.get(Calendar.MONTH))
        assertEquals(14, strippedCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(0, strippedCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, strippedCal.get(Calendar.MINUTE))
        assertEquals(0, strippedCal.get(Calendar.SECOND))
        assertEquals(0, strippedCal.get(Calendar.MILLISECOND))
    }

    @Test
    fun testIsSameDay_sameDayDifferentTimes_returnsTrue() {
        val cal1 = Calendar.getInstance().apply { set(2025, Calendar.OCTOBER, 14, 9, 0, 0) }
        val cal2 = Calendar.getInstance().apply { set(2025, Calendar.OCTOBER, 14, 21, 30, 0) }

        assertTrue(Java7DateUtils.isSameDay(cal1.time, cal2.time))
    }

    @Test
    fun testIsSameDay_differentDays_returnsFalse() {
        val cal1 = Calendar.getInstance().apply { set(2025, Calendar.OCTOBER, 14, 10, 0, 0) }
        val cal2 = Calendar.getInstance().apply { set(2025, Calendar.OCTOBER, 15, 10, 0, 0) }

        assertFalse(Java7DateUtils.isSameDay(cal1.time, cal2.time))
    }

    @Test
    fun testIsBeforeDay_dateBefore_returnsTrue() {
        val date1 = Calendar.getInstance().apply { set(2025, Calendar.OCTOBER, 10) }.time
        val date2 = Calendar.getInstance().apply { set(2025, Calendar.OCTOBER, 14) }.time

        assertTrue(Java7DateUtils.isBeforeDay(date1, date2))
        assertFalse(Java7DateUtils.isBeforeDay(date2, date1))
    }

    @Test
    fun testIsDateInRange_dateInsideRange_returnsTrue() {
        val start = Calendar.getInstance().apply { set(2025, Calendar.OCTOBER, 10) }.time
        val target = Calendar.getInstance().apply { set(2025, Calendar.OCTOBER, 12) }.time
        val end = Calendar.getInstance().apply { set(2025, Calendar.OCTOBER, 15) }.time

        assertTrue(Java7DateUtils.isDateInRange(target, start, end))
    }

    @Test
    fun testLeapYear_february29DaysIn2028() {
        val cal = Calendar.getInstance().apply { set(2028, Calendar.FEBRUARY, 1) }
        val daysInFeb2028 = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        assertEquals(29, daysInFeb2028)
    }

    @Test
    fun testAddDays_crossesMonthBoundaryCorrectly() {
        val start = Calendar.getInstance().apply { set(2025, Calendar.OCTOBER, 30) }.time
        val result = Java7DateUtils.addDays(start, 3)

        val resultCal = Calendar.getInstance().apply { time = result }
        assertEquals(Calendar.NOVEMBER, resultCal.get(Calendar.MONTH))
        assertEquals(2, resultCal.get(Calendar.DAY_OF_MONTH))
    }
}
