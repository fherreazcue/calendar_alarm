package calendar.alarm.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

import calendar.alarm.data.DEFAULT_CALENDAR_COLOR
import calendar.alarm.ui.theme.secondaryTextColor

/** Preset colours, arranged as rows of [PRESETS_PER_ROW]. The first one is the app default. */
val presetColors = listOf(
    DEFAULT_CALENDAR_COLOR, "#00FF00", "#8BC34A", "#4CAF50", "#009688", "#03CCF4", "#2196F3",
    "#0000FF", "#000099", "#673AB7", "#9C27B0", "#C21460", "#FF00FF", "#E91E63",
    "#F44336", "#FF8000", "#FFBB00", "#EEEE00", "#CC9900", "#663300", "#990000",
)
private const val PRESETS_PER_ROW = 7

/** "#RRGGBB" (or "#AARRGGBB", alpha ignored) to its red, green and blue channels (0-255). */
fun hexToRgb(hex: String): Triple<Int, Int, Int> {
    val digits = hex.removePrefix("#").takeLast(6)
    val value = digits.toIntOrNull(16) ?: 0
    return Triple((value shr 16) and 0xFF, (value shr 8) and 0xFF, value and 0xFF)
}

/** Red, green and blue channels (0-255) to an opaque "#RRGGBB" string. */
fun rgbToHex(red: Int, green: Int, blue: Int): String =
    "#%02X%02X%02X".format(red.coerceIn(0, 255), green.coerceIn(0, 255), blue.coerceIn(0, 255))

private fun rgbColor(red: Int, green: Int, blue: Int) = Color(red, green, blue)

/** Black or white, whichever reads better on top of [color]. */
fun readableContentColor(color: Color) = if (color.luminance() > 0.5f) Color.Black else Color.White

@Composable
fun ColorPickerDialog(
    currentColor: String,
    onColorSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val (initialRed, initialGreen, initialBlue) = hexToRgb(currentColor)
    var red by rememberSaveable { mutableIntStateOf(initialRed) }
    var green by rememberSaveable { mutableIntStateOf(initialGreen) }
    var blue by rememberSaveable { mutableIntStateOf(initialBlue) }
    val selectedHex = rgbToHex(red, green, blue)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select colour") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Preview: current colour on the left, new colour on the right
                ColorPreview(
                    current = rgbColor(initialRed, initialGreen, initialBlue),
                    selected = rgbColor(red, green, blue),
                )
                Text(
                    text = selectedHex,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    style = MaterialTheme.typography.labelMedium,
                    color = secondaryTextColor(),
                )

                // RGB sliders
                ChannelSlider("R", red, Color.Red) { red = it }
                ChannelSlider("G", green, Color.Green) { green = it }
                ChannelSlider("B", blue, Color.Blue) { blue = it }

                // Presets
                LabelledDivider("Presets")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    presetColors.chunked(PRESETS_PER_ROW).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            row.forEach { hex ->
                                PresetSwatch(
                                    hex = hex,
                                    selected = hex.equals(selectedHex, ignoreCase = true),
                                    onClick = {
                                        val (r, g, b) = hexToRgb(hex)
                                        red = r; green = g; blue = b
                                    },
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onColorSelected(selectedHex) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ColorPreview(current: Color, selected: Color) {
    val shape = RoundedCornerShape(8.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(current, RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text("Current", style = MaterialTheme.typography.labelSmall, color = readableContentColor(current))
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(selected, RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text("New", style = MaterialTheme.typography.labelSmall, color = readableContentColor(selected))
        }
    }
}

@Composable
private fun ChannelSlider(label: String, value: Int, color: Color, onValueChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.width(16.dp), style = MaterialTheme.typography.labelLarge)
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = 0f..255f,
            modifier = Modifier
                .weight(1f)
                .height(32.dp),
            colors = SliderDefaults.colors(thumbColor = color, activeTrackColor = color),
        )
        Text(
            text = value.toString(),
            modifier = Modifier.width(32.dp),
            style = MaterialTheme.typography.labelMedium,
            color = secondaryTextColor(),
            textAlign = androidx.compose.ui.text.style.TextAlign.End,
        )
    }
}

@Composable
private fun LabelledDivider(label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = secondaryTextColor())
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp),
            style = MaterialTheme.typography.labelSmall,
            color = secondaryTextColor(),
        )
        HorizontalDivider(modifier = Modifier.weight(1f), color = secondaryTextColor())
    }
}

@Composable
private fun PresetSwatch(hex: String, selected: Boolean, onClick: () -> Unit) {
    val (r, g, b) = hexToRgb(hex)
    val color = rgbColor(r, g, b)
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(color)
            .border(1.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                modifier = Modifier.size(20.dp),
                tint = readableContentColor(color),
            )
        }
    }
}
