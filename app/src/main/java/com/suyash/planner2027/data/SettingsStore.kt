package com.suyash.planner2027.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

data class Settings(
    val themeMode: Int = 0,        // 0 = system, 1 = light, 2 = dark
    val remindersOn: Boolean = true,
    val reminderHour: Int = 20,    // 24h
    val weeklyReviewOn: Boolean = true
)

class SettingsStore(private val context: Context) {
    private val THEME = intPreferencesKey("theme_mode")
    private val REMIND = booleanPreferencesKey("reminders_on")
    private val HOUR = intPreferencesKey("reminder_hour")
    private val WEEKLY = booleanPreferencesKey("weekly_review_on")

    val settings: Flow<Settings> = context.dataStore.data.map { p ->
        Settings(
            themeMode = p[THEME] ?: 0,
            remindersOn = p[REMIND] ?: true,
            reminderHour = p[HOUR] ?: 20,
            weeklyReviewOn = p[WEEKLY] ?: true
        )
    }

    suspend fun setTheme(v: Int) { context.dataStore.edit { it[THEME] = v } }
    suspend fun setReminders(v: Boolean) { context.dataStore.edit { it[REMIND] = v } }
    suspend fun setReminderHour(v: Int) { context.dataStore.edit { it[HOUR] = v } }
    suspend fun setWeeklyReview(v: Boolean) { context.dataStore.edit { it[WEEKLY] = v } }
}
