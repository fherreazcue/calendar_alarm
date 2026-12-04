package calendar.alarm.calendar

/**
 * Settings the user actually changed in the account settings dialog; null means "leave as is".
 * Applying only these keeps per-calendar values the user did not touch.
 */
data class AccountSettingsChanges(
    val colorHex: String? = null,
    val offset: Int? = null,
    val allDayOffset: Int? = null,
    val ringtone: String? = null,
) {
    val isEmpty: Boolean
        get() = colorHex == null && offset == null && allDayOffset == null && ringtone == null

    /** Returns only the calendars whose settings change. */
    fun applyTo(calendars: List<CalendarSettings>): List<CalendarSettings> =
        calendars
            .map { cal ->
                cal.copy(
                    colorHex = colorHex ?: cal.colorHex,
                    offset = offset ?: cal.offset,
                    allDayOffset = allDayOffset ?: cal.allDayOffset,
                    ringtone = ringtone ?: cal.ringtone,
                )
            }
            .filterIndexed { index, updated -> updated != calendars[index] }
}

/** The value shared by all calendars, or null if they differ (or there are none). */
fun <T> List<CalendarSettings>.commonValue(selector: (CalendarSettings) -> T): T? =
    map(selector).distinct().singleOrNull()
