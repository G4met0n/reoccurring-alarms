package com.antigravity.recurringalarms.domain.scheduler

import com.antigravity.recurringalarms.domain.model.ActiveHoursMode
import com.antigravity.recurringalarms.domain.model.RecurringAlarm
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime

/**
 * Pure, deterministic schedule engine for recurring alarms.
 * Computes exact next trigger instants respecting interval cadence, minute offsets,
 * active days of week, active hours (all day, time window including overnight, or selected hours),
 * and local timezone/DST rules.
 */
object NextTriggerCalculator {

    private const val MAX_LOOKAHEAD_DAYS = 8
    private const val MINUTES_PER_DAY = RecurringAlarm.MINUTES_PER_DAY

    /**
     * Returns the earliest [ZonedDateTime] strictly after [now] that satisfies all rules of [alarm],
     * or null if the alarm cannot fire (e.g. no active days or empty selected hours).
     */
    fun nextTriggerAfter(
        alarm: RecurringAlarm,
        now: ZonedDateTime
    ): ZonedDateTime? {
        return upcomingTriggers(alarm = alarm, from = now, count = 1).firstOrNull()
    }

    /**
     * Computes up to [count] upcoming triggers strictly after [from].
     */
    fun upcomingTriggers(
        alarm: RecurringAlarm,
        from: ZonedDateTime,
        count: Int
    ): List<ZonedDateTime> {
        if (count <= 0) return emptyList()
        if (alarm.activeDays.isEmpty()) return emptyList()
        if (alarm.activeHoursMode == ActiveHoursMode.SELECTED_HOURS && alarm.selectedHours.isEmpty()) {
            return emptyList()
        }

        val step = alarm.stepMinutes
        val offset = alarm.normalizedOffsetMinutes
        val baseHour = resolveAnchorHour(alarm)
        val firstMinuteOfDay = (baseHour * 60 + offset) % step

        val zone = from.zone
        val startDate = from.toLocalDate()
        val results = ArrayList<ZonedDateTime>(count)

        for (dayOffset in 0..MAX_LOOKAHEAD_DAYS) {
            val date = startDate.plusDays(dayOffset.toLong())
            if (date.dayOfWeek !in alarm.activeDays) continue

            var minuteOfDay = firstMinuteOfDay
            while (minuteOfDay < MINUTES_PER_DAY) {
                if (isMinuteAllowed(alarm, minuteOfDay)) {
                    val candidateTime = LocalTime.of(minuteOfDay / 60, minuteOfDay % 60)
                    val candidateZdt = ZonedDateTime.of(date, candidateTime, zone)
                    if (candidateZdt.isAfter(from)) {
                        results.add(candidateZdt)
                        if (results.size >= count) return results
                    }
                }
                minuteOfDay += step
            }
        }

        // If user asked for many upcoming triggers spanning > 1 week, continue advancing week-by-week
        if (results.size < count && results.isNotEmpty()) {
            var cursor = results.last()
            var safetyIterations = 0
            while (results.size < count && safetyIterations < count * 8) {
                safetyIterations++
                val next = findNextSingle(alarm, cursor, step, firstMinuteOfDay) ?: break
                results.add(next)
                cursor = next
            }
        }

        return results
    }

    private fun findNextSingle(
        alarm: RecurringAlarm,
        after: ZonedDateTime,
        step: Int,
        firstMinuteOfDay: Int
    ): ZonedDateTime? {
        val zone = after.zone
        val startDate = after.toLocalDate()
        for (dayOffset in 0..MAX_LOOKAHEAD_DAYS) {
            val date: LocalDate = startDate.plusDays(dayOffset.toLong())
            if (date.dayOfWeek !in alarm.activeDays) continue

            var minuteOfDay = firstMinuteOfDay
            while (minuteOfDay < MINUTES_PER_DAY) {
                if (isMinuteAllowed(alarm, minuteOfDay)) {
                    val candidateTime = LocalTime.of(minuteOfDay / 60, minuteOfDay % 60)
                    val candidateZdt = ZonedDateTime.of(date, candidateTime, zone)
                    if (candidateZdt.isAfter(after)) {
                        return candidateZdt
                    }
                }
                minuteOfDay += step
            }
        }
        return null
    }

    private fun resolveAnchorHour(alarm: RecurringAlarm): Int {
        return when (alarm.activeHoursMode) {
            ActiveHoursMode.ALL_DAY -> 0
            ActiveHoursMode.TIME_WINDOW -> alarm.windowStartMinute.coerceIn(0, MINUTES_PER_DAY - 1) / 60
            ActiveHoursMode.SELECTED_HOURS -> (alarm.selectedHours.minOrNull() ?: 0).coerceIn(0, 23)
        }
    }

    internal fun isMinuteAllowed(alarm: RecurringAlarm, minuteOfDay: Int): Boolean {
        return when (alarm.activeHoursMode) {
            ActiveHoursMode.ALL_DAY -> true
            ActiveHoursMode.TIME_WINDOW -> {
                val start = alarm.windowStartMinute.coerceIn(0, MINUTES_PER_DAY - 1)
                val end = alarm.windowEndMinute.coerceIn(0, MINUTES_PER_DAY - 1)
                if (start <= end) {
                    minuteOfDay in start..end
                } else {
                    // Overnight window, e.g. 22:00 - 06:00
                    minuteOfDay >= start || minuteOfDay <= end
                }
            }
            ActiveHoursMode.SELECTED_HOURS -> {
                val hour = minuteOfDay / 60
                hour in alarm.selectedHours
            }
        }
    }
}
