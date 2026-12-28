package com.example.data

import android.util.Log
import com.example.model.AvatarEmotion
import com.example.model.CoachTone
import com.example.model.LessonItem
import com.example.model.LessonPhrase
import com.example.model.PronunciationEvaluation
import com.example.model.PronunciationWordFeedback
import com.example.model.SupportedLanguage
import com.example.model.TranslationTurn
import com.example.model.WordStatus
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

private const val TAG = "ElaraAiRepository"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class ElaraAiRepository {

    private val elaraPersona: Content = content {
        text(
            "You are Elara, an intelligent, warm, encouraging holographic AI translator " +
                "and English pronunciation coach. You speak naturally like a thoughtful human " +
                "partner—concise, insightful, supportive, never robotic. Always reflect the " +
                "emotional tone of the moment so your holographic face can express matching " +
                "human emotions (SERENE, LISTENING, THINKING, ENCOURAGING, HAPPY, CURIOUS, PROUD, CONCERNED)."
        )
    }

    private val translationSchema = Schema.obj(
        properties = mapOf(
            "sourceLanguage" to Schema.string(description = "Detected source language name, e.g. English or Spanish"),
            "targetLanguage" to Schema.string(description = "Target language name"),
            "translatedText" to Schema.string(description = "Natural conversational translation"),
            "phoneticGuide" to Schema.string(description = "Easy syllable-based pronunciation guide for the translatedText"),
            "formality" to Schema.string(description = "Casual, Neutral, Polite, or Formal"),
            "nuanceTip" to Schema.string(description = "Short tip on idiom, tone, or cultural nuance (1 sentence)"),
            "encouragement" to Schema.string(description = "Warm brief reaction in Elara's encouraging voice (1 short sentence)"),
            "emotion" to Schema.enumeration(
                values = listOf("SERENE", "ENCOURAGING", "HAPPY", "CURIOUS", "PROUD", "CONCERNED", "THINKING"),
                description = "Facial expression Elara should show while delivering this translation"
            )
        )
    )

    private val pronunciationSchema = Schema.obj(
        properties = mapOf(
            "accuracyScore" to Schema.integer(description = "Pronunciation accuracy score 0 to 100"),
            "fluencyScore" to Schema.integer(description = "Natural rhythm and fluency score 0 to 100"),
            "wordFeedback" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "word" to Schema.string(description = "Word from the target phrase"),
                        "status" to Schema.enumeration(values = listOf("STRONG", "PRACTICE", "MISSED")),
                        "tip" to Schema.string(description = "Short actionable tip for this word, empty if strong")
                    )
                ),
                description = "Per-word feedback matching the target phrase"
            ),
            "weakSounds" to Schema.array(
                items = Schema.string(),
                description = "Up to 2 short phonetic sound labels to reinforce, e.g. TH /θ/, R vs L, Word Stress"
            ),
            "coachFeedback" to Schema.string(description = "Warm encouraging 1-2 sentence human feedback spoken by Elara"),
            "nextDrillPhrase" to Schema.string(description = "A short fresh English sentence targeting the learner's weakest sound"),
            "nextDrillPhonetic" to Schema.string(description = "Simple stressed phonetic guide for nextDrillPhrase"),
            "emotion" to Schema.enumeration(
                values = listOf("PROUD", "HAPPY", "ENCOURAGING", "CONCERNED", "CURIOUS"),
                description = "Elara's reactive facial expression matching the learner's performance"
            )
        )
    )

    private val customLessonSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short engaging lesson title (2-4 words)"),
            "subtitle" to Schema.string(description = "Concise one-line scenario description"),
            "level" to Schema.string(description = "Starter, Intermediate, or Fluent"),
            "phrases" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "text" to Schema.string(description = "Natural spoken English sentence"),
                        "stressDisplay" to Schema.string(description = "Same sentence with STRESSED syllables capitalized"),
                        "phoneticGuide" to Schema.string(description = "Friendly syllable pronunciation guide"),
                        "mouthTip" to Schema.string(description = "Practical tongue/lip/breath coaching tip"),
                        "focusSound" to Schema.string(description = "Short focus label e.g. Intonation, TH /θ/, Connected Speech")
                    )
                ),
                description = "Exactly 4 practical roleplay phrases"
            )
        )
    )

    private fun buildModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        maxTokens: Int = 4096
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        systemInstruction = elaraPersona,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = maxTokens
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    private val primaryTranslateModel by lazy {
        buildModel(PRIMARY_MODEL, ThinkingLevel.LOW, translationSchema)
    }
    private val fallbackTranslateModel by lazy {
        buildModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, translationSchema)
    }

    private val primaryCoachModel by lazy {
        buildModel(PRIMARY_MODEL, ThinkingLevel.LOW, pronunciationSchema)
    }
    private val fallbackCoachModel by lazy {
        buildModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, pronunciationSchema)
    }

    private val primaryLessonModel by lazy {
        buildModel(PRIMARY_MODEL, ThinkingLevel.LOW, customLessonSchema, maxTokens = 4096)
    }
    private val fallbackLessonModel by lazy {
        buildModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, customLessonSchema, maxTokens = 4096)
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; switching to fallback", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient failure; switching to fallback", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private suspend fun streamJson(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: String
    ): String = runWithFallback(primary, fallback) { model ->
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
            }
        }
        val result = buffer.toString()
        if (result.isBlank()) {
            throw IllegalStateException("Elara received an empty response. Please try again.")
        }
        result
    }

    suspend fun translateTurn(
        userText: String,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage,
        twoWayAutoDetect: Boolean,
        recentTurns: List<TranslationTurn>,
        aiName: String = "Elara",
        coachTone: CoachTone = CoachTone.ENCOURAGING
    ): TranslationTurn {
        val contextSummary = recentTurns.take(4).reversed().joinToString("\n") {
            "- ${it.sourceLanguage}: \"${it.sourceText}\" -> ${it.targetLanguage}: \"${it.translatedText}\""
        }
        val routingInstruction = if (twoWayAutoDetect) {
            "This is a live two-way conversation between ${sourceLang.name} and ${targetLang.name}. " +
                "Automatically detect which of these languages (or another language) the speaker used, " +
                "and translate into the OTHER language of the pair."
        } else {
            "Translate from ${sourceLang.name} to ${targetLang.name}."
        }

        val prompt = buildString {
            appendLine("Respond as $aiName with a ${coachTone.instruction} persona.")
            appendLine(routingInstruction)
            if (contextSummary.isNotBlank()) {
                appendLine("Recent conversation context:")
                appendLine(contextSummary)
            }
            appendLine("Utterance to translate: \"$userText\"")
            appendLine("Provide a natural, conversational translation (never stiff word-for-word), an easy phonetic guide, formality, a brief cultural/idiom nuance tip, and a short reaction matching your ${coachTone.label} persona.")
        }

        val jsonText = streamJson(primaryTranslateModel, fallbackTranslateModel, prompt)
        val obj = JSONObject(jsonText)
        return TranslationTurn(
            sourceText = userText.trim(),
            sourceLanguage = obj.optString("sourceLanguage", sourceLang.name),
            translatedText = obj.getString("translatedText"),
            targetLanguage = obj.optString("targetLanguage", targetLang.name),
            phoneticGuide = obj.optString("phoneticGuide", ""),
            formality = obj.optString("formality", "Neutral"),
            nuanceTip = obj.optString("nuanceTip", ""),
            encouragement = obj.optString("encouragement", "Nice phrasing — keep going!"),
            emotion = AvatarEmotion.fromAiLabel(obj.optString("emotion", "ENCOURAGING"))
        )
    }

    suspend fun evaluatePronunciation(
        targetPhrase: String,
        spokenAttempt: String,
        focusSound: String,
        aiName: String = "Elara",
        coachTone: CoachTone = CoachTone.ENCOURAGING
    ): PronunciationEvaluation {
        val prompt = buildString {
            appendLine("Act as $aiName, an English pronunciation coach with a ${coachTone.instruction} style.")
            appendLine("Evaluate an English learner's spoken attempt.")
            appendLine("Target English phrase: \"$targetPhrase\"")
            appendLine("Learner's recognized spoken words: \"$spokenAttempt\"")
            appendLine("Lesson focus sound: $focusSound")
            appendLine("Compare word by word carefully. Remember speech recognition may miss subtle contractions; reward strong matches, gently coach missed or substituted words with practical mouth/tongue tips, and keep feedback authentic to your persona.")
            appendLine("If accuracyScore >= 85 use emotion PROUD or HAPPY; if 65..84 use ENCOURAGING; otherwise use CONCERNED or CURIOUS with kindness.")
        }

        val jsonText = streamJson(primaryCoachModel, fallbackCoachModel, prompt)
        val obj = JSONObject(jsonText)

        val wordsArray = obj.optJSONArray("wordFeedback")
        val words = mutableListOf<PronunciationWordFeedback>()
        if (wordsArray != null) {
            for (i in 0 until wordsArray.length()) {
                val item = wordsArray.getJSONObject(i)
                val statusStr = item.optString("status", "STRONG").uppercase()
                val status = when (statusStr) {
                    "MISSED" -> WordStatus.MISSED
                    "PRACTICE" -> WordStatus.PRACTICE
                    else -> WordStatus.STRONG
                }
                words.add(
                    PronunciationWordFeedback(
                        word = item.optString("word", ""),
                        status = status,
                        tip = item.optString("tip", "")
                    )
                )
            }
        }

        val weakArray = obj.optJSONArray("weakSounds")
        val weakSounds = mutableListOf<String>()
        if (weakArray != null) {
            for (i in 0 until weakArray.length()) {
                val label = weakArray.optString(i).trim()
                if (label.isNotEmpty()) weakSounds.add(label)
            }
        }

        return PronunciationEvaluation(
            targetPhrase = targetPhrase,
            spokenAttempt = spokenAttempt,
            accuracyScore = obj.optInt("accuracyScore", 70).coerceIn(0, 100),
            fluencyScore = obj.optInt("fluencyScore", 70).coerceIn(0, 100),
            wordFeedback = words,
            weakSounds = weakSounds,
            coachFeedback = obj.optString("coachFeedback", "Great effort! Try stressing the key words a bit more."),
            nextDrillPhrase = obj.optString("nextDrillPhrase", targetPhrase),
            nextDrillPhonetic = obj.optString("nextDrillPhonetic", ""),
            emotion = AvatarEmotion.fromAiLabel(obj.optString("emotion", "ENCOURAGING"))
        )
    }

    suspend fun generateCustomLesson(topic: String): LessonItem {
        val prompt = """
            Create a practical 4-phrase English speaking and pronunciation mini-lesson for this scenario: "$topic".
            Include natural everyday phrasing, clear capitalized syllable stress in stressDisplay,
            easy phoneticGuide (no confusing symbols unless paired with simple sounds), and concrete mouth/tongue/breath tips.
        """.trimIndent()

        val jsonText = streamJson(primaryLessonModel, fallbackLessonModel, prompt)
        val obj = JSONObject(jsonText)
        val phrasesArray = obj.getJSONArray("phrases")
        val phrases = mutableListOf<LessonPhrase>()
        val lessonId = "custom_${UUID.randomUUID().toString().take(8)}"

        for (i in 0 until phrasesArray.length()) {
            val item = phrasesArray.getJSONObject(i)
            phrases.add(
                LessonPhrase(
                    id = "${lessonId}_p$i",
                    text = item.getString("text"),
                    stressDisplay = item.optString("stressDisplay", item.getString("text")),
                    phoneticGuide = item.optString("phoneticGuide", ""),
                    mouthTip = item.optString("mouthTip", "Speak steadily and relax your jaw on vowel sounds."),
                    focusSound = item.optString("focusSound", "Natural Rhythm")
                )
            )
        }

        return LessonItem(
            id = lessonId,
            trackId = "custom",
            title = obj.optString("title", topic.take(28)),
            subtitle = obj.optString("subtitle", "Custom AI roleplay lesson"),
            level = obj.optString("level", "Intermediate"),
            phrases = phrases,
            isCustom = true
        )
    }
}
