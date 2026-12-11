package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ActivityEntity
import com.example.data.FitStreakDatabase
import com.example.data.FitStreakRepository
import com.example.data.PreferencesDataStore
import com.example.model.ActivityCategory
import com.example.model.ActivityRecord
import com.example.model.CalendarDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var database: FitStreakDatabase
    private lateinit var repository: FitStreakRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, FitStreakDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = FitStreakRepository(
            activityDao = database.activityDao(),
            preferencesDataStore = PreferencesDataStore(context)
        )
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun `app name matches FitStreak`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("FitStreak", appName)
    }

    @Test
    fun `room persistence supports add edit delete and sample data`() = runBlocking {
        val today = CalendarDate.today()
        val insertedId = repository.addActivity(
            ActivityRecord(
                title = "Morning Walk",
                category = ActivityCategory.WALKING,
                date = today,
                minutes = 30,
                energyRating = 4
            )
        )
        var list = repository.activitiesFlow.first()
        assertEquals(1, list.size)
        assertEquals("Morning Walk", list.first().title)

        repository.updateActivity(
            list.first().copy(title = "Updated Walk", minutes = 45)
        )
        list = repository.activitiesFlow.first()
        assertEquals("Updated Walk", list.first().title)
        assertEquals(45, list.first().minutes)

        repository.deleteActivity(insertedId)
        list = repository.activitiesFlow.first()
        assertTrue(list.isEmpty())

        repository.loadSampleData(today)
        list = repository.activitiesFlow.first()
        assertTrue(list.size >= 7)
        assertTrue(list.all { it.isSample })

        repository.clearAllActivities()
        assertTrue(repository.activitiesFlow.first().isEmpty())
    }
}
