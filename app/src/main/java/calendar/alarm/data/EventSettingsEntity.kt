package calendar.alarm.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "event_settings")
data class EventSettingsEntity(
    @PrimaryKey val eventId: Long,
    val calendarId: Long,
    val alarmEnabled: Boolean = true,
    val alarmOffset: Int = 5,
    val ringtone: String = "default"
)
