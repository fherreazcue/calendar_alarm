package calendar.alarm

import calendar.alarm.calendar.CalendarEvent
import calendar.alarm.calendar.CalendarSettings
import calendar.alarm.calendar.DEFAULT_ALL_DAY_OFFSET_MINUTES
import calendar.alarm.calendar.alarmOffsetMinutes
import calendar.alarm.calendar.alarmTriggerTime
import calendar.alarm.data.DEFAULT_CALENDAR_COLOR
import calendar.alarm.data.toOpaqueColorHex
import org.junit.Assert.assertEquals
import org.junit.Test

class ColorHexTest {
    @Test fun legacyDefaultBecomesNewDefault() {
        assertEquals(DEFAULT_CALENDAR_COLOR, "#11aaccee".toOpaqueColorHex())
        assertEquals(DEFAULT_CALENDAR_COLOR, "#11AACCEE".toOpaqueColorHex())
    }

    @Test fun otherArgbValuesDropAlpha() {
        assertEquals("#2196F3", "#802196f3".toOpaqueColorHex())
    }

    @Test fun opaqueValuesAreUnchanged() {
        assertEquals("#F44336", "#F44336".toOpaqueColorHex())
    }
}

class AlarmTimingTest {
    private val minute = 60 * 1000L
    private val calendar = CalendarSettings(
        id = 1, calendarName = "Work", accountName = "a", accountType = "t",
        sync = true, nickname = "Work", colorHex = "#F44336", ringtone = "default",
        offset = 10, allDayOffset = 120,
    )

    private fun event(allDay: Boolean) = CalendarEvent(
        id = 5, title = "Meeting", startTime = 1_000 * minute, endTime = 1_060 * minute,
        isAllDay = allDay, calendarId = 1, calendarName = "Work", alarmEnabled = true,
    )

    @Test fun regularEventUsesCalendarOffset() {
        assertEquals(10, alarmOffsetMinutes(event(false), calendar))
        assertEquals(990 * minute, alarmTriggerTime(event(false), calendar))
    }

    @Test fun allDayEventUsesAllDayOffset() {
        assertEquals(120, alarmOffsetMinutes(event(true), calendar))
        assertEquals(880 * minute, alarmTriggerTime(event(true), calendar))
    }

    @Test fun missingCalendarFallsBackToDefaults() {
        assertEquals(0, alarmOffsetMinutes(event(false), null))
        assertEquals(DEFAULT_ALL_DAY_OFFSET_MINUTES, alarmOffsetMinutes(event(true), null))
    }
}
