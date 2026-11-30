package com.kuroshelf.app.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.kuroshelf.app.MainActivity
import com.kuroshelf.app.R
import com.kuroshelf.app.domain.model.RoutinePeriod
import com.kuroshelf.app.ui.navigation.AppIntentExtras
import com.kuroshelf.app.ui.navigation.KuroTab

object KuroNotificationHelper {

    const val CHANNEL_ROUTINES = "kuroshelf_routines"
    const val CHANNEL_PAO = "kuroshelf_pao"

    private const val NOTIFICATION_ID_AM = 1001
    private const val NOTIFICATION_ID_PM = 1002
    private const val NOTIFICATION_ID_PAO = 1003

    private const val ROSE_ACCENT_ARGB = 0xFFD96B8A.toInt()

    fun createChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        val routineChannel = NotificationChannel(
            CHANNEL_ROUTINES,
            "Routine Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Daily AM and PM skincare routine reminders"
        }

        val paoChannel = NotificationChannel(
            CHANNEL_PAO,
            "PAO Expiry Alerts",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Daily alerts when bottles on your shelf are expiring soon or expired"
        }

        manager.createNotificationChannel(routineChannel)
        manager.createNotificationChannel(paoChannel)
    }

    fun canPostNotifications(context: Context): Boolean {
        val managerCompat = NotificationManagerCompat.from(context)
        if (!managerCompat.areNotificationsEnabled()) return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    @SuppressLint("MissingPermission")
    fun postRoutineReminder(
        context: Context,
        period: RoutinePeriod,
        remainingSteps: Int
    ) {
        if (!canPostNotifications(context)) return

        val title = if (period == RoutinePeriod.AM) {
            "Time for your morning routine"
        } else {
            "Time for your evening routine"
        }
        val body = if (remainingSteps == 1) {
            "1 ${period.displayName} step left to check off today."
        } else {
            "$remainingSteps ${period.displayName} steps left to check off today."
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra(AppIntentExtras.EXTRA_TARGET_TAB, KuroTab.ROUTINES.route)
            putExtra(AppIntentExtras.EXTRA_ROUTINE_PERIOD, period.name)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val notificationId = if (period == RoutinePeriod.AM) NOTIFICATION_ID_AM else NOTIFICATION_ID_PM
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ROUTINES)
            .setSmallIcon(R.drawable.ic_kuro_notification)
            .setColor(ROSE_ACCENT_ARGB)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    @SuppressLint("MissingPermission")
    fun postPaoExpiryAlert(
        context: Context,
        expiringSoonCount: Int,
        expiredCount: Int
    ) {
        if (!canPostNotifications(context)) return
        val total = expiringSoonCount + expiredCount
        if (total <= 0) return

        val parts = buildList {
            if (expiredCount > 0) {
                add("$expiredCount expired")
            }
            if (expiringSoonCount > 0) {
                add("$expiringSoonCount expiring soon")
            }
        }
        val body = "Your shelf has ${parts.joinToString(" and ")} bottle${if (total == 1) "" else "s"}."

        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra(AppIntentExtras.EXTRA_TARGET_TAB, KuroTab.SHELF.route)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_PAO,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_PAO)
            .setSmallIcon(R.drawable.ic_kuro_notification)
            .setColor(ROSE_ACCENT_ARGB)
            .setContentTitle("Shelf PAO check-in")
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_PAO, notification)
    }
}
