package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AccentColorOption
import com.example.model.ActivityCategory
import com.example.model.AiPreferences
import com.example.model.FitStreakSettings
import com.example.model.GamificationPreferences
import com.example.model.ThemeMode
import com.example.model.WeekStartDay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.fitStreakDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "fitstreak_preferences"
)

class PreferencesDataStore(
    private val dataStore: DataStore<Preferences>
) {
    constructor(context: Context) : this(context.fitStreakDataStore)

    private val safeData: Flow<Preferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }

    val weeklyGoalMinutes: Flow<Int> = safeData.map { prefs ->
        (prefs[WEEKLY_GOAL_KEY] ?: DEFAULT_WEEKLY_GOAL).coerceIn(30, 3000)
    }

    /**
     * Persists unlocked achievement badge IDs mapped to their unlock ISO date ("badgeId:YYYY-MM-DD").
     */
    val unlockedBadgesMap: Flow<Map<String, String>> = safeData.map { prefs ->
        val rawSet = prefs[UNLOCKED_BADGES_KEY] ?: emptySet()
        rawSet.mapNotNull { entry ->
            val parts = entry.split(":", limit = 2)
            if (parts.size == 2 && parts[0].isNotBlank()) parts[0] to parts[1] else null
        }.toMap()
    }

    val settingsFlow: Flow<FitStreakSettings> = safeData.map { prefs ->
        FitStreakSettings(
            themeMode = ThemeMode.fromName(prefs[THEME_MODE_KEY]),
            accentColor = AccentColorOption.fromName(prefs[ACCENT_COLOR_KEY]),
            dailyReminderEnabled = prefs[DAILY_REMINDER_ENABLED_KEY] ?: false,
            reminderHour = (prefs[REMINDER_HOUR_KEY] ?: 18).coerceIn(0, 23),
            reminderMinute = (prefs[REMINDER_MINUTE_KEY] ?: 0).coerceIn(0, 59),
            inactivityAlertsEnabled = prefs[INACTIVITY_ALERTS_ENABLED_KEY] ?: true,
            weeklyProgressNotificationsEnabled = prefs[WEEKLY_PROGRESS_NOTIF_KEY] ?: true,
            hapticFeedbackEnabled = prefs[HAPTIC_FEEDBACK_KEY] ?: true,
            animationsEnabled = prefs[ANIMATIONS_ENABLED_KEY] ?: true,
            reducedMotionEnabled = prefs[REDUCED_MOTION_KEY] ?: false,
            soundEffectsEnabled = prefs[SOUND_EFFECTS_KEY] ?: false,
            defaultActivityCategory = prefs[DEFAULT_CATEGORY_KEY]?.let { ActivityCategory.fromName(it) }
                ?: ActivityCategory.WALKING,
            defaultEnergyRating = (prefs[DEFAULT_ENERGY_KEY] ?: 4).coerceIn(1, 5),
            preferredActivityCategory = prefs[PREFERRED_CATEGORY_KEY]?.let { ActivityCategory.fromName(it) }
                ?: ActivityCategory.RUNNING,
            weekStartDay = WeekStartDay.fromName(prefs[WEEK_START_DAY_KEY])
        )
    }

    val gamificationPrefsFlow: Flow<GamificationPreferences> = safeData.map { prefs ->
        GamificationPreferences(
            dailyWaterGoalMl = (prefs[DAILY_WATER_GOAL_ML_KEY] ?: DEFAULT_WATER_GOAL_ML).coerceIn(500, 6000),
            dailyStepTarget = (prefs[DAILY_STEP_TARGET_KEY] ?: DEFAULT_STEP_TARGET).coerceIn(1000, 30000),
            appEngagementDates = prefs[APP_ENGAGEMENT_DATES_KEY] ?: emptySet(),
            exploredRoutes = prefs[EXPLORED_ROUTES_KEY] ?: emptySet(),
            claimedBadges = prefs[CLAIMED_BADGES_KEY] ?: emptySet()
        )
    }

    val aiPrefsFlow: Flow<AiPreferences> = safeData.map { prefs ->
        AiPreferences(
            voiceInputEnabled = prefs[AI_VOICE_INPUT_ENABLED_KEY] ?: true,
            personalizedContextEnabled = prefs[AI_PERSONALIZED_CONTEXT_ENABLED_KEY] ?: true
        )
    }

    suspend fun setWeeklyGoalMinutes(minutes: Int) {
        val safeMinutes = minutes.coerceIn(30, 3000)
        dataStore.edit { prefs ->
            prefs[WEEKLY_GOAL_KEY] = safeMinutes
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { prefs -> prefs[THEME_MODE_KEY] = mode.name }
    }

    suspend fun setAccentColor(option: AccentColorOption) {
        dataStore.edit { prefs -> prefs[ACCENT_COLOR_KEY] = option.name }
    }

    suspend fun setDailyReminderEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[DAILY_REMINDER_ENABLED_KEY] = enabled }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        dataStore.edit { prefs ->
            prefs[REMINDER_HOUR_KEY] = hour.coerceIn(0, 23)
            prefs[REMINDER_MINUTE_KEY] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setInactivityAlertsEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[INACTIVITY_ALERTS_ENABLED_KEY] = enabled }
    }

    suspend fun setWeeklyProgressNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[WEEKLY_PROGRESS_NOTIF_KEY] = enabled }
    }

    suspend fun setHapticFeedbackEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[HAPTIC_FEEDBACK_KEY] = enabled }
    }

    suspend fun setAnimationsEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[ANIMATIONS_ENABLED_KEY] = enabled }
    }

    suspend fun setReducedMotionEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[REDUCED_MOTION_KEY] = enabled }
    }

    suspend fun setSoundEffectsEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[SOUND_EFFECTS_KEY] = enabled }
    }

    suspend fun setDefaultActivityCategory(category: ActivityCategory) {
        dataStore.edit { prefs -> prefs[DEFAULT_CATEGORY_KEY] = category.name }
    }

    suspend fun setDefaultEnergyRating(rating: Int) {
        dataStore.edit { prefs -> prefs[DEFAULT_ENERGY_KEY] = rating.coerceIn(1, 5) }
    }

    suspend fun setPreferredActivityCategory(category: ActivityCategory) {
        dataStore.edit { prefs -> prefs[PREFERRED_CATEGORY_KEY] = category.name }
    }

    suspend fun setWeekStartDay(day: WeekStartDay) {
        dataStore.edit { prefs -> prefs[WEEK_START_DAY_KEY] = day.name }
    }

    suspend fun setAiVoiceInputEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[AI_VOICE_INPUT_ENABLED_KEY] = enabled }
    }

    suspend fun setAiPersonalizedContextEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[AI_PERSONALIZED_CONTEXT_ENABLED_KEY] = enabled }
    }

    suspend fun setDailyWaterGoalMl(goalMl: Int) {
        val safeGoal = goalMl.coerceIn(500, 6000)
        dataStore.edit { prefs -> prefs[DAILY_WATER_GOAL_ML_KEY] = safeGoal }
    }

    suspend fun setDailyStepTarget(targetSteps: Int) {
        val safeTarget = targetSteps.coerceIn(1000, 30000)
        dataStore.edit { prefs -> prefs[DAILY_STEP_TARGET_KEY] = safeTarget }
    }

    suspend fun recordAppEngagementDate(dateIso: String) {
        if (dateIso.isBlank()) return
        dataStore.edit { prefs ->
            val current = prefs[APP_ENGAGEMENT_DATES_KEY] ?: emptySet()
            if (!current.contains(dateIso)) {
                prefs[APP_ENGAGEMENT_DATES_KEY] = current + dateIso
            }
        }
    }

    suspend fun recordExploredRoute(route: String) {
        if (route.isBlank()) return
        dataStore.edit { prefs ->
            val current = prefs[EXPLORED_ROUTES_KEY] ?: emptySet()
            if (!current.contains(route)) {
                prefs[EXPLORED_ROUTES_KEY] = current + route
            }
        }
    }

    suspend fun markBadgeClaimed(badgeId: String) {
        if (badgeId.isBlank()) return
        dataStore.edit { prefs ->
            val current = prefs[CLAIMED_BADGES_KEY] ?: emptySet()
            if (!current.contains(badgeId)) {
                prefs[CLAIMED_BADGES_KEY] = current + badgeId
            }
        }
    }

    suspend fun persistUnlockedBadges(newlyUnlocked: Map<String, String>) {
        if (newlyUnlocked.isEmpty()) return
        dataStore.edit { prefs ->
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
        dataStore.edit { prefs ->
            prefs.remove(UNLOCKED_BADGES_KEY)
            prefs.remove(CLAIMED_BADGES_KEY)
        }
    }

    suspend fun resetPreferencesKeepBadges() {
        dataStore.edit { prefs ->
            val badges = prefs[UNLOCKED_BADGES_KEY]
            val claimed = prefs[CLAIMED_BADGES_KEY]
            val engagementDates = prefs[APP_ENGAGEMENT_DATES_KEY]
            val exploredRoutes = prefs[EXPLORED_ROUTES_KEY]
            prefs.clear()
            prefs[WEEKLY_GOAL_KEY] = DEFAULT_WEEKLY_GOAL
            if (badges != null) {
                prefs[UNLOCKED_BADGES_KEY] = badges
            }
            if (claimed != null) {
                prefs[CLAIMED_BADGES_KEY] = claimed
            }
            if (engagementDates != null) {
                prefs[APP_ENGAGEMENT_DATES_KEY] = engagementDates
            }
            if (exploredRoutes != null) {
                prefs[EXPLORED_ROUTES_KEY] = exploredRoutes
            }
        }
    }

    suspend fun resetDefaults() {
        dataStore.edit { prefs ->
            prefs.clear()
            prefs[WEEKLY_GOAL_KEY] = DEFAULT_WEEKLY_GOAL
        }
    }

    companion object {
        const val DEFAULT_WEEKLY_GOAL = 300
        const val DEFAULT_WATER_GOAL_ML = 2000
        const val DEFAULT_STEP_TARGET = 6000
        private val WEEKLY_GOAL_KEY = intPreferencesKey("weekly_goal_minutes")
        private val UNLOCKED_BADGES_KEY = stringSetPreferencesKey("unlocked_badges_set")
        private val CLAIMED_BADGES_KEY = stringSetPreferencesKey("claimed_badges_set")
        private val DAILY_WATER_GOAL_ML_KEY = intPreferencesKey("daily_water_goal_ml")
        private val DAILY_STEP_TARGET_KEY = intPreferencesKey("daily_step_target")
        private val APP_ENGAGEMENT_DATES_KEY = stringSetPreferencesKey("app_engagement_dates")
        private val EXPLORED_ROUTES_KEY = stringSetPreferencesKey("explored_routes")
        private val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
        private val ACCENT_COLOR_KEY = stringPreferencesKey("accent_color")
        private val DAILY_REMINDER_ENABLED_KEY = booleanPreferencesKey("daily_reminder_enabled")
        private val REMINDER_HOUR_KEY = intPreferencesKey("reminder_hour")
        private val REMINDER_MINUTE_KEY = intPreferencesKey("reminder_minute")
        private val INACTIVITY_ALERTS_ENABLED_KEY = booleanPreferencesKey("inactivity_alerts_enabled")
        private val WEEKLY_PROGRESS_NOTIF_KEY = booleanPreferencesKey("weekly_progress_notifications")
        private val HAPTIC_FEEDBACK_KEY = booleanPreferencesKey("haptic_feedback_enabled")
        private val ANIMATIONS_ENABLED_KEY = booleanPreferencesKey("animations_enabled")
        private val REDUCED_MOTION_KEY = booleanPreferencesKey("reduced_motion_enabled")
        private val SOUND_EFFECTS_KEY = booleanPreferencesKey("sound_effects_enabled")
        private val DEFAULT_CATEGORY_KEY = stringPreferencesKey("default_activity_category")
        private val DEFAULT_ENERGY_KEY = intPreferencesKey("default_energy_rating")
        private val PREFERRED_CATEGORY_KEY = stringPreferencesKey("preferred_activity_category")
        private val WEEK_START_DAY_KEY = stringPreferencesKey("week_start_day")
        private val AI_VOICE_INPUT_ENABLED_KEY = booleanPreferencesKey("ai_voice_input_enabled")
        private val AI_PERSONALIZED_CONTEXT_ENABLED_KEY = booleanPreferencesKey("ai_personalized_context_enabled")
    }
}
