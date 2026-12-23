package com.tennistracker.data

import java.util.UUID

enum class Player { YOU, OPPONENT }

enum class MatchPhase {
    SET_PLAY,
    SET_TIEBREAK,
    MATCH_TIEBREAK,
    FINISHED
}

enum class ShotType(val displayName: String) {
    FOREHAND("Forehand"),
    BACKHAND("Backhand"),
    SLICE("Slice"),
    SERVE("Serve"),
    RETURN("Return"),
    TACTIC("Tactic")
}

data class SetScore(
    val yourGames: Int,
    val opponentGames: Int,
    val isMatchTiebreak: Boolean = false
)

data class PointEvent(
    val winner: Player,
    val shotType: ShotType,
    val phase: MatchPhase
)

data class MatchState(
    val id: String = UUID.randomUUID().toString(),
    val opponentName: String = "Opponent",
    val startedAt: Long = System.currentTimeMillis(),
    val sets: List<SetScore> = emptyList(),
    val currentSet: SetScore = SetScore(0, 0),
    val currentPhase: MatchPhase = MatchPhase.SET_PLAY,
    val yourPoints: Int = 0,
    val opponentPoints: Int = 0,
    val yourTiebreakPoints: Int = 0,
    val opponentTiebreakPoints: Int = 0,
    val yourMatchTiebreakPoints: Int = 0,
    val opponentMatchTiebreakPoints: Int = 0,
    val server: Player = Player.YOU,
    val history: List<PointEvent> = emptyList(),
    val undoStack: List<MatchState> = emptyList()
) {
    fun displayPoints(): Pair<String, String> = when (currentPhase) {
        MatchPhase.SET_PLAY -> Pair(
            pointLabel(yourPoints, opponentPoints),
            pointLabel(opponentPoints, yourPoints)
        )
        MatchPhase.SET_TIEBREAK -> Pair(
            yourTiebreakPoints.toString(),
            opponentTiebreakPoints.toString()
        )
        MatchPhase.MATCH_TIEBREAK -> Pair(
            yourMatchTiebreakPoints.toString(),
            opponentMatchTiebreakPoints.toString()
        )
        MatchPhase.FINISHED -> Pair("–", "–")
    }

    private fun pointLabel(pts: Int, oppPts: Int): String = when {
        pts >= 3 && oppPts >= 3 -> when {
            pts == oppPts -> "40"
            pts > oppPts -> "AD"
            else -> "40"
        }
        else -> when (pts) {
            0 -> "0"
            1 -> "15"
            2 -> "30"
            3 -> "40"
            else -> "40"
        }
    }

    fun isDeuce(): Boolean =
        currentPhase == MatchPhase.SET_PLAY &&
        yourPoints >= 3 && opponentPoints >= 3 &&
        yourPoints == opponentPoints

    fun matchWinner(): Player? {
        if (currentPhase != MatchPhase.FINISHED) return null
        val last = sets.lastOrNull() ?: return null
        if (last.isMatchTiebreak) {
            return if (last.yourGames > last.opponentGames) Player.YOU else Player.OPPONENT
        }
        val y = sets.count { it.yourGames > it.opponentGames }
        val o = sets.count { it.opponentGames > it.yourGames }
        return if (y > o) Player.YOU else Player.OPPONENT
    }

    fun summary(): String = sets.joinToString(" ") { s ->
        if (s.isMatchTiebreak) "[${s.yourGames}-${s.opponentGames}]"
        else "${s.yourGames}-${s.opponentGames}"
    }

    fun currentPhaseLabel(): String = when (currentPhase) {
        MatchPhase.SET_PLAY -> "Set ${sets.size + 1}"
        MatchPhase.SET_TIEBREAK -> "Tiebreak (to 7)"
        MatchPhase.MATCH_TIEBREAK -> "Match Tiebreak (to 10)"
        MatchPhase.FINISHED -> "Match Complete"
    }
}