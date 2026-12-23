package com.tennistracker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tennistracker.data.MatchState
import com.tennistracker.data.Player
import com.tennistracker.viewmodel.MatchViewModel

@Composable
fun HomeScreen(
    viewModel: MatchViewModel,
    onStartMatch: () -> Unit,
    onOpenStats: () -> Unit
) {
    var showNewMatchDialog by remember { mutableStateOf(false) }
    var opponentName by remember { mutableStateOf("") }

    val matches = viewModel.completedMatches
    val wins = matches.count { it.matchWinner() == Player.YOU }
    val losses = matches.count { it.matchWinner() == Player.OPPONENT }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(DeepBg, Color(0xFF0F1720)))
                )
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Column {
                Text(
                    "TENNIS TRACKER",
                    style = MaterialTheme.typography.labelLarge,
                    color = TennisGreen,
                    letterSpacing = androidx.compose.ui.unit.TextUnit.Unspecified
                )
                Text(
                    "Your matches, analyzed.",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // Session summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatPill("Matches", matches.size.toString(), TennisGreen, Modifier.weight(1f))
                StatPill("Wins", wins.toString(), SkyBlue, Modifier.weight(1f))
                StatPill("Losses", losses.toString(), ClayOrange, Modifier.weight(1f))
            }

            // Actions
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { showNewMatchDialog = true },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("+ New Match", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onOpenStats,
                    modifier = Modifier.height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Stats")
                }
            }

            // Recent matches
            Text(
                "Recent Matches",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 8.dp)
            )

            if (matches.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No matches yet.\nStart one above 👆",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(matches.reversed()) { match ->
                        MatchRow(match)
                    }
                }
            }
        }
    }

    if (showNewMatchDialog) {
        AlertDialog(
            onDismissRequest = { showNewMatchDialog = false },
            title = { Text("New Match") },
            text = {
                OutlinedTextField(
                    value = opponentName,
                    onValueChange = { opponentName = it },
                    label = { Text("Opponent name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.startMatch(opponentName)
                    opponentName = ""
                    showNewMatchDialog = false
                    onStartMatch()
                }) { Text("Start") }
            },
            dismissButton = {
                TextButton(onClick = { showNewMatchDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun StatPill(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(CardBg)
            .padding(vertical = 14.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun MatchRow(match: MatchState) {
    val won = match.matchWinner() == Player.YOU
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardBg)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(match.opponentName, fontWeight = FontWeight.SemiBold)
            Text(
                match.summary(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (won) TennisGreen.copy(alpha = 0.2f) else AccentRed.copy(alpha = 0.2f))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                if (won) "WIN" else "LOSS",
                color = if (won) TennisGreen else AccentRed,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}