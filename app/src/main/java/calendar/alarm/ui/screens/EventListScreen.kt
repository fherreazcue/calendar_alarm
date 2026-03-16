package calendar.alarm.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import java.text.SimpleDateFormat
import java.util.*

import calendar.alarm.calendar.CalendarEvent
import calendar.alarm.ui.components.EventItem
import calendar.alarm.calendar.CalendarSettings

@Composable
fun EventListScreen(
    events: List<CalendarEvent>,
    calendars: List<CalendarSettings>,
    onEventToggle: (Long, Boolean) -> Unit,
) {

    val calendarColorMap = calendars.associate {
        it.id to Color(it.colorHex.toColorInt())
    }

    val dateFormatter = SimpleDateFormat("EEE dd MMM", Locale.getDefault())
    val groupedEvents = events.distinctBy { it.id }.groupBy {
        dateFormatter.format(Date(it.startTime))
    }

    LazyColumn {
        groupedEvents.forEach { (dateString, dayEvents) ->
            // Day divider
            item(key = "day_header_$dateString") {
                DayDivider(dateString)
            }
            // Events
            items(dayEvents, key = { "event_${it.id}" }) { event ->
                val bgColor = calendarColorMap[event.calendarId] ?: Color.LightGray
                EventItem(
                    event = event,
                    onToggle = { enabled -> onEventToggle(event.id, enabled) },
                    backgroundColor = bgColor
                )
            }
        }
    }
}

@Composable
fun DayDivider(date: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 0.5.dp,
            color = Color.Gray.copy(alpha = 0.5f)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = date,
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.width(16.dp))
        HorizontalDivider(
            modifier = Modifier.weight(2f),
            thickness = 0.5.dp,
            color = Color.Gray.copy(alpha = 0.5f)
        )
    }
}
