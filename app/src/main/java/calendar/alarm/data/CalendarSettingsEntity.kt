package calendar.alarm.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import calendar.alarm.calendar.CalendarSettings

const val DEFAULT_CALENDAR_COLOR = "#EEFFFF"

private const val LEGACY_DEFAULT_CALENDAR_COLOR = "#11aaccee"

/**
 * Calendar colours are stored opaque (#RRGGBB); any transparency is applied when drawing.
 * Older versions defaulted to the ARGB value "#11aaccee": replace it with the new default,
 * and drop the alpha channel from any other ARGB value.
 */
fun String.toOpaqueColorHex(): String = when {
    equals(LEGACY_DEFAULT_CALENDAR_COLOR, ignoreCase = true) -> DEFAULT_CALENDAR_COLOR
    length == 9 && startsWith("#") -> "#" + substring(3).uppercase()
    else -> this
}

@Entity(tableName = "calendar_settings")
data class CalendarSettingsEntity(
    @PrimaryKey val calendarId: Long,
    val calendarName: String,
    val accountName: String,
    val accountType: String,
    val sync: Boolean = true,
    val nickname: String = "",
    val colorHex: String = DEFAULT_CALENDAR_COLOR,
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
