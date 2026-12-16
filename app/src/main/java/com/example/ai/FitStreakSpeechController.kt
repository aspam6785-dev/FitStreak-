package com.example.ai

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import java.util.Locale

sealed interface VoiceListeningState {
    data object Idle : VoiceListeningState
    data object Starting : VoiceListeningState
    data class Listening(val partialTranscript: String = "") : VoiceListeningState
    data class Error(val message: String) : VoiceListeningState
}

object SpeechErrorMapper {
    fun toFriendlyMessage(errorCode: Int): String {
        return when (errorCode) {
            SpeechRecognizer.ERROR_AUDIO -> "Audio capture problem. Check microphone access and try again."
            SpeechRecognizer.ERROR_CLIENT -> "Voice recognition stopped."
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is needed for voice input."
            SpeechRecognizer.ERROR_NETWORK,
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network error during speech recognition. Try again."
            SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch any speech. Speak clearly and try again."
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech recognizer is busy. Wait a moment and retry."
            SpeechRecognizer.ERROR_SERVER -> "Speech recognition service is unavailable right now."
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected. Tap the microphone and try again."
            else -> "Could not recognize speech. Please type or try again."
        }
    }
}

class FitStreakSpeechController(
    private val context: Context,
    private val onStateChanged: (VoiceListeningState) -> Unit,
    private val onFinalTranscript: (String) -> Unit
) {
    private var recognizer: SpeechRecognizer? = null

    fun isAvailable(): Boolean = SpeechRecognizer.isRecognitionAvailable(context)

    fun startListening() {
        if (!isAvailable()) {
            onStateChanged(
                VoiceListeningState.Error(
                    "Voice input isn't supported on this device. Please type your question."
                )
            )
            return
        }

        destroy()
        onStateChanged(VoiceListeningState.Starting)

        val instance = runCatching {
            SpeechRecognizer.createSpeechRecognizer(context.applicationContext)
        }.getOrElse {
            onStateChanged(
                VoiceListeningState.Error(
                    "Unable to start speech recognizer on this device."
                )
            )
            return
        }

        instance.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                onStateChanged(VoiceListeningState.Listening(""))
            }

            override fun onBeginningOfSpeech() {
                onStateChanged(VoiceListeningState.Listening(""))
            }

            override fun onRmsChanged(rmsdB: Float) = Unit

            override fun onBufferReceived(buffer: ByteArray?) = Unit

            override fun onEndOfSpeech() = Unit

            override fun onError(error: Int) {
                destroyRecognizerOnly()
                if (error == SpeechRecognizer.ERROR_CLIENT) {
                    onStateChanged(VoiceListeningState.Idle)
                } else {
                    onStateChanged(VoiceListeningState.Error(SpeechErrorMapper.toFriendlyMessage(error)))
                }
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val transcript = matches?.firstOrNull()?.trim().orEmpty()
                destroyRecognizerOnly()
                onStateChanged(VoiceListeningState.Idle)
                if (transcript.isNotEmpty()) {
                    onFinalTranscript(transcript)
                } else {
                    onStateChanged(VoiceListeningState.Error("Didn't catch any words. Try again."))
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                if (partial.isNotEmpty()) {
                    onStateChanged(VoiceListeningState.Listening(partial))
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })

        recognizer = instance

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }

        runCatching {
            instance.startListening(intent)
        }.onFailure {
            destroyRecognizerOnly()
            onStateChanged(VoiceListeningState.Error("Unable to open microphone for voice input."))
        }
    }

    fun cancelListening() {
        runCatching { recognizer?.cancel() }
        destroyRecognizerOnly()
        onStateChanged(VoiceListeningState.Idle)
    }

    fun destroy() {
        runCatching { recognizer?.cancel() }
        destroyRecognizerOnly()
        onStateChanged(VoiceListeningState.Idle)
    }

    private fun destroyRecognizerOnly() {
        runCatching { recognizer?.destroy() }
        recognizer = null
    }
}
