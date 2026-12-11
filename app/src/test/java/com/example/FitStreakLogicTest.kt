package com.example

import com.example.domain.ActivityValidator
import com.example.domain.CsvExporter
import com.example.domain.FitStreakCalculator
import com.example.domain.ValidationResult
import com.example.model.ActivityCategory
import com.example.model.ActivityRecord
import com.example.model.CalendarDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FitStreakLogicTest {

    @Test
    fun `calendar date handles year and month boundaries and leap years`() {
        val jan3 = CalendarDate(2026, 1, 3)
        val sixDaysAgo = jan3.minusDays(6)
        assertEquals(CalendarDate(2025, 12, 28), sixDaysAgo)

        assertNotNull(CalendarDate.parseIsoOrNull("2024-02-29"))
        assertNull(CalendarDate.parseIsoOrNull("2025-02-29"))
        assertNull(CalendarDate.parseIsoOrNull("2026-02-30"))
        assertNull(CalendarDate.parseIsoOrNull("2026-13-01"))
    }

    @Test
    fun `validator rejects future dates, impossible dates, and invalid minutes`() {
        val today = CalendarDate(2026, 12, 11)

        val futureResult = ActivityValidator.validate(
            titleInput = "Run",
            dateInput = "2026-12-12",
            category = ActivityCategory.RUNNING,
            minutesInput = "30",
            energyRating = 4,
            today = today
        )
        assertTrue(futureResult is ValidationResult.Invalid)
        assertNotNull((futureResult as ValidationResult.Invalid).dateError)

        val badDateResult = ActivityValidator.validate(
            titleInput = "Walk",
            dateInput = "2026-02-30",
            category = ActivityCategory.WALKING,
            minutesInput = "20",
            energyRating = 3,
            today = today
        )
        assertTrue(badDateResult is ValidationResult.Invalid)

        val zeroMinResult = ActivityValidator.validate(
            titleInput = "Yoga",
            dateInput = "2026-12-11",
            category = ActivityCategory.YOGA,
            minutesInput = "0",
            energyRating = 5,
            today = today
        )
        assertTrue(zeroMinResult is ValidationResult.Invalid)
        assertNotNull((zeroMinResult as ValidationResult.Invalid).minutesError)

        val decimalMinResult = ActivityValidator.validate(
            titleInput = "Yoga",
            dateInput = "2026-12-11",
            category = ActivityCategory.YOGA,
            minutesInput = "15.5",
            energyRating = 5,
            today = today
        )
        assertTrue(decimalMinResult is ValidationResult.Invalid)

        val validResult = ActivityValidator.validate(
            titleInput = "",
            dateInput = "2026-12-11",
            category = ActivityCategory.CYCLING,
            minutesInput = "45",
            energyRating = 5,
            today = today
        )
        assertTrue(validResult is ValidationResult.Valid)
        assertEquals("Cycling", (validResult as ValidationResult.Valid).record.title)
    }

    @Test
    fun `weekly metrics count last 7 calendar days and unique active days`() {
        val today = CalendarDate(2026, 12, 11)
        val records = listOf(
            ActivityRecord(1, "Morning Walk", ActivityCategory.WALKING, today, 20, 4),
            ActivityRecord(2, "Evening Gym", ActivityCategory.GYM, today, 40, 5),
            ActivityRecord(3, "Run", ActivityCategory.RUNNING, today.minusDays(6), 60, 5),
            // Outside 7-day window (7 days ago)
            ActivityRecord(4, "Old Cycling", ActivityCategory.CYCLING, today.minusDays(7), 90, 4)
        )

        val metrics = FitStreakCalculator.computeMetrics(records, weeklyGoalMinutes = 300, today = today)

        assertEquals(120, metrics.totalWeeklyMinutes)
        assertEquals(2, metrics.activeDaysLast7Days)
        assertEquals(180, metrics.remainingMinutes)
        assertEquals(40, metrics.progressPercent)
        assertFalse(metrics.isGoalCompleted)

        val goalAlert = metrics.smartAlerts.first { it.id == "goal_remaining" }
        assertEquals("You're 180 minutes short of this week's goal.", goalAlert.message)
    }

    @Test
    fun `inactive alert triggers only after 3 consecutive calendar days without activity`() {
        val today = CalendarDate(2026, 12, 11)

        // Activity logged 3 days ago -> no activity on today, today-1, today-2
        val staleRecords = listOf(
            ActivityRecord(1, "Old Walk", ActivityCategory.WALKING, today.minusDays(3), 30, 4)
        )
        val staleMetrics = FitStreakCalculator.computeMetrics(staleRecords, 300, today)
        val inactiveAlert = staleMetrics.smartAlerts.firstOrNull { it.id == "inactive_3_days" }
        assertNotNull(inactiveAlert)
        assertEquals("No activity logged for 3 days. Time to move!", inactiveAlert!!.message)

        // Activity logged 2 days ago -> within 3-day period -> alert must NOT appear
        val recentRecords = listOf(
            ActivityRecord(2, "Recent Yoga", ActivityCategory.YOGA, today.minusDays(2), 25, 4)
        )
        val recentMetrics = FitStreakCalculator.computeMetrics(recentRecords, 300, today)
        assertFalse(recentMetrics.smartAlerts.any { it.id == "inactive_3_days" })
    }

    @Test
    fun `streak and achievement badges unlock accurately`() {
        val today = CalendarDate(2026, 1, 2)
        val records = (0..6).map { offset ->
            ActivityRecord(
                id = offset.toLong() + 1L,
                title = "Daily Move",
                category = ActivityCategory.RUNNING,
                date = today.minusDays(offset),
                minutes = 45,
                energyRating = 5
            )
        }

        val metrics = FitStreakCalculator.computeMetrics(records, weeklyGoalMinutes = 300, today = today)
        assertEquals(7, metrics.currentStreakDays)
        assertEquals(7, metrics.bestStreakDays)
        assertTrue(metrics.isGoalCompleted)
        assertTrue(metrics.badges.all { it.isUnlocked })
    }

    @Test
    fun `csv exporter formats header and escapes quotes`() {
        val record = ActivityRecord(
            id = 10L,
            title = "Run, \"Fast\"",
            category = ActivityCategory.RUNNING,
            date = CalendarDate(2026, 12, 11),
            minutes = 35,
            energyRating = 5,
            isSample = false
        )
        val csv = CsvExporter.toCsv(listOf(record))
        assertTrue(csv.contains("ID,Title,Category,Date,Minutes,EnergyRating,SampleData"))
        assertTrue(csv.contains("\"Run, \"\"Fast\"\"\",Running,2026-12-11,35,5,false"))
    }

    @Test
    fun `sample records span 7 days and recalculate when goal changes`() {
        val today = CalendarDate(2026, 12, 11)
        val samples = com.example.data.FitStreakRepository.buildSampleRecords(today)
        assertEquals(8, samples.size)
        assertTrue(samples.all { it.isSample })

        val metrics300 = FitStreakCalculator.computeMetrics(samples, weeklyGoalMinutes = 300, today = today)
        assertEquals(250, metrics300.totalWeeklyMinutes)
        assertEquals(7, metrics300.activeDaysLast7Days)
        assertEquals(50, metrics300.remainingMinutes)

        val metrics200 = FitStreakCalculator.computeMetrics(samples, weeklyGoalMinutes = 200, today = today)
        assertTrue(metrics200.isGoalCompleted)
        assertTrue(metrics200.smartAlerts.any { it.id == "goal_completed" })
        assertFalse(metrics200.smartAlerts.any { it.id == "inactive_3_days" })
    }

    @Test
    fun `empty dataset and average minutes per active day behave safely`() {
        val today = CalendarDate(2026, 12, 11)
        val empty = FitStreakCalculator.computeMetrics(emptyList(), weeklyGoalMinutes = 300, today = today)
        assertEquals(0, empty.totalWeeklyMinutes)
        assertEquals(0, empty.activeDaysLast7Days)
        assertEquals(0, empty.weeklySummary.avgMinutesPerActiveDay)
        assertEquals(300, empty.remainingMinutes)
        assertEquals(7, empty.dailyPoints.size)
        assertTrue(empty.categoryBreakdown.isEmpty())
        assertEquals(com.example.domain.WeeklyAchievementStatus.NEEDS_START, empty.weeklyAchievementStatus)

        val twoDaysRecords = listOf(
            ActivityRecord(1, "Walk", ActivityCategory.WALKING, today, 30, 4),
            ActivityRecord(2, "Gym", ActivityCategory.GYM, today, 30, 5),
            ActivityRecord(3, "Run", ActivityCategory.RUNNING, today.minusDays(1), 60, 5),
            // Outside 7-day window
            ActivityRecord(4, "Old", ActivityCategory.CYCLING, today.minusDays(8), 120, 4)
        )
        val computed = FitStreakCalculator.computeMetrics(twoDaysRecords, weeklyGoalMinutes = 300, today = today)
        assertEquals(120, computed.totalWeeklyMinutes)
        assertEquals(2, computed.activeDaysLast7Days)
        assertEquals(60, computed.weeklySummary.avgMinutesPerActiveDay)
        assertEquals(180, computed.remainingMinutes)
        assertEquals(com.example.domain.WeeklyAchievementStatus.IN_PROGRESS, computed.weeklyAchievementStatus)
    }

    @Test
    fun `badges persist unlock state and suggestions adapt to logged records`() {
        val today = CalendarDate(2026, 12, 11)
        val persisted = mapOf("first_activity" to "2026-12-01")
        val emptyWithPersisted = FitStreakCalculator.computeMetrics(
            records = emptyList(),
            weeklyGoalMinutes = 300,
            today = today,
            persistedBadges = persisted
        )
        val firstBadge = emptyWithPersisted.badges.first { it.id == "first_activity" }
        assertTrue(firstBadge.isUnlocked)
        assertEquals("2026-12-01", firstBadge.unlockedDateIso)
        assertEquals("Weekly Goal Achieved", emptyWithPersisted.badges.last().title)
        assertTrue(emptyWithPersisted.activitySuggestions.isNotEmpty())

        val records = listOf(
            ActivityRecord(1, "Run", ActivityCategory.RUNNING, today, 45, 5),
            ActivityRecord(2, "Walk", ActivityCategory.WALKING, today.minusDays(1), 65, 4)
        )
        val activeMetrics = FitStreakCalculator.computeMetrics(records, weeklyGoalMinutes = 300, today = today)
        assertEquals(110, activeMetrics.milestones.totalLifetimeMinutes)
        assertEquals(300, activeMetrics.milestones.nextMinuteMilestone)
        assertTrue(activeMetrics.activitySuggestions.isNotEmpty())
    }

    @Test
    fun `edit and delete recalculate dashboard totals, charts, and 3-day inactivity alert`() {
        val today = CalendarDate(2026, 12, 11)
        val initial = mutableListOf(
            ActivityRecord(1L, "Evening Run", ActivityCategory.RUNNING, today, 40, 5),
            ActivityRecord(2L, "Old Walk", ActivityCategory.WALKING, today.minusDays(4), 30, 4)
        )

        val beforeEdit = FitStreakCalculator.computeMetrics(initial, 100, today)
        assertEquals(70, beforeEdit.totalWeeklyMinutes)
        assertEquals(40, beforeEdit.dailyPoints.last().minutes)
        assertFalse(beforeEdit.smartAlerts.any { it.id == "inactive_3_days" })

        // Edit record 1 minutes from 40 -> 80 (triggers goal completion!)
        initial[0] = initial[0].copy(minutes = 80, category = ActivityCategory.CYCLING)
        val afterEdit = FitStreakCalculator.computeMetrics(initial, 100, today)
        assertEquals(110, afterEdit.totalWeeklyMinutes)
        assertEquals(80, afterEdit.dailyPoints.last().minutes)
        assertTrue(afterEdit.categoryBreakdown.any { it.category == ActivityCategory.CYCLING && it.minutes == 80 })
        assertTrue(afterEdit.isGoalCompleted)
        assertTrue(afterEdit.smartAlerts.any { it.id == "goal_completed" })

        // Delete record 1 -> only 4-day-old record remains -> triggers 3-day inactivity alert
        initial.removeAt(0)
        val afterDelete = FitStreakCalculator.computeMetrics(initial, 100, today)
        assertEquals(30, afterDelete.totalWeeklyMinutes)
        assertEquals(0, afterDelete.dailyPoints.last().minutes)
        assertEquals(70, afterDelete.remainingMinutes)
        assertTrue(afterDelete.smartAlerts.any { it.id == "inactive_3_days" })
    }

    @Test
    fun `history filter engine handles search, category, date range, and clear filters`() {
        val today = CalendarDate(2026, 12, 11)
        val records = listOf(
            ActivityRecord(1L, "Morning Trail Run", ActivityCategory.RUNNING, today, 35, 5),
            ActivityRecord(2L, "Evening Walk", ActivityCategory.WALKING, today.minusDays(1), 25, 4),
            ActivityRecord(3L, "Track Sprint", ActivityCategory.RUNNING, today.minusDays(5), 20, 5)
        )

        // Combined search + category + date range
        val combined = com.example.domain.HistoryFilterEngine.filter(
            records = records,
            criteria = com.example.domain.HistoryFilterCriteria(
                searchQuery = "run",
                selectedCategory = ActivityCategory.RUNNING,
                startDateInput = today.minusDays(2).isoString,
                endDateInput = today.isoString
            )
        )
        assertNull(combined.dateError)
        assertEquals(1, combined.records.size)
        assertEquals(1L, combined.records.first().id)

        // Invalid range (start > end)
        val invalidRange = com.example.domain.HistoryFilterEngine.filter(
            records = records,
            criteria = com.example.domain.HistoryFilterCriteria(
                startDateInput = today.isoString,
                endDateInput = today.minusDays(3).isoString
            )
        )
        assertNotNull(invalidRange.dateError)

        // Cleared filters return all sorted newest first
        val cleared = com.example.domain.HistoryFilterEngine.filter(
            records = records,
            criteria = com.example.domain.HistoryFilterCriteria()
        )
        assertEquals(3, cleared.records.size)
        assertEquals(listOf(1L, 2L, 3L), cleared.records.map { it.id })
    }

    @Test
    fun `activity entity round-trip and malformed date safety`() {
        val original = ActivityRecord(
            id = 42L,
            title = "Hill Climb",
            category = ActivityCategory.CYCLING,
            date = CalendarDate(2026, 12, 10),
            minutes = 50,
            energyRating = 5,
            isSample = false,
            createdAt = 123456L
        )
        val entity = com.example.data.ActivityEntity.fromDomain(original)
        val restored = entity.toDomain()
        assertEquals(original, restored)

        val corrupted = entity.copy(dateIso = "2026-02-30")
        assertNull(corrupted.toDomain())
    }
}
