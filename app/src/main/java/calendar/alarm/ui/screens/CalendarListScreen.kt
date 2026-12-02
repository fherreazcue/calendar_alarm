package calendar.alarm.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.foundation.layout.Column
import calendar.alarm.calendar.CalendarSettings
import calendar.alarm.ui.components.AccountItem
import calendar.alarm.ui.components.CalendarItem
import calendar.alarm.ui.components.GROUP_SHADE
import calendar.alarm.ui.components.SyncStatusBar
import calendar.alarm.viewmodel.CalendarsUiState

@Composable
fun CalendarListScreen(
    state: CalendarsUiState,
    onSettingsChange: (List<CalendarSettings>) -> Unit
) {
    val calendars = state.calendars
    // Group calendars by account
    val grouped = calendars.groupBy { it.accountName }

    // Collapsed state of calendar groups
    val expandedMap = remember { mutableStateMapOf<String, Int>() }
    grouped.keys.forEach { account ->
        if (!expandedMap.containsKey(account)) expandedMap[account] = 1 // default intermediate
    }

    Column {
        SyncStatusBar(message = state.statusMessage, lastSynced = state.lastSynced)

        LazyColumn {
            grouped.entries.forEach { (account, accountCalendars) ->
                val expansionState = expandedMap[account] ?: 1

                // Choose which account calendars to show
                val visibleCalendars = when (expansionState) {
                    0 -> emptyList()                         // Closed: show nothing
                    1 -> accountCalendars.filter { it.sync } // Intermediate: show synced only
                    else -> accountCalendars                 // Open: show everything
                }

                // Account header with master checkbox
                item(key = account) {
                    // Master checkbox state
                    val masterState = remember(accountCalendars) {
                        val allOn = accountCalendars.all { it.sync }
                        val allOff = accountCalendars.none { it.sync }
                        when {
                            allOn -> ToggleableState.On
                            allOff -> ToggleableState.Off
                            else -> ToggleableState.Indeterminate
                        }
                    }
                    AccountItem(
                        accountName = account,
                        accountCalendars = accountCalendars,
                        expansionState = expansionState,
                        isLastInGroup = visibleCalendars.isEmpty(),
                        onToggleExpand = {
                            expandedMap[account] =
                            if (masterState == ToggleableState.Indeterminate) {
                                (expansionState + 1) % 3
                            } else {
                                if(expansionState < 2) 2 else 0
                            }
                        },
                        onSettingsChange = onSettingsChange
                    )
                }

                // Show selected children
                itemsIndexed(visibleCalendars, key = { _, cal -> cal.id }) { index, cal ->
                    CalendarItem(
                        calendar = cal,
                        ringtoneTitle = state.ringtoneTitles[cal.ringtone],
                        isLastInGroup = index == visibleCalendars.lastIndex,
                        onSettingsChange = { onSettingsChange(listOf(it)) },
                    )
                }

            }

            item { // Last volume with vertical gradient to darker color at top only, closing the last group
                val displayColor = MaterialTheme.colorScheme.background
                val volumeProportion = 0.1f
                val darkerColor = lerp(displayColor, Color.Black, GROUP_SHADE)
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
}
