package calendar.alarm.calendar

import android.content.Context
import android.provider.CalendarContract
import androidx.compose.ui.graphics.Color


class CalendarRepository(private val context: Context) {

    fun getEvents(): List<CalendarEvent> {

        val events = mutableListOf<CalendarEvent>()

        // 1. Build a map of calendar IDs → names
        val calendarCursor = context.contentResolver.query(
            CalendarContract.Calendars.CONTENT_URI,
            arrayOf(CalendarContract.Calendars._ID, CalendarContract.Calendars.CALENDAR_DISPLAY_NAME),
            null, null, null
        )
        val calendarMap = mutableMapOf<Long, String>()
        calendarCursor?.use {
            val idIdx = it.getColumnIndex(CalendarContract.Calendars._ID)
            val nameIdx = it.getColumnIndex(CalendarContract.Calendars.CALENDAR_DISPLAY_NAME)
            while (it.moveToNext()) {
                calendarMap[it.getLong(idIdx)] = it.getString(nameIdx) ?: "Unknown"
            }
        }

        // 2. Query upcoming events
        val projection = arrayOf(
            CalendarContract.Events._ID,
            CalendarContract.Events.TITLE,
            CalendarContract.Events.DTSTART,
            CalendarContract.Events.DTEND,
            CalendarContract.Events.CALENDAR_ID
        )

        val now = System.currentTimeMillis()
        val selection = "${CalendarContract.Events.DTSTART} >= ?"
        val selectionArgs = arrayOf(now.toString())

        val eventCursor = context.contentResolver.query(
            CalendarContract.Events.CONTENT_URI,
            projection,
            selection,
            selectionArgs,
            CalendarContract.Events.DTSTART + " ASC"
        )

        eventCursor?.use {
            val idIdx = it.getColumnIndex(CalendarContract.Events._ID)
            val titleIdx = it.getColumnIndex(CalendarContract.Events.TITLE)
            val startIdx = it.getColumnIndex(CalendarContract.Events.DTSTART)
            val endIdx = it.getColumnIndex(CalendarContract.Events.DTEND)
            val calIdIdx = it.getColumnIndex(CalendarContract.Events.CALENDAR_ID)

            while (it.moveToNext()) {
                val calId = it.getLong(calIdIdx)
                val calName = calendarMap[calId] ?: "Unknown"

                events.add(
                    CalendarEvent(
                        id = it.getLong(idIdx),
                        title = it.getString(titleIdx) ?: "",
                        startTime = it.getLong(startIdx),
                        endTime = it.getLong(endIdx),
                        calendarId = calId,
                        calendarName = calName
                    )
                )
            }
        }

        return events
    }

    fun getCalendars(): List<CalendarSettings> {
        val calendars = mutableListOf<CalendarSettings>()

        val cursor = context.contentResolver.query(
            CalendarContract.Calendars.CONTENT_URI,
            arrayOf(
                CalendarContract.Calendars._ID,
                CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
                CalendarContract.Calendars.ACCOUNT_NAME,
                CalendarContract.Calendars.ACCOUNT_TYPE
            ),
            null, null, null
        )

        cursor?.use {
            val idIdx = it.getColumnIndex(CalendarContract.Calendars._ID)
            val nameIdx = it.getColumnIndex(CalendarContract.Calendars.CALENDAR_DISPLAY_NAME)
            val accountNameIdx = it.getColumnIndex(CalendarContract.Calendars.ACCOUNT_NAME)
            val accountTypeIdx = it.getColumnIndex(CalendarContract.Calendars.ACCOUNT_TYPE)

            while (it.moveToNext()) {
                calendars.add(
                    CalendarSettings(
                        // Calendar identity
                        id = it.getLong(idIdx),
                        calendarName =  it.getString(nameIdx) ?: "Unknown",
                        accountName = it.getString(accountNameIdx) ?: "Unknown",
                        accountType = it.getString(accountTypeIdx) ?: "Unknown",
                        // User configuration
                        sync = true,
                        nickname = it.getString(nameIdx) ?: "Unknown",
                        colorHex = "#11aaccee",
                        ringtone = "default",
                        offset = 5,
                    )
                )
            }
        }

        return calendars
    }


}
