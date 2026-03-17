package calendar.alarm.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

import calendar.alarm.calendar.CalendarEvent
import calendar.alarm.calendar.CalendarSettings
import calendar.alarm.calendar.CalendarRepository
import calendar.alarm.data.CalendarSettingsEntity
import calendar.alarm.alarm.AlarmScheduler

class CalendarViewModel(
    private val repo: CalendarRepository,
    private val scheduler: AlarmScheduler,
) : ViewModel() {
    private var isSyncing = false

    var calendars = mutableStateListOf<CalendarSettings>()
        private set

    var events = mutableStateListOf<CalendarEvent>()
        private set

    fun loadCalendarsAndEvents() {
        if (isSyncing) return
        viewModelScope.launch {
            try {
                isSyncing = true
                kotlinx.coroutines.delay(500)
                val stored = repo.getStoredCalendars().map { it.toCalendarSettings() }
                calendars.clear()
                calendars.addAll(repo.getCalendars(existingCalendars = stored))

                events.clear()
                events.addAll(repo.getEvents(existingCalendars = stored))

                syncAlarmsWithDatabase(events)
            } finally {
                isSyncing = false
            }
        }
    }

    private fun syncAlarmsWithDatabase(events: List<CalendarEvent>) {
        events.forEach { event ->
            val windowEnd = System.currentTimeMillis() + (3 * 24 * 60 * 60 * 1000L) // 3 days from now
            val parentCalendar = calendars.find { it.id == event.calendarId }
            val isSyncEnabled = parentCalendar?.sync == true
            if (isSyncEnabled && event.alarmEnabled && event.startTime < windowEnd) {
                // Find the offset from the matching calendar
                val cal = calendars.find { it.id == event.calendarId }
                val offset = cal?.offset ?: 0

                scheduler.scheduleAlarm(event, offset)
            } else {
                scheduler.cancelAlarm(event)
            }
        }
    }

    fun updateCalendar(setting: CalendarSettings) {
        viewModelScope.launch {
            repo.saveCalendarSetting(setting)
            calendars.replaceAll { if (it.id == setting.id) setting else it }
        }
        events.replaceAll { event ->
            if (event.calendarId == setting.id) {
                event.copy(calendarName = setting.nickname)
            } else {
                event
            }
        }
    }

    fun updateEvent(eventId: Long, alarmEnabled: Boolean, offset: Int, ringtone: String) {
        viewModelScope.launch {
            repo.saveEventSetting(eventId, alarmEnabled, offset, ringtone)

            val event = events.find { it.id == eventId }

            if (event != null) {
                if (alarmEnabled) {
                    scheduler.scheduleAlarm(event, offset)
                } else {
                    scheduler.cancelAlarm(event)
                }
            }

            events.replaceAll {
                if (it.id == eventId) it.copy(alarmEnabled = alarmEnabled) else it
            }
        }
    }
}

/** Helper to convert entity → CalendarSettings */
private fun CalendarSettingsEntity.toCalendarSettings() = CalendarSettings(
    id = this.calendarId,
    calendarName = this.calendarName,
    accountName = this.accountName,
    accountType = this.accountType,
    sync = this.sync,
    nickname = this.nickname,
    colorHex = this.colorHex,
    ringtone = this.ringtone,
    offset = this.offset
)
