package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.PausaPreferences
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pausaDataStore: DataStore<Preferences> by preferencesDataStore(name = "pausa_preferences")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val WORK_MINUTES = intPreferencesKey("work_minutes")
        val SHORT_BREAK_MINUTES = intPreferencesKey("short_break_minutes")
        val LONG_BREAK_MINUTES = intPreferencesKey("long_break_minutes")
        val DAILY_GOAL = intPreferencesKey("daily_goal_sessions")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val AUTO_START_BREAK = booleanPreferencesKey("auto_start_break")
    }

    val preferencesFlow: Flow<PausaPreferences> = context.pausaDataStore.data.map { prefs ->
        PausaPreferences(
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            workMinutes = (prefs[Keys.WORK_MINUTES] ?: 25).coerceIn(5, 90),
            shortBreakMinutes = (prefs[Keys.SHORT_BREAK_MINUTES] ?: 5).coerceIn(1, 30),
            longBreakMinutes = (prefs[Keys.LONG_BREAK_MINUTES] ?: 15).coerceIn(5, 60),
            dailyGoalSessions = (prefs[Keys.DAILY_GOAL] ?: 4).coerceIn(1, 12),
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            autoStartBreak = prefs[Keys.AUTO_START_BREAK] ?: false,
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.pausaDataStore.edit { it[Keys.THEME_MODE] = mode.storageKey }
    }

    suspend fun setWorkMinutes(minutes: Int) {
        context.pausaDataStore.edit { it[Keys.WORK_MINUTES] = minutes.coerceIn(5, 90) }
    }

    suspend fun setShortBreakMinutes(minutes: Int) {
        context.pausaDataStore.edit { it[Keys.SHORT_BREAK_MINUTES] = minutes.coerceIn(1, 30) }
    }

    suspend fun setLongBreakMinutes(minutes: Int) {
        context.pausaDataStore.edit { it[Keys.LONG_BREAK_MINUTES] = minutes.coerceIn(5, 60) }
    }

    suspend fun setDailyGoal(goal: Int) {
        context.pausaDataStore.edit { it[Keys.DAILY_GOAL] = goal.coerceIn(1, 12) }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.pausaDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.pausaDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setAutoStartBreak(enabled: Boolean) {
        context.pausaDataStore.edit { it[Keys.AUTO_START_BREAK] = enabled }
    }
}
