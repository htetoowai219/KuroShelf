package com.kuroshelf.app

import android.app.Application
import com.kuroshelf.app.data.local.KuroShelfDatabase
import com.kuroshelf.app.data.preferences.AppearancePreferencesRepository
import com.kuroshelf.app.data.preferences.ReminderPreferencesRepository
import com.kuroshelf.app.data.repository.KuroShelfRepository
import com.kuroshelf.app.notifications.KuroNotificationHelper
import com.kuroshelf.app.notifications.NotificationScheduler
import com.kuroshelf.app.ui.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(application: Application) {
    val database: KuroShelfDatabase = KuroShelfDatabase.create(application)
    val repository: KuroShelfRepository = KuroShelfRepository(
        database = database,
        onRoutinesChanged = { WidgetUpdater.refreshAll(application) }
    )
    val reminderPreferences: ReminderPreferencesRepository =
        ReminderPreferencesRepository(application)
    val appearancePreferences: AppearancePreferencesRepository =
        AppearancePreferencesRepository(application)
    val notificationScheduler: NotificationScheduler =
        NotificationScheduler(application)
}

class KuroShelfApp : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        KuroNotificationHelper.createChannels(this)
        appScope.launch {
            val settings = container.reminderPreferences.getSettingsSnapshot()
            container.notificationScheduler.syncAll(settings)
        }
    }
}
