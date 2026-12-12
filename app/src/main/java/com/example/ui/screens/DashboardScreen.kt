package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.ActivitySuggestion
import com.example.domain.WeeklyAchievementStatus
import com.example.model.ActivityCategory
import com.example.model.ActivityRecord
import com.example.model.CalendarDate
import com.example.ui.FitStreakUiState
import com.example.ui.components.ActivityRecordCard
import com.example.ui.components.AnimatedCounterText
import com.example.ui.components.AnimatedGoalProgressBar
import com.example.ui.components.CategoryDoughnutChart
import com.example.ui.components.Daily7DayBarChart
import com.example.ui.components.DashboardSkeletonLoader
import com.example.ui.components.FitStreakBrandHeader
import com.example.ui.components.FitStreakGradientButton
import com.example.ui.components.GlassCard
import com.example.ui.components.MetricBentoTile
import com.example.ui.components.SmartAlertBanner
import com.example.ui.components.StaggeredEntrance
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.CyanSoft
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.PurpleSoft
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextOnCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    uiState: FitStreakUiState,
    onNavigateToAdd: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToGoals: () -> Unit,
    onNavigateToAchievements: () -> Unit,
    onFilterHistoryByCategory: (ActivityCategory) -> Unit,
    onFilterHistoryByDate: (CalendarDate) -> Unit,
    onEditActivity: (ActivityRecord) -> Unit,
    onDeleteActivity: (ActivityRecord) -> Unit,
    onLoadSampleData: () -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onLogTimerSession: () -> Unit,
    onLogSuggestion: (ActivitySuggestion) -> Unit,
    modifier: Modifier = Modifier
) {
    val metrics = uiState.metrics
    val summary = metrics.weeklySummary

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 700.dp

        if (uiState.isLoading) {
            DashboardSkeletonLoader(
                modifier = Modifier
                    .widthIn(max = 1120.dp)
                    .align(Alignment.TopCenter)
            )
            return@BoxWithConstraints
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1120.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                StaggeredEntrance(index = 0) {
                    FitStreakBrandHeader(streakDays = metrics.currentStreakDays)
                }
            }

            // V2 Gradient Quick Action Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FitStreakGradientButton(
                        onClick = onNavigateToAdd,
                        gradientColors = listOf(PurplePrimary, ElectricBlue),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("dashboard_add_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Log Activity",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    if (uiState.allRecords.isEmpty()) {
                        OutlinedButton(
                            onClick = onLoadSampleData,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CyanElectric.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("dashboard_load_sample_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Science,
                                contentDescription = null,
                                tint = CyanElectric,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Demo Data",
                                color = CyanElectric,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            // Smart Alerts
            items(metrics.smartAlerts, key = { it.id }) { alert ->
                SmartAlertBanner(
                    alert = alert,
                    onClick = {
                        if (alert.id == "inactive_3_days") {
                            onNavigateToAdd()
                        } else {
                            onNavigateToGoals()
                        }
                    },
                    modifier = Modifier.testTag("smart_alert_${alert.id}")
                )
            }

            // Advanced Analytics KPI Bento Grid:
            // Total Active Minutes, Unique Active Days, Avg Min/Active Day,
            // Activity Streak, Remaining Goal Minutes
            item {
                StaggeredEntrance(index = 1) {
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MetricBentoTile(
                                label = "Total Active",
                                value = "${metrics.totalWeeklyMinutes}m",
                                numericValue = metrics.totalWeeklyMinutes,
                                numericSuffix = "m",
                                subtext = "Last 7 days",
                                accentColor = PurpleGlow,
                                icon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = null,
                                        tint = PurpleGlow,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                onClick = onNavigateToHistory,
                                modifier = Modifier.weight(1f)
                            )
                            MetricBentoTile(
                                label = "Active Days",
                                value = "${metrics.activeDaysLast7Days}/7",
                                numericValue = metrics.activeDaysLast7Days,
                                numericSuffix = "/7",
                                subtext = "Unique days",
                                accentColor = ElectricBlueBright,
                                icon = {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarToday,
                                        contentDescription = null,
                                        tint = ElectricBlueBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                onClick = onNavigateToHistory,
                                modifier = Modifier.weight(1f)
                            )
                            MetricBentoTile(
                                label = "Avg / Active Day",
                                value = "${summary.avgMinutesPerActiveDay}m",
                                numericValue = summary.avgMinutesPerActiveDay,
                                numericSuffix = "m",
                                subtext = "${summary.sessionsCount} sessions",
                                accentColor = CyanElectric,
                                icon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Speed,
                                        contentDescription = null,
                                        tint = CyanElectric,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                onClick = onNavigateToHistory,
                                modifier = Modifier.weight(1f)
                            )
                            MetricBentoTile(
                                label = "Remaining Goal",
                                value = if (metrics.isGoalCompleted) "0m" else "${metrics.remainingMinutes}m",
                                numericValue = if (metrics.isGoalCompleted) 0 else metrics.remainingMinutes,
                                numericSuffix = "m",
                                subtext = if (metrics.isGoalCompleted) "Goal met!" else "Of ${metrics.weeklyGoalMinutes}m goal",
                                accentColor = if (metrics.isGoalCompleted) EmeraldPulse else ElectricBlueBright,
                                icon = {
                                    Icon(
                                        imageVector = Icons.Rounded.HourglassBottom,
                                        contentDescription = null,
                                        tint = if (metrics.isGoalCompleted) EmeraldPulse else ElectricBlueBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                onClick = onNavigateToGoals,
                                modifier = Modifier.weight(1f)
                            )
                            MetricBentoTile(
                                label = "Activity Streak",
                                value = "${metrics.currentStreakDays}d",
                                numericValue = metrics.currentStreakDays,
                                numericSuffix = "d",
                                subtext = "Best: ${metrics.bestStreakDays}d",
                                accentColor = AmberStreak,
                                icon = {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = AmberStreak,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                onClick = onNavigateToAchievements,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MetricBentoTile(
                                    label = "Total Active",
                                    value = "${metrics.totalWeeklyMinutes}m",
                                    numericValue = metrics.totalWeeklyMinutes,
                                    numericSuffix = "m",
                                    subtext = "Last 7 days",
                                    accentColor = PurpleGlow,
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Timer,
                                            contentDescription = null,
                                            tint = PurpleGlow,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    onClick = onNavigateToHistory,
                                    modifier = Modifier.weight(1f)
                                )
                                MetricBentoTile(
                                    label = "Active Days",
                                    value = "${metrics.activeDaysLast7Days}/7",
                                    numericValue = metrics.activeDaysLast7Days,
                                    numericSuffix = "/7",
                                    subtext = "Unique days",
                                    accentColor = ElectricBlueBright,
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Rounded.CalendarToday,
                                            contentDescription = null,
                                            tint = ElectricBlueBright,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    onClick = onNavigateToHistory,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MetricBentoTile(
                                    label = "Avg / Active Day",
                                    value = "${summary.avgMinutesPerActiveDay}m",
                                    numericValue = summary.avgMinutesPerActiveDay,
                                    numericSuffix = "m",
                                    subtext = "${summary.sessionsCount} sessions",
                                    accentColor = CyanElectric,
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Speed,
                                            contentDescription = null,
                                            tint = CyanElectric,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    onClick = onNavigateToHistory,
                                    modifier = Modifier.weight(1f)
                                )
                                MetricBentoTile(
                                    label = "Activity Streak",
                                    value = "${metrics.currentStreakDays}d",
                                    numericValue = metrics.currentStreakDays,
                                    numericSuffix = "d",
                                    subtext = "Best: ${metrics.bestStreakDays}d",
                                    accentColor = AmberStreak,
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = AmberStreak,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    onClick = onNavigateToAchievements,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Weekly Goal Progress Visualization + Remaining Minutes
            item {
                StaggeredEntrance(index = 2) {
                    GlassCard(
                        borderColor = PurplePrimary.copy(alpha = 0.45f),
                        onClick = onNavigateToGoals
                    ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Weekly Goal Progress",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "${metrics.windowStart.shortDisplay} – ${metrics.today.shortDisplay} • Target ${metrics.weeklyGoalMinutes}m",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        TextButton(onClick = onNavigateToGoals) {
                            Text(
                                text = "Edit Goal",
                                color = CyanElectric,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    AnimatedGoalProgressBar(
                        progressFraction = metrics.progressFraction,
                        completed = metrics.isGoalCompleted,
                        height = 14.dp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedCounterText(
                            targetValue = metrics.progressPercent,
                            suffix = "% completed",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (metrics.isGoalCompleted) EmeraldPulse else CyanElectric
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (metrics.isGoalCompleted) EmeraldSoft else PurpleSoft,
                            border = BorderStroke(
                                1.dp,
                                if (metrics.isGoalCompleted) EmeraldPulse.copy(alpha = 0.5f)
                                else PurplePrimary.copy(alpha = 0.45f)
                            )
                        ) {
                            Text(
                                text = if (metrics.isGoalCompleted) {
                                    "0 min left (+${metrics.totalWeeklyMinutes - metrics.weeklyGoalMinutes}m)"
                                } else {
                                    "${metrics.remainingMinutes} min remaining"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = if (metrics.isGoalCompleted) EmeraldPulse else TextPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    }
                }
            }

            // Charts: Weekly Activity Bar Chart (7 Calendar Days) & Activity Category Doughnut Chart
            item {
                StaggeredEntrance(index = 3) {
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Daily7DayBarChart(
                                points = metrics.dailyPoints,
                                onFilterByDate = onFilterHistoryByDate,
                                modifier = Modifier.weight(1f)
                            )
                            CategoryDoughnutChart(
                                breakdown = metrics.categoryBreakdown,
                                totalMinutes = metrics.totalWeeklyMinutes,
                                onFilterByCategory = onFilterHistoryByCategory,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Daily7DayBarChart(
                                points = metrics.dailyPoints,
                                onFilterByDate = onFilterHistoryByDate
                            )
                            CategoryDoughnutChart(
                                breakdown = metrics.categoryBreakdown,
                                totalMinutes = metrics.totalWeeklyMinutes,
                                onFilterByCategory = onFilterHistoryByCategory
                            )
                        }
                    }
                }
            }

            // Weekly Achievement Status Card
            item {
                val status = metrics.weeklyAchievementStatus
                val statusAccent = when (status) {
                    WeeklyAchievementStatus.COMPLETED -> EmeraldPulse
                    WeeklyAchievementStatus.STRONG_MOMENTUM -> CyanElectric
                    WeeklyAchievementStatus.IN_PROGRESS -> ElectricBlueBright
                    WeeklyAchievementStatus.NEEDS_START -> PurpleGlow
                }
                GlassCard(
                    borderColor = statusAccent.copy(alpha = 0.45f),
                    onClick = onNavigateToAchievements
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(statusAccent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = "Weekly achievement status",
                                    tint = statusAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Weekly Achievement Status",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextMuted
                                )
                                Text(
                                    text = status.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = statusAccent
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CyanSoft,
                            border = BorderStroke(1.dp, CyanElectric.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "${metrics.unlockedBadgesCount}/${metrics.badges.size} Badges",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = CyanElectric,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = status.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        metrics.badges.forEach { badge ->
                            val chipAccent = if (badge.isUnlocked) EmeraldPulse else TextMuted
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (badge.isUnlocked) EmeraldSoft else PurpleSoft.copy(alpha = 0.4f),
                                border = BorderStroke(
                                    1.dp,
                                    if (badge.isUnlocked) EmeraldPulse.copy(alpha = 0.5f) else GlassBorder
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (badge.isUnlocked) Icons.Rounded.Verified else Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = chipAccent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = badge.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (badge.isUnlocked) TextPrimary else TextMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Movement Timer
            item {
                val timer = uiState.timerState
                val mins = timer.elapsedSeconds / 60
                val secs = timer.elapsedSeconds % 60
                val formattedTimer = String.format(Locale.US, "%02d:%02d", mins, secs)

                GlassCard(borderColor = ElectricBlue.copy(alpha = 0.4f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Movement Timer",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Track live movement & log directly",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        Text(
                            text = formattedTimer,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (timer.isRunning) CyanElectric else TextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FitStreakGradientButton(
                            onClick = onToggleTimer,
                            gradientColors = if (timer.isRunning) {
                                listOf(AmberStreak, PurplePrimary)
                            } else {
                                listOf(ElectricBlue, CyanElectric)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("timer_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (timer.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (timer.isRunning) "Pause" else "Start")
                        }

                        OutlinedButton(
                            onClick = onResetTimer,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GlassBorder),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("timer_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Reset timer",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        if (timer.elapsedSeconds > 0) {
                            Button(
                                onClick = onLogTimerSession,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyanElectric,
                                    contentColor = TextOnCyan
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("timer_log_button")
                            ) {
                                Text("Log", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Personalized Coach Note & Actionable Activity Suggestions
            item {
                GlassCard(borderColor = PurplePrimary.copy(alpha = 0.35f)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Rounded.TipsAndUpdates,
                            contentDescription = "Fitness tip",
                            tint = PurpleGlow,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Motivational Suggestions",
                                style = MaterialTheme.typography.labelLarge,
                                color = PurpleGlow
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = metrics.motivationalTip,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }

                    if (metrics.activitySuggestions.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            metrics.activitySuggestions.forEach { suggestion ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = PurpleSoft.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, suggestion.suggestedCategory.accentColor.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = suggestion.suggestedCategory.icon,
                                                contentDescription = null,
                                                tint = suggestion.suggestedCategory.accentColor,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = suggestion.title,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = TextPrimary
                                                )
                                                Text(
                                                    text = suggestion.reason,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextMuted
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        TextButton(
                                            onClick = { onLogSuggestion(suggestion) },
                                            modifier = Modifier.testTag("suggestion_try_${suggestion.id}")
                                        ) {
                                            Text("Try", color = CyanElectric, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Recent Five Activity Records
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Activities",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    if (uiState.allRecords.isNotEmpty()) {
                        TextButton(onClick = onNavigateToHistory) {
                            Text(
                                text = "View All (${uiState.allRecords.size})",
                                color = CyanElectric
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = CyanElectric,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            if (metrics.recentActivities.isEmpty()) {
                item {
                    GlassCard {
                        Image(
                            painter = painterResource(id = R.drawable.img_fitstreak_empty_1796999005550),
                            contentDescription = "FitStreak empty illustration",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(154.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Ready for your first streak?",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Log a workout now or load fictional demo records to preview charts, badges, and smart alerts.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FitStreakGradientButton(
                                onClick = onNavigateToAdd,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Add Activity", color = TextOnAccent)
                            }
                            OutlinedButton(
                                onClick = onLoadSampleData,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CyanElectric.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Load Demo", color = CyanElectric)
                            }
                        }
                    }
                }
            } else {
                items(metrics.recentActivities, key = { it.id }) { record ->
                    ActivityRecordCard(
                        record = record,
                        onEdit = onEditActivity,
                        onDelete = onDeleteActivity
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
