package calendar.alarm.data

import androidx.room.Entity
import androidx.room.PrimaryKey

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
    val alarmOffset: Int = 0,
    val ringtone: String = "default",
    val snoozeCount: Int = 0,
)
