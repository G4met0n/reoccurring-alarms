package com.antigravity.recurringalarms.data.local

import com.antigravity.recurringalarms.domain.model.ActiveHoursMode
import com.antigravity.recurringalarms.domain.model.IntervalUnit
import com.antigravity.recurringalarms.domain.model.RecurringAlarm
import com.antigravity.recurringalarms.domain.model.RingMode
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek

class EntityMapperTest {

    @Test
    fun dayAndHourBitmasks_roundTripAccurately() {
        val days = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.SUNDAY)
        assertEquals(days, AlarmBitmasks.maskToDays(AlarmBitmasks.daysToMask(days)))

        val hours = setOf(0, 5, 9, 12, 18, 23)
        assertEquals(hours, AlarmBitmasks.maskToHours(AlarmBitmasks.hoursToMask(hours)))

        assertEquals(emptySet<DayOfWeek>(), AlarmBitmasks.maskToDays(AlarmBitmasks.daysToMask(emptySet())))
        assertEquals(emptySet<Int>(), AlarmBitmasks.maskToHours(AlarmBitmasks.hoursToMask(emptySet())))
    }

    @Test
    fun domainToEntityAndBack_preservesAllFields() {
        val original = RecurringAlarm(
            id = 42L,
            label = "Hydrate",
            enabled = true,
            intervalValue = 2,
            intervalUnit = IntervalUnit.HOURS,
            offsetMinutes = 5,
            ringMode = RingMode.NOTIFICATION,
            vibrate = false,
            activeDays = setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY),
            activeHoursMode = ActiveHoursMode.SELECTED_HOURS,
            windowStartMinute = 8 * 60 + 30,
            windowEndMinute = 21 * 60 + 45,
            selectedHours = setOf(8, 10, 14, 20),
            skipDuringDndOrSilent = true
        )

        val roundTripped = original.toEntity().toDomain()
        assertEquals(original, roundTripped)
    }
}
