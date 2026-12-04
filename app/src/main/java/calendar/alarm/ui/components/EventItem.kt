package calendar.alarm.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Switch

import calendar.alarm.ui.eventAlarmLabel
import calendar.alarm.ui.eventTimeRange
import calendar.alarm.ui.theme.secondaryTextColor
import calendar.alarm.viewmodel.EventRow

private const val FILL_ALPHA_ENABLED = CALENDAR_ROW_FILL_ALPHA
private const val FILL_ALPHA_DISABLED = 0.15f
private const val BAR_ALPHA_DISABLED = 0.5f
private const val SWITCH_SCALE = 0.75f

@Composable
fun EventItem(
    row: EventRow,
    onToggle: (Boolean) -> Unit,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    val event = row.event
    val enabled = event.alarmEnabled

    val secondary = secondaryTextColor()

    Row(
        modifier = modifier
            .fillMaxWidth()
            // Translucent fill and opaque bar, both more transparent if the alarm is disabled
            .calendarRowBackground(
                color = backgroundColor,
                fillAlpha = if (enabled) FILL_ALPHA_ENABLED else FILL_ALPHA_DISABLED,
                barAlpha = if (enabled) 1f else BAR_ALPHA_DISABLED,
            )
            .padding(start = CALENDAR_BAR_WIDTH + 8.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Left: title and calendar
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = event.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = event.calendarName,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelSmall,
                color = secondary,
            )
        }
        // Right: event time and alarm time
        Column(
            modifier = Modifier.padding(horizontal = 8.dp),
            horizontalAlignment = Alignment.End,
        ) {
            Text(
                text = eventTimeRange(event.startTime, event.endTime, event.isAllDay),
                maxLines = 1,
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = eventAlarmLabel(row.alarmTime, event.startTime),
                maxLines = 1,
                style = MaterialTheme.typography.labelSmall,
                // Bold once the alarm is actually scheduled, light while only calculated or passed
                fontWeight = if (row.alarmScheduled) FontWeight.Bold else FontWeight.Light,
                color = secondary,
            )
        }
        Switch(
            checked = enabled,
            onCheckedChange = { onToggle(it) },
            modifier = Modifier.scale(SWITCH_SCALE),
        )
    }
}
