package com.tennistracker.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.tennistracker.data.MatchPhase
import com.tennistracker.data.MatchState
import com.tennistracker.data.Player
import com.tennistracker.data.ScoreEngine
import com.tennistracker.data.ShotType

class MatchViewModel : ViewModel() {

    var currentMatch by mutableStateOf<MatchState?>(null)
        private set

    var completedMatches by mutableStateOf<List<MatchState>>(emptyList())
        private set

    fun startMatch(opponentName: String) {
        currentMatch = MatchState(opponentName = opponentName.ifBlank { "Opponent" })
    }

    fun scorePoint(winner: Player, shotType: ShotType) {
        currentMatch?.let {
            currentMatch = ScoreEngine.score(it, winner, shotType)
        }
    }

    fun undo() {
        currentMatch?.let {
            currentMatch = ScoreEngine.undo(it)
        }
    }

    fun saveMatch() {
        currentMatch?.let {
            if (it.currentPhase == MatchPhase.FINISHED) {
                completedMatches = completedMatches + it
                currentMatch = null
            }
        }
    }

    fun discardMatch() {
        currentMatch = null
    }
}