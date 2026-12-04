package calendar.alarm.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

import calendar.alarm.calendar.CalendarEvent
import calendar.alarm.calendar.DEFAULT_SNOOZE_MINUTES
import calendar.alarm.data.ScheduledAlarmEntity

sealed class SchedulerAction {
    data class Scheduled(val entity: ScheduledAlarmEntity) : SchedulerAction()
    data class Cancelled(val eventId: Long) : SchedulerAction()
    object None : SchedulerAction()
}

class AlarmScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    /**
     * Exact alarms need the "Alarms & reminders" permission (Android 12+), which is not
     * granted by default on Android 14+ and can be revoked at any time.
     */
    fun canScheduleExactAlarms(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()

    /** [snoozeMinutes] is where the snooze picker starts when the alarm rings. */
    fun scheduleAlarm(
        event: CalendarEvent,
        offsetMinutes: Int,
        snoozeMinutes: Int = DEFAULT_SNOOZE_MINUTES,
    ): SchedulerAction? {
        // Calculate trigger time (Event Start - Offset)
        val triggerTime = event.startTime - (offsetMinutes * 60 * 1000)
        val requestCode = event.id.toString().hashCode()

        // Skip (cancel) if the alarm is in the past
        if (triggerTime <= System.currentTimeMillis()) {
            val eventId = cancelAlarm(event)
            if (eventId != null) {
                return SchedulerAction.Cancelled(eventId)
            } else {
                return SchedulerAction.None
            }
        }

        // Without the permission, setting an exact alarm throws. Skip it, and drop any record of
        // it (Android removes all the app's exact alarms when the permission is revoked)
        if (!canScheduleExactAlarms()) {
            cancelAlarm(event)
            return SchedulerAction.Cancelled(event.id)
        }

        // Create a PendingIntent. The request code must be unique.
        val intent = Intent(context, EventAlarmReceiver::class.java).apply {
            putExtra("eventId", event.id)
            putExtra("ringtone", event.ringtone)
            putExtra("title", event.title)
            putExtra("startTime", event.startTime)
            putExtra("isAllDay", event.isAllDay)
            putExtra("calendarId", event.calendarId)
            putExtra("calendarName", event.calendarName)
            putExtra("snoozeMinutes", snoozeMinutes)
            putExtra("snoozeCount", event.snoozeCount)
        }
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

        return SchedulerAction.Scheduled(ScheduledAlarmEntity(
            eventId = event.id,
            calendarId = event.calendarId,
            title = event.title,
            triggerTime = triggerTime,
            startTime = event.startTime,
            requestCode = requestCode
        ))
    }

    fun cancelAlarm(event: CalendarEvent): Long? {
        val requestCode = event.id.toString().hashCode()
        val intent = Intent(context, EventAlarmReceiver::class.java)

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )

        // Tell the system to remove the alarm
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
            return event.id
        } else {
            return null
        }
    }
}
