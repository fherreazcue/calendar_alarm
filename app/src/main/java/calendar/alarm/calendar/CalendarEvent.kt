package calendar.alarm.calendar

/** Calendar ID of snoozed alarms: they are stored as events, but belong to no real calendar. */
const val SNOOZE_CALENDAR_ID = -42L

data class CalendarEvent(
    val id: Long,
    val title: String,
    val startTime: Long,
    val endTime: Long,
    val isAllDay: Boolean = false,
    val calendarId: Long,
    val calendarName: String,
    val alarmEnabled: Boolean,
    val ringtone: String = "default",
    val snoozeCount: Int = 0,
)
