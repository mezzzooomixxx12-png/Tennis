package com.tennistracker.data

import java.util.UUID

enum class Skill(val label: String, val short: String) {
    FOREHAND("Forehand", "SHOT FREQUENCY"),
    BACKHAND("Backhand", "SCORING"),
    SERVE("Serve", "PLAYMAKING"),
    SLICE("Slice", "PLACEMENT"),
    RETURN("Return", "SECURITY"),
    TACTIC("Tactic", "WINNING")
}

data class MatchRecord(
    val id: String = UUID.randomUUID().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val opponent: String,
    val set1You: Int,
    val set1Opp: Int,
    val set2You: Int,
    val set2Opp: Int,
    val mtbYou: Int?,      // Match Tiebreak points, if 1-1 in sets
    val mtbOpp: Int?,
    val ratings: Map<Skill, Int>, // 1..10
    val note: String = ""
) {
    val setsWonYou: Int get() = listOf(set1You > set1Opp, set2You > set2Opp).count { it }
    val setsWonOpp: Int get() = listOf(set1Opp > set1You, set2Opp > set2You).count { it }
    val isSplitSets: Boolean get() = setsWonYou == 1 && setsWonOpp == 1

    val wonMatch: Boolean
        get() = if (isSplitSets) {
            (mtbYou ?: 0) > (mtbOpp ?: 0)
        } else {
            setsWonYou > setsWonOpp
        }

    val scoreSummary: String
        get() {
            val sb = StringBuilder()
            sb.append("$set1You-$set1Opp  $set2You-$set2Opp")
            if (isSplitSets && mtbYou != null && mtbOpp != null) {
                sb.append("  [$mtbYou-$mtbOpp]")
            }
            return sb.toString()
        }

    val overallRating: Double
        get() = ratings.values.average().let { if (it.isNaN()) 0.0 else it }

    val archetype: String
        get() {
            if (ratings.isEmpty()) return "TENNIS PLAYER"
            val avg = ratings.values.average()
            val min = ratings.values.minOrNull() ?: 0
            val max = ratings.values.maxOrNull() ?: 0
            if (avg >= 7.5 && (max - min) <= 2) return "ALL-COURT ACE"
            val top = ratings.maxByOrNull { it.value }?.key
            return when (top) {
                Skill.FOREHAND -> "FORCEFUL BASELINER"
                Skill.BACKHAND -> "BACKHAND SNIPER"
                Skill.SERVE -> "BIG SERVER"
                Skill.SLICE -> "CRAFTY SLICER"
                Skill.RETURN -> "RETURN SPECIALIST"
                Skill.TACTIC -> "MASTER TACTICIAN"
                null -> "TENNIS PLAYER"
            }
        }

    companion object {
        fun validateSet(you: Int, opp: Int): String? {
            val hi = maxOf(you, opp)
            val lo = minOf(you, opp)
            val valid = (hi == 6 && lo <= 4) || (hi == 7 && lo == 5) || (hi == 7 && lo == 6)
            return if (valid) null else "Set must be 6-0..4, 7-5, or 7-6"
        }

        fun validateMatchTiebreak(you: Int, opp: Int): String? {
            val hi = maxOf(you, opp)
            val diff = kotlin.math.abs(you - opp)
            return if (hi >= 10 && diff >= 2) null else "Match TB must reach 10+ with 2-point lead"
        }
    }
}
