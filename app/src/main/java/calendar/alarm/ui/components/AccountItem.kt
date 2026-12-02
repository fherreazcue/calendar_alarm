package calendar.alarm.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.graphics.toColorInt

import calendar.alarm.calendar.CalendarSettings
import calendar.alarm.ui.theme.secondaryTextColor
import calendar.alarm.ui.components.AccountSettingsDialog

@Composable
fun AccountItem(
    accountName: String,
    accountCalendars: List<CalendarSettings>,
    expansionState: Int,
    /** No calendars shown under the account: shade its bottom too, closing the group. */
    isLastInGroup: Boolean,
    onToggleExpand: () -> Unit,
    onSettingsChange: (List<CalendarSettings>) -> Unit
) {
    var showDialog by rememberSaveable { mutableStateOf(false) }

    // One step in the bar per synced calendar, in list order (all calendars if none synced)
    val barCalendars = accountCalendars.filter { it.sync }.ifEmpty { accountCalendars }
    val colors = barCalendars.map { Color(it.colorHex.toColorInt()) }

    val masterState = remember(accountCalendars) {
        val allOn = accountCalendars.all { it.sync }
        val allOff = accountCalendars.all { !it.sync }
        when {
            allOn -> ToggleableState.On
            allOff -> ToggleableState.Off
            else -> ToggleableState.Indeterminate
        }
    }

    // Add volume with vertical gradient to darker color: stronger shading at the top,
    // separating account groups, and at the bottom too if no calendars are shown below
    val displayColor = MaterialTheme.colorScheme.background
    val volumeProportion = 0.1f
    val darkerColor = lerp(displayColor, Color.Black, GROUP_SHADE)
    val volumeBrush = if (isLastInGroup) {
        Brush.verticalGradient(
            0.00f to darkerColor,
            volumeProportion to displayColor,
            1.00f - volumeProportion to displayColor,
            1.00f to darkerColor,
        )
    } else {
        Brush.verticalGradient(
            0.00f to darkerColor,
            volumeProportion to displayColor,
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(0.dp)
            .background(volumeBrush)
            // Bar as wide as the calendars' indent, ending where their bars start.
            // Shaded like the row itself
            .calendarBar(
                colors,
                width = CALENDAR_INDENT,
                topShade = GROUP_SHADE,
                bottomShade = if (isLastInGroup) GROUP_SHADE else 0f,
            )
            .clickable { onToggleExpand() },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
                .padding(start = CALENDAR_INDENT + 4.dp, top = 8.dp, bottom = 8.dp, end = 8.dp)
            ) {

            IconButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Settings, contentDescription = "Account Settings")
            }

            Spacer(modifier = Modifier.width(8.dp))

            val caret = when (expansionState) {
                0 -> "▶"    // Closed: show nothing
                1 -> "◢"    // Intermediate: show synced only
                else -> "▼" // Open: show everything
            }
            Text(
                text = "$caret  $accountName",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        // Number of synced calendars in this account
        Text(
            text = "${accountCalendars.count { it.sync }}/${accountCalendars.size}",
            modifier = Modifier.padding(start = 8.dp),
            maxLines = 1,
            style = MaterialTheme.typography.labelSmall,
            color = secondaryTextColor(),
        )

        TriStateCheckbox(
            state = masterState,
            onClick = {
                val newValue = masterState != ToggleableState.On
                onSettingsChange(accountCalendars.map { it.copy(sync = newValue) })
            }
        )
    }
    if (showDialog) {
        AccountSettingsDialog(
            accountName = accountName,
            calendars = accountCalendars,
            onApply = { changes -> onSettingsChange(changes.applyTo(accountCalendars)) },
            onDismiss = { showDialog = false }
        )
    }
}
