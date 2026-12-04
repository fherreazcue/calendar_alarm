package calendar.alarm

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

import calendar.alarm.calendar.RingtoneNames
import calendar.alarm.ui.components.ExactAlarmWarning
import calendar.alarm.ui.screens.AlarmListScreen
import calendar.alarm.ui.screens.CalendarListScreen
import calendar.alarm.ui.screens.EventListScreen
import calendar.alarm.ui.theme.CalendarAlarmTheme
import calendar.alarm.viewmodel.CalendarViewModel

class MainActivity : ComponentActivity() {
    private val tabs = listOf("Events", "Calendars", "Alarms")

    private val viewModel by viewModels<CalendarViewModel>{
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val ringtoneNames = RingtoneNames(applicationContext)
                @Suppress("UNCHECKED_CAST")
                return CalendarViewModel(app.repository, ringtoneNames) as T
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
            onPermissionsGranted()
        }
    }

    private fun onPermissionsGranted() {
        checkSpecialPermissions()
        app.watchCalendarChanges()
        viewModel.loadCalendarsAndEvents()
    }

    // Whether alarms can be set; refreshed whenever the app comes back to the foreground
    private var exactAlarmsAllowed by mutableStateOf(true)

    private fun openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = "package:$packageName".toUri()
            }
            startActivity(intent)
        }
    }

    private fun checkSpecialPermissions() {
        if (!app.alarmScheduler.canScheduleExactAlarms()) {
            openExactAlarmSettings()
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val nManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (!nManager.canUseFullScreenIntent()) {
                val intent = Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
                    data = "package:$packageName".toUri()
                }
                startActivity(intent)
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)  // PullToRefreshBox
    override fun onCreate(savedInstanceState: Bundle?) {
        // Splash screen with the logo, only for as long as start-up normally takes
        installSplashScreen()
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
            onPermissionsGranted()
        } else {
            requestPermissionLauncher.launch(permissionsNeeded.toTypedArray())
        }

        setContent {
            CalendarAlarmTheme {
                var selectedTab by rememberSaveable { mutableIntStateOf(0) }
                val eventsState by viewModel.eventsState.collectAsState()
                val calendarsState by viewModel.calendarsState.collectAsState()
                val alarmsState by viewModel.alarmsState.collectAsState()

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

                        if (!exactAlarmsAllowed) {
                            ExactAlarmWarning(onClick = ::openExactAlarmSettings)
                        }

                        // Pull down on any list to sync
                        PullToRefreshBox(
                            isRefreshing = viewModel.isSyncing,
                            onRefresh = viewModel::loadCalendarsAndEvents,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            when (selectedTab) {
                                0 -> EventListScreen(
                                    state = eventsState,
                                    onEventToggle = viewModel::setEventAlarmEnabled,
                                    onSync = viewModel::loadCalendarsAndEvents,
                                )
                                1 -> CalendarListScreen(
                                    state = calendarsState,
                                    onSettingsChange = viewModel::updateCalendars,
                                    onSync = viewModel::loadCalendarsAndEvents,
                                )
                                2 -> AlarmListScreen(
                                    state = alarmsState,
                                    onDeleteAlarm = viewModel::disableAlarm,
                                    onSync = viewModel::loadCalendarsAndEvents,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        exactAlarmsAllowed = app.alarmScheduler.canScheduleExactAlarms()
        // Refresh the list every time the app comes to the foreground
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALENDAR)
            == PackageManager.PERMISSION_GRANTED) {
            viewModel.loadCalendarsAndEvents()
        }
    }
}
