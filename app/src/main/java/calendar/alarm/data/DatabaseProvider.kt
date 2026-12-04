package calendar.alarm.data

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    @Volatile
    private var db: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return db ?: synchronized(this) {
            db?.let { return it }
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "calendar_alarm_db"
            )
                .addMigrations(MIGRATION_8_9)
                .build()
            db = instance
            instance
        }
    }
}
