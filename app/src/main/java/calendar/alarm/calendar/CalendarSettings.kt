package calendar.alarm.calendar

import androidx.compose.ui.graphics.Color

data class CalendarSettings(
    val id: Long,
    var nickname: String,
    var color: Color,
    var sync: Boolean = true,
    val accountName: String,
    val accountType: String
)
