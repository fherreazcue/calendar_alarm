package calendar.alarm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import calendar.alarm.ui.theme.CalendarAlarmTheme
import android.Manifest
import android.app.AlarmManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.activity.viewModels
import calendar.alarm.viewmodel.CalendarViewModel
import android.provider.Settings
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.ExistingPeriodicWorkPolicy
import java.util.concurrent.TimeUnit

import calendar.alarm.calendar.CalendarRepository
import calendar.alarm.alarm.AlarmScheduler
import calendar.alarm.ui.screens.EventListScreen
import calendar.alarm.ui.screens.CalendarListScreen
import calendar.alarm.ui.screens.AlarmListScreen
import calendar.alarm.calendar.CalendarObserver

class MainActivity : ComponentActivity() {
    private val tabs = listOf("Events", "Calendars", "Alarms")

    private val viewModel by viewModels<CalendarViewModel>{
        object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                val repo = CalendarRepository(applicationContext)
                val scheduler = AlarmScheduler(applicationContext)
                @Suppress("UNCHECKED_CAST")
                return CalendarViewModel(repo, scheduler) as T
            }
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        val calendarGranted = permissions[Manifest.permission.READ_CALENDAR] ?: false
        val notificationGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions[Manifest.permission.POST_NOTIFICATIONS] ?: false
        } else { true }

        if (calendarGranted && notificationGranted) {
            checkSpecialPermissions()
            viewModel.loadCalendarsAndEvents()
        }
    }

    private lateinit var calendarObserver: CalendarObserver

    private fun checkSpecialPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply{
                    data = "package:$packageName".toUri()
                }
                startActivity(intent)
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val nManager = getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            if (!nManager.canUseFullScreenIntent()) {
                val intent = Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
                    data = "package:$packageName".toUri()
                }
                startActivity(intent)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Calendar permissions
        val permissionsNeeded = mutableListOf(Manifest.permission.READ_CALENDAR)
        // API 33+ requires explicit notification permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionsNeeded.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        // Check if we already have them or request them
        val allGranted = permissionsNeeded.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
        if (allGranted) {
            checkSpecialPermissions()
            viewModel.loadCalendarsAndEvents()
        } else {
            requestPermissionLauncher.launch(permissionsNeeded.toTypedArray())
        }

        setContent {
            CalendarAlarmTheme {
                var selectedTab by rememberSaveable { mutableIntStateOf(0) }
                val alarms by viewModel.alarms.collectAsState()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        TabRow(selectedTabIndex = selectedTab) {
                            tabs.forEachIndexed { index, title ->
                                Tab(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    text = { Text(title) }
                                )
                            }
                        }

                        when (selectedTab) {
                            0 -> EventListScreen(
                                events = viewModel.events.filter {
                                    viewModel.calendars.find { cal -> cal.id == it.calendarId }?.sync == true
                                },
                                calendars = viewModel.calendars,
                                onEventToggle = { eventId, enabled ->
                                    val ev = viewModel.events.find { it.id == eventId }
                                    val cal = viewModel.calendars.find { it.id == ev?.calendarId }
                                    viewModel.updateEvent(
                                        eventId,
                                        cal?.id ?: 0,
                                        enabled,
                                        cal?.offset ?: 5,
                                        cal?.ringtone ?: "default",
                                        ev?.snoozeCount ?: 0
                                    )
                                }
                            )
                            1 -> CalendarListScreen(
                                calendars = viewModel.calendars,
                                onSettingsChange = { updated ->
                                    viewModel.updateCalendar(updated)
                                }
                            )
                            2 -> AlarmListScreen(
                                alarms = alarms,
                                calendars = viewModel.calendars,
                                onDeleteAlarm = { alarm ->
                                    val ev = viewModel.events.find { it.id == alarm.eventId }
                                    val cal = viewModel.calendars.find { it.id == ev?.calendarId }
                                    viewModel.updateEvent(
                                        alarm.eventId,
                                        cal?.id ?: 0,
                                        false,
                                        cal?.offset ?: 5,
                                        cal?.ringtone ?: "default",
                                        ev?.snoozeCount ?: 0,
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        // Trigger load/sync on calendar event changes
        calendarObserver = CalendarObserver(Handler(Looper.getMainLooper())) {
            viewModel.loadCalendarsAndEvents()
        }
        contentResolver.registerContentObserver(
            android.provider.CalendarContract.Events.CONTENT_URI,
            true,
            calendarObserver
        )

        // Periodically sync calendars and events
        val syncRequest = PeriodicWorkRequestBuilder<PeriodicSyncWorker>(
            30, TimeUnit.MINUTES
        ).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "CalendarSync",
            ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )
    }

    override fun onResume() {
        super.onResume()
        // Refresh the list every time the app comes to the foreground
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALENDAR)
            == PackageManager.PERMISSION_GRANTED) {
            viewModel.loadCalendarsAndEvents()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        contentResolver.unregisterContentObserver(calendarObserver)
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CalendarAlarmTheme {
        Greeting("Android")
    }
}