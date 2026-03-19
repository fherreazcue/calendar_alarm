package calendar.alarm.calendar

import android.content.ContentUris
import android.content.Context
import android.provider.CalendarContract
import kotlinx.coroutines.flow.first

import calendar.alarm.data.CalendarSettingsEntity
import calendar.alarm.data.EventSettingsEntity
import calendar.alarm.data.ScheduledAlarmEntity
import calendar.alarm.data.DatabaseProvider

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
                offset = setting.offset,
                allDayOffset = setting.allDayOffset,
            )
        )
    }

    suspend fun saveEventSetting(
        eventId: Long,
        eventTitle: String = "Event",
        eventStartTime: Long = 0L,
        eventEndTime: Long = 0L,
        calendarId: Long,
        calendarName: String = "Unknown",
        alarmEnabled: Boolean,
        alarmOffset: Int,
        ringtone: String = "default",
        snoozeCount: Int = 0,
    ) {
        dao.insertEvent(
            EventSettingsEntity(
                eventId = eventId,
                eventTitle = eventTitle,
                eventStartTime = eventStartTime,
                eventEndTime = eventEndTime,
                calendarId = calendarId,
                calendarName = calendarName,
                alarmEnabled = alarmEnabled,
                alarmOffset = alarmOffset,
                ringtone = ringtone,
                snoozeCount = snoozeCount,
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
        val storedEvents = getStoredEvents().associateBy { it.eventId }

        // Query System Calendars
        val calendarCursor = context.contentResolver.query(
            CalendarContract.Calendars.CONTENT_URI,
            arrayOf(CalendarContract.Calendars._ID, CalendarContract.Calendars.CALENDAR_DISPLAY_NAME),
            null, null, null
        )
        // Combine with stored calendars to persist saved settings
        val calendarMap = mutableMapOf<Long, String>()
        calendarCursor?.use {
            val idIdx = it.getColumnIndex(CalendarContract.Calendars._ID)
            val nameIdx = it.getColumnIndex(CalendarContract.Calendars.CALENDAR_DISPLAY_NAME)
            while (it.moveToNext()) {
                calendarMap[it.getLong(idIdx)] = it.getString(nameIdx) ?: "Unknown"
            }
        }

        // Start from empty list
        val events = mutableListOf<CalendarEvent>()

        // Query upcoming events
        // Only use event instances from now until 14 days from now
        val now = System.currentTimeMillis()
        val until = now + 14 * (24 * 60 * 60 * 1000L)
        val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
        ContentUris.appendId(builder, now)
        ContentUris.appendId(builder, until)
        val uri = builder.build()
        val projection = arrayOf(
            CalendarContract.Instances._ID,
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.END,
            CalendarContract.Instances.CALENDAR_ID,
            CalendarContract.Instances.ALL_DAY,
        )
        val eventCursor = context.contentResolver.query(
            uri,
            projection,
            "${CalendarContract.Instances.BEGIN} >= ?",
            arrayOf(now.toString()),
            CalendarContract.Instances.BEGIN + " ASC"
        )
        // Add upcoming events to list
        eventCursor?.use {
            val idIdx = it.getColumnIndex(CalendarContract.Instances._ID)
            val titleIdx = it.getColumnIndex(CalendarContract.Instances.TITLE)
            val startIdx = it.getColumnIndex(CalendarContract.Instances.BEGIN)
            val endIdx = it.getColumnIndex(CalendarContract.Instances.END)
            val calIdIdx = it.getColumnIndex(CalendarContract.Instances.CALENDAR_ID)
            val allDayIdx = it.getColumnIndex(CalendarContract.Instances.ALL_DAY)
            while (it.moveToNext()) {
                val calId = it.getLong(calIdIdx)
                val eventId = it.getLong(idIdx)
                val calName = existingMap[calId]?.nickname ?: calendarMap[calId] ?: "Unknown"
                val calRingtone = existingMap[calId]?.ringtone ?: "default"
                val stored = storedEvents[eventId]
                events.add(
                    CalendarEvent(
                        id = eventId,
                        title = it.getString(titleIdx) ?: "",
                        startTime = it.getLong(startIdx),
                        endTime = it.getLong(endIdx),
                        isAllDay = it.getInt(allDayIdx) == 1,
                        calendarId = calId,
                        calendarName = calName,
                        alarmEnabled = stored?.alarmEnabled ?: true,
                        ringtone = stored?.ringtone ?: calRingtone,
                    )
                )
            }
        }

        // Find events for snoozed alarms
        val snoozeEvents = storedEvents.filter {
            it.value.calendarId == -42L
            && it.value.eventStartTime > now
        }
        // Add snoozed events to list
        snoozeEvents.forEach { (eventId, event) ->
            events.add(
                CalendarEvent(
                    id = eventId,
                    title = event.eventTitle,
                    startTime = event.eventStartTime,
                    endTime = event.eventEndTime,
                    calendarId = event.calendarId,
                    calendarName = event.calendarName,
                    alarmEnabled = event.alarmEnabled,
                    ringtone = event.ringtone,
                    snoozeCount = event.snoozeCount,
                )
            )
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
                        offset = existingSetting?.offset ?: 5,
                        allDayOffset = existingSetting?.allDayOffset ?: (4 * 60),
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
