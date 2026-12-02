package calendar.alarm.ui.screens

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.toColorInt
import java.text.SimpleDateFormat
import java.util.*

import calendar.alarm.ui.components.EventItem
import calendar.alarm.ui.components.DayDivider
import calendar.alarm.viewmodel.EventRow

@Composable
fun EventListScreen(
    rows: List<EventRow>,
    onEventToggle: (Long, Boolean) -> Unit,
) {
    val dateFormatter = SimpleDateFormat("EEE dd MMM", Locale.getDefault())
    val groupedEvents = rows.groupBy {
        dateFormatter.format(Date(it.event.startTime))
    }

    LazyColumn {
        groupedEvents.forEach { (dateString, dayEvents) ->
            // Day divider
            item(key = "day_header_$dateString") {
                DayDivider(dateString)
            }
            // Events
            items(dayEvents, key = { "event_${it.event.id}" }) { row ->
                val event = row.event
                val bgColor = row.colorHex?.let { Color(it.toColorInt()) } ?: Color.LightGray
                EventItem(
                    event = event,
                    onToggle = { enabled -> onEventToggle(event.id, enabled) },
                    backgroundColor = bgColor
                )
            }
        }
    }
}
