package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FitStreakDatabase
import com.example.data.FitStreakRepository
import com.example.data.PreferencesDataStore
import com.example.domain.ActivitySuggestion
import com.example.domain.ActivityValidator
import com.example.domain.CsvExporter
import com.example.domain.DashboardMetrics
import com.example.domain.FitStreakCalculator
import com.example.domain.HistoryFilterCriteria
import com.example.domain.HistoryFilterEngine
import com.example.domain.ValidationResult
import com.example.model.ActivityCategory
import com.example.model.ActivityRecord
import com.example.model.CalendarDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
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

data class FitStreakUiState(
    val isLoading: Boolean = true,
    val allRecords: List<ActivityRecord> = emptyList(),
    val filteredRecords: List<ActivityRecord> = emptyList(),
    val filterState: HistoryFilterState = HistoryFilterState(),
    val dateFilterError: String? = null,
    val metrics: DashboardMetrics = FitStreakCalculator.computeMetrics(emptyList(), PreferencesDataStore.DEFAULT_WEEKLY_GOAL),
    val editingRecord: ActivityRecord? = null,
    val draftPrefill: ActivityDraftPrefill? = null,
    val timerState: TimerState = TimerState(),
    val snackbarMessage: String? = null
)

class FitStreakViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FitStreakRepository by lazy {
        val db = FitStreakDatabase.getInstance(application)
        val prefs = PreferencesDataStore(application)
        FitStreakRepository(db.activityDao(), prefs)
    }

    private val _filterState = MutableStateFlow(HistoryFilterState())
    private val _editingRecord = MutableStateFlow<ActivityRecord?>(null)
    private val _draftPrefill = MutableStateFlow<ActivityDraftPrefill?>(null)
    private val _timerState = MutableStateFlow(TimerState())
    private val _snackbarMessage = MutableStateFlow<String?>(null)

    private var timerJob: Job? = null

    private val internalState = combine(
        _filterState,
        _editingRecord,
        _draftPrefill,
        _timerState,
        _snackbarMessage
    ) { filter, editing, prefill, timer, snack ->
        InternalUiExtras(filter, editing, prefill, timer, snack)
    }

    val uiState: StateFlow<FitStreakUiState> = combine(
        repository.activitiesFlow,
        repository.weeklyGoalFlow,
        repository.unlockedBadgesFlow,
        internalState
    ) { records, weeklyGoal, persistedBadges, extras ->
        val today = CalendarDate.today()
        val metrics = FitStreakCalculator.computeMetrics(
            records = records,
            weeklyGoalMinutes = weeklyGoal,
            today = today,
            persistedBadges = persistedBadges
        )

        // Persist newly unlocked badges when real activity data unlocks them
        val newlyUnlocked = metrics.badges
            .filter { it.isUnlocked && !persistedBadges.containsKey(it.id) }
            .associate { it.id to (it.unlockedDateIso ?: today.isoString) }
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
            _filterState.value = HistoryFilterState()
            _editingRecord.value = null
            _draftPrefill.value = null
            _snackbarMessage.value = "All activity records cleared and goal reset to 300 min"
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
    }
}
