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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

import calendar.alarm.calendar.CalendarSettings

@Composable
fun CalendarSettingsScreen(
    calendars: List<CalendarSettings>,
    onSettingsChange: (CalendarSettings) -> Unit
) {
    // Group calendars by account
    val grouped = calendars.groupBy { it.accountName }

    LazyColumn {
        grouped.entries.forEach { (account, accountCalendars) ->
            // Account header with master switch
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = account)
                    // master switch
                    var masterSync by remember { mutableStateOf(accountCalendars.all { it.sync }) }
                    Switch(
                        checked = masterSync,
                        onCheckedChange = { checked ->
                            masterSync = checked
                            accountCalendars.forEach { cal ->
                                cal.sync = checked
                                onSettingsChange(cal)
                            }
                        }
                    )
                }
            }

            // Individual calendars
            items(accountCalendars) { cal ->
                var syncEnabled by remember { mutableStateOf(cal.sync) }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, top = 4.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = cal.nickname, color = cal.color)
                    }

                    Switch(
                        checked = syncEnabled,
                        onCheckedChange = { checked ->
                            syncEnabled = checked
                            cal.sync = checked
                            onSettingsChange(cal)
                        }
                    )
                }
            }
        }
    }
}
