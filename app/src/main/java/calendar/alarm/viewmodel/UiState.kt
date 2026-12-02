package calendar.alarm.viewmodel

import calendar.alarm.calendar.ALARMS_WINDOW_DAYS
import calendar.alarm.calendar.CalendarEvent
import calendar.alarm.calendar.EVENTS_WINDOW_DAYS
import calendar.alarm.calendar.CalendarSettings
import calendar.alarm.data.ScheduledAlarmEntity

/** An event as shown in the events list, joined with its calendar and alarm state. */
data class EventRow(
    val event: CalendarEvent,
    val colorHex: String?,
    /** When the alarm rings (epoch millis), or null if the alarm is disabled. */
    val alarmTime: Long?,
    /** True if an alarm is actually scheduled; false if [alarmTime] is only calculated. */
    val alarmScheduled: Boolean,
)

data class EventsUiState(
    val rows: List<EventRow> = emptyList(),
    val lastSynced: Long? = null,
) {
    val statusMessage: String
        get() = when (rows.size) {
            0 -> "No upcoming events in the next $EVENTS_WINDOW_DAYS days"
            1 -> "1 upcoming event in the next $EVENTS_WINDOW_DAYS days"
            else -> "${rows.size} upcoming events in the next $EVENTS_WINDOW_DAYS days"
        }
}

data class CalendarsUiState(
    val calendars: List<CalendarSettings> = emptyList(),
    /** Human-readable ringtone titles, keyed by ringtone URI string. */
    val ringtoneTitles: Map<String, String> = emptyMap(),
    val lastSynced: Long? = null,
) {
    val statusMessage: String
        get() {
            if (calendars.isEmpty()) return "No calendars found on this device"
            val synced = calendars.count { it.sync }
            val accounts = calendars.map { it.accountName }.distinct().size
            return "Sync on for $synced of ${plural(calendars.size, "calendar")} " +
                "from ${plural(accounts, "account")}"
        }
}

data class AlarmsUiState(
    val alarms: List<ScheduledAlarmEntity> = emptyList(),
    val calendarColors: Map<Long, String> = emptyMap(),
    val lastSynced: Long? = null,
) {
    val statusMessage: String
        get() = when (alarms.size) {
            0 -> "No alarms scheduled in the next $ALARMS_WINDOW_DAYS days"
            else -> "${plural(alarms.size, "alarm")} scheduled in the next $ALARMS_WINDOW_DAYS days"
        }
}

private fun plural(count: Int, noun: String) = if (count == 1) "1 $noun" else "$count ${noun}s"
