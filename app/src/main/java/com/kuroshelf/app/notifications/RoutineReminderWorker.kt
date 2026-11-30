package com.kuroshelf.app.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.kuroshelf.app.KuroShelfApp
import com.kuroshelf.app.domain.DaySchedule
import com.kuroshelf.app.domain.RoutineLogic
import com.kuroshelf.app.domain.model.RoutinePeriod
import java.time.LocalDate

class RoutineReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val periodName = inputData.getString(KEY_PERIOD) ?: return Result.success()
        val period = RoutinePeriod.entries.firstOrNull { it.name == periodName }
            ?: return Result.success()

        val container = (applicationContext as KuroShelfApp).container
        val settings = container.reminderPreferences.getSettingsSnapshot()

        val isEnabled = when (period) {
            RoutinePeriod.AM -> settings.amEnabled
            RoutinePeriod.PM -> settings.pmEnabled
        }
        if (!isEnabled) return Result.success()

        val today = LocalDate.now()
        val steps = container.repository.getRoutineStepsSnapshot(period)
            .filter { DaySchedule.isScheduledOn(it.activeDaysMask, today.dayOfWeek) }
        val remaining = steps.count { !RoutineLogic.isCheckedToday(it.lastCheckedDate, today) }

        if (steps.isNotEmpty() && remaining > 0) {
            KuroNotificationHelper.postRoutineReminder(
                context = applicationContext,
                period = period,
                remainingSteps = remaining
            )
        }

        val (hour, minute) = when (period) {
            RoutinePeriod.AM -> settings.amHour to settings.amMinute
            RoutinePeriod.PM -> settings.pmHour to settings.pmMinute
        }
        container.notificationScheduler.scheduleRoutineReminder(period, hour, minute)

        return Result.success()
    }

    companion object {
        const val KEY_PERIOD = "routine_period"
    }
}
