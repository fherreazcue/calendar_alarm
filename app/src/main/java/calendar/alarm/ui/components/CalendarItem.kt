package calendar.alarm.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.graphics.toColorInt

import calendar.alarm.calendar.CalendarSettings
import calendar.alarm.ui.theme.secondaryTextColor
import calendar.alarm.ui.components.CalendarSettingsDialog

private const val UNSYNCED_FILL_ALPHA = 0.15f
private const val UNSYNCED_BAR_ALPHA = 0.5f

@Composable
fun CalendarItem(
    calendar: CalendarSettings,
    ringtoneTitle: String?,
    /** Last visible row of its account: shaded more strongly at the bottom, closing the group. */
    isLastInGroup: Boolean,
    onSettingsChange: (CalendarSettings) -> Unit
) {
    var showDialog by rememberSaveable { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            // Bar and fill between the indents (showing the nesting under the account),
            // fainter if not synced
            .calendarRowBackground(
                color = Color(calendar.colorHex.toColorInt()),
                fillAlpha = if (calendar.sync) CALENDAR_ROW_FILL_ALPHA else UNSYNCED_FILL_ALPHA,
                barAlpha = if (calendar.sync) 1f else UNSYNCED_BAR_ALPHA,
                inset = CALENDAR_INDENT,
                endInset = CALENDAR_END_INDENT,
                bottomShade = if (isLastInGroup) GROUP_SHADE else ROW_SHADE,
                shadeIndentsAtBottom = isLastInGroup,
            )
            .padding(
                start = CALENDAR_INDENT + CALENDAR_BAR_WIDTH + 12.dp,
                top = 4.dp,
                bottom = 4.dp,
                end = CALENDAR_END_INDENT,
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
            ) {
            IconButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Settings, contentDescription = "Calendar Settings")
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = calendar.nickname,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    // Quick view of the alarm offset
                    Text(
                        text = "${calendar.offset} min",
                        modifier = Modifier.padding(start = 8.dp),
                        maxLines = 1,
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryTextColor(),
                    )
                }
                // Alarm sound, using the full width under the name and offset
                if (ringtoneTitle != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Alarm sound",
                            modifier = Modifier.size(12.dp),
                            tint = secondaryTextColor(),
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = ringtoneTitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelSmall,
                            color = secondaryTextColor(),
                        )
                    }
                }
            }
        }

        Checkbox(
            checked = calendar.sync,
            onCheckedChange = { newValue ->
                onSettingsChange(calendar.copy(sync = newValue))
            }
        )
    }
    if (showDialog) {
        CalendarSettingsDialog(
            calendar = calendar,
            onSave = { updated -> onSettingsChange(updated) },
            onDismiss = { showDialog = false }
        )
    }
}
