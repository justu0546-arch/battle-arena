package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ArenaNotification
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.arenaDataStore by preferencesDataStore(name = "battle_arena_prefs")

class ThemePreferences(private val context: Context) {
    private val keyDarkTheme = booleanPreferencesKey("dark_theme")
    private val keyNotifPromptShown = booleanPreferencesKey("notif_prompt_shown")
    private val keyNotifEnabled = booleanPreferencesKey("notif_enabled_local")
    private val keyNotifBaselineUid = stringPreferencesKey("notif_baseline_uid")
    private val keySeenNotifIds = stringSetPreferencesKey("seen_notif_ids")
    private val keyAppLanguage = stringPreferencesKey("app_language")

    val isDarkTheme: Flow<Boolean> = context.arenaDataStore.data.map { prefs ->
        prefs[keyDarkTheme] ?: true
    }

    val appLanguage: Flow<ArenaLanguage> = context.arenaDataStore.data.map { prefs ->
        ArenaLanguage.fromCode(prefs[keyAppLanguage])
    }

    val notifPromptShown: Flow<Boolean> = context.arenaDataStore.data.map { prefs ->
        prefs[keyNotifPromptShown] ?: false
    }

    val notificationsEnabled: Flow<Boolean> = context.arenaDataStore.data.map { prefs ->
        prefs[keyNotifEnabled] ?: false
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.arenaDataStore.edit { it[keyDarkTheme] = enabled }
    }

    suspend fun setAppLanguage(language: ArenaLanguage) {
        context.arenaDataStore.edit { it[keyAppLanguage] = language.code }
    }

    suspend fun markNotifPromptShown() {
        context.arenaDataStore.edit { it[keyNotifPromptShown] = true }
    }

    suspend fun setNotificationsEnabledLocal(enabled: Boolean) {
        context.arenaDataStore.edit { it[keyNotifEnabled] = enabled }
    }

    suspend fun isNotificationsEnabledLocal(): Boolean =
        context.arenaDataStore.data.map { it[keyNotifEnabled] ?: false }.first()

    /**
     * Atomically deduplicates incoming notifications across BOTH foreground UI and
     * background WorkManager process restarts.
     *
     * On a fresh account/device baseline, existing historical notifications are marked seen
     * without spamming; every subsequent unseen alert is returned exactly once.
     */
    suspend fun filterAndMarkUnseenNotifications(
        userId: String,
        items: List<ArenaNotification>,
        canNotify: Boolean,
    ): List<ArenaNotification> {
        if (userId.isBlank() || items.isEmpty()) return emptyList()
        val validItems = items.filter { it.id.isNotBlank() }
        if (validItems.isEmpty()) return emptyList()

        val unseenResult = mutableListOf<ArenaNotification>()
        context.arenaDataStore.edit { prefs ->
            val baselineUid = prefs[keyNotifBaselineUid]
            if (baselineUid != userId) {
                prefs[keyNotifBaselineUid] = userId
                prefs[keySeenNotifIds] = validItems.take(200).map { it.id }.toSet()
                return@edit
            }

            val existing = prefs[keySeenNotifIds].orEmpty()
            val newlyArrived = validItems.filter { it.id !in existing }
            if (newlyArrived.isEmpty()) return@edit

            val merged = (validItems.map { it.id } + existing).distinct().take(200).toSet()
            prefs[keySeenNotifIds] = merged
            if (canNotify) {
                unseenResult.addAll(newlyArrived)
            }
        }
        return unseenResult
    }
}
