package calendar.alarm.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.state.ToggleableState
import kotlin.collections.forEach

import calendar.alarm.calendar.CalendarSettings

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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .clickable { expandedMap[account] = !(expandedMap[account] ?: true) },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val caret = if (expandedMap[account] == true) "▼" else "▶"
                    Text(text = "$caret  $account")

                    // Tri-state master checkbox
                    val state = masterStateMap[account] ?: ToggleableState.On
                    TriStateCheckbox(
                        state = masterStateMap[account] ?: ToggleableState.On,
                        onClick = {
                            val currentMasterState = masterStateMap[account]
                            val newValue = currentMasterState != ToggleableState.On

                            // Only apply to children that are still in the current master state
                            accountCalendars.forEach { cal ->
                                cal.sync = newValue
                                onSettingsChange(cal)
                            }

                            // Update master state
                            masterStateMap[account] = if (newValue) ToggleableState.On else ToggleableState.Off
                        }
                    )
                }
            }

            // Only show children if expanded
            if (expandedMap[account] == true) {
                // Individual calendars as checkboxes
                items(accountCalendars) { cal ->
                var checked by remember { mutableStateOf(cal.sync) }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, top = 4.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = cal.nickname, color = cal.color)
                            Text(text = cal.accountType, color = Color.Gray)
                        }

                        Checkbox(
                            checked = cal.sync,
                            onCheckedChange = { checked ->
                                cal.sync = checked
                                onSettingsChange(cal)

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
                }
            }
        }
    }
}
