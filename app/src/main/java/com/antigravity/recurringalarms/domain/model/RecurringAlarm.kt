package com.antigravity.recurringalarms.domain.model

import java.time.DayOfWeek

data class RecurringAlarm(
    val id: Long = 0L,
    val label: String = "",
    val enabled: Boolean = true,
    val intervalValue: Int = 1,
    val intervalUnit: IntervalUnit = IntervalUnit.HOURS,
    val offsetMinutes: Int = 0,
    val ringMode: RingMode = RingMode.ALARM,
    val vibrate: Boolean = true,
    val activeDays: Set<DayOfWeek> = DayOfWeek.entries.toSet(),
    val activeHoursMode: ActiveHoursMode = ActiveHoursMode.ALL_DAY,
    val windowStartMinute: Int = 8 * 60,
    val windowEndMinute: Int = 22 * 60,
    val selectedHours: Set<Int> = (0..23).toSet(),
    val skipDuringDndOrSilent: Boolean = false
) {
    val stepMinutes: Int
        get() {
            val raw = when (intervalUnit) {
                IntervalUnit.MINUTES -> intervalValue
                IntervalUnit.HOURS -> intervalValue * 60
            }
            return raw.coerceIn(1, MINUTES_PER_DAY)
        }

    val normalizedOffsetMinutes: Int
        get() = offsetMinutes.coerceIn(0, 59)

    companion object {
        const val MINUTES_PER_DAY = 24 * 60
    }
}
