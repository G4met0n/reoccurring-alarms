package com.antigravity.recurringalarms.platform

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.antigravity.recurringalarms.MainActivity
import com.antigravity.recurringalarms.domain.model.RecurringAlarm
import com.antigravity.recurringalarms.domain.model.RingMode
import com.antigravity.recurringalarms.domain.scheduler.AlarmScheduler
import com.antigravity.recurringalarms.domain.scheduler.NextTriggerCalculator
import java.time.ZonedDateTime

class AndroidAlarmScheduler(
    private val context: Context
) : AlarmScheduler {

    private val alarmManager: AlarmManager?
        get() = context.getSystemService(AlarmManager::class.java)

    override fun schedule(alarm: RecurringAlarm, now: ZonedDateTime): ZonedDateTime? {
        if (!alarm.enabled || alarm.id <= 0L) {
            if (alarm.id > 0L) cancel(alarm.id)
            return null
        }

        val nextTrigger = NextTriggerCalculator.nextTriggerAfter(alarm, now)
        if (nextTrigger == null) {
            cancel(alarm.id)
            return null
        }

        val triggerMillis = nextTrigger.toInstant().toEpochMilli()
        val pendingIntent = buildTriggerPendingIntent(alarm.id, triggerMillis)
        val am = alarmManager ?: return null

        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            am.canScheduleExactAlarms()
        } else {
            true
        }

        try {
            when {
                alarm.ringMode == RingMode.ALARM && canExact -> {
                    val showIntent = PendingIntent.getActivity(
                        context,
                        alarm.id.toInt(),
                        Intent(context, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        },
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    val clockInfo = AlarmManager.AlarmClockInfo(triggerMillis, showIntent)
                    am.setAlarmClock(clockInfo, pendingIntent)
                }

                canExact -> {
                    am.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerMillis,
                        pendingIntent
                    )
                }

                else -> {
                    am.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerMillis,
                        pendingIntent
                    )
                }
            }
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerMillis,
                pendingIntent
            )
        }

        return nextTrigger
    }

    override fun cancel(alarmId: Long) {
        val am = alarmManager ?: return
        val existing = PendingIntent.getBroadcast(
            context,
            alarmId.toInt(),
            Intent(context, AlarmTriggerReceiver::class.java).apply {
                action = AlarmIntents.ACTION_TRIGGER_ALARM
            },
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (existing != null) {
            am.cancel(existing)
            existing.cancel()
        }
    }

    private fun buildTriggerPendingIntent(alarmId: Long, triggerMillis: Long): PendingIntent {
        val intent = Intent(context, AlarmTriggerReceiver::class.java).apply {
            action = AlarmIntents.ACTION_TRIGGER_ALARM
            putExtra(AlarmIntents.EXTRA_ALARM_ID, alarmId)
            putExtra(AlarmIntents.EXTRA_SCHEDULED_EPOCH_MILLIS, triggerMillis)
        }
        return PendingIntent.getBroadcast(
            context,
            alarmId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
