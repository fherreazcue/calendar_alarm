package calendar.alarm.calendar

data class CalendarEvent(
    val id: Long,
    val title: String,
    val startTime: Long,
    val endTime: Long,
    val isAllDay: Boolean = false,
    val calendarId: Long,
    val calendarName: String,
    val alarmEnabled: Boolean,
    val offset: Int = 0,
    val ringtone: String = "default",
    val snoozeCount: Int = 0,
)
