package calendar.alarm.ui

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

import calendar.alarm.calendar.CalendarEvent
import calendar.alarm.ui.components.EventItem
import calendar.alarm.calendar.CalendarSettings
import androidx.core.graphics.toColorInt

@Composable
fun EventListScreen(
    events: List<CalendarEvent>,
    calendars: List<CalendarSettings>
) {

    val calendarColorMap = calendars.associate {
        it.id to hexToColor(it.colorHex)
    }

    LazyColumn {
        items(events) { event ->

            val bgColor = calendarColorMap[event.calendarId] ?: Color.LightGray

            EventItem(
                event = event,
                backgroundColor = bgColor
            )
        }
    }
}
