package calendar.alarm.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

import calendar.alarm.calendar.CalendarEvent
import calendar.alarm.calendar.CalendarSettings
import calendar.alarm.calendar.CalendarRepository
import calendar.alarm.calendar.RingtoneNames
import calendar.alarm.calendar.alarmTriggerTime
import calendar.alarm.data.ScheduledAlarmEntity

class CalendarViewModel(
    private val repo: CalendarRepository,
    private val ringtoneNames: RingtoneNames,
) : ViewModel() {
    /** A sync started from the app (opening it, pull or tap) is running. */
    var isSyncing by mutableStateOf(false)
        private set

    private fun <T> Flow<T>.stateIn(initial: T): StateFlow<T> =
        stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), initial)

    // Source data, shared between the screen states below
    private val calendars: StateFlow<List<CalendarSettings>> =
        repo.observeCalendarSettings().stateIn(emptyList())

    private val events: StateFlow<List<CalendarEvent>> =
        repo.observeEvents().stateIn(emptyList())

    private val alarms: StateFlow<List<ScheduledAlarmEntity>> =
        repo.observeScheduledAlarms().stateIn(emptyList())

    private val lastSynced: StateFlow<Long?> =
        repo.observeLastSynced().stateIn(null)

    // Ringtone titles need content provider lookups: resolve off the main thread, once per URI
    private val ringtoneTitleCache = ConcurrentHashMap<String, String>()
    private val ringtoneTitles: StateFlow<Map<String, String>> =
        calendars
            .map { calendars -> calendars.map { it.ringtone }.toSet() }
            .distinctUntilChanged()
            .map { ringtones ->
                ringtones.associateWith { ringtoneTitleCache.getOrPut(it) { ringtoneNames.title(it) } }
            }
            .flowOn(Dispatchers.IO)
            .stateIn(emptyMap())

    // Screen states
    val eventsState: StateFlow<EventsUiState> =
        combine(calendars, events, alarms, lastSynced) { calendars, events, alarms, lastSynced ->
            val calendarsById = calendars.associateBy { it.id }
            val alarmsByEventId = alarms.associateBy { it.eventId }
            val rows = events
                .filter { calendarsById[it.calendarId]?.sync == true }
                .distinctBy { it.id }
                .sortedBy { it.startTime }
                .map { event ->
                    val calendar = calendarsById[event.calendarId]
                    val scheduled = alarmsByEventId[event.id]
                    EventRow(
                        event = event,
                        colorHex = calendar?.colorHex,
                        alarmTime = when {
                            !event.alarmEnabled -> null
                            scheduled != null -> scheduled.triggerTime
                            else -> alarmTriggerTime(event, calendar)
                        },
                        alarmScheduled = event.alarmEnabled && scheduled != null,
                    )
                }
            EventsUiState(rows, lastSynced)
        }.stateIn(EventsUiState())

    val calendarsState: StateFlow<CalendarsUiState> =
        combine(calendars, ringtoneTitles, lastSynced) { calendars, ringtoneTitles, lastSynced ->
            CalendarsUiState(calendars, ringtoneTitles, lastSynced)
        }.stateIn(CalendarsUiState())

    val alarmsState: StateFlow<AlarmsUiState> =
        combine(alarms, calendars, lastSynced) { alarms, calendars, lastSynced ->
            AlarmsUiState(
                alarms = alarms,
                calendarColors = calendars.associate { it.id to it.colorHex },
                lastSynced = lastSynced,
            )
        }.stateIn(AlarmsUiState())

    // Actions
    fun loadCalendarsAndEvents() {
        if (isSyncing) return
        viewModelScope.launch {
            try {
                isSyncing = true
                sync()
            } finally {
                isSyncing = false
            }
        }
    }

    /** Saves all changed calendars, then syncs alarms once. */
    fun updateCalendars(settings: List<CalendarSettings>) {
        if (settings.isEmpty()) return
        viewModelScope.launch {
            repo.saveCalendarSettings(settings)
            sync()
        }
    }

    fun setEventAlarmEnabled(eventId: Long, enabled: Boolean) {
        viewModelScope.launch {
            val event = repo.getStoredEvents().find { it.id == eventId } ?: return@launch
            repo.saveEventSettings(event.copy(alarmEnabled = enabled))
            sync()
        }
    }

    fun disableAlarm(alarm: ScheduledAlarmEntity) = setEventAlarmEnabled(alarm.eventId, false)

    /** Syncs, logging failures (e.g. a permission revoked meanwhile) instead of crashing. */
    private suspend fun sync() {
        try {
            repo.syncAlarmsWithCalendar()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Sync failed", e)
        }
    }

    private companion object {
        const val TAG = "CalendarViewModel"
    }
}
