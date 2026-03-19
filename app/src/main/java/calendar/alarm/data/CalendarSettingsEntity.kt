package calendar.alarm.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import calendar.alarm.calendar.CalendarSettings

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

fun CalendarSettingsEntity.toCalendarSettings() = CalendarSettings(
    id = this.calendarId,
    calendarName = this.calendarName,
    accountName = this.accountName,
    accountType = this.accountType,
    sync = this.sync,
    nickname = this.nickname,
    colorHex = this.colorHex,
    ringtone = this.ringtone,
    offset = this.offset,
    allDayOffset = this.allDayOffset,
)
