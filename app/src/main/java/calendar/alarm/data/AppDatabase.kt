package calendar.alarm.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CalendarSettingsEntity::class,
        EventSettingsEntity::class,
        ScheduledAlarmEntity::class,
    ],
    version = 9,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun settingsDao(): SettingsDao
}

/**
 * 8 -> 9: drops the unused per-event alarm offset (alarms use their calendar's offsets).
 * SQLite on older Android versions cannot drop columns, so the table is copied instead.
 */
val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE event_settings_new (
                eventId INTEGER NOT NULL PRIMARY KEY,
                eventTitle TEXT NOT NULL,
                eventStartTime INTEGER NOT NULL,
                eventEndTime INTEGER NOT NULL,
                isAllDay INTEGER NOT NULL,
                calendarId INTEGER NOT NULL,
                calendarName TEXT NOT NULL,
                alarmEnabled INTEGER NOT NULL,
                ringtone TEXT NOT NULL,
                snoozeCount INTEGER NOT NULL
            )
            """.trimIndent()
        )
        val columns = "eventId, eventTitle, eventStartTime, eventEndTime, isAllDay, " +
            "calendarId, calendarName, alarmEnabled, ringtone, snoozeCount"
        db.execSQL("INSERT INTO event_settings_new ($columns) SELECT $columns FROM event_settings")
        db.execSQL("DROP TABLE event_settings")
        db.execSQL("ALTER TABLE event_settings_new RENAME TO event_settings")
    }
}
