package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.example.model.AppLanguage
import com.example.model.AvatarEmotion
import com.example.model.CoachTone
import com.example.model.LessonItem
import com.example.model.LessonPhrase
import com.example.model.MistakeType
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
private const val FAST_MODEL = "gemini-3.5-flash-lite"
private const val DEEP_MODEL = "gemini-4-hydrogen"
private const val FAST_PRIMARY_TIMEOUT_MS = 9_000L
private const val FAST_FALLBACK_TIMEOUT_MS = 20_000L
private const val LESSON_PRIMARY_TIMEOUT_MS = 20_000L
private const val LESSON_FALLBACK_TIMEOUT_MS = 30_000L

private val PARTIAL_TRANSLATION_REGEX = Regex(""""translatedText"\s*:\s*"((?:[^"\\]|\\.)*)""")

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
            "You are Elara, a fast, warm holographic AI translator and English coach. " +
                "Keep replies concise, natural, and encouraging."
        )
    }

    // Put translatedText FIRST so streaming UI renders it instantaneously before tips arrive.
    private val translationSchema = Schema.obj(
        properties = mapOf(
            "translatedText" to Schema.string(description = "Natural conversational translation"),
            "sourceLanguage" to Schema.string(description = "Detected source language name"),
            "targetLanguage" to Schema.string(description = "Target language name"),
            "phoneticGuide" to Schema.string(description = "Short syllable pronunciation guide"),
            "formality" to Schema.string(description = "Casual, Neutral, Polite, or Formal"),
            "nuanceTip" to Schema.string(description = "One short sentence (under 12 words)"),
            "encouragement" to Schema.string(description = "Brief friendly reaction (under 10 words)"),
            "emotion" to Schema.enumeration(
                values = listOf("SERENE", "ENCOURAGING", "HAPPY", "CURIOUS", "PROUD", "CONCERNED", "THINKING"),
                description = "Facial expression matching the tone"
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
                        "tip" to Schema.string(description = "Short tip, empty if strong")
                    )
                ),
                description = "Per-word feedback matching the target phrase"
            ),
            "weakSounds" to Schema.array(
                items = Schema.string(),
                description = "Up to 2 short sound labels, e.g. TH /θ/, R vs L"
            ),
            "coachFeedback" to Schema.string(description = "Short encouraging 1 sentence spoken feedback"),
            "nextDrillPhrase" to Schema.string(description = "Short follow-up sentence targeting weakest sound"),
            "nextDrillPhonetic" to Schema.string(description = "Simple stressed phonetic guide"),
            "mistakeType" to Schema.enumeration(
                values = listOf("NONE", "PRONUNCIATION", "GRAMMAR", "VOCABULARY", "WORD_ORDER", "MIXED"),
                description = "Primary category of mistake, or NONE if accurate"
            ),
            "originalText" to Schema.string(description = "What the learner actually said or typed"),
            "correctedText" to Schema.string(description = "Natural corrected phrasing in the target language, or empty if no correction needed"),
            "explanation" to Schema.string(description = "One short, encouraging explanation in the learner's native language"),
            "demonstrationText" to Schema.string(description = "Exact phrase to play back as a clear TTS demonstration"),
            "retryPrompt" to Schema.string(description = "Focused 1-line tip for the learner's next retry attempt"),
            "emotion" to Schema.enumeration(
                values = listOf("PROUD", "HAPPY", "ENCOURAGING", "CONCERNED", "CURIOUS"),
                description = "Elara's reactive facial expression"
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
                        "focusSound" to Schema.string(description = "Short focus label e.g. Intonation, TH /θ/")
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

    // Ultra-fast Flash-Lite primary for live conversation translation (near-instant TTFT)
    private val primaryTranslateModel by lazy {
        buildModel(FAST_MODEL, ThinkingLevel.MINIMAL, translationSchema, maxTokens = 768)
    }
    private val fallbackTranslateModel by lazy {
        buildModel(DEEP_MODEL, ThinkingLevel.LOW, translationSchema, maxTokens = 1024)
    }

    // Ultra-fast Flash-Lite primary for snappy pronunciation coaching feedback
    private val primaryCoachModel by lazy {
        buildModel(FAST_MODEL, ThinkingLevel.MINIMAL, pronunciationSchema, maxTokens = 1536)
    }
    private val fallbackCoachModel by lazy {
        buildModel(DEEP_MODEL, ThinkingLevel.LOW, pronunciationSchema, maxTokens = 2048)
    }

    // Deep model primary for rich multi-phrase custom roleplay lesson generation
    private val primaryLessonModel by lazy {
        buildModel(DEEP_MODEL, ThinkingLevel.LOW, customLessonSchema, maxTokens = 4096)
    }
    private val fallbackLessonModel by lazy {
        buildModel(FAST_MODEL, ThinkingLevel.MINIMAL, customLessonSchema, maxTokens = 4096)
    }

    // Multimodal models for photo/menu/sign and PDF/document translation
    private val primaryMultimodalModel by lazy {
        buildModel(DEEP_MODEL, ThinkingLevel.LOW, translationSchema, maxTokens = 4096)
    }
    private val fallbackMultimodalModel by lazy {
        buildModel(FAST_MODEL, ThinkingLevel.MINIMAL, translationSchema, maxTokens = 4096)
    }

    // Zero-JSON plain text model for ultra-fast live translation while speaking
    private val livePreviewModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FAST_MODEL,
            generationConfig = generationConfig {
                maxOutputTokens = 160
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    suspend fun translateLivePreview(
        partialText: String,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage,
        twoWayAutoDetect: Boolean,
        onStreamUpdate: (String) -> Unit
    ) {
        val dir = if (twoWayAutoDetect) {
            "between ${sourceLang.name} and ${targetLang.name} (output ONLY the translation in the other language)"
        } else {
            "from ${sourceLang.name} to ${targetLang.name} (output ONLY the translation)"
        }
        val prompt = "Translate $dir. No quotes or notes:\n$partialText"
        val buffer = StringBuilder()
        withTimeout(6_000L) {
            livePreviewModel.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onStreamUpdate(buffer.toString().trim())
                }
            }
        }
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
        primaryTimeoutMs: Long = FAST_PRIMARY_TIMEOUT_MS,
        fallbackTimeoutMs: Long = FAST_FALLBACK_TIMEOUT_MS,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(primaryTimeoutMs) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${primaryTimeoutMs}ms; switching to fallback", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient failure; switching to fallback", e)
        }
        return withTimeout(fallbackTimeoutMs) { block(fallback) }
    }

    private suspend fun streamJson(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: String,
        primaryTimeoutMs: Long = FAST_PRIMARY_TIMEOUT_MS,
        fallbackTimeoutMs: Long = FAST_FALLBACK_TIMEOUT_MS,
        onChunkBuffer: ((String) -> Unit)? = null
    ): String = runWithFallback(
        primary = primary,
        fallback = fallback,
        primaryTimeoutMs = primaryTimeoutMs,
        fallbackTimeoutMs = fallbackTimeoutMs
    ) { model ->
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                onChunkBuffer?.invoke(buffer.toString())
            }
        }
        val result = buffer.toString()
        if (result.isBlank()) {
            throw IllegalStateException("Elara received an empty response. Please try again.")
        }
        result
    }

    private fun extractPartialTranslation(jsonBuffer: String): String? {
        val match = PARTIAL_TRANSLATION_REGEX.find(jsonBuffer) ?: return null
        val raw = match.groupValues.getOrNull(1) ?: return null
        return raw
            .replace("\\\"", "\"")
            .replace("\\n", " ")
            .replace("\\\\", "\\")
            .takeIf { it.isNotBlank() }
    }

    suspend fun translateTurn(
        userText: String,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage,
        twoWayAutoDetect: Boolean,
        recentTurns: List<TranslationTurn>,
        aiName: String = "Elara",
        coachTone: CoachTone = CoachTone.ENCOURAGING,
        appLanguage: AppLanguage = AppLanguage.ES,
        onPartialTranslation: ((String) -> Unit)? = null
    ): TranslationTurn {
        val contextSummary = recentTurns.take(2).reversed().joinToString("; ") {
            "${it.sourceLanguage}:\"${it.sourceText}\"->${it.targetLanguage}:\"${it.translatedText}\""
        }
        val routingInstruction = if (twoWayAutoDetect) {
            "Two-way ${sourceLang.name}<->${targetLang.name}: detect spoken language and translate to the OTHER."
        } else {
            "Translate ${sourceLang.name}->${targetLang.name}."
        }
        val coachingLangInstruction = if (appLanguage == AppLanguage.ES) {
            "Write nuanceTip and encouragement in warm, melodic, articulate Colombian Spanish (es-CO) inspired by Colombia's celebrated literary and cultural poise (polite warmth like '¡Con mucho gusto!' or '¡Qué maravilla!' when natural, keeping translatedText in the target language)."
        } else {
            "Write nuanceTip and encouragement in warm, natural English."
        }

        val prompt = buildString {
            appendLine("Name:$aiName. Tone:${coachTone.label}.")
            appendLine(routingInstruction)
            appendLine(coachingLangInstruction)
            appendLine("If EN<->ES, briefly note any helpful cognate or false friend trap in nuanceTip when present.")
            if (contextSummary.isNotBlank()) {
                appendLine("Context: $contextSummary")
            }
            append("Text: \"$userText\"")
        }

        val jsonText = streamJson(
            primary = primaryTranslateModel,
            fallback = fallbackTranslateModel,
            prompt = prompt,
            primaryTimeoutMs = FAST_PRIMARY_TIMEOUT_MS,
            fallbackTimeoutMs = FAST_FALLBACK_TIMEOUT_MS,
            onChunkBuffer = onPartialTranslation?.let { callback ->
                { buffer ->
                    extractPartialTranslation(buffer)?.let(callback)
                }
            }
        )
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

    suspend fun translateImage(
        bitmap: Bitmap,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage,
        aiName: String = "Elara",
        coachTone: CoachTone = CoachTone.ENCOURAGING
    ): TranslationTurn {
        val promptContent = content {
            image(bitmap)
            text(
                "Name:$aiName. Tone:${coachTone.label}. " +
                    "Read all visible text in this image (menu, sign, document, or note) and translate it accurately " +
                    "into ${targetLang.name} (if it is already in ${targetLang.name}, translate it into ${sourceLang.name}). " +
                    "Put the complete clear translation in translatedText, keep formatting readable with line breaks, " +
                    "and summarize what you saw briefly in nuanceTip."
            )
        }
        val jsonText = runWithFallback(
            primary = primaryMultimodalModel,
            fallback = fallbackMultimodalModel,
            primaryTimeoutMs = LESSON_PRIMARY_TIMEOUT_MS,
            fallbackTimeoutMs = LESSON_FALLBACK_TIMEOUT_MS
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) buffer.append(delta)
            }
            val result = buffer.toString()
            if (result.isBlank()) throw IllegalStateException("No readable text found in that image.")
            result
        }
        val obj = JSONObject(jsonText)
        return TranslationTurn(
            sourceText = "Photo translation",
            sourceLanguage = obj.optString("sourceLanguage", "Detected"),
            translatedText = obj.getString("translatedText"),
            targetLanguage = obj.optString("targetLanguage", targetLang.name),
            phoneticGuide = obj.optString("phoneticGuide", ""),
            formality = "Document",
            nuanceTip = obj.optString("nuanceTip", ""),
            encouragement = obj.optString("encouragement", "All translated and ready for you!"),
            emotion = AvatarEmotion.fromAiLabel(obj.optString("emotion", "HAPPY"))
        )
    }

    suspend fun translateDocumentBytes(
        fileName: String,
        mimeType: String,
        bytes: ByteArray,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage,
        aiName: String = "Elara",
        coachTone: CoachTone = CoachTone.ENCOURAGING
    ): TranslationTurn {
        val promptContent = if (mimeType.startsWith("text/")) {
            val docText = bytes.toString(Charsets.UTF_8).take(12_000)
            content {
                text(
                    "Name:$aiName. Tone:${coachTone.label}. " +
                        "Translate this document ($fileName) clearly into ${targetLang.name} " +
                        "(or into ${sourceLang.name} if already in ${targetLang.name}).\n\n$docText"
                )
            }
        } else {
            content {
                inlineData(bytes, mimeType)
                text(
                    "Name:$aiName. Tone:${coachTone.label}. " +
                        "Read and translate the text from this document ($fileName) clearly into ${targetLang.name} " +
                        "(or into ${sourceLang.name} if already in ${targetLang.name}). Keep structure clean and readable."
                )
            }
        }
        val jsonText = runWithFallback(
            primary = primaryMultimodalModel,
            fallback = fallbackMultimodalModel,
            primaryTimeoutMs = LESSON_PRIMARY_TIMEOUT_MS,
            fallbackTimeoutMs = LESSON_FALLBACK_TIMEOUT_MS
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) buffer.append(delta)
            }
            val result = buffer.toString()
            if (result.isBlank()) throw IllegalStateException("Couldn't extract text from $fileName.")
            result
        }
        val obj = JSONObject(jsonText)
        return TranslationTurn(
            sourceText = "Document: $fileName",
            sourceLanguage = obj.optString("sourceLanguage", "Detected"),
            translatedText = obj.getString("translatedText"),
            targetLanguage = obj.optString("targetLanguage", targetLang.name),
            phoneticGuide = obj.optString("phoneticGuide", ""),
            formality = "Document",
            nuanceTip = obj.optString("nuanceTip", ""),
            encouragement = obj.optString("encouragement", "Document translated clearly!"),
            emotion = AvatarEmotion.fromAiLabel(obj.optString("emotion", "PROUD"))
        )
    }

    suspend fun evaluatePronunciation(
        targetPhrase: String,
        spokenAttempt: String,
        focusSound: String,
        aiName: String = "Elara",
        coachTone: CoachTone = CoachTone.ENCOURAGING,
        appLanguage: AppLanguage = AppLanguage.ES
    ): PronunciationEvaluation {
        val isSpanishClass = appLanguage == AppLanguage.ES
        val feedbackLangNote = if (isSpanishClass) {
            "Act as $aiName, an inspiring Colombian Spanish educator modeled on Colombia's rich literary and journalistic tradition (warm, clear, melodic Andean Colombian Spanish es-CO, subtle natural expressions like '¡Qué buen trabajo!' or '¡Con mucho gusto!', never exaggerated slang). Write coachFeedback and wordFeedback tips in clear, warm Colombian Spanish."
        } else {
            "Act as $aiName, an English pronunciation coach with a ${coachTone.instruction} style. Write coachFeedback and wordFeedback tips in warm, clear English."
        }
        val prompt = buildString {
            appendLine(feedbackLangNote)
            appendLine("Coaching tone: ${coachTone.instruction}.")
            if (isSpanishClass) {
                appendLine("Evaluate a Spanish learner's spoken attempt with attention to clear neutral Colombian Spanish pronunciation (crisp vowels, soft 'd' between vowels, clean 'r/rr', natural seseo, warm melodic cadence).")
                appendLine("Target Spanish phrase: \"$targetPhrase\"")
            } else {
                appendLine("Evaluate an English learner's spoken attempt.")
                appendLine("Target English phrase: \"$targetPhrase\"")
            }
            appendLine("Learner's recognized spoken words: \"$spokenAttempt\"")
            appendLine("Lesson focus sound: $focusSound")
            appendLine("Protect fluency: praise overall flow and courage FIRST before giving 1-2 gentle fixes, and invite self-correction when helpful.")
            if (!isSpanishClass) {
                appendLine("Compare word by word carefully. Watch for Spanish-to-English patterns (ship/sheep, book/boot, extra 'e' before s-clusters, -ed endings, false friends). Remember speech recognition may miss subtle contractions; reward strong matches with practical mouth/tongue tips.")
            } else {
                appendLine("Compare word by word carefully. Give practical mouth, tongue, and rhythm tips tailored to articulate Colombian Spanish.")
            }
            appendLine("Classify mistakeType as NONE, PRONUNCIATION, GRAMMAR, VOCABULARY, WORD_ORDER, or MIXED.")
            appendLine("Set originalText to the learner's attempt, correctedText to the natural target-language phrase (empty if none needed), explanation to 1 short encouraging sentence in the learner's native language, demonstrationText to the best phrase for TTS playback, and retryPrompt to a concrete tip for retrying.")
            appendLine("If accuracyScore >= 85 use emotion PROUD or HAPPY; if 65..84 use ENCOURAGING; otherwise use CONCERNED or CURIOUS with kindness.")
        }

        val jsonText = streamJson(primaryCoachModel, fallbackCoachModel, prompt)
        return parsePronunciationEvaluation(
            jsonText = jsonText,
            targetPhrase = targetPhrase,
            spokenAttempt = spokenAttempt
        )
    }

    suspend fun generateCustomLesson(
        topic: String,
        appLanguage: AppLanguage = AppLanguage.ES,
        levelTier: LessonLevelTier = LessonLevelTier.INTERMEDIATE
    ): LessonItem {
        val explanationLang = if (appLanguage == AppLanguage.ES) {
            "Write title, subtitle, and mouthTip in clear Spanish, while keeping phrase 'text', 'stressDisplay', and 'phoneticGuide' in English."
        } else {
            "Write title, subtitle, and mouthTip in clear English."
        }
        val levelGuidance = when (levelTier) {
            LessonLevelTier.BEGINNER -> """
                Target audience: Beginner (A1–A2) Spanish-first learner building core confidence.
                Use short, clear everyday sentences. Leverage Spanish cognates, flag false friends, and explain simple vowel/cluster contrasts (ship/sheep, book/boot, s-clusters, -ed endings) inside mouthTip.
                Set "level" to "Beginner".
            """.trimIndent()
            LessonLevelTier.INTERMEDIATE -> """
                Target audience: Intermediate / Mid-level (B1–B2) speaker moving beyond textbook English.
                Focus on phrasal verbs, natural contractions/reductions (gonna, could've, kind of), polite opinions, TH / R vs L precision, and smooth connected speech rhythm.
                Set "level" to "Mid".
            """.trimIndent()
            LessonLevelTier.ADVANCED -> """
                Target audience: C1–C2 near-native bilingual speaker (fluent in English since childhood, aiming for executive polish, rhetorical precision, subtle irony/subtext, and vocal authority).
                Do NOT include basic beginner phrases, simple vowel charts, or elementary false friends. Focus on diplomatic framing, elevated collocations, contrastive stress, strategic pausing, eliminating uptalk, and register shifting.
                Set "level" to "C1–C2".
            """.trimIndent()
        }
        val prompt = """
            Create a practical 4-phrase English speaking and pronunciation mini-lesson for this scenario: "$topic".
            $explanationLang
            $levelGuidance
        """.trimIndent()

        val jsonText = streamJson(
            primary = primaryLessonModel,
            fallback = fallbackLessonModel,
            prompt = prompt,
            primaryTimeoutMs = LESSON_PRIMARY_TIMEOUT_MS,
            fallbackTimeoutMs = LESSON_FALLBACK_TIMEOUT_MS
        )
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
                    mouthTip = item.optString("mouthTip", "Speak steadily and land key words cleanly."),
                    focusSound = item.optString(
                        "focusSound",
                        when (levelTier) {
                            LessonLevelTier.BEGINNER -> "Clear Vowels"
                            LessonLevelTier.INTERMEDIATE -> "Connected Speech"
                            LessonLevelTier.ADVANCED -> "Rhetoric & Prosody"
                        }
                    )
                )
            )
        }

        return LessonItem(
            id = lessonId,
            trackId = "custom",
            title = obj.optString("title", topic.take(28)),
            subtitle = obj.optString(
                "subtitle",
                when (levelTier) {
                    LessonLevelTier.BEGINNER -> "Beginner AI guided lesson"
                    LessonLevelTier.INTERMEDIATE -> "Mid-level AI roleplay lesson"
                    LessonLevelTier.ADVANCED -> "Advanced C1–C2 AI coaching"
                }
            ),
            level = obj.optString(
                "level",
                when (levelTier) {
                    LessonLevelTier.BEGINNER -> "Beginner"
                    LessonLevelTier.INTERMEDIATE -> "Mid"
                    LessonLevelTier.ADVANCED -> "C1–C2"
                }
            ),
            phrases = phrases,
            isCustom = true
        )
    }
}


internal fun parsePronunciationEvaluation(
    jsonText: String,
    targetPhrase: String,
    spokenAttempt: String
): PronunciationEvaluation {
    val obj = JSONObject(jsonText)

    val wordsArray = obj.optJSONArray("wordFeedback")
    val words = mutableListOf<PronunciationWordFeedback>()
    if (wordsArray != null) {
        for (i in 0 until wordsArray.length()) {
            val item = wordsArray.optJSONObject(i) ?: continue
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

    val rawOriginal = obj.optString("originalText", "").trim()
    val rawDemo = obj.optString("demonstrationText", "").trim()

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
        emotion = AvatarEmotion.fromAiLabel(obj.optString("emotion", "ENCOURAGING")),
        mistakeType = MistakeType.fromAiLabel(obj.optString("mistakeType", "NONE")),
        originalText = rawOriginal.ifEmpty { spokenAttempt },
        correctedText = obj.optString("correctedText", "").trim(),
        explanation = obj.optString("explanation", "").trim(),
        demonstrationText = rawDemo.ifEmpty { targetPhrase },
        retryPrompt = obj.optString("retryPrompt", "").trim()
    )
}
