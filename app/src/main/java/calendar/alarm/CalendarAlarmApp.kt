package calendar.alarm

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.provider.CalendarContract
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

import calendar.alarm.alarm.AlarmScheduler
import calendar.alarm.calendar.CalendarObserver
import calendar.alarm.calendar.CalendarRepository

/**
 * Holds the app-wide instances, so the activities, the ViewModel and the sync worker
 * all share one repository and one alarm scheduler. Also keeps alarms in sync in the
 * background: periodically, and whenever the calendar changes while the app is running.
 */
class CalendarAlarmApp : Application() {
    val alarmScheduler: AlarmScheduler by lazy { AlarmScheduler(this) }
    val repository: CalendarRepository by lazy { CalendarRepository(this, alarmScheduler) }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // Calendar changes come in bursts: requests made while a sync runs collapse into one more
    private val syncRequests = Channel<Unit>(Channel.CONFLATED)

    private var calendarObserver: CalendarObserver? = null

    override fun onCreate() {
        super.onCreate()
        schedulePeriodicSync()
        appScope.launch {
            for (request in syncRequests) {
                try {
                    repository.syncAlarmsWithCalendar()
                } catch (e: Exception) {
                    Log.e(TAG, "Sync after calendar change failed", e)
                }
            }
        }
        watchCalendarChanges()
    }

    /**
     * Syncs whenever calendar events change. Needs the calendar permission, so the main
     * activity calls this again once it is granted (it does nothing if already watching).
     */
    fun watchCalendarChanges() {
        if (calendarObserver != null) return
        val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALENDAR) ==
            PackageManager.PERMISSION_GRANTED
        if (!granted) return

        val observer = CalendarObserver(Handler(Looper.getMainLooper())) {
            syncRequests.trySend(Unit)
        }
        contentResolver.registerContentObserver(CalendarContract.Events.CONTENT_URI, true, observer)
        calendarObserver = observer
    }

    private fun schedulePeriodicSync() {
        val syncRequest = PeriodicWorkRequestBuilder<PeriodicSyncWorker>(15, TimeUnit.MINUTES).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "CalendarSync",
            ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )
    }

    private companion object {
        const val TAG = "CalendarAlarmApp"
    }
}

/** The app-wide instances, from any context. */
val Context.app: CalendarAlarmApp
    get() = applicationContext as CalendarAlarmApp
