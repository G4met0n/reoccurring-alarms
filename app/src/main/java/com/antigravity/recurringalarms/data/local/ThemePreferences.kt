package com.antigravity.recurringalarms.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppThemeMode(val label: String) {
    WHITE("White"),
    BLACK("Black"),
    AMOLED("AMOLED")
}

class ThemePreferences(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(readTheme())
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    fun setThemeMode(mode: AppThemeMode) {
        if (_themeMode.value == mode) return
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
        _themeMode.value = mode
    }

    private fun readTheme(): AppThemeMode {
        val raw = prefs.getString(KEY_THEME_MODE, null) ?: return AppThemeMode.BLACK
        return runCatching { AppThemeMode.valueOf(raw) }.getOrDefault(AppThemeMode.BLACK)
    }

    companion object {
        private const val PREFS_NAME = "reoccurring_alarms_prefs"
        private const val KEY_THEME_MODE = "theme_mode"
    }
}
