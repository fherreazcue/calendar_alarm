package calendar.alarm.ui.components

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.IntentCompat
import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import calendar.alarm.calendar.RingtoneNames
import calendar.alarm.ui.theme.secondaryTextColor

/** Dialog header: a main line and a grey secondary line. */
@Composable
fun SettingsHeader(primary: String, secondary: String) {
    Column {
        Text(
            text = primary,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = secondary,
            style = MaterialTheme.typography.bodyMedium,
            color = secondaryTextColor(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Button filled with the colour, showing its hex value. With several (different) colours,
 * e.g. for an account, it shows them as a gradient and the [mixedLabel] instead.
 */
@Composable
fun ColorButton(
    colorHexes: List<String>,
    onClick: () -> Unit,
    mixedLabel: String = "Multiple colours",
) {
    val colors = colorHexes.distinctBy { it.uppercase() }.map { hex ->
        val (r, g, b) = hexToRgb(hex)
        Color(r, g, b)
    }
    val brush = if (colors.size <= 1) {
        val color = colors.firstOrNull() ?: Color.LightGray
        Brush.horizontalGradient(listOf(color, color))
    } else {
        Brush.horizontalGradient(colors)
    }
    val label = if (colors.size <= 1) colorHexes.firstOrNull()?.uppercase() ?: "" else mixedLabel
    val textColor = readableContentColor(colors.firstOrNull() ?: Color.LightGray)
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(shape)
            .background(brush)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = textColor, style = MaterialTheme.typography.labelLarge)
    }
}

/**
 * "Alarm offsets" box: an outlined group whose title sits on the top border,
 * with a numeric field per event type, each followed by "minutes before.".
 */
@Composable
fun AlarmOffsetsFieldset(
    offsetText: String,
    onOffsetChange: (String) -> Unit,
    allDayOffsetText: String,
    onAllDayOffsetChange: (String) -> Unit,
    offsetPlaceholder: String? = null,
    allDayOffsetPlaceholder: String? = null,
) {
    val outline = MaterialTheme.colorScheme.outline
    Box(modifier = Modifier.fillMaxWidth()) {
        // Border, pushed down so the title can sit on its top edge
        Column(
            modifier = Modifier
                .padding(top = 8.dp)
                .fillMaxWidth()
                .border(1.dp, outline, RoundedCornerShape(8.dp))
                .padding(start = 12.dp, end = 12.dp, top = 14.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OffsetRow("Regular events:", offsetText, onOffsetChange, offsetPlaceholder)
            OffsetRow("All day events:", allDayOffsetText, onAllDayOffsetChange, allDayOffsetPlaceholder)
        }
        // Title masking the border line behind it
        Text(
            text = "Alarm offsets",
            modifier = Modifier
                .padding(start = 12.dp)
                .background(AlertDialogDefaults.containerColor)
                .padding(horizontal = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = secondaryTextColor(),
        )
    }
}

@Composable
private fun OffsetRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String?,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
        )
        OutlinedTextField(
            value = value,
            // Digits only
            onValueChange = { new -> onValueChange(new.filter { it.isDigit() }.take(5)) },
            modifier = Modifier.width(76.dp),
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(textAlign = TextAlign.Center),
            placeholder = placeholder?.let {
                { Text(it, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        Text(
            text = "minutes before.",
            modifier = Modifier.padding(start = 8.dp),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

/**
 * "Alarm sound:" with an outlined button showing the sound's name, which opens the
 * system alarm sound picker. [ringtone] null means "keep as is" (e.g. mixed sounds).
 */
@Composable
fun RingtoneSelector(
    ringtone: String?,
    onRingtoneChange: (String) -> Unit,
    mixedLabel: String = "Multiple sounds",
) {
    val context = LocalContext.current
    // Resolving the name queries content providers: do it off the main thread
    val ringtoneName by produceState(initialValue = "…", ringtone) {
        value = if (ringtone == null) {
            mixedLabel
        } else {
            withContext(Dispatchers.IO) { RingtoneNames(context).title(ringtone) }
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.let {
                IntentCompat.getParcelableExtra(it, RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            }
            if (uri != null) onRingtoneChange(uri.toString())
        }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "Alarm sound:",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.width(12.dp))
        val shape = RoundedCornerShape(8.dp)
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(shape)
                .border(1.dp, MaterialTheme.colorScheme.outline, shape)
                .clickable {
                    val existing = ringtone
                        ?.takeUnless { it.isEmpty() || it == "default" }
                        ?.toUri()
                        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                        putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                        putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Select Alarm Sound")
                        putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existing)
                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                    }
                    launcher.launch(intent)
                }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = ringtoneName,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = "Select alarm sound",
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
