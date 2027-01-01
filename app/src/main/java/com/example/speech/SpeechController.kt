package com.example.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.model.GenderPresentation
import com.example.model.VoiceAccent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

private const val TAG = "SpeechController"

/**
 * Coordinates Android SpeechRecognizer for voice input and TextToSpeech for spoken output.
 * Exposes live RMS audio amplitude and speaking ticks so Elara's holographic face
 * can react with natural lip-sync and audio-reactive glows.
 */
class SpeechController(
    private val context: Context,
    private val onFinalTranscript: (String) -> Unit,
    private val onSpeechError: (String) -> Unit
) {
    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _partialText = MutableStateFlow("")
    val partialText: StateFlow<String> = _partialText.asStateFlow()

    private val _audioLevel = MutableStateFlow(0f) // normalized 0..1
    val audioLevel: StateFlow<Float> = _audioLevel.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _speakingPulse = MutableStateFlow(0)
    val speakingPulse: StateFlow<Int> = _speakingPulse.asStateFlow()

    private var onSpeakingDoneCallback: (() -> Unit)? = null

    init {
        initTts()
    }

    private fun initTts() {
        tts = TextToSpeech(context.applicationContext) { status ->
            ttsReady = (status == TextToSpeech.SUCCESS)
            if (ttsReady) {
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                        _audioLevel.value = 0f
                        val cb = onSpeakingDoneCallback
                        onSpeakingDoneCallback = null
                        cb?.invoke()
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                        _audioLevel.value = 0f
                        onSpeakingDoneCallback = null
                    }

                    override fun onRangeStart(
                        utteranceId: String?,
                        start: Int,
                        end: Int,
                        frame: Int
                    ) {
                        _speakingPulse.value = _speakingPulse.value + 1
                    }
                })
            } else {
                Log.w(TAG, "TextToSpeech failed to initialize with status=$status")
            }
        }
    }

    fun startListening(bcp47Language: String) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onSpeechError("Speech recognition isn't available on this device. You can type your message instead.")
            return
        }
        stopSpeaking()
        stopListening()

        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        speechRecognizer = recognizer
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _isListening.value = true
                _partialText.value = ""
            }

            override fun onBeginningOfSpeech() {
                _isListening.value = true
            }

            override fun onRmsChanged(rmsdB: Float) {
                val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                _audioLevel.value = normalized
            }

            override fun onBufferReceived(buffer: ByteArray?) = Unit

            override fun onEndOfSpeech() {
                _isListening.value = false
                _audioLevel.value = 0f
            }

            override fun onError(error: Int) {
                _isListening.value = false
                _audioLevel.value = 0f
                val message = when (error) {
                    SpeechRecognizer.ERROR_AUDIO -> "Audio recording issue. Please check your microphone."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is needed to listen."
                    SpeechRecognizer.ERROR_NO_MATCH -> "I didn't catch that clearly. Tap mic and try again."
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected. Tap the mic when ready."
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                        "Voice recognition needs a network connection."
                    else -> "Voice capture stopped. You can retry or type instead."
                }
                if (error != SpeechRecognizer.ERROR_CLIENT) {
                    onSpeechError(message)
                }
            }

            override fun onResults(results: Bundle?) {
                _isListening.value = false
                _audioLevel.value = 0f
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val best = matches?.firstOrNull()?.trim().orEmpty()
                _partialText.value = ""
                if (best.isNotEmpty()) {
                    onFinalTranscript(best)
                } else {
                    onSpeechError("I didn't catch any words. Try speaking a bit closer to the mic.")
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                _partialText.value = matches?.firstOrNull().orEmpty()
            }

            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, bcp47Language)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        try {
            recognizer.startListening(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start SpeechRecognizer", e)
            _isListening.value = false
            onSpeechError("Unable to start microphone right now.")
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        } catch (_: Exception) {
        } finally {
            speechRecognizer = null
            _isListening.value = false
            _audioLevel.value = 0f
        }
    }

    fun speak(
        text: String,
        languageCode: String? = null,
        accent: VoiceAccent = VoiceAccent.US,
        rate: Float = 1.0f,
        pitch: Float = 0.96f,
        genderPresentation: GenderPresentation = GenderPresentation.ANDROGYNOUS,
        preferMaleVoice: Boolean? = null,
        preferColombianSpanish: Boolean = true,
        onDone: (() -> Unit)? = null
    ) {
        val effectivePresentation = preferMaleVoice?.let(GenderPresentation::fromLegacyIsMale)
            ?: genderPresentation
        if (!ttsReady || text.isBlank()) {
            onDone?.invoke()
            return
        }
        val engine = tts ?: return
        val isSpanishRequest = languageCode != null &&
            (languageCode.contains("Spanish", true) ||
                languageCode.equals("es", ignoreCase = true) ||
                languageCode.startsWith("es-", ignoreCase = true))
        val locale = when {
            languageCode == null || languageCode.equals("en", ignoreCase = true) ||
                languageCode.equals("English", ignoreCase = true) -> accent.locale
            isSpanishRequest -> if (preferColombianSpanish) Locale("es", "CO") else Locale("es", "US")
            languageCode.contains("Portuguese", true) || languageCode == "pt" -> Locale("pt", "BR")
            languageCode.contains("French", true) || languageCode == "fr" -> Locale.FRANCE
            languageCode.contains("German", true) || languageCode == "de" -> Locale.GERMANY
            languageCode.contains("Italian", true) || languageCode == "it" -> Locale.ITALY
            languageCode.contains("Japanese", true) || languageCode == "ja" -> Locale.JAPAN
            languageCode.contains("Korean", true) || languageCode == "ko" -> Locale.KOREA
            languageCode.contains("Mandarin", true) || languageCode.contains("Chinese", true) || languageCode == "zh" -> Locale.SIMPLIFIED_CHINESE
            languageCode.contains("Hindi", true) || languageCode == "hi" -> Locale("hi", "IN")
            languageCode.contains("Arabic", true) || languageCode == "ar" -> Locale("ar", "SA")
            else -> accent.locale
        }

        val activeLocale = if (isSpanishRequest && preferColombianSpanish) {
            val candidates = listOf(
                Locale("es", "CO"),
                Locale("es", "US"),
                Locale("es", "MX"),
                Locale("es", "419"),
                Locale("es", "ES")
            )
            candidates.firstOrNull { candidate ->
                val res = engine.setLanguage(candidate)
                res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
            } ?: run {
                engine.setLanguage(accent.locale)
                accent.locale
            }
        } else {
            val availability = engine.setLanguage(locale)
            if (availability == TextToSpeech.LANG_MISSING_DATA || availability == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.setLanguage(accent.locale)
                accent.locale
            } else {
                locale
            }
        }

        try {
            val languageVoices = engine.voices?.filter {
                it.locale.language.equals(activeLocale.language, ignoreCase = true)
            }.orEmpty()
            val offlinePreferred = languageVoices.filter { !it.isNetworkConnectionRequired }.ifEmpty { languageVoices }
            val regionPriority = if (isSpanishRequest && preferColombianSpanish) {
                listOf("CO", "US", "MX", "AR", "ES")
            } else {
                listOf(activeLocale.country)
            }

            fun pickPresentationMatch(pool: List<android.speech.tts.Voice>): android.speech.tts.Voice? {
                if (pool.isEmpty()) return null
                return pool.maxByOrNull { v ->
                    rankVoiceNameForPresentation(v.name, effectivePresentation)
                }?.takeIf { v ->
                    rankVoiceNameForPresentation(v.name, effectivePresentation) > 0
                }
            }

            var matchedVoice: android.speech.tts.Voice? = null
            for (country in regionPriority) {
                if (country.isBlank()) continue
                val countryPool = offlinePreferred.filter { it.locale.country.equals(country, ignoreCase = true) }
                if (countryPool.isNotEmpty()) {
                    matchedVoice = pickPresentationMatch(countryPool) ?: countryPool.firstOrNull()
                    if (matchedVoice != null) break
                }
            }
            if (matchedVoice == null) {
                matchedVoice = pickPresentationMatch(offlinePreferred)
            }
            if (matchedVoice != null) {
                engine.voice = matchedVoice
            }
        } catch (_: Exception) {
        }
        engine.setSpeechRate(rate.coerceIn(0.65f, 1.35f))
        engine.setPitch(pitch.coerceIn(0.75f, 1.2f))
        onSpeakingDoneCallback = onDone
        _isSpeaking.value = true
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
    }

    fun stopSpeaking() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        _isSpeaking.value = false
        _audioLevel.value = 0f
        onSpeakingDoneCallback = null
    }

    fun release() {
        stopListening()
        stopSpeaking()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
    }
}

internal fun rankVoiceNameForPresentation(
    voiceName: String,
    presentation: GenderPresentation
): Int {
    val n = voiceName.lowercase(Locale.ROOT)
    val looksMale = (n.contains("male") && !n.contains("female")) ||
        Regex("(iom|tpd|sfb|rjs|enb|esd|m\\d)").containsMatchIn(n)
    val looksFemale = n.contains("female") ||
        Regex("(iol|tpc|sfg|ena|esc|f\\d)").containsMatchIn(n)
    val looksNatural = n.contains("neutral") || n.contains("natural") ||
        n.contains("neural") || n.contains("wavenet") || n.contains("local")
    return when (presentation) {
        GenderPresentation.ANDROGYNOUS -> when {
            n.contains("neutral") || n.contains("androgynous") -> 100
            !looksMale && !looksFemale && looksNatural -> 90
            !looksMale && !looksFemale -> 80
            looksNatural -> 50
            else -> 10
        }
        GenderPresentation.MASCULINE -> when {
            looksMale && looksNatural -> 100
            looksMale -> 90
            !looksFemale -> 40
            else -> 0
        }
        GenderPresentation.FEMININE -> when {
            looksFemale && looksNatural -> 100
            looksFemale -> 90
            !looksMale -> 40
            else -> 0
        }
    }
}
