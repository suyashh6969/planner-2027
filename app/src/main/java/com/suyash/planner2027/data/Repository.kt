package com.suyash.planner2027.data

import android.content.Context

class Repository(context: Context) {
    private val db = PlannerDatabase.get(context)
    private val habits = db.habitDao()
    private val goals = db.goalDao()
    private val journal = db.journalDao()
    private val finance = db.financeDao()
    private val fitness = db.fitnessDao()
    private val subjects = db.subjectDao()
    private val skills = db.skillDao()
    val settings = SettingsStore(context)

    // Flows
    fun habits() = habits.all()
    fun habitLogsSince(from: Long) = habits.logsSince(from)
    fun goals() = goals.all()
    fun journal() = journal.all()
    fun finance() = finance.all()
    fun workouts() = fitness.workouts()
    fun bodyWeights() = fitness.bodyWeights()
    fun subjects() = subjects.all()
    fun skills() = skills.all()

    // Habits
    suspend fun toggleHabit(habitId: Int, day: Long) {
        if (habits.logFor(habitId, day) == null) habits.addLog(HabitLog(habitId = habitId, epochDay = day))
        else habits.removeLog(habitId, day)
    }
    suspend fun addHabitCount(habitId: Int, day: Long) { // weekly habits: one tap = one session today
        habits.addLog(HabitLog(habitId = habitId, epochDay = day))
    }
    suspend fun addHabit(h: Habit) = habits.insert(h)
    suspend fun updateHabit(h: Habit) = habits.update(h)
    suspend fun deleteHabit(h: Habit) { habits.clearLogs(h.id); habits.delete(h) }

    // Goals
    suspend fun addGoal(g: Goal) = goals.insert(g)
    suspend fun updateGoal(g: Goal) = goals.update(g)
    suspend fun deleteGoal(g: Goal) = goals.delete(g)

    // Journal
    suspend fun saveJournal(e: JournalEntry) = journal.upsert(e)
    suspend fun journalFor(day: Long) = journal.forDay(day)

    // Finance
    suspend fun addFinance(e: FinanceEntry) = finance.insert(e)
    suspend fun deleteFinance(e: FinanceEntry) = finance.delete(e)

    // Fitness
    suspend fun addWorkout(e: WorkoutEntry) = fitness.insertWorkout(e)
    suspend fun deleteWorkout(e: WorkoutEntry) = fitness.deleteWorkout(e)
    suspend fun saveBodyWeight(b: BodyWeight) = fitness.upsertBodyWeight(b)

    // Academics
    suspend fun addSubject(s: Subject) = subjects.insert(s)
    suspend fun updateSubject(s: Subject) = subjects.update(s)
    suspend fun deleteSubject(s: Subject) = subjects.delete(s)

    // Skills
    suspend fun updateSkill(s: Skill) = skills.update(s)

    suspend fun seedIfEmpty() {
        if (habits.count() == 0) SEED_HABITS.forEach { habits.insert(it) }
        if (goals.count() == 0) SEED_GOALS.forEach { goals.insert(it) }
        if (skills.count() == 0) SEED_SKILLS.forEach { skills.insert(it) }
    }
}
