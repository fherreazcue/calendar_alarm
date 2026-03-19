package calendar.alarm.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scheduled_alarms")
data class ScheduledAlarmEntity(
    @PrimaryKey val eventId: Long,
    val calendarId: Long,
    val title: String,
    val triggerTime: Long,
    val startTime: Long,
    val requestCode: Int
)
