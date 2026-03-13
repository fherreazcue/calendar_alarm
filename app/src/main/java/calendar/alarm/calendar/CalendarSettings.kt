package calendar.alarm.calendar

import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class CalendarSettings(
    val id: Long,
    var nickname: String,
    var colorHex: String,
    val accountName: String,
    val accountType: String
){
    var sync  by mutableStateOf(true)
}
