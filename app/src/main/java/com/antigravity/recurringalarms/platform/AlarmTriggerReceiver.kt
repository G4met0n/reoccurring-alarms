package com.antigravity.recurringalarms.platform

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.antigravity.recurringalarms.RecurringAlarmsApp
import com.antigravity.recurringalarms.domain.model.RingMode
import com.antigravity.recurringalarms.domain.scheduler.AlarmFormatters
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

class AlarmTriggerReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != AlarmIntents.ACTION_TRIGGER_ALARM) return
        val alarmId = intent.getLongExtra(AlarmIntents.EXTRA_ALARM_ID, -1L)
        if (alarmId <= 0L) return

        val scheduledEpochMillis = intent.getLongExtra(AlarmIntents.EXTRA_SCHEDULED_EPOCH_MILLIS, 0L)
        val pendingResult = goAsync()
        val app = context.applicationContext as RecurringAlarmsApp

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val alarm = app.repository.getById(alarmId) ?: return@launch
                if (!alarm.enabled) return@launch

                // Use max(now, scheduledTime) so sub-second early delivery never double-fires the same minute
                val now = ZonedDateTime.now()
                val referenceTime = if (scheduledEpochMillis > 0L) {
                    val scheduledZdt = ZonedDateTime.ofInstant(
                        Instant.ofEpochMilli(scheduledEpochMillis),
                        ZoneId.systemDefault()
                    )
                    if (scheduledZdt.isAfter(now)) scheduledZdt else now
                } else {
                    now
                }

                // Always chain the next recurring occurrence first so the schedule never drops
                app.scheduler.schedule(alarm, referenceTime)

                // Respect per-alarm DND / Silent suppression toggle
                if (alarm.skipDuringDndOrSilent && app.dndSilentChecker.shouldSuppress()) {
                    return@launch
                }

                when (alarm.ringMode) {
                    RingMode.ALARM -> {
                        val serviceIntent = Intent(context, AlarmRingingService::class.java).apply {
                            putExtra(AlarmIntents.EXTRA_ALARM_ID, alarm.id)
                            putExtra(AlarmIntents.EXTRA_ALARM_LABEL, alarm.label)
                            putExtra(AlarmIntents.EXTRA_ALARM_CADENCE, AlarmFormatters.formatCadence(alarm))
                            putExtra(AlarmIntents.EXTRA_VIBRATE, alarm.vibrate)
                        }
                        ContextCompat.startForegroundService(context, serviceIntent)
                    }

                    RingMode.NOTIFICATION -> {
                        NotificationHelper.postReminderNotification(context, alarm, silent = false)
                        if (alarm.vibrate) {
                            app.vibrationHelper.vibrateNotificationPulse()
                        }
                    }

                    RingMode.SILENT -> {
                        if (alarm.vibrate) {
                            app.vibrationHelper.vibrateNotificationPulse()
                            NotificationHelper.postReminderNotification(context, alarm, silent = true)
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
