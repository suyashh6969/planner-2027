package com.suyash.planner2027.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.item
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.suyash.planner2027.ui.AppCard
import com.suyash.planner2027.ui.AppViewModel
import com.suyash.planner2027.ui.SectionTitle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: AppViewModel) {
    val s by vm.settings.collectAsStateWithLifecycle()

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item { ScreenHeader("Settings") }

        item {
            AppCard {
                SectionTitle("Appearance")
                Spacer(Modifier.height(10.dp))
                val opts = listOf("System", "Light", "Dark")
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    opts.forEachIndexed { i, label ->
                        SegmentedButton(
                            selected = s.themeMode == i,
                            onClick = { vm.setTheme(i) },
                            shape = SegmentedButtonDefaults.itemShape(i, opts.size)
                        ) { Text(label) }
                    }
                }
            }
        }

        item {
            AppCard {
                SectionTitle("Reminders")
                Spacer(Modifier.height(6.dp))
                ToggleRow("Daily habit reminder", s.remindersOn) { vm.setReminders(it) }
                if (s.remindersOn) {
                    Spacer(Modifier.height(8.dp))
                    Text("Reminder time: ${s.reminderHour}:00",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium)
                    Slider(
                        value = s.reminderHour.toFloat(),
                        onValueChange = { vm.setReminderHour(it.toInt()) },
                        valueRange = 5f..23f,
                        steps = 17
                    )
                }
                HorizontalDivider(Modifier.padding(vertical = 6.dp),
                    color = MaterialTheme.colorScheme.outlineVariant)
                ToggleRow("Weekly review (Sun 6pm)", s.weeklyReviewOn) { vm.setWeeklyReview(it) }
            }
        }

        item {
            AppCard {
                SectionTitle("About")
                Spacer(Modifier.height(6.dp))
                Text("2027 Planner \u00B7 offline-first. All data stays on this device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurface)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
