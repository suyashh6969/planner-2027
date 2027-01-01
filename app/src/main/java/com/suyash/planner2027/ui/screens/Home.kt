package com.suyash.planner2027.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.item
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.suyash.planner2027.ui.*
import java.time.LocalTime

private fun greeting(): String {
    val h = LocalTime.now().hour
    return when {
        h < 12 -> "Good morning"
        h < 17 -> "Good afternoon"
        else -> "Good evening"
    }
}

@Composable
fun DashboardScreen(vm: AppViewModel, nav: NavController) {
    val stats by vm.stats.collectAsStateWithLifecycle()
    val dailyPct = if (stats.dailyTotal == 0) 0f else stats.dailyDone.toFloat() / stats.dailyTotal

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Column(Modifier.padding(top = 20.dp)) {
                Text("${greeting()}, $USER_NAME", style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground)
                Text(todayPretty(), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            AppCard {
                Text("\u201C${vm.quoteOfDay()}\u201D",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium)
            }
        }
        item {
            AppCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProgressRing(
                        progress = dailyPct,
                        centerTop = "${(dailyPct * 100).toInt()}%",
                        centerBottom = "today"
                    )
                    Spacer(Modifier.width(18.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Daily habits", style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface)
                        Text("${stats.dailyDone} of ${stats.dailyTotal} done",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(12.dp))
                        Text("Level ${stats.level}  \u00B7  ${stats.xp} XP",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(6.dp))
                        LinearMeter(stats.xpIntoLevel / 100f)
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile("Day streak", "${stats.streak}", Modifier.weight(1f))
                StatTile("Goals done", "${stats.goalsDone}/${stats.goalsTotal}", Modifier.weight(1f))
            }
        }
        if (stats.weekly.isNotEmpty()) {
            item {
                AppCard {
                    SectionTitle("This week")
                    Spacer(Modifier.height(10.dp))
                    stats.weekly.forEach { wp ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(wp.habit.title, Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyMedium)
                            Text("${wp.count}/${wp.habit.weeklyTarget}",
                                fontWeight = FontWeight.SemiBold,
                                color = if (wp.count >= wp.habit.weeklyTarget)
                                    MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        if (stats.badges.isNotEmpty()) {
            item {
                AppCard {
                    SectionTitle("Achievements")
                    Spacer(Modifier.height(10.dp))
                    FlowRowChips(stats.badges)
                }
            }
        }
        item {
            AppCard {
                SectionTitle("Jump to")
                Spacer(Modifier.height(10.dp))
                val quick = listOf(
                    "Habits" to "habits", "Goals" to "goals",
                    "Academics" to "academics", "Fitness" to "fitness",
                    "Skills" to "skills", "Finance" to "finance", "Journal" to "journal"
                )
                FlowRowButtons(quick) { nav.navigate(it) }
            }
        }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun FlowRowChips(items: List<String>) {
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) { items.forEach { Chip(it) } }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun FlowRowButtons(items: List<Pair<String, String>>, onClick: (String) -> Unit) {
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { (label, route) ->
            FilledTonalButton(onClick = { onClick(route) }) { Text(label) }
        }
    }
}
