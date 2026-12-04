

<img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.webp" alt="Calendar Alarm logo" width="96" align="right">

# Calendar Alarm

An Android app that turns your calendar events into real alarms: full-screen, with sound, even when the phone is locked.

## Features

- Alarms for upcoming events from the calendars on your phone (Google, Exchange, ...).
- Per-calendar settings: on/off, nickname, colour, alarm sound, and how long before the event the alarm rings (separately for all-day events).
- Turn the alarm off for single events.
- Snooze from the alarm screen, for as many minutes as you like.
- Stays up to date in the background: new or changed events are picked up automatically.

A more complete list of features and [desired behaviour](CONTRIBUTING.md#desired-behaviour) is available in the contributing guide.

## Install

1. On your phone, download the `.apk` from the latest [release](https://github.com/fherreazcue/calendar_alarm/releases).
2. Open it, and allow your browser to install apps if asked.
3. Open the app and allow access to your calendar, notifications, **Alarms & reminders** and full-screen notifications.

## Quick user guide

The app has three tabs:

- **Events**: upcoming events (next 14 days) and when their alarm will ring.
  Use the switch to turn an event's alarm off.
- **Calendars**: your calendars, grouped by account.
  - Tick a calendar to get alarms for its events.
  - Tap ⚙ on a calendar to change its settings, or on an account to change all its calendars at once.
  - Tap an account to show its active calendars, all of them, or none.
- **Alarms**: the alarms currently set. Tap 🗑 to cancel one.
  Alarms are scheduled for events up to 3 days ahead, so events further than 3 days in the future will not show up here. The *Events* tab shows the alarm time in bold when it is scheduled, and with a lighter font when it has not been scheduled yet.

When an alarm rings, tap **Dismiss**, or adjust the minutes and tap **Snooze**. If you don't respond, it snoozes itself for 3 minutes.

Defaults: alarms ring 5 minutes before events, and at 20:00 the evening before all-day events.
