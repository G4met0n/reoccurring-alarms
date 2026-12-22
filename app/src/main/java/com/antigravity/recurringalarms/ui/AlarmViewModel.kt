package com.antigravity.recurringalarms.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.antigravity.recurringalarms.data.local.AppThemeMode
import com.antigravity.recurringalarms.data.local.ThemePreferences
import com.antigravity.recurringalarms.data.repository.AlarmRepository
import com.antigravity.recurringalarms.domain.model.RecurringAlarm
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlarmViewModel(
    private val repository: AlarmRepository,
    private val themePreferences: ThemePreferences
) : ViewModel() {

    val alarms: StateFlow<List<RecurringAlarm>> = repository
        .observeAlarms()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    val themeMode: StateFlow<AppThemeMode> = themePreferences.themeMode

    private val _editingAlarm = MutableStateFlow<RecurringAlarm?>(null)
    val editingAlarm: StateFlow<RecurringAlarm?> = _editingAlarm.asStateFlow()

    private val _settingsOpen = MutableStateFlow(false)
    val settingsOpen: StateFlow<Boolean> = _settingsOpen.asStateFlow()

    fun startNewAlarm() {
        _settingsOpen.value = false
        _editingAlarm.value = RecurringAlarm()
    }

    fun startEditing(alarm: RecurringAlarm) {
        _settingsOpen.value = false
        _editingAlarm.value = alarm
    }

    fun closeEditor() {
        _editingAlarm.value = null
    }

    fun openSettings() {
        _editingAlarm.value = null
        _settingsOpen.value = true
    }

    fun closeSettings() {
        _settingsOpen.value = false
    }

    fun setThemeMode(mode: AppThemeMode) {
        themePreferences.setThemeMode(mode)
    }

    fun saveAlarm(alarm: RecurringAlarm) {
        viewModelScope.launch {
            repository.save(alarm)
            _editingAlarm.value = null
        }
    }

    fun toggleEnabled(id: Long, enabled: Boolean) {
        viewModelScope.launch {
            repository.setEnabled(id, enabled)
        }
    }

    fun deleteAlarm(id: Long) {
        viewModelScope.launch {
            repository.delete(id)
            if (_editingAlarm.value?.id == id) {
                _editingAlarm.value = null
            }
        }
    }

    class Factory(
        private val repository: AlarmRepository,
        private val themePreferences: ThemePreferences
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AlarmViewModel(repository, themePreferences) as T
        }
    }
}
