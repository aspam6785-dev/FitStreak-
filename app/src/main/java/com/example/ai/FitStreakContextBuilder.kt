package com.example.ai

import com.example.domain.DashboardMetrics
import com.example.model.AchievementsDashboardState
import com.example.model.ActivityRecord
import com.example.model.FitStreakSettings

object FitStreakContextBuilder {

    /**
     * Builds a concise, anonymized workout summary when the user allows Personalized FitStreak Context.
     * Returns null when disabled so zero local workout history leaves the device.
     */
    fun buildSummary(
        enabled: Boolean,
        metrics: DashboardMetrics,
        achievements: AchievementsDashboardState,
        records: List<ActivityRecord>,
        settings: FitStreakSettings
    ): String? {
        if (!enabled) return null

        val categoryTotals = records
            .groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.minutes } }
            .entries
            .sortedByDescending { it.value }
            .take(5)
            .joinToString(", ") { "${it.key.label}: ${it.value} min" }
            .ifBlank { "No logged activities yet" }

        val recentSummary = records
            .take(4)
            .joinToString("; ") { "${it.title} (${it.category.label}, ${it.minutes} min, ${it.date.isoString})" }
            .ifBlank { "None" }

        val unlockedBadgeTitles = achievements.badges
            .filter { it.isUnlocked }
            .take(6)
            .joinToString(", ") { it.title }
            .ifBlank { "None unlocked yet" }

        return buildString {
            appendLine("[User FitStreak Context]")
            appendLine("- Weekly goal: ${metrics.totalWeeklyMinutes}/${metrics.weeklyGoalMinutes} active min (${metrics.progressPercent}%, ${metrics.remainingMinutes} min remaining)")
            appendLine("- Current activity streak: ${metrics.currentStreakDays} day(s); longest streak: ${metrics.bestStreakDays} day(s)")
            appendLine("- Total lifetime activities: ${metrics.milestones.totalSessions}; total active minutes: ${metrics.milestones.totalLifetimeMinutes}")
            appendLine("- Top categories by minutes: $categoryTotals")
            appendLine("- Recent sessions: $recentSummary")
            appendLine("- Walking steps today: ${achievements.walkingSummary.todaySteps}/${achievements.walkingSummary.dailyStepTarget}; Hydration today: ${achievements.hydrationSummary.todayWaterMl}/${achievements.hydrationSummary.dailyGoalMl} ml")
            appendLine("- Preferred sport/category: ${settings.preferredActivityCategory.label}")
            appendLine("- Achievement progress: ${achievements.unlockedCount}/${achievements.totalAvailableCount} badges (${achievements.totalPoints} pts). Highlights: $unlockedBadgeTitles")
        }.trim()
    }
}
