package calendar.alarm.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SettingsDao {

    // Calendar settings
    @Query("SELECT * FROM calendar_settings")
    fun getAllCalendars(): Flow<List<CalendarSettingsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalendar(setting: CalendarSettingsEntity)

    @Update
    suspend fun updateCalendar(setting: CalendarSettingsEntity)

    @Query("DELETE FROM calendar_settings WHERE calendarId = :calendarId")
    suspend fun deleteCalendar(calendarId: Long)

    // Event settings
    @Query("SELECT * FROM event_settings")
    fun getAllEvents(): Flow<List<EventSettingsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(setting: EventSettingsEntity)

    @Update
    suspend fun updateEvent(setting: EventSettingsEntity)

    @Query("DELETE FROM event_settings WHERE eventId = :eventId")
    suspend fun deleteEvent(eventId: Long)

    @Query("SELECT * FROM scheduled_alarms ORDER BY triggerTime ASC")
    fun getScheduledAlarms(): Flow<List<ScheduledAlarmEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScheduledAlarm(alarm: ScheduledAlarmEntity)

    @Query("DELETE FROM scheduled_alarms WHERE eventId = :eventId")
    suspend fun deleteScheduledAlarm(eventId: Long)

}
