package calendar.alarm.calendar

data class CalendarSettings(
    // Calendar identity (never changes)
    val id: Long,
    val calendarName: String,
    val accountName: String,
    val accountType: String,
    // User configuration
    val sync: Boolean,
    val nickname: String,
    val colorHex: String,
    val ringtone: String,
    val offset: Int,
    val allDayOffset: Int = 4 * 60,
)
