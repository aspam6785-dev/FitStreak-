package com.example.domain

import com.example.model.ActivityCategory
import com.example.model.ActivityRecord
import com.example.model.AchievementsDashboardState
import com.example.model.BadgeCategory
import com.example.model.BadgeRarity
import com.example.model.BadgeVisualType
import com.example.model.CalendarDate
import com.example.model.FitnessQuest
import com.example.model.GamificationPreferences
import com.example.model.GamifiedBadge
import com.example.model.HydrationSummary
import com.example.model.QuestPeriod
import com.example.model.StepLog
import com.example.model.WalkingSummary
import com.example.model.WaterLog
import com.example.model.WeekStartDay

object GamificationEngine {

    val DEFAULT_APP_ROUTES: Set<String> = setOf(
        "dashboard",
        "add_activity",
        "history",
        "goals",
        "achievements",
        "settings"
    )

    fun computeAchievementsState(
        records: List<ActivityRecord>,
        waterLogs: List<WaterLog>,
        stepLogs: List<StepLog>,
        weeklyGoalMinutes: Int,
        weekStartDay: WeekStartDay = WeekStartDay.MONDAY,
        gamificationPrefs: GamificationPreferences = GamificationPreferences(),
        persistedBadges: Map<String, String> = emptyMap(),
        today: CalendarDate = CalendarDate.today(),
        expectedRoutes: Set<String> = DEFAULT_APP_ROUTES
    ): AchievementsDashboardState {
        val safeWeeklyGoal = weeklyGoalMinutes.coerceAtLeast(1)
        val safeWaterGoal = gamificationPrefs.dailyWaterGoalMl.coerceIn(500, 6000)
        val safeStepTarget = gamificationPrefs.dailyStepTarget.coerceIn(1000, 30000)
        val claimedIds = gamificationPrefs.claimedBadges
        val todayIso = today.isoString

        // 1. Activity & Consistency computations
        val activeDateSet = records.map { it.date }.toSet()
        val currentStreak = FitStreakCalculator.computeCurrentStreak(activeDateSet, today)
        val bestStreak = FitStreakCalculator.computeBestStreak(activeDateSet)
        val highestStreak = maxOf(currentStreak, bestStreak)
        val uniqueActiveDays = activeDateSet.size

        val cyclingSessions = records.count { it.category == ActivityCategory.CYCLING }
        val runningSessions = records.count { it.category == ActivityCategory.RUNNING }
        val gymSessions = records.count { it.category == ActivityCategory.GYM }
        val uniqueCategories = records.map { it.category }.toSet().size
        val totalLifetimeMinutes = records.sumOf { it.minutes }

        // Weekly goal calculations (both rolling 7-day window parity & distinct calendar weeks)
        val windowStart = today.minusDays(6)
        val rolling7DaysMinutes = records
            .filter { it.date >= windowStart && it.date <= today }
            .sumOf { it.minutes }
        val rollingGoalMet = rolling7DaysMinutes >= safeWeeklyGoal

        val minutesByCalendarWeek = records
            .groupBy { weekStartDate(it.date, weekStartDay) }
            .mapValues { (_, list) -> list.sumOf { it.minutes } }
        val completedCalendarWeeks = minutesByCalendarWeek.count { (_, mins) -> mins >= safeWeeklyGoal }
        val completedWeeklyGoalsCount = if (rollingGoalMet && completedCalendarWeeks == 0) 1 else completedCalendarWeeks

        // 2. Hydration computations
        val waterByDate = waterLogs
            .groupBy { it.date }
            .mapValues { (_, list) -> list.sumOf { it.amountMl } }
        val todayWaterMl = waterByDate[today] ?: 0
        val hydratedGoalDates = waterByDate.filterValues { it >= safeWaterGoal }.keys
        val currentHydrationStreak = FitStreakCalculator.computeCurrentStreak(hydratedGoalDates, today)
        val bestHydrationStreak = FitStreakCalculator.computeBestStreak(hydratedGoalDates)
        val highestHydrationStreak = maxOf(currentHydrationStreak, bestHydrationStreak)
        val weeklyHydrationLogs = waterLogs.filter { it.date >= windowStart && it.date <= today }
        val weeklyWaterDaysMet = hydratedGoalDates.count { it >= windowStart && it <= today }
        val weeklyWaterTotalMl = weeklyHydrationLogs.sumOf { it.amountMl }
        val todayWaterLogs = waterLogs
            .filter { it.date == today }
            .sortedByDescending { it.createdAt }

        val hydrationSummary = HydrationSummary(
            todayWaterMl = todayWaterMl,
            dailyGoalMl = safeWaterGoal,
            progressFraction = (todayWaterMl.toFloat() / safeWaterGoal.toFloat()).coerceIn(0f, 1f),
            isTodayGoalMet = todayWaterMl >= safeWaterGoal,
            currentHydrationStreak = currentHydrationStreak,
            weeklyGoalDaysMet = weeklyWaterDaysMet,
            weeklyTotalMl = weeklyWaterTotalMl,
            todayLogs = todayWaterLogs
        )

        // 3. Walking & Steps computations (manual entry + Walking activities)
        val walkingRecords = records.filter { it.category == ActivityCategory.WALKING }
        val stepsByDate = stepLogs
            .groupBy { it.date }
            .mapValues { (_, list) -> list.sumOf { it.steps } }
        val todaySteps = stepsByDate[today] ?: 0
        val bestDaySteps = stepsByDate.values.maxOrNull() ?: 0
        val stepTargetDates = stepsByDate.filterValues { it >= safeStepTarget }.keys
        val walkingConsistencyDates = (walkingRecords.map { it.date } + stepTargetDates).toSet()
        val todayStepLogs = stepLogs
            .filter { it.date == today }
            .sortedByDescending { it.createdAt }

        val walkingSummary = WalkingSummary(
            todaySteps = todaySteps,
            dailyStepTarget = safeStepTarget,
            progressFraction = (todaySteps.toFloat() / safeStepTarget.toFloat()).coerceIn(0f, 1f),
            isTodayTargetMet = todaySteps >= safeStepTarget,
            walkingSessionsCount = walkingRecords.size,
            walkingDaysCount = walkingConsistencyDates.size,
            bestDaySteps = bestDaySteps,
            todayLogs = todayStepLogs
        )

        // 4. Genuine App Engagement & Section Explorer
        val validEngagementDates = gamificationPrefs.appEngagementDates
            .mapNotNull { CalendarDate.parseIsoOrNull(it) }
            .toSet()
        val engagementDaysCount = validEngagementDates.size
        val exploredSectionsCount = gamificationPrefs.exploredRoutes.intersect(expectedRoutes).size
        val totalSectionsCount = expectedRoutes.size.coerceAtLeast(1)

        fun buildBadge(
            id: String,
            title: String,
            description: String,
            category: BadgeCategory,
            rarity: BadgeRarity,
            visualType: BadgeVisualType,
            requirementLabel: String,
            current: Int,
            target: Int,
            unlockedByCondition: Boolean,
            unitSuffix: String = ""
        ): GamifiedBadge {
            val isUnlocked = unlockedByCondition || persistedBadges.containsKey(id)
            val safeTarget = target.coerceAtLeast(1)
            val displayCurrent = if (isUnlocked) maxOf(current, safeTarget) else current.coerceIn(0, safeTarget)
            val progressText = if (isUnlocked) {
                "Unlocked"
            } else {
                val suffix = if (unitSuffix.isNotEmpty()) " $unitSuffix" else ""
                "$displayCurrent / $safeTarget$suffix"
            }
            return GamifiedBadge(
                id = id,
                title = title,
                description = description,
                category = category,
                rarity = rarity,
                visualType = visualType,
                requirementLabel = requirementLabel,
                currentProgress = displayCurrent,
                targetProgress = safeTarget,
                progressText = progressText,
                isUnlocked = isUnlocked,
                isClaimed = isUnlocked && claimedIds.contains(id),
                unlockedDateIso = if (isUnlocked) persistedBadges[id] ?: todayIso else null
            )
        }

        // Build all 28 badges across 6 categories
        val badges = listOf(
            // Category 1: Consistency Quest (5)
            buildBadge(
                id = "streak_3",
                title = "3-Day Streak",
                description = "Stay active for 3 consecutive calendar days.",
                category = BadgeCategory.CONSISTENCY,
                rarity = BadgeRarity.BRONZE,
                visualType = BadgeVisualType.STREAK_3,
                requirementLabel = "3 consecutive active days",
                current = currentStreak,
                target = 3,
                unlockedByCondition = highestStreak >= 3,
                unitSuffix = "days"
            ),
            buildBadge(
                id = "streak_7",
                title = "7-Day Streak",
                description = "Complete a full week of consecutive active days.",
                category = BadgeCategory.CONSISTENCY,
                rarity = BadgeRarity.SILVER,
                visualType = BadgeVisualType.STREAK_7,
                requirementLabel = "7 consecutive active days",
                current = currentStreak,
                target = 7,
                unlockedByCondition = highestStreak >= 7,
                unitSuffix = "days"
            ),
            buildBadge(
                id = "streak_14",
                title = "14-Day Momentum",
                description = "Keep your movement rhythm glowing for two straight weeks.",
                category = BadgeCategory.CONSISTENCY,
                rarity = BadgeRarity.GOLD,
                visualType = BadgeVisualType.STREAK_14,
                requirementLabel = "14 consecutive active days",
                current = currentStreak,
                target = 14,
                unlockedByCondition = highestStreak >= 14,
                unitSuffix = "days"
            ),
            buildBadge(
                id = "streak_30",
                title = "30-Day Unstoppable",
                description = "Achieve a remarkable 30-day consecutive activity streak.",
                category = BadgeCategory.CONSISTENCY,
                rarity = BadgeRarity.LEGENDARY,
                visualType = BadgeVisualType.STREAK_30,
                requirementLabel = "30 consecutive active days",
                current = currentStreak,
                target = 30,
                unlockedByCondition = highestStreak >= 30,
                unitSuffix = "days"
            ),
            buildBadge(
                id = "active_days_100",
                title = "Century Active Days",
                description = "Log physical activity on 100 unique calendar days (breaks allowed).",
                category = BadgeCategory.CONSISTENCY,
                rarity = BadgeRarity.GOLD,
                visualType = BadgeVisualType.ACTIVE_DAYS_100,
                requirementLabel = "100 unique active days",
                current = uniqueActiveDays,
                target = 100,
                unlockedByCondition = uniqueActiveDays >= 100,
                unitSuffix = "days"
            ),

            // Category 2: Exercise Champion (5)
            buildBadge(
                id = "first_activity",
                title = "First Workout",
                description = "Log your very first movement session in FitStreak.",
                category = BadgeCategory.EXERCISE,
                rarity = BadgeRarity.BRONZE,
                visualType = BadgeVisualType.FIRST_WORKOUT,
                requirementLabel = "Log 1 activity session",
                current = records.size,
                target = 1,
                unlockedByCondition = records.isNotEmpty(),
                unitSuffix = "workout"
            ),
            buildBadge(
                id = "cycling_explorer",
                title = "Cycling Explorer",
                description = "Complete 3 Cycling sessions in your activity log.",
                category = BadgeCategory.EXERCISE,
                rarity = BadgeRarity.SILVER,
                visualType = BadgeVisualType.CYCLING_EXPLORER,
                requirementLabel = "3 Cycling sessions",
                current = cyclingSessions,
                target = 3,
                unlockedByCondition = cyclingSessions >= 3,
                unitSuffix = "rides"
            ),
            buildBadge(
                id = "running_explorer",
                title = "Running Explorer",
                description = "Complete 3 Running sessions to build cardiovascular stamina.",
                category = BadgeCategory.EXERCISE,
                rarity = BadgeRarity.SILVER,
                visualType = BadgeVisualType.RUNNING_EXPLORER,
                requirementLabel = "3 Running sessions",
                current = runningSessions,
                target = 3,
                unlockedByCondition = runningSessions >= 3,
                unitSuffix = "runs"
            ),
            buildBadge(
                id = "gym_regular",
                title = "Gym Regular",
                description = "Complete 5 Gym or strength sessions over time.",
                category = BadgeCategory.EXERCISE,
                rarity = BadgeRarity.GOLD,
                visualType = BadgeVisualType.GYM_REGULAR,
                requirementLabel = "5 Gym sessions",
                current = gymSessions,
                target = 5,
                unlockedByCondition = gymSessions >= 5,
                unitSuffix = "sessions"
            ),
            buildBadge(
                id = "multi_activity_champion",
                title = "Multi-Activity Champion",
                description = "Log sessions across 4 or more distinct activity categories.",
                category = BadgeCategory.EXERCISE,
                rarity = BadgeRarity.GOLD,
                visualType = BadgeVisualType.MULTI_ACTIVITY,
                requirementLabel = "4 distinct activity categories",
                current = uniqueCategories,
                target = 4,
                unlockedByCondition = uniqueCategories >= 4,
                unitSuffix = "categories"
            ),

            // Category 3: Hydration Hero (3)
            buildBadge(
                id = "water_first",
                title = "First Water Log",
                description = "Record your first hydration entry in the Hydration tracker.",
                category = BadgeCategory.HYDRATION,
                rarity = BadgeRarity.BRONZE,
                visualType = BadgeVisualType.WATER_FIRST,
                requirementLabel = "Log water intake once",
                current = waterLogs.size,
                target = 1,
                unlockedByCondition = waterLogs.isNotEmpty(),
                unitSuffix = "log"
            ),
            buildBadge(
                id = "water_streak_3",
                title = "3-Day Hydration",
                description = "Reach your daily water target ($safeWaterGoal ml) for 3 consecutive days.",
                category = BadgeCategory.HYDRATION,
                rarity = BadgeRarity.SILVER,
                visualType = BadgeVisualType.WATER_STREAK_3,
                requirementLabel = "3-day daily water goal streak",
                current = currentHydrationStreak,
                target = 3,
                unlockedByCondition = highestHydrationStreak >= 3,
                unitSuffix = "days"
            ),
            buildBadge(
                id = "water_streak_7",
                title = "7-Day Hydration Hero",
                description = "Hit your daily hydration goal ($safeWaterGoal ml) for 7 consecutive days.",
                category = BadgeCategory.HYDRATION,
                rarity = BadgeRarity.GOLD,
                visualType = BadgeVisualType.WATER_STREAK_7,
                requirementLabel = "7-day daily water goal streak",
                current = currentHydrationStreak,
                target = 7,
                unlockedByCondition = highestHydrationStreak >= 7,
                unitSuffix = "days"
            ),

            // Category 4: Walking Explorer (5)
            buildBadge(
                id = "walking_first",
                title = "First Walking Session",
                description = "Log your first Walking workout in FitStreak.",
                category = BadgeCategory.WALKING,
                rarity = BadgeRarity.BRONZE,
                visualType = BadgeVisualType.WALKING_FIRST,
                requirementLabel = "Log 1 Walking session",
                current = walkingRecords.size,
                target = 1,
                unlockedByCondition = walkingRecords.isNotEmpty(),
                unitSuffix = "walk"
            ),
            buildBadge(
                id = "steps_3k",
                title = "3,000 Steps Milestone",
                description = "Record at least 3,000 manual steps in a single day.",
                category = BadgeCategory.WALKING,
                rarity = BadgeRarity.BRONZE,
                visualType = BadgeVisualType.STEPS_3K,
                requirementLabel = "3,000 steps in one day",
                current = maxOf(todaySteps, bestDaySteps),
                target = 3000,
                unlockedByCondition = bestDaySteps >= 3000,
                unitSuffix = "steps"
            ),
            buildBadge(
                id = "steps_6k",
                title = "6,000 Steps Milestone",
                description = "Record at least 6,000 manual steps in a single day.",
                category = BadgeCategory.WALKING,
                rarity = BadgeRarity.SILVER,
                visualType = BadgeVisualType.STEPS_6K,
                requirementLabel = "6,000 steps in one day",
                current = maxOf(todaySteps, bestDaySteps),
                target = 6000,
                unlockedByCondition = bestDaySteps >= 6000,
                unitSuffix = "steps"
            ),
            buildBadge(
                id = "steps_10k",
                title = "10,000 Steps Strider",
                description = "Record at least 10,000 manual steps in a single day.",
                category = BadgeCategory.WALKING,
                rarity = BadgeRarity.GOLD,
                visualType = BadgeVisualType.STEPS_10K,
                requirementLabel = "10,000 steps in one day",
                current = maxOf(todaySteps, bestDaySteps),
                target = 10000,
                unlockedByCondition = bestDaySteps >= 10000,
                unitSuffix = "steps"
            ),
            buildBadge(
                id = "walking_7_days",
                title = "7-Day Walking Rhythm",
                description = "Log walks or hit your daily step target ($safeStepTarget steps) on 7 unique days.",
                category = BadgeCategory.WALKING,
                rarity = BadgeRarity.GOLD,
                visualType = BadgeVisualType.WALKING_7_DAYS,
                requirementLabel = "7 active walking days",
                current = walkingConsistencyDates.size,
                target = 7,
                unlockedByCondition = walkingConsistencyDates.size >= 7,
                unitSuffix = "days"
            ),

            // Category 5: FitStreak Explorer (5)
            buildBadge(
                id = "explorer_first_open",
                title = "First App Activity",
                description = "Open FitStreak and begin tracking your active routine.",
                category = BadgeCategory.EXPLORER,
                rarity = BadgeRarity.BRONZE,
                visualType = BadgeVisualType.EXPLORER_FIRST_OPEN,
                requirementLabel = "Open FitStreak on 1 day",
                current = engagementDaysCount,
                target = 1,
                unlockedByCondition = engagementDaysCount >= 1,
                unitSuffix = "day"
            ),
            buildBadge(
                id = "explorer_3_days",
                title = "3-Day App Check-In",
                description = "Use FitStreak across 3 separate calendar days.",
                category = BadgeCategory.EXPLORER,
                rarity = BadgeRarity.BRONZE,
                visualType = BadgeVisualType.EXPLORER_3_DAYS,
                requirementLabel = "3 unique active app days",
                current = engagementDaysCount,
                target = 3,
                unlockedByCondition = engagementDaysCount >= 3,
                unitSuffix = "days"
            ),
            buildBadge(
                id = "explorer_7_days",
                title = "7-Day App Engagement",
                description = "Check in with FitStreak across 7 unique calendar days.",
                category = BadgeCategory.EXPLORER,
                rarity = BadgeRarity.SILVER,
                visualType = BadgeVisualType.EXPLORER_7_DAYS,
                requirementLabel = "7 unique active app days",
                current = engagementDaysCount,
                target = 7,
                unlockedByCondition = engagementDaysCount >= 7,
                unitSuffix = "days"
            ),
            buildBadge(
                id = "explorer_30_days",
                title = "30-Day Habit Companion",
                description = "Return to FitStreak on 30 unique calendar days.",
                category = BadgeCategory.EXPLORER,
                rarity = BadgeRarity.GOLD,
                visualType = BadgeVisualType.EXPLORER_30_DAYS,
                requirementLabel = "30 unique active app days",
                current = engagementDaysCount,
                target = 30,
                unlockedByCondition = engagementDaysCount >= 30,
                unitSuffix = "days"
            ),
            buildBadge(
                id = "explorer_all_sections",
                title = "All Sections Explored",
                description = "Visit Dashboard, Add, History, Goals, Badges, and Settings.",
                category = BadgeCategory.EXPLORER,
                rarity = BadgeRarity.SILVER,
                visualType = BadgeVisualType.EXPLORER_ALL_SECTIONS,
                requirementLabel = "Explore all $totalSectionsCount app sections",
                current = exploredSectionsCount,
                target = totalSectionsCount,
                unlockedByCondition = exploredSectionsCount >= totalSectionsCount,
                unitSuffix = "sections"
            ),

            // Category 6: Legendary Milestones (5)
            buildBadge(
                id = "minutes_500",
                title = "500 Active Minutes",
                description = "Accumulate 500 lifetime active minutes across all workouts.",
                category = BadgeCategory.LEGENDARY,
                rarity = BadgeRarity.SILVER,
                visualType = BadgeVisualType.MINUTES_500,
                requirementLabel = "500 total active minutes",
                current = totalLifetimeMinutes,
                target = 500,
                unlockedByCondition = totalLifetimeMinutes >= 500,
                unitSuffix = "min"
            ),
            buildBadge(
                id = "minutes_1000",
                title = "1,000 Active Minutes",
                description = "Reach 1,000 lifetime active minutes of intentional movement.",
                category = BadgeCategory.LEGENDARY,
                rarity = BadgeRarity.GOLD,
                visualType = BadgeVisualType.MINUTES_1000,
                requirementLabel = "1,000 total active minutes",
                current = totalLifetimeMinutes,
                target = 1000,
                unlockedByCondition = totalLifetimeMinutes >= 1000,
                unitSuffix = "min"
            ),
            buildBadge(
                id = "minutes_5000",
                title = "5,000 Active Minutes",
                description = "Join the FitStreak hall of fame with 5,000 total active minutes.",
                category = BadgeCategory.LEGENDARY,
                rarity = BadgeRarity.LEGENDARY,
                visualType = BadgeVisualType.MINUTES_5000,
                requirementLabel = "5,000 total active minutes",
                current = totalLifetimeMinutes,
                target = 5000,
                unlockedByCondition = totalLifetimeMinutes >= 5000,
                unitSuffix = "min"
            ),
            buildBadge(
                id = "weekly_goal",
                title = "First Weekly Goal",
                description = "Reach 100% of your weekly active-minute goal.",
                category = BadgeCategory.LEGENDARY,
                rarity = BadgeRarity.GOLD,
                visualType = BadgeVisualType.WEEKLY_GOAL_FIRST,
                requirementLabel = "Complete 1 weekly goal ($safeWeeklyGoal min)",
                current = if (completedWeeklyGoalsCount >= 1 || rollingGoalMet) safeWeeklyGoal else rolling7DaysMinutes,
                target = safeWeeklyGoal,
                unlockedByCondition = completedWeeklyGoalsCount >= 1 || rollingGoalMet,
                unitSuffix = "min"
            ),
            buildBadge(
                id = "weekly_goals_10",
                title = "10 Weekly Goals Legend",
                description = "Complete your weekly active-minute target across 10 distinct weeks.",
                category = BadgeCategory.LEGENDARY,
                rarity = BadgeRarity.LEGENDARY,
                visualType = BadgeVisualType.WEEKLY_GOALS_10,
                requirementLabel = "10 completed weekly goals",
                current = completedWeeklyGoalsCount,
                target = 10,
                unlockedByCondition = completedWeeklyGoalsCount >= 10,
                unitSuffix = "weeks"
            )
        )

        val unlockedBadges = badges.filter { it.isUnlocked }
        val unlockedCount = unlockedBadges.size
        val totalAvailable = badges.size
        val completionPercent = if (totalAvailable > 0) {
            ((unlockedCount.toDouble() / totalAvailable.toDouble()) * 100.0).toInt().coerceIn(0, 100)
        } else 0

        val totalPoints = unlockedBadges.sumOf { it.points }
        val maxPossiblePoints = badges.sumOf { it.points }

        val featuredBadge = badges
            .filter { !it.isUnlocked && it.currentProgress > 0 }
            .maxWithOrNull(compareBy<GamifiedBadge> { it.progressFraction }.thenBy { it.rarity.ordinal })
            ?: badges.firstOrNull { !it.isUnlocked }
            ?: unlockedBadges.maxByOrNull { it.rarity.ordinal }

        val recentlyUnlocked = unlockedBadges.sortedWith(
            compareByDescending<GamifiedBadge> { it.unlockedDateIso ?: "" }
                .thenByDescending { it.rarity.ordinal }
        ).take(6)

        val unclaimedUnlocked = unlockedBadges.filter { !it.isClaimed }

        // 5. Supportive Daily & Weekly Quests (non-punitive)
        val todayRecords = records.filter { it.date == today }
        val todayWalkCount = todayRecords.count { it.category == ActivityCategory.WALKING }

        val dailyQuests = listOf(
            FitnessQuest(
                id = "quest_daily_activity",
                title = "Daily Movement Check-In",
                description = "Log at least 1 activity session today — short sessions count!",
                period = QuestPeriod.DAILY,
                category = BadgeCategory.EXERCISE,
                currentProgress = todayRecords.size.coerceAtMost(1),
                targetProgress = 1,
                unitLabel = "session",
                rewardPoints = 20,
                isCompleted = todayRecords.isNotEmpty()
            ),
            FitnessQuest(
                id = "quest_daily_walk_or_steps",
                title = "Step Out & Move",
                description = "Record a Walking workout or reach $safeStepTarget manual steps today.",
                period = QuestPeriod.DAILY,
                category = BadgeCategory.WALKING,
                currentProgress = if (todayWalkCount > 0 || todaySteps >= safeStepTarget) safeStepTarget else todaySteps,
                targetProgress = safeStepTarget,
                unitLabel = "steps",
                rewardPoints = 25,
                isCompleted = todayWalkCount > 0 || todaySteps >= safeStepTarget
            ),
            FitnessQuest(
                id = "quest_daily_hydration",
                title = "Hydration Refill",
                description = "Log $safeWaterGoal ml of water intake at your own pace today.",
                period = QuestPeriod.DAILY,
                category = BadgeCategory.HYDRATION,
                currentProgress = todayWaterMl.coerceAtMost(safeWaterGoal),
                targetProgress = safeWaterGoal,
                unitLabel = "ml",
                rewardPoints = 20,
                isCompleted = todayWaterMl >= safeWaterGoal
            )
        )

        val currentWeekStart = weekStartDate(today, weekStartDay)
        val currentWeekRecords = records.filter { it.date >= currentWeekStart && it.date <= today }
        val currentWeekActiveDays = currentWeekRecords.map { it.date }.toSet().size
        val currentWeekUniqueCategories = currentWeekRecords.map { it.category }.toSet().size
        val currentWeekMinutes = currentWeekRecords.sumOf { it.minutes }

        val weeklyQuests = listOf(
            FitnessQuest(
                id = "quest_weekly_3_days",
                title = "Balanced 3-Day Rhythm",
                description = "Be active on 3 days this week while leaving room for rest days.",
                period = QuestPeriod.WEEKLY,
                category = BadgeCategory.CONSISTENCY,
                currentProgress = currentWeekActiveDays.coerceAtMost(3),
                targetProgress = 3,
                unitLabel = "days",
                rewardPoints = 50,
                isCompleted = currentWeekActiveDays >= 3
            ),
            FitnessQuest(
                id = "quest_weekly_variety",
                title = "Try Something Different",
                description = "Log 2 different activity categories this week for fresh energy.",
                period = QuestPeriod.WEEKLY,
                category = BadgeCategory.EXERCISE,
                currentProgress = currentWeekUniqueCategories.coerceAtMost(2),
                targetProgress = 2,
                unitLabel = "categories",
                rewardPoints = 45,
                isCompleted = currentWeekUniqueCategories >= 2
            ),
            FitnessQuest(
                id = "quest_weekly_minutes",
                title = "Weekly Active Target",
                description = "Accumulate $safeWeeklyGoal active minutes this week.",
                period = QuestPeriod.WEEKLY,
                category = BadgeCategory.LEGENDARY,
                currentProgress = currentWeekMinutes.coerceAtMost(safeWeeklyGoal),
                targetProgress = safeWeeklyGoal,
                unitLabel = "min",
                rewardPoints = 75,
                isCompleted = currentWeekMinutes >= safeWeeklyGoal
            ),
            FitnessQuest(
                id = "quest_weekly_hydration",
                title = "Hydration Consistency",
                description = "Hit your daily water target on 4 days across the 7-day window.",
                period = QuestPeriod.WEEKLY,
                category = BadgeCategory.HYDRATION,
                currentProgress = weeklyWaterDaysMet.coerceAtMost(4),
                targetProgress = 4,
                unitLabel = "days",
                rewardPoints = 50,
                isCompleted = weeklyWaterDaysMet >= 4
            )
        )

        return AchievementsDashboardState(
            badges = badges,
            unlockedCount = unlockedCount,
            totalAvailableCount = totalAvailable,
            completionPercent = completionPercent,
            currentConsistencyStreak = currentStreak,
            bestConsistencyStreak = bestStreak,
            totalPoints = totalPoints,
            maxPossiblePoints = maxPossiblePoints,
            featuredBadge = featuredBadge,
            recentlyUnlocked = recentlyUnlocked,
            unclaimedUnlocked = unclaimedUnlocked,
            dailyQuests = dailyQuests,
            weeklyQuests = weeklyQuests,
            hydrationSummary = hydrationSummary,
            walkingSummary = walkingSummary,
            engagementDaysCount = engagementDaysCount,
            exploredSectionsCount = exploredSectionsCount,
            totalSectionsCount = totalSectionsCount,
            completedWeeklyGoalsCount = completedWeeklyGoalsCount
        )
    }

    fun weekStartDate(date: CalendarDate, weekStartDay: WeekStartDay): CalendarDate {
        val dayIndex = date.dayOfWeekIndex() // 0 = Sun, 1 = Mon, ... 6 = Sat
        val startIndex = when (weekStartDay) {
            WeekStartDay.SUNDAY -> 0
            WeekStartDay.MONDAY -> 1
            WeekStartDay.SATURDAY -> 6
        }
        val diff = (dayIndex - startIndex + 7) % 7
        return date.minusDays(diff)
    }
}
