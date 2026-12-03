package calendar.alarm

import calendar.alarm.calendar.CalendarEvent
import calendar.alarm.calendar.CalendarSettings
import calendar.alarm.calendar.alarmTriggerTime
import calendar.alarm.calendar.allDayUtcToLocal
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

class AllDayEventTest {
    private val london = ZoneId.of("Europe/London")

    private fun utcMidnight(y: Int, m: Int, d: Int) =
        LocalDateTime.of(y, m, d, 0, 0).toInstant(ZoneOffset.UTC).toEpochMilli()

    private fun local(zone: ZoneId, y: Int, m: Int, d: Int, h: Int = 0) =
        LocalDateTime.of(y, m, d, h, 0).atZone(zone).toInstant().toEpochMilli()

    @Test fun winterInLondonIsUnchanged() {
        assertEquals(local(london, 2026, 12, 4), allDayUtcToLocal(utcMidnight(2026, 12, 4), london))
    }

    @Test fun summerInLondonMovesToLocalMidnight() {
        // Midnight UTC is 01:00 BST: local midnight is an hour earlier
        assertEquals(local(london, 2026, 7, 4), allDayUtcToLocal(utcMidnight(2026, 7, 4), london))
        assertEquals(utcMidnight(2026, 7, 4) - 3_600_000, allDayUtcToLocal(utcMidnight(2026, 7, 4), london))
    }

    @Test fun westOfUtcKeepsTheSameDate() {
        val newYork = ZoneId.of("America/New_York")
        assertEquals(local(newYork, 2026, 7, 4), allDayUtcToLocal(utcMidnight(2026, 7, 4), newYork))
    }

    @Test fun summerAlarmRingsAt20Local() {
        val start = allDayUtcToLocal(utcMidnight(2026, 7, 4), london)
        val event = CalendarEvent(
            id = 1, title = "Birthday", startTime = start, endTime = start + 86_400_000,
            isAllDay = true, calendarId = 1, calendarName = "c", alarmEnabled = true,
        )
        val calendar = CalendarSettings(
            id = 1, calendarName = "c", accountName = "a", accountType = "t", sync = true,
            nickname = "c", colorHex = "#FFFFFF", ringtone = "default", offset = 5, allDayOffset = 240,
        )
        assertEquals(local(london, 2026, 7, 3, 20), alarmTriggerTime(event, calendar))
    }
}
