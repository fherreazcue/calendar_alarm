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
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

import calendar.alarm.calendar.CalendarRepository
import calendar.alarm.calendar.CalendarEvent
import calendar.alarm.ui.screens.AlarmActivityScreen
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
        val offset = intent.getIntExtra("offset", 5)

        setContent {
            MaterialTheme {
                AlarmActivityScreen(
                    title = title,
                    onDismiss = { dismissAlarm(notificationId) },
                    initialOffset = offset,
                    onSnooze = { snoozeOffset -> snooze(notificationId, snoozeOffset,true) }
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
                    dismissAlarm(notificationId)
                }
            }
        }, 2 * 60 * 1000 + 100)
    }

    fun snooze(notificationId: Int, minutes: Int, resetSnoozeCount: Boolean = false){
        val snoozeCount = if (resetSnoozeCount){0}else{intent.getIntExtra("snoozeCount", 0)}
        val origEventID = intent.getLongExtra("eventID", -1)
        val title = intent.getStringExtra("title") ?: "Alarm"
        val ringtone = intent.getStringExtra("ringtone") ?: "default"
        val snoozeTriggerTime = System.currentTimeMillis() + (minutes * 60 * 1000)
        val snoozeId = if (origEventID > 0) -origEventID else origEventID - 100
        val repo = CalendarRepository(applicationContext)
        val scheduler = AlarmScheduler(applicationContext)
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
            repo.saveEventSetting(
                eventId = snoozeEvent.id,
                eventTitle = snoozeEvent.title,
                eventStartTime = snoozeEvent.startTime,
                eventEndTime = snoozeEvent.endTime,
                calendarId = snoozeEvent.calendarId,
                calendarName = snoozeEvent.calendarName,
                alarmEnabled = snoozeEvent.alarmEnabled,
                alarmOffset = 0,
                ringtone = snoozeEvent.ringtone,
                snoozeCount = snoozeEvent.snoozeCount,
            )
            val result = scheduler.scheduleAlarm(snoozeEvent,0)
            when (result) {
                is SchedulerAction.Scheduled -> repo.insertScheduledAlarm(result.entity)
                is SchedulerAction.Cancelled -> repo.deleteScheduledAlarm(result.eventId)
                else -> {}
            }
        }
        dismissAlarm(notificationId)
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
