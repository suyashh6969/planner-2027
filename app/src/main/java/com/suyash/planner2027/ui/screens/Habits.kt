package com.suyash.planner2027.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.suyash.planner2027.data.Habit
import com.suyash.planner2027.ui.*

@Composable
fun HabitsScreen(vm: AppViewModel) {
    val habits by vm.habits.collectAsStateWithLifecycle()
    val logs by vm.logs.collectAsStateWithLifecycle()
    val today = todayEpoch()
    val weekStart = weekStartEpoch()
    val doneToday = logs.filter { it.epochDay == today }.map { it.habitId }.toSet()

    var showAdd by remember { mutableStateOf(false) }
    var editMode by remember { mutableStateOf(false) }

    val daily = habits.filter { !it.weekly }
    val weekly = habits.filter { it.weekly }
    val dailyDone = daily.count { it.id in doneToday }
    val pct = if (daily.isEmpty()) 0 else dailyDone * 100 / daily.size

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
                Column {
                    Text("Habits", style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground)
                    Text("$dailyDone of ${daily.size} daily done \u00B7 $pct%",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium)
                }
                Row {
                    TextButton(onClick = { editMode = !editMode }) { Text(if (editMode) "Done" else "Edit") }
                    FilledTonalButton(onClick = { showAdd = true }) { Text("Add") }
                }
            }
        }

        if (daily.isNotEmpty()) item { SectionTitle("Daily") }
        items(daily, key = { it.id }) { h ->
            HabitRow(
                title = h.title,
                checked = h.id in doneToday,
                trailing = null,
                editMode = editMode,
                onToggle = { vm.toggleHabit(h.id) },
                onDelete = { vm.deleteHabit(h) }
            )
        }

        if (weekly.isNotEmpty()) item { SectionTitle("Weekly targets") }
        items(weekly, key = { it.id }) { h ->
            val weekCount = logs.count { it.habitId == h.id && it.epochDay >= weekStart }
            HabitRow(
                title = h.title,
                checked = h.id in doneToday,
                trailing = "$weekCount/${h.weeklyTarget}",
                trailingHit = weekCount >= h.weeklyTarget,
                editMode = editMode,
                onToggle = { vm.toggleHabit(h.id) },
                onDelete = { vm.deleteHabit(h) }
            )
        }
    }

    if (showAdd) AddHabitDialog(
        onDismiss = { showAdd = false },
        onAdd = { title, weekly, target -> vm.addHabit(title, weekly, target); showAdd = false }
    )
}

@Composable
private fun HabitRow(
    title: String,
    checked: Boolean,
    trailing: String?,
    trailingHit: Boolean = false,
    editMode: Boolean,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (checked)
            androidx.compose.ui.graphics.lerp(
                MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.tertiary, 0.10f)
        else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = tween(300), label = "rowbg"
    )
    AppCard(containerColor = bg) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = checked, onCheckedChange = { onToggle() })
            Spacer(Modifier.width(6.dp))
            Text(title, Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyLarge)
            if (trailing != null) {
                Text(trailing,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
                    color = if (trailingHit) MaterialTheme.colorScheme.tertiary
                    else MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (editMode) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun AddHabitDialog(onDismiss: () -> Unit, onAdd: (String, Boolean, Int) -> Unit) {
    var title by remember { mutableStateOf("") }
    var weekly by remember { mutableStateOf(false) }
    var target by remember { mutableStateOf("4") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New habit") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Habit") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Weekly target", Modifier.weight(1f))
                    Switch(checked = weekly, onCheckedChange = { weekly = it })
                }
                if (weekly) OutlinedTextField(
                    target, { target = it.filter(Char::isDigit) },
                    label = { Text("Times per week") }, singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = { onAdd(title.trim(), weekly, target.toIntOrNull() ?: 1) }
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
