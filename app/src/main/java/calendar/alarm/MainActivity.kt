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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.activity.viewModels
import calendar.alarm.viewmodel.CalendarViewModel

import calendar.alarm.calendar.CalendarRepository
import calendar.alarm.calendar.CalendarEvent
import calendar.alarm.calendar.CalendarSettings
import calendar.alarm.ui.EventListScreen
import calendar.alarm.ui.CalendarSettingsScreen

class MainActivity : ComponentActivity() {
    private val tabs = listOf("Events", "Calendars")

    private val requestPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted: Boolean ->
            if (isGranted) {
                loadEvents()
            }
        }
    private var eventsText: String = "No permission"

    private fun loadEvents() {
        val repo = try {
            CalendarRepository(this)
        } catch (e: Exception) {
            TODO("Not yet implemented")
        }
        val events = repo.getEvents()
        eventsText = "${events.size} events found"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val repo = CalendarRepository(this)
        var events: List<CalendarEvent> = emptyList()

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_CALENDAR
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            events = repo.getEvents()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
        }

        setContent {
            CalendarAlarmTheme {
                var selectedTab by rememberSaveable { mutableStateOf(0) }

                val viewModel by viewModels<CalendarViewModel> {
                    object : androidx.lifecycle.ViewModelProvider.Factory {
                        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                            val repo = CalendarRepository(this@MainActivity)
                            @Suppress("UNCHECKED_CAST")
                            return CalendarViewModel(repo) as T
                        }
                    }
                }

                // Load calendars & events after permission
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALENDAR)
                    == PackageManager.PERMISSION_GRANTED
                ) {
                    // Tell ViewModel to load data
                    viewModel.loadCalendarsAndEvents()
                } else {
                    requestPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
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
                                calendars = viewModel.calendars
                            )
                            1 -> CalendarSettingsScreen(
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