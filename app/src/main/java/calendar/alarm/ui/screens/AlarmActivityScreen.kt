package calendar.alarm.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max

import calendar.alarm.R
import calendar.alarm.ui.theme.secondaryTextColor

@Composable
fun AlarmActivityScreen(
    title: String,
    calendarName: String,
    /** When the event starts (see alarmEventTime). */
    eventTime: String,
    onDismiss: () -> Unit,
    initialSnoozeMinutes: Int,
    onSnooze: (minutes: Int) -> Unit,
) {
    var snoozeMinutes by remember { mutableIntStateOf(max(1, initialSnoozeMinutes)) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                //App Info
                Spacer(modifier = Modifier.weight(1f))
                Image(
                    painter = painterResource(R.drawable.alarm_logo),
                    contentDescription = null,  // the app name is right below
                    modifier = Modifier.height(48.dp),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "--- Calendar Alarm ---",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 4.sp
                )

                // Alarm Info
                Spacer(modifier = Modifier.weight(1f))
                if (calendarName.isNotBlank()) {
                    Text(
                        text = calendarName,
                        style = MaterialTheme.typography.titleSmall,
                        color = secondaryTextColor(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Text(
                    text = title,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 38.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                if (eventTime.isNotBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = eventTime,
                        style = MaterialTheme.typography.titleMedium,
                        color = secondaryTextColor(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(48.dp))

                // Dismiss button
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(80.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Text("Dismiss", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }

                // Snooze buttons
                Spacer(modifier = Modifier.weight(2f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Decrease snooze buttons
                    FilledTonalButton(
                        onClick = { snoozeMinutes = max(1, snoozeMinutes - 5) },
                        modifier = Modifier.size(50.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("-5", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.size(4.dp))
                    FilledTonalButton(
                        onClick = { snoozeMinutes = max(1, snoozeMinutes - 1) },
                        modifier = Modifier.size(30.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("-1", fontSize = 12.sp)
                    }

                    // Snooze button
                    Button(
                        onClick = { onSnooze(snoozeMinutes) },
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp)
                            .padding(horizontal = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Snooze", fontSize = 18.sp)
                            Text("$snoozeMinutes min", fontSize = 12.sp)
                        }
                    }

                    // Increase snooze buttons
                    FilledTonalButton(
                        onClick = { snoozeMinutes += 1 },
                        modifier = Modifier.size(30.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("+1", fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.size(4.dp))
                    FilledTonalButton(
                        onClick = { snoozeMinutes += 5 },
                        modifier = Modifier.size(50.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("+5", fontSize = 18.sp)
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}
