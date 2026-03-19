package calendar.alarm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

import calendar.alarm.calendar.CalendarEvent
import calendar.alarm.calendar.CalendarSettings
import calendar.alarm.calendar.CalendarRepository
import calendar.alarm.data.ScheduledAlarmEntity
import calendar.alarm.alarm.AlarmScheduler

class CalendarViewModel(
    private val repo: CalendarRepository,
    private val scheduler: AlarmScheduler,
) : ViewModel() {
    private var isSyncing = false

    val calendars: StateFlow<List<CalendarSettings>> =
        repo.observeCalendarSettings()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    val events: StateFlow<List<CalendarEvent>> =
        repo.observeEvents()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    val alarms: StateFlow<List<ScheduledAlarmEntity>> =
        repo.observeScheduledAlarms()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    fun loadCalendarsAndEvents() {
        if (isSyncing) return
        viewModelScope.launch {
            try {
                isSyncing = true
                repo.syncAlarmsWithCalendar()
            } finally {
                isSyncing = false
            }
        }
    }

    fun updateCalendar(setting: CalendarSettings) {
        viewModelScope.launch {
            repo.saveCalendarSetting(setting)
            repo.syncAlarmsWithCalendar()
        }
    }

    fun updateEvent(event: CalendarEvent) {
        viewModelScope.launch {
            repo.saveEventSettings(event)
            repo.syncAlarmsWithCalendar()
        }
    }
}
