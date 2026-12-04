package calendar.alarm.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import calendar.alarm.calendar.CalendarSettings

@Composable
fun CalendarSettingsDialog(
    calendar: CalendarSettings,
    onSave: (CalendarSettings) -> Unit,
    onDismiss: () -> Unit
) {
    var sync by rememberSaveable { mutableStateOf(calendar.sync) }
    var nickname by rememberSaveable { mutableStateOf(calendar.nickname) }
    var colorHex by rememberSaveable { mutableStateOf(calendar.colorHex) }
    var offsetText by rememberSaveable { mutableStateOf(calendar.offset.toString()) }
    var allDayOffsetText by rememberSaveable { mutableStateOf(calendar.allDayOffset.toString()) }
    var ringtone by rememberSaveable { mutableStateOf(calendar.ringtone) }
    var showColorPicker by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Calendar settings") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SettingsHeader(primary = calendar.calendarName, secondary = calendar.accountName)

                // Sync
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Synchronise events from this calendar?",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Checkbox(checked = sync, onCheckedChange = { sync = it })
                }

                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Nickname") },
                )

                ColorButton(colorHexes = listOf(colorHex), onClick = { showColorPicker = true })

                AlarmOffsetsFieldset(
                    offsetText = offsetText,
                    onOffsetChange = { offsetText = it },
                    allDayOffsetText = allDayOffsetText,
                    onAllDayOffsetChange = { allDayOffsetText = it },
                )

                RingtoneSelector(ringtone = ringtone, onRingtoneChange = { ringtone = it })
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        calendar.copy(
                            sync = sync,
                            nickname = nickname,
                            colorHex = colorHex,
                            ringtone = ringtone,
                            offset = offsetText.toIntOrNull() ?: calendar.offset,
                            allDayOffset = allDayOffsetText.toIntOrNull() ?: calendar.allDayOffset,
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

    if (showColorPicker) {
        ColorPickerDialog(
            currentColor = colorHex,
            onColorSelected = {
                colorHex = it
                showColorPicker = false
            },
            onDismiss = { showColorPicker = false },
        )
    }
}
