package com.tennistracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import com.tennistracker.data.MatchRecord
import com.tennistracker.data.MatchStore
import com.tennistracker.data.Skill
import com.tennistracker.ui.*

class MainViewModel(app: android.app.Application) : AndroidViewModel(app) {
    private val store = MatchStore(app)
    var matches by mutableStateOf(store.load())
        private set

    fun addMatch(record: MatchRecord) {
        matches = matches + record
        store.save(matches)
    }

    fun historyAverage(): Map<Skill, Double> =
        Skill.entries.associateWith { skill ->
            if (matches.isEmpty()) 5.0
            else matches.map { it.ratings[skill] ?: 5 }.average()
        }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TennisTrackerTheme {
                val vm: MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
                var tab by remember { mutableStateOf(AppTab.LOG) }
                var detailMatch by remember { mutableStateOf<MatchRecord?>(null) }

                Surface(modifier = Modifier.fillMaxSize().background(BgDark)) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (detailMatch != null) {
                            MatchSummaryScreen(
                                match = detailMatch!!,
                                historyAvg = vm.historyAverage(),
                                onBack = { detailMatch = null }
                            )
                        } else {
                            when (tab) {
                                AppTab.LOG -> LogMatchScreen(
                                    onSave = { record ->
                                        vm.addMatch(record)
                                        detailMatch = record
                                        tab = AppTab.HISTORY
                                    }
                                )
                                AppTab.HISTORY -> HistoryScreen(
                                    matches = vm.matches,
                                    onSelectMatch = { detailMatch = it }
                                )
                                AppTab.SUMMARY -> AllTimeSummaryScreen(matches = vm.matches)
                            }

                            // Bottom Navigation Bar
                            NavigationBar(
                                modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter),
                                containerColor = BgPanel
                            ) {
                                NavigationBarItem(
                                    selected = tab == AppTab.LOG,
                                    onClick = { tab = AppTab.LOG },
                                    icon = { Icon(Icons.Default.Add, null) },
                                    label = { Text("Log") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = AccentRed,
                                        selectedTextColor = AccentRed,
                                        indicatorColor = AccentRed.copy(alpha = 0.15f),
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    )
                                )
                                NavigationBarItem(
                                    selected = tab == AppTab.HISTORY,
                                    onClick = { tab = AppTab.HISTORY },
                                    icon = { Icon(Icons.Default.History, null) },
                                    label = { Text("History") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = AccentRed,
                                        selectedTextColor = AccentRed,
                                        indicatorColor = AccentRed.copy(alpha = 0.15f),
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    )
                                )
                                NavigationBarItem(
                                    selected = tab == AppTab.SUMMARY,
                                    onClick = { tab = AppTab.SUMMARY },
                                    icon = { Icon(Icons.Default.BarChart, null) },
                                    label = { Text("Summary") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = AccentRed,
                                        selectedTextColor = AccentRed,
                                        indicatorColor = AccentRed.copy(alpha = 0.15f),
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
