package com.suyash.planner2027.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.suyash.planner2027.MainActivity
import com.suyash.planner2027.data.PlannerDatabase
import kotlinx.coroutines.flow.first
import java.time.LocalDate

private data class WData(val done: Int, val total: Int, val pct: Int, val streak: Int)

private suspend fun loadData(context: Context): WData {
    val dao = PlannerDatabase.get(context).habitDao()
    val daily = dao.all().first().filter { !it.weekly }
    val today = LocalDate.now().toEpochDay()
    val byDay = dao.logsSince(today - 60).first().groupBy { it.epochDay }
    val todaySet = byDay[today]?.map { it.habitId }?.toSet() ?: emptySet()
    val done = daily.count { it.id in todaySet }
    val total = daily.size
    val pct = if (total == 0) 0 else done * 100 / total
    fun complete(day: Long): Boolean {
        if (daily.isEmpty()) return false
        val s = byDay[day]?.map { it.habitId }?.toSet() ?: emptySet()
        return daily.all { it.id in s }
    }
    var streak = 0
    var c = if (complete(today)) today else today - 1
    while (complete(c)) { streak++; c-- }
    return WData(done, total, pct, streak)
}

class TodayWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val d = loadData(context)
        provideContent { Content(d) }
    }
}

@Composable
private fun Content(d: WData) {
    val context = LocalContext.current
    val ivory = ColorProvider(Color(0xFFE8E5DC))
    val muted = ColorProvider(Color(0xFFAEB4BF))
    val gold = ColorProvider(Color(0xFFC6A56B))
    Column(
        modifier = GlanceModifier.fillMaxSize()
            .background(ColorProvider(Color(0xFF172554)))
            .cornerRadius(16.dp)
            .padding(16.dp)
            .clickable(actionStartActivity(Intent(context, MainActivity::class.java))),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Today", style = TextStyle(color = muted, fontSize = 12.sp, fontWeight = FontWeight.Medium))
        Spacer(GlanceModifier.height(6.dp))
        Text("${d.done} / ${d.total} habits",
            style = TextStyle(color = ivory, fontSize = 22.sp, fontWeight = FontWeight.Bold))
        Spacer(GlanceModifier.height(4.dp))
        Text("${d.pct}% today",
            style = TextStyle(color = gold, fontSize = 14.sp, fontWeight = FontWeight.Medium))
        Spacer(GlanceModifier.height(2.dp))
        Text(if (d.streak > 0) "${d.streak} day streak" else "Build your streak",
            style = TextStyle(color = muted, fontSize = 12.sp))
    }
}

class TodayWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TodayWidget()
}
