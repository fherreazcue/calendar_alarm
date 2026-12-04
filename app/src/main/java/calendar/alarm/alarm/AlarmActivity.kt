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
import calendar.alarm.calendar.SNOOZE_CALENDAR_ID
import calendar.alarm.ui.alarmEventTime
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
                    calendarName = eventInfo().calendarName,
                    eventTime = eventInfo().time,
                    onDismiss = { dismissAlarm(notificationId) },
                    initialSnoozeMinutes = snoozeMinutes,
                    onSnooze = { minutes -> snooze(notificationId, minutes, true) }
                )
            }
        }

        // Auto-snooze after ringing for a while with no interaction, a limited number of times
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            if (!isFinishing) {
                val snoozeCount = intent.getIntExtra("snoozeCount", 0)
                if (snoozeCount < MAX_AUTO_SNOOZES) {
                    snooze(notificationId, AUTO_SNOOZE_MINUTES)
                }
                else {
                    // Given up: replace the alarm's notification with a lasting "missed" one,
                    // saying when it first rang (each unanswered round rang, then snoozed)
                    val minutesRinging = snoozeCount * (RING_MINUTES + AUTO_SNOOZE_MINUTES) + RING_MINUTES
                    val firstRang = System.currentTimeMillis() - minutesRinging * 60 * 1000L
                    dismissAlarm(notificationId)
                    MissedAlarmNotification.show(this, notificationId, title, firstRang)
                }
            }
        }, RING_MINUTES * 60 * 1000L + 100)
    }

    private data class EventInfo(val calendarName: String, val time: String) {
        /** Snoozes keep this in their calendar name: calendar, then time, on separate lines. */
        fun encode() = "$calendarName\n$time"

        companion object {
            fun decode(text: String) = EventInfo(text.substringBefore('\n'), text.substringAfter('\n', ""))
        }
    }

    /**
     * The event's calendar and time, for the alarm screen. Worked out on the first ring, and
     * passed on as is by snoozes (see [snooze]).
     */
    private fun eventInfo(): EventInfo {
        val calendarName = intent.getStringExtra("calendarName") ?: ""
        if (intent.getLongExtra("calendarId", 0) == SNOOZE_CALENDAR_ID) return EventInfo.decode(calendarName)
        val startTime = intent.getLongExtra("startTime", 0)
        val time = if (startTime == 0L) "" else alarmEventTime(startTime, intent.getBooleanExtra("isAllDay", false))
        return EventInfo(calendarName, time)
    }

    fun snooze(notificationId: Int, minutes: Int, resetSnoozeCount: Boolean = false){
        // Auto-snoozes so far for the next ring. A snooze by hand starts over, so every unanswered
        // run is the same length (and the missed notification can tell when it started)
        val nextSnoozeCount = if (resetSnoozeCount) 0 else intent.getIntExtra("snoozeCount", 0) + 1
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
            calendarId = SNOOZE_CALENDAR_ID,
            // Snoozes are not calendar events and lose the event's own time and calendar, so they
            // carry the description of the event shown on the alarm screen instead
            calendarName = eventInfo().encode(),
            alarmEnabled = true,
            ringtone = ringtone,
            snoozeCount = nextSnoozeCount,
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

    companion object {
        /** How long an alarm rings before it snoozes itself. */
        private const val RING_MINUTES = 2
        private const val AUTO_SNOOZE_MINUTES = 3
        /** Auto-snoozes before giving up, so a forgotten phone does not ring all day. */
        private const val MAX_AUTO_SNOOZES = 7
    }
}
