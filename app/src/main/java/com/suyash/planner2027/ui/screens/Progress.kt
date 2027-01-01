package com.suyash.planner2027.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.item
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.suyash.planner2027.ui.*

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun ProgressScreen(vm: AppViewModel) {
    val stats by vm.stats.collectAsStateWithLifecycle()
    val logs by vm.logs.collectAsStateWithLifecycle()

    // last 7 days daily-completion % as bars
    val last7 = stats.heatmap.takeLast(7)
    val bars = last7.map { it.second * 100f }
    val barLabels = last7.map { prettyDate(it.first).takeLast(2).trim() }

    val daysTracked = logs.map { it.epochDay }.distinct().size

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item { ScreenHeader("Progress", "How the year is shaping up") }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile("Level", "${stats.level}", Modifier.weight(1f))
                StatTile("Total XP", "${stats.xp}", Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile("Day streak", "${stats.streak}", Modifier.weight(1f))
                StatTile("Days tracked", "$daysTracked", Modifier.weight(1f))
            }
        }

        item {
            AppCard {
                SectionTitle("Last 7 days")
                Spacer(Modifier.height(12.dp))
                MiniBars(bars, barLabels, height = 110)
            }
        }

        item {
            AppCard {
                SectionTitle("Last 5 weeks")
                Spacer(Modifier.height(6.dp))
                Text("Daily-habit completion", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                Heatmap(stats.heatmap)
            }
        }

        item {
            AppCard {
                SectionTitle("Goals")
                Spacer(Modifier.height(10.dp))
                LinearMeter(if (stats.goalsTotal == 0) 0f else stats.goalsDone.toFloat() / stats.goalsTotal, 10)
                Spacer(Modifier.height(8.dp))
                Text("${stats.goalsDone} of ${stats.goalsTotal} complete",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium)
            }
        }

        if (stats.badges.isNotEmpty()) {
            item {
                AppCard {
                    SectionTitle("Achievements")
                    Spacer(Modifier.height(10.dp))
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) { stats.badges.forEach { Chip(it) } }
                }
            }
        }
    }
}
