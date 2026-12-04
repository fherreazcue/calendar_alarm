package calendar.alarm.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import androidx.core.app.NotificationCompat
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

import calendar.alarm.calendar.DEFAULT_SNOOZE_MINUTES

class EventAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        val eventId = intent.getLongExtra("eventId", -1)
        val startTime = intent.getLongExtra("startTime", 0)
        val ringtone = intent.getStringExtra("ringtone") ?: "default"
        val title = intent.getStringExtra("title") ?: "Calendar event"
        val snoozeMinutes = intent.getIntExtra("snoozeMinutes", DEFAULT_SNOOZE_MINUTES)
        val snoozeCount = intent.getIntExtra("snoozeCount", 0)

        val notificationId = (eventId.toString() + startTime.toString()).hashCode()
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "event_alarms"

        val channel = NotificationChannel(
            channelId,
            "Event Alarms",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifications for calendar events"
        }
        notificationManager.createNotificationChannel(channel)

        val fullScreenIntent = Intent(context, AlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_NO_USER_ACTION or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("ringtone", ringtone)
            putExtra("title", title)
            putExtra("eventId", eventId)
            putExtra("notificationId", notificationId)
            putExtra("snoozeMinutes", snoozeMinutes)
            putExtra("snoozeCount", snoozeCount)
            putExtra("startTime", startTime)
            putExtra("isAllDay", intent.getBooleanExtra("isAllDay", false))
            putExtra("calendarId", intent.getLongExtra("calendarId", 0))
            putExtra("calendarName", intent.getStringExtra("calendarName") ?: "")
        }

        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Calendar Alarm")
            .setContentText(title)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setAutoCancel(true) // Automatically remove notification when clicked
            .setOngoing(false) // Ensure it's dismissible
            .build()

        notificationManager.notify(notificationId, notification)
    }
}
