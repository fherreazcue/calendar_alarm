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
import androidx.compose.foundation.border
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
import calendar.alarm.ui.components.ColorPickerDialog
import calendar.alarm.ui.components.AccountSettingsDialog

@Composable
fun AccountItem(
    accountName: String,
    accountCalendars: List<CalendarSettings>,
    expansionState: Int,
    onToggleExpand: () -> Unit,
    onSettingsChange: (List<CalendarSettings>) -> Unit
) {
    var showColorPicker by rememberSaveable { mutableStateOf(false) }
    var showDialog by rememberSaveable { mutableStateOf(false) }

    val colors = accountCalendars.map { Color(it.colorHex.toColorInt()) }.distinct()
    val brush = if (colors.size == 1) {
        Brush.verticalGradient(listOf(colors.first(), colors.first()))
    } else {
        Brush.horizontalGradient(colors)
    }

    val masterState = remember(accountCalendars) {
        val allOn = accountCalendars.all { it.sync }
        val allOff = accountCalendars.all { !it.sync }
        when {
            allOn -> ToggleableState.On
            allOff -> ToggleableState.Off
            else -> ToggleableState.Indeterminate
        }
    }

    // Add volume with vertical gradient to darker color at top only
    val displayColor = MaterialTheme.colorScheme.background
    val volumeProportion = 0.1f
    val darkerColor = lerp(displayColor, Color.Black, 0.15f)
    val volumeBrush = Brush.verticalGradient(
        0.00f to darkerColor,
        volumeProportion to displayColor,
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(0.dp)
            .background(volumeBrush)
            .clickable { onToggleExpand() },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
                .padding(8.dp)
            ) {

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.onSurface,
                        shape = androidx.compose.foundation.shape.CircleShape
                    )
                    .background(brush, shape = androidx.compose.foundation.shape.CircleShape)
                    .clickable { showColorPicker = true }
            )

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
    if (showColorPicker) {
        ColorPickerDialog(
            currentColor = accountCalendars.first().colorHex,
            onColorSelected = { newColor ->
                onSettingsChange(accountCalendars.map { it.copy(colorHex = newColor) })
                showColorPicker = false
            },
            onDismiss = { showColorPicker = false }
        )
    }
    if (showDialog) {
        AccountSettingsDialog(
            accountName = accountName,
            offset = accountCalendars.first().offset,
            allDayOffset = accountCalendars.first().allDayOffset,
            ringtone = accountCalendars.first().ringtone,
            onApplyToAll = { offset, allDayOffset, ringtone ->
                onSettingsChange(accountCalendars.map { cal ->
                    cal.copy(
                        offset = offset ?: cal.offset,
                        allDayOffset = allDayOffset ?: cal.allDayOffset,
                        ringtone = ringtone ?: cal.ringtone
                    )
                })
            },
            onDismiss = { showDialog = false }
        )
    }
}
