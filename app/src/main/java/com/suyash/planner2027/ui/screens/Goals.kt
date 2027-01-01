package com.suyash.planner2027.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.item
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.suyash.planner2027.data.GOAL_CATEGORIES
import com.suyash.planner2027.data.Goal
import com.suyash.planner2027.ui.*

@Composable
fun GoalsScreen(vm: AppViewModel) {
    val goals by vm.goals.collectAsStateWithLifecycle()
    var editMode by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Goal?>(null) }

    val done = goals.count { it.done }
    val categories = (GOAL_CATEGORIES + goals.map { it.category }).distinct()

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
                    Text("Goals", style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground)
                    Text("$done of ${goals.size} complete",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium)
                }
                Row {
                    TextButton(onClick = { editMode = !editMode }) { Text(if (editMode) "Done" else "Edit") }
                    FilledTonalButton(onClick = { showAdd = true }) { Text("Add") }
                }
            }
        }
        categories.forEach { cat ->
            val inCat = goals.filter { it.category == cat }
            if (inCat.isNotEmpty()) {
                item { SectionTitle(cat, Modifier.padding(top = 6.dp)) }
                item {
                    AppCard {
                        inCat.forEachIndexed { i, g ->
                            if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = g.done, onCheckedChange = { vm.toggleGoal(g) })
                                Text(
                                    g.text, Modifier.weight(1f),
                                    color = if (g.done) MaterialTheme.colorScheme.onSurfaceVariant
                                    else MaterialTheme.colorScheme.onSurface,
                                    textDecoration = if (g.done) TextDecoration.LineThrough else null,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (editMode) {
                                    IconButton(onClick = { editing = g }) {
                                        Icon(Icons.Outlined.Edit, "Edit")
                                    }
                                    IconButton(onClick = { vm.deleteGoal(g) }) {
                                        Icon(Icons.Outlined.Delete, "Delete",
                                            tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) GoalDialog(
        title = "New goal",
        categories = categories,
        initial = null,
        onDismiss = { showAdd = false },
        onSave = { cat, text -> vm.addGoal(cat, text); showAdd = false }
    )
    editing?.let { g ->
        GoalDialog(
            title = "Edit goal",
            categories = categories,
            initial = g,
            onDismiss = { editing = null },
            onSave = { _, text -> vm.editGoal(g, text); editing = null }
        )
    }
}

@Composable
private fun GoalDialog(
    title: String,
    categories: List<String>,
    initial: Goal?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var text by remember { mutableStateOf(initial?.text ?: "") }
    var cat by remember { mutableStateOf(initial?.category ?: categories.firstOrNull() ?: "General") }
    var menu by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (initial == null) {
                    Box {
                        OutlinedButton(onClick = { menu = true }) { Text(cat) }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            categories.forEach {
                                DropdownMenuItem(text = { Text(it) }, onClick = { cat = it; menu = false })
                            }
                        }
                    }
                }
                OutlinedTextField(text, { text = it }, label = { Text("Goal") })
            }
        },
        confirmButton = {
            TextButton(enabled = text.isNotBlank(), onClick = { onSave(cat, text.trim()) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
