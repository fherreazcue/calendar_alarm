package calendar.alarm.calendar

import android.content.Context
import android.media.RingtoneManager
import android.net.Uri
import androidx.core.net.toUri

/**
 * Resolves human-readable titles for stored ringtone values.
 * Lookups query content providers, so call [title] off the main thread.
 */
class RingtoneNames(context: Context) {
    private val context = context.applicationContext

    /**
     * "default" (or the system default-alarm URI) resolves to "Default alarm sound (Argon)",
     * any other URI to its own title.
     */
    fun title(ringtone: String?): String {
        val uri = ringtone?.takeUnless { it.isEmpty() || it == "default" }?.toUri()
        if (uri == null || RingtoneManager.isDefault(uri)) {
            val actual = try {
                RingtoneManager.getActualDefaultRingtoneUri(context, RingtoneManager.TYPE_ALARM)
            } catch (e: Exception) {
                null
            }
            val actualTitle = actual?.let { titleOf(it) }
            return if (actualTitle.isNullOrBlank()) DEFAULT_LABEL else "$DEFAULT_LABEL ($actualTitle)"
        }
        return titleOf(uri) ?: "Unknown sound"
    }

    private fun titleOf(uri: Uri): String? = try {
        RingtoneManager.getRingtone(context, uri)?.getTitle(context)
    } catch (e: Exception) {
        null
    }

    private companion object {
        const val DEFAULT_LABEL = "Default alarm sound"
    }
}
