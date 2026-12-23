package com.tennistracker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tennistracker.data.Player
import com.tennistracker.data.ShotType
import com.tennistracker.viewmodel.MatchViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(viewModel: MatchViewModel, onBack: () -> Unit) {
    val matches = viewModel.completedMatches

    // Aggregations
    val wins = matches.count { it.matchWinner() == Player.YOU }
    val losses = matches.size - wins

    val shotStats = ShotType.entries.associateWith { shot ->
        var yourWins = 0
        var oppWins = 0
        matches.forEach { m ->
            m.history.filter { it.shotType == shot }.forEach { ev ->
                if (ev.winner == Player.YOU) yourWins++ else oppWins++
            }
        }
        shot to (yourWins to oppWins)
    }

    val totalYouWinners = shotStats.values.sumOf { it.first }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Statistics", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (matches.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Complete a match to see stats.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                return@Column
            }

            // Win/Loss donut
            ChartCard("Match Record") {
                val slices = listOf(
                    ChartSlice("Wins", wins, TennisGreen),
                    ChartSlice("Losses", losses, AccentRed)
                )
                DonutChart(
                    data = slices,
                    modifier = Modifier.size(200.dp).align(Alignment.CenterHorizontally),
                    centerText = "${if (matches.isNotEmpty()) (wins * 100 / matches.size) else 0}%",
                    centerSubtext = "win rate"
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    LegendDot("Wins", wins.toString(), TennisGreen)
                    LegendDot("Losses", losses.toString(), AccentRed)
                }
            }

            // Shot distribution donut
            ChartCard("Your Winners by Shot") {
                val total = totalYouWinners.coerceAtLeast(1)
                val slices = ShotType.entries.mapIndexed { i, shot ->
                    val (you, _) = shotStats[shot] ?: (0 to 0)
                    ChartSlice(shot.displayName, you, shotColor(i))
                }.filter { it.value > 0 }

                if (slices.isEmpty()) {
                    Text(
                        "No shot data yet.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                } else {
                    DonutChart(
                        data = slices,
                        modifier = Modifier.size(200.dp).align(Alignment.CenterHorizontally),
                        centerText = "$totalYouWinners",
                        centerSubtext = "winners"
                    )
                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ShotType.entries.forEachIndexed { i, shot ->
                            val (you, _) = shotStats[shot] ?: (0 to 0)
                            if (you > 0) {
                                LegendDot(
                                    shot.displayName,
                                    "$you (${you * 100 / total}%)",
                                    shotColor(i),
                                    fullWidth = true
                                )
                            }
                        }
                    }
                }
            }

            // You vs Opp by shot
            ChartCard("Points Won by Shot — You vs Opponent") {
                PairedBarChart(
                    entries = ShotType.entries.map { shot ->
                        val (you, opp) = shotStats[shot] ?: (0 to 0)
                        BarEntry(shot.displayName, you, opp)
                    }
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ChartCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        content()
    }
}

@Composable
private fun LegendDot(label: String, value: String, color: Color, fullWidth: Boolean = false) {
    Row(
        modifier = if (fullWidth) Modifier.fillMaxWidth() else Modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (fullWidth) Arrangement.SpaceBetween else Arrangement.spacedBy(6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(50)).background(color))
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
        Text(value, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun shotColor(index: Int): Color = when (index % 6) {
    0 -> TennisGreen
    1 -> SkyBlue
    2 -> ClayOrange
    3 -> Color(0xFFA855F7)
    4 -> Color(0xFFF43F5E)
    else -> Color(0xFFFACC15)
}