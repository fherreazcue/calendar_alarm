package calendar.alarm.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        CalendarSettingsEntity::class,
        EventSettingsEntity::class,
        ScheduledAlarmEntity::class,
    ],
    version = 8,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun settingsDao(): SettingsDao
}
