package calendar.alarm.viewmodel

import calendar.alarm.calendar.CalendarEvent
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
)

data class CalendarsUiState(
    val calendars: List<CalendarSettings> = emptyList(),
    val lastSynced: Long? = null,
)

data class AlarmsUiState(
    val alarms: List<ScheduledAlarmEntity> = emptyList(),
    val calendarColors: Map<Long, String> = emptyMap(),
    val lastSynced: Long? = null,
)
