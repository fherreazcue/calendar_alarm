package calendar.alarm.alarm

import android.app.KeyguardManager
import android.content.Context
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import android.app.NotificationManager

import calendar.alarm.ui.screens.AlarmActivityScreen

class AlarmActivity : ComponentActivity() {
    private var ringtone: Ringtone? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Show over locked screen
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        keyguardManager.requestDismissKeyguard(this, null)
        // Play Sound
        val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        ringtone = RingtoneManager.getRingtone(this, alarmUri)
        ringtone?.play()

        val title = intent.getStringExtra("title") ?: "Alarm"
        val notificationId = intent.getIntExtra("notificationId", -1)
        val offset = intent.getIntExtra("offset", 5)

        setContent {
            MaterialTheme {
                AlarmActivityScreen(
                    title = title,
                    onDismiss = { dismissAlarm(notificationId) },
                    initialOffset = offset,
                    onSnooze = { snoozeOffset ->
                        dismissAlarm(notificationId)
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        ringtone?.stop()
        super.onDestroy()
    }

    fun dismissAlarm(notificationId: Int) {
        // Stop sound
        ringtone?.stop()
        // Dismiss notification
        if (notificationId != -1) {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(notificationId)
        }
        // Close the alarm screen
        finishAndRemoveTask()
    }
}
