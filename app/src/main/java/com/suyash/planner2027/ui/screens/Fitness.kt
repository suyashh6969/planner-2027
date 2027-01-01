package com.suyash.planner2027.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.item
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.suyash.planner2027.ui.*

@Composable
fun FitnessScreen(vm: AppViewModel) {
    val workouts by vm.workouts.collectAsStateWithLifecycle()
    val weights by vm.bodyWeights.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }
    var bw by remember { mutableStateOf("") }

    // personal records: max weight per exercise
    val prs = workouts.groupBy { it.exercise }
        .mapValues { e -> e.value.maxOf { it.weight } }
        .entries.sortedByDescending { it.value }

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(top = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScreenHeader("Fitness", "Log sessions and track progress")
                FilledTonalButton(onClick = { showAdd = true }) { Text("Log set") }
            }
        }

        item {
            AppCard {
                SectionTitle("Body weight")
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        bw, { bw = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Today (kg)") }, singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(10.dp))
                    Button(onClick = {
                        bw.toDoubleOrNull()?.let { vm.saveBodyWeight(it); bw = "" }
                    }) { Text("Save") }
                }
                if (weights.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    MiniBars(weights.takeLast(10).map { it.kg.toFloat() })
                    Text("Latest: ${weights.last().kg} kg",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        if (prs.isNotEmpty()) {
            item {
                AppCard {
                    SectionTitle("Personal records")
                    Spacer(Modifier.height(8.dp))
                    prs.take(6).forEach {
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(it.key, color = MaterialTheme.colorScheme.onSurface)
                            Text("${it.value} kg", fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        item { SectionTitle("Recent sets", Modifier.padding(top = 6.dp)) }
        if (workouts.isEmpty()) item {
            Text("No sets logged yet.", color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium)
        }
        items(workouts, key = { it.id }) { w ->
            AppCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(w.exercise, style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface)
                        Text("${w.sets} x ${w.reps} @ ${w.weight} kg \u00B7 ${prettyDate(w.epochDay)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { vm.deleteWorkout(w) }) {
                        Icon(Icons.Outlined.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    if (showAdd) AddWorkoutDialog(
        onDismiss = { showAdd = false },
        onAdd = { ex, s, r, wt -> vm.addWorkout(ex, s, r, wt); showAdd = false }
    )
}

@Composable
private fun AddWorkoutDialog(onDismiss: () -> Unit, onAdd: (String, Int, Int, Double) -> Unit) {
    var ex by remember { mutableStateOf("") }
    var sets by remember { mutableStateOf("3") }
    var reps by remember { mutableStateOf("10") }
    var weight by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log a set") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(ex, { ex = it }, label = { Text("Exercise") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(sets, { sets = it.filter(Char::isDigit) },
                        label = { Text("Sets") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(reps, { reps = it.filter(Char::isDigit) },
                        label = { Text("Reps") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(weight, { weight = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Weight (kg)") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(enabled = ex.isNotBlank(), onClick = {
                onAdd(ex.trim(), sets.toIntOrNull() ?: 0, reps.toIntOrNull() ?: 0, weight.toDoubleOrNull() ?: 0.0)
            }) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
