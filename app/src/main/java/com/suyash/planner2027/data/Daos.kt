package com.suyash.planner2027.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits ORDER BY sortOrder, id")
    fun all(): Flow<List<Habit>>

    @Query("SELECT COUNT(*) FROM habits")
    suspend fun count(): Int

    @Insert suspend fun insert(h: Habit)
    @Update suspend fun update(h: Habit)
    @Delete suspend fun delete(h: Habit)

    @Query("SELECT * FROM habit_logs WHERE epochDay >= :from")
    fun logsSince(from: Long): Flow<List<HabitLog>>

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId AND epochDay = :day LIMIT 1")
    suspend fun logFor(habitId: Int, day: Long): HabitLog?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addLog(log: HabitLog)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId AND epochDay = :day")
    suspend fun removeLog(habitId: Int, day: Long)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId")
    suspend fun clearLogs(habitId: Int)
}

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals ORDER BY sortOrder, id")
    fun all(): Flow<List<Goal>>
    @Query("SELECT COUNT(*) FROM goals")
    suspend fun count(): Int
    @Insert suspend fun insert(g: Goal)
    @Update suspend fun update(g: Goal)
    @Delete suspend fun delete(g: Goal)
}

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal ORDER BY epochDay DESC")
    fun all(): Flow<List<JournalEntry>>
    @Query("SELECT * FROM journal WHERE epochDay = :day LIMIT 1")
    suspend fun forDay(day: Long): JournalEntry?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(e: JournalEntry)
}

@Dao
interface FinanceDao {
    @Query("SELECT * FROM finance ORDER BY epochDay DESC, id DESC")
    fun all(): Flow<List<FinanceEntry>>
    @Insert suspend fun insert(e: FinanceEntry)
    @Delete suspend fun delete(e: FinanceEntry)
}

@Dao
interface FitnessDao {
    @Query("SELECT * FROM workouts ORDER BY epochDay DESC, id DESC")
    fun workouts(): Flow<List<WorkoutEntry>>
    @Insert suspend fun insertWorkout(e: WorkoutEntry)
    @Delete suspend fun deleteWorkout(e: WorkoutEntry)

    @Query("SELECT * FROM bodyweight ORDER BY epochDay")
    fun bodyWeights(): Flow<List<BodyWeight>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBodyWeight(b: BodyWeight)
}

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects ORDER BY semester, id")
    fun all(): Flow<List<Subject>>
    @Insert suspend fun insert(s: Subject)
    @Update suspend fun update(s: Subject)
    @Delete suspend fun delete(s: Subject)
}

@Dao
interface SkillDao {
    @Query("SELECT * FROM skills ORDER BY id")
    fun all(): Flow<List<Skill>>
    @Query("SELECT COUNT(*) FROM skills")
    suspend fun count(): Int
    @Insert suspend fun insert(s: Skill)
    @Update suspend fun update(s: Skill)
    @Delete suspend fun delete(s: Skill)
}
