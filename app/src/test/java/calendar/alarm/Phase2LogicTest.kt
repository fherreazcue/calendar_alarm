package calendar.alarm

import calendar.alarm.calendar.CalendarSettings
import calendar.alarm.data.ScheduledAlarmEntity
import calendar.alarm.ui.dayHeader
import calendar.alarm.ui.formatLastSynced
import calendar.alarm.viewmodel.AlarmsUiState
import calendar.alarm.viewmodel.CalendarsUiState
import calendar.alarm.viewmodel.EventsUiState
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale

class DateLabelsTest {
    private val today = LocalDate.of(2026, 12, 2) // a Wednesday

    @Test fun todayAndTomorrowArePrefixed() {
        assertEquals("Today · Wed 02 Dec", dayHeader(today, today, Locale.UK))
        assertEquals("Tomorrow · Thu 03 Dec", dayHeader(today.plusDays(1), today, Locale.UK))
    }

    @Test fun otherDaysAreJustTheDate() {
        assertEquals("Fri 04 Dec", dayHeader(today.plusDays(2), today, Locale.UK))
    }

    @Test fun lastSyncedShowsTimeTodayAndDateOtherwise() {
        val zone = ZoneId.of("Europe/London")
        val now = ZonedDateTime.of(2026, 12, 2, 18, 0, 0, 0, zone).toInstant().toEpochMilli()
        val earlierToday = ZonedDateTime.of(2026, 12, 2, 9, 5, 0, 0, zone).toInstant().toEpochMilli()
        val yesterday = ZonedDateTime.of(2026, 12, 1, 23, 50, 0, 0, zone).toInstant().toEpochMilli()
        assertEquals("09:05", formatLastSynced(earlierToday, now, zone, Locale.UK))
        assertEquals("01 Dec 23:50", formatLastSynced(yesterday, now, zone, Locale.UK))
        assertEquals("--:--", formatLastSynced(null, now, zone, Locale.UK))
    }
}

class StatusMessageTest {
    private fun cal(id: Long, account: String, sync: Boolean) = CalendarSettings(
        id = id, calendarName = "c$id", accountName = account, accountType = "t",
        sync = sync, nickname = "c$id", colorHex = "#FFFFFF", ringtone = "default", offset = 0,
    )

    private fun alarm(id: Long) = ScheduledAlarmEntity(id, 1, "a", 0, 0, id.toInt())

    @Test fun events() {
        assertEquals("No upcoming events in the next 14 days", EventsUiState().statusMessage)
    }

    @Test fun calendars() {
        val state = CalendarsUiState(
            listOf(cal(1, "a", true), cal(2, "a", false), cal(3, "b", true))
        )
        assertEquals("Sync on for 2 of 3 calendars from 2 accounts", state.statusMessage)
        assertEquals(
            "Sync on for 1 of 1 calendar from 1 account",
            CalendarsUiState(listOf(cal(1, "a", true))).statusMessage,
        )
    }

    @Test fun alarms() {
        assertEquals("No alarms scheduled in the next 3 days", AlarmsUiState().statusMessage)
        assertEquals("1 alarm scheduled in the next 3 days", AlarmsUiState(listOf(alarm(1))).statusMessage)
        assertEquals(
            "2 alarms scheduled in the next 3 days",
            AlarmsUiState(listOf(alarm(1), alarm(2))).statusMessage,
        )
    }
}
