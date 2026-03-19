package calendar.alarm.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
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

        item { // Last volume with vertical gradient to darker color at top only
            val displayColor = MaterialTheme.colorScheme.background
            val volumeProportion = 0.1f
            val darkerColor = lerp(displayColor, Color.Black, 0.15f)
            val volumeBrush = Brush.verticalGradient(
                0.00f to darkerColor,
                volumeProportion to displayColor,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .background(volumeBrush)
            )
        }
    }
}
