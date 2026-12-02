package calendar.alarm.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import androidx.core.content.edit

/**
 * Persists the time of the last successful calendar/alarm sync, so that syncs
 * triggered from the app, the periodic worker or on boot are all reflected in the UI.
 */
class SyncStatusStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun markSynced(timeMillis: Long = System.currentTimeMillis()) {
        prefs.edit { putLong(KEY_LAST_SYNCED, timeMillis) }
    }

    fun getLastSynced(): Long? =
        if (prefs.contains(KEY_LAST_SYNCED)) prefs.getLong(KEY_LAST_SYNCED, 0L) else null

    /** Emits the current value immediately, then again whenever it changes. */
    val lastSynced: Flow<Long?> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == KEY_LAST_SYNCED) trySend(getLastSynced())
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        trySend(getLastSynced())
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    private companion object {
        const val PREFS_NAME = "sync_status"
        const val KEY_LAST_SYNCED = "last_synced_millis"
    }
}
