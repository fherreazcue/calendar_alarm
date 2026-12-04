package calendar.alarm

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

import calendar.alarm.alarm.AlarmScheduler
import calendar.alarm.calendar.CalendarRepository

/**
 * Holds the app-wide instances, so the activities, the ViewModel and the sync worker
 * all share one repository and one alarm scheduler. Also keeps alarms in sync in the
 * background: periodically, and whenever the calendar changes.
 */
class CalendarAlarmApp : Application() {
    val alarmScheduler: AlarmScheduler by lazy { AlarmScheduler(this) }
    val repository: CalendarRepository by lazy { CalendarRepository(this, alarmScheduler) }

    override fun onCreate() {
        super.onCreate()
        schedulePeriodicSync()
        watchCalendarChanges()
    }

    /**
     * Syncs whenever calendar events change, even when the app is not running. Needs the
     * calendar permission, so the main activity calls this again once it is granted
     * (it keeps the existing watch if there is one).
     */
    fun watchCalendarChanges() {
        val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALENDAR) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) CalendarChangeWorker.start(this)
    }

    private fun schedulePeriodicSync() {
        val syncRequest = PeriodicWorkRequestBuilder<PeriodicSyncWorker>(15, TimeUnit.MINUTES).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "CalendarSync",
            ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )
    }
}

/** The app-wide instances, from any context. */
val Context.app: CalendarAlarmApp
    get() = applicationContext as CalendarAlarmApp
