package com.tennistracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tennistracker.ui.*
import com.tennistracker.viewmodel.MatchViewModel

sealed class Screen {
    object Home : Screen()
    object LiveScoring : Screen()
    object Stats : Screen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TennisTrackerTheme {
                val viewModel: MatchViewModel = viewModel()
                var screen by remember { mutableStateOf<Screen>(Screen.Home) }

                Surface(modifier = Modifier.fillMaxSize().background(DeepBg)) {
                    when (screen) {
                        Screen.Home -> HomeScreen(
                            viewModel = viewModel,
                            onStartMatch = { screen = Screen.LiveScoring },
                            onOpenStats = { screen = Screen.Stats }
                        )
                        Screen.LiveScoring -> LiveScoringScreen(
                            viewModel = viewModel,
                            onBack = { screen = Screen.Home }
                        )
                        Screen.Stats -> StatsScreen(
                            viewModel = viewModel,
                            onBack = { screen = Screen.Home }
                        )
                    }
                }
            }
        }
    }
}