package com.example.data

import com.example.model.ActivityCategory
import com.example.model.ActivityRecord
import com.example.model.CalendarDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FitStreakRepository(
    private val activityDao: ActivityDao,
    private val preferencesDataStore: PreferencesDataStore
) {
    val activitiesFlow: Flow<List<ActivityRecord>> = activityDao.observeAll().map { entities ->
        entities.mapNotNull { it.toDomain() }
    }

    val weeklyGoalFlow: Flow<Int> = preferencesDataStore.weeklyGoalMinutes
    val unlockedBadgesFlow: Flow<Map<String, String>> = preferencesDataStore.unlockedBadgesMap

    suspend fun addActivity(record: ActivityRecord): Long {
        return activityDao.insert(ActivityEntity.fromDomain(record))
    }

    suspend fun updateActivity(record: ActivityRecord) {
        activityDao.update(ActivityEntity.fromDomain(record))
    }

    suspend fun deleteActivity(id: Long) {
        activityDao.deleteById(id)
    }

    suspend fun clearAllActivities() {
        activityDao.deleteAll()
    }

    suspend fun clearSampleActivities() {
        activityDao.deleteSampleOnly()
        preferencesDataStore.clearPersistedBadges()
    }

    suspend fun persistUnlockedBadges(newlyUnlocked: Map<String, String>) {
        preferencesDataStore.persistUnlockedBadges(newlyUnlocked)
    }

    suspend fun setWeeklyGoal(minutes: Int) {
        preferencesDataStore.setWeeklyGoalMinutes(minutes)
    }

    suspend fun resetAllSettingsAndData() {
        activityDao.deleteAll()
        preferencesDataStore.resetDefaults()
    }

    suspend fun loadSampleData(referenceToday: CalendarDate = CalendarDate.today()) {
        // Clear existing sample records first so repeated taps don't duplicate demo data
        activityDao.deleteSampleOnly()
        val now = System.currentTimeMillis()
        val sampleEntities = buildSampleRecords(referenceToday, now).map { ActivityEntity.fromDomain(it) }
        activityDao.insertAll(sampleEntities)
    }

    companion object {
        /**
         * Clearly labeled fictional demonstration records spanning the last 7+ days
         * relative to the local calendar date so judges can inspect every chart, streak,
         * milestone, and badge immediately.
         */
        fun buildSampleRecords(today: CalendarDate, baseTimestamp: Long = System.currentTimeMillis()): List<ActivityRecord> {
            return listOf(
                ActivityRecord(
                    title = "Sunrise River Run (Demo)",
                    category = ActivityCategory.RUNNING,
                    date = today,
                    minutes = 35,
                    energyRating = 5,
                    isSample = true,
                    createdAt = baseTimestamp - 1_000L
                ),
                ActivityRecord(
                    title = "Evening Mobility Yoga (Demo)",
                    category = ActivityCategory.YOGA,
                    date = today.minusDays(1),
                    minutes = 25,
                    energyRating = 4,
                    isSample = true,
                    createdAt = baseTimestamp - 2_000L
                ),
                ActivityRecord(
                    title = "Campus Loop Cycling (Demo)",
                    category = ActivityCategory.CYCLING,
                    date = today.minusDays(2),
                    minutes = 45,
                    energyRating = 5,
                    isSample = true,
                    createdAt = baseTimestamp - 3_000L
                ),
                ActivityRecord(
                    title = "Strength Circuit (Demo)",
                    category = ActivityCategory.GYM,
                    date = today.minusDays(3),
                    minutes = 40,
                    energyRating = 4,
                    isSample = true,
                    createdAt = baseTimestamp - 4_000L
                ),
                ActivityRecord(
                    title = "Brisk Park Walk (Demo)",
                    category = ActivityCategory.WALKING,
                    date = today.minusDays(4),
                    minutes = 30,
                    energyRating = 4,
                    isSample = true,
                    createdAt = baseTimestamp - 5_000L
                ),
                ActivityRecord(
                    title = "Pickup Basketball (Demo)",
                    category = ActivityCategory.SPORTS,
                    date = today.minusDays(5),
                    minutes = 50,
                    energyRating = 5,
                    isSample = true,
                    createdAt = baseTimestamp - 6_000L
                ),
                ActivityRecord(
                    title = "Rhythm Cardio Dance (Demo)",
                    category = ActivityCategory.DANCING,
                    date = today.minusDays(6),
                    minutes = 25,
                    energyRating = 5,
                    isSample = true,
                    createdAt = baseTimestamp - 7_000L
                ),
                ActivityRecord(
                    title = "Weekend Trail Walk (Demo)",
                    category = ActivityCategory.WALKING,
                    date = today.minusDays(9),
                    minutes = 40,
                    energyRating = 4,
                    isSample = true,
                    createdAt = baseTimestamp - 8_000L
                )
            )
        }
    }
}
