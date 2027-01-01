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
import com.suyash.planner2027.data.Subject
import com.suyash.planner2027.ui.*

// Estimated overall out of 100. CAT1/CAT2 are /50, FAT & assignment /100.
private fun overall(s: Subject): Int {
    val v = (s.cat1 / 50.0 * 15) + (s.cat2 / 50.0 * 15) + (s.assignment / 100.0 * 10) + (s.fat / 100.0 * 60)
    return v.toInt().coerceIn(0, 100)
}

@Composable
fun AcademicsScreen(vm: AppViewModel) {
    val subjects by vm.subjects.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Subject?>(null) }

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
                ScreenHeader("Academics", "Semesters 2 & 3 \u00B7 A-grade target")
                FilledTonalButton(onClick = { showAdd = true }) { Text("Add") }
            }
        }
        listOf(2, 3).forEach { sem ->
            val inSem = subjects.filter { it.semester == sem }
            item { SectionTitle("Semester $sem", Modifier.padding(top = 6.dp)) }
            if (inSem.isEmpty()) item {
                Text("No subjects yet.", color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium)
            }
            items(inSem, key = { it.id }) { s ->
                AppCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(s.name, style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface)
                            Text("${s.credits} credits \u00B7 attendance ${s.attendance.toInt()}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        val o = overall(s)
                        Column(horizontalAlignment = Alignment.End) {
                            Text("$o%", fontWeight = FontWeight.Bold,
                                color = if (o >= 80) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface)
                            Text(if (o >= 80) "on track for A" else "below A",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearMeter(o / 100f)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { editing = s }) { Text("Edit marks") }
                        IconButton(onClick = { vm.deleteSubject(s) }) {
                            Icon(Icons.Outlined.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
        item {
            Text("Overall % is an estimate (CAT1 15, CAT2 15, Assignment 10, FAT 60). Adjust to your grading scheme.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp))
        }
    }

    if (showAdd) AddSubjectDialog(
        onDismiss = { showAdd = false },
        onAdd = { sem, name, credits -> vm.addSubject(sem, name, credits); showAdd = false }
    )
    editing?.let { s ->
        EditSubjectDialog(s, onDismiss = { editing = null }, onSave = { vm.updateSubject(it); editing = null })
    }
}

@Composable
private fun AddSubjectDialog(onDismiss: () -> Unit, onAdd: (Int, String, Int) -> Unit) {
    var name by remember { mutableStateOf("") }
    var sem by remember { mutableStateOf(2) }
    var credits by remember { mutableStateOf("3") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add subject") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Subject name") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Semester", Modifier.weight(1f))
                    FilterChip(sem == 2, { sem = 2 }, { Text("2") })
                    Spacer(Modifier.width(8.dp))
                    FilterChip(sem == 3, { sem = 3 }, { Text("3") })
                }
                OutlinedTextField(credits, { credits = it.filter(Char::isDigit) },
                    label = { Text("Credits") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(),
                onClick = { onAdd(sem, name.trim(), credits.toIntOrNull() ?: 3) }) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun EditSubjectDialog(s: Subject, onDismiss: () -> Unit, onSave: (Subject) -> Unit) {
    var cat1 by remember { mutableStateOf(s.cat1.clean()) }
    var cat2 by remember { mutableStateOf(s.cat2.clean()) }
    var fat by remember { mutableStateOf(s.fat.clean()) }
    var asg by remember { mutableStateOf(s.assignment.clean()) }
    var att by remember { mutableStateOf(s.attendance.clean()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NumField("CAT 1 (/50)", cat1) { cat1 = it }
                NumField("CAT 2 (/50)", cat2) { cat2 = it }
                NumField("Assignment (/100)", asg) { asg = it }
                NumField("FAT (/100)", fat) { fat = it }
                NumField("Attendance (%)", att) { att = it }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(s.copy(
                    cat1 = cat1.toDoubleOrNull() ?: 0.0, cat2 = cat2.toDoubleOrNull() ?: 0.0,
                    fat = fat.toDoubleOrNull() ?: 0.0, assignment = asg.toDoubleOrNull() ?: 0.0,
                    attendance = att.toDoubleOrNull() ?: 0.0
                ))
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun NumField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value, { onChange(it.filter { c -> c.isDigit() || c == '.' }) },
        label = { Text(label) }, singleLine = true, modifier = Modifier.fillMaxWidth()
    )
}

private fun Double.clean(): String = if (this == 0.0) "" else this.toString().removeSuffix(".0")
