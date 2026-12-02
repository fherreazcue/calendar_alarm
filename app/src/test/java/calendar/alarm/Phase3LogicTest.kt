package calendar.alarm

import calendar.alarm.ui.eventAlarmLabel
import calendar.alarm.ui.eventTimeRange
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale

class EventLabelsTest {
    private val zone = ZoneId.of("Europe/London")
    private fun at(day: Int, hour: Int, minute: Int = 0) =
        ZonedDateTime.of(2026, 12, day, hour, minute, 0, 0, zone).toInstant().toEpochMilli()

    @Test fun timeRange() {
        assertEquals("09:00 - 12:00", eventTimeRange(at(3, 9), at(3, 12), false, zone, Locale.UK))
        assertEquals("All day", eventTimeRange(at(3, 0), at(4, 0), true, zone, Locale.UK))
    }

    private val now = at(2, 21, 30) // Wed 02 Dec, 21:30

    @Test fun alarmOff() {
        assertEquals("Alarm off", eventAlarmLabel(null, at(3, 9), now, zone, Locale.UK))
    }

    @Test fun alarmSameDay() {
        assertEquals("Alarm at 08:55", eventAlarmLabel(at(3, 8, 55), at(3, 9), now, zone, Locale.UK))
    }

    @Test fun alarmOnPreviousDayShowsWeekday() {
        // All-day event on Fri 04 Dec with a 4h offset rings on Thu evening
        assertEquals("Alarm at 20:00 (Thu)", eventAlarmLabel(at(3, 20), at(4, 0), now, zone, Locale.UK))
    }

    @Test fun alarmInThePast() {
        // All-day event on Thu 03 Dec whose alarm rang on Wed at 20:00
        assertEquals("Alarm passed (20:00)", eventAlarmLabel(at(2, 20), at(3, 0), now, zone, Locale.UK))
    }
}

class RingtoneTitleTest {
    @Test fun fileNamesArePrettified() {
        assertEquals("Miui Week Ringtone", calendar.alarm.calendar.prettifyRingtoneTitle("miui_week_ringtone.ogg"))
        assertEquals("Miui Week Ringtone", calendar.alarm.calendar.prettifyRingtoneTitle("miui_week_ringtone"))
    }

    @Test fun normalTitlesAreUnchanged() {
        assertEquals("Dewdrops", calendar.alarm.calendar.prettifyRingtoneTitle("Dewdrops"))
        assertEquals("Morning flower", calendar.alarm.calendar.prettifyRingtoneTitle("Morning flower"))
    }
}
