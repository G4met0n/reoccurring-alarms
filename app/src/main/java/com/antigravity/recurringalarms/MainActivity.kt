package com.antigravity.recurringalarms

import android.Manifest
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antigravity.recurringalarms.data.local.AppThemeMode
import com.antigravity.recurringalarms.platform.NotificationHelper
import com.antigravity.recurringalarms.platform.SystemSettingsHelper
import com.antigravity.recurringalarms.ui.AlarmViewModel
import com.antigravity.recurringalarms.ui.editor.AlarmEditorScreen
import com.antigravity.recurringalarms.ui.list.AlarmListScreen
import com.antigravity.recurringalarms.ui.settings.SettingsScreen
import com.antigravity.recurringalarms.ui.theme.PulseAlarmTheme

class MainActivity : ComponentActivity() {

    private val viewModel: AlarmViewModel by viewModels {
        val app = application as RecurringAlarmsApp
        AlarmViewModel.Factory(app.repository, app.themePreferences)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val appVersion = SystemSettingsHelper.getAppVersion(this)

        setContent {
            val alarms by viewModel.alarms.collectAsStateWithLifecycle()
            val editingAlarm by viewModel.editingAlarm.collectAsStateWithLifecycle()
            val settingsOpen by viewModel.settingsOpen.collectAsStateWithLifecycle()
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()

            LaunchedEffect(themeMode) {
                val barStyle = if (themeMode == AppThemeMode.WHITE) {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                } else {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
            }

            var health by remember {
                mutableStateOf(SystemSettingsHelper.checkHealth(this))
            }

            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                health = SystemSettingsHelper.checkHealth(this@MainActivity)
            }

            val notifPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) {
                health = SystemSettingsHelper.checkHealth(this)
            }

            val requestOrOpenNotifications = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    !NotificationHelper.hasNotificationPermission(this)
                ) {
                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    SystemSettingsHelper.openNotificationSettings(this)
                }
            }

            PulseAlarmTheme(themeMode = themeMode) {
                val activeEditor = editingAlarm
                when {
                    activeEditor != null -> {
                        BackHandler(onBack = viewModel::closeEditor)
                        AlarmEditorScreen(
                            initialAlarm = activeEditor,
                            onClose = viewModel::closeEditor,
                            onSave = { updated -> viewModel.saveAlarm(updated) },
                            onDelete = if (activeEditor.id > 0L) {
                                { id -> viewModel.deleteAlarm(id) }
                            } else {
                                null
                            }
                        )
                    }

                    settingsOpen -> {
                        BackHandler(onBack = viewModel::closeSettings)
                        SettingsScreen(
                            themeMode = themeMode,
                            appVersion = appVersion,
                            packageName = packageName,
                            health = health,
                            onBack = viewModel::closeSettings,
                            onSelectTheme = viewModel::setThemeMode,
                            onRequestOrOpenNotifications = requestOrOpenNotifications,
                            onOpenExactAlarms = { SystemSettingsHelper.openExactAlarmSettings(this) },
                            onOpenFullScreenIntent = { SystemSettingsHelper.openFullScreenIntentSettings(this) },
                            onRequestBatteryUnrestricted = { SystemSettingsHelper.requestIgnoreBatteryOptimizations(this) },
                            onOpenBatteryOptimizationList = { SystemSettingsHelper.openBatteryOptimizationList(this) },
                            onOpenAppInfo = { SystemSettingsHelper.openAppDetailsSettings(this) }
                        )
                    }

                    else -> {
                        AlarmListScreen(
                            alarms = alarms,
                            needsNotificationPermission = !health.notificationsAllowed,
                            needsExactAlarmPermission = !health.exactAlarmsAllowed,
                            onRequestNotificationPermission = requestOrOpenNotifications,
                            onRequestExactAlarmPermission = { SystemSettingsHelper.openExactAlarmSettings(this) },
                            onSettingsClick = viewModel::openSettings,
                            onAddClick = viewModel::startNewAlarm,
                            onAlarmClick = viewModel::startEditing,
                            onToggleAlarm = viewModel::toggleEnabled
                        )
                    }
                }
            }
        }
    }
}
