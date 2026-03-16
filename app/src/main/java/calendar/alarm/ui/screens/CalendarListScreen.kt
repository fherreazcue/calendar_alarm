package calendar.alarm.ui.screens

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.*
import androidx.compose.runtime.remember
import androidx.compose.ui.state.ToggleableState
import kotlin.collections.forEach
import calendar.alarm.calendar.CalendarSettings
import calendar.alarm.ui.components.AccountItem
import calendar.alarm.ui.components.CalendarItem

@Composable
fun CalendarListScreen(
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
            item(key = account) {
                AccountItem(
                    accountName = account,
                    accountCalendars = accountCalendars,
                    isExpanded = expandedMap[account] ?: false,
                    onToggleExpand = { expandedMap[account] = !(expandedMap[account] ?: false) },
                    onSettingsChange = onSettingsChange
                )
            }

            // Only show children if expanded
            if (expandedMap[account] == true) {
                items(accountCalendars, key = { it.id }) { cal ->
                    CalendarItem(
                        calendar = cal,
                        onSettingsChange = onSettingsChange,
                    )
                }
            }
        }
    }
}
