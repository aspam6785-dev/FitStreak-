package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.components.rememberReducedMotion
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.AddEditActivityScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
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

@Composable
fun FitStreakApp(
    viewModel: FitStreakViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: FitStreakDestination.DASHBOARD.route
    val context = LocalContext.current
    val reducedMotion = rememberReducedMotion()

    var pendingDeleteRecord by remember { mutableStateOf<ActivityRecord?>(null) }
    var isSidebarExpanded by remember { mutableStateOf(true) }
    var showActivityModal by remember { mutableStateOf(false) }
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
            onDismissRequest = { pendingDeleteRecord = null },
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
                        pendingDeleteRecord = null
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
                TextButton(onClick = { pendingDeleteRecord = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    AnimatedAddActivityModal(
        visible = showActivityModal,
        editingRecord = uiState.editingRecord,
        draftPrefill = uiState.draftPrefill,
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
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useSidebar = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useSidebar) {
                        FitStreakBottomBar(
                            currentRoute = currentRoute,
                            onSelectRoute = ::navigateTo
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useSidebar) {
                            FitStreakCollapsibleSidebar(
                                expanded = isSidebarExpanded,
                                reducedMotion = reducedMotion,
                                onToggleExpand = { isSidebarExpanded = !isSidebarExpanded },
                                currentRoute = currentRoute,
                                onSelectRoute = ::navigateTo
                            )
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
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
                                        onDeleteActivity = { pendingDeleteRecord = it },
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
                                        }
                                    )
                                }

                                composable(FitStreakDestination.ADD_ACTIVITY.route) {
                                    AddEditActivityScreen(
                                        editingRecord = uiState.editingRecord,
                                        draftPrefill = uiState.draftPrefill,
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
                                        onDeleteActivity = { pendingDeleteRecord = it },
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
                                    AchievementsScreen(uiState = uiState)
                                }

                                composable(FitStreakDestination.SETTINGS.route) {
                                    SettingsScreen(
                                        uiState = uiState,
                                        onNavigateToGoals = { navigateTo(FitStreakDestination.GOALS.route) },
                                        onSaveCsvToDevice = {
                                            val filename = "fitstreak_activities_${CalendarDate.today().isoString}.csv"
                                            createCsvLauncher.launch(filename)
                                        },
                                        onShareCsv = ::shareCsvFile,
                                        onLoadSampleData = { viewModel.loadSampleData() },
                                        onClearSampleData = { viewModel.clearSampleData() },
                                        onClearAllData = { viewModel.clearAllData() }
                                    )
                                }
                            }
                        }
                    }

                    // Animated Floating Glass Toast Notification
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
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = NavySurfaceElevated.copy(alpha = 0.96f),
                            border = BorderStroke(1.dp, CyanElectric.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .widthIn(max = 460.dp)
                                .shadow(16.dp, RoundedCornerShape(16.dp), ambientColor = PurplePrimary.copy(alpha = 0.35f))
                                .testTag("fitstreak_toast_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = CyanElectric,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = activeToastMessage.orEmpty(),
                                    style = MaterialTheme.typography.labelLarge,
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

@Composable
private fun FitStreakBottomBar(
    currentRoute: String,
    onSelectRoute: (String) -> Unit
) {
    Surface(
        color = NavySurface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, GlassBorder),
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets(0, 0, 0, 0)
        ) {
            FitStreakDestination.entries.forEach { dest ->
                val selected = currentRoute == dest.route
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectRoute(dest.route) },
                    icon = {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = dest.fullTitle
                        )
                    },
                    label = {
                        Text(
                            text = dest.compactLabel,
                            fontSize = 10.sp,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Clip
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyanElectric,
                        selectedTextColor = CyanElectric,
                        indicatorColor = PurplePrimary.copy(alpha = 0.25f),
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    ),
                    modifier = Modifier.testTag("nav_${dest.route}")
                )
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

    Surface(
        color = NavySurface.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, GlassBorder),
        modifier = Modifier
            .width(sidebarWidth)
            .fillMaxHeight()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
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
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = "V2 Dashboard",
                                style = MaterialTheme.typography.labelSmall,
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
                    style = MaterialTheme.typography.bodySmall,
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
                        listOf(PurplePrimary.copy(alpha = 0.30f), ElectricBlue.copy(alpha = 0.22f))
                    )
                    isHovered -> Brush.horizontalGradient(
                        listOf(Color(0x1EFFFFFF), Color(0x0DFFFFFF))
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
                        .hoverable(interactionSource)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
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
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (expanded) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NavySurfaceElevated,
                    border = BorderStroke(1.dp, PurplePrimary.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "FitStreak V2 • Local Offline\nIAIB 2026 Edition",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}
