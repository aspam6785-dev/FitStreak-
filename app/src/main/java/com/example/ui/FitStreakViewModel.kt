package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiStreamResult
import com.example.ai.FirebaseAiFitnessService
import com.example.ai.FitStreakAiService
import com.example.ai.FitStreakContextBuilder
import com.example.data.FitStreakDatabase
import com.example.data.FitStreakRepository
import com.example.data.PreferencesDataStore
import com.example.domain.ActivitySuggestion
import com.example.domain.ActivityValidator
import com.example.domain.CsvExporter
import com.example.domain.DashboardMetrics
import com.example.domain.FitStreakCalculator
import com.example.domain.GamificationEngine
import com.example.domain.HistoryFilterCriteria
import com.example.domain.HistoryFilterEngine
import com.example.domain.ValidationResult
import com.example.model.AccentColorOption
import com.example.model.AchievementsDashboardState
import com.example.model.ActivityCategory
import com.example.model.ActivityRecord
import com.example.model.AiGenerationState
import com.example.model.AiPreferences
import com.example.model.AiPromptValidator
import com.example.model.CalendarDate
import com.example.model.ChatConversation
import com.example.model.ChatMessage
import com.example.model.ChatSender
import com.example.model.FitStreakSettings
import com.example.model.GamificationPreferences
import com.example.model.StepLog
import com.example.model.ThemeMode
import com.example.model.WaterLog
import com.example.model.WeekStartDay
import com.example.notifications.FitStreakReminderScheduler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistoryFilterState(
    val searchQuery: String = "",
    val selectedCategory: ActivityCategory? = null,
    val startDateInput: String = "",
    val endDateInput: String = ""
) {
    val hasActiveFilters: Boolean
        get() = searchQuery.isNotBlank() ||
            selectedCategory != null ||
            startDateInput.isNotBlank() ||
            endDateInput.isNotBlank()
}

data class TimerState(
    val elapsedSeconds: Int = 0,
    val isRunning: Boolean = false
)

data class ActivityDraftPrefill(
    val category: ActivityCategory? = null,
    val minutes: Int? = null,
    val title: String? = null
)

data class AiAssistantUiState(
    val activeConversationId: Long? = null,
    val conversations: List<ChatConversation> = emptyList(),
    val messages: List<ChatMessage> = emptyList(),
    val generationState: AiGenerationState = AiGenerationState.Idle,
    val aiPreferences: AiPreferences = AiPreferences()
)

data class FitStreakUiState(
    val isLoading: Boolean = true,
    val allRecords: List<ActivityRecord> = emptyList(),
    val filteredRecords: List<ActivityRecord> = emptyList(),
    val filterState: HistoryFilterState = HistoryFilterState(),
    val dateFilterError: String? = null,
    val metrics: DashboardMetrics = FitStreakCalculator.computeMetrics(emptyList(), PreferencesDataStore.DEFAULT_WEEKLY_GOAL),
    val achievements: AchievementsDashboardState = GamificationEngine.computeAchievementsState(emptyList(), emptyList(), emptyList(), PreferencesDataStore.DEFAULT_WEEKLY_GOAL),
    val settings: FitStreakSettings = FitStreakSettings(),
    val aiPreferences: AiPreferences = AiPreferences(),
    val aiConversationCount: Int = 0,
    val editingRecord: ActivityRecord? = null,
    val draftPrefill: ActivityDraftPrefill? = null,
    val timerState: TimerState = TimerState(),
    val snackbarMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class FitStreakViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FitStreakRepository by lazy {
        val db = FitStreakDatabase.getInstance(application)
        val prefs = PreferencesDataStore(application)
        FitStreakRepository(
            activityDao = db.activityDao(),
            preferencesDataStore = prefs,
            waterLogDao = db.waterLogDao(),
            stepLogDao = db.stepLogDao(),
            chatDao = db.chatDao()
        )
    }

    internal var aiService: FitStreakAiService = FirebaseAiFitnessService()

    private val _filterState = MutableStateFlow(HistoryFilterState())
    private val _editingRecord = MutableStateFlow<ActivityRecord?>(null)
    private val _draftPrefill = MutableStateFlow<ActivityDraftPrefill?>(null)
    private val _timerState = MutableStateFlow(TimerState())
    private val _snackbarMessage = MutableStateFlow<String?>(null)

    private val _activeConversationId = MutableStateFlow<Long?>(null)
    private val _aiGenerationState = MutableStateFlow<AiGenerationState>(AiGenerationState.Idle)

    private var timerJob: Job? = null
    private var aiJob: Job? = null

    private val internalState = combine(
        _filterState,
        _editingRecord,
        _draftPrefill,
        _timerState,
        _snackbarMessage
    ) { filter, editing, prefill, timer, snack ->
        InternalUiExtras(filter, editing, prefill, timer, snack)
    }

    private val gamificationDataFlow = combine(
        repository.waterLogsFlow,
        repository.stepLogsFlow,
        repository.gamificationPrefsFlow,
        repository.aiPrefsFlow,
        repository.conversationsFlow
    ) { waterLogs, stepLogs, gamificationPrefs, aiPrefs, conversations ->
        GamificationInputs(waterLogs, stepLogs, gamificationPrefs, aiPrefs, conversations.size)
    }

    private val activeMessagesFlow = _activeConversationId.flatMapLatest { conversationId ->
        if (conversationId == null) flowOf(emptyList())
        else repository.observeChatMessages(conversationId)
    }

    val aiUiState: StateFlow<AiAssistantUiState> = combine(
        _activeConversationId,
        repository.conversationsFlow,
        activeMessagesFlow,
        _aiGenerationState,
        repository.aiPrefsFlow
    ) { activeId, conversations, messages, genState, aiPrefs ->
        AiAssistantUiState(
            activeConversationId = activeId,
            conversations = conversations,
            messages = messages,
            generationState = genState,
            aiPreferences = aiPrefs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AiAssistantUiState()
    )

    val uiState: StateFlow<FitStreakUiState> = combine(
        repository.activitiesFlow,
        repository.weeklyGoalFlow,
        repository.unlockedBadgesFlow,
        repository.settingsFlow,
        combine(internalState, gamificationDataFlow) { extras, gamInputs -> extras to gamInputs }
    ) { records, weeklyGoal, persistedBadges, settings, (extras, gamInputs) ->
        val today = CalendarDate.today()
        val metrics = FitStreakCalculator.computeMetrics(
            records = records,
            weeklyGoalMinutes = weeklyGoal,
            today = today,
            persistedBadges = persistedBadges
        )

        val achievements = GamificationEngine.computeAchievementsState(
            records = records,
            waterLogs = gamInputs.waterLogs,
            stepLogs = gamInputs.stepLogs,
            weeklyGoalMinutes = weeklyGoal,
            weekStartDay = settings.weekStartDay,
            gamificationPrefs = gamInputs.prefs,
            persistedBadges = persistedBadges,
            today = today
        )

        // Persist newly unlocked badges (both core + V5 gamified badges) without duplicates
        val newlyUnlocked = buildMap {
            metrics.badges
                .filter { it.isUnlocked && !persistedBadges.containsKey(it.id) }
                .forEach { put(it.id, it.unlockedDateIso ?: today.isoString) }
            achievements.badges
                .filter { it.isUnlocked && !persistedBadges.containsKey(it.id) }
                .forEach { put(it.id, it.unlockedDateIso ?: today.isoString) }
        }
        if (newlyUnlocked.isNotEmpty()) {
            viewModelScope.launch {
                repository.persistUnlockedBadges(newlyUnlocked)
            }
        }

        val (filtered, dateError) = applyFilters(records, extras.filter)
        FitStreakUiState(
            isLoading = false,
            allRecords = records,
            filteredRecords = filtered,
            filterState = extras.filter,
            dateFilterError = dateError,
            metrics = metrics,
            achievements = achievements,
            settings = settings,
            aiPreferences = gamInputs.aiPrefs,
            aiConversationCount = gamInputs.conversationCount,
            editingRecord = extras.editing,
            draftPrefill = extras.draftPrefill,
            timerState = extras.timer,
            snackbarMessage = extras.snackbarMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FitStreakUiState()
    )

    private data class InternalUiExtras(
        val filter: HistoryFilterState,
        val editing: ActivityRecord?,
        val draftPrefill: ActivityDraftPrefill?,
        val timer: TimerState,
        val snackbarMessage: String?
    )

    private data class GamificationInputs(
        val waterLogs: List<WaterLog>,
        val stepLogs: List<StepLog>,
        val prefs: GamificationPreferences,
        val aiPrefs: AiPreferences,
        val conversationCount: Int
    )

    fun saveActivity(
        id: Long = 0L,
        title: String,
        dateInput: String,
        category: ActivityCategory?,
        minutesInput: String,
        energyRating: Int,
        isSample: Boolean = false,
        createdAt: Long = System.currentTimeMillis()
    ): ValidationResult {
        val result = ActivityValidator.validate(
            id = id,
            titleInput = title,
            dateInput = dateInput,
            category = category,
            minutesInput = minutesInput,
            energyRating = energyRating,
            isSample = isSample,
            createdAt = createdAt
        )
        if (result is ValidationResult.Valid) {
            viewModelScope.launch {
                if (id == 0L) {
                    repository.addActivity(result.record)
                    _snackbarMessage.value = "Saved ${result.record.title} (${result.record.minutes} min)"
                } else {
                    repository.updateActivity(result.record)
                    _editingRecord.value = null
                    _snackbarMessage.value = "Updated ${result.record.title}"
                }
                _draftPrefill.value = null
            }
        }
        return result
    }

    fun startEditing(record: ActivityRecord) {
        _draftPrefill.value = null
        _editingRecord.value = record
    }

    fun cancelEditing() {
        _editingRecord.value = null
    }

    fun deleteActivity(record: ActivityRecord) {
        viewModelScope.launch {
            repository.deleteActivity(record.id)
            if (_editingRecord.value?.id == record.id) {
                _editingRecord.value = null
            }
            _snackbarMessage.value = "Deleted ${record.title}"
        }
    }

    fun updateSearchQuery(query: String) {
        _filterState.update { it.copy(searchQuery = query) }
    }

    fun updateFilterCategory(category: ActivityCategory?) {
        _filterState.update { it.copy(selectedCategory = category) }
    }

    fun updateFilterStartDate(date: String) {
        _filterState.update { it.copy(startDateInput = date) }
    }

    fun updateFilterEndDate(date: String) {
        _filterState.update { it.copy(endDateInput = date) }
    }

    fun clearFilters() {
        _filterState.value = HistoryFilterState()
    }

    fun updateWeeklyGoal(goalInput: String): String? {
        val (validGoal, error) = ActivityValidator.validateWeeklyGoal(goalInput)
        if (validGoal != null) {
            viewModelScope.launch {
                repository.setWeeklyGoal(validGoal)
                _snackbarMessage.value = "Weekly goal updated to $validGoal minutes"
            }
        }
        return error
    }

    // Settings Preferences (Persisted via DataStore)
    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
            _snackbarMessage.value = "Theme set to ${mode.label}"
        }
    }

    fun updateAccentColor(option: AccentColorOption) {
        viewModelScope.launch {
            repository.setAccentColor(option)
            _snackbarMessage.value = "Accent colour set to ${option.label}"
        }
    }

    fun updateDailyReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDailyReminderEnabled(enabled)
            val app = getApplication<Application>()
            val current = uiState.value.settings
            if (enabled) {
                FitStreakReminderScheduler.scheduleDailyReminder(
                    context = app,
                    hour = current.reminderHour,
                    minute = current.reminderMinute
                )
                val formatted = FitStreakReminderScheduler.formatReminderTime(
                    current.reminderHour,
                    current.reminderMinute
                )
                _snackbarMessage.value = "Daily reminder scheduled for $formatted"
            } else {
                FitStreakReminderScheduler.cancelDailyReminder(app)
                _snackbarMessage.value = "Daily activity reminder turned off"
            }
        }
    }

    fun updateReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.setReminderTime(hour, minute)
            if (uiState.value.settings.dailyReminderEnabled) {
                FitStreakReminderScheduler.scheduleDailyReminder(
                    context = getApplication(),
                    hour = hour,
                    minute = minute
                )
            }
            val formatted = FitStreakReminderScheduler.formatReminderTime(hour, minute)
            _snackbarMessage.value = "Reminder time updated to $formatted"
        }
    }

    fun updateInactivityAlertsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setInactivityAlertsEnabled(enabled)
            _snackbarMessage.value = if (enabled) {
                "Inactivity alert notifications enabled"
            } else {
                "Inactivity alert notifications muted (Dashboard safety alerts stay active)"
            }
        }
    }

    fun updateWeeklyProgressNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setWeeklyProgressNotificationsEnabled(enabled)
            _snackbarMessage.value = if (enabled) {
                "Weekly progress notifications enabled"
            } else {
                "Weekly progress notifications turned off"
            }
        }
    }

    fun updateHapticFeedbackEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setHapticFeedbackEnabled(enabled)
            _snackbarMessage.value = if (enabled) "Haptic feedback enabled" else "Haptic feedback disabled"
        }
    }

    fun updateAnimationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAnimationsEnabled(enabled)
            _snackbarMessage.value = if (enabled) "UI animations enabled" else "UI animations disabled"
        }
    }

    fun updateReducedMotionEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setReducedMotionEnabled(enabled)
            _snackbarMessage.value = if (enabled) "Reduced motion enabled" else "Reduced motion disabled"
        }
    }

    fun updateSoundEffectsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setSoundEffectsEnabled(enabled)
            _snackbarMessage.value = if (enabled) "Sound effects enabled" else "Sound effects muted"
        }
    }

    fun updateDefaultActivityCategory(category: ActivityCategory) {
        viewModelScope.launch {
            repository.setDefaultActivityCategory(category)
            _snackbarMessage.value = "Default log category set to ${category.label}"
        }
    }

    fun updateDefaultEnergyRating(rating: Int) {
        viewModelScope.launch {
            repository.setDefaultEnergyRating(rating)
            _snackbarMessage.value = "Default energy rating set to $rating / 5"
        }
    }

    fun updatePreferredActivityCategory(category: ActivityCategory) {
        viewModelScope.launch {
            repository.setPreferredActivityCategory(category)
            _snackbarMessage.value = "Preferred activity set to ${category.label}"
        }
    }

    fun updateWeekStartDay(day: WeekStartDay) {
        viewModelScope.launch {
            repository.setWeekStartDay(day)
            _snackbarMessage.value = "Weekly goal start day set to ${day.label}"
        }
    }

    fun resetPreferencesOnly() {
        viewModelScope.launch {
            repository.resetPreferencesOnly()
            FitStreakReminderScheduler.cancelDailyReminder(getApplication())
            _snackbarMessage.value = "App preferences reset to defaults (activity records kept)"
        }
    }

    fun loadSampleData() {
        viewModelScope.launch {
            repository.loadSampleData()
            _snackbarMessage.value = "Demo activity records loaded"
        }
    }

    fun clearSampleData() {
        viewModelScope.launch {
            repository.clearSampleActivities()
            _snackbarMessage.value = "Demo records removed"
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.resetAllSettingsAndData()
            FitStreakReminderScheduler.cancelDailyReminder(getApplication())
            _filterState.value = HistoryFilterState()
            _editingRecord.value = null
            _draftPrefill.value = null
            _snackbarMessage.value = "All activity records cleared and defaults restored"
        }
    }

    fun buildCsvExport(): String {
        return CsvExporter.toCsv(uiState.value.allRecords)
    }

    // Movement Timer
    fun toggleTimer() {
        if (_timerState.value.isRunning) {
            pauseTimer()
        } else {
            startTimer()
        }
    }

    fun startTimer() {
        if (_timerState.value.isRunning) return
        _timerState.update { it.copy(isRunning = true) }
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1_000L)
                _timerState.update { state ->
                    if (state.isRunning) state.copy(elapsedSeconds = state.elapsedSeconds + 1)
                    else state
                }
            }
        }
    }

    fun pauseTimer() {
        timerJob?.cancel()
        _timerState.update { it.copy(isRunning = false) }
    }

    fun resetTimer() {
        timerJob?.cancel()
        _timerState.value = TimerState(elapsedSeconds = 0, isRunning = false)
    }

    fun prepareLogFromTimer(): Int {
        pauseTimer()
        val elapsed = _timerState.value.elapsedSeconds
        val minutes = ((elapsed + 59) / 60).coerceAtLeast(1)
        _editingRecord.value = null
        _draftPrefill.value = ActivityDraftPrefill(minutes = minutes)
        resetTimer()
        return minutes
    }

    fun prepareLogFromSuggestion(suggestion: ActivitySuggestion) {
        _editingRecord.value = null
        _draftPrefill.value = ActivityDraftPrefill(
            category = suggestion.suggestedCategory,
            minutes = suggestion.suggestedMinutes,
            title = suggestion.title
        )
    }

    fun clearDraftPrefill() {
        _draftPrefill.value = null
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    // Gamification: Hydration, Manual Steps, Explorer & Badge Reward Claiming
    fun addWaterLog(amountMl: Int): String? {
        if (amountMl !in 1..5000) {
            return "Enter between 1 and 5,000 ml"
        }
        viewModelScope.launch {
            repository.addWaterLog(amountMl, CalendarDate.today())
            _snackbarMessage.value = "Logged +$amountMl ml hydration"
        }
        return null
    }

    fun deleteWaterLog(id: Long) {
        viewModelScope.launch {
            repository.deleteWaterLog(id)
            _snackbarMessage.value = "Removed hydration entry"
        }
    }

    fun updateDailyWaterGoalMl(goalInput: String): String? {
        val goal = goalInput.trim().toIntOrNull() ?: return "Enter a valid goal in ml"
        if (goal !in 500..6000) {
            return "Choose a water goal between 500 and 6,000 ml"
        }
        viewModelScope.launch {
            repository.setDailyWaterGoalMl(goal)
            _snackbarMessage.value = "Daily hydration target set to $goal ml"
        }
        return null
    }

    fun addStepLog(steps: Int): String? {
        if (steps !in 1..200000) {
            return "Enter between 1 and 200,000 steps"
        }
        viewModelScope.launch {
            repository.addStepLog(steps, CalendarDate.today())
            _snackbarMessage.value = "Recorded +$steps steps"
        }
        return null
    }

    fun deleteStepLog(id: Long) {
        viewModelScope.launch {
            repository.deleteStepLog(id)
            _snackbarMessage.value = "Removed step entry"
        }
    }

    fun updateDailyStepTarget(targetInput: String): String? {
        val target = targetInput.trim().toIntOrNull() ?: return "Enter a valid step target"
        if (target !in 1000..30000) {
            return "Choose a step target between 1,000 and 30,000 steps"
        }
        viewModelScope.launch {
            repository.setDailyStepTarget(target)
            _snackbarMessage.value = "Daily step target set to $target steps"
        }
        return null
    }

    fun claimBadgeReward(badgeId: String) {
        viewModelScope.launch {
            repository.claimBadge(badgeId)
            val badgeTitle = uiState.value.achievements.badges.firstOrNull { it.id == badgeId }?.title
            _snackbarMessage.value = if (badgeTitle != null) {
                "Reward claimed for $badgeTitle!"
            } else {
                "Achievement reward claimed!"
            }
        }
    }

    fun recordAppEngagementToday() {
        val todayIso = CalendarDate.today().isoString
        viewModelScope.launch {
            repository.recordAppEngagementDate(todayIso)
        }
    }

    fun recordExploredRoute(route: String) {
        viewModelScope.launch {
            repository.recordExploredRoute(route)
        }
    }

    // FitStreak AI Assistant Actions
    fun sendAiMessage(rawPrompt: String): Boolean {
        val prompt = AiPromptValidator.normalizeOrNull(rawPrompt)
        if (prompt == null) {
            _snackbarMessage.value = "Please enter a question before sending"
            return false
        }

        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            try {
                val now = System.currentTimeMillis()
                val existingConvId = _activeConversationId.value
                val conversationId = if (existingConvId != null) {
                    existingConvId
                } else {
                    val createdId = repository.createConversation(
                        title = AiPromptValidator.buildConversationTitle(prompt),
                        nowMillis = now
                    )
                    _activeConversationId.value = createdId
                    createdId
                }

                val priorMessages = repository.getChatMessagesOnce(conversationId)
                val existingTitle = aiUiState.value.conversations
                    .firstOrNull { it.id == conversationId }
                    ?.title
                    ?: AiPromptValidator.buildConversationTitle(prompt)

                repository.insertChatMessage(
                    ChatMessage(
                        conversationId = conversationId,
                        sender = ChatSender.USER,
                        text = prompt,
                        timestampMillis = now
                    )
                )
                repository.updateConversationMeta(
                    conversationId = conversationId,
                    title = existingTitle,
                    updatedAt = now,
                    previewText = prompt,
                    messageCount = priorMessages.size + 1
                )

                streamAssistantReply(
                    conversationId = conversationId,
                    conversationTitle = existingTitle,
                    history = priorMessages,
                    userPrompt = prompt,
                    priorMessageCount = priorMessages.size + 1
                )
            } catch (e: CancellationException) {
                throw e
            }
        }
        return true
    }

    fun regenerateLastAiResponse() {
        val activeId = _activeConversationId.value ?: return
        val currentMessages = aiUiState.value.messages
        val lastUserMsg = currentMessages.lastOrNull { it.sender == ChatSender.USER } ?: return

        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            try {
                val lastMessage = currentMessages.lastOrNull()
                if (lastMessage != null && lastMessage.sender == ChatSender.ASSISTANT) {
                    repository.deleteChatMessage(lastMessage.id)
                }
                val refreshed = repository.getChatMessagesOnce(activeId)
                val lastUserIndex = refreshed.indexOfLast { it.sender == ChatSender.USER }
                val historyBeforePrompt = if (lastUserIndex > 0) {
                    refreshed.take(lastUserIndex)
                } else {
                    emptyList()
                }
                val title = aiUiState.value.conversations
                    .firstOrNull { it.id == activeId }
                    ?.title
                    ?: AiPromptValidator.buildConversationTitle(lastUserMsg.text)

                streamAssistantReply(
                    conversationId = activeId,
                    conversationTitle = title,
                    history = historyBeforePrompt,
                    userPrompt = lastUserMsg.text,
                    priorMessageCount = refreshed.size
                )
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    private suspend fun streamAssistantReply(
        conversationId: Long,
        conversationTitle: String,
        history: List<ChatMessage>,
        userPrompt: String,
        priorMessageCount: Int
    ) {
        _aiGenerationState.value = AiGenerationState.Loading
        val snapshot = uiState.value
        val contextSummary = FitStreakContextBuilder.buildSummary(
            enabled = aiUiState.value.aiPreferences.personalizedContextEnabled,
            metrics = snapshot.metrics,
            achievements = snapshot.achievements,
            records = snapshot.allRecords,
            settings = snapshot.settings
        )

        val result = aiService.streamChatReply(
            history = history,
            userPrompt = userPrompt,
            personalizedContext = contextSummary,
            onPartialText = { partial ->
                if (partial.isNotEmpty()) {
                    _aiGenerationState.value = AiGenerationState.Streaming(partial)
                } else {
                    _aiGenerationState.value = AiGenerationState.Loading
                }
            }
        )

        when (result) {
            is AiStreamResult.Success -> {
                val replyTimestamp = System.currentTimeMillis()
                repository.insertChatMessage(
                    ChatMessage(
                        conversationId = conversationId,
                        sender = ChatSender.ASSISTANT,
                        text = result.fullText,
                        timestampMillis = replyTimestamp
                    )
                )
                repository.updateConversationMeta(
                    conversationId = conversationId,
                    title = conversationTitle,
                    updatedAt = replyTimestamp,
                    previewText = result.fullText.take(120),
                    messageCount = priorMessageCount + 1
                )
                _aiGenerationState.value = AiGenerationState.Idle
            }

            is AiStreamResult.Failure -> {
                _aiGenerationState.value = AiGenerationState.Error(
                    message = result.userMessage,
                    failedPrompt = userPrompt
                )
            }
        }
    }

    fun startNewChat() {
        aiJob?.cancel()
        _activeConversationId.value = null
        _aiGenerationState.value = AiGenerationState.Idle
    }

    fun selectConversation(conversationId: Long) {
        aiJob?.cancel()
        _activeConversationId.value = conversationId
        _aiGenerationState.value = AiGenerationState.Idle
    }

    fun deleteConversation(conversationId: Long) {
        if (_activeConversationId.value == conversationId) {
            aiJob?.cancel()
            _activeConversationId.value = null
            _aiGenerationState.value = AiGenerationState.Idle
        }
        viewModelScope.launch {
            repository.deleteConversation(conversationId)
            _snackbarMessage.value = "Conversation deleted"
        }
    }

    fun clearCurrentOrAllConversations() {
        val activeId = _activeConversationId.value
        if (activeId != null) {
            deleteConversation(activeId)
        } else {
            clearAllConversations()
        }
    }

    fun clearAllConversations() {
        aiJob?.cancel()
        _activeConversationId.value = null
        _aiGenerationState.value = AiGenerationState.Idle
        viewModelScope.launch {
            repository.clearAllConversations()
            _snackbarMessage.value = "All AI conversation history cleared"
        }
    }

    fun dismissAiError() {
        _aiGenerationState.value = AiGenerationState.Idle
    }

    fun updateAiVoiceInputEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAiVoiceInputEnabled(enabled)
            _snackbarMessage.value = if (enabled) {
                "AI voice input enabled"
            } else {
                "AI voice input disabled"
            }
        }
    }

    fun updateAiPersonalizedContextEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAiPersonalizedContextEnabled(enabled)
            _snackbarMessage.value = if (enabled) {
                "Personalized FitStreak context enabled for AI replies"
            } else {
                "AI personalized context paused (general fitness Q&A only)"
            }
        }
    }

    private fun applyFilters(
        records: List<ActivityRecord>,
        filter: HistoryFilterState
    ): Pair<List<ActivityRecord>, String?> {
        val result = HistoryFilterEngine.filter(
            records = records,
            criteria = HistoryFilterCriteria(
                searchQuery = filter.searchQuery,
                selectedCategory = filter.selectedCategory,
                startDateInput = filter.startDateInput,
                endDateInput = filter.endDateInput
            )
        )
        return result.records to result.dateError
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        aiJob?.cancel()
    }
}
