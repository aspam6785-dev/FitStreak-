package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BadgeCategory
import com.example.model.GamifiedBadge
import com.example.model.QuestPeriod
import com.example.ui.FitStreakUiState
import com.example.ui.components.AnimatedCounterText
import com.example.ui.components.AnimatedGoalProgressBar
import com.example.ui.components.AnimatedMilestoneRing
import com.example.ui.components.BadgeDetailAndRewardDialog
import com.example.ui.components.BadgeIllustration3D
import com.example.ui.components.BadgeRarityPill
import com.example.ui.components.FitStreakGradientButton
import com.example.ui.components.GlassCard
import com.example.ui.components.HydrationTrackerPanel
import com.example.ui.components.LocalBottomOverlayPadding
import com.example.ui.components.MetricBentoTile
import com.example.ui.components.QuestProgressCard
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.WalkingStepsPanel
import com.example.ui.components.rarityAccentColor
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.fitStreakPalette
import com.example.ui.theme.fitStreakTypography
import java.util.Locale

@Composable
fun AchievementsScreen(
    uiState: FitStreakUiState,
    onAddWaterMl: (Int) -> String? = { null },
    onDeleteWaterLog: (Long) -> Unit = {},
    onUpdateWaterGoalMl: (String) -> String? = { null },
    onAddSteps: (Int) -> String? = { null },
    onDeleteStepLog: (Long) -> Unit = {},
    onUpdateStepTarget: (String) -> String? = { null },
    onClaimBadgeReward: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val achievements = uiState.achievements
    val milestones = uiState.metrics.milestones
    val palette = MaterialTheme.fitStreakPalette

    var selectedCategoryName by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedCategory = selectedCategoryName?.let { name ->
        BadgeCategory.entries.firstOrNull { it.name == name }
    }
    var selectedQuestPeriod by rememberSaveable { mutableStateOf(QuestPeriod.DAILY.name) }
    var inspectedBadgeId by rememberSaveable { mutableStateOf<String?>(null) }
    var celebrationBadgeId by rememberSaveable { mutableStateOf<String?>(null) }
    var dismissedCelebrationIds by rememberSaveable { mutableStateOf(emptyList<String>()) }

    // Trigger reward celebration modal cleanly once for newly unlocked, unclaimed badges
    val pendingCelebration = achievements.unclaimedUnlocked.firstOrNull { badge ->
        badge.id !in dismissedCelebrationIds
    }
    LaunchedEffect(pendingCelebration?.id) {
        if (pendingCelebration != null && celebrationBadgeId == null && inspectedBadgeId == null) {
            celebrationBadgeId = pendingCelebration.id
        }
    }

    val activeDialogBadge = (celebrationBadgeId ?: inspectedBadgeId)?.let { id ->
        achievements.badges.firstOrNull { it.id == id }
    }
    val isCelebrationDialog = celebrationBadgeId != null && activeDialogBadge != null

    if (activeDialogBadge != null) {
        BadgeDetailAndRewardDialog(
            badge = activeDialogBadge,
            isCelebrationMode = isCelebrationDialog || (activeDialogBadge.isUnlocked && !activeDialogBadge.isClaimed),
            onClaimReward = { id ->
                onClaimBadgeReward(id)
                celebrationBadgeId = null
                inspectedBadgeId = null
            },
            onDismiss = {
                if (celebrationBadgeId != null) {
                    dismissedCelebrationIds = dismissedCelebrationIds + celebrationBadgeId!!
                }
                celebrationBadgeId = null
                inspectedBadgeId = null
            }
        )
    }

    val filteredBadges = remember(achievements.badges, selectedCategory) {
        if (selectedCategory == null) {
            achievements.badges
        } else {
            achievements.badges.filter { it.category == selectedCategory }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 600.dp) 3 else 2
        val badgeRows = remember(filteredBadges, columns) {
            filteredBadges.chunked(columns)
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 920.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = LocalBottomOverlayPadding.current
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header + Top Stats Summary
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Achievements & Quests",
                                style = MaterialTheme.fitStreakTypography.screenHeading,
                                color = TextPrimary
                            )
                            Text(
                                text = "${achievements.unlockedCount} of ${achievements.totalAvailableCount} badges unlocked • ${achievements.totalPoints} pts",
                                style = MaterialTheme.fitStreakTypography.secondaryDescription,
                                color = TextSecondary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = AmberStreak.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, AmberStreak.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = "Consistency streak",
                                    tint = AmberStreak,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${achievements.currentConsistencyStreak}d streak",
                                    style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = AmberStreak
                                )
                            }
                        }
                    }

                    // Top 4 Summary Tiles with Animated Ring & Counters
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassCard(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("achievements_summary_badges"),
                            borderColor = PurpleGlow.copy(alpha = 0.38f),
                            accentTint = PurpleGlow,
                            contentPadding = 14.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Badges Earned",
                                        style = MaterialTheme.fitStreakTypography.kpiLabel,
                                        color = TextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    AnimatedCounterText(
                                        targetValue = achievements.unlockedCount,
                                        suffix = "/${achievements.totalAvailableCount}",
                                        style = MaterialTheme.fitStreakTypography.kpiNumber,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "${achievements.completionPercent}% complete",
                                        style = MaterialTheme.fitStreakTypography.secondaryDescription,
                                        color = CyanElectric
                                    )
                                }
                                AnimatedMilestoneRing(
                                    progressFraction = achievements.completionPercent / 100f,
                                    ringColors = listOf(PurplePrimary, ElectricBlue, CyanElectric),
                                    size = 56.dp,
                                    strokeWidth = 6.dp
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = AmberStreak,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        GlassCard(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("achievements_summary_points"),
                            borderColor = CyanElectric.copy(alpha = 0.38f),
                            accentTint = CyanElectric,
                            contentPadding = 14.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Total Points",
                                        style = MaterialTheme.fitStreakTypography.kpiLabel,
                                        color = TextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    AnimatedCounterText(
                                        targetValue = achievements.totalPoints,
                                        style = MaterialTheme.fitStreakTypography.kpiNumber,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Best streak: ${achievements.bestConsistencyStreak}d",
                                        style = MaterialTheme.fitStreakTypography.secondaryDescription,
                                        color = AmberStreak
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(CyanElectric.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Stars,
                                        contentDescription = null,
                                        tint = CyanElectric,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Unclaimed Reward Banner (if user dismissed earlier or unlocked multiple badges)
            if (achievements.unclaimedUnlocked.isNotEmpty()) {
                item {
                    val nextReward = achievements.unclaimedUnlocked.first()
                    GlassCard(
                        borderColor = AmberStreak.copy(alpha = 0.65f),
                        accentTint = AmberStreak,
                        contentPadding = 14.dp,
                        onClick = { celebrationBadgeId = nextReward.id }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = "Reward ready",
                                    tint = AmberStreak,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "${achievements.unclaimedUnlocked.size} Reward Ready to Claim",
                                        style = MaterialTheme.fitStreakTypography.cardHeading,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Tap to celebrate \"${nextReward.title}\" (+${nextReward.points} pts)",
                                        style = MaterialTheme.fitStreakTypography.secondaryDescription,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            FitStreakGradientButton(
                                onClick = { celebrationBadgeId = nextReward.id },
                                gradientColors = listOf(AmberStreak, PurplePrimary),
                                modifier = Modifier.height(40.dp)
                            ) {
                                Text(
                                    text = "Claim",
                                    style = MaterialTheme.fitStreakTypography.secondaryDescription.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = TextOnAccent
                                )
                            }
                        }
                    }
                }
            }

            // Category Tabs: All | Consistency | Exercise | Hydration | Walking | Explorer | Legendary
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("achievement_category_tabs")
                ) {
                    item {
                        CategoryFilterTab(
                            label = "All",
                            countText = "${achievements.unlockedCount}/${achievements.totalAvailableCount}",
                            selected = selectedCategory == null,
                            accent = palette.accentPrimary,
                            onClick = { selectedCategoryName = null },
                            modifier = Modifier.testTag("achievement_tab_all")
                        )
                    }
                    items(BadgeCategory.entries) { category ->
                        val catBadges = achievements.badges.filter { it.category == category }
                        val catUnlocked = catBadges.count { it.isUnlocked }
                        val catAccent = when (category) {
                            BadgeCategory.CONSISTENCY -> AmberStreak
                            BadgeCategory.EXERCISE -> PurpleGlow
                            BadgeCategory.HYDRATION -> CyanElectric
                            BadgeCategory.WALKING -> EmeraldPulse
                            BadgeCategory.EXPLORER -> ElectricBlueBright
                            BadgeCategory.LEGENDARY -> Color(0xFFC084FC)
                        }
                        CategoryFilterTab(
                            label = category.label,
                            countText = "$catUnlocked/${catBadges.size}",
                            selected = selectedCategory == category,
                            accent = catAccent,
                            onClick = { selectedCategoryName = category.name },
                            modifier = Modifier.testTag("achievement_tab_${category.name.lowercase()}")
                        )
                    }
                }
            }

            // Category-gated Hydration Tracker (ONLY visible inside Hydration category)
            if (selectedCategory == BadgeCategory.HYDRATION) {
                item {
                    StaggeredEntrance(index = 0) {
                        HydrationTrackerPanel(
                            summary = achievements.hydrationSummary,
                            onAddWaterMl = onAddWaterMl,
                            onDeleteWaterLog = onDeleteWaterLog,
                            onUpdateWaterGoalMl = onUpdateWaterGoalMl
                        )
                    }
                }
            }

            // Category-gated Walking & Manual Step Tracker (inside Walking category)
            if (selectedCategory == BadgeCategory.WALKING) {
                item {
                    StaggeredEntrance(index = 0) {
                        WalkingStepsPanel(
                            summary = achievements.walkingSummary,
                            onAddSteps = onAddSteps,
                            onDeleteStepLog = onDeleteStepLog,
                            onUpdateStepTarget = onUpdateStepTarget
                        )
                    }
                }
            }

            // Featured Achievement Card
            val featured = if (selectedCategory == null) {
                achievements.featuredBadge
            } else {
                filteredBadges.firstOrNull { !it.isUnlocked && it.currentProgress > 0 }
                    ?: filteredBadges.firstOrNull { !it.isUnlocked }
                    ?: filteredBadges.firstOrNull()
            }
            if (featured != null) {
                item {
                    FeaturedAchievementCard(
                        badge = featured,
                        onClick = { inspectedBadgeId = featured.id }
                    )
                }
            }

            // Daily & Weekly Quests Section (only on All view or matching category)
            if (selectedCategory == null) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Active Quests",
                                style = MaterialTheme.fitStreakTypography.chartTitle,
                                color = TextPrimary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                QuestPeriod.entries.forEach { period ->
                                    val active = selectedQuestPeriod == period.name
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (active) {
                                            palette.accentPrimary.copy(alpha = 0.28f)
                                        } else {
                                            Color(0x14FFFFFF)
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            if (active) palette.accentOnSurface else GlassBorder
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 36.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable { selectedQuestPeriod = period.name }
                                            .testTag("quest_period_${period.name.lowercase()}")
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (period == QuestPeriod.DAILY) "Daily" else "Weekly",
                                                style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = if (active) TextPrimary else TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        val quests = if (selectedQuestPeriod == QuestPeriod.DAILY.name) {
                            achievements.dailyQuests
                        } else {
                            achievements.weeklyQuests
                        }
                        quests.forEach { quest ->
                            QuestProgressCard(quest = quest)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FavoriteBorder,
                                contentDescription = null,
                                tint = EmeraldPulse,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Rest days support recovery — missed quests never revoke unlocked badges or points.",
                                style = MaterialTheme.fitStreakTypography.chartAxisLabel,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            // Badge Collection Grid Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedCategory == null) {
                            "Badge Collection (${filteredBadges.size})"
                        } else {
                            "${selectedCategory.label} Badges (${filteredBadges.size})"
                        },
                        style = MaterialTheme.fitStreakTypography.chartTitle,
                        color = TextPrimary
                    )
                    Text(
                        text = "Tap any badge for details",
                        style = MaterialTheme.fitStreakTypography.chartAxisLabel,
                        color = TextMuted
                    )
                }
            }

            // Badge Collection Grid Rows
            items(badgeRows.size) { rowIndex ->
                val rowBadges = badgeRows[rowIndex]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowBadges.forEach { badge ->
                        BadgeCollectionGridCard(
                            badge = badge,
                            onClick = { inspectedBadgeId = badge.id },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                    repeat(columns - rowBadges.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // Recently Unlocked Strip
            if (achievements.recentlyUnlocked.isNotEmpty() && selectedCategory == null) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Recently Unlocked",
                            style = MaterialTheme.fitStreakTypography.chartTitle,
                            color = TextPrimary
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(achievements.recentlyUnlocked, key = { "recent_${it.id}" }) { badge ->
                                val accent = rarityAccentColor(badge.rarity)
                                GlassCard(
                                    modifier = Modifier
                                        .width(172.dp)
                                        .testTag("recent_badge_${badge.id}"),
                                    borderColor = accent.copy(alpha = 0.45f),
                                    accentTint = accent,
                                    contentPadding = 12.dp,
                                    onClick = { inspectedBadgeId = badge.id }
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        BadgeIllustration3D(
                                            badge = badge,
                                            size = 64.dp,
                                            animateUnlockPulse = false
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = badge.title,
                                            style = MaterialTheme.fitStreakTypography.kpiLabel.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = badge.unlockedDateIso ?: "Unlocked",
                                            style = MaterialTheme.fitStreakTypography.chartAxisLabel,
                                            color = EmeraldPulse
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Personal Milestones with Animated Progress Ring
            item {
                Text(
                    text = "Personal Milestones",
                    style = MaterialTheme.fitStreakTypography.chartTitle,
                    color = TextPrimary
                )
            }

            item {
                GlassCard(borderColor = CyanElectric.copy(alpha = 0.35f), accentTint = CyanElectric) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Next Lifetime Minute Milestone",
                                style = MaterialTheme.fitStreakTypography.cardHeading,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${milestones.totalLifetimeMinutes} / ${milestones.nextMinuteMilestone} active minutes",
                                style = MaterialTheme.fitStreakTypography.goalRemainingMinutes,
                                color = CyanElectric
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Explorer check-ins: ${achievements.engagementDaysCount}d • Sections: ${achievements.exploredSectionsCount}/${achievements.totalSectionsCount}",
                                style = MaterialTheme.fitStreakTypography.chartAxisLabel,
                                color = TextMuted
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        AnimatedMilestoneRing(
                            progressFraction = milestones.milestoneProgressFraction,
                            ringColors = listOf(PurplePrimary, ElectricBlue, CyanElectric),
                            size = 68.dp,
                            strokeWidth = 6.dp
                        ) {
                            Text(
                                text = "${(milestones.milestoneProgressFraction * 100).toInt()}%",
                                style = MaterialTheme.fitStreakTypography.secondaryDescription.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TextPrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    AnimatedGoalProgressBar(
                        progressFraction = milestones.milestoneProgressFraction,
                        height = 10.dp
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricBentoTile(
                            label = "Lifetime Active",
                            value = "${milestones.totalLifetimeMinutes}m",
                            numericValue = milestones.totalLifetimeMinutes,
                            numericSuffix = "m",
                            subtext = "${milestones.totalSessions} total sessions",
                            accentColor = CyanElectric,
                            icon = {},
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        MetricBentoTile(
                            label = "Longest Session",
                            value = "${milestones.longestSessionMinutes}m",
                            numericValue = milestones.longestSessionMinutes,
                            numericSuffix = "m",
                            subtext = "Single workout peak",
                            accentColor = PurpleGlow,
                            icon = {},
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricBentoTile(
                            label = "Average Energy",
                            value = if (milestones.totalSessions > 0) {
                                String.format(Locale.US, "%.1f/5", milestones.averageEnergyRating)
                            } else "—",
                            subtext = "Post-activity rating",
                            accentColor = AmberStreak,
                            icon = {},
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        MetricBentoTile(
                            label = "Variety",
                            value = "${milestones.uniqueCategoriesCount}/8",
                            numericValue = milestones.uniqueCategoriesCount,
                            numericSuffix = "/8",
                            subtext = milestones.topCategory?.label ?: "No top activity",
                            accentColor = ElectricBlueBright,
                            icon = {},
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun CategoryFilterTab(
    label: String,
    countText: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent.copy(alpha = 0.24f) else Color(0x16FFFFFF),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) accent.copy(alpha = 0.78f) else GlassBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.fitStreakTypography.secondaryDescription.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) TextPrimary else TextSecondary
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (selected) accent.copy(alpha = 0.28f) else Color(0x1AFFFFFF)
            ) {
                Text(
                    text = countText,
                    style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = if (selected) TextPrimary else TextMuted,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun FeaturedAchievementCard(
    badge: GamifiedBadge,
    onClick: () -> Unit
) {
    val accent = rarityAccentColor(badge.rarity)
    GlassCard(
        modifier = Modifier.testTag("featured_achievement_card"),
        borderColor = accent.copy(alpha = 0.50f),
        accentTint = accent,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BadgeIllustration3D(
                badge = badge,
                size = 84.dp,
                animateUnlockPulse = true
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MilitaryTech,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (badge.isUnlocked) "FEATURED BADGE" else "NEXT MILESTONE",
                        style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = accent
                    )
                    BadgeRarityPill(rarity = badge.rarity, isUnlocked = badge.isUnlocked)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = badge.title,
                    style = MaterialTheme.fitStreakTypography.cardHeading,
                    color = TextPrimary
                )
                Text(
                    text = badge.requirementLabel,
                    style = MaterialTheme.fitStreakTypography.secondaryDescription,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                AnimatedGoalProgressBar(
                    progressFraction = badge.progressFraction,
                    height = 8.dp,
                    completed = badge.isUnlocked
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = badge.progressText,
                        style = MaterialTheme.fitStreakTypography.chartAxisLabel,
                        color = if (badge.isUnlocked) EmeraldPulse else CyanElectric
                    )
                    Text(
                        text = "${badge.completionPercent}% • +${badge.points} pts",
                        style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun BadgeCollectionGridCard(
    badge: GamifiedBadge,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = if (badge.isUnlocked) rarityAccentColor(badge.rarity) else TextMuted
    GlassCard(
        modifier = modifier.testTag("badge_card_${badge.id}"),
        borderColor = if (badge.isUnlocked) accent.copy(alpha = 0.55f) else GlassBorder,
        accentTint = if (badge.isUnlocked) accent else PurplePrimary,
        cornerRadius = 20.dp,
        contentPadding = 12.dp,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BadgeRarityPill(rarity = badge.rarity, isUnlocked = badge.isUnlocked)
                if (badge.isUnlocked) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = "Unlocked",
                        tint = EmeraldPulse,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Text(
                        text = "+${badge.points}",
                        style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(contentAlignment = Alignment.Center) {
                AnimatedMilestoneRing(
                    progressFraction = badge.progressFraction,
                    ringColors = if (badge.isUnlocked) {
                        listOf(accent, CyanElectric)
                    } else {
                        listOf(PurpleGlow.copy(alpha = 0.85f), CyanElectric.copy(alpha = 0.75f))
                    },
                    size = 82.dp,
                    strokeWidth = 4.dp
                ) {
                    BadgeIllustration3D(
                        badge = badge,
                        size = 70.dp,
                        animateUnlockPulse = badge.isUnlocked && !badge.isClaimed
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = badge.title,
                style = MaterialTheme.fitStreakTypography.kpiLabel.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = if (badge.isUnlocked) TextPrimary else TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = badge.requirementLabel,
                style = MaterialTheme.fitStreakTypography.chartAxisLabel,
                color = TextMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = when {
                    badge.isUnlocked && !badge.isClaimed -> AmberStreak.copy(alpha = 0.22f)
                    badge.isUnlocked -> EmeraldPulse.copy(alpha = 0.16f)
                    else -> Color(0x14FFFFFF)
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = when {
                        badge.isUnlocked && !badge.isClaimed -> AmberStreak.copy(alpha = 0.55f)
                        badge.isUnlocked -> EmeraldPulse.copy(alpha = 0.42f)
                        else -> GlassBorder
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                val statusLabel = when {
                    badge.isUnlocked && !badge.isClaimed -> "Claim +${badge.points} pts"
                    badge.isUnlocked -> "${badge.unlockedDateIso ?: "Unlocked"}"
                    else -> "${badge.progressText} (${badge.completionPercent}%)"
                }
                Text(
                    text = statusLabel,
                    style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = when {
                        badge.isUnlocked && !badge.isClaimed -> AmberStreak
                        badge.isUnlocked -> EmeraldPulse
                        else -> TextSecondary
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
        }
    }
}
