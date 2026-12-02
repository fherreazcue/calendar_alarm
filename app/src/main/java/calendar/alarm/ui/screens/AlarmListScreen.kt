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

@Composable
fun AlarmListScreen(
    alarms: List<ScheduledAlarmEntity>,
    calendarColors: Map<Long, String>,
    onDeleteAlarm: (ScheduledAlarmEntity) -> Unit
) {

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
                val bgColor = calendarColors[alarm.calendarId]?.let { Color(it.toColorInt()) } ?: Color.LightGray
                AlarmItem(
                    alarm = alarm,
                    backgroundColor = bgColor,
                    onDeleteClick = { onDeleteAlarm(alarm) },
                )
            }
        }
    }
}
