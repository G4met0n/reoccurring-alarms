package com.antigravity.recurringalarms

import android.app.Application
import com.antigravity.recurringalarms.data.local.AppDatabase
import com.antigravity.recurringalarms.data.local.ThemePreferences
import com.antigravity.recurringalarms.data.repository.AlarmRepository
import com.antigravity.recurringalarms.platform.AndroidAlarmScheduler
import com.antigravity.recurringalarms.platform.DndSilentChecker
import com.antigravity.recurringalarms.platform.NotificationHelper
import com.antigravity.recurringalarms.platform.VibrationHelper

class RecurringAlarmsApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val themePreferences: ThemePreferences by lazy { ThemePreferences(this) }
    val scheduler: AndroidAlarmScheduler by lazy { AndroidAlarmScheduler(this) }
    val repository: AlarmRepository by lazy {
        AlarmRepository(
            dao = database.recurringAlarmDao(),
            scheduler = scheduler
        )
    }
    val dndSilentChecker: DndSilentChecker by lazy { DndSilentChecker(this) }
    val vibrationHelper: VibrationHelper by lazy { VibrationHelper(this) }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannels(this)
    }
}
