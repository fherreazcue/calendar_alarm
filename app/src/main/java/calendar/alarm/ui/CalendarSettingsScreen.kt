package calendar.alarm.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import calendar.alarm.calendar.CalendarSettings

@Composable
fun CalendarSettingsScreen(
    calendars: List<CalendarSettings>,
    onSettingsChange: (CalendarSettings) -> Unit
) {
    LazyColumn {
        items(calendars) { cal ->
            var syncEnabled by remember { mutableStateOf(cal.sync) }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = cal.nickname, color = cal.color)
                    // TODO: implement nickname editing
                    // TODO: implement color picker
                }
                Switch(
                    checked = syncEnabled,
                    onCheckedChange = {
                        syncEnabled = it
                        cal.sync = it
                        onSettingsChange(cal)
                    }
                )
            }
        }
    }
}
