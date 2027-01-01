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
import java.time.LocalDate

@Composable
fun FinanceScreen(vm: AppViewModel) {
    val entries by vm.finance.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }

    val now = LocalDate.now()
    val thisMonth = entries.filter {
        val d = LocalDate.ofEpochDay(it.epochDay); d.year == now.year && d.monthValue == now.monthValue
    }
    val income = thisMonth.filter { it.income }.sumOf { it.amount }
    val expense = thisMonth.filter { !it.income }.sumOf { it.amount }
    val savings = income - expense
    val byCat = thisMonth.filter { !it.income }.groupBy { it.category }
        .mapValues { it.value.sumOf { e -> e.amount } }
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
                ScreenHeader("Finance", "This month")
                FilledTonalButton(onClick = { showAdd = true }) { Text("Add") }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile("Income", fmt(income), Modifier.weight(1f))
                StatTile("Spent", fmt(expense), Modifier.weight(1f))
            }
        }
        item { StatTile("Saved this month", fmt(savings), Modifier.fillMaxWidth()) }

        if (byCat.isNotEmpty()) {
            item {
                AppCard {
                    SectionTitle("Spending by category")
                    Spacer(Modifier.height(10.dp))
                    val max = byCat.maxOf { it.value }
                    byCat.forEach { (cat, amt) ->
                        Text(cat, style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface)
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.weight(1f)) { LinearMeter((amt / max).toFloat(), 10) }
                            Spacer(Modifier.width(10.dp))
                            Text(fmt(amt), style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }

        item { SectionTitle("Entries", Modifier.padding(top = 6.dp)) }
        if (entries.isEmpty()) item {
            Text("No entries yet.", color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium)
        }
        items(entries, key = { it.id }) { e ->
            AppCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(e.category, style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface)
                        val sub = if (e.note.isBlank()) prettyDate(e.epochDay) else "${e.note} \u00B7 ${prettyDate(e.epochDay)}"
                        Text(sub, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text((if (e.income) "+" else "-") + fmt(e.amount),
                        fontWeight = FontWeight.SemiBold,
                        color = if (e.income) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface)
                    IconButton(onClick = { vm.deleteFinance(e) }) {
                        Icon(Icons.Outlined.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    if (showAdd) AddFinanceDialog(
        onDismiss = { showAdd = false },
        onAdd = { inc, cat, amt, note -> vm.addFinance(inc, cat, amt, note); showAdd = false }
    )
}

private fun fmt(v: Double): String = "\u20B9" + (if (v % 1.0 == 0.0) v.toLong().toString() else String.format("%.2f", v))

@Composable
private fun AddFinanceDialog(onDismiss: () -> Unit, onAdd: (Boolean, String, Double, String) -> Unit) {
    var income by remember { mutableStateOf(false) }
    var cat by remember { mutableStateOf("") }
    var amt by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add entry") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row {
                    FilterChip(!income, { income = false }, { Text("Expense") })
                    Spacer(Modifier.width(8.dp))
                    FilterChip(income, { income = true }, { Text("Income") })
                }
                OutlinedTextField(cat, { cat = it }, label = { Text("Category") }, singleLine = true)
                OutlinedTextField(amt, { amt = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Amount") }, singleLine = true)
                OutlinedTextField(note, { note = it }, label = { Text("Note (optional)") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(enabled = cat.isNotBlank() && amt.toDoubleOrNull() != null, onClick = {
                onAdd(income, cat.trim(), amt.toDoubleOrNull() ?: 0.0, note.trim())
            }) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
