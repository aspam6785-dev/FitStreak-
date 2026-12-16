package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SlowMotionVideo
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ai.inspectAiBackendConfigStatus
import com.example.model.AccentColorOption
import com.example.model.ActivityCategory
import com.example.model.ThemeMode
import com.example.model.WeekStartDay
import com.example.notifications.FitStreakReminderScheduler
import com.example.ui.FitStreakUiState
import com.example.ui.components.FitStreakLogoMark
import com.example.ui.components.LocalBottomOverlayPadding
import com.example.ui.components.SettingsActionRow
import com.example.ui.components.SettingsDivider
import com.example.ui.components.SettingsExpandableRow
import com.example.ui.components.SettingsGroupCard
import com.example.ui.components.SettingsGroupHeader
import com.example.ui.components.SettingsOptionChipGroup
import com.example.ui.components.SettingsToggleRow
import com.example.ui.components.ThemePreviewCard
import com.example.ui.components.rememberInteractionFeedback
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.ManropeFontFamily
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.fitStreakPalette
import com.example.ui.theme.fitStreakTypography

private enum class PendingNotificationAction {
    DAILY_REMINDER,
    INACTIVITY_ALERTS,
    WEEKLY_PROGRESS
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: FitStreakUiState,
    onUpdateThemeMode: (ThemeMode) -> Unit,
    onUpdateAccentColor: (AccentColorOption) -> Unit,
    onUpdateDailyReminderEnabled: (Boolean) -> Unit,
    onUpdateReminderTime: (Int, Int) -> Unit,
    onUpdateInactivityAlertsEnabled: (Boolean) -> Unit,
    onUpdateWeeklyProgressNotificationsEnabled: (Boolean) -> Unit,
    onUpdateHapticFeedbackEnabled: (Boolean) -> Unit,
    onUpdateAnimationsEnabled: (Boolean) -> Unit,
    onUpdateReducedMotionEnabled: (Boolean) -> Unit,
    onUpdateSoundEffectsEnabled: (Boolean) -> Unit,
    onUpdateDefaultActivityCategory: (ActivityCategory) -> Unit,
    onUpdateDefaultEnergyRating: (Int) -> Unit,
    onUpdatePreferredActivityCategory: (ActivityCategory) -> Unit,
    onUpdateWeekStartDay: (WeekStartDay) -> Unit,
    onUpdateWeeklyGoal: (String) -> String?,
    onSaveCsvToDevice: () -> Unit,
    onShareCsv: () -> Unit,
    onLoadSampleData: () -> Unit,
    onClearSampleData: () -> Unit,
    onResetPreferencesOnly: () -> Unit,
    onClearAllData: () -> Unit,
    onShowFeedbackMessage: (String) -> Unit,
    onUpdateAiVoiceInputEnabled: (Boolean) -> Unit = {},
    onUpdateAiPersonalizedContextEnabled: (Boolean) -> Unit = {},
    onClearAiHistory: () -> Unit = {},
    onOpenAiAssistant: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings = uiState.settings
    val palette = MaterialTheme.fitStreakPalette
    val feedback = rememberInteractionFeedback()

    var showTimePickerDialog by rememberSaveable { mutableStateOf(false) }
    var showClearAllDialog by rememberSaveable { mutableStateOf(false) }
    var showResetPrefsDialog by rememberSaveable { mutableStateOf(false) }
    var showClearAiHistoryDialog by rememberSaveable { mutableStateOf(false) }

    var expandAppearanceTheme by rememberSaveable { mutableStateOf(true) }
    var expandDefaultCategory by rememberSaveable { mutableStateOf(false) }
    var expandWeeklyGoal by rememberSaveable { mutableStateOf(false) }
    var expandPreferredCategory by rememberSaveable { mutableStateOf(false) }
    var expandWeekStart by rememberSaveable { mutableStateOf(false) }
    var expandPrivacyInfo by rememberSaveable { mutableStateOf(false) }
    var expandHelpFaq by rememberSaveable { mutableStateOf(false) }
    var expandLibraries by rememberSaveable { mutableStateOf(false) }

    var goalInput by rememberSaveable(uiState.metrics.weeklyGoalMinutes) {
        mutableStateOf(uiState.metrics.weeklyGoalMinutes.toString())
    }
    var goalError by remember { mutableStateOf<String?>(null) }

    var pendingNotifAction by remember { mutableStateOf<PendingNotificationAction?>(null) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val target = pendingNotifAction
        pendingNotifAction = null
        if (granted) {
            when (target) {
                PendingNotificationAction.DAILY_REMINDER -> onUpdateDailyReminderEnabled(true)
                PendingNotificationAction.INACTIVITY_ALERTS -> onUpdateInactivityAlertsEnabled(true)
                PendingNotificationAction.WEEKLY_PROGRESS -> onUpdateWeeklyProgressNotificationsEnabled(true)
                null -> Unit
            }
        } else {
            onShowFeedbackMessage("Notification permission denied. Enable it in Android Settings when ready.")
        }
    }

    fun requestOrRunNotificationToggle(action: PendingNotificationAction, enable: Boolean) {
        if (!enable) {
            when (action) {
                PendingNotificationAction.DAILY_REMINDER -> onUpdateDailyReminderEnabled(false)
                PendingNotificationAction.INACTIVITY_ALERTS -> onUpdateInactivityAlertsEnabled(false)
                PendingNotificationAction.WEEKLY_PROGRESS -> onUpdateWeeklyProgressNotificationsEnabled(false)
            }
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !FitStreakReminderScheduler.hasNotificationPermission(context)
        ) {
            pendingNotifAction = action
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            when (action) {
                PendingNotificationAction.DAILY_REMINDER -> onUpdateDailyReminderEnabled(true)
                PendingNotificationAction.INACTIVITY_ALERTS -> onUpdateInactivityAlertsEnabled(true)
                PendingNotificationAction.WEEKLY_PROGRESS -> onUpdateWeeklyProgressNotificationsEnabled(true)
            }
        }
    }

    if (showTimePickerDialog) {
        val timePickerState = rememberTimePickerState(
            initialHour = settings.reminderHour,
            initialMinute = settings.reminderMinute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimePickerDialog = false },
            title = { Text("Daily reminder time") },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateReminderTime(timePickerState.hour, timePickerState.minute)
                        showTimePickerDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accentPrimary,
                        contentColor = TextOnAccent
                    ),
                    modifier = Modifier.testTag("confirm_reminder_time_button")
                ) {
                    Text("Save Time")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePickerDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showClearAiHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearAiHistoryDialog = false },
            title = { Text("Clear AI chat history?") },
            text = {
                Text(
                    "Deletes all ${uiState.aiConversationCount} saved FitStreak AI conversations from your device while keeping your fitness activities."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAiHistory()
                        showClearAiHistoryDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoralAlert,
                        contentColor = TextOnAccent
                    ),
                    modifier = Modifier.testTag("confirm_clear_ai_history_settings")
                ) {
                    Text("Clear Chat History")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAiHistoryDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showResetPrefsDialog) {
        AlertDialog(
            onDismissRequest = { showResetPrefsDialog = false },
            title = { Text("Reset app preferences?") },
            text = {
                Text(
                    "Restores theme, accent colour, notifications, motion, and fitness defaults while keeping all ${uiState.allRecords.size} activity records."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetPreferencesOnly()
                        showResetPrefsDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accentPrimary,
                        contentColor = TextOnAccent
                    ),
                    modifier = Modifier.testTag("confirm_reset_preferences_button")
                ) {
                    Text("Reset Preferences")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetPrefsDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showClearAllDialog) {
        AlertDialog(
            onDismissRequest = { showClearAllDialog = false },
            title = { Text("Clear all activity data?") },
            text = {
                Text(
                    "This permanently deletes all ${uiState.allRecords.size} saved activity records from local storage and resets your weekly goal and preferences to defaults."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllData()
                        showClearAllDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoralAlert,
                        contentColor = TextOnAccent
                    ),
                    modifier = Modifier.testTag("confirm_clear_all_button")
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.accentPrimary,
        unfocusedBorderColor = GlassBorder,
        errorBorderColor = CoralAlert,
        focusedLabelColor = palette.accentOnSurface,
        unfocusedLabelColor = TextMuted,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        cursorColor = palette.accentPrimary
    )

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = LocalBottomOverlayPadding.current
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Minimalist Screen Header
            item {
                Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)) {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.fitStreakTypography.screenHeading.copy(
                            fontFamily = ManropeFontFamily,
                            fontSize = 22.sp,
                            lineHeight = 28.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Appearance, reminders, fitness defaults, and local data",
                        style = MaterialTheme.fitStreakTypography.secondaryDescription.copy(
                            fontFamily = InterFontFamily,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        color = if (palette.isDark) Color(0xFFB3C2D8) else TextMuted
                    )
                }
            }

            // SECTION 1 — APPEARANCE
            item { SettingsGroupHeader("Appearance") }
            item {
                SettingsGroupCard {
                    SettingsExpandableRow(
                        icon = Icons.Outlined.DarkMode,
                        title = "Theme & Accent",
                        subtitle = "Choose surface theme, accent colour, and live preview",
                        trailingValue = "${settings.themeMode.label} • ${settings.accentColor.label}",
                        expanded = expandAppearanceTheme,
                        onToggleExpand = { expandAppearanceTheme = !expandAppearanceTheme },
                        testTag = "settings_appearance_expand"
                    ) {
                        Text(
                            text = "Display Mode",
                            style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsOptionChipGroup(
                            options = ThemeMode.entries,
                            selected = settings.themeMode,
                            labelOf = { it.label },
                            onSelect = onUpdateThemeMode,
                            testTagPrefix = "settings_theme_mode"
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Accent Colour",
                            style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsOptionChipGroup(
                            options = AccentColorOption.entries,
                            selected = settings.accentColor,
                            labelOf = { it.label },
                            dotColorOf = { option ->
                                when (option) {
                                    AccentColorOption.PURPLE -> PurplePrimary
                                    AccentColorOption.BLUE -> ElectricBlue
                                    AccentColorOption.CYAN -> CyanElectric
                                }
                            },
                            onSelect = onUpdateAccentColor,
                            testTagPrefix = "settings_accent_color"
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        ThemePreviewCard(
                            themeMode = settings.themeMode,
                            accentOption = settings.accentColor
                        )
                    }
                }
            }

            // SECTION 2 — NOTIFICATIONS
            item { SettingsGroupHeader("Notifications") }
            item {
                SettingsGroupCard {
                    SettingsToggleRow(
                        icon = Icons.Outlined.Notifications,
                        title = "Daily Activity Reminder",
                        description = "Gentle daily nudge to log your movement",
                        checked = settings.dailyReminderEnabled,
                        onCheckedChange = { enable ->
                            requestOrRunNotificationToggle(PendingNotificationAction.DAILY_REMINDER, enable)
                        },
                        testTag = "settings_daily_reminder_toggle"
                    )
                    SettingsDivider()
                    SettingsActionRow(
                        icon = Icons.Outlined.Schedule,
                        title = "Reminder Time",
                        description = if (settings.dailyReminderEnabled) {
                            "Scheduled daily at ${FitStreakReminderScheduler.formatReminderTime(settings.reminderHour, settings.reminderMinute)}"
                        } else {
                            "Used when Daily Activity Reminder is enabled"
                        },
                        trailingValue = FitStreakReminderScheduler.formatReminderTime(
                            settings.reminderHour,
                            settings.reminderMinute
                        ),
                        onClick = { showTimePickerDialog = true },
                        testTag = "settings_reminder_time_row"
                    )
                    SettingsDivider()
                    SettingsToggleRow(
                        icon = Icons.Outlined.WarningAmber,
                        title = "Inactivity Alert Notifications",
                        description = "Notify after 3 inactive days (Dashboard safety alert always stays visible)",
                        checked = settings.inactivityAlertsEnabled,
                        onCheckedChange = { enable ->
                            requestOrRunNotificationToggle(PendingNotificationAction.INACTIVITY_ALERTS, enable)
                        },
                        testTag = "settings_inactivity_notif_toggle"
                    )
                    SettingsDivider()
                    SettingsToggleRow(
                        icon = Icons.Outlined.NotificationsActive,
                        title = "Weekly Progress Notifications",
                        description = "Alert when reaching weekly goal milestones",
                        checked = settings.weeklyProgressNotificationsEnabled,
                        onCheckedChange = { enable ->
                            requestOrRunNotificationToggle(PendingNotificationAction.WEEKLY_PROGRESS, enable)
                        },
                        testTag = "settings_weekly_progress_notif_toggle"
                    )
                }
            }

            // SECTION 3 — PREFERENCES
            item { SettingsGroupHeader("Preferences") }
            item {
                SettingsGroupCard {
                    SettingsToggleRow(
                        icon = Icons.Outlined.Vibration,
                        title = "Haptic Feedback",
                        description = "Subtle tactile response when tapping settings and controls",
                        checked = settings.hapticFeedbackEnabled,
                        onCheckedChange = onUpdateHapticFeedbackEnabled,
                        testTag = "settings_haptic_toggle"
                    )
                    SettingsDivider()
                    SettingsToggleRow(
                        icon = Icons.Outlined.Animation,
                        title = "Animations",
                        description = "Smooth transitions, counters, and chart entrance motion",
                        checked = settings.animationsEnabled,
                        onCheckedChange = onUpdateAnimationsEnabled,
                        testTag = "settings_animations_toggle"
                    )
                    SettingsDivider()
                    SettingsToggleRow(
                        icon = Icons.Outlined.SlowMotionVideo,
                        title = "Reduced Motion",
                        description = "Minimize sliding and scaling motion across all screens",
                        checked = settings.reducedMotionEnabled,
                        onCheckedChange = onUpdateReducedMotionEnabled,
                        testTag = "settings_reduced_motion_toggle"
                    )
                    SettingsDivider()
                    SettingsToggleRow(
                        icon = Icons.Outlined.VolumeUp,
                        title = "Sound Effects",
                        description = "Play subtle system click feedback on interactions",
                        checked = settings.soundEffectsEnabled,
                        onCheckedChange = onUpdateSoundEffectsEnabled,
                        testTag = "settings_sound_toggle"
                    )
                    SettingsDivider()
                    SettingsExpandableRow(
                        icon = Icons.Outlined.Category,
                        title = "Default Activity Category",
                        subtitle = "Pre-selected category when opening Quick Log",
                        trailingValue = settings.defaultActivityCategory.label,
                        expanded = expandDefaultCategory,
                        onToggleExpand = { expandDefaultCategory = !expandDefaultCategory },
                        testTag = "settings_default_category_expand"
                    ) {
                        SettingsOptionChipGroup(
                            options = ActivityCategory.entries,
                            selected = settings.defaultActivityCategory,
                            labelOf = { it.label },
                            dotColorOf = { it.accentColor },
                            onSelect = onUpdateDefaultActivityCategory,
                            testTagPrefix = "settings_default_category"
                        )
                    }
                }
            }

            // SECTION 4 — FITNESS SETTINGS
            item { SettingsGroupHeader("Fitness Settings") }
            item {
                SettingsGroupCard {
                    SettingsExpandableRow(
                        icon = Icons.Outlined.Flag,
                        title = "Weekly Active-Minute Goal",
                        subtitle = "Updates Dashboard progress and remaining minutes immediately",
                        trailingValue = "${uiState.metrics.weeklyGoalMinutes} min",
                        expanded = expandWeeklyGoal,
                        onToggleExpand = { expandWeeklyGoal = !expandWeeklyGoal },
                        testTag = "settings_weekly_goal_expand"
                    ) {
                        OutlinedTextField(
                            value = goalInput,
                            onValueChange = {
                                goalInput = it
                                goalError = null
                            },
                            label = { Text("Weekly Target (30–3000 min)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = goalError != null,
                            supportingText = goalError?.let { err -> { Text(err, color = CoralAlert) } },
                            singleLine = true,
                            colors = textFieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_weekly_goal_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(150, 210, 300, 420, 600).forEach { preset ->
                                FilterChip(
                                    selected = goalInput.trim() == preset.toString(),
                                    onClick = {
                                        feedback()
                                        goalInput = preset.toString()
                                        goalError = onUpdateWeeklyGoal(preset.toString())
                                    },
                                    label = { Text("${preset}m") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.accentPrimary.copy(alpha = 0.2f),
                                        selectedLabelColor = palette.accentOnSurface,
                                        labelColor = TextSecondary
                                    )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                feedback()
                                goalError = onUpdateWeeklyGoal(goalInput)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accentPrimary,
                                contentColor = TextOnAccent
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("settings_save_goal_button")
                        ) {
                            Text(
                                text = "Update Weekly Goal",
                                style = MaterialTheme.fitStreakTypography.buttonLabel
                            )
                        }
                    }

                    SettingsDivider()

                    // Default Energy Rating (1-5)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Bolt,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Default Energy Rating",
                                    style = MaterialTheme.fitStreakTypography.body.copy(
                                        fontFamily = InterFontFamily,
                                        fontSize = 15.5.sp,
                                        lineHeight = 21.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Pre-filled post-activity rating (1–5) for new logs",
                                    style = MaterialTheme.fitStreakTypography.secondaryDescription.copy(
                                        fontFamily = InterFontFamily,
                                        fontSize = 13.5.sp,
                                        lineHeight = 19.sp,
                                        fontWeight = FontWeight.Normal
                                    ),
                                    color = if (palette.isDark) Color(0xFFB3C2D8) else TextMuted
                                )
                            }
                            Text(
                                text = "${settings.defaultEnergyRating} / 5",
                                style = MaterialTheme.fitStreakTypography.secondaryDescription.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = palette.accentOnSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        SettingsOptionChipGroup(
                            options = listOf(1, 2, 3, 4, 5),
                            selected = settings.defaultEnergyRating,
                            labelOf = { "$it" },
                            onSelect = onUpdateDefaultEnergyRating,
                            testTagPrefix = "settings_default_energy",
                            modifier = Modifier.padding(start = 36.dp)
                        )
                    }

                    SettingsDivider()

                    SettingsExpandableRow(
                        icon = Icons.Outlined.FavoriteBorder,
                        title = "Preferred Activity Category",
                        subtitle = "Your primary personal movement focus",
                        trailingValue = settings.preferredActivityCategory.label,
                        expanded = expandPreferredCategory,
                        onToggleExpand = { expandPreferredCategory = !expandPreferredCategory },
                        testTag = "settings_preferred_category_expand"
                    ) {
                        SettingsOptionChipGroup(
                            options = ActivityCategory.entries,
                            selected = settings.preferredActivityCategory,
                            labelOf = { it.label },
                            dotColorOf = { it.accentColor },
                            onSelect = onUpdatePreferredActivityCategory,
                            testTagPrefix = "settings_preferred_category"
                        )
                    }

                    SettingsDivider()

                    SettingsExpandableRow(
                        icon = Icons.Outlined.CalendarToday,
                        title = "Weekly Goal Start Day",
                        subtitle = "Preferred start day for weekly goal planning",
                        trailingValue = settings.weekStartDay.label,
                        expanded = expandWeekStart,
                        onToggleExpand = { expandWeekStart = !expandWeekStart },
                        testTag = "settings_week_start_expand"
                    ) {
                        SettingsOptionChipGroup(
                            options = WeekStartDay.entries,
                            selected = settings.weekStartDay,
                            labelOf = { it.label },
                            onSelect = onUpdateWeekStartDay,
                            testTagPrefix = "settings_week_start"
                        )
                    }
                }
            }

            // SECTION 5 — DATA AND PRIVACY
            item { SettingsGroupHeader("Data and Privacy") }
            item {
                SettingsGroupCard {
                    SettingsActionRow(
                        icon = Icons.Outlined.Storage,
                        title = "Local Storage",
                        description = "Room SQLite (fitstreak_db) & DataStore (fitstreak_preferences)",
                        trailingValue = "${uiState.allRecords.size} records",
                        onClick = {
                            onShowFeedbackMessage(
                                "${uiState.allRecords.size} activity records stored locally on device"
                            )
                        },
                        testTag = "settings_storage_info_row"
                    )
                    SettingsDivider()
                    SettingsActionRow(
                        icon = Icons.Outlined.Download,
                        title = "Save CSV to Device",
                        description = if (uiState.allRecords.isEmpty()) {
                            "Log at least one activity to export CSV"
                        } else {
                            "Export all ${uiState.allRecords.size} records as a spreadsheet (.csv)"
                        },
                        trailingValue = if (uiState.allRecords.isNotEmpty()) "Save" else "Empty",
                        onClick = {
                            if (uiState.allRecords.isNotEmpty()) {
                                onSaveCsvToDevice()
                            } else {
                                onShowFeedbackMessage("No activity records available to export")
                            }
                        },
                        testTag = "export_csv_save_button"
                    )
                    SettingsDivider()
                    SettingsActionRow(
                        icon = Icons.Outlined.Share,
                        title = "Share CSV File",
                        description = "Send exported CSV via another app on your device",
                        trailingValue = if (uiState.allRecords.isNotEmpty()) "Share" else "Empty",
                        onClick = {
                            if (uiState.allRecords.isNotEmpty()) {
                                onShareCsv()
                            } else {
                                onShowFeedbackMessage("No activity records available to share")
                            }
                        },
                        testTag = "export_csv_share_button"
                    )
                    SettingsDivider()
                    SettingsActionRow(
                        icon = Icons.Outlined.Science,
                        title = "Load / Reset Sample Data",
                        description = "Populate fictional 7-day demonstration records for testing",
                        onClick = onLoadSampleData,
                        testTag = "settings_reset_sample_button"
                    )
                    if (uiState.metrics.hasSampleData) {
                        SettingsDivider()
                        SettingsActionRow(
                            icon = Icons.Outlined.Science,
                            title = "Remove Demo Records Only",
                            description = "Keep your real workouts and delete only sample entries",
                            onClick = onClearSampleData,
                            testTag = "settings_clear_sample_only_button"
                        )
                    }
                    SettingsDivider()
                    SettingsActionRow(
                        icon = Icons.Outlined.RestartAlt,
                        title = "Reset App Preferences",
                        description = "Restore default appearance, notifications, and toggles (keeps records)",
                        onClick = { showResetPrefsDialog = true },
                        testTag = "settings_reset_preferences_button"
                    )
                    SettingsDivider()
                    SettingsActionRow(
                        icon = Icons.Outlined.DeleteOutline,
                        title = "Clear All Activity Data",
                        description = "Permanently delete all local records and reset settings",
                        tint = CoralAlert,
                        onClick = { showClearAllDialog = true },
                        testTag = "settings_clear_all_button"
                    )
                }
            }

            // SECTION 5B — AI ASSISTANT & PRIVACY
            item { SettingsGroupHeader("AI Assistant & Privacy") }
            item {
                val (aiConfigured, aiStatusSummary) = remember(context) {
                    inspectAiBackendConfigStatus(context)
                }
                SettingsGroupCard {
                    SettingsActionRow(
                        icon = Icons.Outlined.AutoAwesome,
                        title = "Open FitStreak AI Assistant",
                        description = "Chat or ask by voice about workouts, nutrition, calories, sports & martial arts",
                        trailingValue = "Open",
                        onClick = onOpenAiAssistant,
                        testTag = "settings_open_ai_assistant"
                    )
                    SettingsDivider()
                    SettingsToggleRow(
                        icon = Icons.Outlined.Mic,
                        title = "Voice Input (Microphone)",
                        description = "Allow tapping the microphone to dictate questions using Android speech recognition",
                        checked = uiState.aiPreferences.voiceInputEnabled,
                        onCheckedChange = onUpdateAiVoiceInputEnabled,
                        testTag = "settings_ai_voice_toggle"
                    )
                    SettingsDivider()
                    SettingsToggleRow(
                        icon = Icons.Outlined.Psychology,
                        title = "Personalized FitStreak Context",
                        description = "Share a concise summary of your weekly minutes, streak, steps, and badges when chatting with Gemini",
                        checked = uiState.aiPreferences.personalizedContextEnabled,
                        onCheckedChange = onUpdateAiPersonalizedContextEnabled,
                        testTag = "settings_ai_personalized_context_toggle"
                    )
                    SettingsDivider()
                    SettingsActionRow(
                        icon = Icons.Outlined.CloudDone,
                        title = "AI Service Status",
                        description = aiStatusSummary,
                        trailingValue = if (aiConfigured) "Ready" else "Setup Needed",
                        onClick = { onShowFeedbackMessage(aiStatusSummary) },
                        testTag = "settings_ai_status_row"
                    )
                    SettingsDivider()
                    SettingsActionRow(
                        icon = Icons.Outlined.DeleteOutline,
                        title = "Clear AI Chat History",
                        description = if (uiState.aiConversationCount == 0) {
                            "No saved AI conversations on this device"
                        } else {
                            "${uiState.aiConversationCount} saved conversation(s) stored in Room on device"
                        },
                        trailingValue = if (uiState.aiConversationCount > 0) "Clear" else "Empty",
                        tint = if (uiState.aiConversationCount > 0) CoralAlert else null,
                        onClick = {
                            if (uiState.aiConversationCount > 0) {
                                showClearAiHistoryDialog = true
                            } else {
                                onShowFeedbackMessage("No AI conversations to clear")
                            }
                        },
                        testTag = "settings_clear_ai_history_button"
                    )
                }
            }

            // SECTION 6 — ABOUT FITSTREAK
            item { SettingsGroupHeader("About FitStreak") }
            item {
                SettingsGroupCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FitStreakLogoMark(size = 42.dp)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "FitStreak",
                                    style = MaterialTheme.fitStreakTypography.cardHeading,
                                    color = TextPrimary
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = palette.accentPrimary.copy(alpha = 0.16f),
                                    border = BorderStroke(0.75.dp, palette.accentPrimary.copy(alpha = 0.45f))
                                ) {
                                    Text(
                                        text = "v${BuildConfig.VERSION_NAME}",
                                        style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = palette.accentOnSurface,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Offline-first personal movement tracker with weekly analytics, streak badges, and local privacy.",
                                style = MaterialTheme.fitStreakTypography.secondaryDescription.copy(
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.5.sp,
                                    lineHeight = 19.sp,
                                    fontWeight = FontWeight.Normal
                                ),
                                color = if (palette.isDark) Color(0xFFB3C2D8) else TextMuted
                            )
                        }
                    }

                    SettingsDivider()

                    SettingsExpandableRow(
                        icon = Icons.Outlined.Lock,
                        title = "Privacy Information",
                        subtitle = "Local-first storage + transparent Firebase AI requests",
                        expanded = expandPrivacyInfo,
                        onToggleExpand = { expandPrivacyInfo = !expandPrivacyInfo },
                        testTag = "settings_about_privacy_expand"
                    ) {
                        Text(
                            text = "Workout records, hydration logs, steps, badges, and AI chat history are stored locally on your device in Room SQLite and DataStore. When you send a question in FitStreak AI, your prompt (and, only if enabled, your summarized FitStreak activity context) is transmitted to Gemini through Firebase AI Logic and Firebase App Check. Microphone permission is requested only when you tap Voice Input and raw audio is never saved.",
                            style = MaterialTheme.fitStreakTypography.secondaryDescription,
                            color = TextSecondary
                        )
                    }

                    SettingsDivider()

                    SettingsExpandableRow(
                        icon = Icons.AutoMirrored.Outlined.HelpOutline,
                        title = "Help & Feedback",
                        subtitle = "How streaks, 7-day goals, and alerts are calculated",
                        expanded = expandHelpFaq,
                        onToggleExpand = { expandHelpFaq = !expandHelpFaq },
                        testTag = "settings_about_help_expand"
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            HelpItem(
                                question = "How is the Weekly Goal calculated?",
                                answer = "Dashboard progress sums active minutes across today and the previous 6 local calendar days."
                            )
                            HelpItem(
                                question = "How do Inactivity Alerts work?",
                                answer = "If no activity is logged across the most recent 3 consecutive calendar days, FitStreak shows a reminder alert on the Dashboard."
                            )
                            HelpItem(
                                question = "How can I back up my records?",
                                answer = "Use Save CSV or Share CSV under Data and Privacy to export a spreadsheet copy anytime."
                            )
                        }
                    }

                    SettingsDivider()

                    SettingsExpandableRow(
                        icon = Icons.Outlined.Code,
                        title = "Acknowledgements & Libraries",
                        subtitle = "Open-source Android & Jetpack components",
                        expanded = expandLibraries,
                        onToggleExpand = { expandLibraries = !expandLibraries },
                        testTag = "settings_about_libraries_expand"
                    ) {
                        Text(
                            text = "Built with Kotlin, Jetpack Compose, Material Design 3, AndroidX Navigation Compose, Room Persistence Library, Jetpack DataStore Preferences, Kotlin Coroutines & Flow, and Inter & Manrope typography.",
                            style = MaterialTheme.fitStreakTypography.secondaryDescription,
                            color = TextSecondary
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun HelpItem(
    question: String,
    answer: String
) {
    val palette = MaterialTheme.fitStreakPalette
    Column {
        Text(
            text = question,
            style = MaterialTheme.fitStreakTypography.secondaryDescription.copy(
                fontFamily = InterFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            ),
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = answer,
            style = MaterialTheme.fitStreakTypography.secondaryDescription.copy(
                fontFamily = InterFontFamily,
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.Normal
            ),
            color = if (palette.isDark) Color(0xFFB3C2D8) else TextMuted
        )
    }
}
