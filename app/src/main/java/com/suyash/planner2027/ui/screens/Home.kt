package com.suyash.planner2027.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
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
    val pctInt = (dailyPct * 100).toInt()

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

        // The one bright moment: today's progress ring in gold, everything around it quiet.
        item {
            AppCard {
                SectionTitle("Today")
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProgressRing(
                        progress = dailyPct, size = 140, stroke = 14,
                        centerTop = "${animatedInt(pctInt)}%", centerBottom = "done"
                    )
                    Spacer(Modifier.width(20.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${animatedInt(stats.dailyDone)} of ${stats.dailyTotal} habits",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface)
                        Spacer(Modifier.height(4.dp))
                        Text(vm.quoteOfDay(), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(16.dp))
                        Text("Level ${stats.level}", style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.tertiary)
                        Text("${stats.xp} XP", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        LinearMeter(stats.xpIntoLevel / 100f)
                    }
                }
                AnimatedVisibility(
                    visible = stats.dailyTotal > 0 && stats.dailyDone == stats.dailyTotal
                ) {
                    Row(Modifier.padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CheckCircle, contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("All habits done today",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                StatTile("Day streak", "${animatedInt(stats.streak)}", Modifier.weight(1f))
                StatTile("Goals", "${stats.goalsDone}/${stats.goalsTotal}", Modifier.weight(1f))
            }
        }

        if (stats.weekly.isNotEmpty()) {
            item {
                AppCard {
                    SectionTitle("This week")
                    Spacer(Modifier.height(12.dp))
                    stats.weekly.forEachIndexed { i, wp ->
                        if (i > 0) Spacer(Modifier.height(10.dp))
                        val hit = wp.count >= wp.habit.weeklyTarget
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(wp.habit.title, Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyMedium)
                            Text("${wp.count}/${wp.habit.weeklyTarget}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                color = if (hit) MaterialTheme.colorScheme.tertiary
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
                    Spacer(Modifier.height(12.dp))
                    FlowRowChips(stats.badges)
                }
            }
        }

        item {
            AppCard {
                SectionTitle("Jump to")
                Spacer(Modifier.height(12.dp))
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
