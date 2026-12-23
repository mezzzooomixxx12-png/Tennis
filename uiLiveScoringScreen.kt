package com.tennistracker.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tennistracker.data.MatchPhase
import com.tennistracker.data.MatchState
import com.tennistracker.data.Player
import com.tennistracker.data.ShotType
import com.tennistracker.viewmodel.MatchViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveScoringScreen(
    viewModel: MatchViewModel,
    onBack: () -> Unit
) {
    val match = viewModel.currentMatch
    if (match == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }

    var selectedShot by remember { mutableStateOf(ShotType.FOREHAND) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(match.opponentName, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = {
                        if (match.currentPhase == MatchPhase.FINISHED) viewModel.saveMatch()
                        else viewModel.discardMatch()
                        onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(DeepBg, Color(0xFF0F1720))))
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ScoreboardCard(match)

            Text(
                match.currentPhaseLabel(),
                style = MaterialTheme.typography.labelLarge,
                color = SkyBlue,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            PointsRow(match)

            if (match.currentPhase != MatchPhase.FINISHED) {
                ShotSelector(selectedShot) { selectedShot = it }
            }

            Spacer(Modifier.weight(1f))

            if (match.currentPhase == MatchPhase.FINISHED) {
                MatchFinishedActions(
                    match = match,
                    onSave = { viewModel.saveMatch(); onBack() },
                    onDiscard = { viewModel.discardMatch(); onBack() }
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ScoreButton("YOU", TennisGreen, Modifier.weight(1f)) {
                        viewModel.scorePoint(Player.YOU, selectedShot)
                    }
                    ScoreButton("OPP", ClayOrange, Modifier.weight(1f)) {
                        viewModel.scorePoint(Player.OPPONENT, selectedShot)
                    }
                }
                OutlinedButton(
                    onClick = { viewModel.undo() },
                    enabled = match.undoStack.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Undo, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Undo")
                }
            }
        }
    }
}

@Composable
private fun ScoreboardCard(match: MatchState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Sets", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                "${match.sets.count { it.yourGames > it.opponentGames }} – " +
                "${match.sets.count { it.opponentGames > it.yourGames }}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = TennisGreen
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            match.sets.forEach { set ->
                SetPill(set.yourGames, set.opponentGames, set.isMatchTiebreak, false)
            }
            // Current set (if in progress)
            if (match.currentPhase == MatchPhase.SET_PLAY || match.currentPhase == MatchPhase.SET_TIEBREAK) {
                SetPill(match.currentSet.yourGames, match.currentSet.opponentGames, false, true)
            }
            if (match.currentPhase == MatchPhase.MATCH_TIEBREAK) {
                SetPill(match.yourMatchTiebreakPoints, match.opponentMatchTiebreakPoints, true, true)
            }
        }
    }
}

@Composable
private fun SetPill(you: Int, opp: Int, isMTB: Boolean, current: Boolean) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (current) TennisGreen.copy(alpha = 0.15f) else CardBg2)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("$you-$opp", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
        if (isMTB) {
            Text("MTB", style = MaterialTheme.typography.labelSmall, color = ClayOrange)
        }
    }
}

@Composable
private fun PointsRow(match: MatchState) {
    val (youPts, oppPts) = match.displayPoints()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PointsCard("YOU", youPts, match.server == Player.YOU, TennisGreen, Modifier.weight(1f))
        PointsCard("OPP", oppPts, match.server == Player.OPPONENT, ClayOrange, Modifier.weight(1f))
    }
}

@Composable
private fun PointsCard(
    label: String,
    pts: String,
    serving: Boolean,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CardBg)
            .padding(vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (serving) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(TennisGreen)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        AnimatedContent(
            targetState = pts,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "points"
        ) { value ->
            Text(
                value,
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Black,
                color = color
            )
        }
    }
}

@Composable
private fun ShotSelector(selected: ShotType, onSelect: (ShotType) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Point won with:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ShotType.entries.forEach { shot ->
                FilterChip(
                    selected = shot == selected,
                    onClick = { onSelect(shot) },
                    label = { Text(shot.displayName) }
                )
            }
        }
    }
}

@Composable
private fun ScoreButton(label: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(84.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.Black)
    ) {
        Text("+1 $label", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun MatchFinishedActions(
    match: MatchState,
    onSave: () -> Unit,
    onDiscard: () -> Unit
) {
    val winner = match.matchWinner()
    val youWon = winner == Player.YOU

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (youWon) TennisGreen.copy(alpha = 0.15f) else AccentRed.copy(alpha = 0.15f))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            if (youWon) "🏆 YOU WIN" else "MATCH LOST",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = if (youWon) TennisGreen else AccentRed
        )
        Text(match.summary(), style = MaterialTheme.typography.bodyLarge)
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            onClick = onDiscard,
            modifier = Modifier.weight(1f).height(52.dp),
            shape = RoundedCornerShape(12.dp)
        ) { Text("Discard") }
        Button(
            onClick = onSave,
            modifier = Modifier.weight(1f).height(52.dp),
            shape = RoundedCornerShape(12.dp)
        ) { Text("Save Match") }
    }
}