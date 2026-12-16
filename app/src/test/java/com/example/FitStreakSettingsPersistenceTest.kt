package com.example

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.data.PreferencesDataStore
import com.example.model.AccentColorOption
import com.example.model.ActivityCategory
import com.example.model.FitStreakSettings
import com.example.model.ThemeMode
import com.example.model.WeekStartDay
import com.example.notifications.FitStreakReminderScheduler
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.DarkDeepBlackNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.LightSlateBg
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.buildFitStreakPalette
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class FitStreakSettingsPersistenceTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `default settings match cosmic navy purple and safe defaults`() {
        val defaults = FitStreakSettings()
        assertEquals(ThemeMode.DARK, defaults.themeMode)
        assertEquals(AccentColorOption.PURPLE, defaults.accentColor)
        assertFalse(defaults.dailyReminderEnabled)
        assertEquals(18, defaults.reminderHour)
        assertEquals(0, defaults.reminderMinute)
        assertTrue(defaults.inactivityAlertsEnabled)
        assertTrue(defaults.weeklyProgressNotificationsEnabled)
        assertTrue(defaults.hapticFeedbackEnabled)
        assertTrue(defaults.animationsEnabled)
        assertFalse(defaults.reducedMotionEnabled)
        assertFalse(defaults.soundEffectsEnabled)
        assertEquals(ActivityCategory.WALKING, defaults.defaultActivityCategory)
        assertEquals(4, defaults.defaultEnergyRating)
        assertEquals(ActivityCategory.RUNNING, defaults.preferredActivityCategory)
        assertEquals(WeekStartDay.MONDAY, defaults.weekStartDay)
    }

    @Test
    fun `datastore persists all settings across simulated restart`() = runBlocking {
        val prefsFile = File(tempFolder.newFolder(), "fitstreak_preferences.preferences_pb")

        // Session 1: mutate every setting and unlocked badge
        val job1 = SupervisorJob()
        val scope1 = CoroutineScope(Dispatchers.IO + job1)
        val rawStore1 = PreferenceDataStoreFactory.create(
            scope = scope1,
            produceFile = { prefsFile }
        )
        val prefs1 = PreferencesDataStore(rawStore1)

        prefs1.setWeeklyGoalMinutes(450)
        prefs1.setThemeMode(ThemeMode.LIGHT)
        prefs1.setAccentColor(AccentColorOption.CYAN)
        prefs1.setDailyReminderEnabled(true)
        prefs1.setReminderTime(7, 45)
        prefs1.setInactivityAlertsEnabled(false)
        prefs1.setWeeklyProgressNotificationsEnabled(false)
        prefs1.setHapticFeedbackEnabled(false)
        prefs1.setAnimationsEnabled(false)
        prefs1.setReducedMotionEnabled(true)
        prefs1.setSoundEffectsEnabled(true)
        prefs1.setDefaultActivityCategory(ActivityCategory.CYCLING)
        prefs1.setDefaultEnergyRating(5)
        prefs1.setPreferredActivityCategory(ActivityCategory.YOGA)
        prefs1.setWeekStartDay(WeekStartDay.SUNDAY)
        prefs1.persistUnlockedBadges(mapOf("first_activity" to "2026-12-10"))

        val beforeRestart = prefs1.settingsFlow.first()
        assertEquals(ThemeMode.LIGHT, beforeRestart.themeMode)
        job1.cancelAndJoin()

        // Session 2: reopen same DataStore file cleanly
        val job2 = SupervisorJob()
        val scope2 = CoroutineScope(Dispatchers.IO + job2)
        val rawStore2 = PreferenceDataStoreFactory.create(
            scope = scope2,
            produceFile = { prefsFile }
        )
        val prefs2 = PreferencesDataStore(rawStore2)

        val persistedGoal = prefs2.weeklyGoalMinutes.first()
        val persistedBadges = prefs2.unlockedBadgesMap.first()
        val persisted = prefs2.settingsFlow.first()

        assertEquals(450, persistedGoal)
        assertEquals("2026-12-10", persistedBadges["first_activity"])
        assertEquals(ThemeMode.LIGHT, persisted.themeMode)
        assertEquals(AccentColorOption.CYAN, persisted.accentColor)
        assertTrue(persisted.dailyReminderEnabled)
        assertEquals(7, persisted.reminderHour)
        assertEquals(45, persisted.reminderMinute)
        assertFalse(persisted.inactivityAlertsEnabled)
        assertFalse(persisted.weeklyProgressNotificationsEnabled)
        assertFalse(persisted.hapticFeedbackEnabled)
        assertFalse(persisted.animationsEnabled)
        assertTrue(persisted.reducedMotionEnabled)
        assertTrue(persisted.soundEffectsEnabled)
        assertEquals(ActivityCategory.CYCLING, persisted.defaultActivityCategory)
        assertEquals(5, persisted.defaultEnergyRating)
        assertEquals(ActivityCategory.YOGA, persisted.preferredActivityCategory)
        assertEquals(WeekStartDay.SUNDAY, persisted.weekStartDay)

        job2.cancelAndJoin()
    }

    @Test
    fun `resetPreferencesKeepBadges restores defaults while preserving earned badges`() = runBlocking {
        val prefsFile = File(tempFolder.newFolder(), "fitstreak_reset.preferences_pb")
        val job = SupervisorJob()
        val scope = CoroutineScope(Dispatchers.IO + job)
        val rawStore = PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { prefsFile }
        )
        val prefs = PreferencesDataStore(rawStore)

        prefs.setThemeMode(ThemeMode.SYSTEM)
        prefs.setAccentColor(AccentColorOption.BLUE)
        prefs.setWeeklyGoalMinutes(600)
        prefs.setSoundEffectsEnabled(true)
        prefs.setDefaultEnergyRating(2)
        prefs.persistUnlockedBadges(mapOf("streak_3" to "2026-12-12"))

        prefs.resetPreferencesKeepBadges()

        val restored = prefs.settingsFlow.first()
        assertEquals(FitStreakSettings(), restored)
        assertEquals(PreferencesDataStore.DEFAULT_WEEKLY_GOAL, prefs.weeklyGoalMinutes.first())
        assertEquals("2026-12-12", prefs.unlockedBadgesMap.first()["streak_3"])

        prefs.resetDefaults()
        assertTrue(prefs.unlockedBadgesMap.first().isEmpty())
        assertEquals(PreferencesDataStore.DEFAULT_WEEKLY_GOAL, prefs.weeklyGoalMinutes.first())

        job.cancelAndJoin()
    }

    @Test
    fun `weekly goal and energy rating clamp out of range inputs safely`() = runBlocking {
        val prefsFile = File(tempFolder.newFolder(), "fitstreak_clamp.preferences_pb")
        val job = SupervisorJob()
        val scope = CoroutineScope(Dispatchers.IO + job)
        val rawStore = PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { prefsFile }
        )
        val prefs = PreferencesDataStore(rawStore)

        prefs.setWeeklyGoalMinutes(5)
        assertEquals(30, prefs.weeklyGoalMinutes.first())
        prefs.setWeeklyGoalMinutes(9999)
        assertEquals(3000, prefs.weeklyGoalMinutes.first())

        prefs.setDefaultEnergyRating(0)
        assertEquals(1, prefs.settingsFlow.first().defaultEnergyRating)
        prefs.setDefaultEnergyRating(9)
        assertEquals(5, prefs.settingsFlow.first().defaultEnergyRating)

        prefs.setReminderTime(-3, 75)
        val settings = prefs.settingsFlow.first()
        assertEquals(0, settings.reminderHour)
        assertEquals(59, settings.reminderMinute)

        job.cancelAndJoin()
    }

    @Test
    fun `reminder time formatting produces clean 12-hour labels`() {
        assertEquals("12:00 AM", FitStreakReminderScheduler.formatReminderTime(0, 0))
        assertEquals("7:05 AM", FitStreakReminderScheduler.formatReminderTime(7, 5))
        assertEquals("12:30 PM", FitStreakReminderScheduler.formatReminderTime(12, 30))
        assertEquals("6:00 PM", FitStreakReminderScheduler.formatReminderTime(18, 0))
        assertEquals("11:59 PM", FitStreakReminderScheduler.formatReminderTime(23, 59))
    }

    @Test
    fun `palette builder resolves dark light and accent colors accurately`() {
        val darkPurple = buildFitStreakPalette(isDark = true, accentOption = AccentColorOption.PURPLE)
        assertTrue(darkPurple.isDark)
        assertEquals(DarkDeepBlackNavy, darkPurple.backgroundBase)
        assertEquals(PurplePrimary, darkPurple.accentPrimary)

        val lightBlue = buildFitStreakPalette(isDark = false, accentOption = AccentColorOption.BLUE)
        assertFalse(lightBlue.isDark)
        assertEquals(LightSlateBg, lightBlue.backgroundBase)
        assertEquals(ElectricBlue, lightBlue.accentPrimary)

        val darkCyan = buildFitStreakPalette(isDark = true, accentOption = AccentColorOption.CYAN)
        assertEquals(CyanElectric, darkCyan.accentPrimary)
    }
}
