package com.antigravity.recurringalarms.platform

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import com.antigravity.recurringalarms.RecurringAlarmsApp

class AlarmRingingService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private val autoStopHandler = Handler(Looper.getMainLooper())
    private val autoStopRunnable = Runnable { stopAlarmAndSelf() }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == AlarmIntents.ACTION_DISMISS_ALARM) {
            stopAlarmAndSelf()
            return START_NOT_STICKY
        }

        val alarmId = intent?.getLongExtra(AlarmIntents.EXTRA_ALARM_ID, 0L) ?: 0L
        val label = intent?.getStringExtra(AlarmIntents.EXTRA_ALARM_LABEL).orEmpty()
        val cadence = intent?.getStringExtra(AlarmIntents.EXTRA_ALARM_CADENCE).orEmpty()
        val vibrate = intent?.getBooleanExtra(AlarmIntents.EXTRA_VIBRATE, true) ?: true

        val notification = NotificationHelper.buildRingingAlarmNotification(
            context = this,
            alarmId = alarmId,
            label = label,
            cadence = cadence
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NotificationHelper.FOREGROUND_ALARM_NOTIF_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NotificationHelper.FOREGROUND_ALARM_NOTIF_ID, notification)
        }

        acquireWakeLock()
        startAlarmAudio()
        val vibrationHelper = (application as RecurringAlarmsApp).vibrationHelper
        if (vibrate) {
            vibrationHelper.startAlarmVibration()
        } else {
            vibrationHelper.stop()
        }

        autoStopHandler.removeCallbacks(autoStopRunnable)
        autoStopHandler.postDelayed(autoStopRunnable, AUTO_STOP_TIMEOUT_MS)

        return START_NOT_STICKY
    }

    private fun acquireWakeLock() {
        releaseWakeLock()
        val pm = getSystemService(PowerManager::class.java) ?: return
        wakeLock = pm.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "PulseAlarm::AlarmRingingWakeLock"
        ).apply {
            setReferenceCounted(false)
            acquire(AUTO_STOP_TIMEOUT_MS)
        }
    }

    private fun startAlarmAudio() {
        stopAlarmAudio()
        val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ?: return

        runCatching {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(this@AlarmRingingService, alarmUri)
                isLooping = true
                prepare()
                start()
            }
            mediaPlayer = player
        }
    }

    private fun stopAlarmAudio() {
        mediaPlayer?.let { player ->
            runCatching {
                if (player.isPlaying) player.stop()
                player.release()
            }
        }
        mediaPlayer = null
    }

    private fun releaseWakeLock() {
        wakeLock?.let { wl ->
            runCatching {
                if (wl.isHeld) wl.release()
            }
        }
        wakeLock = null
    }

    private fun stopAlarmAndSelf() {
        autoStopHandler.removeCallbacks(autoStopRunnable)
        stopAlarmAudio()
        (application as RecurringAlarmsApp).vibrationHelper.stop()
        releaseWakeLock()
        sendBroadcast(
            Intent(AlarmIntents.ACTION_ALARM_DISMISSED).setPackage(packageName)
        )
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        autoStopHandler.removeCallbacks(autoStopRunnable)
        stopAlarmAudio()
        (application as RecurringAlarmsApp).vibrationHelper.stop()
        releaseWakeLock()
        super.onDestroy()
    }

    companion object {
        private const val AUTO_STOP_TIMEOUT_MS = 5 * 60 * 1000L
    }
}
