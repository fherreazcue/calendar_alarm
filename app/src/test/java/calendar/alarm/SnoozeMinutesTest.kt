package calendar.alarm

import calendar.alarm.calendar.CalendarSettings
import calendar.alarm.calendar.DEFAULT_SNOOZE_MINUTES
import calendar.alarm.calendar.snoozeMinutes
import org.junit.Assert.assertEquals
import org.junit.Test

class SnoozeMinutesTest {
    private fun cal(offset: Int, allDayOffset: Int = 240) = CalendarSettings(
        id = 1, calendarName = "c", accountName = "a", accountType = "t", sync = true,
        nickname = "c", colorHex = "#FFFFFF", ringtone = "default",
        offset = offset, allDayOffset = allDayOffset,
    )

    @Test fun startsAtTheCalendarsRegularOffset() {
        assertEquals(10, snoozeMinutes(cal(offset = 10)))
    }

    @Test fun allDayOffsetIsNotUsed() {
        // Same calendar for all-day events: its regular offset, not the 4 hours
        assertEquals(5, snoozeMinutes(cal(offset = 5, allDayOffset = 240)))
    }

    @Test fun defaultWithoutCalendarOrWithZeroOffset() {
        assertEquals(DEFAULT_SNOOZE_MINUTES, snoozeMinutes(null))
        assertEquals(DEFAULT_SNOOZE_MINUTES, snoozeMinutes(cal(offset = 0)))
    }
}
