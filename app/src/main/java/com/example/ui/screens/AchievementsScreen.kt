package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.FitStreakUiState
import com.example.ui.components.AnimatedCounterText
import com.example.ui.components.AnimatedGoalProgressBar
import com.example.ui.components.GlassCard
import com.example.ui.components.MetricBentoTile
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.rememberReducedMotion
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun AchievementsScreen(
    uiState: FitStreakUiState,
    modifier: Modifier = Modifier
) {
    val metrics = uiState.metrics
    val milestones = metrics.milestones
    val unlockedCount = metrics.badges.count { it.isUnlocked }
    val reducedMotion = rememberReducedMotion()
    val unlockGlowAlpha = if (reducedMotion) {
        0.58f
    } else {
        val transition = rememberInfiniteTransition(label = "badge_unlock_pulse")
        val alpha by transition.animateFloat(
            initialValue = 0.42f,
            targetValue = 0.85f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "badge_border_pulse"
        )
        alpha
    }
    val unlockIconScale = if (reducedMotion) 1f else 0.96f + (unlockGlowAlpha - 0.42f) * 0.18f

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 880.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Achievements & Streaks",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "$unlockedCount of ${metrics.badges.size} badges unlocked",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            // Streak Hero Card
            item {
                StaggeredEntrance(index = 0) {
                    GlassCard(borderColor = AmberStreak.copy(alpha = 0.45f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(AmberSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = "Streak flame",
                                        tint = AmberStreak,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = "Consecutive Day Streak",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "All-time best: ${metrics.bestStreakDays} days",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            AnimatedCounterText(
                                targetValue = metrics.currentStreakDays,
                                suffix = "d",
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = AmberStreak
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Achievement Badges",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }

            itemsIndexed(metrics.badges, key = { _, badge -> badge.id }) { idx, badge ->
                val accent = if (badge.isUnlocked) EmeraldPulse else TextMuted
                StaggeredEntrance(index = idx + 1) {
                    GlassCard(
                        borderColor = if (badge.isUnlocked) {
                            EmeraldPulse.copy(alpha = unlockGlowAlpha)
                        } else {
                            GlassBorder
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .graphicsLayer {
                                        if (badge.isUnlocked) {
                                            scaleX = unlockIconScale
                                            scaleY = unlockIconScale
                                        }
                                    }
                                    .clip(CircleShape)
                                    .background(
                                        if (badge.isUnlocked) EmeraldSoft else TextMuted.copy(alpha = 0.14f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (badge.isUnlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                                    contentDescription = if (badge.isUnlocked) "Unlocked" else "Locked",
                                    tint = accent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = badge.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    if (badge.isUnlocked) {
                                        Icon(
                                            imageVector = Icons.Rounded.Verified,
                                            contentDescription = "Unlocked",
                                            tint = EmeraldPulse,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = badge.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = accent.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
                                ) {
                                    val badgeLabel = if (badge.isUnlocked && badge.unlockedDateIso != null) {
                                        "${badge.progressText} • ${badge.unlockedDateIso}"
                                    } else {
                                        badge.progressText
                                    }
                                    Text(
                                        text = badgeLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = accent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Personal Milestones",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }

            item {
                GlassCard(borderColor = CyanElectric.copy(alpha = 0.35f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Next Lifetime Minute Milestone",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "${milestones.totalLifetimeMinutes} / ${milestones.nextMinuteMilestone} active minutes",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily
                                ),
                                color = CyanElectric
                            )
                        }
                        Text(
                            text = "${(milestones.milestoneProgressFraction * 100).toInt()}%",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = PurpleGlow
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    AnimatedGoalProgressBar(
                        progressFraction = milestones.milestoneProgressFraction,
                        height = 12.dp
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                            modifier = Modifier.weight(1f)
                        )
                        MetricBentoTile(
                            label = "Longest Session",
                            value = "${milestones.longestSessionMinutes}m",
                            numericValue = milestones.longestSessionMinutes,
                            numericSuffix = "m",
                            subtext = "Single workout peak",
                            accentColor = PurpleGlow,
                            icon = {},
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                            modifier = Modifier.weight(1f)
                        )
                        MetricBentoTile(
                            label = "Variety",
                            value = "${milestones.uniqueCategoriesCount}/8",
                            numericValue = milestones.uniqueCategoriesCount,
                            numericSuffix = "/8",
                            subtext = milestones.topCategory?.label ?: "No top activity",
                            accentColor = ElectricBlueBright,
                            icon = {},
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
