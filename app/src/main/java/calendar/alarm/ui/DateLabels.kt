package calendar.alarm.ui

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

fun Long.toLocalDate(zone: ZoneId = ZoneId.systemDefault()): LocalDate =
    Instant.ofEpochMilli(this).atZone(zone).toLocalDate()

/** Day header text, e.g. "Today · Wed 02 Dec", "Tomorrow · Thu 03 Dec" or "Fri 04 Dec". */
fun dayHeader(
    date: LocalDate,
    today: LocalDate = LocalDate.now(),
    locale: Locale = Locale.getDefault(),
): String {
    val formatted = date.format(DateTimeFormatter.ofPattern("EEE dd MMM", locale))
    return when (date) {
        today -> "Today · $formatted"
        today.plusDays(1) -> "Tomorrow · $formatted"
        else -> formatted
    }
}

/** Last sync time: "HH:mm" if today, "dd MMM HH:mm" otherwise, "--:--" if never synced. */
fun formatLastSynced(
    timeMillis: Long?,
    nowMillis: Long = System.currentTimeMillis(),
    zone: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.getDefault(),
): String {
    if (timeMillis == null) return "--:--"
    val time = Instant.ofEpochMilli(timeMillis).atZone(zone)
    val sameDay = time.toLocalDate() == nowMillis.toLocalDate(zone)
    val pattern = if (sameDay) "HH:mm" else "dd MMM HH:mm"
    return time.format(DateTimeFormatter.ofPattern(pattern, locale))
}
