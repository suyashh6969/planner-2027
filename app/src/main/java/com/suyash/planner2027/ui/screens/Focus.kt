package com.suyash.planner2027.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.item
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.suyash.planner2027.focus.FocusManager
import com.suyash.planner2027.ui.AppCard
import com.suyash.planner2027.ui.AppViewModel
import com.suyash.planner2027.ui.SectionTitle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun FocusScreen(vm: AppViewModel) {
    val ctx = LocalContext.current
    val s by vm.settings.collectAsStateWithLifecycle()

    // Re-check permissions whenever we return from the Settings app.
    val owner = LocalLifecycleOwner.current
    var permTick by remember { mutableStateOf(0) }
    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) permTick++ }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }
    val hasUsage = remember(permTick) { FocusManager.hasUsageAccess(ctx) }
    val hasOverlay = remember(permTick) { FocusManager.hasOverlay(ctx) }
    val ready = hasUsage && hasOverlay

    // Keep the service in sync with the saved limits.
    LaunchedEffect(s.limitsOn, s.appLimits, s.totalCapMinutes, ready) {
        if (s.limitsOn && ready) FocusManager.start(ctx, s.appLimits, s.totalCapMinutes)
        else if (!s.limitsOn) FocusManager.stop(ctx)
    }

    val apps by produceState(initialValue = emptyList<Pair<String, String>>()) {
        value = withContext(Dispatchers.IO) { FocusManager.launchableApps(ctx) }
    }

    fun limitOf(pkg: String): Int =
        s.appLimits.firstOrNull { it.startsWith("$pkg=") }?.substringAfter("=")?.toIntOrNull() ?: 0

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item { ScreenHeader("Focus", "Daily time limits \u00B7 blocked till midnight") }

        if (!ready) {
            item {
                AppCard {
                    SectionTitle("Permissions")
                    Spacer(Modifier.height(4.dp))
                    Text("Focus needs two permissions to watch usage and show the block screen.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    PermRow("Usage access", hasUsage) { FocusManager.openUsageAccess(ctx) }
                    Spacer(Modifier.height(8.dp))
                    PermRow("Display over other apps", hasOverlay) { FocusManager.openOverlay(ctx) }
                }
            }
        }

        item {
            AppCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Enforce limits", style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface)
                        Text(if (ready) "On while this is enabled" else "Grant permissions first",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = s.limitsOn && ready,
                        enabled = ready,
                        onCheckedChange = { vm.setLimitsOn(it) }
                    )
                }
            }
        }

        item {
            AppCard {
                SectionTitle("Total cap")
                Spacer(Modifier.height(4.dp))
                Text("Combined minutes/day across the apps you limit below (0 = off).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                MinutesField(
                    value = s.totalCapMinutes,
                    label = "Minutes",
                    onChange = { vm.setTotalCap(it) }
                )
            }
        }

        item { SectionTitle("Apps", Modifier.padding(top = 6.dp)) }
        item {
            Text("Set minutes/day per app (blank = no limit).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (apps.isEmpty()) item {
            Text("Loading apps\u2026", color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium)
        }
        items(apps, key = { it.first }) { (pkg, label) ->
            AppLimitRow(label = label, minutes = limitOf(pkg)) { vm.setAppLimit(pkg, it) }
        }
    }
}

@Composable
private fun PermRow(label: String, granted: Boolean, onGrant: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = MaterialTheme.colorScheme.onSurface)
        if (granted) Text("Granted", color = MaterialTheme.colorScheme.tertiary,
            style = MaterialTheme.typography.labelLarge)
        else FilledTonalButton(onClick = onGrant) { Text("Grant") }
    }
}

@Composable
private fun AppLimitRow(label: String, minutes: Int, onChange: (Int) -> Unit) {
    var text by remember(label) { mutableStateOf(if (minutes == 0) "" else "$minutes") }
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyLarge)
            OutlinedTextField(
                value = text,
                onValueChange = {
                    val clean = it.filter(Char::isDigit).take(4)
                    text = clean
                    onChange(clean.toIntOrNull() ?: 0)
                },
                label = { Text("min") },
                singleLine = true,
                modifier = Modifier.width(96.dp)
            )
        }
    }
}

@Composable
private fun MinutesField(value: Int, label: String, onChange: (Int) -> Unit) {
    var text by remember { mutableStateOf(if (value == 0) "" else "$value") }
    OutlinedTextField(
        value = text,
        onValueChange = {
            val clean = it.filter(Char::isDigit).take(4)
            text = clean
            onChange(clean.toIntOrNull() ?: 0)
        },
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.width(140.dp)
    )
}
