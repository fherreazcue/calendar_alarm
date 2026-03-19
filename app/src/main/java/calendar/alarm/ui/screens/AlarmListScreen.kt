package calendar.alarm.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.toColorInt
import java.text.SimpleDateFormat
import java.util.*

import calendar.alarm.data.ScheduledAlarmEntity
import calendar.alarm.ui.components.AlarmItem
import calendar.alarm.ui.components.DayDivider
import calendar.alarm.calendar.CalendarSettings

@Composable
fun AlarmListScreen(
    alarms: List<ScheduledAlarmEntity>,
    calendars: List<CalendarSettings>,
    onDeleteAlarm: (ScheduledAlarmEntity) -> Unit
) {

    val calendarColorMap = calendars.associate {
        it.id to Color(it.colorHex.toColorInt())
    }

    val dateFormatter = SimpleDateFormat("EEE dd MMM", Locale.getDefault())
    val groupedAlarms = alarms.groupBy {
        dateFormatter.format(Date(it.triggerTime))
    }

    LazyColumn {
        groupedAlarms.forEach { (dateString, dayAlarms) ->
            // Day divider
            item(key = "day_header_$dateString") {
                DayDivider(dateString)
            }
            // Alarms
            items(dayAlarms, key = { "alarm_${it.requestCode}" }) { alarm ->
                val bgColor = calendarColorMap[alarm.calendarId] ?: Color.LightGray
                AlarmItem(
                    alarm = alarm,
                    backgroundColor = bgColor,
                    onDeleteClick = { onDeleteAlarm(alarm) },
                )
            }
        }
    }
}
