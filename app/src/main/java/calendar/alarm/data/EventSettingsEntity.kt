package calendar.alarm.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import calendar.alarm.calendar.CalendarEvent

@Entity(tableName = "event_settings")
data class EventSettingsEntity(
    @PrimaryKey val eventId: Long,
    val eventTitle: String,
    val eventStartTime: Long,
    val eventEndTime: Long,
    val isAllDay: Boolean = false,
    val calendarId: Long,
    val calendarName: String,
    val alarmEnabled: Boolean = true,
    val ringtone: String = "default",
    val snoozeCount: Int = 0,
)

fun EventSettingsEntity.toCalendarEvent() = CalendarEvent(
    id = this.eventId,
    title = this.eventTitle,
    startTime = this.eventStartTime,
    endTime = this.eventEndTime,
    isAllDay = this.isAllDay,
    calendarId = this.calendarId,
    calendarName = this.calendarName,
    alarmEnabled = this.alarmEnabled,
    ringtone = this.ringtone,
    snoozeCount = this.snoozeCount,
)
