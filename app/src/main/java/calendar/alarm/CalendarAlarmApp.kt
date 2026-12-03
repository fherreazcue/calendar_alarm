package calendar.alarm

import android.app.Application
import android.content.Context

import calendar.alarm.alarm.AlarmScheduler
import calendar.alarm.calendar.CalendarRepository

/**
 * Holds the app-wide instances, so the activities, the ViewModel and the sync worker
 * all share one repository and one alarm scheduler.
 */
class CalendarAlarmApp : Application() {
    val alarmScheduler: AlarmScheduler by lazy { AlarmScheduler(this) }
    val repository: CalendarRepository by lazy { CalendarRepository(this, alarmScheduler) }
}

/** The app-wide instances, from any context. */
val Context.app: CalendarAlarmApp
    get() = applicationContext as CalendarAlarmApp
