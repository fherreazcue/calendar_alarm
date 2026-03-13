package calendar.alarm.ui

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import calendar.alarm.calendar.CalendarEvent
import calendar.alarm.ui.components.EventItem

@Composable
fun EventListScreen(events: List<CalendarEvent>) {
    LazyColumn {
        items(events) { event ->
            EventItem(event)
        }
    }
}
