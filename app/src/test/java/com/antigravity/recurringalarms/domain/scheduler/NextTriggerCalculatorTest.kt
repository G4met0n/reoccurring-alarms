package com.antigravity.recurringalarms.domain.scheduler

import com.antigravity.recurringalarms.domain.model.ActiveHoursMode
import com.antigravity.recurringalarms.domain.model.IntervalUnit
import com.antigravity.recurringalarms.domain.model.RecurringAlarm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.DayOfWeek
import java.time.ZoneId
import java.time.ZonedDateTime

class NextTriggerCalculatorTest {

    private val zone: ZoneId = ZoneId.of("UTC")

    private fun zdt(year: Int, month: Int, day: Int, hour: Int, minute: Int, second: Int = 0): ZonedDateTime =
        ZonedDateTime.of(year, month, day, hour, minute, second, 0, zone)

    @Test
    fun defaultAlarm_startsAtTopOfHour() {
        val defaultAlarm = RecurringAlarm()
        assertEquals(0, defaultAlarm.offsetMinutes)
        assertEquals(
            zdt(2026, 12, 22, 14, 0),
            NextTriggerCalculator.nextTriggerAfter(defaultAlarm, zdt(2026, 12, 22, 13, 15))
        )
    }

    @Test
    fun hourlyAtMinuteFive_advancesWithinSameHourAndAcrossMidnight() {
        val alarm = RecurringAlarm(
            intervalValue = 1,
            intervalUnit = IntervalUnit.HOURS,
            offsetMinutes = 5,
            activeHoursMode = ActiveHoursMode.ALL_DAY
        )

        // 13:02 -> 13:05
        assertEquals(
            zdt(2026, 12, 22, 13, 5),
            NextTriggerCalculator.nextTriggerAfter(alarm, zdt(2026, 12, 22, 13, 2))
        )

        // Exact firing second 13:05:00 -> strictly advances to 14:05:00
        assertEquals(
            zdt(2026, 12, 22, 14, 5),
            NextTriggerCalculator.nextTriggerAfter(alarm, zdt(2026, 12, 22, 13, 5, 0))
        )

        // Day rollover: 23:10 -> next day 00:05
        assertEquals(
            zdt(2026, 12, 23, 0, 5),
            NextTriggerCalculator.nextTriggerAfter(alarm, zdt(2026, 12, 22, 23, 10))
        )
    }

    @Test
    fun subHourInterval_every20MinutesAtOffsetFive() {
        val alarm = RecurringAlarm(
            intervalValue = 20,
            intervalUnit = IntervalUnit.MINUTES,
            offsetMinutes = 5,
            activeHoursMode = ActiveHoursMode.ALL_DAY
        )

        val triggers = NextTriggerCalculator.upcomingTriggers(
            alarm = alarm,
            from = zdt(2026, 12, 22, 10, 0),
            count = 4
        )

        assertEquals(
            listOf(
                zdt(2026, 12, 22, 10, 5),
                zdt(2026, 12, 22, 10, 25),
                zdt(2026, 12, 22, 10, 45),
                zdt(2026, 12, 22, 11, 5)
            ),
            triggers
        )
    }

    @Test
    fun timeWindowDaytime_skipsHoursOutsideWindow() {
        val alarm = RecurringAlarm(
            intervalValue = 1,
            intervalUnit = IntervalUnit.HOURS,
            offsetMinutes = 15,
            activeHoursMode = ActiveHoursMode.TIME_WINDOW,
            windowStartMinute = 9 * 60,
            windowEndMinute = 17 * 60
        )

        // After 16:15 (since 17:15 > 17:00) -> next morning 09:15
        assertEquals(
            zdt(2026, 12, 23, 9, 15),
            NextTriggerCalculator.nextTriggerAfter(alarm, zdt(2026, 12, 22, 16, 30))
        )
    }

    @Test
    fun timeWindowOvernight_handlesMidnightCrossing() {
        val alarm = RecurringAlarm(
            intervalValue = 2,
            intervalUnit = IntervalUnit.HOURS,
            offsetMinutes = 0,
            activeHoursMode = ActiveHoursMode.TIME_WINDOW,
            windowStartMinute = 22 * 60,
            windowEndMinute = 6 * 60
        )

        val triggers = NextTriggerCalculator.upcomingTriggers(
            alarm = alarm,
            from = zdt(2026, 12, 22, 21, 0),
            count = 5
        )

        assertEquals(
            listOf(
                zdt(2026, 12, 22, 22, 0),
                zdt(2026, 12, 23, 0, 0),
                zdt(2026, 12, 23, 2, 0),
                zdt(2026, 12, 23, 4, 0),
                zdt(2026, 12, 23, 6, 0)
            ),
            triggers
        )
    }

    @Test
    fun selectedHoursGrid_firesOnlyInChosenHours() {
        val alarm = RecurringAlarm(
            intervalValue = 1,
            intervalUnit = IntervalUnit.HOURS,
            offsetMinutes = 5,
            activeHoursMode = ActiveHoursMode.SELECTED_HOURS,
            selectedHours = setOf(9, 12, 18)
        )

        val triggers = NextTriggerCalculator.upcomingTriggers(
            alarm = alarm,
            from = zdt(2026, 12, 22, 8, 0),
            count = 4
        )

        assertEquals(
            listOf(
                zdt(2026, 12, 22, 9, 5),
                zdt(2026, 12, 22, 12, 5),
                zdt(2026, 12, 22, 18, 5),
                zdt(2026, 12, 23, 9, 5)
            ),
            triggers
        )
    }

    @Test
    fun weekdayFilter_skipsWeekendToMonday() {
        // 2026-12-25 is a Friday
        val alarm = RecurringAlarm(
            intervalValue = 1,
            intervalUnit = IntervalUnit.HOURS,
            offsetMinutes = 5,
            activeDays = setOf(
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY
            ),
            activeHoursMode = ActiveHoursMode.TIME_WINDOW,
            windowStartMinute = 8 * 60,
            windowEndMinute = 17 * 60
        )

        // Friday 17:10 -> skips Sat Dec 26 & Sun Dec 27 -> Monday Dec 28 at 08:05
        assertEquals(
            zdt(2026, 12, 28, 8, 5),
            NextTriggerCalculator.nextTriggerAfter(alarm, zdt(2026, 12, 25, 17, 10))
        )
    }

    @Test
    fun emptyDaysOrEmptySelectedHours_returnsNull() {
        val noDays = RecurringAlarm(activeDays = emptySet())
        assertNull(NextTriggerCalculator.nextTriggerAfter(noDays, zdt(2026, 12, 22, 12, 0)))

        val noHours = RecurringAlarm(
            activeHoursMode = ActiveHoursMode.SELECTED_HOURS,
            selectedHours = emptySet()
        )
        assertNull(NextTriggerCalculator.nextTriggerAfter(noHours, zdt(2026, 12, 22, 12, 0)))
    }
}
