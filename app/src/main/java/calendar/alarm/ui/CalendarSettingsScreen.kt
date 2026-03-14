package calendar.alarm.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.state.ToggleableState
import androidx.core.graphics.toColorInt
import kotlin.collections.forEach

import calendar.alarm.ui.components.ColorPickerDialog
import calendar.alarm.calendar.CalendarSettings
import calendar.alarm.ui.components.AccountSettingsDialog
import calendar.alarm.ui.components.CalendarSettingsDialog


fun isValidHex(hex: String): Boolean {
    return Regex("^#([0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})$").matches(hex)
}
fun hexToColor(hex: String): Color {
    return Color(hex.toColorInt())
}
@Composable
fun CalendarSettingsScreen(
    calendars: List<CalendarSettings>,
    onSettingsChange: (CalendarSettings) -> Unit
) {
    // Group calendars by account
    val grouped = calendars.groupBy { it.accountName }

    // Collapsed state of calendar groups
    val expandedMap = remember { mutableStateMapOf<String, Boolean>() }
    grouped.keys.forEach { account ->
        if (!expandedMap.containsKey(account)) expandedMap[account] = false // default collapsed
    }

    // Master checkbox state per account
    val masterStateMap = remember { mutableStateMapOf<String, ToggleableState>() }

    grouped.keys.forEach { account ->
        if (!masterStateMap.containsKey(account)) {
            val allOn = grouped[account]?.all { it.sync } ?: true
            val allOff = grouped[account]?.all { !it.sync } ?: true
            masterStateMap[account] = when {
                allOn -> ToggleableState.On
                allOff -> ToggleableState.Off
                else -> ToggleableState.Indeterminate
            }
        }
    }

    LazyColumn {
        grouped.entries.forEach { (account, accountCalendars) ->
            // Account header with master checkbox
            item {
                var showColorPicker by rememberSaveable { mutableStateOf(false) }
                var showDialog by rememberSaveable { mutableStateOf(false) }
                val colors = accountCalendars.map { hexToColor(it.colorHex) }.distinct()
                val brush = if (colors.size == 1) {
                    Brush.verticalGradient(listOf(colors.first(), colors.first()))
                } else {
                    Brush.horizontalGradient(colors)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .clickable { expandedMap[account] = !(expandedMap[account] ?: true) },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {

                        val caret = if (expandedMap[account] == true) "▼" else "▶"

                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .background(brush)
                                .clickable {
                                    showColorPicker = true
                                }
                        )

                        IconButton(onClick = { showDialog = true }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(text = "$caret  $account")
                    }

                    // Tri-state master checkbox
                    val state = masterStateMap[account] ?: ToggleableState.On
                    TriStateCheckbox(
                        state = masterStateMap[account] ?: ToggleableState.On,
                        onClick = {
                            val currentMasterState = masterStateMap[account]
                            val newValue = currentMasterState != ToggleableState.On

                            // Only apply to children that are still in the current master state
                            accountCalendars.forEach { cal ->
                                onSettingsChange(cal.copy(sync = newValue))
                            }

                            // Update master state
                            masterStateMap[account] = if (newValue) ToggleableState.On else ToggleableState.Off
                        }
                    )
                }
                if (showColorPicker) {
                    ColorPickerDialog(
                        currentColor = accountCalendars.first().colorHex,
                        onColorSelected = { newColor ->

                            accountCalendars.forEach { cal ->
                                onSettingsChange(cal.copy(colorHex = newColor))
                            }

                            showColorPicker = false
                        },
                        onDismiss = { showColorPicker = false }
                    )
                }
                if (showDialog) {
                    AccountSettingsDialog(
                        accountName = account,
                        offset = accountCalendars.first().offset,
                        ringtone = accountCalendars.first().ringtone,
                        onApplyToAll = { offset, ringtone ->

                            accountCalendars.forEach { cal ->

                                val updated = cal.copy(
                                    offset = offset ?: cal.offset,
                                    ringtone = ringtone ?: cal.ringtone
                                )

                                onSettingsChange(updated)
                            }
                        },
                        onDismiss = { showDialog = false }
                    )
                }
            }

            // Only show children if expanded
            if (expandedMap[account] == true) {
                // Individual calendars as checkboxes
                items(accountCalendars) { cal ->
                    var checked by remember { mutableStateOf(cal.sync) }
                    var showColorPicker by rememberSaveable { mutableStateOf(false) }
                    var showDialog by rememberSaveable { mutableStateOf(false) }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, top = 4.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .background(hexToColor(cal.colorHex))
                                    .clickable { showColorPicker = true }
                            )

                            IconButton(onClick = { showDialog = true }) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings")
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Text(text = cal.nickname)
                        }

                        Checkbox(
                            checked = cal.sync,
                            onCheckedChange = { newValue ->
                                onSettingsChange(cal.copy(sync = newValue))

                                // Recompute master state
                                val allOn = accountCalendars.all { it.sync }
                                val allOff = accountCalendars.all { !it.sync }
                                masterStateMap[account] = when {
                                    allOn -> ToggleableState.On
                                    allOff -> ToggleableState.Off
                                    else -> ToggleableState.Indeterminate
                                }
                            }
                        )
                    }
                    if (showColorPicker) {
                        ColorPickerDialog(
                            currentColor = cal.colorHex,
                            onColorSelected = {
                                onSettingsChange(cal.copy(colorHex = it))
                                showColorPicker = false
                            },
                            onDismiss = { showColorPicker = false }
                        )
                    }
                    if (showDialog) {
                        CalendarSettingsDialog(
                            calendar = cal,
                            onSave = { updated ->
                                onSettingsChange(updated)
                            },
                            onDismiss = { showDialog = false }
                        )
                    }
                }
            }
        }
    }
}