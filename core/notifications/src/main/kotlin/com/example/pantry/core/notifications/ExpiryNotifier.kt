package com.example.pantry.core.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.pantry.core.domain.entity.PantryItem
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.Clock

/**
 * Builds and posts expiry notifications.
 * Channels are created lazily on first call to [createNotificationChannels].
 */
class ExpiryNotifier(private val context: Context) {

    companion object {
        const val CHANNEL_EXPIRING_SOON = "expiry_soon"
        const val CHANNEL_EXPIRED = "expiry_expired"
        private const val NOTIF_ID_EXPIRING_SOON = 1001
        private const val NOTIF_ID_EXPIRED = 1002
    }

    fun createNotificationChannels() {
        val manager = context.getSystemService(NotificationManager::class.java)

        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_EXPIRING_SOON,
                "Expiring Soon",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Alerts for items approaching their best-before date"
            }
        )

        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_EXPIRED,
                "Expired Items",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Alerts for items that have passed their best-before date"
            }
        )
    }

    fun showExpiringSoonNotification(items: List<PantryItem>) {
        if (items.isEmpty()) return

        val contentText = when (items.size) {
            1 -> "${items[0].name} expires soon"
            else -> "${items.size} items are expiring soon"
        }

        val bigText = items.joinToString("\n") { item ->
            val daysLabel = item.bestBeforeDate?.let { buildDaysLabel(it) } ?: ""
            "• ${item.name} (${item.storageLocation.displayName})$daysLabel"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_EXPIRING_SOON)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Items expiring soon")
            .setContentText(contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(buildMainActivityPendingIntent())
            .build()

        NotificationManagerCompat.from(context).notify(NOTIF_ID_EXPIRING_SOON, notification)
    }

    fun showExpiredNotification(items: List<PantryItem>) {
        if (items.isEmpty()) return

        val contentText = when (items.size) {
            1 -> "${items[0].name} has expired"
            else -> "${items.size} items have expired"
        }

        val bigText = items.joinToString("\n") { item ->
            "• ${item.name} (${item.storageLocation.displayName})"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_EXPIRED)
            .setSmallIcon(android.R.drawable.ic_delete)
            .setContentTitle("Items have expired")
            .setContentText(contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(buildMainActivityPendingIntent())
            .build()

        NotificationManagerCompat.from(context).notify(NOTIF_ID_EXPIRED, notification)
    }

    private fun buildDaysLabel(date: LocalDate): String {
        val today = Clock.System.now()
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .date
        val daysUntil = (date.toEpochDays() - today.toEpochDays()).toLong()
        return when {
            daysUntil < 0 -> " — expired ${-daysUntil} day(s) ago"
            daysUntil == 0L -> " — expires today"
            daysUntil == 1L -> " — expires tomorrow"
            else -> " — expires in $daysUntil days"
        }
    }

    private fun buildMainActivityPendingIntent(): PendingIntent {
        val intent = context.packageManager
            .getLaunchIntentForPackage(context.packageName)
            ?: Intent()
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
