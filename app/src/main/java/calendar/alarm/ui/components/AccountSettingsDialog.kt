package calendar.alarm.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import calendar.alarm.calendar.AccountSettingsChanges
import calendar.alarm.calendar.CalendarSettings
import calendar.alarm.calendar.commonValue

private const val MIXED = "mixed"

/**
 * Settings shared by all calendars of an account. Fields start from the value the calendars
 * have in common (or show "mixed"), and only the fields the user changes are applied.
 */
@Composable
fun AccountSettingsDialog(
    accountName: String,
    calendars: List<CalendarSettings>,
    onApply: (AccountSettingsChanges) -> Unit,
    onDismiss: () -> Unit
) {
    val count = calendars.size
    val initialOffsetText = calendars.commonValue { it.offset }?.toString() ?: ""
    val initialAllDayOffsetText = calendars.commonValue { it.allDayOffset }?.toString() ?: ""
    val initialRingtone = calendars.commonValue { it.ringtone }

    var newColorHex by rememberSaveable { mutableStateOf<String?>(null) }
    var offsetText by rememberSaveable { mutableStateOf(initialOffsetText) }
    var allDayOffsetText by rememberSaveable { mutableStateOf(initialAllDayOffsetText) }
    var ringtone by rememberSaveable { mutableStateOf(initialRingtone) }
    var showColorPicker by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Account settings") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SettingsHeader(
                    primary = accountName,
                    secondary = if (count == 1) "1 calendar" else "$count calendars",
                )

                ColorButton(
                    colorHexes = newColorHex?.let { listOf(it) } ?: calendars.map { it.colorHex },
                    onClick = { showColorPicker = true },
                )

                AlarmOffsetsFieldset(
                    offsetText = offsetText,
                    onOffsetChange = { offsetText = it },
                    allDayOffsetText = allDayOffsetText,
                    onAllDayOffsetChange = { allDayOffsetText = it },
                    offsetPlaceholder = MIXED.takeIf { initialOffsetText.isEmpty() },
                    allDayOffsetPlaceholder = MIXED.takeIf { initialAllDayOffsetText.isEmpty() },
                )

                RingtoneSelector(ringtone = ringtone, onRingtoneChange = { ringtone = it })
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onApply(
                        AccountSettingsChanges(
                            colorHex = newColorHex,
                            offset = offsetText.takeIf { it != initialOffsetText }?.toIntOrNull(),
                            allDayOffset = allDayOffsetText
                                .takeIf { it != initialAllDayOffsetText }?.toIntOrNull(),
                            ringtone = ringtone.takeIf { it != initialRingtone },
                        )
                    )
                    onDismiss()
                }
            ) {
                Text(if (count == 1) "Apply" else "Apply to all $count")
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
            currentColor = newColorHex ?: calendars.first().colorHex,
            onColorSelected = {
                newColorHex = it
                showColorPicker = false
            },
            onDismiss = { showColorPicker = false },
        )
    }
}
