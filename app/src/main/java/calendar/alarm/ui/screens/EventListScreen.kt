package calendar.alarm.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.toColorInt
import java.time.LocalDate

import calendar.alarm.ui.components.EventItem
import calendar.alarm.ui.components.DayDivider
import calendar.alarm.ui.components.SyncStatusBar
import calendar.alarm.ui.dayHeader
import calendar.alarm.ui.toLocalDate
import calendar.alarm.viewmodel.EventsUiState

@Composable
fun EventListScreen(
    state: EventsUiState,
    onEventToggle: (Long, Boolean) -> Unit,
) {
    val today = LocalDate.now()
    val groupedEvents = state.rows.groupBy { it.event.startTime.toLocalDate() }

    Column {
        SyncStatusBar(message = state.statusMessage, lastSynced = state.lastSynced)

        LazyColumn {
            groupedEvents.forEach { (date, dayEvents) ->
                // Day divider
                item(key = "day_header_$date") {
                    DayDivider(dayHeader(date, today))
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
}
