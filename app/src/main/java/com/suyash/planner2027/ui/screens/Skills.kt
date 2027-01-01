package com.suyash.planner2027.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.item
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.suyash.planner2027.data.Skill
import com.suyash.planner2027.ui.*

@Composable
fun SkillsScreen(vm: AppViewModel) {
    val skills by vm.skills.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<Skill?>(null) }

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item { ScreenHeader("Technical skills", "Hours, topics, projects, milestones") }
        items(skills, key = { it.id }) { s ->
            AppCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(s.name, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface)
                    Text("${s.progress}%", fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(8.dp))
                LinearMeter(s.progress / 100f)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Mini("Hours", s.hours.toString().removeSuffix(".0"))
                    Mini("Topics", "${s.topics}")
                    Mini("Projects", "${s.projects}")
                }
                if (s.milestone.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text("Milestone: ${s.milestone}", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(6.dp))
                TextButton(onClick = { editing = s }) { Text("Update") }
            }
        }
    }

    editing?.let { s ->
        EditSkillDialog(s, onDismiss = { editing = null }, onSave = { vm.updateSkill(it); editing = null })
    }
}

@Composable
private fun Mini(label: String, value: String) {
    Column {
        Text(value, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun EditSkillDialog(s: Skill, onDismiss: () -> Unit, onSave: (Skill) -> Unit) {
    var hours by remember { mutableStateOf(if (s.hours == 0.0) "" else s.hours.toString().removeSuffix(".0")) }
    var topics by remember { mutableStateOf(if (s.topics == 0) "" else "${s.topics}") }
    var projects by remember { mutableStateOf(if (s.projects == 0) "" else "${s.projects}") }
    var progress by remember { mutableStateOf("${s.progress}") }
    var milestone by remember { mutableStateOf(s.milestone) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(hours, { hours = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Learning hours") }, singleLine = true)
                OutlinedTextField(topics, { topics = it.filter(Char::isDigit) },
                    label = { Text("Topics completed") }, singleLine = true)
                OutlinedTextField(projects, { projects = it.filter(Char::isDigit) },
                    label = { Text("Projects") }, singleLine = true)
                OutlinedTextField(progress, { progress = it.filter(Char::isDigit) },
                    label = { Text("Progress %") }, singleLine = true)
                OutlinedTextField(milestone, { milestone = it },
                    label = { Text("Current milestone") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(s.copy(
                    hours = hours.toDoubleOrNull() ?: 0.0,
                    topics = topics.toIntOrNull() ?: 0,
                    projects = projects.toIntOrNull() ?: 0,
                    progress = (progress.toIntOrNull() ?: 0).coerceIn(0, 100),
                    milestone = milestone.trim()
                ))
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
