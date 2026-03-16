package calendar.alarm.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Switch
import java.text.SimpleDateFormat
import java.util.*

import calendar.alarm.calendar.CalendarEvent

@Composable
fun EventItem(
    event: CalendarEvent,
    onToggle: (Boolean) -> Unit,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    val formatter = SimpleDateFormat("EEE HH:mm", Locale.getDefault())
    val start = formatter.format(Date(event.startTime))
    val finish = formatter.format(Date(event.endTime))

    // Make the background colour slightly transparent if the alarm is disabled
    val baseAlpha = if (event.alarmEnabled) 1.0f else 0.5f
    val displayColor = backgroundColor.copy(alpha = backgroundColor.alpha * baseAlpha)
    // Add volume with vertical gradient to darker color at top and bottom
    val volumeProportion = 0.1f
    val darkerColor = lerp(displayColor, Color.Black, 0.15f)
    val volumeBrush = Brush.verticalGradient(
        0.00f to darkerColor,
        volumeProportion to displayColor,
        1.00f-volumeProportion to displayColor,
        1.00f to darkerColor
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(volumeBrush)
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column (modifier = Modifier.weight(1f)){
            Text(text = event.title,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)
            Text(text = "$start-$finish",
                maxLines = 1,
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
            Text(text = event.calendarName,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
        }
        Switch(
            checked = event.alarmEnabled,
            onCheckedChange = { onToggle(it) }
        )
    }
}
