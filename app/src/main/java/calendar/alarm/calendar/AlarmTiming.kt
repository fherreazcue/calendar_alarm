package calendar.alarm.calendar

import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

const val DEFAULT_ALL_DAY_OFFSET_MINUTES = 4 * 60

/** Snooze length offered when there is no calendar offset to start from. */
const val DEFAULT_SNOOZE_MINUTES = 5

const val DAY_MILLIS = 24 * 60 * 60 * 1000L
/** How far ahead calendar events are fetched. */
const val EVENTS_WINDOW_DAYS = 14
/** How far ahead alarms are actually scheduled. */
const val ALARMS_WINDOW_DAYS = 3

/** Minutes before the event start at which its alarm should ring, as configured on its calendar. */
fun alarmOffsetMinutes(event: CalendarEvent, calendar: CalendarSettings?): Int =
    if (event.isAllDay) {
        calendar?.allDayOffset ?: DEFAULT_ALL_DAY_OFFSET_MINUTES
    } else {
        calendar?.offset ?: 0
    }

/**
 * The calendar stores all-day events at midnight UTC of their date. Returns local midnight
 * of that date instead, so they fall on the right day and their alarms ring at the right
 * local time also in summer time (and in timezones other than UTC).
 */
fun allDayUtcToLocal(utcMillis: Long, zone: ZoneId = ZoneId.systemDefault()): Long =
    Instant.ofEpochMilli(utcMillis)
        .atZone(ZoneOffset.UTC)
        .toLocalDate()
        .atStartOfDay(zone)
        .toInstant()
        .toEpochMilli()

/**
 * Minutes the snooze picker starts at when the alarm rings: the calendar's (regular event) alarm
 * offset, also for all-day events, whose offset is hours long. [DEFAULT_SNOOZE_MINUTES] without
 * a calendar (e.g. an alarm that was already snoozed) or with a zero offset.
 */
fun snoozeMinutes(calendar: CalendarSettings?): Int =
    calendar?.offset?.takeIf { it >= 1 } ?: DEFAULT_SNOOZE_MINUTES

/** Time (epoch millis) at which the event's alarm should ring. */
fun alarmTriggerTime(event: CalendarEvent, calendar: CalendarSettings?): Long =
    event.startTime - alarmOffsetMinutes(event, calendar) * 60 * 1000L
