package calendar.alarm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import calendar.alarm.ui.theme.CalendarAlarmTheme
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.activity.viewModels
import calendar.alarm.viewmodel.CalendarViewModel

import calendar.alarm.calendar.CalendarRepository
import calendar.alarm.ui.EventListScreen
import calendar.alarm.ui.CalendarListScreen

class MainActivity : ComponentActivity() {
    private val tabs = listOf("Events", "Calendars")

    private val viewModel by viewModels<CalendarViewModel>{
        object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                val repo = CalendarRepository(this@MainActivity)
                @Suppress("UNCHECKED_CAST")
                return CalendarViewModel(repo) as T
            }
        }
    }

    private val requestPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted: Boolean ->
            if (isGranted) {
                viewModel.loadCalendarsAndEvents()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_CALENDAR
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            viewModel.loadCalendarsAndEvents()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
        }

        setContent {
            CalendarAlarmTheme {
                var selectedTab by rememberSaveable { mutableIntStateOf(0) }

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
                                        enabled,
                                        cal?.offset ?: 5,
                                        cal?.ringtone ?: "default"
                                    )
                                }
                            )
                            1 -> CalendarListScreen(
                                calendars = viewModel.calendars,
                                onSettingsChange = { updated ->
                                    viewModel.updateCalendar(updated)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh the list every time the app comes to the foreground
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALENDAR)
            == PackageManager.PERMISSION_GRANTED) {
            viewModel.loadCalendarsAndEvents()
        }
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