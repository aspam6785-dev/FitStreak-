package com.example.domain

import com.example.model.ActivityCategory
import com.example.model.ActivityRecord
import com.example.model.CalendarDate

data class DailyActivityPoint(
    val date: CalendarDate,
    val dayLabel: String,
    val minutes: Int,
    val isToday: Boolean
)

data class CategoryBreakdownItem(
    val category: ActivityCategory,
    val minutes: Int,
    val percentage: Float
)

enum class AlertSeverity {
    WARNING,
    INFO,
    SUCCESS
}

data class SmartAlert(
    val id: String,
    val title: String,
    val message: String,
    val severity: AlertSeverity
)

data class AchievementBadge(
    val id: String,
    val title: String,
    val description: String,
    val isUnlocked: Boolean,
    val unlockedDateIso: String? = null,
    val progressText: String
)

data class ActivitySuggestion(
    val id: String,
    val title: String,
    val reason: String,
    val suggestedCategory: ActivityCategory,
    val suggestedMinutes: Int
)

data class PersonalMilestones(
    val totalLifetimeMinutes: Int,
    val totalSessions: Int,
    val longestSessionMinutes: Int,
    val averageEnergyRating: Float,
    val topCategory: ActivityCategory?,
    val uniqueCategoriesCount: Int,
    val nextMinuteMilestone: Int,
    val milestoneProgressFraction: Float
)

data class WeeklySummary(
    val totalMinutes: Int,
    val activeDays: Int,
    val sessionsCount: Int,
    val avgMinutesPerActiveDay: Int,
    val avgEnergy: Float,
    val topCategory: ActivityCategory?
)

enum class WeeklyAchievementStatus(
    val title: String,
    val subtitle: String
) {
    COMPLETED("Weekly Goal Achieved", "You hit 100% of this week's target!"),
    STRONG_MOMENTUM("Strong Momentum", "75%+ complete — almost at your weekly target."),
    IN_PROGRESS("In Progress", "Steady movement logged this week. Keep going!"),
    NEEDS_START("Ready to Move", "Log an activity in the 7-day window to begin.")
}

data class DashboardMetrics(
    val today: CalendarDate,
    val windowStart: CalendarDate,
    val weeklyGoalMinutes: Int,
    val totalWeeklyMinutes: Int,
    val activeDaysLast7Days: Int,
    val progressPercent: Int,
    val progressFraction: Float,
    val remainingMinutes: Int,
    val isGoalCompleted: Boolean,
    val currentStreakDays: Int,
    val bestStreakDays: Int,
    val dailyPoints: List<DailyActivityPoint>,
    val categoryBreakdown: List<CategoryBreakdownItem>,
    val recentActivities: List<ActivityRecord>,
    val smartAlerts: List<SmartAlert>,
    val badges: List<AchievementBadge>,
    val unlockedBadgesCount: Int,
    val weeklyAchievementStatus: WeeklyAchievementStatus,
    val milestones: PersonalMilestones,
    val weeklySummary: WeeklySummary,
    val motivationalTip: String,
    val activitySuggestions: List<ActivitySuggestion>,
    val hasSampleData: Boolean
)

object FitStreakCalculator {

    fun computeMetrics(
        records: List<ActivityRecord>,
        weeklyGoalMinutes: Int,
        today: CalendarDate = CalendarDate.today(),
        persistedBadges: Map<String, String> = emptyMap()
    ): DashboardMetrics {
        val safeGoal = weeklyGoalMinutes.coerceAtLeast(1)
        val sortedRecords = records.sortedWith(
            compareByDescending<ActivityRecord> { it.date }
                .thenByDescending { it.createdAt }
                .thenByDescending { it.id }
        )

        val windowStart = today.minusDays(6)
        val last7DaysRecords = sortedRecords.filter { record ->
            record.date >= windowStart && record.date <= today
        }

        val totalWeeklyMinutes = last7DaysRecords.sumOf { it.minutes }
        val activeDaysLast7Days = last7DaysRecords.map { it.date }.toSet().size

        val rawFraction = totalWeeklyMinutes.toFloat() / safeGoal.toFloat()
        val progressFraction = rawFraction.coerceIn(0f, 1f)
        val progressPercent = ((totalWeeklyMinutes.toDouble() / safeGoal.toDouble()) * 100.0)
            .toInt()
            .coerceAtLeast(0)
        val remainingMinutes = (safeGoal - totalWeeklyMinutes).coerceAtLeast(0)
        val isGoalCompleted = totalWeeklyMinutes >= safeGoal

        val minutesByDate = last7DaysRecords.groupBy { it.date }
            .mapValues { (_, dayList) -> dayList.sumOf { it.minutes } }

        val dailyPoints = (0..6).map { offset ->
            val date = windowStart.plusDays(offset)
            DailyActivityPoint(
                date = date,
                dayLabel = date.dayOfWeekShort(),
                minutes = minutesByDate[date] ?: 0,
                isToday = date == today
            )
        }

        val categoryTotals = last7DaysRecords.groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.minutes } }

        val categoryBreakdown = categoryTotals.entries
            .sortedByDescending { it.value }
            .map { (category, mins) ->
                CategoryBreakdownItem(
                    category = category,
                    minutes = mins,
                    percentage = if (totalWeeklyMinutes > 0) mins.toFloat() / totalWeeklyMinutes else 0f
                )
            }

        val activeDateSet = sortedRecords.map { it.date }.toSet()
        val currentStreak = computeCurrentStreak(activeDateSet, today)
        val bestStreak = computeBestStreak(activeDateSet)

        val smartAlerts = buildSmartAlerts(
            records = sortedRecords,
            today = today,
            weeklyGoal = safeGoal,
            totalWeeklyMinutes = totalWeeklyMinutes,
            remainingMinutes = remainingMinutes,
            isGoalCompleted = isGoalCompleted
        )

        val badges = buildBadges(
            recordsCount = sortedRecords.size,
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            isGoalCompleted = isGoalCompleted,
            totalWeeklyMinutes = totalWeeklyMinutes,
            weeklyGoal = safeGoal,
            persistedBadges = persistedBadges,
            todayIso = today.isoString
        )

        val totalLifetimeMinutes = sortedRecords.sumOf { it.minutes }
        val longestSession = sortedRecords.maxOfOrNull { it.minutes } ?: 0
        val avgEnergyAll = if (sortedRecords.isNotEmpty()) {
            sortedRecords.map { it.energyRating }.average().toFloat()
        } else 0f
        val topCategoryAll = sortedRecords.groupBy { it.category }
            .maxByOrNull { (_, list) -> list.sumOf { it.minutes } }?.key
        val uniqueCategories = sortedRecords.map { it.category }.toSet().size

        val milestoneTargets = listOf(100, 300, 600, 1000, 2000, 5000)
        val nextTarget = milestoneTargets.firstOrNull { totalLifetimeMinutes < it } ?: ((totalLifetimeMinutes / 1000 + 1) * 1000)
        val prevTarget = milestoneTargets.lastOrNull { totalLifetimeMinutes >= it } ?: 0
        val span = (nextTarget - prevTarget).coerceAtLeast(1)
        val milestoneFraction = ((totalLifetimeMinutes - prevTarget).toFloat() / span.toFloat()).coerceIn(0f, 1f)

        val milestones = PersonalMilestones(
            totalLifetimeMinutes = totalLifetimeMinutes,
            totalSessions = sortedRecords.size,
            longestSessionMinutes = longestSession,
            averageEnergyRating = avgEnergyAll,
            topCategory = topCategoryAll,
            uniqueCategoriesCount = uniqueCategories,
            nextMinuteMilestone = nextTarget,
            milestoneProgressFraction = milestoneFraction
        )

        val avgEnergyWeek = if (last7DaysRecords.isNotEmpty()) {
            last7DaysRecords.map { it.energyRating }.average().toFloat()
        } else 0f
        val topCategoryWeek = categoryBreakdown.firstOrNull()?.category
        val avgMinPerActiveDay = if (activeDaysLast7Days > 0) {
            totalWeeklyMinutes / activeDaysLast7Days
        } else 0

        val weeklySummary = WeeklySummary(
            totalMinutes = totalWeeklyMinutes,
            activeDays = activeDaysLast7Days,
            sessionsCount = last7DaysRecords.size,
            avgMinutesPerActiveDay = avgMinPerActiveDay,
            avgEnergy = avgEnergyWeek,
            topCategory = topCategoryWeek
        )

        val motivationalTip = selectMotivationalTip(
            records = sortedRecords,
            currentStreak = currentStreak,
            isGoalCompleted = isGoalCompleted,
            avgEnergy = avgEnergyWeek,
            topCategory = topCategoryWeek,
            uniqueCategories = uniqueCategories
        )

        val suggestions = buildActivitySuggestions(
            records = sortedRecords,
            last7DaysRecords = last7DaysRecords,
            today = today,
            remainingMinutes = remainingMinutes,
            isGoalCompleted = isGoalCompleted,
            topCategoryWeek = topCategoryWeek
        )

        val unlockedBadgesCount = badges.count { it.isUnlocked }
        val weeklyAchievementStatus = when {
            isGoalCompleted -> WeeklyAchievementStatus.COMPLETED
            progressPercent >= 75 -> WeeklyAchievementStatus.STRONG_MOMENTUM
            totalWeeklyMinutes > 0 -> WeeklyAchievementStatus.IN_PROGRESS
            else -> WeeklyAchievementStatus.NEEDS_START
        }

        return DashboardMetrics(
            today = today,
            windowStart = windowStart,
            weeklyGoalMinutes = safeGoal,
            totalWeeklyMinutes = totalWeeklyMinutes,
            activeDaysLast7Days = activeDaysLast7Days,
            progressPercent = progressPercent,
            progressFraction = progressFraction,
            remainingMinutes = remainingMinutes,
            isGoalCompleted = isGoalCompleted,
            currentStreakDays = currentStreak,
            bestStreakDays = bestStreak,
            dailyPoints = dailyPoints,
            categoryBreakdown = categoryBreakdown,
            recentActivities = sortedRecords.take(5),
            smartAlerts = smartAlerts,
            badges = badges,
            unlockedBadgesCount = unlockedBadgesCount,
            weeklyAchievementStatus = weeklyAchievementStatus,
            milestones = milestones,
            weeklySummary = weeklySummary,
            motivationalTip = motivationalTip,
            activitySuggestions = suggestions,
            hasSampleData = sortedRecords.any { it.isSample }
        )
    }

    fun computeCurrentStreak(activeDates: Set<CalendarDate>, today: CalendarDate): Int {
        if (activeDates.isEmpty()) return 0
        val startDate = when {
            activeDates.contains(today) -> today
            activeDates.contains(today.minusDays(1)) -> today.minusDays(1)
            else -> return 0
        }
        var streak = 0
        var cursor = startDate
        while (activeDates.contains(cursor)) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    fun computeBestStreak(activeDates: Set<CalendarDate>): Int {
        if (activeDates.isEmpty()) return 0
        val sortedEpochs = activeDates.map { it.toEpochDay() }.sorted()
        var best = 1
        var current = 1
        for (i in 1 until sortedEpochs.size) {
            if (sortedEpochs[i] == sortedEpochs[i - 1] + 1L) {
                current++
                if (current > best) best = current
            } else {
                current = 1
            }
        }
        return best
    }

    fun buildSmartAlerts(
        records: List<ActivityRecord>,
        today: CalendarDate,
        weeklyGoal: Int,
        totalWeeklyMinutes: Int,
        remainingMinutes: Int,
        isGoalCompleted: Boolean
    ): List<SmartAlert> {
        val alerts = mutableListOf<SmartAlert>()

        val threeDayThreshold = today.minusDays(2)
        val hasRecentActivityIn3Days = records.any { record ->
            record.date >= threeDayThreshold && record.date <= today
        }

        if (!hasRecentActivityIn3Days) {
            alerts.add(
                SmartAlert(
                    id = "inactive_3_days",
                    title = "Inactivity Reminder",
                    message = "No activity logged for 3 days. Time to move!",
                    severity = AlertSeverity.WARNING
                )
            )
        }

        if (isGoalCompleted) {
            alerts.add(
                SmartAlert(
                    id = "goal_completed",
                    title = "Weekly Goal Achieved",
                    message = "Congratulations! You reached your $weeklyGoal-minute weekly goal with $totalWeeklyMinutes active minutes!",
                    severity = AlertSeverity.SUCCESS
                )
            )
        } else {
            val unitLabel = if (remainingMinutes == 1) "minute" else "minutes"
            alerts.add(
                SmartAlert(
                    id = "goal_remaining",
                    title = "Weekly Goal Progress",
                    message = "You're $remainingMinutes $unitLabel short of this week's goal.",
                    severity = AlertSeverity.INFO
                )
            )
        }

        return alerts
    }

    private fun buildBadges(
        recordsCount: Int,
        currentStreak: Int,
        bestStreak: Int,
        isGoalCompleted: Boolean,
        totalWeeklyMinutes: Int,
        weeklyGoal: Int,
        persistedBadges: Map<String, String>,
        todayIso: String
    ): List<AchievementBadge> {
        val highestStreak = maxOf(currentStreak, bestStreak)

        val firstUnlocked = recordsCount >= 1 || persistedBadges.containsKey("first_activity")
        val streak3Unlocked = highestStreak >= 3 || persistedBadges.containsKey("streak_3")
        val streak7Unlocked = highestStreak >= 7 || persistedBadges.containsKey("streak_7")
        val goalUnlocked = isGoalCompleted || persistedBadges.containsKey("weekly_goal")

        return listOf(
            AchievementBadge(
                id = "first_activity",
                title = "First Activity",
                description = "Log your very first movement session in FitStreak.",
                isUnlocked = firstUnlocked,
                unlockedDateIso = if (firstUnlocked) persistedBadges["first_activity"] ?: todayIso else null,
                progressText = if (firstUnlocked) "Unlocked" else "0 / 1 activity"
            ),
            AchievementBadge(
                id = "streak_3",
                title = "3-Day Streak",
                description = "Stay active for 3 consecutive calendar days.",
                isUnlocked = streak3Unlocked,
                unlockedDateIso = if (streak3Unlocked) persistedBadges["streak_3"] ?: todayIso else null,
                progressText = if (streak3Unlocked) "Unlocked" else "$currentStreak / 3 days"
            ),
            AchievementBadge(
                id = "streak_7",
                title = "7-Day Streak",
                description = "Complete a full week of consecutive active days.",
                isUnlocked = streak7Unlocked,
                unlockedDateIso = if (streak7Unlocked) persistedBadges["streak_7"] ?: todayIso else null,
                progressText = if (streak7Unlocked) "Unlocked" else "$currentStreak / 7 days"
            ),
            AchievementBadge(
                id = "weekly_goal",
                title = "Weekly Goal Achieved",
                description = "Hit 100% of your weekly active-minute target.",
                isUnlocked = goalUnlocked,
                unlockedDateIso = if (goalUnlocked) persistedBadges["weekly_goal"] ?: todayIso else null,
                progressText = if (goalUnlocked) "Unlocked ($totalWeeklyMinutes / $weeklyGoal min)" else "$totalWeeklyMinutes / $weeklyGoal min"
            )
        )
    }

    private fun buildActivitySuggestions(
        records: List<ActivityRecord>,
        last7DaysRecords: List<ActivityRecord>,
        today: CalendarDate,
        remainingMinutes: Int,
        isGoalCompleted: Boolean,
        topCategoryWeek: ActivityCategory?
    ): List<ActivitySuggestion> {
        if (records.isEmpty()) {
            return listOf(
                ActivitySuggestion(
                    id = "starter_walk",
                    title = "15-Min Brisk Walk",
                    reason = "An approachable way to log your First Activity badge today.",
                    suggestedCategory = ActivityCategory.WALKING,
                    suggestedMinutes = 15
                ),
                ActivitySuggestion(
                    id = "starter_yoga",
                    title = "10-Min Stretch & Yoga",
                    reason = "Gentle mobility helps build an easy daily habit.",
                    suggestedCategory = ActivityCategory.YOGA,
                    suggestedMinutes = 10
                )
            )
        }

        val suggestions = mutableListOf<ActivitySuggestion>()
        val loggedToday = last7DaysRecords.any { it.date == today }
        val usedCategories = last7DaysRecords.map { it.category }.toSet()
        val freshCategory = ActivityCategory.entries.firstOrNull { it !in usedCategories && it != ActivityCategory.OTHER }
            ?: ActivityCategory.YOGA

        if (!loggedToday) {
            val mins = if (remainingMinutes in 1..30) remainingMinutes else 20
            suggestions.add(
                ActivitySuggestion(
                    id = "keep_streak_today",
                    title = "${mins}-Min ${topCategoryWeek?.label ?: "Walking"} Session",
                    reason = "Log movement today to extend your consecutive-day streak.",
                    suggestedCategory = topCategoryWeek ?: ActivityCategory.WALKING,
                    suggestedMinutes = mins
                )
            )
        } else if (!isGoalCompleted && remainingMinutes > 0) {
            val stepMins = remainingMinutes.coerceAtMost(30).coerceAtLeast(10)
            suggestions.add(
                ActivitySuggestion(
                    id = "close_goal_gap",
                    title = "${stepMins}-Min ${freshCategory.label}",
                    reason = "Shaves $stepMins minutes off your remaining weekly goal while adding variety.",
                    suggestedCategory = freshCategory,
                    suggestedMinutes = stepMins
                )
            )
        }

        val highestEnergyCategory = records
            .groupBy { it.category }
            .maxByOrNull { (_, list) -> list.map { it.energyRating }.average() }
            ?.key ?: ActivityCategory.CYCLING

        suggestions.add(
            ActivitySuggestion(
                id = "energy_favorite",
                title = "25-Min ${highestEnergyCategory.label}",
                reason = "Your logged sessions show strong post-activity energy after ${highestEnergyCategory.label}.",
                suggestedCategory = highestEnergyCategory,
                suggestedMinutes = 25
            )
        )

        return suggestions.distinctBy { it.suggestedCategory }.take(2)
    }

    private fun selectMotivationalTip(
        records: List<ActivityRecord>,
        currentStreak: Int,
        isGoalCompleted: Boolean,
        avgEnergy: Float,
        topCategory: ActivityCategory?,
        uniqueCategories: Int
    ): String {
        return when {
            records.isEmpty() ->
                "Even a brisk 10-minute walk counts. Start small today and let momentum build naturally."
            isGoalCompleted ->
                "You met your weekly movement target! Consider pairing recovery days like gentle yoga or stretching to stay refreshed."
            currentStreak >= 5 ->
                "A $currentStreak-day streak shows strong consistency. Keep listening to your energy levels and pacing your sessions."
            uniqueCategories >= 3 ->
                "Great variety across $uniqueCategories movement styles! Mixing cardio, strength, and mobility keeps routines enjoyable."
            avgEnergy >= 4.2f ->
                "Your post-activity energy averages ${String.format("%.1f", avgEnergy)}/5 — movement is clearly boosting your day."
            topCategory != null ->
                "${topCategory.label} is leading your week so far. Try adding a short 15-minute session in another category for variety."
            else ->
                "Consistency beats intensity. Short, regular sessions add up fast across a 7-day window."
        }
    }
}
