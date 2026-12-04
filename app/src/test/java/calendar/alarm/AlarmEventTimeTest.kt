package calendar.alarm

import calendar.alarm.ui.alarmEventTime
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale

class AlarmEventTimeTest {
    private val zone = ZoneId.of("Europe/London")
    private val now = millis(2026, 12, 4, 20, 0)

    private fun millis(year: Int, month: Int, day: Int, hour: Int, minute: Int) =
        ZonedDateTime.of(year, month, day, hour, minute, 0, 0, zone).toInstant().toEpochMilli()

    private fun info(start: Long, isAllDay: Boolean = false) =
        alarmEventTime(start, isAllDay, now, zone, Locale.UK)

    @Test fun eventToday() {
        assertEquals("Today, 20:05", info(millis(2026, 12, 4, 20, 5)))
    }

    @Test fun allDayEventTomorrow() {
        // All-day alarms ring the evening before
        assertEquals("Tomorrow, all day", info(millis(2026, 12, 5, 0, 0), isAllDay = true))
    }

    @Test fun laterEventsShowTheDate() {
        assertEquals("Mon 07 Dec, 09:00", info(millis(2026, 12, 7, 9, 0)))
    }
}
