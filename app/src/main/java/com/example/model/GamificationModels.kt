package com.example.model

enum class BadgeCategory(
    val label: String,
    val subtitle: String
) {
    CONSISTENCY("Consistency", "Daily rhythm & streaks"),
    EXERCISE("Exercise", "Workouts & variety"),
    HYDRATION("Hydration", "Daily water habits"),
    WALKING("Walking", "Steps & walks"),
    EXPLORER("Explorer", "Check-ins & discovery"),
    LEGENDARY("Legendary", "All-time milestones")
}

enum class BadgeRarity(
    val label: String,
    val points: Int,
    val subtitle: String
) {
    BRONZE("Bronze", 25, "Beginner milestone"),
    SILVER("Silver", 50, "Growing consistency"),
    GOLD("Gold", 100, "Major milestone"),
    LEGENDARY("Legendary", 200, "Special achievement")
}

enum class BadgeVisualType {
    STREAK_3,
    STREAK_7,
    STREAK_14,
    STREAK_30,
    ACTIVE_DAYS_100,
    FIRST_WORKOUT,
    CYCLING_EXPLORER,
    RUNNING_EXPLORER,
    GYM_REGULAR,
    MULTI_ACTIVITY,
    WATER_FIRST,
    WATER_STREAK_3,
    WATER_STREAK_7,
    WALKING_FIRST,
    STEPS_3K,
    STEPS_6K,
    STEPS_10K,
    WALKING_7_DAYS,
    EXPLORER_FIRST_OPEN,
    EXPLORER_3_DAYS,
    EXPLORER_7_DAYS,
    EXPLORER_30_DAYS,
    EXPLORER_ALL_SECTIONS,
    MINUTES_500,
    MINUTES_1000,
    MINUTES_5000,
    WEEKLY_GOAL_FIRST,
    WEEKLY_GOALS_10
}

enum class QuestPeriod(val label: String) {
    DAILY("Daily Quest"),
    WEEKLY("Weekly Quest")
}

data class WaterLog(
    val id: Long = 0L,
    val date: CalendarDate,
    val amountMl: Int,
    val createdAt: Long = System.currentTimeMillis()
)

data class StepLog(
    val id: Long = 0L,
    val date: CalendarDate,
    val steps: Int,
    val createdAt: Long = System.currentTimeMillis()
)

data class GamificationPreferences(
    val dailyWaterGoalMl: Int = 2000,
    val dailyStepTarget: Int = 6000,
    val appEngagementDates: Set<String> = emptySet(),
    val exploredRoutes: Set<String> = emptySet(),
    val claimedBadges: Set<String> = emptySet()
)

data class GamifiedBadge(
    val id: String,
    val title: String,
    val description: String,
    val category: BadgeCategory,
    val rarity: BadgeRarity,
    val visualType: BadgeVisualType,
    val requirementLabel: String,
    val currentProgress: Int,
    val targetProgress: Int,
    val progressText: String,
    val isUnlocked: Boolean,
    val isClaimed: Boolean,
    val unlockedDateIso: String? = null
) {
    val progressFraction: Float
        get() = if (isUnlocked) {
            1f
        } else if (targetProgress <= 0) {
            0f
        } else {
            (currentProgress.toFloat() / targetProgress.toFloat()).coerceIn(0f, 1f)
        }

    val completionPercent: Int
        get() = (progressFraction * 100f).toInt().coerceIn(0, 100)

    val points: Int
        get() = rarity.points
}

data class FitnessQuest(
    val id: String,
    val title: String,
    val description: String,
    val period: QuestPeriod,
    val category: BadgeCategory,
    val currentProgress: Int,
    val targetProgress: Int,
    val unitLabel: String,
    val rewardPoints: Int,
    val isCompleted: Boolean
) {
    val progressFraction: Float
        get() = if (targetProgress <= 0) 0f else (currentProgress.toFloat() / targetProgress.toFloat()).coerceIn(0f, 1f)
}

data class HydrationSummary(
    val todayWaterMl: Int,
    val dailyGoalMl: Int,
    val progressFraction: Float,
    val isTodayGoalMet: Boolean,
    val currentHydrationStreak: Int,
    val weeklyGoalDaysMet: Int,
    val weeklyTotalMl: Int,
    val todayLogs: List<WaterLog>
)

data class WalkingSummary(
    val todaySteps: Int,
    val dailyStepTarget: Int,
    val progressFraction: Float,
    val isTodayTargetMet: Boolean,
    val walkingSessionsCount: Int,
    val walkingDaysCount: Int,
    val bestDaySteps: Int,
    val todayLogs: List<StepLog>
)

data class AchievementsDashboardState(
    val badges: List<GamifiedBadge> = emptyList(),
    val unlockedCount: Int = 0,
    val totalAvailableCount: Int = 28,
    val completionPercent: Int = 0,
    val currentConsistencyStreak: Int = 0,
    val bestConsistencyStreak: Int = 0,
    val totalPoints: Int = 0,
    val maxPossiblePoints: Int = 0,
    val featuredBadge: GamifiedBadge? = null,
    val recentlyUnlocked: List<GamifiedBadge> = emptyList(),
    val unclaimedUnlocked: List<GamifiedBadge> = emptyList(),
    val dailyQuests: List<FitnessQuest> = emptyList(),
    val weeklyQuests: List<FitnessQuest> = emptyList(),
    val hydrationSummary: HydrationSummary = HydrationSummary(
        todayWaterMl = 0,
        dailyGoalMl = 2000,
        progressFraction = 0f,
        isTodayGoalMet = false,
        currentHydrationStreak = 0,
        weeklyGoalDaysMet = 0,
        weeklyTotalMl = 0,
        todayLogs = emptyList()
    ),
    val walkingSummary: WalkingSummary = WalkingSummary(
        todaySteps = 0,
        dailyStepTarget = 6000,
        progressFraction = 0f,
        isTodayTargetMet = false,
        walkingSessionsCount = 0,
        walkingDaysCount = 0,
        bestDaySteps = 0,
        todayLogs = emptyList()
    ),
    val engagementDaysCount: Int = 0,
    val exploredSectionsCount: Int = 0,
    val totalSectionsCount: Int = 6,
    val completedWeeklyGoalsCount: Int = 0
)
