package com.example

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.data.FitStreakDatabase
import com.example.data.PreferencesDataStore
import com.example.domain.GamificationEngine
import com.example.model.ActivityCategory
import com.example.model.ActivityRecord
import com.example.model.BadgeCategory
import com.example.model.BadgeRarity
import com.example.model.CalendarDate
import com.example.model.GamificationPreferences
import com.example.model.StepLog
import com.example.model.WaterLog
import com.example.model.WeekStartDay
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

class FitStreakGamificationTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val today = CalendarDate(2026, 12, 13)

    private fun record(
        id: Long,
        category: ActivityCategory,
        daysAgo: Int,
        minutes: Int = 30
    ) = ActivityRecord(
        id = id,
        title = "${category.label} #$id",
        category = category,
        date = today.minusDays(daysAgo),
        minutes = minutes,
        energyRating = 4
    )

    @Test
    fun `gamification catalog has 28 unique badges across 6 categories and preserves legacy IDs`() {
        val state = GamificationEngine.computeAchievementsState(
            records = emptyList(),
            waterLogs = emptyList(),
            stepLogs = emptyList(),
            weeklyGoalMinutes = 300,
            today = today
        )

        assertEquals(28, state.badges.size)
        assertEquals(28, state.totalAvailableCount)
        assertEquals(28, state.badges.map { it.id }.toSet().size)
        assertEquals(28, state.badges.map { it.visualType }.toSet().size)

        val byCategory = state.badges.groupBy { it.category }
        assertEquals(5, byCategory[BadgeCategory.CONSISTENCY]?.size)
        assertEquals(5, byCategory[BadgeCategory.EXERCISE]?.size)
        assertEquals(3, byCategory[BadgeCategory.HYDRATION]?.size)
        assertEquals(5, byCategory[BadgeCategory.WALKING]?.size)
        assertEquals(5, byCategory[BadgeCategory.EXPLORER]?.size)
        assertEquals(5, byCategory[BadgeCategory.LEGENDARY]?.size)

        val badgeIds = state.badges.map { it.id }.toSet()
        assertTrue(badgeIds.containsAll(listOf("first_activity", "streak_3", "streak_7", "weekly_goal")))

        // All 4 rarities are represented
        assertEquals(BadgeRarity.entries.toSet(), state.badges.map { it.rarity }.toSet())
        assertEquals(0, state.unlockedCount)
        assertEquals(0, state.totalPoints)
    }

    @Test
    fun `consistency quest unlocks streaks and 100 unique active days`() {
        val records = (0 until 100).map { day ->
            record(id = day.toLong() + 1L, category = ActivityCategory.WALKING, daysAgo = day, minutes = 20)
        }
        val state = GamificationEngine.computeAchievementsState(
            records = records,
            waterLogs = emptyList(),
            stepLogs = emptyList(),
            weeklyGoalMinutes = 300,
            today = today
        )

        val unlockedIds = state.badges.filter { it.isUnlocked }.map { it.id }.toSet()
        assertTrue(
            unlockedIds.containsAll(
                listOf("streak_3", "streak_7", "streak_14", "streak_30", "active_days_100")
            )
        )
        assertEquals(100, state.currentConsistencyStreak)
    }

    @Test
    fun `exercise champion badges unlock from real Room category counts`() {
        val records = listOf(
            record(1, ActivityCategory.CYCLING, 0),
            record(2, ActivityCategory.CYCLING, 1),
            record(3, ActivityCategory.CYCLING, 2),
            record(4, ActivityCategory.RUNNING, 3),
            record(5, ActivityCategory.RUNNING, 4),
            record(6, ActivityCategory.RUNNING, 5),
            record(7, ActivityCategory.GYM, 6),
            record(8, ActivityCategory.GYM, 7),
            record(9, ActivityCategory.GYM, 8),
            record(10, ActivityCategory.GYM, 9),
            record(11, ActivityCategory.GYM, 10),
            record(12, ActivityCategory.YOGA, 11)
        )

        val state = GamificationEngine.computeAchievementsState(
            records = records,
            waterLogs = emptyList(),
            stepLogs = emptyList(),
            weeklyGoalMinutes = 300,
            today = today
        )

        val unlockedIds = state.badges.filter { it.isUnlocked }.map { it.id }.toSet()
        assertTrue(
            unlockedIds.containsAll(
                listOf(
                    "first_activity",
                    "cycling_explorer",
                    "running_explorer",
                    "gym_regular",
                    "multi_activity_champion"
                )
            )
        )
    }

    @Test
    fun `hydration hero respects customizable daily water goal and consecutive streaks`() {
        val waterLogs = (0 until 7).map { daysAgo ->
            WaterLog(id = daysAgo.toLong() + 1L, date = today.minusDays(daysAgo), amountMl = 2500)
        }

        // At custom goal 2500 ml -> 7-day hydration streak achieved
        val metState = GamificationEngine.computeAchievementsState(
            records = emptyList(),
            waterLogs = waterLogs,
            stepLogs = emptyList(),
            weeklyGoalMinutes = 300,
            gamificationPrefs = GamificationPreferences(dailyWaterGoalMl = 2500),
            today = today
        )
        assertTrue(metState.hydrationSummary.isTodayGoalMet)
        assertEquals(7, metState.hydrationSummary.currentHydrationStreak)
        assertTrue(metState.badges.first { it.id == "water_first" }.isUnlocked)
        assertTrue(metState.badges.first { it.id == "water_streak_3" }.isUnlocked)
        assertTrue(metState.badges.first { it.id == "water_streak_7" }.isUnlocked)

        // At higher custom goal 3000 ml -> first log unlocked, streaks not unlocked
        val higherGoalState = GamificationEngine.computeAchievementsState(
            records = emptyList(),
            waterLogs = waterLogs,
            stepLogs = emptyList(),
            weeklyGoalMinutes = 300,
            gamificationPrefs = GamificationPreferences(dailyWaterGoalMl = 3000),
            today = today
        )
        assertFalse(higherGoalState.hydrationSummary.isTodayGoalMet)
        assertTrue(higherGoalState.badges.first { it.id == "water_first" }.isUnlocked)
        assertFalse(higherGoalState.badges.first { it.id == "water_streak_3" }.isUnlocked)
    }

    @Test
    fun `walking explorer unlocks step milestones and 7-day walking consistency`() {
        val walkRecords = listOf(
            record(1, ActivityCategory.WALKING, 0, 25),
            record(2, ActivityCategory.WALKING, 2, 25)
        )
        val stepLogs = listOf(
            StepLog(1, today, 5500),
            StepLog(2, today, 5000), // 10,500 combined today
            StepLog(3, today.minusDays(1), 6500),
            StepLog(4, today.minusDays(3), 6000),
            StepLog(5, today.minusDays(4), 6000),
            StepLog(6, today.minusDays(5), 6200),
            StepLog(7, today.minusDays(6), 6100)
        )

        val state = GamificationEngine.computeAchievementsState(
            records = walkRecords,
            waterLogs = emptyList(),
            stepLogs = stepLogs,
            weeklyGoalMinutes = 300,
            gamificationPrefs = GamificationPreferences(dailyStepTarget = 6000),
            today = today
        )

        val unlockedIds = state.badges.filter { it.isUnlocked }.map { it.id }.toSet()
        assertTrue(
            unlockedIds.containsAll(
                listOf("walking_first", "steps_3k", "steps_6k", "steps_10k", "walking_7_days")
            )
        )
        assertEquals(10500, state.walkingSummary.todaySteps)
    }

    @Test
    fun `explorer and legendary milestones track genuine days, explored sections, and 10 weekly goals`() {
        // Create 10 distinct calendar weeks each reaching >= 150 minutes
        val multiWeekRecords = (0 until 10).map { weekOffset ->
            record(
                id = weekOffset.toLong() + 1L,
                category = ActivityCategory.RUNNING,
                daysAgo = weekOffset * 7,
                minutes = 500 // 10 * 500 = 5,000 lifetime minutes
            )
        }
        val engagementDays = (0 until 30).map { today.minusDays(it).isoString }.toSet()

        val state = GamificationEngine.computeAchievementsState(
            records = multiWeekRecords,
            waterLogs = emptyList(),
            stepLogs = emptyList(),
            weeklyGoalMinutes = 150,
            weekStartDay = WeekStartDay.MONDAY,
            gamificationPrefs = GamificationPreferences(
                appEngagementDates = engagementDays,
                exploredRoutes = GamificationEngine.DEFAULT_APP_ROUTES
            ),
            today = today
        )

        val unlockedIds = state.badges.filter { it.isUnlocked }.map { it.id }.toSet()
        assertTrue(
            unlockedIds.containsAll(
                listOf(
                    "explorer_first_open",
                    "explorer_3_days",
                    "explorer_7_days",
                    "explorer_30_days",
                    "explorer_all_sections",
                    "minutes_500",
                    "minutes_1000",
                    "minutes_5000",
                    "weekly_goal",
                    "weekly_goals_10"
                )
            )
        )
        assertEquals(10, state.completedWeeklyGoalsCount)
    }

    @Test
    fun `persisted badges protect historical unlocks on rest days and avoid duplicate reward claims`() {
        val state = GamificationEngine.computeAchievementsState(
            records = emptyList(), // rest break or cleared non-persisted live streak
            waterLogs = emptyList(),
            stepLogs = emptyList(),
            weeklyGoalMinutes = 300,
            gamificationPrefs = GamificationPreferences(claimedBadges = setOf("streak_3")),
            persistedBadges = mapOf(
                "first_activity" to "2026-12-01",
                "streak_3" to "2026-12-03"
            ),
            today = today
        )

        val firstBadge = state.badges.first { it.id == "first_activity" }
        val streak3Badge = state.badges.first { it.id == "streak_3" }

        assertTrue(firstBadge.isUnlocked)
        assertFalse(firstBadge.isClaimed)
        assertEquals("2026-12-01", firstBadge.unlockedDateIso)

        assertTrue(streak3Badge.isUnlocked)
        assertTrue(streak3Badge.isClaimed)
        assertEquals(listOf("first_activity"), state.unclaimedUnlocked.map { it.id })
    }

    @Test
    fun `editing or deleting non-persisted activities immediately updates badge progress and quests`() {
        val twoRides = listOf(
            record(1, ActivityCategory.CYCLING, 0, 30),
            record(2, ActivityCategory.CYCLING, 1, 30)
        )
        val beforeDelete = GamificationEngine.computeAchievementsState(
            records = twoRides,
            waterLogs = emptyList(),
            stepLogs = emptyList(),
            weeklyGoalMinutes = 300,
            today = today
        )
        assertEquals(2, beforeDelete.badges.first { it.id == "cycling_explorer" }.currentProgress)
        assertTrue(beforeDelete.dailyQuests.first { it.id == "quest_daily_activity" }.isCompleted)

        val afterDeleteToday = GamificationEngine.computeAchievementsState(
            records = listOf(twoRides[1]),
            waterLogs = emptyList(),
            stepLogs = emptyList(),
            weeklyGoalMinutes = 300,
            today = today
        )
        assertEquals(1, afterDeleteToday.badges.first { it.id == "cycling_explorer" }.currentProgress)
        assertFalse(afterDeleteToday.dailyQuests.first { it.id == "quest_daily_activity" }.isCompleted)
    }

    @Test
    fun `datastore persists gamification preferences deduplicates engagement dates and keeps badges on pref reset`() =
        runBlocking {
            val prefsFile = File(tempFolder.newFolder(), "fitstreak_gamification.preferences_pb")

            val job1 = SupervisorJob()
            val scope1 = CoroutineScope(Dispatchers.IO + job1)
            val store1 = PreferencesDataStore(
                PreferenceDataStoreFactory.create(scope = scope1, produceFile = { prefsFile })
            )

            store1.setDailyWaterGoalMl(2800)
            store1.setDailyStepTarget(8500)
            store1.recordAppEngagementDate("2026-12-12")
            store1.recordAppEngagementDate("2026-12-12") // duplicate day ignored
            store1.recordAppEngagementDate("2026-12-13")
            store1.recordExploredRoute("dashboard")
            store1.recordExploredRoute("achievements")
            store1.persistUnlockedBadges(mapOf("water_first" to "2026-12-13"))
            store1.markBadgeClaimed("water_first")
            job1.cancelAndJoin()

            val job2 = SupervisorJob()
            val scope2 = CoroutineScope(Dispatchers.IO + job2)
            val store2 = PreferencesDataStore(
                PreferenceDataStoreFactory.create(scope = scope2, produceFile = { prefsFile })
            )

            val loaded = store2.gamificationPrefsFlow.first()
            assertEquals(2800, loaded.dailyWaterGoalMl)
            assertEquals(8500, loaded.dailyStepTarget)
            assertEquals(setOf("2026-12-12", "2026-12-13"), loaded.appEngagementDates)
            assertEquals(setOf("dashboard", "achievements"), loaded.exploredRoutes)
            assertEquals(setOf("water_first"), loaded.claimedBadges)

            // Reset preferences keeps earned & claimed badges
            store2.resetPreferencesKeepBadges()
            val afterReset = store2.gamificationPrefsFlow.first()
            assertEquals(PreferencesDataStore.DEFAULT_WATER_GOAL_ML, afterReset.dailyWaterGoalMl)
            assertEquals(setOf("water_first"), afterReset.claimedBadges)
            assertEquals("2026-12-13", store2.unlockedBadgesMap.first()["water_first"])

            job2.cancelAndJoin()
        }

    @Test
    fun `room migration 1 to 2 defines water_logs and step_logs tables without altering activities`() {
        assertTrue(FitStreakDatabase.CREATE_WATER_LOGS_SQL.contains("CREATE TABLE IF NOT EXISTS `water_logs`"))
        assertTrue(FitStreakDatabase.CREATE_WATER_LOGS_SQL.contains("`amountMl` INTEGER NOT NULL"))
        assertTrue(FitStreakDatabase.CREATE_STEP_LOGS_SQL.contains("CREATE TABLE IF NOT EXISTS `step_logs`"))
        assertTrue(FitStreakDatabase.CREATE_STEP_LOGS_SQL.contains("`steps` INTEGER NOT NULL"))
        assertEquals(1, FitStreakDatabase.MIGRATION_1_2.startVersion)
        assertEquals(2, FitStreakDatabase.MIGRATION_1_2.endVersion)
    }
}
