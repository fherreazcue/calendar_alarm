package calendar.alarm.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val presetColors = listOf(
    "#F44336", "#E91E63", "#9C27B0", "#673AB7",
    "#3F51B5", "#2196F3", "#03A9F4", "#009688",
    "#4CAF50", "#8BC34A", "#FFC107", "#FF9800"
)


fun isValidHex(hex: String): Boolean {
    return Regex("^#([0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})$").matches(hex)
}

fun hexToColor(hex: String): Color {
    return Color(android.graphics.Color.parseColor(hex))
}

@Composable
fun ColorPickerDialog(
    currentColor: String,
    onColorSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select color") },
        text = {

            Column {

                presetColors.chunked(4).forEach { row ->

                    Row {

                        row.forEach { hex ->

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .padding(4.dp)
                                    .background(hexToColor(hex))
                                    .clickable {
                                        onColorSelected(hex)
                                    }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
