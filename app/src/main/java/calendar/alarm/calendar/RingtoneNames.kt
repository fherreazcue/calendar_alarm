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
     * "default" (or the system default-alarm URI) resolves to "Argon (default)",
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
            return if (actualTitle.isNullOrBlank()) DEFAULT_LABEL else "$actualTitle (default)"
        }
        return titleOf(uri) ?: "Unknown sound"
    }

    private fun titleOf(uri: Uri): String? = try {
        RingtoneManager.getRingtone(context, uri)?.getTitle(context)?.let { prettifyRingtoneTitle(it) }
    } catch (e: Exception) {
        null
    }

    private companion object {
        const val DEFAULT_LABEL = "Default alarm sound"
    }
}

/**
 * Sounds referenced by file (e.g. some manufacturers' default alarm) only have their file name
 * as title, like "miui_week_ringtone.ogg": turn those into "Miui Week Ringtone".
 * Normal titles such as "Argon" or "Dewdrops" are returned unchanged.
 */
fun prettifyRingtoneTitle(title: String): String {
    val withoutExtension = title.replace(Regex("\\.(ogg|mp3|wav|m4a|flac|aac|opus)$", RegexOption.IGNORE_CASE), "")
    if (!withoutExtension.contains('_') && withoutExtension == title) return title
    return withoutExtension
        .split('_', ' ')
        .filter { it.isNotBlank() }
        .joinToString(" ") { word -> word.replaceFirstChar { it.uppercaseChar() } }
}
