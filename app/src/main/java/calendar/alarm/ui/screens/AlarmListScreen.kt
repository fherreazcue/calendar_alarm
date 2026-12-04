package calendar.alarm.ui.screens

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.toColorInt
import java.time.LocalDate

import calendar.alarm.data.ScheduledAlarmEntity
import calendar.alarm.ui.components.AlarmItem
import calendar.alarm.ui.components.DayDivider
import calendar.alarm.ui.components.SyncStatusBar
import calendar.alarm.ui.dayHeader
import calendar.alarm.ui.toLocalDate
import calendar.alarm.viewmodel.AlarmsUiState

@Composable
fun AlarmListScreen(
    state: AlarmsUiState,
    onDeleteAlarm: (ScheduledAlarmEntity) -> Unit,
    onSync: () -> Unit,
) {
    val today = LocalDate.now()
    val groupedAlarms = state.alarms.groupBy { it.triggerTime.toLocalDate() }

    Column {
        SyncStatusBar(message = state.statusMessage, lastSynced = state.lastSynced, onSync = onSync)

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            groupedAlarms.forEach { (date, dayAlarms) ->
                // Day divider
                item(key = "day_header_$date") {
                    DayDivider(dayHeader(date, today))
                }
                // Alarms
                items(dayAlarms, key = { "alarm_${it.requestCode}" }) { alarm ->
                    val bgColor = state.calendarColors[alarm.calendarId]
                        ?.let { Color(it.toColorInt()) } ?: Color.LightGray
                    AlarmItem(
                        alarm = alarm,
                        backgroundColor = bgColor,
                        onDeleteClick = { onDeleteAlarm(alarm) },
                    )
                }
            }
        }
    }
}
