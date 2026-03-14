package calendar.alarm.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import calendar.alarm.calendar.CalendarSettings

@Composable
fun CalendarSettingsDialog(
    calendar: CalendarSettings,
    onSave: (CalendarSettings) -> Unit,
    onDismiss: () -> Unit
) {

    var nickname by remember { mutableStateOf(calendar.nickname) }
    var offsetText by remember { mutableStateOf(calendar.offset.toString()) }
    var ringtone by remember { mutableStateOf(calendar.ringtone) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(calendar.calendarName) },

        text = {

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                TextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    label = { Text("Nickname") }
                )

                TextField(
                    value = offsetText,
                    onValueChange = { offsetText = it },
                    label = { Text("Alarm offset (minutes)") }
                )

                TextField(
                    value = ringtone,
                    onValueChange = { ringtone = it },
                    label = { Text("Ringtone") }
                )
            }
        },

        confirmButton = {
            TextButton(
                onClick = {

                    val offset = offsetText.toIntOrNull() ?: calendar.offset

                    onSave(
                        calendar.copy(
                            nickname = nickname,
                            ringtone = ringtone,
                            offset = offset
                        )
                    )

                    onDismiss()
                }
            ) {
                Text("Save")
            }
        },

        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
