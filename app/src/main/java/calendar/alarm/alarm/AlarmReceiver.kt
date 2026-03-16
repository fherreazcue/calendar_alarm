package calendar.alarm.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import androidx.core.app.NotificationCompat
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class EventAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        val eventId = intent.getLongExtra("eventId", -1)
        val title = intent.getStringExtra("title") ?: "Calendar event"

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

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm) // Use a system icon for testing
            .setContentTitle("Event Starting Soon")
            .setContentText(title)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(eventId.toInt(), notification)
    }
}
