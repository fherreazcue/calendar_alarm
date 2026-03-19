package calendar.alarm.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn

import calendar.alarm.calendar.CalendarEvent
import calendar.alarm.calendar.CalendarSettings
import calendar.alarm.calendar.CalendarRepository
import calendar.alarm.data.CalendarSettingsEntity
import calendar.alarm.data.ScheduledAlarmEntity
import calendar.alarm.alarm.AlarmScheduler
import calendar.alarm.alarm.SchedulerAction

class CalendarViewModel(
    private val repo: CalendarRepository,
    private val scheduler: AlarmScheduler,
) : ViewModel() {
    private var isSyncing = false

    var calendars = mutableStateListOf<CalendarSettings>()
        private set

    var events = mutableStateListOf<CalendarEvent>()
        private set

    val alarms: StateFlow<List<ScheduledAlarmEntity>> =
        repo.observeScheduledAlarms()
            .stateIn(viewModelScope,
                SharingStarted.WhileSubscribed(5000), emptyList())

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

    private suspend fun syncAlarmsWithDatabase(events: List<CalendarEvent>) {
        val windowEnd = System.currentTimeMillis() + (3 * 24 * 60 * 60 * 1000L) // 3 days from now
        val currentAlarms = repo.observeScheduledAlarms().first()
        val currentAlarmsIds = currentAlarms.map { it.eventId }.toMutableSet()
        events.forEach { event ->
            val parentCalendar = calendars.find { it.id == event.calendarId }
            val isSyncEnabled = parentCalendar?.sync == true || event.calendarId == -42L
            if (isSyncEnabled && event.alarmEnabled && event.startTime < windowEnd) {
                // Find the offset from the matching calendar
                val cal = calendars.find { it.id == event.calendarId }
                val offset = if(event.isAllDay) {
                    cal?.allDayOffset ?: (4 * 60)
                } else {
                    cal?.offset ?: 0
                }

                val result = scheduler.scheduleAlarm(event, offset)
                when (result) {
                    is SchedulerAction.Scheduled -> repo.insertScheduledAlarm(result.entity)
                    is SchedulerAction.Cancelled -> repo.deleteScheduledAlarm(result.eventId)
                    else -> {}
                }
            } else {
                val eventId = scheduler.cancelAlarm(event)
                eventId?.let { repo.deleteScheduledAlarm(it) }
            }
            currentAlarmsIds.remove(event.id)
        }
        currentAlarmsIds.forEach { orphanId ->
            val alarm = currentAlarms.find { it.eventId == orphanId }
            if (alarm != null) {
                if (alarm.calendarId == -42L && alarm.triggerTime > System.currentTimeMillis()) {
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
                    true
                )
                scheduler.cancelAlarm(orphanedEvent)
                repo.deleteScheduledAlarm(orphanId)
            }
        }
    }

    fun updateCalendar(setting: CalendarSettings) {
        viewModelScope.launch {
            repo.saveCalendarSetting(setting)
            calendars.replaceAll { if (it.id == setting.id) setting else it }

            events.replaceAll { event ->
                if (event.calendarId == setting.id) {
                    event.copy(calendarName = setting.nickname)
                } else {
                    event
                }
            }
            syncAlarmsWithDatabase(events)
        }
    }

    fun updateEvent(eventId: Long, calendarId: Long, alarmEnabled: Boolean, offset: Int, ringtone: String, snoozeCount: Int) {
        viewModelScope.launch {
            repo.saveEventSetting(
                eventId = eventId,
                calendarId = calendarId,
                alarmEnabled = alarmEnabled,
                alarmOffset = offset,
                ringtone = ringtone,
                snoozeCount = snoozeCount,
                )

            events.replaceAll {
                if (it.id == eventId) it.copy(alarmEnabled = alarmEnabled) else it
            }

            syncAlarmsWithDatabase(events)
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
    offset = this.offset,
    allDayOffset = this.allDayOffset,
)
