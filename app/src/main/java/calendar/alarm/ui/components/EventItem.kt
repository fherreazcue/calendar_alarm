package calendar.alarm.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Switch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import java.text.SimpleDateFormat
import java.util.*
import calendar.alarm.calendar.CalendarEvent
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color


@Composable
fun EventItem(
    event: CalendarEvent,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    val formatter = SimpleDateFormat("EEE HH:mm", Locale.getDefault())
    val start = formatter.format(Date(event.startTime))
    val finish = formatter.format(Date(event.endTime))
    var alarmEnabled by remember { mutableStateOf(true) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(text = event.title)
            Text(text = "$start-$finish")
            Text(text = event.calendarName)
        }
        Switch(
            checked = alarmEnabled,
            onCheckedChange = { alarmEnabled = it }
        )
    }
}
