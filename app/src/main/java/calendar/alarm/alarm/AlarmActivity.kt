package calendar.alarm.alarm

import android.app.KeyguardManager
import android.content.Context
import android.media.RingtoneManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import android.app.NotificationManager
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

import calendar.alarm.app
import calendar.alarm.calendar.CalendarEvent
import calendar.alarm.calendar.DEFAULT_SNOOZE_MINUTES
import calendar.alarm.ui.screens.AlarmActivityScreen
import calendar.alarm.ui.theme.CalendarAlarmTheme
import androidx.core.net.toUri

class AlarmActivity : ComponentActivity() {
    private var mediaPlayer: android.media.MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Show over locked screen
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        keyguardManager.requestDismissKeyguard(this, null)
        // --- Loop the Alarm Sound ---
        val ringtone = intent.getStringExtra("ringtone")
        val alarmUri = if (ringtone == "default" || ringtone == null || ringtone.isEmpty()){
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        } else{ ringtone.toUri() }
        mediaPlayer = android.media.MediaPlayer().apply {
            setDataSource(this@AlarmActivity, alarmUri)
            setAudioAttributes(
                android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            isLooping = true
            prepare()
            start()
        }

        val title = intent.getStringExtra("title") ?: "Alarm"
        val notificationId = intent.getIntExtra("notificationId", -1)
        val snoozeMinutes = intent.getIntExtra("snoozeMinutes", DEFAULT_SNOOZE_MINUTES)

        setContent {
            CalendarAlarmTheme {
                AlarmActivityScreen(
                    title = title,
                    onDismiss = { dismissAlarm(notificationId) },
                    initialSnoozeMinutes = snoozeMinutes,
                    onSnooze = { minutes -> snooze(notificationId, minutes, true) }
                )
            }
        }

        // Auto-snooze for 3 min after 2 minutes of no interaction
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            if (!isFinishing) {
                val snoozeCount = intent.getIntExtra("snoozeCount", 0)
                if (snoozeCount <= 6) {
                    snooze(notificationId, 3)
                }
                else {
                    // Given up: replace the alarm's notification with a lasting "missed" one
                    dismissAlarm(notificationId)
                    MissedAlarmNotification.show(this, notificationId, title)
                }
            }
        }, 2 * 60 * 1000 + 100)
    }

    fun snooze(notificationId: Int, minutes: Int, resetSnoozeCount: Boolean = false){
        val snoozeCount = if (resetSnoozeCount){0}else{intent.getIntExtra("snoozeCount", 0)}
        val origEventID = intent.getLongExtra("eventId", -1)
        val title = intent.getStringExtra("title") ?: "Alarm"
        val ringtone = intent.getStringExtra("ringtone") ?: "default"
        // At least a minute, so the snooze alarm is never in the past (it would be dropped)
        val snoozeTriggerTime = System.currentTimeMillis() + minutes.coerceAtLeast(1) * 60 * 1000L
        val snoozeId = if (origEventID > 0) -origEventID else origEventID - 100
        val repo = app.repository
        val scheduler = app.alarmScheduler
        val snoozeEvent = CalendarEvent(
            id = snoozeId,
            title = "Snoozed - $title".replace("Snoozed - Snoozed - ", "Snoozed - "),
            startTime = snoozeTriggerTime,
            endTime = snoozeTriggerTime + (15 * 60 * 1000),
            calendarId = -42,
            calendarName = "Snooze",
            alarmEnabled = true,
            ringtone = ringtone,
            snoozeCount = snoozeCount + 1,
        )
        lifecycleScope.launch {
            try {
                repo.saveEventSettings(snoozeEvent)
                val result = scheduler.scheduleAlarm(snoozeEvent, 0)
                when (result) {
                    is SchedulerAction.Scheduled -> repo.insertScheduledAlarm(result.entity)
                    is SchedulerAction.Cancelled -> repo.deleteScheduledAlarm(result.eventId)
                    else -> {}
                }
            } finally {
                dismissAlarm(notificationId)
            }
        }
    }

    override fun onDestroy() {
        mediaPlayer?.let {
            if (it.isPlaying) it.stop()
            it.release()
        }
        mediaPlayer = null
        super.onDestroy()
    }

    fun dismissAlarm(notificationId: Int) {
        // Stop sound
        mediaPlayer?.let {
            if (it.isPlaying) it.stop()
            it.release()
        }
        mediaPlayer = null
        // Dismiss notification
        if (notificationId != -1) {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(notificationId)
        }
        // Close the alarm screen
        finishAndRemoveTask()
    }
}
