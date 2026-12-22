package com.antigravity.recurringalarms.platform

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.antigravity.recurringalarms.MainActivity
import com.antigravity.recurringalarms.R
import com.antigravity.recurringalarms.domain.model.RecurringAlarm
import com.antigravity.recurringalarms.domain.scheduler.AlarmFormatters

object NotificationHelper {
    const val CHANNEL_ALARM = "pulse_alarm_ringing_v1"
    const val CHANNEL_NOTIFICATION = "pulse_recurring_notification_v1"
    const val CHANNEL_SILENT = "pulse_silent_reminder_v1"

    const val FOREGROUND_ALARM_NOTIF_ID = 40001

    fun ensureChannels(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return

        val alarmChannel = NotificationChannel(
            CHANNEL_ALARM,
            "Recurring Alarms",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Full-screen looping alarms"
            setSound(null, null)
            enableVibration(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setBypassDnd(true)
        }

        val notifSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val notifAudioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val notifChannel = NotificationChannel(
            CHANNEL_NOTIFICATION,
            "Recurring Notifications",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Standard recurring reminder notifications"
            setSound(notifSound, notifAudioAttrs)
            enableVibration(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }

        val silentChannel = NotificationChannel(
            CHANNEL_SILENT,
            "Silent Reminders",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Silent/vibration-only recurring reminders"
            setSound(null, null)
            enableVibration(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }

        nm.createNotificationChannels(listOf(alarmChannel, notifChannel, silentChannel))
    }

    fun buildRingingAlarmNotification(
        context: Context,
        alarmId: Long,
        label: String,
        cadence: String
    ): Notification {
        ensureChannels(context)

        val fullScreenIntent = Intent(context, AlarmRingingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION
            putExtra(AlarmIntents.EXTRA_ALARM_ID, alarmId)
            putExtra(AlarmIntents.EXTRA_ALARM_LABEL, label)
            putExtra(AlarmIntents.EXTRA_ALARM_CADENCE, cadence)
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            alarmId.toInt(),
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val dismissIntent = Intent(context, AlarmRingingService::class.java).apply {
            action = AlarmIntents.ACTION_DISMISS_ALARM
            putExtra(AlarmIntents.EXTRA_ALARM_ID, alarmId)
        }
        val dismissPendingIntent = PendingIntent.getService(
            context,
            alarmId.toInt() + 100_000,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = label.ifBlank { "Recurring Alarm" }
        return NotificationCompat.Builder(context, CHANNEL_ALARM)
            .setSmallIcon(R.drawable.ic_alarm_notif)
            .setContentTitle(title)
            .setContentText(cadence)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setContentIntent(fullScreenPendingIntent)
            .addAction(0, "Dismiss", dismissPendingIntent)
            .build()
    }

    fun postReminderNotification(
        context: Context,
        alarm: RecurringAlarm,
        silent: Boolean
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            alarm.id.toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = alarm.label.ifBlank { if (silent) "Silent Reminder" else "Recurring Reminder" }
        val cadence = AlarmFormatters.formatCadence(alarm)
        val channelId = if (silent) CHANNEL_SILENT else CHANNEL_NOTIFICATION

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_alarm_notif)
            .setContentTitle(title)
            .setContentText(cadence)
            .setPriority(if (silent) NotificationCompat.PRIORITY_LOW else NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setSilent(silent)
            .setContentIntent(contentPendingIntent)
            .build()

        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        nm.notify(alarm.id.toInt() + 10_000, notification)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }
}
