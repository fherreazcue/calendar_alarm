package calendar.alarm.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Column
import calendar.alarm.calendar.CalendarSettings
import calendar.alarm.ui.components.AccountExpansion
import calendar.alarm.ui.components.AccountItem
import calendar.alarm.ui.components.CalendarItem
import calendar.alarm.ui.components.GROUP_SHADE
import calendar.alarm.ui.components.SyncStatusBar
import calendar.alarm.ui.components.syncState
import calendar.alarm.viewmodel.CalendarsUiState

@Composable
fun CalendarListScreen(
    state: CalendarsUiState,
    onSettingsChange: (List<CalendarSettings>) -> Unit,
    onSync: () -> Unit,
) {
    val calendars = state.calendars
    // Group calendars by account
    val grouped = calendars.groupBy { it.accountName }

    // How much of each account is shown (kept across rotation), "synced only" by default
    var expansions by rememberSaveable { mutableStateOf(mapOf<String, AccountExpansion>()) }

    Column {
        SyncStatusBar(message = state.statusMessage, lastSynced = state.lastSynced, onSync = onSync)

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            grouped.entries.forEach { (account, accountCalendars) ->
                val expansion = expansions[account] ?: AccountExpansion.DEFAULT
                val visibleCalendars = expansion.visibleCalendars(accountCalendars)

                // Account header with master checkbox
                item(key = account) {
                    AccountItem(
                        accountName = account,
                        accountCalendars = accountCalendars,
                        expansion = expansion,
                        isLastInGroup = visibleCalendars.isEmpty(),
                        onToggleExpand = {
                            expansions = expansions +
                                (account to expansion.next(accountCalendars.syncState()))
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
