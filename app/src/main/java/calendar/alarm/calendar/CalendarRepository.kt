package calendar.alarm.calendar

import android.content.Context
import android.provider.CalendarContract
import kotlinx.coroutines.flow.first

import calendar.alarm.data.CalendarSettingsEntity
import calendar.alarm.data.EventSettingsEntity
import calendar.alarm.data.ScheduledAlarmEntity
import calendar.alarm.data.DatabaseProvider
import kotlinx.coroutines.flow.StateFlow


class CalendarRepository(private val context: Context) {

    private val dao = DatabaseProvider.getDatabase(context).settingsDao()

    suspend fun saveCalendarSetting(setting: CalendarSettings) {
        dao.insertCalendar(
            CalendarSettingsEntity(
                calendarId = setting.id,
                calendarName = setting.calendarName,
                accountName = setting.accountName,
                accountType = setting.accountType,
                sync = setting.sync,
                nickname = setting.nickname,
                colorHex = setting.colorHex,
                ringtone = setting.ringtone,
                offset = setting.offset
            )
        )
    }

    suspend fun saveEventSetting(eventId: Long, alarmEnabled: Boolean, offset: Int, ringtone: String) {
        dao.insertEvent(
            EventSettingsEntity(
                eventId = eventId,
                calendarId = 0, // optional: you can store the calendarId if needed
                alarmEnabled = alarmEnabled,
                alarmOffset = offset,
                ringtone = ringtone
            )
        )
    }

    suspend fun getStoredCalendars(): List<CalendarSettingsEntity> {
        return dao.getAllCalendars().first() // collect Flow once
    }

    suspend fun getStoredEvents(): List<EventSettingsEntity> {
        return dao.getAllEvents().first()
    }

    suspend fun getEvents(existingCalendars: List<CalendarSettings>): List<CalendarEvent> {
        // Fetch stored settings
        val existingMap = existingCalendars.associateBy { it.id }
        val storedEvents = dao.getAllEvents().first().associateBy { it.eventId }

        // Query System Calendars
        val calendarCursor = context.contentResolver.query(
            CalendarContract.Calendars.CONTENT_URI,
            arrayOf(CalendarContract.Calendars._ID, CalendarContract.Calendars.CALENDAR_DISPLAY_NAME),
            null, null, null
        )

        // Combine with stored calendars
        val calendarMap = mutableMapOf<Long, String>()
        calendarCursor?.use {
            val idIdx = it.getColumnIndex(CalendarContract.Calendars._ID)
            val nameIdx = it.getColumnIndex(CalendarContract.Calendars.CALENDAR_DISPLAY_NAME)
            while (it.moveToNext()) {
                calendarMap[it.getLong(idIdx)] = it.getString(nameIdx) ?: "Unknown"
            }
        }

        // Query upcoming events
        val projection = arrayOf(
            CalendarContract.Events._ID,
            CalendarContract.Events.TITLE,
            CalendarContract.Events.DTSTART,
            CalendarContract.Events.DTEND,
            CalendarContract.Events.CALENDAR_ID
        )

        val now = System.currentTimeMillis()
        val selection = "${CalendarContract.Events.DTSTART} >= ?"
        val selectionArgs = arrayOf(now.toString())

        val eventCursor = context.contentResolver.query(
            CalendarContract.Events.CONTENT_URI,
            projection,
            selection,
            selectionArgs,
            CalendarContract.Events.DTSTART + " ASC"
        )

        val events = mutableListOf<CalendarEvent>()
        eventCursor?.use {
            val idIdx = it.getColumnIndex(CalendarContract.Events._ID)
            val titleIdx = it.getColumnIndex(CalendarContract.Events.TITLE)
            val startIdx = it.getColumnIndex(CalendarContract.Events.DTSTART)
            val endIdx = it.getColumnIndex(CalendarContract.Events.DTEND)
            val calIdIdx = it.getColumnIndex(CalendarContract.Events.CALENDAR_ID)

            while (it.moveToNext()) {
                val calId = it.getLong(calIdIdx)
                val eventId = it.getLong(idIdx)
                val calName = existingMap[calId]?.nickname ?: calendarMap[calId] ?: "Unknown"
                val stored = storedEvents[eventId]

                events.add(
                    CalendarEvent(
                        id = eventId,
                        title = it.getString(titleIdx) ?: "",
                        startTime = it.getLong(startIdx),
                        endTime = it.getLong(endIdx),
                        calendarId = calId,
                        calendarName = calName,
                        alarmEnabled = stored?.alarmEnabled ?: true,
                    )
                )
            }
        }

        return events
    }

    fun getCalendars(existingCalendars: List<CalendarSettings>): List<CalendarSettings> {
        val calendars = mutableListOf<CalendarSettings>()

        val existingMap = existingCalendars.associateBy { it.id }

        val cursor = context.contentResolver.query(
            CalendarContract.Calendars.CONTENT_URI,
            arrayOf(
                CalendarContract.Calendars._ID,
                CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
                CalendarContract.Calendars.ACCOUNT_NAME,
                CalendarContract.Calendars.ACCOUNT_TYPE
            ),
            null, null, null
        )

        cursor?.use { cursor ->
            val idIdx = cursor.getColumnIndex(CalendarContract.Calendars._ID)
            val nameIdx = cursor.getColumnIndex(CalendarContract.Calendars.CALENDAR_DISPLAY_NAME)
            val accountNameIdx = cursor.getColumnIndex(CalendarContract.Calendars.ACCOUNT_NAME)
            val accountTypeIdx = cursor.getColumnIndex(CalendarContract.Calendars.ACCOUNT_TYPE)

            while (cursor.moveToNext()) {
                val existingSetting = existingMap[cursor.getLong(idIdx)]
                calendars.add(
                    CalendarSettings(
                        // Calendar identity
                        id = cursor.getLong(idIdx),
                        calendarName =  cursor.getString(nameIdx) ?: "Unknown",
                        accountName = cursor.getString(accountNameIdx) ?: "Unknown",
                        accountType = cursor.getString(accountTypeIdx) ?: "Unknown",
                        // User configuration
                        sync = existingSetting?.sync ?: true,
                        nickname = existingSetting?.nickname ?: cursor.getString(nameIdx) ?: "Unknown",
                        colorHex = existingSetting?.colorHex ?: "#11aaccee",
                        ringtone = existingSetting?.ringtone ?: "default",
                        offset = existingSetting?.offset ?: 5
                    )
                )
            }
        }

        return calendars
    }

    fun observeScheduledAlarms(): kotlinx.coroutines.flow.Flow<List<ScheduledAlarmEntity>> {
        return dao.getScheduledAlarms()
    }

    suspend fun insertScheduledAlarm(alarm: ScheduledAlarmEntity) {
        dao.insertScheduledAlarm(alarm)
    }

    suspend fun deleteScheduledAlarm(eventId: Long) {
        dao.deleteScheduledAlarm(eventId)
    }

}
