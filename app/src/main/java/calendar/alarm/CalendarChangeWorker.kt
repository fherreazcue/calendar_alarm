package calendar.alarm

import android.content.Context
import android.provider.CalendarContract
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.CancellationException
import java.time.Duration

/**
 * Syncs when calendar events change. Android watches the calendar for us (a content trigger),
 * and starts the app for this even if its process is not running, unlike an in-app observer.
 * Content triggers fire once, so each run queues the next one.
 */
class CalendarChangeWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        // Queue the next watch first (it starts once this run ends), so a failed sync
        // does not stop the watching
        enqueue(applicationContext, ExistingWorkPolicy.APPEND_OR_REPLACE)
        try {
            applicationContext.app.repository.syncAlarmsWithCalendar()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Sync after calendar change failed", e)
        }
        // Always success: a failure would also fail the next watch queued after this one
        return Result.success()
    }

    companion object {
        private const val TAG = "CalendarChangeWorker"
        private const val WORK_NAME = "CalendarChange"

        /** Starts watching the calendar for changes (keeps the existing watch, if any). */
        fun start(context: Context) = enqueue(context, ExistingWorkPolicy.KEEP)

        private fun enqueue(context: Context, policy: ExistingWorkPolicy) {
            val constraints = Constraints.Builder()
                .addContentUriTrigger(CalendarContract.Events.CONTENT_URI, true)
                // Calendar changes come in bursts (e.g. account syncs): wait for them to settle
                .setTriggerContentUpdateDelay(Duration.ofSeconds(2))
                .setTriggerContentMaxDelay(Duration.ofSeconds(10))
                .build()
            val request = OneTimeWorkRequestBuilder<CalendarChangeWorker>()
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(WORK_NAME, policy, request)
        }
    }
}
