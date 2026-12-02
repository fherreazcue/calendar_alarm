package calendar.alarm

import calendar.alarm.calendar.AccountSettingsChanges
import calendar.alarm.calendar.CalendarSettings
import calendar.alarm.calendar.commonValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountSettingsChangesTest {
    private fun cal(id: Long, color: String, offset: Int, ringtone: String = "default") = CalendarSettings(
        id = id, calendarName = "c$id", accountName = "a", accountType = "t", sync = true,
        nickname = "c$id", colorHex = color, ringtone = ringtone, offset = offset, allDayOffset = 240,
    )

    private val calendars = listOf(cal(1, "#F44336", 5), cal(2, "#2196F3", 10))

    @Test fun onlyChangedFieldsAreApplied() {
        val updated = AccountSettingsChanges(offset = 15).applyTo(calendars)
        assertEquals(listOf(15, 15), updated.map { it.offset })
        // Colours were not touched, so each calendar keeps its own
        assertEquals(listOf("#F44336", "#2196F3"), updated.map { it.colorHex })
    }

    @Test fun unchangedCalendarsAreNotReturned() {
        val updated = AccountSettingsChanges(offset = 5).applyTo(calendars)
        assertEquals(listOf(2L), updated.map { it.id })
    }

    @Test fun noChanges() {
        val changes = AccountSettingsChanges()
        assertTrue(changes.isEmpty)
        assertTrue(changes.applyTo(calendars).isEmpty())
    }

    @Test fun commonValues() {
        assertEquals(240, calendars.commonValue { it.allDayOffset })
        assertNull(calendars.commonValue { it.offset })
        assertNull(emptyList<CalendarSettings>().commonValue { it.offset })
    }
}
