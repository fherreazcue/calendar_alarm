package calendar.alarm.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.graphics.toColorInt

import calendar.alarm.calendar.CalendarSettings
import calendar.alarm.ui.theme.secondaryTextColor
import calendar.alarm.ui.components.ColorPickerDialog
import calendar.alarm.ui.components.CalendarSettingsDialog

@Composable
fun CalendarItem(
    calendar: CalendarSettings,
    ringtoneTitle: String?,
    onSettingsChange: (CalendarSettings) -> Unit
) {
    var showColorPicker by rememberSaveable { mutableStateOf(false) }
    var showDialog by rememberSaveable { mutableStateOf(false) }

    // Add volume with vertical gradient to darker color at top and bottom
    val displayColor = MaterialTheme.colorScheme.background
    val volumeProportion = 0.1f
    val darkerColor = lerp(displayColor, Color.Black, 0.04f)
    val volumeBrush = Brush.verticalGradient(
        0.00f to darkerColor,
        volumeProportion to displayColor,
        1.00f-volumeProportion to displayColor,
        1.00f to darkerColor
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(volumeBrush)
            .padding(start = 32.dp, top = 4.dp, bottom = 4.dp,end = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
            ) {
            val brush=Color(calendar.colorHex.toColorInt())
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.onSurface,
                        shape = androidx.compose.foundation.shape.CircleShape
                    )
                    .background(brush, shape = androidx.compose.foundation.shape.CircleShape)
                    .clickable { showColorPicker = true }
            )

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
    if (showColorPicker) {
        ColorPickerDialog(
            currentColor = calendar.colorHex,
            onColorSelected = {
                onSettingsChange(calendar.copy(colorHex = it))
                showColorPicker = false
            },
            onDismiss = { showColorPicker = false }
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
