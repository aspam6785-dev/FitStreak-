package com.example

import com.example.data.ActivityDao
import com.example.data.ActivityEntity
import com.example.domain.ActivityValidator
import com.example.domain.AlertSeverity
import com.example.domain.CsvExporter
import com.example.domain.FitStreakCalculator
import com.example.domain.HistoryFilterCriteria
import com.example.domain.HistoryFilterEngine
import com.example.domain.ValidationResult
import com.example.domain.WeeklyAchievementStatus
import com.example.model.ActivityCategory
import com.example.model.ActivityRecord
import com.example.model.CalendarDate
import com.example.ui.FitStreakDestination
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class FitStreakQaAuditTest {

    private class FakeInMemoryActivityDao : ActivityDao {
        private val items = MutableStateFlow<List<ActivityEntity>>(emptyList())
        private var nextId = 1L

        override fun observeAll(): Flow<List<ActivityEntity>> = items.map { list ->
            list.sortedWith(
                compareByDescending<ActivityEntity> { it.dateIso }
                    .thenByDescending { it.createdAt }
                    .thenByDescending { it.id }
            )
        }

        override suspend fun insert(entity: ActivityEntity): Long {
            val assignedId = if (entity.id == 0L) nextId++ else entity.id
            val stored = entity.copy(id = assignedId)
            items.value = items.value.filterNot { it.id == assignedId } + stored
            return assignedId
        }

        override suspend fun insertAll(entities: List<ActivityEntity>) {
            entities.forEach { insert(it) }
        }

        override suspend fun update(entity: ActivityEntity) {
            items.value = items.value.map { if (it.id == entity.id) entity else it }
        }

        override suspend fun deleteById(id: Long) {
            items.value = items.value.filterNot { it.id == id }
        }

        override suspend fun deleteSampleOnly() {
            items.value = items.value.filterNot { it.isSample }
        }

        override suspend fun deleteAll() {
            items.value = emptyList()
        }
    }

    // F1 — ADD ACTIVITY
    @Test
    fun `f1 add activity validates required fields, minutes, impossible and future dates, and energy 1 to 5`() {
        val today = CalendarDate(2026, 12, 13)

        // Valid activity
        val valid = ActivityValidator.validate(
            titleInput = "  Morning Tempo Run  ",
            dateInput = "2026-12-13",
            category = ActivityCategory.RUNNING,
            minutesInput = "42",
            energyRating = 5,
            today = today
        )
        assertTrue(valid is ValidationResult.Valid)
        valid as ValidationResult.Valid
        assertEquals("Morning Tempo Run", valid.record.title)
        assertEquals(ActivityCategory.RUNNING, valid.record.category)
        assertEquals(42, valid.record.minutes)
        assertEquals(5, valid.record.energyRating)

        // Reject blank required fields
        val blankFields = ActivityValidator.validate(
            titleInput = "Walk",
            dateInput = "   ",
            category = null,
            minutesInput = "",
            energyRating = 3,
            today = today
        )
        assertTrue(blankFields is ValidationResult.Invalid)
        blankFields as ValidationResult.Invalid
        assertNotNull(blankFields.dateError)
        assertNotNull(blankFields.categoryError)
        assertNotNull(blankFields.minutesError)

        // Reject zero and negative minutes, decimals, and > 1440
        listOf("0", "-1", "-45", "12.5", "abc", "1441").forEach { badMinutes ->
            val res = ActivityValidator.validate(
                titleInput = "Session",
                dateInput = "2026-12-13",
                category = ActivityCategory.WALKING,
                minutesInput = badMinutes,
                energyRating = 4,
                today = today
            )
            assertTrue("Expected $badMinutes to be rejected", res is ValidationResult.Invalid)
            assertNotNull((res as ValidationResult.Invalid).minutesError)
        }

        // Reject impossible dates
        listOf("2026-02-29", "2026-02-30", "2026-04-31", "2026-13-01", "2026-00-10", "2026-12-00", "2026-12-3", "invalid").forEach { badDate ->
            val res = ActivityValidator.validate(
                titleInput = "Session",
                dateInput = badDate,
                category = ActivityCategory.YOGA,
                minutesInput = "20",
                energyRating = 3,
                today = today
            )
            assertTrue("Expected impossible date $badDate to be rejected", res is ValidationResult.Invalid)
            assertNotNull((res as ValidationResult.Invalid).dateError)
        }

        // Reject future date
        val futureRes = ActivityValidator.validate(
            titleInput = "Tomorrow Run",
            dateInput = "2026-12-14",
            category = ActivityCategory.RUNNING,
            minutesInput = "30",
            energyRating = 4,
            today = today
        )
        assertTrue(futureRes is ValidationResult.Invalid)
        assertEquals("Future dates are not allowed.", (futureRes as ValidationResult.Invalid).dateError)

        // Energy rating boundaries: reject 0 and 6, accept 1..5
        listOf(0, 6, -2).forEach { badEnergy ->
            val res = ActivityValidator.validate(
                titleInput = "Energy Bad",
                dateInput = "2026-12-13",
                category = ActivityCategory.GYM,
                minutesInput = "20",
                energyRating = badEnergy,
                today = today
            )
            assertTrue("Expected energy $badEnergy to be rejected", res is ValidationResult.Invalid)
            assertNotNull((res as ValidationResult.Invalid).energyError)
        }
        (1..5).forEach { validEnergy ->
            val res = ActivityValidator.validate(
                titleInput = "Energy Good",
                dateInput = "2026-12-13",
                category = ActivityCategory.GYM,
                minutesInput = "20",
                energyRating = validEnergy,
                today = today
            )
            assertTrue("Expected energy $validEnergy to be valid", res is ValidationResult.Valid)
        }
    }

    // F2 & F3 — ACTIVITY HISTORY ORDERING + EDIT/DELETE RECALCULATION
    @Test
    fun `f2 f3 dao ordering newest-first and edit delete immediately recalculate stats`() = runBlocking {
        val dao = FakeInMemoryActivityDao()
        val today = CalendarDate(2026, 12, 13)

        val olderId = dao.insert(
            ActivityEntity.fromDomain(
                ActivityRecord(title = "Older Walk", category = ActivityCategory.WALKING, date = today.minusDays(2), minutes = 20, energyRating = 3, createdAt = 100L)
            )
        )
        val sameDayEarlyId = dao.insert(
            ActivityEntity.fromDomain(
                ActivityRecord(title = "Morning Run", category = ActivityCategory.RUNNING, date = today, minutes = 30, energyRating = 4, createdAt = 200L)
            )
        )
        val sameDayLateId = dao.insert(
            ActivityEntity.fromDomain(
                ActivityRecord(title = "Evening Yoga", category = ActivityCategory.YOGA, date = today, minutes = 25, energyRating = 5, createdAt = 300L)
            )
        )

        val ordered = dao.observeAll().first().mapNotNull { it.toDomain() }
        assertEquals(listOf(sameDayLateId, sameDayEarlyId, olderId), ordered.map { it.id })

        val initialMetrics = FitStreakCalculator.computeMetrics(ordered, weeklyGoalMinutes = 100, today = today)
        assertEquals(75, initialMetrics.totalWeeklyMinutes)
        assertEquals(25, initialMetrics.remainingMinutes)
        assertEquals(2, initialMetrics.activeDaysLast7Days)

        // Edit Morning Run 30 -> 60 minutes (total becomes 105 >= 100)
        val edited = ordered.first { it.id == sameDayEarlyId }.copy(minutes = 60, category = ActivityCategory.CYCLING)
        dao.update(ActivityEntity.fromDomain(edited))

        val afterEdit = dao.observeAll().first().mapNotNull { it.toDomain() }
        val editedMetrics = FitStreakCalculator.computeMetrics(afterEdit, weeklyGoalMinutes = 100, today = today)
        assertEquals(105, editedMetrics.totalWeeklyMinutes)
        assertEquals(0, editedMetrics.remainingMinutes)
        assertTrue(editedMetrics.isGoalCompleted)
        assertTrue(editedMetrics.smartAlerts.any { it.id == "goal_completed" })

        // Delete Evening Yoga -> total becomes 80, remaining 20
        dao.deleteById(sameDayLateId)
        val afterDelete = dao.observeAll().first().mapNotNull { it.toDomain() }
        val deletedMetrics = FitStreakCalculator.computeMetrics(afterDelete, weeklyGoalMinutes = 100, today = today)
        assertEquals(80, deletedMetrics.totalWeeklyMinutes)
        assertEquals(20, deletedMetrics.remainingMinutes)
        assertFalse(deletedMetrics.isGoalCompleted)
        assertEquals(2, deletedMetrics.recentActivities.size)
    }

    // F4 — SEARCH AND FILTER
    @Test
    fun `f4 search category date range and combined filters work accurately`() {
        val today = CalendarDate(2026, 12, 13)
        val records = listOf(
            ActivityRecord(1L, "Morning Park Run", ActivityCategory.RUNNING, today, 30, 5, createdAt = 400L),
            ActivityRecord(2L, "City Cycling", ActivityCategory.CYCLING, today.minusDays(1), 45, 4, createdAt = 300L),
            ActivityRecord(3L, "Track Sprint", ActivityCategory.RUNNING, today.minusDays(2), 20, 5, createdAt = 200L),
            ActivityRecord(4L, "Old Run", ActivityCategory.RUNNING, today.minusDays(10), 40, 4, createdAt = 100L)
        )

        // Search by title or category label
        val searchByCategoryLabel = HistoryFilterEngine.filter(
            records,
            HistoryFilterCriteria(searchQuery = "cycling")
        )
        assertEquals(listOf(2L), searchByCategoryLabel.records.map { it.id })

        // Filter by category
        val onlyRunning = HistoryFilterEngine.filter(
            records,
            HistoryFilterCriteria(selectedCategory = ActivityCategory.RUNNING)
        )
        assertEquals(listOf(1L, 3L, 4L), onlyRunning.records.map { it.id })

        // Filter by date range inclusive
        val rangeOnly = HistoryFilterEngine.filter(
            records,
            HistoryFilterCriteria(
                startDateInput = today.minusDays(2).isoString,
                endDateInput = today.minusDays(1).isoString
            )
        )
        assertNull(rangeOnly.dateError)
        assertEquals(listOf(2L, 3L), rangeOnly.records.map { it.id })

        // Combined filters: search + category + date range
        val combined = HistoryFilterEngine.filter(
            records,
            HistoryFilterCriteria(
                searchQuery = "track",
                selectedCategory = ActivityCategory.RUNNING,
                startDateInput = today.minusDays(3).isoString,
                endDateInput = today.isoString
            )
        )
        assertNull(combined.dateError)
        assertEquals(listOf(3L), combined.records.map { it.id })

        // Invalid date format & start > end
        val invalidDate = HistoryFilterEngine.filter(
            records,
            HistoryFilterCriteria(startDateInput = "2026-02-30")
        )
        assertNotNull(invalidDate.dateError)

        val reversedRange = HistoryFilterEngine.filter(
            records,
            HistoryFilterCriteria(
                startDateInput = today.isoString,
                endDateInput = today.minusDays(1).isoString
            )
        )
        assertNotNull(reversedRange.dateError)
    }

    // F5 — WEEKLY GOAL
    @Test
    fun `f5 weekly goal validator bounds and immediate progress remaining updates`() {
        assertNotNull(ActivityValidator.validateWeeklyGoal("").second)
        assertNotNull(ActivityValidator.validateWeeklyGoal("abc").second)
        assertNotNull(ActivityValidator.validateWeeklyGoal("29").second)
        assertNotNull(ActivityValidator.validateWeeklyGoal("3001").second)

        val (minGoal, minErr) = ActivityValidator.validateWeeklyGoal("30")
        assertEquals(30, minGoal)
        assertNull(minErr)

        val (maxGoal, maxErr) = ActivityValidator.validateWeeklyGoal("3000")
        assertEquals(3000, maxGoal)
        assertNull(maxErr)

        val today = CalendarDate(2026, 12, 13)
        val records = listOf(
            ActivityRecord(1L, "Walk", ActivityCategory.WALKING, today, 150, 4)
        )

        val goal300 = FitStreakCalculator.computeMetrics(records, weeklyGoalMinutes = 300, today = today)
        assertEquals(50, goal300.progressPercent)
        assertEquals(0.5f, goal300.progressFraction, 0.001f)
        assertEquals(150, goal300.remainingMinutes)
        assertFalse(goal300.isGoalCompleted)

        val goal120 = FitStreakCalculator.computeMetrics(records, weeklyGoalMinutes = 120, today = today)
        assertEquals(125, goal120.progressPercent)
        assertEquals(1.0f, goal120.progressFraction, 0.001f)
        assertEquals(0, goal120.remainingMinutes)
        assertTrue(goal120.isGoalCompleted)
        assertEquals(WeeklyAchievementStatus.COMPLETED, goal120.weeklyAchievementStatus)
    }

    // F6 — SMART ALERTS
    @Test
    fun `f6 smart alerts exact 3-day inactivity message, singular plural remaining, and reactive updates`() {
        val today = CalendarDate(2026, 12, 13)

        // Empty records -> 3-day inactivity + remaining alert
        val emptyMetrics = FitStreakCalculator.computeMetrics(emptyList(), weeklyGoalMinutes = 300, today = today)
        val emptyInactive = emptyMetrics.smartAlerts.firstOrNull { it.id == "inactive_3_days" }
        assertNotNull(emptyInactive)
        assertEquals("No activity logged for 3 days. Time to move!", emptyInactive!!.message)
        assertEquals(AlertSeverity.WARNING, emptyInactive.severity)

        // 1 minute short singular grammar
        val oneMinShort = FitStreakCalculator.computeMetrics(
            records = listOf(ActivityRecord(1L, "Run", ActivityCategory.RUNNING, today, 99, 5)),
            weeklyGoalMinutes = 100,
            today = today
        )
        assertFalse(oneMinShort.smartAlerts.any { it.id == "inactive_3_days" })
        val singularAlert = oneMinShort.smartAlerts.first { it.id == "goal_remaining" }
        assertEquals("You're 1 minute short of this week's goal.", singularAlert.message)

        // Activity logged 2 days ago (Dec 11) -> within 3-day window -> NO inactivity alert
        val twoDaysAgo = FitStreakCalculator.computeMetrics(
            records = listOf(ActivityRecord(2L, "Yoga", ActivityCategory.YOGA, today.minusDays(2), 30, 4)),
            weeklyGoalMinutes = 100,
            today = today
        )
        assertFalse(twoDaysAgo.smartAlerts.any { it.id == "inactive_3_days" })

        // Activity logged 3 days ago (Dec 10) -> Dec 11, 12, 13 have no activity -> inactivity alert triggers
        val threeDaysAgo = FitStreakCalculator.computeMetrics(
            records = listOf(ActivityRecord(3L, "Old", ActivityCategory.WALKING, today.minusDays(3), 30, 4)),
            weeklyGoalMinutes = 100,
            today = today
        )
        val triggered = threeDaysAgo.smartAlerts.firstOrNull { it.id == "inactive_3_days" }
        assertNotNull(triggered)
        assertEquals("No activity logged for 3 days. Time to move!", triggered!!.message)
    }

    // ADDITIONAL TESTS — 7-DAY WINDOW, STREAKS, CHARTS, BADGES, CSV, ROUTES, DATE PICKER MATH
    @Test
    fun `additional 7-day rolling window, streaks, charts, badges, csv, and routes`() {
        val today = CalendarDate(2026, 3, 2) // Crosses Feb/Mar leap-adjacent boundary
        val records = listOf(
            ActivityRecord(1L, "Today Run", ActivityCategory.RUNNING, today, 40, 5),
            ActivityRecord(2L, "Today Walk", ActivityCategory.WALKING, today, 20, 4),
            ActivityRecord(3L, "Yesterday", ActivityCategory.CYCLING, today.minusDays(1), 30, 4),
            ActivityRecord(4L, "6 Days Ago", ActivityCategory.YOGA, today.minusDays(6), 30, 3),
            // 7 days ago -> strictly outside 7-day rolling window
            ActivityRecord(5L, "Outside Window", ActivityCategory.GYM, today.minusDays(7), 90, 5),
            // Earlier 4-day streak (days -12..-9)
            ActivityRecord(6L, "S1", ActivityCategory.WALKING, today.minusDays(9), 15, 3),
            ActivityRecord(7L, "S2", ActivityCategory.WALKING, today.minusDays(10), 15, 3),
            ActivityRecord(8L, "S3", ActivityCategory.WALKING, today.minusDays(11), 15, 3),
            ActivityRecord(9L, "S4", ActivityCategory.WALKING, today.minusDays(12), 15, 3)
        )

        val metrics = FitStreakCalculator.computeMetrics(records, weeklyGoalMinutes = 120, today = today)

        // Window bounds: Feb 24 .. Mar 2 (2026 is not leap year)
        assertEquals(CalendarDate(2026, 2, 24), metrics.windowStart)
        assertEquals(7, metrics.dailyPoints.size)
        assertEquals(120, metrics.totalWeeklyMinutes) // Excludes 90m outside window
        assertEquals(3, metrics.activeDaysLast7Days) // Today + yesterday + 6 days ago (today's 2 sessions = 1 unique day)
        assertEquals(40, metrics.weeklySummary.avgMinutesPerActiveDay) // 120 / 3
        assertEquals(60, metrics.dailyPoints.last().minutes) // 40 + 20 on today
        assertTrue(metrics.dailyPoints.last().isToday)
        assertEquals(30, metrics.dailyPoints.first().minutes) // 6 days ago

        // Streak checks
        assertEquals(2, metrics.currentStreakDays) // Today + yesterday
        assertEquals(4, metrics.bestStreakDays) // Earlier 4-day run

        // Category chart sums to 100%
        val pctSum = metrics.categoryBreakdown.sumOf { it.percentage.toDouble() }
        assertTrue(abs(pctSum - 1.0) < 0.01)

        // Badges: first_activity, streak_3 (via bestStreak=4), weekly_goal unlocked; streak_7 locked
        assertTrue(metrics.badges.first { it.id == "first_activity" }.isUnlocked)
        assertTrue(metrics.badges.first { it.id == "streak_3" }.isUnlocked)
        assertFalse(metrics.badges.first { it.id == "streak_7" }.isUnlocked)
        assertTrue(metrics.badges.first { it.id == "weekly_goal" }.isUnlocked)

        // CSV Export contains headers and excludes crashing on empty list
        val emptyCsv = CsvExporter.toCsv(emptyList())
        assertTrue(emptyCsv.startsWith("ID,Title,Category,Date,Minutes,EnergyRating,SampleData"))
        val fullCsv = CsvExporter.toCsv(records)
        assertTrue(fullCsv.contains("Today Run,Running,2026-03-02,40,5,false"))

        // UTC millis round-trip
        val epochDay = today.toEpochDay()
        assertEquals(epochDay, CalendarDate.epochDayFromUtcMillis(epochDay * 86_400_000L))

        // Navigation destinations are all 6 unique screens
        val routes = FitStreakDestination.entries.map { it.route }
        assertEquals(6, routes.toSet().size)
        assertEquals(
            listOf("dashboard", "add_activity", "history", "goals", "achievements", "settings"),
            routes
        )
    }
}
