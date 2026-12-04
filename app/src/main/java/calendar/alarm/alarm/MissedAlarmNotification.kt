package calendar.alarm.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

import calendar.alarm.MainActivity

/**
 * A quiet notification left behind when an alarm was never answered (all its auto-snoozes ran
 * out), so a missed event does not go unnoticed. It stays until tapped or swiped away.
 */
object MissedAlarmNotification {
    private const val CHANNEL_ID = "missed_alarms"
    private const val SNOOZED_PREFIX = "Snoozed - "

    fun show(context: Context, notificationId: Int, title: String, firstRangMillis: Long) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Missed alarms", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Alarms that were not answered"
            }
        )

        val openApp = PendingIntent.getActivity(
            context,
            notificationId,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Missed alarm")
            .setContentText("${title.removePrefix(SNOOZED_PREFIX)} · first rang at ${formatTime(firstRangMillis)}")
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setShowWhen(true)  // when it was given up on
            .setSilent(true)    // it has rung enough already
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(notificationId, notification)
    }

    private fun formatTime(millis: Long): String =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("HH:mm"))
}
