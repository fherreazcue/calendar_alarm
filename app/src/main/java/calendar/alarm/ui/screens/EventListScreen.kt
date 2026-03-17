package calendar.alarm.ui.screens

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.toColorInt
import java.text.SimpleDateFormat
import java.util.*

import calendar.alarm.calendar.CalendarEvent
import calendar.alarm.ui.components.EventItem
import calendar.alarm.ui.components.DayDivider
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
