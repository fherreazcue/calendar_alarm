package calendar.alarm.calendar

import android.content.Context
import android.provider.CalendarContract

class CalendarRepository(private val context: Context) {

    fun getEvents(): List<CalendarEvent> {

        val events = mutableListOf<CalendarEvent>()

        val projection = arrayOf(
            CalendarContract.Events._ID,
            CalendarContract.Events.TITLE,
            CalendarContract.Events.DTSTART,
            CalendarContract.Events.DTEND
        )

        val now = System.currentTimeMillis()

        val selection = "${CalendarContract.Events.DTSTART} >= ?"
        val selectionArgs = arrayOf(now.toString())

        val cursor = context.contentResolver.query(
            CalendarContract.Events.CONTENT_URI,
            projection,
            selection,
            selectionArgs,
            CalendarContract.Events.DTSTART + " ASC"
        )

        cursor?.use {

            val idIndex = it.getColumnIndex(CalendarContract.Events._ID)
            val titleIndex = it.getColumnIndex(CalendarContract.Events.TITLE)
            val startIndex = it.getColumnIndex(CalendarContract.Events.DTSTART)
            val endIndex = it.getColumnIndex(CalendarContract.Events.DTEND)

            while (it.moveToNext()) {

                events.add(
                    CalendarEvent(
                        id = it.getLong(idIndex),
                        title = it.getString(titleIndex) ?: "",
                        startTime = it.getLong(startIndex),
                        endTime = it.getLong(endIndex)
                    )
                )

            }
        }

        return events
    }
}
