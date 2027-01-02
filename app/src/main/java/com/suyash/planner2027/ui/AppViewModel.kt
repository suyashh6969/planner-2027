package com.suyash.planner2027.ui

import android.app.Application
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.suyash.planner2027.data.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

// ---- date helpers (API 26+) ----
fun todayEpoch(): Long = LocalDate.now().toEpochDay()
fun weekStartEpoch(): Long =
    LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toEpochDay()

data class WeeklyProgress(val habit: Habit, val count: Int)

data class DashboardStats(
    val dailyDone: Int = 0,
    val dailyTotal: Int = 0,
    val weekly: List<WeeklyProgress> = emptyList(),
    val streak: Int = 0,
    val xp: Int = 0,
    val level: Int = 1,
    val xpIntoLevel: Int = 0,
    val goalsDone: Int = 0,
    val goalsTotal: Int = 0,
    val badges: List<String> = emptyList(),
    val heatmap: List<Pair<Long, Float>> = emptyList() // last 35 days: epochDay -> completion 0..1
)

class AppViewModel(app: Application) : AndroidViewModel(app) {
    val repo = Repository(app)

    init { viewModelScope.launch { repo.seedIfEmpty() } }

    private fun <T> stateList(f: kotlinx.coroutines.flow.Flow<List<T>>): StateFlow<List<T>> =
        f.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habits = stateList(repo.habits())
    val logs = stateList(repo.habitLogsSince(todayEpoch() - 70))
    val goals = stateList(repo.goals())
    val journal = stateList(repo.journal())
    val finance = stateList(repo.finance())
    val workouts = stateList(repo.workouts())
    val bodyWeights = stateList(repo.bodyWeights())
    val subjects = stateList(repo.subjects())
    val skills = stateList(repo.skills())

    val settings: StateFlow<Settings> =
        repo.settings.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Settings())

    val stats: StateFlow<DashboardStats> =
        combine(repo.habits(), repo.habitLogsSince(todayEpoch() - 70), repo.goals()) { h, l, g ->
            computeStats(h, l, g)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    private fun computeStats(h: List<Habit>, l: List<HabitLog>, g: List<Goal>): DashboardStats {
        val today = todayEpoch()
        val weekStart = weekStartEpoch()
        val daily = h.filter { !it.weekly }
        val weeklyHabits = h.filter { it.weekly }
        val doneByDay = l.groupBy { it.epochDay }

        val todaySet = doneByDay[today]?.map { it.habitId }?.toSet() ?: emptySet()
        val dailyDone = daily.count { it.id in todaySet }

        val weekly = weeklyHabits.map { wh ->
            val c = l.count { it.habitId == wh.id && it.epochDay >= weekStart }
            WeeklyProgress(wh, c)
        }

        // streak: consecutive days (ending today, or yesterday if today not yet complete)
        // where every daily habit was done.
        fun dayComplete(day: Long): Boolean {
            if (daily.isEmpty()) return false
            val set = doneByDay[day]?.map { it.habitId }?.toSet() ?: emptySet()
            return daily.all { it.id in set }
        }
        var streak = 0
        var cursor = if (dayComplete(today)) today else today - 1
        while (dayComplete(cursor)) { streak++; cursor-- }

        val xp = l.size * 10
        val level = xp / 100 + 1
        val xpInto = xp % 100

        val goalsDone = g.count { it.done }

        val badges = buildList {
            if (streak >= 3) add("3-day streak")
            if (streak >= 7) add("7-day streak")
            if (streak >= 30) add("30-day streak")
            if (l.size >= 50) add("50 check-ins")
            if (l.size >= 200) add("200 check-ins")
            if (level >= 5) add("Level 5")
            if (goalsDone >= 5) add("5 goals done")
        }

        val heatmap = (34 downTo 0).map { back ->
            val day = today - back
            val set = doneByDay[day]?.map { it.habitId }?.toSet() ?: emptySet()
            val frac = if (daily.isEmpty()) 0f else daily.count { it.id in set }.toFloat() / daily.size
            day to frac
        }

        return DashboardStats(
            dailyDone = dailyDone, dailyTotal = daily.size, weekly = weekly,
            streak = streak, xp = xp, level = level, xpIntoLevel = xpInto,
            goalsDone = goalsDone, goalsTotal = g.size, badges = badges, heatmap = heatmap
        )
    }

    fun quoteOfDay(): String =
        QUOTES[(LocalDate.now().dayOfYear) % QUOTES.size]

    // ---- actions ----
    private suspend fun refreshWidget() {
        try { com.suyash.planner2027.widget.TodayWidget().updateAll(getApplication()) } catch (_: Throwable) {}
    }

    fun toggleHabit(id: Int, day: Long = todayEpoch()) = viewModelScope.launch {
        repo.toggleHabit(id, day); refreshWidget()
    }
    fun addWeeklySession(id: Int) = viewModelScope.launch {
        repo.addHabitCount(id, todayEpoch()); refreshWidget()
    }
    fun addHabit(title: String, weekly: Boolean, target: Int) = viewModelScope.launch {
        repo.addHabit(Habit(title = title, weekly = weekly, weeklyTarget = target, sortOrder = 100))
    }
    fun updateHabit(h: Habit) = viewModelScope.launch { repo.updateHabit(h) }
    fun deleteHabit(h: Habit) = viewModelScope.launch { repo.deleteHabit(h) }

    fun addGoal(category: String, text: String) = viewModelScope.launch {
        repo.addGoal(Goal(category = category, text = text, sortOrder = 200))
    }
    fun toggleGoal(g: Goal) = viewModelScope.launch { repo.updateGoal(g.copy(done = !g.done)) }
    fun editGoal(g: Goal, text: String) = viewModelScope.launch { repo.updateGoal(g.copy(text = text)) }
    fun deleteGoal(g: Goal) = viewModelScope.launch { repo.deleteGoal(g) }

    fun saveJournal(e: JournalEntry) = viewModelScope.launch { repo.saveJournal(e) }

    fun addFinance(income: Boolean, category: String, amount: Double, note: String) = viewModelScope.launch {
        repo.addFinance(FinanceEntry(epochDay = todayEpoch(), income = income, category = category, amount = amount, note = note))
    }
    fun deleteFinance(e: FinanceEntry) = viewModelScope.launch { repo.deleteFinance(e) }

    fun addWorkout(exercise: String, sets: Int, reps: Int, weight: Double) = viewModelScope.launch {
        repo.addWorkout(WorkoutEntry(epochDay = todayEpoch(), exercise = exercise, sets = sets, reps = reps, weight = weight))
    }
    fun deleteWorkout(e: WorkoutEntry) = viewModelScope.launch { repo.deleteWorkout(e) }
    fun saveBodyWeight(kg: Double) = viewModelScope.launch { repo.saveBodyWeight(BodyWeight(todayEpoch(), kg)) }

    fun addSubject(semester: Int, name: String, credits: Int) = viewModelScope.launch {
        repo.addSubject(Subject(semester = semester, name = name, credits = credits))
    }
    fun updateSubject(s: Subject) = viewModelScope.launch { repo.updateSubject(s) }
    fun deleteSubject(s: Subject) = viewModelScope.launch { repo.deleteSubject(s) }

    fun updateSkill(s: Skill) = viewModelScope.launch { repo.updateSkill(s) }

    fun setLimitsOn(v: Boolean) = viewModelScope.launch { repo.settings.setLimitsOn(v) }
    fun setTotalCap(v: Int) = viewModelScope.launch { repo.settings.setTotalCap(v) }
    fun setAppLimit(pkg: String, minutes: Int) = viewModelScope.launch {
        val cur = settings.value.appLimits.filterNot { it.startsWith("$pkg=") }.toSet()
        repo.settings.setAppLimits(if (minutes > 0) cur + "$pkg=$minutes" else cur)
    }

    fun setTheme(v: Int) = viewModelScope.launch { repo.settings.setTheme(v) }
    fun setReminders(v: Boolean) = viewModelScope.launch { repo.settings.setReminders(v) }
    fun setReminderHour(v: Int) = viewModelScope.launch { repo.settings.setReminderHour(v) }
    fun setWeeklyReview(v: Boolean) = viewModelScope.launch { repo.settings.setWeeklyReview(v) }
}
