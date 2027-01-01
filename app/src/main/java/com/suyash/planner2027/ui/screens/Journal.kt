package com.suyash.planner2027.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.item
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.suyash.planner2027.data.JournalEntry
import com.suyash.planner2027.ui.*

private val MOODS = listOf("\uD83D\uDE29", "\uD83D\uDE41", "\uD83D\uDE10", "\uD83D\uDE42", "\uD83D\uDE04")

@Composable
fun JournalScreen(vm: AppViewModel) {
    val entries by vm.journal.collectAsStateWithLifecycle()
    val today = todayEpoch()
    val existing = entries.find { it.epochDay == today }

    var well by remember(existing?.epochDay) { mutableStateOf(existing?.wentWell ?: "") }
    var improve by remember(existing?.epochDay) { mutableStateOf(existing?.improve ?: "") }
    var prio by remember(existing?.epochDay) { mutableStateOf(existing?.priorities ?: "") }
    var mood by remember(existing?.epochDay) { mutableStateOf(existing?.mood ?: 3) }

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item { ScreenHeader("Journal", todayPretty()) }
        item {
            AppCard {
                SectionTitle("Mood")
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MOODS.forEachIndexed { i, emo ->
                        val sel = mood == i + 1
                        FilterChip(sel, { mood = i + 1 }, { Text(emo) })
                    }
                }
            }
        }
        item {
            AppCard {
                OutlinedTextField(well, { well = it }, label = { Text("What went well") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(improve, { improve = it }, label = { Text("What could be improved") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(prio, { prio = it }, label = { Text("Tomorrow's priorities") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { vm.saveJournal(JournalEntry(today, well.trim(), improve.trim(), prio.trim(), mood)) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (existing == null) "Save entry" else "Update entry") }
            }
        }

        val past = entries.filter { it.epochDay != today }
        if (past.isNotEmpty()) item { SectionTitle("Past entries", Modifier.padding(top = 6.dp)) }
        items(past, key = { it.epochDay }) { e ->
            AppCard {
                Row {
                    Text(prettyDate(e.epochDay), fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.width(8.dp))
                    Text(MOODS.getOrElse(e.mood - 1) { "" })
                }
                if (e.wentWell.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text("+ ${e.wentWell}", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (e.improve.isNotBlank())
                    Text("\u0394 ${e.improve}", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
