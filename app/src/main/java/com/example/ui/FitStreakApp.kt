package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ListAlt
import androidx.compose.material.icons.automirrored.rounded.MenuOpen
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.ActivityCategory
import com.example.model.ActivityRecord
import com.example.model.CalendarDate
import com.example.ui.components.AnimatedAddActivityModal
import com.example.ui.components.FitStreakBackdrop
import com.example.ui.components.FitStreakLogoMark
import com.example.ui.components.FitStreakMotionPreferences
import com.example.ui.components.LocalBottomOverlayPadding
import com.example.ui.components.LocalFitStreakMotionPreferences
import com.example.ui.components.compatBlur
import com.example.ui.components.rememberReducedMotion
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.AddEditActivityScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassCardHighlight
import com.example.ui.theme.GlassNavFill
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.fitStreakPalette
import com.example.ui.theme.fitStreakTypography
import kotlinx.coroutines.delay
import java.io.File

enum class FitStreakDestination(
    val route: String,
    val fullTitle: String,
    val compactLabel: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    DASHBOARD(
        route = "dashboard",
        fullTitle = "Dashboard",
        compactLabel = "Home",
        selectedIcon = Icons.Rounded.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard
    ),
    ADD_ACTIVITY(
        route = "add_activity",
        fullTitle = "Add Activity",
        compactLabel = "Add",
        selectedIcon = Icons.Rounded.AddCircle,
        unselectedIcon = Icons.Outlined.AddCircleOutline
    ),
    HISTORY(
        route = "history",
        fullTitle = "Activity History",
        compactLabel = "History",
        selectedIcon = Icons.AutoMirrored.Rounded.ListAlt,
        unselectedIcon = Icons.AutoMirrored.Rounded.ListAlt
    ),
    GOALS(
        route = "goals",
        fullTitle = "Goals",
        compactLabel = "Goals",
        selectedIcon = Icons.Rounded.Flag,
        unselectedIcon = Icons.Outlined.Flag
    ),
    ACHIEVEMENTS(
        route = "achievements",
        fullTitle = "Achievements",
        compactLabel = "Badges",
        selectedIcon = Icons.Rounded.EmojiEvents,
        unselectedIcon = Icons.Outlined.EmojiEvents
    ),
    SETTINGS(
        route = "settings",
        fullTitle = "Settings",
        compactLabel = "Settings",
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
}

const val ROUTE_AI_ASSISTANT = "ai_assistant"

@Composable
fun FitStreakApp(
    viewModel: FitStreakViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val aiUiState by viewModel.aiUiState.collectAsStateWithLifecycle()
    val settings = uiState.settings
    val motionPreferences = remember(
        settings.animationsEnabled,
        settings.reducedMotionEnabled,
        settings.hapticFeedbackEnabled,
        settings.soundEffectsEnabled
    ) {
        FitStreakMotionPreferences(
            animationsEnabled = settings.animationsEnabled,
            reducedMotionEnabled = settings.reducedMotionEnabled,
            hapticFeedbackEnabled = settings.hapticFeedbackEnabled,
            soundEffectsEnabled = settings.soundEffectsEnabled
        )
    }

    CompositionLocalProvider(LocalFitStreakMotionPreferences provides motionPreferences) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: FitStreakDestination.DASHBOARD.route
    val context = LocalContext.current
    val reducedMotion = rememberReducedMotion()

    var pendingDeleteRecordId by rememberSaveable { mutableStateOf<Long?>(null) }
    val pendingDeleteRecord = pendingDeleteRecordId?.let { id ->
        uiState.allRecords.firstOrNull { it.id == id }
    }
    var isSidebarExpanded by rememberSaveable { mutableStateOf(true) }
    var showActivityModal by rememberSaveable { mutableStateOf(false) }
    var activeToastMessage by remember { mutableStateOf<String?>(null) }

    val createCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val csv = viewModel.buildCsvExport()
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(csv.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                viewModel.showMessage("CSV exported successfully")
            }.onFailure {
                viewModel.showMessage("Could not export CSV file")
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) {
                viewModel.recordAppEngagementToday()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(currentRoute) {
        viewModel.recordExploredRoute(currentRoute)
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            activeToastMessage = msg
            viewModel.consumeSnackbar()
            delay(2_600L)
            activeToastMessage = null
        }
    }

    fun navigateTo(route: String) {
        if (route != FitStreakDestination.ADD_ACTIVITY.route && uiState.editingRecord != null) {
            viewModel.cancelEditing()
        }
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openQuickAddModal() {
        viewModel.cancelEditing()
        viewModel.clearDraftPrefill()
        showActivityModal = true
    }

    fun openEditModal(record: ActivityRecord) {
        viewModel.startEditing(record)
        showActivityModal = true
    }

    fun filterHistoryByCategory(category: ActivityCategory) {
        viewModel.clearFilters()
        viewModel.updateFilterCategory(category)
        navigateTo(FitStreakDestination.HISTORY.route)
    }

    fun filterHistoryByDate(date: CalendarDate) {
        viewModel.clearFilters()
        viewModel.updateFilterStartDate(date.isoString)
        viewModel.updateFilterEndDate(date.isoString)
        navigateTo(FitStreakDestination.HISTORY.route)
    }

    fun shareCsvFile() {
        runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, "fitstreak_activities_${CalendarDate.today().isoString}.csv")
            file.writeText(viewModel.buildCsvExport(), Charsets.UTF_8)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "FitStreak Activity Export")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share FitStreak CSV"))
        }.onFailure {
            viewModel.showMessage("Unable to share CSV file")
        }
    }

    // F3: Confirmation dialog before deletion
    pendingDeleteRecord?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteRecordId = null },
            title = { Text("Delete activity?") },
            text = {
                Text(
                    "Remove \"${target.title}\" (${target.minutes} min on ${target.date.isoString})? Your dashboard metrics and alerts will recalculate immediately."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteActivity(target)
                        pendingDeleteRecordId = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoralAlert,
                        contentColor = TextOnAccent
                    ),
                    modifier = Modifier.testTag("confirm_delete_activity_button")
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteRecordId = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    AnimatedAddActivityModal(
        visible = showActivityModal,
        editingRecord = uiState.editingRecord,
        draftPrefill = uiState.draftPrefill,
        defaultCategory = settings.defaultActivityCategory,
        defaultEnergyRating = settings.defaultEnergyRating,
        onDismiss = {
            showActivityModal = false
            viewModel.cancelEditing()
            viewModel.clearDraftPrefill()
        },
        onSave = { id, title, date, cat, mins, energy, isSample, createdAt ->
            viewModel.saveActivity(
                id = id,
                title = title,
                dateInput = date,
                category = cat,
                minutesInput = mins,
                energyRating = energy,
                isSample = isSample,
                createdAt = createdAt
            )
        }
    )

    FitStreakBackdrop {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.displayCutout
                        .union(WindowInsets.navigationBars)
                        .only(WindowInsetsSides.Horizontal)
                )
        ) {
            val isExtraCompact = maxWidth < 360.dp
            val useSidebar = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (!useSidebar) {
                        FitStreakBottomBar(
                            currentRoute = currentRoute,
                            isExtraCompact = isExtraCompact,
                            reducedMotion = reducedMotion,
                            onSelectRoute = ::navigateTo
                        )
                    }
                }
            ) { innerPadding ->
                val navBarBottom = if (useSidebar) {
                    WindowInsets.navigationBars
                        .only(WindowInsetsSides.Bottom)
                        .asPaddingValues()
                        .calculateBottomPadding()
                } else {
                    0.dp
                }
                val bottomContentSpace = 84.dp + navBarBottom

                CompositionLocalProvider(LocalBottomOverlayPadding provides bottomContentSpace) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = innerPadding.calculateBottomPadding())
                                .consumeWindowInsets(innerPadding)
                                .then(
                                    if (!useSidebar) {
                                        Modifier.imePadding()
                                    } else {
                                        Modifier
                                    }
                                )
                        ) {
                            if (useSidebar) {
                                FitStreakCollapsibleSidebar(
                                    expanded = isSidebarExpanded,
                                    reducedMotion = reducedMotion,
                                    onToggleExpand = { isSidebarExpanded = !isSidebarExpanded },
                                    currentRoute = currentRoute,
                                    onSelectRoute = ::navigateTo
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .statusBarsPadding()
                                    .then(
                                        if (useSidebar) {
                                            Modifier.windowInsetsPadding(
                                                WindowInsets.ime
                                                    .exclude(WindowInsets.navigationBars)
                                                    .only(WindowInsetsSides.Bottom)
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clipToBounds()
                            ) {
                            NavHost(
                                navController = navController,
                                startDestination = FitStreakDestination.DASHBOARD.route,
                                enterTransition = {
                                    if (reducedMotion) fadeIn(tween(0))
                                    else fadeIn(animationSpec = tween(240)) + slideInVertically(
                                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                        initialOffsetY = { it / 18 }
                                    )
                                },
                                exitTransition = {
                                    if (reducedMotion) fadeOut(tween(0))
                                    else fadeOut(animationSpec = tween(180))
                                }
                            ) {
                                composable(FitStreakDestination.DASHBOARD.route) {
                                    DashboardScreen(
                                        uiState = uiState,
                                        onNavigateToAdd = ::openQuickAddModal,
                                        onNavigateToHistory = {
                                            navigateTo(FitStreakDestination.HISTORY.route)
                                        },
                                        onNavigateToGoals = {
                                            navigateTo(FitStreakDestination.GOALS.route)
                                        },
                                        onNavigateToAchievements = {
                                            navigateTo(FitStreakDestination.ACHIEVEMENTS.route)
                                        },
                                        onFilterHistoryByCategory = ::filterHistoryByCategory,
                                        onFilterHistoryByDate = ::filterHistoryByDate,
                                        onEditActivity = ::openEditModal,
                                        onDeleteActivity = { pendingDeleteRecordId = it.id },
                                        onLoadSampleData = { viewModel.loadSampleData() },
                                        onToggleTimer = { viewModel.toggleTimer() },
                                        onResetTimer = { viewModel.resetTimer() },
                                        onLogTimerSession = {
                                            viewModel.prepareLogFromTimer()
                                            showActivityModal = true
                                        },
                                        onLogSuggestion = { suggestion ->
                                            viewModel.prepareLogFromSuggestion(suggestion)
                                            showActivityModal = true
                                        },
                                        onNavigateToAi = {
                                            navigateTo(ROUTE_AI_ASSISTANT)
                                        }
                                    )
                                }

                                composable(FitStreakDestination.ADD_ACTIVITY.route) {
                                    AddEditActivityScreen(
                                        editingRecord = uiState.editingRecord,
                                        draftPrefill = uiState.draftPrefill,
                                        defaultCategory = settings.defaultActivityCategory,
                                        defaultEnergyRating = settings.defaultEnergyRating,
                                        onSave = { id, title, date, cat, mins, energy, isSample, createdAt ->
                                            viewModel.saveActivity(
                                                id = id,
                                                title = title,
                                                dateInput = date,
                                                category = cat,
                                                minutesInput = mins,
                                                energyRating = energy,
                                                isSample = isSample,
                                                createdAt = createdAt
                                            )
                                        },
                                        onCancelEdit = { viewModel.cancelEditing() },
                                        onNavigateAfterEdit = {
                                            navController.popBackStack()
                                        }
                                    )
                                }

                                composable(FitStreakDestination.HISTORY.route) {
                                    HistoryScreen(
                                        uiState = uiState,
                                        onSearchChange = viewModel::updateSearchQuery,
                                        onCategoryFilterChange = viewModel::updateFilterCategory,
                                        onStartDateChange = viewModel::updateFilterStartDate,
                                        onEndDateChange = viewModel::updateFilterEndDate,
                                        onClearFilters = viewModel::clearFilters,
                                        onEditActivity = ::openEditModal,
                                        onDeleteActivity = { pendingDeleteRecordId = it.id },
                                        onNavigateToAdd = ::openQuickAddModal,
                                        onLoadSampleData = { viewModel.loadSampleData() }
                                    )
                                }

                                composable(FitStreakDestination.GOALS.route) {
                                    GoalsScreen(
                                        uiState = uiState,
                                        onUpdateGoal = viewModel::updateWeeklyGoal
                                    )
                                }

                                composable(FitStreakDestination.ACHIEVEMENTS.route) {
                                    AchievementsScreen(
                                        uiState = uiState,
                                        onAddWaterMl = viewModel::addWaterLog,
                                        onDeleteWaterLog = viewModel::deleteWaterLog,
                                        onUpdateWaterGoalMl = viewModel::updateDailyWaterGoalMl,
                                        onAddSteps = viewModel::addStepLog,
                                        onDeleteStepLog = viewModel::deleteStepLog,
                                        onUpdateStepTarget = viewModel::updateDailyStepTarget,
                                        onClaimBadgeReward = viewModel::claimBadgeReward
                                    )
                                }

                                composable(FitStreakDestination.SETTINGS.route) {
                                    SettingsScreen(
                                        uiState = uiState,
                                        onUpdateThemeMode = viewModel::updateThemeMode,
                                        onUpdateAccentColor = viewModel::updateAccentColor,
                                        onUpdateDailyReminderEnabled = viewModel::updateDailyReminderEnabled,
                                        onUpdateReminderTime = viewModel::updateReminderTime,
                                        onUpdateInactivityAlertsEnabled = viewModel::updateInactivityAlertsEnabled,
                                        onUpdateWeeklyProgressNotificationsEnabled = viewModel::updateWeeklyProgressNotificationsEnabled,
                                        onUpdateHapticFeedbackEnabled = viewModel::updateHapticFeedbackEnabled,
                                        onUpdateAnimationsEnabled = viewModel::updateAnimationsEnabled,
                                        onUpdateReducedMotionEnabled = viewModel::updateReducedMotionEnabled,
                                        onUpdateSoundEffectsEnabled = viewModel::updateSoundEffectsEnabled,
                                        onUpdateDefaultActivityCategory = viewModel::updateDefaultActivityCategory,
                                        onUpdateDefaultEnergyRating = viewModel::updateDefaultEnergyRating,
                                        onUpdatePreferredActivityCategory = viewModel::updatePreferredActivityCategory,
                                        onUpdateWeekStartDay = viewModel::updateWeekStartDay,
                                        onUpdateWeeklyGoal = viewModel::updateWeeklyGoal,
                                        onSaveCsvToDevice = {
                                            val filename = "fitstreak_activities_${CalendarDate.today().isoString}.csv"
                                            createCsvLauncher.launch(filename)
                                        },
                                        onShareCsv = ::shareCsvFile,
                                        onLoadSampleData = { viewModel.loadSampleData() },
                                        onClearSampleData = { viewModel.clearSampleData() },
                                        onResetPreferencesOnly = { viewModel.resetPreferencesOnly() },
                                        onClearAllData = { viewModel.clearAllData() },
                                        onShowFeedbackMessage = viewModel::showMessage,
                                        onUpdateAiVoiceInputEnabled = viewModel::updateAiVoiceInputEnabled,
                                        onUpdateAiPersonalizedContextEnabled = viewModel::updateAiPersonalizedContextEnabled,
                                        onClearAiHistory = { viewModel.clearAllConversations() },
                                        onOpenAiAssistant = { navigateTo(ROUTE_AI_ASSISTANT) }
                                    )
                                }

                                composable(ROUTE_AI_ASSISTANT) {
                                    AiAssistantScreen(
                                        aiState = aiUiState,
                                        onNavigateBack = {
                                            navController.popBackStack()
                                        },
                                        onSendMessage = viewModel::sendAiMessage,
                                        onRegenerateLastResponse = viewModel::regenerateLastAiResponse,
                                        onStartNewChat = viewModel::startNewChat,
                                        onSelectConversation = viewModel::selectConversation,
                                        onDeleteConversation = viewModel::deleteConversation,
                                        onClearAllConversations = viewModel::clearAllConversations,
                                        onDismissError = viewModel::dismissAiError,
                                        onShowFeedbackMessage = viewModel::showMessage
                                    )
                                }
                            }
                        }
                    }

                    val showFloatingAiButton = currentRoute != ROUTE_AI_ASSISTANT &&
                        currentRoute != FitStreakDestination.ADD_ACTIVITY.route &&
                        !showActivityModal

                    AnimatedVisibility(
                        visible = showFloatingAiButton,
                        enter = if (reducedMotion) fadeIn(tween(0)) else fadeIn(tween(200)),
                        exit = if (reducedMotion) fadeOut(tween(0)) else fadeOut(tween(150)),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(
                                end = 16.dp,
                                bottom = if (useSidebar) {
                                    20.dp + navBarBottom
                                } else {
                                    innerPadding.calculateBottomPadding() + 10.dp
                                }
                            )
                    ) {
                        FloatingAiAssistantButton(
                            onClick = { navigateTo(ROUTE_AI_ASSISTANT) }
                        )
                    }

                    // Animated Floating Frosted Glass Toast Notification
                    AnimatedVisibility(
                        visible = activeToastMessage != null,
                        enter = if (reducedMotion) fadeIn(tween(0)) else (
                            fadeIn(tween(220)) + slideInVertically(initialOffsetY = { it / 2 })
                            ),
                        exit = if (reducedMotion) fadeOut(tween(0)) else (
                            fadeOut(tween(180)) + slideOutVertically(targetOffsetY = { it / 2 })
                            ),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(
                                start = 16.dp,
                                end = 16.dp,
                                bottom = if (useSidebar) {
                                    (if (showFloatingAiButton) 82.dp else 18.dp) + navBarBottom
                                } else {
                                    innerPadding.calculateBottomPadding() + (if (showFloatingAiButton) 70.dp else 8.dp)
                                }
                            )
                    ) {
                        val palette = MaterialTheme.fitStreakPalette
                        val toastShape = RoundedCornerShape(18.dp)
                        Box(
                            modifier = Modifier
                                .widthIn(max = 460.dp)
                                .clip(toastShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = if (palette.isDark) {
                                            listOf(
                                                Color(0x36FFFFFF),
                                                CyanElectric.copy(alpha = 0.18f),
                                                palette.accentPrimary.copy(alpha = 0.16f)
                                            )
                                        } else {
                                            listOf(
                                                Color(0xF0FFFFFF),
                                                Color(0xEAF1F5FF),
                                                palette.accentPrimary.copy(alpha = 0.10f)
                                            )
                                        }
                                    )
                                )
                                .border(
                                    width = 1.dp,
                                    brush = Brush.linearGradient(
                                        listOf(palette.glassCardHighlight, palette.accentOnSurface.copy(alpha = 0.55f))
                                    ),
                                    shape = toastShape
                                )
                                .testTag("fitstreak_toast_banner")
                        ) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .compatBlur(radius = 20.dp)
                                    .background(if (palette.isDark) Color(0x8A0B1228) else Color(0x33FFFFFF))
                            )
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = palette.accentOnSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = activeToastMessage.orEmpty(),
                                    style = MaterialTheme.fitStreakTypography.alertMessage,
                                    color = TextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun FitStreakBottomBar(
    currentRoute: String,
    isExtraCompact: Boolean,
    reducedMotion: Boolean,
    onSelectRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = MaterialTheme.fitStreakPalette
    val barShape = RoundedCornerShape(26.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                horizontal = if (isExtraCompact) 6.dp else 12.dp,
                vertical = 10.dp
            )
            .drawBehind {
                val r = 26.dp.toPx()
                drawRoundRect(
                    color = palette.accentPrimary.copy(alpha = if (palette.isDark) 0.22f else 0.14f),
                    topLeft = Offset(-2.dp.toPx(), 1.dp.toPx()),
                    size = Size(size.width + 4.dp.toPx(), size.height + 4.dp.toPx()),
                    cornerRadius = CornerRadius(r + 2.dp.toPx(), r + 2.dp.toPx()),
                    style = Stroke(width = 7.dp.toPx())
                )
            }
            .clip(barShape)
            .background(
                Brush.verticalGradient(
                    colors = if (palette.isDark) {
                        listOf(
                            Color(0x2EFFFFFF),
                            GlassNavFill,
                            Color(0x36080D1C)
                        )
                    } else {
                        listOf(
                            Color(0xECFFFFFF),
                            GlassNavFill,
                            Color(0xE0EAF0FF)
                        )
                    }
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        GlassCardHighlight,
                        GlassBorder,
                        palette.accentPrimary.copy(alpha = 0.30f)
                    )
                ),
                shape = barShape
            )
    ) {
        // Real background blur frost layer behind nav items
        Box(
            modifier = Modifier
                .matchParentSize()
                .compatBlur(radius = 26.dp)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x268B5CF6), Color.Transparent),
                            center = Offset(size.width * 0.20f, 0f),
                            radius = size.width * 0.45f
                        ),
                        radius = size.width * 0.45f,
                        center = Offset(size.width * 0.20f, 0f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x2222D3EE), Color.Transparent),
                            center = Offset(size.width * 0.80f, size.height),
                            radius = size.width * 0.45f
                        ),
                        radius = size.width * 0.45f,
                        center = Offset(size.width * 0.80f, size.height)
                    )
                }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (isExtraCompact) 3.dp else 6.dp,
                    vertical = 6.dp
                ),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FitStreakDestination.entries.forEach { dest ->
                val selected = currentRoute == dest.route
                val interactionSource = remember { MutableInteractionSource() }
                val pillAlpha by animateFloatAsState(
                    targetValue = if (selected) 1f else 0f,
                    animationSpec = if (reducedMotion) tween(0) else tween(200),
                    label = "nav_pill_${dest.route}"
                )
                val iconTint by animateColorAsState(
                    targetValue = if (selected) CyanElectric else TextSecondary.copy(alpha = 0.72f),
                    animationSpec = if (reducedMotion) tween(0) else tween(180),
                    label = "nav_tint_${dest.route}"
                )

                val labelTint by animateColorAsState(
                    targetValue = if (selected) TextPrimary else TextSecondary.copy(alpha = 0.78f),
                    animationSpec = if (reducedMotion) tween(0) else tween(180),
                    label = "nav_label_tint_${dest.route}"
                )

                val itemShape = RoundedCornerShape(18.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .clip(itemShape)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = LocalIndication.current,
                            onClick = { onSelectRoute(dest.route) }
                        )
                        .testTag("nav_${dest.route}"),
                    contentAlignment = Alignment.Center
                ) {
                    // Glowing active navigation indicator
                    if (pillAlpha > 0.01f) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .padding(horizontal = 2.dp, vertical = 2.dp)
                                .graphicsLayer { alpha = pillAlpha }
                                .drawBehind {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                CyanElectric.copy(alpha = 0.28f),
                                                PurplePrimary.copy(alpha = 0.16f),
                                                Color.Transparent
                                            ),
                                            radius = size.maxDimension * 0.7f
                                        )
                                    )
                                }
                                .clip(itemShape)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            PurplePrimary.copy(alpha = 0.30f),
                                            CyanElectric.copy(alpha = 0.22f)
                                        )
                                    )
                                )
                                .border(
                                    width = 0.75.dp,
                                    color = Color(0x48FFFFFF),
                                    shape = itemShape
                                )
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = if (isExtraCompact) 0.dp else 2.dp)
                    ) {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = dest.fullTitle,
                            tint = iconTint,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = dest.compactLabel,
                            style = if (selected) {
                                MaterialTheme.fitStreakTypography.navLabelSelected
                            } else {
                                MaterialTheme.fitStreakTypography.navLabel
                            },
                            color = labelTint,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FitStreakCollapsibleSidebar(
    expanded: Boolean,
    reducedMotion: Boolean,
    onToggleExpand: () -> Unit,
    currentRoute: String,
    onSelectRoute: (String) -> Unit
) {
    val sidebarWidth by animateDpAsState(
        targetValue = if (expanded) 232.dp else 78.dp,
        animationSpec = if (reducedMotion) tween(0) else spring(),
        label = "sidebar_width"
    )

    val palette = MaterialTheme.fitStreakPalette
    Box(
        modifier = Modifier
            .width(sidebarWidth)
            .fillMaxHeight()
            .background(
                Brush.verticalGradient(
                    colors = if (palette.isDark) {
                        listOf(
                            Color(0x28FFFFFF),
                            GlassNavFill,
                            Color(0x24080D1C)
                        )
                    } else {
                        listOf(
                            Color(0xECFFFFFF),
                            GlassNavFill,
                            Color(0xE0EAF0FF)
                        )
                    }
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(GlassCardHighlight, GlassBorder, GlassBorderSubtle)
                ),
                shape = RoundedCornerShape(0.dp)
            )
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .compatBlur(radius = 24.dp)
                .background(if (palette.isDark) Color(0x140B1228) else Color(0x14FFFFFF))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (expanded) Arrangement.SpaceBetween else Arrangement.Center
            ) {
                if (expanded) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FitStreakLogoMark(size = 36.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "FitStreak",
                                style = MaterialTheme.fitStreakTypography.goalHeading.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TextPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = "V2 Dashboard",
                                style = MaterialTheme.fitStreakTypography.chartAxisLabel,
                                color = PurpleGlow,
                                maxLines = 1
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onToggleExpand,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("sidebar_collapse_toggle")
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.AutoMirrored.Rounded.MenuOpen else Icons.Rounded.Menu,
                        contentDescription = if (expanded) "Collapse sidebar" else "Expand sidebar",
                        tint = CyanElectric
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Text(
                    text = "Move More. Stay Active.",
                    style = MaterialTheme.fitStreakTypography.secondaryDescription,
                    color = CyanElectric,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            HorizontalDivider(color = GlassBorder, modifier = Modifier.padding(vertical = 6.dp))

            FitStreakDestination.entries.forEach { dest ->
                val selected = currentRoute == dest.route
                val interactionSource = remember { MutableInteractionSource() }
                val isHovered by interactionSource.collectIsHoveredAsState()

                val bgBrush = when {
                    selected -> Brush.horizontalGradient(
                        listOf(PurplePrimary.copy(alpha = 0.34f), CyanElectric.copy(alpha = 0.24f))
                    )
                    isHovered -> Brush.horizontalGradient(
                        listOf(Color(0x28FFFFFF), Color(0x14FFFFFF))
                    )
                    else -> Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                }

                val textColor by animateColorAsState(
                    targetValue = when {
                        selected -> CyanElectric
                        isHovered -> TextPrimary
                        else -> TextSecondary
                    },
                    label = "sidebar_text_${dest.route}"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(bgBrush)
                        .then(
                            if (selected) {
                                Modifier.border(0.75.dp, Color(0x45FFFFFF), RoundedCornerShape(14.dp))
                            } else {
                                Modifier
                            }
                        )
                        .hoverable(interactionSource)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = LocalIndication.current
                        ) { onSelectRoute(dest.route) }
                        .padding(horizontal = 12.dp)
                        .testTag("sidebar_nav_${dest.route}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = if (expanded) Arrangement.Start else Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = dest.fullTitle,
                        tint = textColor,
                        modifier = Modifier.size(22.dp)
                    )
                    if (expanded) {
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = dest.fullTitle,
                            style = if (selected) {
                                MaterialTheme.fitStreakTypography.kpiLabel.copy(
                                    fontWeight = FontWeight.SemiBold
                                )
                            } else {
                                MaterialTheme.fitStreakTypography.kpiLabel
                            },
                            color = if (selected) TextPrimary else textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            run {
                val aiSelected = currentRoute == ROUTE_AI_ASSISTANT
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (aiSelected) {
                                Brush.horizontalGradient(
                                    listOf(PurplePrimary.copy(alpha = 0.36f), CyanElectric.copy(alpha = 0.28f))
                                )
                            } else {
                                Brush.horizontalGradient(listOf(Color(0x1622D3EE), Color(0x108B5CF6)))
                            }
                        )
                        .border(
                            width = 0.85.dp,
                            color = if (aiSelected) CyanElectric else CyanElectric.copy(alpha = 0.40f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelectRoute(ROUTE_AI_ASSISTANT) }
                        .padding(horizontal = 12.dp)
                        .testTag("sidebar_nav_ai_assistant"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = if (expanded) Arrangement.Start else Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "FitStreak AI Assistant",
                        tint = CyanElectric,
                        modifier = Modifier.size(22.dp)
                    )
                    if (expanded) {
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "FitStreak AI",
                            style = MaterialTheme.fitStreakTypography.kpiLabel.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (expanded) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x1EFFFFFF))
                        .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                ) {
                    Text(
                        text = "FitStreak V2 • Local Offline\nIAIB 2026 Edition",
                        style = MaterialTheme.fitStreakTypography.chartAxisLabel,
                        color = TextMuted,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingAiAssistantButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = MaterialTheme.fitStreakPalette
    val pillShape = RoundedCornerShape(26.dp)
    Row(
        modifier = modifier
            .height(50.dp)
            .drawBehind {
                drawRoundRect(
                    color = CyanElectric.copy(alpha = 0.28f),
                    topLeft = Offset(-2.dp.toPx(), 1.dp.toPx()),
                    size = Size(size.width + 4.dp.toPx(), size.height + 4.dp.toPx()),
                    cornerRadius = CornerRadius(28.dp.toPx(), 28.dp.toPx()),
                    style = Stroke(width = 5.dp.toPx())
                )
            }
            .clip(pillShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(palette.accentPrimary, ElectricBlue, CyanElectric)
                )
            )
            .border(1.dp, Color(0x66FFFFFF), pillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp)
            .testTag("floating_ai_assistant_button"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = "Open FitStreak AI Assistant",
            tint = TextOnAccent,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = "Ask AI",
            style = MaterialTheme.fitStreakTypography.buttonLabel,
            color = TextOnAccent
        )
    }
}
