package calendar.alarm.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

@Composable
fun AccountSettingsDialog(
    accountName: String,
    offset: Int?,
    allDayOffset: Int?,
    ringtone: String?,
    onApplyToAll: (Int?, Int?, String?) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var offsetText by remember { mutableStateOf(offset?.toString() ?: "") }
    var allDayOffsetText by remember { mutableStateOf(allDayOffset?.toString() ?: "") }
    var ringtoneUriString by remember { mutableStateOf(ringtone ?: "default") }

    // Helper to get a human-readable name for the URI
    val ringtoneName = remember(ringtoneUriString) {
        if (ringtoneUriString == "default" || ringtoneUriString.isEmpty()) {
            "Default Alarm"
        } else {
            try {
                val uri = Uri.parse(ringtoneUriString)
                RingtoneManager.getRingtone(context, uri)?.getTitle(context) ?: "Unknown Tone"
            } catch (e: Exception) {
                "Default Alarm"
            }
        }
    }

    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            if (uri != null) {
                ringtoneUriString = uri.toString()
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(accountName) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Apply settings to all calendars in this account")

                TextField(
                    value = offsetText,
                    onValueChange = { offsetText = it },
                    label = { Text("Alarm offset (min)") }
                )

                TextField(
                    value = allDayOffsetText,
                    onValueChange = { allDayOffsetText = it },
                    label = { Text("Alarm offset for all day events (min)") }
                )

                // Ringtone Selector
                OutlinedTextField(
                    value = ringtoneName,
                    onValueChange = { },
                    label = { Text("Ringtone") },
                    readOnly = true,
                    trailingIcon = {
                        Icon(Icons.Default.Notifications, contentDescription = "Select Ringtone")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                putExtra(
                                    RingtoneManager.EXTRA_RINGTONE_TYPE,
                                    RingtoneManager.TYPE_ALARM
                                )
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Select Alarm Sound")
                                putExtra(
                                    RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,
                                    Uri.parse(ringtoneUriString)
                                )
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                            }
                            ringtonePickerLauncher.launch(intent)
                        },
                    enabled = false, // Disable typing but keep clickable via Modifier
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurface,
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val offsetValue = offsetText.toIntOrNull()
                    val allDayOffsetValue = allDayOffsetText.toIntOrNull()
                    onApplyToAll(
                        offsetValue,
                        allDayOffsetValue,
                        ringtoneUriString,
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
