package calendar.alarm.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.*
import calendar.alarm.calendar.CalendarEvent

@Composable
fun EventItem(event: CalendarEvent, modifier: Modifier = Modifier) {
    val formatter = SimpleDateFormat("EEE HH:mm", Locale.getDefault())
    val start = formatter.format(Date(event.startTime))

    Column(modifier = modifier.padding(8.dp)) {
        Text(text = event.title)
        Text(text = start)
    }
}
