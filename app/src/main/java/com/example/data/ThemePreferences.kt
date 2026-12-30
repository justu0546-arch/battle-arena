package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.arenaDataStore by preferencesDataStore(name = "battle_arena_prefs")

class ThemePreferences(private val context: Context) {
    private val keyDarkTheme = booleanPreferencesKey("dark_theme")
    private val keyNotifPromptShown = booleanPreferencesKey("notif_prompt_shown")

    val isDarkTheme: Flow<Boolean> = context.arenaDataStore.data.map { prefs ->
        prefs[keyDarkTheme] ?: true
    }

    val notifPromptShown: Flow<Boolean> = context.arenaDataStore.data.map { prefs ->
        prefs[keyNotifPromptShown] ?: false
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.arenaDataStore.edit { it[keyDarkTheme] = enabled }
    }

    suspend fun markNotifPromptShown() {
        context.arenaDataStore.edit { it[keyNotifPromptShown] = true }
    }
}
