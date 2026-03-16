package calendar.alarm.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

import calendar.alarm.calendar.CalendarEvent

class AlarmScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleAlarm(event: CalendarEvent, offsetMinutes: Int) {
        // Calculate trigger time (Event Start - Offset)
        val triggerTime = event.startTime - (offsetMinutes * 60 * 1000)

        // Skip if the alarm is in the past
        if (triggerTime <= System.currentTimeMillis()) {
            return
        }

        val requestCode = (event.id.toString() + event.startTime.toString()).hashCode()

        // Check if the alarm is already scheduled
        val alreadyScheduled = PendingIntent.getBroadcast(
            context,
            requestCode,
            Intent(context, EventAlarmReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) != null
        if (alreadyScheduled) {
            return
        }

        // Create the intent for our BroadcastReceiver
        val intent = Intent(context, EventAlarmReceiver::class.java).apply {
            putExtra("eventId", event.id)
            putExtra("title", event.title)
            putExtra("startTime", event.startTime)
        }

        // Create a PendingIntent. The request code must be unique (using event.id)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Schedule the exact alarm
        alarmManager.setExactAndAllowWhileIdle(
        AlarmManager.RTC_WAKEUP,
        triggerTime,
        pendingIntent
        )
    }

    fun cancelAlarm(eventId: Long) {
        val intent = Intent(context, EventAlarmReceiver::class.java)

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            eventId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Tell the system to remove the alarm
        alarmManager.cancel(pendingIntent)
    }
}