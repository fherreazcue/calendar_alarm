package calendar.alarm.calendar

import android.database.ContentObserver
import android.net.Uri
import android.os.Handler

class CalendarObserver(
    handler: Handler, private val onChangeDetected: () -> Unit
) : ContentObserver(handler) {

    override fun onChange(selfChange: Boolean, uri: Uri?) {
        super.onChange(selfChange, uri)
        // Trigger the refresh and rescheduling logic
        onChangeDetected()
    }
}
