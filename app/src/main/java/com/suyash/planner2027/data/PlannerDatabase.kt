package com.suyash.planner2027.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Habit::class, HabitLog::class, Goal::class, JournalEntry::class,
        FinanceEntry::class, WorkoutEntry::class, BodyWeight::class,
        Subject::class, Skill::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PlannerDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun goalDao(): GoalDao
    abstract fun journalDao(): JournalDao
    abstract fun financeDao(): FinanceDao
    abstract fun fitnessDao(): FitnessDao
    abstract fun subjectDao(): SubjectDao
    abstract fun skillDao(): SkillDao

    companion object {
        @Volatile private var INSTANCE: PlannerDatabase? = null

        fun get(context: Context): PlannerDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PlannerDatabase::class.java,
                    "planner2027.db"
                ).build().also { INSTANCE = it }
            }
    }
}
