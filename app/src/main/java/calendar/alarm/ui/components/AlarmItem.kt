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
import java.text.SimpleDateFormat
import java.util.*

import calendar.alarm.data.ScheduledAlarmEntity

@Composable
fun AlarmItem(
    alarm: ScheduledAlarmEntity,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
    val start = formatter.format(Date(alarm.startTime))
    val trigger = formatter.format(Date(alarm.triggerTime))

    // Add volume with vertical gradient to darker color at top and bottom
    val volumeProportion = 0.1f
    val darkerColor = lerp(backgroundColor, Color.Black, 0.15f)
    val volumeBrush = Brush.verticalGradient(
        0.00f to darkerColor,
        volumeProportion to backgroundColor,
        1.00f-volumeProportion to backgroundColor,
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
            Text(text = trigger,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
            Text(text = alarm.title,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)
            Text(text = start,
                maxLines = 1,
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
        }
    }
}
