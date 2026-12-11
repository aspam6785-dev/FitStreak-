package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.fitStreakDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "fitstreak_preferences"
)

class PreferencesDataStore(private val context: Context) {

    val weeklyGoalMinutes: Flow<Int> = context.fitStreakDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            (prefs[WEEKLY_GOAL_KEY] ?: DEFAULT_WEEKLY_GOAL).coerceIn(30, 3000)
        }

    /**
     * Persists unlocked achievement badge IDs mapped to their unlock ISO date ("badgeId:YYYY-MM-DD").
     */
    val unlockedBadgesMap: Flow<Map<String, String>> = context.fitStreakDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val rawSet = prefs[UNLOCKED_BADGES_KEY] ?: emptySet()
            rawSet.mapNotNull { entry ->
                val parts = entry.split(":", limit = 2)
                if (parts.size == 2 && parts[0].isNotBlank()) parts[0] to parts[1] else null
            }.toMap()
        }

    suspend fun setWeeklyGoalMinutes(minutes: Int) {
        val safeMinutes = minutes.coerceIn(30, 3000)
        context.fitStreakDataStore.edit { prefs ->
            prefs[WEEKLY_GOAL_KEY] = safeMinutes
        }
    }

    suspend fun persistUnlockedBadges(newlyUnlocked: Map<String, String>) {
        if (newlyUnlocked.isEmpty()) return
        context.fitStreakDataStore.edit { prefs ->
            val existing = prefs[UNLOCKED_BADGES_KEY]?.toMutableSet() ?: mutableSetOf()
            val existingIds = existing.map { it.substringBefore(":") }.toSet()
            newlyUnlocked.forEach { (id, dateIso) ->
                if (!existingIds.contains(id)) {
                    existing.add("$id:$dateIso")
                }
            }
            prefs[UNLOCKED_BADGES_KEY] = existing
        }
    }

    suspend fun clearPersistedBadges() {
        context.fitStreakDataStore.edit { prefs ->
            prefs.remove(UNLOCKED_BADGES_KEY)
        }
    }

    suspend fun resetDefaults() {
        context.fitStreakDataStore.edit { prefs ->
            prefs[WEEKLY_GOAL_KEY] = DEFAULT_WEEKLY_GOAL
            prefs.remove(UNLOCKED_BADGES_KEY)
        }
    }

    companion object {
        const val DEFAULT_WEEKLY_GOAL = 300
        private val WEEKLY_GOAL_KEY = intPreferencesKey("weekly_goal_minutes")
        private val UNLOCKED_BADGES_KEY = stringSetPreferencesKey("unlocked_badges_set")
    }
}
