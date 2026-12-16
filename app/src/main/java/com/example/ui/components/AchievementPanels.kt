package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.FitnessQuest
import com.example.model.GamifiedBadge
import com.example.model.HydrationSummary
import com.example.model.WalkingSummary
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.fitStreakPalette
import com.example.ui.theme.fitStreakTypography
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HydrationTrackerPanel(
    summary: HydrationSummary,
    onAddWaterMl: (Int) -> String?,
    onDeleteWaterLog: (Long) -> Unit,
    onUpdateWaterGoalMl: (String) -> String?,
    modifier: Modifier = Modifier
) {
    var customMlInput by remember { mutableStateOf("") }
    var customMlError by remember { mutableStateOf<String?>(null) }
    var showGoalDialog by remember { mutableStateOf(false) }

    if (showGoalDialog) {
        TargetNumberEditDialog(
            title = "Daily Water Goal (ml)",
            subtitle = "Choose a hydration goal between 500 ml and 6,000 ml that fits your day.",
            initialValue = summary.dailyGoalMl.toString(),
            unitLabel = "ml",
            onDismiss = { showGoalDialog = false },
            onSave = { input ->
                val error = onUpdateWaterGoalMl(input)
                if (error == null) showGoalDialog = false
                error
            }
        )
    }

    GlassCard(
        modifier = modifier.testTag("hydration_tracker_panel"),
        borderColor = CyanElectric.copy(alpha = 0.45f),
        accentTint = CyanElectric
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
                AnimatedMilestoneRing(
                    progressFraction = summary.progressFraction,
                    ringColors = listOf(CyanElectric, ElectricBlue, EmeraldPulse),
                    size = 76.dp,
                    strokeWidth = 7.dp
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = "Water intake",
                            tint = CyanElectric,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${(summary.progressFraction * 100).toInt()}%",
                            style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = TextPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Daily Hydration",
                        style = MaterialTheme.fitStreakTypography.cardHeading,
                        color = TextPrimary
                    )
                    Text(
                        text = "${summary.todayWaterMl} / ${summary.dailyGoalMl} ml today",
                        style = MaterialTheme.fitStreakTypography.body.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = CyanElectric
                    )
                    Text(
                        text = "Streak: ${summary.currentHydrationStreak}d • 7-day goal days: ${summary.weeklyGoalDaysMet}/7",
                        style = MaterialTheme.fitStreakTypography.secondaryDescription,
                        color = TextSecondary
                    )
                }
            }

            IconButton(
                onClick = { showGoalDialog = true },
                modifier = Modifier.testTag("edit_water_goal_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Customize water goal",
                    tint = CyanElectric
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(250, 500, 750).forEach { ml ->
                FitStreakGlassButton(
                    onClick = {
                        customMlError = onAddWaterMl(ml)
                    },
                    borderColor = CyanElectric.copy(alpha = 0.45f),
                    accentGlow = CyanElectric,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("quick_add_water_${ml}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = CyanElectric,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${ml}ml",
                        style = MaterialTheme.fitStreakTypography.secondaryDescription.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TextPrimary,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = customMlInput,
                onValueChange = {
                    customMlInput = it.filter { ch -> ch.isDigit() }
                    customMlError = null
                },
                placeholder = {
                    Text(
                        text = "Custom ml (e.g. 350)",
                        style = MaterialTheme.fitStreakTypography.secondaryDescription,
                        color = TextMuted
                    )
                },
                singleLine = true,
                isError = customMlError != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = fitStreakGlassFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("custom_water_ml_input")
            )

            FitStreakGradientButton(
                onClick = {
                    val amount = customMlInput.toIntOrNull()
                    if (amount == null) {
                        customMlError = "Enter ml amount"
                    } else {
                        val err = onAddWaterMl(amount)
                        if (err == null) {
                            customMlInput = ""
                            customMlError = null
                        } else {
                            customMlError = err
                        }
                    }
                },
                gradientColors = listOf(CyanElectric, ElectricBlue),
                modifier = Modifier
                    .height(54.dp)
                    .testTag("log_custom_water_button")
            ) {
                Text(
                    text = "Log ml",
                    style = MaterialTheme.fitStreakTypography.secondaryDescription.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextOnAccent
                )
            }
        }

        if (customMlError != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = customMlError.orEmpty(),
                style = MaterialTheme.fitStreakTypography.chartAxisLabel,
                color = CoralAlert
            )
        }

        if (summary.todayLogs.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Today's water logs",
                style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(fontWeight = FontWeight.SemiBold),
                color = TextMuted
            )
            Spacer(modifier = Modifier.height(6.dp))
            summary.todayLogs.take(4).forEach { log ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "+${log.amountMl} ml logged",
                        style = MaterialTheme.fitStreakTypography.secondaryDescription,
                        color = TextSecondary
                    )
                    IconButton(
                        onClick = { onDeleteWaterLog(log.id) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Remove water log",
                            tint = TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WalkingStepsPanel(
    summary: WalkingSummary,
    onAddSteps: (Int) -> String?,
    onDeleteStepLog: (Long) -> Unit,
    onUpdateStepTarget: (String) -> String?,
    modifier: Modifier = Modifier
) {
    var stepsInput by remember { mutableStateOf("") }
    var stepsError by remember { mutableStateOf<String?>(null) }
    var showTargetDialog by remember { mutableStateOf(false) }

    if (showTargetDialog) {
        TargetNumberEditDialog(
            title = "Daily Step Target",
            subtitle = "Set a comfortable daily step target between 1,000 and 30,000 steps.",
            initialValue = summary.dailyStepTarget.toString(),
            unitLabel = "steps",
            onDismiss = { showTargetDialog = false },
            onSave = { input ->
                val error = onUpdateStepTarget(input)
                if (error == null) showTargetDialog = false
                error
            }
        )
    }

    GlassCard(
        modifier = modifier.testTag("walking_steps_panel"),
        borderColor = EmeraldPulse.copy(alpha = 0.45f),
        accentTint = EmeraldPulse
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
                AnimatedMilestoneRing(
                    progressFraction = summary.progressFraction,
                    ringColors = listOf(EmeraldPulse, CyanElectric, ElectricBlue),
                    size = 76.dp,
                    strokeWidth = 7.dp
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                            contentDescription = "Steps",
                            tint = EmeraldPulse,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${(summary.progressFraction * 100).toInt()}%",
                            style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = TextPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Manual Step Entry",
                        style = MaterialTheme.fitStreakTypography.cardHeading,
                        color = TextPrimary
                    )
                    Text(
                        text = "${summary.todaySteps} / ${summary.dailyStepTarget} steps today",
                        style = MaterialTheme.fitStreakTypography.body.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = EmeraldPulse
                    )
                    Text(
                        text = "Best day: ${summary.bestDaySteps} steps • Walking days: ${summary.walkingDaysCount}",
                        style = MaterialTheme.fitStreakTypography.secondaryDescription,
                        color = TextSecondary
                    )
                }
            }

            IconButton(
                onClick = { showTargetDialog = true },
                modifier = Modifier.testTag("edit_step_target_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Customize step target",
                    tint = EmeraldPulse
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Step milestones use your manually recorded step logs and logged Walking sessions (device pedometer sync is not required).",
            style = MaterialTheme.fitStreakTypography.chartAxisLabel,
            color = TextMuted
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(1000, 3000, 6000).forEach { steps ->
                FitStreakGlassButton(
                    onClick = {
                        stepsError = onAddSteps(steps)
                    },
                    borderColor = EmeraldPulse.copy(alpha = 0.45f),
                    accentGlow = EmeraldPulse,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("quick_add_steps_${steps}")
                ) {
                    Text(
                        text = "+$steps",
                        style = MaterialTheme.fitStreakTypography.secondaryDescription.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TextPrimary,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = stepsInput,
                onValueChange = {
                    stepsInput = it.filter { ch -> ch.isDigit() }
                    stepsError = null
                },
                placeholder = {
                    Text(
                        text = "Enter steps (e.g. 4200)",
                        style = MaterialTheme.fitStreakTypography.secondaryDescription,
                        color = TextMuted
                    )
                },
                singleLine = true,
                isError = stepsError != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = fitStreakGlassFieldColors(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("custom_steps_input")
            )

            FitStreakGradientButton(
                onClick = {
                    val value = stepsInput.toIntOrNull()
                    if (value == null) {
                        stepsError = "Enter step count"
                    } else {
                        val err = onAddSteps(value)
                        if (err == null) {
                            stepsInput = ""
                            stepsError = null
                        } else {
                            stepsError = err
                        }
                    }
                },
                gradientColors = listOf(EmeraldPulse, CyanElectric),
                modifier = Modifier
                    .height(54.dp)
                    .testTag("log_custom_steps_button")
            ) {
                Text(
                    text = "Add steps",
                    style = MaterialTheme.fitStreakTypography.secondaryDescription.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextOnAccent
                )
            }
        }

        if (stepsError != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stepsError.orEmpty(),
                style = MaterialTheme.fitStreakTypography.chartAxisLabel,
                color = CoralAlert
            )
        }

        if (summary.todayLogs.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Today's step entries",
                style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(fontWeight = FontWeight.SemiBold),
                color = TextMuted
            )
            Spacer(modifier = Modifier.height(6.dp))
            summary.todayLogs.take(4).forEach { log ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "+${log.steps} steps logged",
                        style = MaterialTheme.fitStreakTypography.secondaryDescription,
                        color = TextSecondary
                    )
                    IconButton(
                        onClick = { onDeleteStepLog(log.id) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Remove step log",
                            tint = TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuestProgressCard(
    quest: FitnessQuest,
    modifier: Modifier = Modifier
) {
    val accent = if (quest.isCompleted) EmeraldPulse else PurpleGlow
    GlassCard(
        modifier = modifier.testTag("quest_card_${quest.id}"),
        borderColor = accent.copy(alpha = if (quest.isCompleted) 0.55f else 0.30f),
        accentTint = accent,
        contentPadding = 14.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = quest.title,
                        style = MaterialTheme.fitStreakTypography.cardHeading,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (quest.isCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Completed",
                            tint = EmeraldPulse,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = quest.description,
                    style = MaterialTheme.fitStreakTypography.secondaryDescription,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accent.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.38f))
            ) {
                Text(
                    text = "+${quest.rewardPoints} pts",
                    style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = accent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        AnimatedGoalProgressBar(
            progressFraction = quest.progressFraction,
            height = 9.dp,
            completed = quest.isCompleted
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${quest.currentProgress} / ${quest.targetProgress} ${quest.unitLabel}",
                style = MaterialTheme.fitStreakTypography.chartAxisLabel,
                color = if (quest.isCompleted) EmeraldPulse else TextMuted
            )
            Text(
                text = if (quest.isCompleted) "Completed" else "${(quest.progressFraction * 100).toInt()}%",
                style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = if (quest.isCompleted) EmeraldPulse else CyanElectric
            )
        }
    }
}

@Composable
fun BadgeDetailAndRewardDialog(
    badge: GamifiedBadge,
    isCelebrationMode: Boolean,
    onClaimReward: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    val palette = MaterialTheme.fitStreakPalette
    val accent = rarityAccentColor(badge.rarity)
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = if (reducedMotion) {
            tween(0)
        } else {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
        },
        label = "badge_dialog_scale"
    )

    val sparklePhase = if (reducedMotion || !isCelebrationMode) {
        0.5f
    } else {
        val transition = rememberInfiniteTransition(label = "reward_sparkles")
        val phase by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "reward_sparkle_phase"
        )
        phase
    }

    Dialog(onDismissRequest = onDismiss) {
        val shape = RoundedCornerShape(26.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(shape)
                .background(
                    if (palette.isDark) Color(0xF50E1733) else Color(0xFAFFFFFF)
                )
                .border(
                    width = 1.25.dp,
                    brush = Brush.linearGradient(
                        listOf(GlassBorderBright, accent.copy(alpha = 0.75f), GlassBorder)
                    ),
                    shape = shape
                )
        ) {
            if (isCelebrationMode) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val cx = size.width / 2f
                    val cy = size.height * 0.28f
                    val colors = listOf(accent, CyanElectric, PurpleGlow, EmeraldPulse)
                    for (i in 0 until 12) {
                        val angle = (i * (2 * PI / 12)) + sparklePhase * 0.6
                        val dist = size.minDimension * (0.24f + (i % 3) * 0.08f + sparklePhase * 0.04f)
                        val px = cx + (cos(angle) * dist).toFloat()
                        val py = cy + (sin(angle) * dist * 0.75f).toFloat()
                        drawCircle(
                            color = colors[i % colors.size].copy(alpha = 0.72f),
                            radius = if (i % 2 == 0) 4.dp.toPx() else 2.5.dp.toPx(),
                            center = Offset(px, py)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = accent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (isCelebrationMode) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = if (isCelebrationMode) "Achievement Unlocked!" else "${badge.category.label} Badge",
                                style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = accent
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                BadgeIllustration3D(
                    badge = badge,
                    size = 112.dp,
                    animateUnlockPulse = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                BadgeRarityPill(rarity = badge.rarity, isUnlocked = badge.isUnlocked)

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = badge.title,
                    style = MaterialTheme.fitStreakTypography.goalHeading,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = badge.description,
                    style = MaterialTheme.fitStreakTypography.body,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0x18FFFFFF),
                    border = BorderStroke(1.dp, GlassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Requirement",
                                style = MaterialTheme.fitStreakTypography.chartAxisLabel,
                                color = TextMuted
                            )
                            Text(
                                text = "+${badge.points} pts",
                                style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = accent
                            )
                        }
                        Text(
                            text = badge.requirementLabel,
                            style = MaterialTheme.fitStreakTypography.secondaryDescription.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                        AnimatedGoalProgressBar(
                            progressFraction = badge.progressFraction,
                            height = 8.dp,
                            completed = badge.isUnlocked
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = badge.progressText,
                                style = MaterialTheme.fitStreakTypography.chartAxisLabel,
                                color = if (badge.isUnlocked) EmeraldPulse else TextSecondary
                            )
                            Text(
                                text = if (badge.isUnlocked && badge.unlockedDateIso != null) {
                                    "Unlocked ${badge.unlockedDateIso}"
                                } else {
                                    "${badge.completionPercent}% complete"
                                },
                                style = MaterialTheme.fitStreakTypography.chartAxisLabel,
                                color = TextMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (badge.isUnlocked && !badge.isClaimed) {
                    FitStreakGradientButton(
                        onClick = { onClaimReward(badge.id) },
                        gradientColors = listOf(PurplePrimary, ElectricBlue, CyanElectric),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("claim_badge_reward_button")
                    ) {
                        Text(
                            text = "Claim Reward (+${badge.points} pts)",
                            style = MaterialTheme.fitStreakTypography.cardHeading,
                            color = TextOnAccent
                        )
                    }
                } else {
                    FitStreakGlassButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = if (badge.isClaimed) "Reward Claimed" else "Keep Going",
                            style = MaterialTheme.fitStreakTypography.cardHeading,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TargetNumberEditDialog(
    title: String,
    subtitle: String,
    initialValue: String,
    unitLabel: String,
    onDismiss: () -> Unit,
    onSave: (String) -> String?
) {
    var input by remember { mutableStateOf(initialValue) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.fitStreakTypography.secondaryDescription,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        input = it.filter { ch -> ch.isDigit() }
                        error = null
                    },
                    label = { Text("Target ($unitLabel)") },
                    singleLine = true,
                    isError = error != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = fitStreakGlassFieldColors()
                )
                if (error != null) {
                    Text(
                        text = error.orEmpty(),
                        style = MaterialTheme.fitStreakTypography.chartAxisLabel,
                        color = CoralAlert
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val result = onSave(input)
                    if (result != null) error = result
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = PurplePrimary,
                    contentColor = TextOnAccent
                )
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun fitStreakGlassFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedBorderColor = CyanElectric,
    unfocusedBorderColor = GlassBorder,
    cursorColor = CyanElectric
)
