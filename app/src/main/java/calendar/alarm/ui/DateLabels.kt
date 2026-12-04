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

/** Event time column text: "All day" or "09:00 - 12:00". */
fun eventTimeRange(
    startMillis: Long,
    endMillis: Long,
    isAllDay: Boolean,
    zone: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.getDefault(),
): String {
    if (isAllDay) return "All day"
    val formatter = DateTimeFormatter.ofPattern("HH:mm", locale)
    val start = Instant.ofEpochMilli(startMillis).atZone(zone).format(formatter)
    val end = Instant.ofEpochMilli(endMillis).atZone(zone).format(formatter)
    return "$start - $end"
}

/**
 * Alarm line under the event time: "Alarm off", "Alarm passed (20:00)", "Alarm at 08:55",
 * or "Alarm at 20:00 (Wed)" when the alarm rings on a different day than the event starts
 * (e.g. all-day events).
 */
fun eventAlarmLabel(
    alarmMillis: Long?,
    eventStartMillis: Long,
    nowMillis: Long = System.currentTimeMillis(),
    zone: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.getDefault(),
): String {
    if (alarmMillis == null) return "Alarm off"
    val alarm = Instant.ofEpochMilli(alarmMillis).atZone(zone)
    val time = alarm.format(DateTimeFormatter.ofPattern("HH:mm", locale))
    if (alarmMillis <= nowMillis) return "Alarm passed ($time)"
    return if (alarm.toLocalDate() == eventStartMillis.toLocalDate(zone)) {
        "Alarm at $time"
    } else {
        "Alarm at $time (${alarm.format(DateTimeFormatter.ofPattern("EEE", locale))})"
    }
}

/** When the event starts, on the alarm screen: "Today, 09:00", "Tomorrow, all day" or "Mon 07 Dec, 09:00". */
fun alarmEventTime(
    startMillis: Long,
    isAllDay: Boolean,
    nowMillis: Long = System.currentTimeMillis(),
    zone: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.getDefault(),
): String {
    val start = Instant.ofEpochMilli(startMillis).atZone(zone)
    val today = nowMillis.toLocalDate(zone)
    val day = when (start.toLocalDate()) {
        today -> "Today"
        today.plusDays(1) -> "Tomorrow"
        else -> start.format(DateTimeFormatter.ofPattern("EEE dd MMM", locale))
    }
    val time = if (isAllDay) "all day" else start.format(DateTimeFormatter.ofPattern("HH:mm", locale))
    return "$day, $time"
}
