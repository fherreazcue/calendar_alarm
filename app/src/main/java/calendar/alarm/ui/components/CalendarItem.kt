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
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.graphics.toColorInt

import calendar.alarm.calendar.CalendarSettings
import calendar.alarm.ui.components.ColorPickerDialog
import calendar.alarm.ui.components.CalendarSettingsDialog

@Composable
fun CalendarItem(
    calendar: CalendarSettings,
    onSettingsChange: (CalendarSettings) -> Unit
) {
    var showColorPicker by rememberSaveable { mutableStateOf(false) }
    var showDialog by rememberSaveable { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, top = 4.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
            ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(Color(calendar.colorHex.toColorInt()))
                    .clickable { showColorPicker = true }
            )

            IconButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Settings, contentDescription = "Calendar Settings")
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = calendar.nickname,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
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
