package calendar.alarm.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calendar_settings")
data class CalendarSettingsEntity(
    @PrimaryKey val calendarId: Long,
    val calendarName: String,
    val accountName: String,
    val accountType: String,
    val sync: Boolean = true,
    val nickname: String = "",
    val colorHex: String = "#11aaccee",
    val ringtone: String = "default",
    val offset: Int = 0,
    val allDayOffset: Int = 4 * 60,
)
