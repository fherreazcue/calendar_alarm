package calendar.alarm.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp

@Composable
fun AccountSettingsDialog(
    accountName: String,
    offset: Int?,
    ringtone: String?,
    onApplyToAll: (Int?, String?) -> Unit,
    onDismiss: () -> Unit
) {

    var offsetText by remember { mutableStateOf(offset?.toString() ?: "") }
    var ringtoneText by remember { mutableStateOf(ringtone ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(accountName) },

        text = {

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                Text("Apply settings to all calendars in this account")

                TextField(
                    value = offsetText,
                    onValueChange = { offsetText = it },
                    label = { Text("Alarm offset (minutes)") }
                )

                TextField(
                    value = ringtoneText,
                    onValueChange = { ringtoneText = it },
                    label = { Text("Ringtone") }
                )
            }
        },

        confirmButton = {
            TextButton(
                onClick = {

                    val offsetValue = offsetText.toIntOrNull()

                    onApplyToAll(
                        offsetValue,
                        ringtoneText.ifBlank { null }
                    )

                    onDismiss()
                }
            ) {
                Text("Apply")
            }
        },

        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
