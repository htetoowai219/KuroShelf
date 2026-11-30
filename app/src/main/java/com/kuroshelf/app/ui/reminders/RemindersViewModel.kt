package com.kuroshelf.app.ui.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kuroshelf.app.data.preferences.ReminderPreferencesRepository
import com.kuroshelf.app.data.preferences.ReminderSettings
import com.kuroshelf.app.notifications.NotificationScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RemindersViewModel(
    private val preferences: ReminderPreferencesRepository,
    private val scheduler: NotificationScheduler
) : ViewModel() {

    val settings: StateFlow<ReminderSettings> = preferences.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ReminderSettings()
    )

    fun setAmEnabled(enabled: Boolean) {
        viewModelScope.launch {
            val updated = preferences.updateAmEnabled(enabled)
            scheduler.syncAll(updated)
        }
    }

    fun setAmTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            val updated = preferences.updateAmTime(hour, minute)
            scheduler.syncAll(updated)
        }
    }

    fun setPmEnabled(enabled: Boolean) {
        viewModelScope.launch {
            val updated = preferences.updatePmEnabled(enabled)
            scheduler.syncAll(updated)
        }
    }

    fun setPmTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            val updated = preferences.updatePmTime(hour, minute)
            scheduler.syncAll(updated)
        }
    }

    fun setPaoEnabled(enabled: Boolean) {
        viewModelScope.launch {
            val updated = preferences.updatePaoEnabled(enabled)
            scheduler.syncAll(updated)
        }
    }

    class Factory(
        private val preferences: ReminderPreferencesRepository,
        private val scheduler: NotificationScheduler
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RemindersViewModel(preferences, scheduler) as T
        }
    }
}
