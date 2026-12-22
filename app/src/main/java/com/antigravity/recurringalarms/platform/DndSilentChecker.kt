package com.antigravity.recurringalarms.platform

import android.app.NotificationManager
import android.content.Context
import android.media.AudioManager

/**
 * Checks whether Android Do Not Disturb is active or the device ringer is in Silent/Vibrate mode.
 */
class DndSilentChecker(private val context: Context) {

    fun shouldSuppress(): Boolean {
        val nm = context.getSystemService(NotificationManager::class.java)
        val am = context.getSystemService(AudioManager::class.java)

        val filter = nm?.currentInterruptionFilter ?: NotificationManager.INTERRUPTION_FILTER_ALL
        val isDndActive = filter != NotificationManager.INTERRUPTION_FILTER_ALL &&
            filter != NotificationManager.INTERRUPTION_FILTER_UNKNOWN

        val ringerMode = am?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
        val isSilentOrVibrate = ringerMode == AudioManager.RINGER_MODE_SILENT ||
            ringerMode == AudioManager.RINGER_MODE_VIBRATE

        return isDndActive || isSilentOrVibrate
    }
}
