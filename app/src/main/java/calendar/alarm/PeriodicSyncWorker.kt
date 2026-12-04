package calendar.alarm

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class PeriodicSyncWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        applicationContext.app.repository.syncAlarmsWithCalendar()
        return Result.success()
    }
}
