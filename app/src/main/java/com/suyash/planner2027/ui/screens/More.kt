package com.suyash.planner2027.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.suyash.planner2027.ui.AppCard

private data class MoreItem(val label: String, val route: String, val icon: ImageVector)

@Composable
fun MoreScreen(nav: NavController) {
    val items = listOf(
        MoreItem("Academics", "academics", Icons.Outlined.School),
        MoreItem("Fitness", "fitness", Icons.Outlined.FitnessCenter),
        MoreItem("Technical skills", "skills", Icons.Outlined.Code),
        MoreItem("Finance", "finance", Icons.Outlined.Savings),
        MoreItem("Journal", "journal", Icons.Outlined.Book),
        MoreItem("Focus", "focus", Icons.Outlined.Block),
        MoreItem("Settings", "settings", Icons.Outlined.Settings)
    )
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item { ScreenHeader("More") }
        items.forEach { it ->
            item {
                AppCard(Modifier.clickable { nav.navigate(it.route) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(it.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(14.dp))
                        Text(it.label, Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface)
                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
