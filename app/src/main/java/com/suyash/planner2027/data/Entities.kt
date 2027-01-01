package com.suyash.planner2027.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val weekly: Boolean = false,      // false = daily habit, true = weekly-target habit
    val weeklyTarget: Int = 0,        // sessions per week when weekly = true
    val sortOrder: Int = 0
)

// One row == that habit marked done on that day (absence == not done).
@Entity(
    tableName = "habit_logs",
    indices = [Index(value = ["habitId", "epochDay"], unique = true)]
)
data class HabitLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val habitId: Int,
    val epochDay: Long
)

@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String,
    val text: String,
    val done: Boolean = false,
    val sortOrder: Int = 0
)

@Entity(tableName = "journal")
data class JournalEntry(
    @PrimaryKey val epochDay: Long,
    val wentWell: String = "",
    val improve: String = "",
    val priorities: String = "",
    val mood: Int = 3                 // 1..5
)

@Entity(tableName = "finance")
data class FinanceEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val epochDay: Long,
    val income: Boolean,             // true = income, false = expense
    val category: String,
    val amount: Double,
    val note: String = ""
)

@Entity(tableName = "workouts")
data class WorkoutEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val epochDay: Long,
    val exercise: String,
    val sets: Int,
    val reps: Int,
    val weight: Double
)

@Entity(tableName = "bodyweight")
data class BodyWeight(
    @PrimaryKey val epochDay: Long,
    val kg: Double
)

@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val semester: Int,               // 2 or 3
    val name: String,
    val credits: Int = 3,
    val cat1: Double = 0.0,           // out of 50 (your scale; display only)
    val cat2: Double = 0.0,
    val fat: Double = 0.0,            // out of 100
    val assignment: Double = 0.0,     // out of 100
    val attendance: Double = 0.0      // percent
)

@Entity(tableName = "skills")
data class Skill(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val hours: Double = 0.0,
    val topics: Int = 0,
    val projects: Int = 0,
    val milestone: String = "",
    val progress: Int = 0            // 0..100
)
