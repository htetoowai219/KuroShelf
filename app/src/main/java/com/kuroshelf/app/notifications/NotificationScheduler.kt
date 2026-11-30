package com.kuroshelf.app.notifications

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.kuroshelf.app.data.preferences.ReminderSettings
import com.kuroshelf.app.domain.ReminderTimeCalculator
import com.kuroshelf.app.domain.model.RoutinePeriod
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

class NotificationScheduler(context: Context) {

    private val workManager = WorkManager.getInstance(context.applicationContext)

    fun syncAll(
        settings: ReminderSettings,
        now: LocalDateTime = LocalDateTime.now()
    ) {
        if (settings.amEnabled) {
            scheduleRoutineReminder(RoutinePeriod.AM, settings.amHour, settings.amMinute, now)
        } else {
            cancelRoutineReminder(RoutinePeriod.AM)
        }

        if (settings.pmEnabled) {
            scheduleRoutineReminder(RoutinePeriod.PM, settings.pmHour, settings.pmMinute, now)
        } else {
            cancelRoutineReminder(RoutinePeriod.PM)
        }

        if (settings.paoEnabled) {
            schedulePaoAlert(settings.paoHour, settings.paoMinute, now)
        } else {
            cancelPaoAlert()
        }
    }

    fun scheduleRoutineReminder(
        period: RoutinePeriod,
        hour: Int,
        minute: Int,
        now: LocalDateTime = LocalDateTime.now()
    ) {
        val delay = ReminderTimeCalculator.delayUntilNext(hour, minute, now)
        val request = OneTimeWorkRequestBuilder<RoutineReminderWorker>()
            .setInitialDelay(delay.toMillis(), TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(RoutineReminderWorker.KEY_PERIOD to period.name))
            .build()

        val workName = when (period) {
            RoutinePeriod.AM -> WORK_AM_REMINDER
            RoutinePeriod.PM -> WORK_PM_REMINDER
        }
        workManager.enqueueUniqueWork(workName, ExistingWorkPolicy.REPLACE, request)
    }

    fun cancelRoutineReminder(period: RoutinePeriod) {
        val workName = when (period) {
            RoutinePeriod.AM -> WORK_AM_REMINDER
            RoutinePeriod.PM -> WORK_PM_REMINDER
        }
        workManager.cancelUniqueWork(workName)
    }

    fun schedulePaoAlert(
        hour: Int,
        minute: Int,
        now: LocalDateTime = LocalDateTime.now()
    ) {
        val delay = ReminderTimeCalculator.delayUntilNext(hour, minute, now)
        val request = OneTimeWorkRequestBuilder<PaoExpiryWorker>()
            .setInitialDelay(delay.toMillis(), TimeUnit.MILLISECONDS)
            .build()

        workManager.enqueueUniqueWork(WORK_PAO_ALERT, ExistingWorkPolicy.REPLACE, request)
    }

    fun cancelPaoAlert() {
        workManager.cancelUniqueWork(WORK_PAO_ALERT)
    }

    companion object {
        const val WORK_AM_REMINDER = "kuroshelf_am_reminder"
        const val WORK_PM_REMINDER = "kuroshelf_pm_reminder"
        const val WORK_PAO_ALERT = "kuroshelf_pao_alert"
    }
}
