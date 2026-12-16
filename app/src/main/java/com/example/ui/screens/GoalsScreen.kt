package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.FitStreakUiState
import com.example.ui.components.AnimatedGoalProgressBar
import com.example.ui.components.FitStreakGradientButton
import com.example.ui.components.GlassCard
import com.example.ui.components.LocalBottomOverlayPadding
import com.example.ui.components.SmartAlertBanner
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletMotion
import com.example.ui.theme.fitStreakTypography
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoalsScreen(
    uiState: FitStreakUiState,
    onUpdateGoal: (String) -> String?,
    modifier: Modifier = Modifier
) {
    val metrics = uiState.metrics
    var goalInput by rememberSaveable(metrics.weeklyGoalMinutes) {
        mutableStateOf(metrics.weeklyGoalMinutes.toString())
    }
    var goalError by remember { mutableStateOf<String?>(null) }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CyanElectric,
        unfocusedBorderColor = GlassBorder,
        errorBorderColor = CoralAlert,
        focusedLabelColor = CyanElectric,
        unfocusedLabelColor = TextMuted,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        cursorColor = CyanElectric
    )

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = LocalBottomOverlayPadding.current
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Weekly Goal",
                        style = MaterialTheme.fitStreakTypography.screenHeading,
                        color = TextPrimary
                    )
                    Text(
                        text = "Customize your 7-day active-minute target",
                        style = MaterialTheme.fitStreakTypography.secondaryDescription,
                        color = TextMuted
                    )
                }
            }

            // Progress Overview Card
            item {
                GlassCard(borderColor = CyanElectric.copy(alpha = 0.4f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Current 7-Day Progress",
                                style = MaterialTheme.fitStreakTypography.goalHeading,
                                color = TextPrimary
                            )
                            Text(
                                text = "${metrics.totalWeeklyMinutes} / ${metrics.weeklyGoalMinutes} minutes",
                                style = MaterialTheme.fitStreakTypography.goalRemainingMinutes,
                                color = CyanElectric
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${metrics.progressPercent}%",
                            style = MaterialTheme.fitStreakTypography.kpiNumber,
                            color = if (metrics.isGoalCompleted) EmeraldPulse else CyanElectric
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    AnimatedGoalProgressBar(
                        progressFraction = metrics.progressFraction,
                        completed = metrics.isGoalCompleted,
                        height = 16.dp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (metrics.isGoalCompleted) {
                            "Goal completed! You've logged ${metrics.totalWeeklyMinutes} active minutes this week."
                        } else {
                            "${metrics.remainingMinutes} active minutes remaining to reach your goal."
                        },
                        style = MaterialTheme.fitStreakTypography.body,
                        color = TextSecondary
                    )
                }
            }

            // Goal Editor Card
            item {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Flag,
                            contentDescription = null,
                            tint = VioletMotion
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Update Weekly Target",
                            style = MaterialTheme.fitStreakTypography.cardHeading,
                            color = TextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = goalInput,
                        onValueChange = {
                            goalInput = it
                            goalError = null
                        },
                        label = { Text("Weekly Goal (minutes)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = goalError != null,
                        supportingText = goalError?.let { err -> { Text(err, color = CoralAlert) } },
                        singleLine = true,
                        colors = textFieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("weekly_goal_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(150, 210, 300, 420, 600).forEach { preset ->
                            FilterChip(
                                selected = goalInput.trim() == preset.toString(),
                                onClick = {
                                    goalInput = preset.toString()
                                    goalError = onUpdateGoal(preset.toString())
                                },
                                label = { Text("${preset}m") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VioletMotion.copy(alpha = 0.24f),
                                    selectedLabelColor = VioletMotion,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    FitStreakGradientButton(
                        onClick = {
                            goalError = onUpdateGoal(goalInput)
                        },
                        gradientColors = listOf(PurplePrimary, ElectricBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_goal_button")
                    ) {
                        Text(
                            text = "Save Weekly Goal",
                            style = MaterialTheme.fitStreakTypography.buttonLabel
                        )
                    }
                }
            }

            // Bonus: Weekly Activity Summary
            item {
                val summary = metrics.weeklySummary
                GlassCard(borderColor = EmeraldPulse.copy(alpha = 0.35f)) {
                    Text(
                        text = "Weekly Activity Summary",
                        style = MaterialTheme.fitStreakTypography.cardHeading,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SummaryRow("Total Active Minutes", "${summary.totalMinutes} min", CyanElectric)
                    SummaryRow("Unique Active Days", "${summary.activeDays} / 7 days", EmeraldPulse)
                    SummaryRow("Logged Sessions", "${summary.sessionsCount}", TextPrimary)
                    SummaryRow("Avg Min / Active Day", "${summary.avgMinutesPerActiveDay} min", VioletMotion)
                    SummaryRow(
                        "Avg Post-Activity Energy",
                        if (summary.sessionsCount > 0) String.format(Locale.US, "%.1f / 5", summary.avgEnergy) else "—",
                        AmberStreak
                    )
                    SummaryRow("Top Category", summary.topCategory?.label ?: "—", TextSecondary)
                }
            }

            // Dynamic Smart Alerts
            items(metrics.smartAlerts, key = { it.id }) { alert ->
                SmartAlertBanner(alert = alert)
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.fitStreakTypography.body,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.fitStreakTypography.metricInline,
            color = valueColor
        )
    }
}
