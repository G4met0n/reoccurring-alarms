package com.antigravity.recurringalarms.domain.scheduler

import com.antigravity.recurringalarms.domain.model.ActiveHoursMode
import com.antigravity.recurringalarms.domain.model.IntervalUnit
import com.antigravity.recurringalarms.domain.model.RecurringAlarm
import com.antigravity.recurringalarms.domain.model.RingMode
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object AlarmFormatters {

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.US)
    private val dayTimePattern = DateTimeFormatter.ofPattern("EEE HH:mm")

    private val weekdays = setOf(
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
        DayOfWeek.FRIDAY
    )
    private val weekends = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)

    fun formatCadence(alarm: RecurringAlarm): String {
        val unitLabel = when (alarm.intervalUnit) {
            IntervalUnit.HOURS -> "h"
            IntervalUnit.MINUTES -> "m"
        }
        val offset = String.format(Locale.US, ":%02d", alarm.normalizedOffsetMinutes)
        return when {
            alarm.intervalUnit == IntervalUnit.HOURS ->
                "Every ${alarm.intervalValue}$unitLabel at xx$offset"
            alarm.stepMinutes >= 60 ->
                "Every ${alarm.intervalValue}$unitLabel (offset $offset)"
            else ->
                "Every ${alarm.intervalValue}$unitLabel from $offset"
        }
    }

    fun formatMinuteOfDay(minuteOfDay: Int): String {
        val clamped = minuteOfDay.coerceIn(0, RecurringAlarm.MINUTES_PER_DAY - 1)
        return String.format(Locale.US, "%02d:%02d", clamped / 60, clamped % 60)
    }

    fun formatDays(days: Set<DayOfWeek>): String {
        return when {
            days.isEmpty() -> "No days selected"
            days.size == 7 -> "Every day"
            days == weekdays -> "Weekdays"
            days == weekends -> "Weekends"
            else -> DayOfWeek.entries
                .filter { it in days }
                .joinToString(", ") { shortDayName(it) }
        }
    }

    fun formatActiveHours(alarm: RecurringAlarm): String {
        return when (alarm.activeHoursMode) {
            ActiveHoursMode.ALL_DAY -> "All day"
            ActiveHoursMode.TIME_WINDOW ->
                "${formatMinuteOfDay(alarm.windowStartMinute)} – ${formatMinuteOfDay(alarm.windowEndMinute)}"
            ActiveHoursMode.SELECTED_HOURS -> {
                val sorted = alarm.selectedHours.sorted()
                when {
                    sorted.isEmpty() -> "No hours selected"
                    sorted.size == 24 -> "All 24 hours"
                    sorted.size <= 4 -> sorted.joinToString(", ") { String.format(Locale.US, "%02dh", it) }
                    else -> "${sorted.size} selected hours"
                }
            }
        }
    }

    fun formatRingMode(mode: RingMode): String = when (mode) {
        RingMode.ALARM -> "Alarm"
        RingMode.NOTIFICATION -> "Notification"
        RingMode.SILENT -> "Not at all"
    }

    fun formatNextTrigger(trigger: ZonedDateTime?, now: ZonedDateTime): String {
        if (trigger == null) return "Inactive schedule"
        val today: LocalDate = now.toLocalDate()
        val triggerDate = trigger.toLocalDate()
        return when (triggerDate) {
            today -> "Today at ${trigger.format(timeFormatter)}"
            today.plusDays(1) -> "Tomorrow at ${trigger.format(timeFormatter)}"
            else -> trigger.format(dayTimePattern.withLocale(Locale.getDefault()))
        }
    }

    fun shortDayName(day: DayOfWeek): String = when (day) {
        DayOfWeek.MONDAY -> "Mon"
        DayOfWeek.TUESDAY -> "Tue"
        DayOfWeek.WEDNESDAY -> "Wed"
        DayOfWeek.THURSDAY -> "Thu"
        DayOfWeek.FRIDAY -> "Fri"
        DayOfWeek.SATURDAY -> "Sat"
        DayOfWeek.SUNDAY -> "Sun"
    }

    fun singleLetterDay(day: DayOfWeek): String = when (day) {
        DayOfWeek.MONDAY -> "M"
        DayOfWeek.TUESDAY -> "T"
        DayOfWeek.WEDNESDAY -> "W"
        DayOfWeek.THURSDAY -> "T"
        DayOfWeek.FRIDAY -> "F"
        DayOfWeek.SATURDAY -> "S"
        DayOfWeek.SUNDAY -> "S"
    }
}
