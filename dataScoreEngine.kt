package com.tennistracker.data

object ScoreEngine {

    fun score(state: MatchState, winner: Player, shotType: ShotType): MatchState {
        if (state.currentPhase == MatchPhase.FINISHED) return state
        val snapshot = state.copy(undoStack = emptyList())
        return when (state.currentPhase) {
            MatchPhase.SET_PLAY -> scoreRegular(state, winner, shotType, snapshot)
            MatchPhase.SET_TIEBREAK -> scoreSetTiebreak(state, winner, shotType, snapshot)
            MatchPhase.MATCH_TIEBREAK -> scoreMatchTiebreak(state, winner, shotType, snapshot)
            MatchPhase.FINISHED -> state
        }
    }

    fun undo(state: MatchState): MatchState {
        if (state.undoStack.isEmpty()) return state
        val previous = state.undoStack.last()
        return previous.copy(undoStack = state.undoStack.dropLast(1))
    }

    private fun scoreRegular(
        state: MatchState,
        winner: Player,
        shotType: ShotType,
        snapshot: MatchState
    ): MatchState {
        val your = state.yourPoints + if (winner == Player.YOU) 1 else 0
        val opp = state.opponentPoints + if (winner == Player.OPPONENT) 1 else 0

        val gameWonByYou = your >= 4 && your - opp >= 2
        val gameWonByOpp = opp >= 4 && opp - your >= 2

        val newHistory = state.history + PointEvent(winner, shotType, state.currentPhase)
        val newUndo = state.undoStack + snapshot

        if (!gameWonByYou && !gameWonByOpp) {
            return state.copy(
                yourPoints = your,
                opponentPoints = opp,
                history = newHistory,
                undoStack = newUndo
            )
        }

        val newSet = if (gameWonByYou) {
            SetScore(state.currentSet.yourGames + 1, state.currentSet.opponentGames)
        } else {
            SetScore(state.currentSet.yourGames, state.currentSet.opponentGames + 1)
        }

        val newServer = if (state.server == Player.YOU) Player.OPPONENT else Player.YOU

        // 6-6 → set tiebreak
        if (newSet.yourGames == 6 && newSet.opponentGames == 6) {
            return state.copy(
                currentSet = newSet,
                yourPoints = 0,
                opponentPoints = 0,
                currentPhase = MatchPhase.SET_TIEBREAK,
                yourTiebreakPoints = 0,
                opponentTiebreakPoints = 0,
                server = newServer,
                history = newHistory,
                undoStack = newUndo
            )
        }

        val youWonSet = newSet.yourGames >= 6 && newSet.yourGames - newSet.opponentGames >= 2
        val oppWonSet = newSet.opponentGames >= 6 && newSet.opponentGames - newSet.yourGames >= 2

        if (youWonSet || oppWonSet) {
            return handleSetWon(state, newSet, newServer, newHistory, newUndo)
        }

        return state.copy(
            currentSet = newSet,
            yourPoints = 0,
            opponentPoints = 0,
            server = newServer,
            history = newHistory,
            undoStack = newUndo
        )
    }

    private fun handleSetWon(
        state: MatchState,
        newSet: SetScore,
        newServer: Player,
        newHistory: List<PointEvent>,
        newUndo: List<MatchState>
    ): MatchState {
        val newSets = state.sets + newSet
        val yourSetsWon = newSets.count { it.yourGames > it.opponentGames }
        val oppSetsWon = newSets.count { it.opponentGames > it.yourGames }

        // Match won (2 sets)
        if (yourSetsWon >= 2 || oppSetsWon >= 2) {
            return state.copy(
                sets = newSets,
                currentSet = SetScore(0, 0),
                yourPoints = 0,
                opponentPoints = 0,
                currentPhase = MatchPhase.FINISHED,
                history = newHistory,
                undoStack = newUndo
            )
        }

        // 1-1 → match tiebreak to 10
        if (yourSetsWon == 1 && oppSetsWon == 1) {
            return state.copy(
                sets = newSets,
                currentSet = SetScore(0, 0),
                yourPoints = 0,
                opponentPoints = 0,
                currentPhase = MatchPhase.MATCH_TIEBREAK,
                yourMatchTiebreakPoints = 0,
                opponentMatchTiebreakPoints = 0,
                server = newServer,
                history = newHistory,
                undoStack = newUndo
            )
        }

        // Next set
        return state.copy(
            sets = newSets,
            currentSet = SetScore(0, 0),
            yourPoints = 0,
            opponentPoints = 0,
            server = newServer,
            history = newHistory,
            undoStack = newUndo
        )
    }

    private fun scoreSetTiebreak(
        state: MatchState,
        winner: Player,
        shotType: ShotType,
        snapshot: MatchState
    ): MatchState {
        val your = state.yourTiebreakPoints + if (winner == Player.YOU) 1 else 0
        val opp = state.opponentTiebreakPoints + if (winner == Player.OPPONENT) 1 else 0

        val wonByYou = your >= 7 && your - opp >= 2
        val wonByOpp = opp >= 7 && opp - your >= 2

        val newHistory = state.history + PointEvent(winner, shotType, state.currentPhase)
        val newUndo = state.undoStack + snapshot

        if (!wonByYou && !wonByOpp) {
            return state.copy(
                yourTiebreakPoints = your,
                opponentTiebreakPoints = opp,
                history = newHistory,
                undoStack = newUndo
            )
        }

        // Set tiebreak won → 7-6 / 6-7
        val newSet = if (wonByYou) {
            SetScore(state.currentSet.yourGames + 1, state.currentSet.opponentGames)
        } else {
            SetScore(state.currentSet.yourGames, state.currentSet.opponentGames + 1)
        }

        val newServer = if (state.server == Player.YOU) Player.OPPONENT else Player.YOU

        val intermediate = state.copy(
            yourTiebreakPoints = 0,
            opponentTiebreakPoints = 0
        )
        return handleSetWon(intermediate, newSet, newServer, newHistory, newUndo)
    }

    private fun scoreMatchTiebreak(
        state: MatchState,
        winner: Player,
        shotType: ShotType,
        snapshot: MatchState
    ): MatchState {
        val your = state.yourMatchTiebreakPoints + if (winner == Player.YOU) 1 else 0
        val opp = state.opponentMatchTiebreakPoints + if (winner == Player.OPPONENT) 1 else 0

        val wonByYou = your >= 10 && your - opp >= 2
        val wonByOpp = opp >= 10 && opp - your >= 2

        val newHistory = state.history + PointEvent(winner, shotType, state.currentPhase)
        val newUndo = state.undoStack + snapshot

        if (!wonByYou && !wonByOpp) {
            return state.copy(
                yourMatchTiebreakPoints = your,
                opponentMatchTiebreakPoints = opp,
                history = newHistory,
                undoStack = newUndo
            )
        }

        // Match tiebreak won → match finished. Record as deciding set.
        val finalSet = SetScore(your, opp, isMatchTiebreak = true)
        val newSets = state.sets + finalSet

        return state.copy(
            sets = newSets,
            currentSet = SetScore(0, 0),
            yourMatchTiebreakPoints = 0,
            opponentMatchTiebreakPoints = 0,
            currentPhase = MatchPhase.FINISHED,
            history = newHistory,
            undoStack = newUndo
        )
    }
}