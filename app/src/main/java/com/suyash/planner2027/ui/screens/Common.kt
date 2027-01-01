package com.suyash.planner2027.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

const val USER_NAME = "Suyash"

@Composable
fun ScreenHeader(title: String, subtitle: String? = null) {
    Column(Modifier.padding(top = 20.dp, bottom = 8.dp)) {
        Text(title, style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground)
        if (subtitle != null)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

fun prettyDate(epochDay: Long): String {
    val d = LocalDate.ofEpochDay(epochDay)
    val dow = d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
    val mon = d.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())
    return "$dow, ${d.dayOfMonth} $mon"
}

fun todayPretty(): String {
    val d = LocalDate.now()
    val dow = d.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
    val mon = d.month.getDisplayName(TextStyle.FULL, Locale.getDefault())
    return "$dow, ${d.dayOfMonth} $mon ${d.year}"
}
