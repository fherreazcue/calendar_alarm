package calendar.alarm.calendar

import android.content.ContentUris
import android.content.Context
import android.provider.CalendarContract
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

import calendar.alarm.data.CalendarSettingsEntity
import calendar.alarm.data.EventSettingsEntity
import calendar.alarm.data.ScheduledAlarmEntity
import calendar.alarm.data.DatabaseProvider
import calendar.alarm.data.SyncStatusStore
import calendar.alarm.data.DEFAULT_CALENDAR_COLOR
import calendar.alarm.data.toOpaqueColorHex
import calendar.alarm.data.toCalendarSettings
import calendar.alarm.data.toCalendarEvent
import calendar.alarm.alarm.AlarmScheduler
import calendar.alarm.alarm.SchedulerAction

/** Use the shared instance (Context.app.repository) rather than creating new ones. */
class CalendarRepository(
    private val context: Context,
    private val scheduler: AlarmScheduler,
) {

    private val dao = DatabaseProvider.getDatabase(context).settingsDao()
    // Syncs can be started by the app and the background worker at the same time
    private val syncMutex = Mutex()
    private val syncStatus = SyncStatusStore(context)

    fun observeLastSynced(): kotlinx.coroutines.flow.Flow<Long?> = syncStatus.lastSynced

    suspend fun syncAlarmsWithCalendar() = syncMutex.withLock {
        val calendars = getCalendars()
        val events = getEvents()
        val alarmsEnd = System.currentTimeMillis() + ALARMS_WINDOW_DAYS * DAY_MILLIS
        val currentAlarms = observeScheduledAlarms().first()
        val currentAlarmsIds = currentAlarms.map { it.eventId }.toMutableSet()
        events.forEach { event ->
            val parentCalendar = calendars.find { it.id == event.calendarId }
            val isSyncEnabled = parentCalendar?.sync == true || event.calendarId == SNOOZE_CALENDAR_ID
            if (isSyncEnabled && event.alarmEnabled && event.startTime < alarmsEnd) {
                // Find the offset from the matching calendar
                val offset = alarmOffsetMinutes(event, parentCalendar)

                val result = scheduler.scheduleAlarm(event, offset, snoozeMinutes(parentCalendar))
                when (result) {
                    is SchedulerAction.Scheduled -> insertScheduledAlarm(result.entity)
                    is SchedulerAction.Cancelled -> deleteScheduledAlarm(result.eventId)
                    else -> {}
                }
            } else {
                val eventId = scheduler.cancelAlarm(event)
                eventId?.let { deleteScheduledAlarm(it) }
            }
            currentAlarmsIds.remove(event.id)
        }
        currentAlarmsIds.forEach { orphanId ->
            val alarm = currentAlarms.find { it.eventId == orphanId }
            if (alarm != null) {
                if (alarm.calendarId == SNOOZE_CALENDAR_ID && alarm.triggerTime > System.currentTimeMillis()) {
                    return@forEach
                }
                val orphanedEvent = CalendarEvent(
                    orphanId,
                    "Orphaned - ${alarm.title}",
                    alarm.startTime,
                    0,
                    false,
                    alarm.calendarId,
                    "No longer maters",
                    true,
                )
                scheduler.cancelAlarm(orphanedEvent)
                deleteScheduledAlarm(orphanId)
            }
        }
        syncStatus.markSynced()
    }

    suspend fun saveEventSettings(event: CalendarEvent){
        val eventEntity = EventSettingsEntity(
            // Event identity
            eventId = event.id,
            eventTitle = event.title,
            eventStartTime = event.startTime,
            eventEndTime = event.endTime,
            isAllDay = event.isAllDay,
            calendarId = event.calendarId,
            calendarName = event.calendarName,
            // User configuration
            alarmEnabled = event.alarmEnabled,
            ringtone = event.ringtone,
            snoozeCount = event.snoozeCount,
        )
        dao.insertEvent(eventEntity)
    }

    fun observeEvents(): kotlinx.coroutines.flow.Flow<List<CalendarEvent>> {
        return dao.getAllEvents().map { flow -> flow.map { eventEntity -> eventEntity.toCalendarEvent() }}
    }

    suspend fun getStoredEvents(): List<CalendarEvent> {
        return observeEvents().first()
    }

    suspend fun getEvents(): List<CalendarEvent> {
        // Fetch stored settings
        val existingCalendarsMap = getStoredCalendars().associateBy { it.id }
        val existingEvents = getStoredEvents()
        val existingEventsMap = existingEvents.associateBy { it.id }
        val currentEventIds = existingEvents.map { it.id }.toMutableSet()

        // Start from empty list
        val events = mutableListOf<CalendarEvent>()

        // Query upcoming events
        // Only use event instances from now until EVENTS_WINDOW_DAYS from now.
        // All-day events are stored in UTC, so query from a day earlier and filter on their
        // local start below (west of UTC, tomorrow's all-day events start "before now" in UTC)
        val now = System.currentTimeMillis()
        val queryFrom = now - DAY_MILLIS
        val until = now + EVENTS_WINDOW_DAYS * DAY_MILLIS
        val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
        ContentUris.appendId(builder, queryFrom)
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
            arrayOf(queryFrom.toString()),
            CalendarContract.Instances.BEGIN + " ASC"
        )

        // Add or update upcoming events to list
        eventCursor?.use {
            val idIdx = it.getColumnIndex(CalendarContract.Instances._ID)
            val titleIdx = it.getColumnIndex(CalendarContract.Instances.TITLE)
            val startIdx = it.getColumnIndex(CalendarContract.Instances.BEGIN)
            val endIdx = it.getColumnIndex(CalendarContract.Instances.END)
            val calIdIdx = it.getColumnIndex(CalendarContract.Instances.CALENDAR_ID)
            val allDayIdx = it.getColumnIndex(CalendarContract.Instances.ALL_DAY)
            while (it.moveToNext()) {
                val isAllDay = it.getInt(allDayIdx) == 1
                val startTime = it.getLong(startIdx).let { t -> if (isAllDay) allDayUtcToLocal(t) else t }
                val endTime = it.getLong(endIdx).let { t -> if (isAllDay) allDayUtcToLocal(t) else t }
                if (startTime < now) continue
                val calId = it.getLong(calIdIdx)
                val eventId = it.getLong(idIdx)
                val calName = existingCalendarsMap[calId]?.nickname ?: "Unknown"
                val calRingtone = existingCalendarsMap[calId]?.ringtone ?: "default"
                val existingEvent = existingEventsMap[eventId]
                val eventEntity = EventSettingsEntity(
                    // Event identity
                    eventId = eventId,
                    eventTitle = it.getString(titleIdx) ?: "",
                    eventStartTime = startTime,
                    eventEndTime = endTime,
                    isAllDay = isAllDay,
                    calendarId = calId,
                    calendarName = calName,
                    // User configuration
                    alarmEnabled = existingEvent?.alarmEnabled ?: true,
                    ringtone = existingEvent?.ringtone ?: calRingtone,
                    snoozeCount = existingEvent?.snoozeCount ?: 0,
                )
                dao.insertEvent(eventEntity)
                events.add(eventEntity.toCalendarEvent())
                currentEventIds.remove(eventId)
            }
        }

        // Find events for snoozed alarms
        val snoozeEvents = existingEventsMap.filter {
            it.value.calendarId == SNOOZE_CALENDAR_ID
            && it.value.startTime > now
        }
        // Add snoozed events to list
        snoozeEvents.forEach { (eventId, event) ->
            events.add(event)
            currentEventIds.remove(eventId)
        }

        // Delete orphaned events
        currentEventIds.forEach { orphanId ->
            dao.deleteEvent(orphanId)
        }

        return events
    }

    suspend fun saveCalendarSettings(settings: List<CalendarSettings>) {
        settings.forEach { saveCalendarSetting(it) }
    }

    suspend fun saveCalendarSetting(setting: CalendarSettings) {
        dao.insertCalendar(
            CalendarSettingsEntity(
                calendarId = setting.id,
                calendarName = setting.calendarName,
                accountName = setting.accountName,
                accountType = setting.accountType,
                sync = setting.sync,
                nickname = setting.nickname,
                colorHex = setting.colorHex.toOpaqueColorHex(),
                ringtone = setting.ringtone,
                offset = setting.offset,
                allDayOffset = setting.allDayOffset,
            )
        )
    }

    fun observeCalendarSettings(): kotlinx.coroutines.flow.Flow<List<CalendarSettings>> {
        return dao.getAllCalendars().map { flow -> flow.map { calEntity -> calEntity.toCalendarSettings() }}
    }

    suspend fun getStoredCalendars(): List<CalendarSettings> {
        return observeCalendarSettings().first()
    }

    suspend fun getCalendars(): List<CalendarSettings> {
        val existingCalendars = getStoredCalendars()
        val existingMap = existingCalendars.associateBy { it.id }
        val currentCalendarIds = existingCalendars.map { it.id }.toMutableSet()

        // Start from empty list
        val calendars = mutableListOf<CalendarSettings>()

        // Query calendars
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

        // Add or update calendars in db
        cursor?.use { cursor ->
            val idIdx = cursor.getColumnIndex(CalendarContract.Calendars._ID)
            val nameIdx = cursor.getColumnIndex(CalendarContract.Calendars.CALENDAR_DISPLAY_NAME)
            val accountNameIdx = cursor.getColumnIndex(CalendarContract.Calendars.ACCOUNT_NAME)
            val accountTypeIdx = cursor.getColumnIndex(CalendarContract.Calendars.ACCOUNT_TYPE)
            while (cursor.moveToNext()) {
                val calendarId = cursor.getLong(idIdx)
                val calendarName = cursor.getString(nameIdx) ?: "Unknown"
                val existingSetting = existingMap[cursor.getLong(idIdx)]
                val settingsEntity = CalendarSettingsEntity(
                    // Calendar identity
                    calendarId = calendarId,
                    calendarName =  calendarName,
                    accountName = cursor.getString(accountNameIdx) ?: "Unknown",
                    accountType = cursor.getString(accountTypeIdx) ?: "Unknown",
                    // User configuration
                    sync = existingSetting?.sync ?: true,
                    nickname = existingSetting?.nickname ?: calendarName,
                    colorHex = existingSetting?.colorHex?.toOpaqueColorHex() ?: DEFAULT_CALENDAR_COLOR,
                    ringtone = existingSetting?.ringtone ?: "default",
                    offset = existingSetting?.offset ?: 5,
                    allDayOffset = existingSetting?.allDayOffset ?: (4 * 60),
                )
                dao.insertCalendar(settingsEntity)
                calendars.add(settingsEntity.toCalendarSettings())
                currentCalendarIds.remove(calendarId)
            }
        }

        // Delete orphaned calendars
        currentCalendarIds.forEach { orphanId ->
            dao.deleteCalendar(orphanId)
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
