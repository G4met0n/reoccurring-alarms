package com.antigravity.recurringalarms.domain.scheduler

import com.antigravity.recurringalarms.domain.model.RecurringAlarm
import java.time.ZonedDateTime

interface AlarmScheduler {
    /**
     * Schedules the next valid trigger for [alarm] after [now], or cancels any pending trigger if
     * the alarm is disabled or has no valid upcoming trigger.
     * Returns the scheduled trigger instant, or null if not scheduled.
     */
    fun schedule(alarm: RecurringAlarm, now: ZonedDateTime = ZonedDateTime.now()): ZonedDateTime?

    /**
     * Cancels any scheduled trigger for [alarmId].
     */
    fun cancel(alarmId: Long)
}
