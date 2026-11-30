package com.kuroshelf.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.remindersDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "kuroshelf_reminders"
)

data class ReminderSettings(
    val amEnabled: Boolean = false,
    val amHour: Int = 8,
    val amMinute: Int = 0,
    val pmEnabled: Boolean = false,
    val pmHour: Int = 21,
    val pmMinute: Int = 0,
    val paoEnabled: Boolean = false,
    val paoHour: Int = 10,
    val paoMinute: Int = 0
) {
    val hasAnyEnabled: Boolean
        get() = amEnabled || pmEnabled || paoEnabled
}

class ReminderPreferencesRepository(context: Context) {

    private val dataStore = context.applicationContext.remindersDataStore

    private object Keys {
        val AM_ENABLED = booleanPreferencesKey("am_enabled")
        val AM_HOUR = intPreferencesKey("am_hour")
        val AM_MINUTE = intPreferencesKey("am_minute")
        val PM_ENABLED = booleanPreferencesKey("pm_enabled")
        val PM_HOUR = intPreferencesKey("pm_hour")
        val PM_MINUTE = intPreferencesKey("pm_minute")
        val PAO_ENABLED = booleanPreferencesKey("pao_enabled")
        val PAO_HOUR = intPreferencesKey("pao_hour")
        val PAO_MINUTE = intPreferencesKey("pao_minute")
        val LAST_PAO_NOTIFIED_DATE = stringPreferencesKey("last_pao_notified_date")
    }

    val settings: Flow<ReminderSettings> = dataStore.data.map { prefs ->
        prefs.toReminderSettings()
    }

    suspend fun getSettingsSnapshot(): ReminderSettings {
        return dataStore.data.first().toReminderSettings()
    }

    suspend fun updateAmEnabled(enabled: Boolean): ReminderSettings {
        val updated = dataStore.edit { prefs ->
            prefs[Keys.AM_ENABLED] = enabled
        }
        return updated.toReminderSettings()
    }

    suspend fun updateAmTime(hour: Int, minute: Int): ReminderSettings {
        val updated = dataStore.edit { prefs ->
            prefs[Keys.AM_HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.AM_MINUTE] = minute.coerceIn(0, 59)
        }
        return updated.toReminderSettings()
    }

    suspend fun updatePmEnabled(enabled: Boolean): ReminderSettings {
        val updated = dataStore.edit { prefs ->
            prefs[Keys.PM_ENABLED] = enabled
        }
        return updated.toReminderSettings()
    }

    suspend fun updatePmTime(hour: Int, minute: Int): ReminderSettings {
        val updated = dataStore.edit { prefs ->
            prefs[Keys.PM_HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.PM_MINUTE] = minute.coerceIn(0, 59)
        }
        return updated.toReminderSettings()
    }

    suspend fun updatePaoEnabled(enabled: Boolean): ReminderSettings {
        val updated = dataStore.edit { prefs ->
            prefs[Keys.PAO_ENABLED] = enabled
        }
        return updated.toReminderSettings()
    }

    suspend fun getLastPaoNotifiedDate(): String? {
        return dataStore.data.first()[Keys.LAST_PAO_NOTIFIED_DATE]
    }

    suspend fun setLastPaoNotifiedDate(isoDate: String) {
        dataStore.edit { prefs ->
            prefs[Keys.LAST_PAO_NOTIFIED_DATE] = isoDate
        }
    }

    private fun Preferences.toReminderSettings(): ReminderSettings {
        return ReminderSettings(
            amEnabled = this[Keys.AM_ENABLED] ?: false,
            amHour = this[Keys.AM_HOUR] ?: 8,
            amMinute = this[Keys.AM_MINUTE] ?: 0,
            pmEnabled = this[Keys.PM_ENABLED] ?: false,
            pmHour = this[Keys.PM_HOUR] ?: 21,
            pmMinute = this[Keys.PM_MINUTE] ?: 0,
            paoEnabled = this[Keys.PAO_ENABLED] ?: false,
            paoHour = this[Keys.PAO_HOUR] ?: 10,
            paoMinute = this[Keys.PAO_MINUTE] ?: 0
        )
    }
}
