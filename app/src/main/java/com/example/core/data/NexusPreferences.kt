package com.example.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode(val label: String, val subtitle: String) {
    SYSTEM("System", "Matches device theme"),
    LIGHT("Light", "Bright airy workspace"),
    DARK("Dark", "Cosmic indigo studio")
}

private val Context.nexusDataStore: DataStore<Preferences> by preferencesDataStore(name = "nexuslab_prefs")

class NexusPreferences(private val context: Context) {
    private val keyThemeMode = stringPreferencesKey("theme_mode")
    private val keyActiveCommunityId = stringPreferencesKey("active_community_id")
    private val keyIsUnlocked = booleanPreferencesKey("invite_gate_unlocked")

    val themeModeFlow: Flow<ThemeMode> = context.nexusDataStore.data.map { prefs ->
        when (prefs[keyThemeMode]) {
            ThemeMode.LIGHT.name -> ThemeMode.LIGHT
            ThemeMode.DARK.name -> ThemeMode.DARK
            else -> ThemeMode.SYSTEM
        }
    }

    val activeCommunityIdFlow: Flow<String> = context.nexusDataStore.data.map { prefs ->
        prefs[keyActiveCommunityId] ?: NexusSeedData.COMMUNITY_PRIMARY_ID
    }

    val isUnlockedFlow: Flow<Boolean> = context.nexusDataStore.data.map { prefs ->
        prefs[keyIsUnlocked] ?: true
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.nexusDataStore.edit { it[keyThemeMode] = mode.name }
    }

    suspend fun setActiveCommunityId(communityId: String) {
        context.nexusDataStore.edit { it[keyActiveCommunityId] = communityId }
    }

    suspend fun setUnlocked(unlocked: Boolean) {
        context.nexusDataStore.edit { it[keyIsUnlocked] = unlocked }
    }
}
