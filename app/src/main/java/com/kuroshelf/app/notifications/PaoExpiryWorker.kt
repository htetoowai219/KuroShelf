package com.kuroshelf.app.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.kuroshelf.app.KuroShelfApp
import com.kuroshelf.app.domain.PaoCalculator
import com.kuroshelf.app.domain.model.ProductStatus
import java.time.LocalDate

class PaoExpiryWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as KuroShelfApp).container
        val settings = container.reminderPreferences.getSettingsSnapshot()
        if (!settings.paoEnabled) return Result.success()

        val today = LocalDate.now()
        val todayIso = today.toString()
        val lastNotifiedDate = container.reminderPreferences.getLastPaoNotifiedDate()

        if (lastNotifiedDate != todayIso) {
            val products = container.repository.getShelfProductsSnapshot()
            var expiringSoonCount = 0
            var expiredCount = 0

            products.forEach { product ->
                when (
                    PaoCalculator.deriveStatus(
                        openedDate = product.openedDate,
                        finishedDate = product.finishedDate,
                        paoMonths = product.paoMonths,
                        today = today
                    )
                ) {
                    ProductStatus.EXPIRING_SOON -> expiringSoonCount++
                    ProductStatus.EXPIRED -> expiredCount++
                    else -> Unit
                }
            }

            if (expiringSoonCount + expiredCount > 0) {
                KuroNotificationHelper.postPaoExpiryAlert(
                    context = applicationContext,
                    expiringSoonCount = expiringSoonCount,
                    expiredCount = expiredCount
                )
                container.reminderPreferences.setLastPaoNotifiedDate(todayIso)
            }
        }

        container.notificationScheduler.schedulePaoAlert(settings.paoHour, settings.paoMinute)
        return Result.success()
    }
}
