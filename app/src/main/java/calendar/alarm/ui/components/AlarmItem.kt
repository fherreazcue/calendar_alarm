package calendar.alarm.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import java.text.SimpleDateFormat
import java.util.*

import calendar.alarm.data.ScheduledAlarmEntity
import calendar.alarm.ui.theme.secondaryTextColor

@Composable
fun AlarmItem(
    alarm: ScheduledAlarmEntity,
    backgroundColor: Color,
    onDeleteClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
    val start = formatter.format(Date(alarm.startTime))
    val trigger = formatter.format(Date(alarm.triggerTime))

    Row(
        modifier = modifier
            .fillMaxWidth()
            .calendarRowBackground(backgroundColor, fillAlpha = CALENDAR_ROW_FILL_ALPHA)
            .padding(start = CALENDAR_BAR_WIDTH + 8.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        Column (modifier = Modifier.weight(1f)) {
            Text(
                text = trigger,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                style = androidx.compose.material3.MaterialTheme.typography.bodyLarge
            )
        }
        Column (modifier = Modifier.weight(3f)){
            Text(text = alarm.title,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
            Text(text = "Event starting at $start",
                maxLines = 1,
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                color = secondaryTextColor())
        }
        Column (
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.End,
        ) {
            IconButton(
                onClick = { onDeleteClick(alarm.eventId) }
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Alarm",
                )
            }
        }
    }
}
