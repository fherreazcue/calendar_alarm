package calendar.alarm

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

import calendar.alarm.calendar.CalendarRepository

class PeriodicSyncWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val repo = CalendarRepository(applicationContext)
        repo.syncAlarmsWithCalendar()
        return Result.success()
    }
}
