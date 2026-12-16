package com.example

import android.speech.SpeechRecognizer
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.ai.AiFailoverPolicy
import com.example.ai.FitStreakContextBuilder
import com.example.ai.SpeechErrorMapper
import com.example.data.FitStreakDatabase
import com.example.data.PreferencesDataStore
import com.example.domain.FitStreakCalculator
import com.example.domain.GamificationEngine
import com.example.model.ActivityCategory
import com.example.model.ActivityRecord
import com.example.model.AiKnowledgeCategory
import com.example.model.AiPreferences
import com.example.model.AiPromptValidator
import com.example.model.CalendarDate
import com.example.model.FitStreakAiPrompts
import com.example.model.FitStreakSettings
import com.example.model.StepLog
import com.example.model.WaterLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException
import java.lang.reflect.Proxy

class FitStreakAiAssistantTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `prompt validator rejects blank prompts and trims valid titles`() {
        assertNull(AiPromptValidator.normalizeOrNull(""))
        assertNull(AiPromptValidator.normalizeOrNull("    \n\t  "))
        assertEquals(
            "Best recovery snacks?",
            AiPromptValidator.normalizeOrNull("  Best recovery snacks?  ")
        )

        val longTitle = AiPromptValidator.buildConversationTitle(
            "Compare marathon running recovery nutrition and dynamic warm-up mobility plans"
        )
        assertTrue(longTitle.length <= 44)
        assertTrue(longTitle.endsWith("..."))
    }

    @Test
    fun `suggested questions cover all 8 required cards and 6 knowledge categories`() {
        val questions = FitStreakAiPrompts.suggestedQuestions
        assertEquals(8, questions.size)

        val titles = questions.map { it.title }
        assertTrue(titles.contains("Beginner workout guide"))
        assertTrue(titles.contains("Explain protein and carbohydrates"))
        assertTrue(titles.contains("Nutrition in common foods"))
        assertTrue(titles.contains("Walking and cycling benefits"))
        assertTrue(titles.contains("Sports rules and techniques"))
        assertTrue(titles.contains("Martial arts comparison"))
        assertTrue(titles.contains("Recovery and rest"))
        assertTrue(titles.contains("Warm-up and stretching basics"))

        assertEquals(AiKnowledgeCategory.entries.size, 6)
    }

    @Test
    fun `personalized context builder respects privacy toggle`() {
        val today = CalendarDate(2026, 12, 13)
        val records = listOf(
            ActivityRecord(
                id = 1L,
                title = "Morning Track Intervals",
                category = ActivityCategory.RUNNING,
                date = today,
                minutes = 45,
                energyRating = 5
            )
        )
        val waterLogs = listOf(WaterLog(id = 1L, date = today, amountMl = 1250))
        val stepLogs = listOf(StepLog(id = 1L, date = today, steps = 5400))
        val metrics = FitStreakCalculator.computeMetrics(records, weeklyGoalMinutes = 300, today = today)
        val achievements = GamificationEngine.computeAchievementsState(
            records = records,
            waterLogs = waterLogs,
            stepLogs = stepLogs,
            weeklyGoalMinutes = 300,
            today = today
        )

        val disabledSummary = FitStreakContextBuilder.buildSummary(
            enabled = false,
            metrics = metrics,
            achievements = achievements,
            records = records,
            settings = FitStreakSettings()
        )
        assertNull(disabledSummary)

        val enabledSummary = FitStreakContextBuilder.buildSummary(
            enabled = true,
            metrics = metrics,
            achievements = achievements,
            records = records,
            settings = FitStreakSettings(preferredActivityCategory = ActivityCategory.SPORTS)
        )
        assertNotNull(enabledSummary)
        assertTrue(enabledSummary!!.contains("45/300 active min"))
        assertTrue(enabledSummary.contains("5400/"))
        assertTrue(enabledSummary.contains("1250/"))
        assertTrue(enabledSummary.contains("Morning Track Intervals"))
        assertTrue(enabledSummary.contains("Sports"))
    }

    @Test
    fun `ai preferences persist voice and personalized context toggles across restart`() = runBlocking {
        val prefsFile = File(tempFolder.newFolder(), "fitstreak_ai_prefs.preferences_pb")

        val job1 = SupervisorJob()
        val store1 = PreferencesDataStore(
            PreferenceDataStoreFactory.create(
                scope = CoroutineScope(Dispatchers.IO + job1),
                produceFile = { prefsFile }
            )
        )
        assertEquals(AiPreferences(voiceInputEnabled = true, personalizedContextEnabled = true), store1.aiPrefsFlow.first())

        store1.setAiVoiceInputEnabled(false)
        store1.setAiPersonalizedContextEnabled(false)
        job1.cancelAndJoin()

        val job2 = SupervisorJob()
        val store2 = PreferencesDataStore(
            PreferenceDataStoreFactory.create(
                scope = CoroutineScope(Dispatchers.IO + job2),
                produceFile = { prefsFile }
            )
        )
        val loaded = store2.aiPrefsFlow.first()
        assertFalse(loaded.voiceInputEnabled)
        assertFalse(loaded.personalizedContextEnabled)
        job2.cancelAndJoin()
    }

    @Test
    fun `failover policy switches on primary timeout or transient error and rejects non-transient errors`() = runBlocking {
        // 1. Timeout on primary falls back cleanly
        val timeoutResult = AiFailoverPolicy.executeWithFailover(
            primaryTimeoutMs = 40L,
            fallbackTimeoutMs = 500L,
            runPrimary = {
                delay(250L)
                "primary"
            },
            runFallback = { "fallback-ok" }
        )
        assertEquals("fallback-ok", timeoutResult)

        // 2. Transient 503 overload falls back
        val overloadResult = AiFailoverPolicy.executeWithFailover(
            runPrimary = { throw RuntimeException("503 Service Unavailable") },
            runFallback = { "fallback-after-503" }
        )
        assertEquals("fallback-after-503", overloadResult)

        // 3. App Check 403 must NOT silently fall back
        assertFalse(AiFailoverPolicy.isTransientFailure(RuntimeException("HTTP 403 App Check token rejected")))
        assertFalse(AiFailoverPolicy.isTransientFailure(RuntimeException("HTTP 400 Invalid argument")))
        assertTrue(AiFailoverPolicy.isTransientFailure(RuntimeException("429 Too Many Requests")))
        assertTrue(AiFailoverPolicy.isTransientFailure(RuntimeException("quota exceeded")))
        assertTrue(AiFailoverPolicy.isTransientFailure(RuntimeException("deadline exceeded")))

        var fallbackInvokedOn403 = false
        var caught403 = false
        try {
            AiFailoverPolicy.executeWithFailover(
                runPrimary = { throw IllegalStateException("HTTP 403 App Check token rejected") },
                runFallback = {
                    fallbackInvokedOn403 = true
                    "should-not-run"
                }
            )
        } catch (_: IllegalStateException) {
            caught403 = true
        }
        assertTrue(caught403)
        assertFalse(fallbackInvokedOn403)

        // 4. CancellationException must rethrow without fallback
        var caughtCancel = false
        try {
            AiFailoverPolicy.executeWithFailover(
                runPrimary = { throw CancellationException("user cancelled") },
                runFallback = { "should-not-run" }
            )
        } catch (_: CancellationException) {
            caughtCancel = true
        }
        assertTrue(caughtCancel)
    }

    @Test
    fun `error mapper generates clear messages for offline, app check, and speech errors`() {
        val offlineMsg = AiFailoverPolicy.toUserFriendlyMessage(IOException("Unable to resolve host"))
        assertTrue(offlineMsg.contains("network", ignoreCase = true))

        val appCheckMsg = AiFailoverPolicy.toUserFriendlyMessage(RuntimeException("HTTP 403 App Check"))
        assertTrue(appCheckMsg.contains("App Check", ignoreCase = true))

        val noMatchSpeech = SpeechErrorMapper.toFriendlyMessage(SpeechRecognizer.ERROR_NO_MATCH)
        val permSpeech = SpeechErrorMapper.toFriendlyMessage(SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS)
        assertTrue(noMatchSpeech.isNotBlank())
        assertTrue(permSpeech.contains("permission", ignoreCase = true))
    }

    @Test
    fun `room migration 2 to 3 executes chat conversation and message DDL cleanly`() {
        val executedSql = mutableListOf<String>()
        val dbProxy = Proxy.newProxyInstance(
            SupportSQLiteDatabase::class.java.classLoader,
            arrayOf(SupportSQLiteDatabase::class.java)
        ) { _, method, args ->
            if (method.name == "execSQL" && args != null && args.isNotEmpty()) {
                executedSql.add(args[0] as String)
            }
            when (method.returnType) {
                java.lang.Boolean.TYPE -> false
                java.lang.Integer.TYPE -> 0
                java.lang.Long.TYPE -> 0L
                else -> null
            }
        } as SupportSQLiteDatabase

        FitStreakDatabase.MIGRATION_2_3.migrate(dbProxy)

        assertEquals(3, executedSql.size)
        assertTrue(executedSql[0].contains("CREATE TABLE IF NOT EXISTS `chat_conversations`"))
        assertTrue(executedSql[1].contains("CREATE TABLE IF NOT EXISTS `chat_messages`"))
        assertTrue(executedSql[1].contains("ON DELETE CASCADE"))
        assertTrue(executedSql[2].contains("index_chat_messages_conversationId"))
    }
}
