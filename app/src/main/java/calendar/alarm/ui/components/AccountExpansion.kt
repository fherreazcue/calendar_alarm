package calendar.alarm.ui.components

import androidx.compose.ui.state.ToggleableState

import calendar.alarm.calendar.CalendarSettings

/** How much of an account's calendar list is shown on the calendars tab. */
enum class AccountExpansion(val caret: String) {
    Closed("▶"),      // Show nothing
    SyncedOnly("◢"),  // Show synced calendars only
    All("▼");         // Show everything

    fun visibleCalendars(calendars: List<CalendarSettings>): List<CalendarSettings> = when (this) {
        Closed -> emptyList()
        SyncedOnly -> calendars.filter { it.sync }
        All -> calendars
    }

    /**
     * Next state when the account row is tapped. "Synced only" is skipped when it would look
     * the same as closed (nothing synced) or open (everything synced).
     */
    fun next(syncState: ToggleableState): AccountExpansion =
        if (syncState == ToggleableState.Indeterminate) {
            entries[(ordinal + 1) % entries.size]
        } else {
            if (this == All) Closed else All
        }

    companion object {
        val DEFAULT = SyncedOnly
    }
}

/** Sync state of a group of calendars, for the account's tri-state checkbox. */
fun List<CalendarSettings>.syncState(): ToggleableState = when {
    all { it.sync } -> ToggleableState.On
    none { it.sync } -> ToggleableState.Off
    else -> ToggleableState.Indeterminate
}
