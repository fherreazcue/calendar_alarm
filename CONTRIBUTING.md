# How to contribute

Bug reports and ideas are welcome as [issues](https://github.com/fherreazcue/calendar_alarm/issues).
For code changes, work on a branch and open a pull request against `main`.


## Desired behaviour

This is a list of desired features of the app, based on which the code has been built on.
Hopefully, all of these are things users want, but feedback (in the form of issues) is welcome.

- **Events are impossible to miss.**
  A calendar notification is easy to overlook; the point of this app is that you can't.
  - Instead of a ping, events behave like alarms: full screen, also over the lock screen,
    with a looping sound at alarm volume.
  - Alarms also triggered when the phone is on silent mode.
  - Alarms contain all the information needed to identify the event (calendar, title, start time)
  - Alarms are exact, so they ring on time even when the phone is idle.
  - If not dismissed (in 2 min), they auto snooze (3 min later).
  - The auto snooze happens many times (7), but not forever, so a forgotten phone does not ring all day.
  - If missed all those times, a silent "Missed alarm" notification stays until tapped or swiped away.
- **Not all calendars are the same.**
  A work meeting, a birthday and a shared family calendar need different reminders.
  - Which calendars are synced (generate alarms) can be configured.
  - The offset from the event is configurable for each calendar.
  - The sound can be configured for each calendar, so you know what it is before looking.
  - It is easy to see which event/alarm comes from which calendar (colour and nickname).
  - Settings can be changed for all the calendars of an account at once. Only the settings
    actually changed are applied, so calendars keep their own values for the rest.
- **Not all events are the same.**
  - All day events can be configured separately (avoid alarms at midnight). By default they
    ring at 20:00 the evening before.
  - All day events fall on the right day and time also in summer time and other time zones.
  - Each event in an event series gets an alarm.
- **A clear list of events and scheduled alarms.**
  You should be able to trust what will ring, and when, without waiting for it.
  - When alarms are scheduled is visible in advance. Alarms are set up to 3 days ahead
    (events are listed 14 days ahead); not yet scheduled alarm times are shown in a lighter font.
  - Event alarms can be switched off in advance.
  - Changes in alarm list are reflected in event list and vice versa.
- **Snoozing is flexible and sensible.**
  - Default value equal to the calendar event's offset (the one for regular events).
  - Once snoozed, or if offset is 0, it defaults to 5 min.
  - Can be adjusted in steps of 1 and 5 min, and never goes below 1 min.
  - Can be snoozed an infinite number of times.
- **Synchronization and app start.**
  Alarms are only as good as the last sync.
  - New or changed events must be picked up without having to open the app.
  - Resilient, even when app is swiped away: calendar changes are picked up straight away,
    with a sync every 15 minutes as a fallback.
  - Comes back on a phone reboot.
  - Visible to the user (last sync).
  - Can be manually triggered: by opening the app, pulling down on a list, or tapping the status bar.
  - Problems are visible: if alarms are not allowed (Android's "Alarms & reminders"), the app
    says so and links to the setting, instead of silently not ringing.

## Developer guide

### Requirements

- Android Studio, or the Android SDK (API 36) on its own.
- JDK 17 or 21 to run Gradle. Newer JDKs (e.g. 25, which recent Android Studio versions bundle)
  are not supported by the Gradle version used here: point `JAVA_HOME` at a JDK 21 if Gradle
  fails with just the Java version as its error.
- A phone (Android 10 or newer) with USB debugging enabled. An emulator works too, but alarms
  and background syncs are best tested on a real device.

### Local deployment

Build and install a debug version on a connected phone, and run the unit tests:

```bash
./gradlew installDebug testDebugUnitTest
```

Or use Run in Android Studio.

Debug builds are signed with your computer's debug key, release builds with the release key.
Android only updates an app with one signed by the same key, so to switch a phone between a
debug build and a release, uninstall the app first (this deletes its settings).

### How it works

- `calendar/CalendarRepository.kt`: the sync. It reads calendars and events from Android's
  calendar, stores the user's settings (Room database, `data/`), and sets or cancels the alarms.
- `alarm/`: setting alarms (`AlarmScheduler`), and what happens when one goes off (a
  notification and the full-screen `AlarmActivity`, with snooze).
- `viewmodel/` and `ui/`: the three tabs (Jetpack Compose), one UI state per tab.
- Syncs run when the app opens, when a setting changes, when calendar events change
  (`CalendarChangeWorker`, even when the app is not running), every 15 minutes
  (`PeriodicSyncWorker`), and after a restart or when alarms are allowed again (`BootReceiver`).
- Time windows and default offsets are in `calendar/AlarmTiming.kt`.

### Database changes

The settings live in a Room database (`data/AppDatabase.kt`). When changing an entity, increase
the database `version` and add a `Migration` (see `MIGRATION_8_9`), otherwise the app crashes on
start for existing users.

### Releases

Pushing a version tag builds a signed APK and publishes it as a GitHub release
(`.github/workflows/release.yml`):

```bash
git tag v1.1 && git push origin v1.1
```

- Tags look like `v1.2` or `v1.2.3`. The version shown in the app comes from the tag, and the
  internal version code is derived from it (`v1.2.3` → `10203`), so each release must have a
  higher version than the last.
- The workflow signs the APK with the release key, stored in the repository secrets
  `KEYSTORE_BASE64` (the keystore, base64 encoded), `KEYSTORE_PASSWORD`, `KEY_ALIAS` and
  `KEY_PASSWORD`. Keep a backup of the keystore and its password: secrets cannot be read back,
  and without the same key, phones cannot update to new releases.

To build a release-signed APK locally (e.g. to try a development version on a phone that has a
release installed), provide the key through environment variables. For example, with the
keystore and a file holding its password in the `.secrets` folder (ignored by git):

```bash
KSPASS="$(cat .secrets/pass.keystore)"
RELEASE_KEYSTORE_PATH="$PWD/.secrets/calendar-alarm-release.jks" \
RELEASE_KEYSTORE_PASSWORD="$KSPASS" \
RELEASE_KEY_ALIAS=calendar-alarm \
RELEASE_KEY_PASSWORD="$KSPASS" \
./gradlew assembleRelease -PappVersionName=1.1-dev -PappVersionCode=10001
unset KSPASS
adb install -r app/build/outputs/apk/release/app-release.apk
```

The password is read from the file (so it never appears on screen or in the shell history) and
forgotten after the build. `adb install -r` updates the installed app, keeping its settings.

Use a version code just above the installed release, and below the next one, so the next
release still installs as an update.
