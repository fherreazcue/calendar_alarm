package calendar.alarm

import androidx.compose.ui.state.ToggleableState
import calendar.alarm.calendar.CalendarSettings
import calendar.alarm.ui.components.AccountExpansion
import calendar.alarm.ui.components.AccountExpansion.All
import calendar.alarm.ui.components.AccountExpansion.Closed
import calendar.alarm.ui.components.AccountExpansion.SyncedOnly
import calendar.alarm.ui.components.syncState
import org.junit.Assert.assertEquals
import org.junit.Test

class AccountExpansionTest {
    private fun cal(id: Long, sync: Boolean) = CalendarSettings(
        id = id, calendarName = "c$id", accountName = "a", accountType = "t", sync = sync,
        nickname = "c$id", colorHex = "#FFFFFF", ringtone = "default", offset = 5,
    )

    private val mixed = listOf(cal(1, true), cal(2, false), cal(3, true))

    @Test fun syncStateOfGroup() {
        assertEquals(ToggleableState.Indeterminate, mixed.syncState())
        assertEquals(ToggleableState.On, listOf(cal(1, true)).syncState())
        assertEquals(ToggleableState.Off, listOf(cal(1, false), cal(2, false)).syncState())
    }

    @Test fun visibleCalendarsPerState() {
        assertEquals(emptyList<Long>(), Closed.visibleCalendars(mixed).map { it.id })
        assertEquals(listOf(1L, 3L), SyncedOnly.visibleCalendars(mixed).map { it.id })
        assertEquals(listOf(1L, 2L, 3L), All.visibleCalendars(mixed).map { it.id })
    }

    @Test fun mixedAccountsCycleThroughAllStates() {
        val s = ToggleableState.Indeterminate
        assertEquals(All, SyncedOnly.next(s))
        assertEquals(Closed, All.next(s))
        assertEquals(SyncedOnly, Closed.next(s))
    }

    @Test fun uniformAccountsSkipSyncedOnly() {
        for (s in listOf(ToggleableState.On, ToggleableState.Off)) {
            assertEquals(All, Closed.next(s))
            assertEquals(All, SyncedOnly.next(s))
            assertEquals(Closed, All.next(s))
        }
    }

    @Test fun defaultIsSyncedOnly() {
        assertEquals(SyncedOnly, AccountExpansion.DEFAULT)
    }
}
