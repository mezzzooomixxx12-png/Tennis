package com.tennistracker.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tennistracker.data.MatchRecord
import com.tennistracker.data.Skill
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AppTab(val title: String) {
    LOG("Log Match"),
    HISTORY("History"),
    SUMMARY("Summary")
}

// ============================================================
// MAIN LOG SCREEN (After-Match Feel + Score Input)
// ============================================================

@Composable
fun LogMatchScreen(
    onSave: (MatchRecord) -> Unit
) {
    var opponent by remember { mutableStateOf("") }
    var set1You by remember { mutableStateOf(6) }
    var set1Opp by remember { mutableStateOf(4) }
    var set2You by remember { mutableStateOf(3) }
    var set2Opp by remember { mutableStateOf(6) }
    var mtbYou by remember { mutableStateOf(10) }
    var mtbOpp by remember { mutableStateOf(8) }
    var note by remember { mutableStateOf("") }

    val ratings = remember {
        mutableStateMapOf<Skill, Int>().apply {
            Skill.entries.forEach { put(it, 6) }
        }
    }

    val s1WonYou = set1You > set1Opp
    val s2WonYou = set2You > set2Opp
    val splitSets = s1WonYou != s2WonYou

    val error = remember(set1You, set1Opp, set2You, set2Opp, splitSets, mtbYou, mtbOpp) {
        MatchRecord.validateSet(set1You, set1Opp)
            ?: MatchRecord.validateSet(set2You, set2Opp)
            ?: if (splitSets) MatchRecord.validateMatchTiebreak(mtbYou, mtbOpp) else null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "LOG MATCH",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            color = TextPrimary
        )

        // Opponent
        OutlinedTextField(
            value = opponent,
            onValueChange = { opponent = it },
            label = { Text("Opponent name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        // Score input card
        SectionCard("SCORE (BO2 + MATCH TIEBREAK)") {
            ScoreSetRow("Set 1", set1You, set1Opp, { set1You = it }, { set1Opp = it })
            Spacer(Modifier.height(8.dp))
            ScoreSetRow("Set 2", set2You, set2Opp, { set2You = it }, { set2Opp = it })

            AnimatedContent(
                targetState = splitSets,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "mtb"
            ) { isSplit ->
                if (isSplit) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "1–1 in sets → Match Tiebreak to 10",
                        color = AccentCoral,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    ScoreSetRow("Match TB", mtbYou, mtbOpp, { mtbYou = it }, { mtbOpp = it }, max = 20)
                }
            }

            if (error != null) {
                Spacer(Modifier.height(8.dp))
                Text("⚠ $error", color = AccentRed, style = MaterialTheme.typography.labelMedium)
            }
        }

        // Live radar preview
        SectionCard("FEEL RADAR PREVIEW") {
            PlaystyleRadarChart(
                labels = Skill.entries.map { it.short },
                primaryValues = Skill.entries.map { ratings[it]!!.toFloat() },
                primaryLabelValues = Skill.entries.map { ratings[it]!!.toString() },
                modifier = Modifier.fillMaxWidth().height(260.dp)
            )
        }

        // Skill sliders 1-10
        SectionCard("HOW DID IT FEEL? (1–10)") {
            Skill.entries.forEach { skill ->
                val value = ratings[skill] ?: 6
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(skill.label, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        Text("$value / 10", fontWeight = FontWeight.Bold, color = AccentRed)
                    }
                    Slider(
                        value = value.toFloat(),
                        onValueChange = { ratings[skill] = it.toInt().coerceIn(1, 10) },
                        valueRange = 1f..10f,
                        steps = 8,
                        colors = SliderDefaults.colors(
                            thumbColor = AccentRed,
                            activeTrackColor = AccentRed,
                            inactiveTrackColor = BgPanel2
                        )
                    )
                }
            }
        }

        // Optional note
        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Quick feeling note (optional)") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        // Submit button
        Button(
            onClick = {
                val record = MatchRecord(
                    opponent = opponent.ifBlank { "Opponent" },
                    set1You = set1You,
                    set1Opp = set1Opp,
                    set2You = set2You,
                    set2Opp = set2Opp,
                    mtbYou = if (splitSets) mtbYou else null,
                    mtbOpp = if (splitSets) mtbOpp else null,
                    ratings = ratings.toMap(),
                    note = note.trim()
                )
                onSave(record)
            },
            enabled = error == null,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentRed)
        ) {
            Text("SUBMIT & VIEW SUMMARY", fontWeight = FontWeight.Black, fontSize = 16.sp)
        }

        Spacer(Modifier.height(80.dp))
    }
}

@Composable
private fun ScoreSetRow(
    label: String,
    you: Int,
    opp: Int,
    onYou: (Int) -> Unit,
    onOpp: (Int) -> Unit,
    max: Int = 7
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontWeight = FontWeight.SemiBold, color = TextMuted, modifier = Modifier.width(80.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumberStepper(you, 0, max) { onYou(it) }
            Text("-", color = TextMuted, fontWeight = FontWeight.Bold)
            NumberStepper(opp, 0, max) { onOpp(it) }
        }
    }
}

@Composable
private fun NumberStepper(value: Int, min: Int, max: Int, onChange: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(BgPanel2)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = { if (value > min) onChange(value - 1) },
            modifier = Modifier.size(32.dp)
        ) { Icon(Icons.Default.Remove, null, tint = TextPrimary) }
        Text(
            "$value",
            modifier = Modifier.width(28.dp),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            fontSize = 18.sp
        )
        IconButton(
            onClick = { if (value < max) onChange(value + 1) },
            modifier = Modifier.size(32.dp)
        ) { Icon(Icons.Default.Add, null, tint = TextPrimary) }
    }
}

// ============================================================
// MATCH SUMMARY SCREEN (Post-submit + from History tap)
// ============================================================

@Composable
fun MatchSummaryScreen(
    match: MatchRecord,
    historyAvg: Map<Skill, Double>,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = TextPrimary)
            }
            Column {
                Text(
                    "PLAYSTYLE",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted,
                    letterSpacing = 1.sp
                )
                Text(
                    match.archetype,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    color = AccentCoral
                )
            }
        }

        // Match result banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BgPanel)
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(match.opponent, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 18.sp)
                Text(match.scoreSummary, color = TextMuted, fontWeight = FontWeight.Medium)
                Text(
                    SimpleDateFormat("dd MMM yyyy · HH:mm", Locale.getDefault()).format(Date(match.timestamp)),
                    color = TextMuted,
                    style = MaterialTheme.typography.labelSmall
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    if (match.wonMatch) "WIN" else "LOSS",
                    fontWeight = FontWeight.Black,
                    color = if (match.wonMatch) AccentGreen else AccentRed,
                    fontSize = 20.sp
                )
                Text(
                    String.format(Locale.US, "%.1f / 10", match.overallRating),
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Radar chart: This Match (Red) vs All-time Avg (Teal)
        SectionCard("MATCH FEEL vs ALL-TIME AVG") {
            val labels = Skill.entries.map { it.short }
            val primary = Skill.entries.map { (match.ratings[it] ?: 5).toFloat() }
            val primaryDisplay = Skill.entries.map { (match.ratings[it] ?: 5).toString() }
            val secondary = Skill.entries.map { (historyAvg[it] ?: 0.0).toFloat() }

            PlaystyleRadarChart(
                labels = labels,
                primaryValues = primary,
                primaryLabelValues = primaryDisplay,
                secondaryValues = secondary,
                modifier = Modifier.fillMaxWidth().height(300.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendChip("This Match", AccentRed)
                Spacer(Modifier.width(16.dp))
                LegendChip("All-Time Avg", AccentTeal)
            }
        }

        // Skill breakdown vs history
        SectionCard("SKILL BREAKDOWN") {
            Skill.entries.forEach { skill ->
                val cur = (match.ratings[skill] ?: 5).toDouble()
                val avg = historyAvg[skill] ?: cur
                val delta = cur - avg
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(skill.label, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("${cur.toInt()}/10", fontWeight = FontWeight.Bold, color = TextPrimary)
                            val deltaStr = String.format(Locale.US, "%+.1f", delta)
                            Text(
                                deltaStr,
                                color = if (delta >= 0) AccentGreen else AccentRed,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(BgPanel2)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(cur.toFloat() / 10f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(AccentTeal, AccentRed)
                                    )
                                )
                        )
                    }
                }
            }
        }

        if (match.note.isNotBlank()) {
            SectionCard("FEELING NOTE") {
                Text(match.note, color = TextPrimary)
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

// ============================================================
// HISTORY TAB
// ============================================================

@Composable
fun HistoryScreen(
    matches: List<MatchRecord>,
    onSelectMatch: (MatchRecord) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "HISTORY",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            color = TextPrimary
        )

        if (matches.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No matches yet.\nLog your first match in the 'Log' tab.",
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(matches.reversed()) { match ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(BgPanel)
                            .clickable { onSelectMatch(match) }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(match.opponent, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 16.sp)
                            Text(match.scoreSummary, color = TextMuted, style = MaterialTheme.typography.bodySmall)
                            Text(
                                match.archetype,
                                color = AccentTeal,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                if (match.wonMatch) "WIN" else "LOSS",
                                color = if (match.wonMatch) AccentGreen else AccentRed,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                String.format(Locale.US, "%.1f/10", match.overallRating),
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}

// ============================================================
// ALL-TIME SUMMARY TAB (All-time radar graph, non-clickable)
// ============================================================

@Composable
fun AllTimeSummaryScreen(matches: List<MatchRecord>) {
    val allAvg = remember(matches) {
        Skill.entries.associateWith { skill ->
            if (matches.isEmpty()) 0.0
            else matches.map { it.ratings[skill] ?: 5 }.average()
        }
    }
    val recentAvg = remember(matches) {
        val recent = matches.takeLast(5)
        Skill.entries.associateWith { skill ->
            if (recent.isEmpty()) 0.0
            else recent.map { it.ratings[skill] ?: 5 }.average()
        }
    }
    val wins = matches.count { it.wonMatch }
    val losses = matches.size - wins
    val avgOverall = if (matches.isEmpty()) 0.0 else matches.map { it.overallRating }.average()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "ALL-TIME SUMMARY",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            color = TextPrimary
        )

        if (matches.isEmpty()) {
            Text("Complete matches to populate your all-time feel profile.", color = TextMuted)
            return@Column
        }

        // Top stats row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MiniStat("Matches", "${matches.size}", TextPrimary, Modifier.weight(1f))
            MiniStat("Win Rate", "${wins * 100 / matches.size}%", AccentGreen, Modifier.weight(1f))
            MiniStat("Avg Feel", String.format(Locale.US, "%.1f", avgOverall), AccentRed, Modifier.weight(1f))
        }

        // All-time radar
        SectionCard("ALL-TIME MATCH-FEEL GRAPH") {
            PlaystyleRadarChart(
                labels = Skill.entries.map { it.short },
                primaryValues = Skill.entries.map { allAvg[it]?.toFloat() ?: 0f },
                primaryLabelValues = Skill.entries.map { String.format(Locale.US, "%.1f", allAvg[it] ?: 0.0) },
                secondaryValues = Skill.entries.map { recentAvg[it]?.toFloat() ?: 0f },
                modifier = Modifier.fillMaxWidth().height(300.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendChip("All-Time Avg", AccentRed)
                Spacer(Modifier.width(16.dp))
                LegendChip("Last 5 Matches", AccentTeal)
            }
        }

        // Win / loss donut
        SectionCard("MATCH RECORD") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$wins", fontWeight = FontWeight.Black, fontSize = 28.sp, color = AccentGreen)
                    Text("Wins", color = TextMuted)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$losses", fontWeight = FontWeight.Black, fontSize = 28.sp, color = AccentRed)
                    Text("Losses", color = TextMuted)
                }
            }
        }

        // Averages by skill
        SectionCard("ALL-TIME SKILL AVERAGES") {
            Skill.entries.forEach { skill ->
                val v = allAvg[skill] ?: 0.0
                Column(modifier = Modifier.padding(vertical = 5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(skill.label, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        Text(String.format(Locale.US, "%.1f / 10", v), color = AccentRed, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(BgPanel2)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((v / 10.0).toFloat())
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(AccentTeal)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(90.dp))
    }
}

// ============================================================
// SHARED SMALL COMPONENTS
// ============================================================

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(BgPanel)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            title,
            style = MaterialTheme.typography.labelMedium,
            color = AccentTeal,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        content()
    }
}

@Composable
private fun MiniStat(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(BgPanel)
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontWeight = FontWeight.Black, fontSize = 20.sp, color = color)
        Text(label, color = TextMuted, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun LegendChip(text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(50))
                .background(color)
        )
        Text(text, color = TextMuted, style = MaterialTheme.typography.labelSmall)
    }
}
