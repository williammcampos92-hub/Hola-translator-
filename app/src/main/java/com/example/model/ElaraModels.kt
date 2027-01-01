package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ColombiaBlue
import com.example.ui.theme.ColombiaGold
import com.example.ui.theme.ColombiaRed
import com.example.ui.theme.EmotionCuriousIce
import com.example.ui.theme.EmotionGentleCoral
import com.example.ui.theme.EmotionHappyGold
import com.example.ui.theme.EmotionListeningTeal
import com.example.ui.theme.EmotionProudEmerald
import com.example.ui.theme.EmotionThinkingViolet
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.ViceAqua
import com.example.ui.theme.ViceCoral
import com.example.ui.theme.ViceMagenta
import java.util.Locale

enum class AppTab(val label: String) {
    CONVERSE("Converse"),
    LESSONS("Lessons"),
    PHRASEBOOK("Library")
}

/**
 * Reactive facial expression states driving both the holographic glow palette
 * and the articulated micro-expressions over Elara's face.
 */
enum class AvatarEmotion(
    val displayLabel: String,
    val primaryGlow: Color,
    val secondaryGlow: Color,
    val browLift: Float,      // positive = lifted up, negative = furrowed down
    val browTilt: Float,      // positive = empathetic/inner-up, negative = focused/inner-down
    val eyeOpenness: Float,   // 0.7f squinted smile .. 1.0f normal .. 1.25f wide surprised
    val smileIntensity: Float,// 0f neutral .. 1f radiant warm smile
    val cheekGlow: Float,     // 0f none .. 1f warm luminescent cheeks
    val headTiltDeg: Float,   // gentle human head tilt angle
    val pulseSpeedMs: Int
) {
    SERENE(
        displayLabel = "Serene",
        primaryGlow = HoloCyan,
        secondaryGlow = Color(0xFF2B8CFF),
        browLift = 0.0f,
        browTilt = 0.0f,
        eyeOpenness = 1.0f,
        smileIntensity = 0.25f,
        cheekGlow = 0.15f,
        headTiltDeg = 0f,
        pulseSpeedMs = 3400
    ),
    LISTENING(
        displayLabel = "Listening",
        primaryGlow = EmotionListeningTeal,
        secondaryGlow = HoloCyan,
        browLift = 0.35f,
        browTilt = 0.1f,
        eyeOpenness = 1.12f,
        smileIntensity = 0.35f,
        cheekGlow = 0.2f,
        headTiltDeg = -2.2f,
        pulseSpeedMs = 1500
    ),
    THINKING(
        displayLabel = "Thinking",
        primaryGlow = EmotionThinkingViolet,
        secondaryGlow = Color(0xFF38B6FF),
        browLift = -0.15f,
        browTilt = -0.4f,
        eyeOpenness = 0.86f,
        smileIntensity = 0.05f,
        cheekGlow = 0.08f,
        headTiltDeg = 3.0f,
        pulseSpeedMs = 1900
    ),
    ENCOURAGING(
        displayLabel = "Encouraging",
        primaryGlow = HoloCyan,
        secondaryGlow = EmotionHappyGold,
        browLift = 0.45f,
        browTilt = 0.2f,
        eyeOpenness = 0.94f,
        smileIntensity = 0.85f,
        cheekGlow = 0.65f,
        headTiltDeg = -1.8f,
        pulseSpeedMs = 2400
    ),
    HAPPY(
        displayLabel = "Delighted",
        primaryGlow = Color(0xFF56F0FF),
        secondaryGlow = EmotionHappyGold,
        browLift = 0.55f,
        browTilt = 0.15f,
        eyeOpenness = 0.88f,
        smileIntensity = 1.0f,
        cheekGlow = 0.8f,
        headTiltDeg = 1.8f,
        pulseSpeedMs = 2200
    ),
    CURIOUS(
        displayLabel = "Curious",
        primaryGlow = EmotionCuriousIce,
        secondaryGlow = EmotionThinkingViolet,
        browLift = 0.6f,
        browTilt = 0.45f,
        eyeOpenness = 1.16f,
        smileIntensity = 0.4f,
        cheekGlow = 0.25f,
        headTiltDeg = 4.2f,
        pulseSpeedMs = 2600
    ),
    PROUD(
        displayLabel = "Proud",
        primaryGlow = EmotionProudEmerald,
        secondaryGlow = HoloCyan,
        browLift = 0.4f,
        browTilt = 0.1f,
        eyeOpenness = 0.9f,
        smileIntensity = 0.95f,
        cheekGlow = 0.85f,
        headTiltDeg = -1.2f,
        pulseSpeedMs = 2000
    ),
    CONCERNED(
        displayLabel = "Gentle Tip",
        primaryGlow = EmotionGentleCoral,
        secondaryGlow = HoloCyan,
        browLift = 0.1f,
        browTilt = 0.55f,
        eyeOpenness = 0.96f,
        smileIntensity = 0.2f,
        cheekGlow = 0.25f,
        headTiltDeg = -2.8f,
        pulseSpeedMs = 2900
    );

    fun displayLabel(isSpanish: Boolean): String = if (isSpanish) when (this) {
        SERENE -> "Serena"
        LISTENING -> "Escuchando"
        THINKING -> "Pensando"
        ENCOURAGING -> "Motivadora"
        HAPPY -> "Feliz"
        CURIOUS -> "Curiosa"
        PROUD -> "Orgullosa"
        CONCERNED -> "Consejo Suave"
    } else displayLabel

    companion object {
        fun fromAiLabel(raw: String?): AvatarEmotion {
            return when (raw?.trim()?.uppercase(Locale.ROOT)) {
                "HAPPY", "WARM", "DELIGHTED", "EXCITED", "JOYFUL" -> HAPPY
                "ENCOURAGING", "SUPPORTIVE", "FRIENDLY" -> ENCOURAGING
                "PROUD", "CELEBRATING", "IMPRESSED" -> PROUD
                "CURIOUS", "SURPRISED", "INTERESTED", "INTRIGUED" -> CURIOUS
                "THINKING", "ANALYZING", "REFLECTIVE" -> THINKING
                "CONCERNED", "EMPATHETIC", "GENTLE", "CORRECTING" -> CONCERNED
                "LISTENING", "ATTENTIVE" -> LISTENING
                else -> SERENE
            }
        }
    }
}

data class SupportedLanguage(
    val code: String,
    val bcp47: String,
    val name: String,
    val nativeName: String
)

val SUPPORTED_LANGUAGES = listOf(
    SupportedLanguage("en", "en-US", "English", "English"),
    SupportedLanguage("es", "es-ES", "Spanish", "Español"),
    SupportedLanguage("pt", "pt-BR", "Portuguese", "Português"),
    SupportedLanguage("fr", "fr-FR", "French", "Français"),
    SupportedLanguage("de", "de-DE", "German", "Deutsch"),
    SupportedLanguage("it", "it-IT", "Italian", "Italiano"),
    SupportedLanguage("ja", "ja-JP", "Japanese", "日本語"),
    SupportedLanguage("ko", "ko-KR", "Korean", "한국어"),
    SupportedLanguage("zh", "zh-CN", "Mandarin", "中文"),
    SupportedLanguage("hi", "hi-IN", "Hindi", "हिन्दी"),
    SupportedLanguage("ar", "ar-SA", "Arabic", "العربية")
)

fun findLanguage(code: String): SupportedLanguage =
    SUPPORTED_LANGUAGES.firstOrNull { it.code.equals(code, ignoreCase = true) }
        ?: SUPPORTED_LANGUAGES.first()

enum class VoiceAccent(val label: String, val locale: Locale) {
    US("American (US)", Locale.US),
    UK("British (UK)", Locale.UK),
    AU("Australian (AU)", Locale("en", "AU"));

    fun localizedLabel(isSpanish: Boolean): String = if (isSpanish) when (this) {
        US -> "Estadounidense (US)"
        UK -> "Británico (UK)"
        AU -> "Australiano (AU)"
    } else label
}

enum class SpeechSpeed(val label: String, val rate: Float) {
    SLOW("0.75x", 0.75f),
    NORMAL("1.0x", 1.0f),
    FLUENT("1.15x", 1.15f)
}

data class TranslationTurn(
    val id: Long = 0L,
    val docId: String = "",
    val sourceText: String,
    val sourceLanguage: String,
    val translatedText: String,
    val targetLanguage: String,
    val phoneticGuide: String,
    val formality: String,
    val nuanceTip: String,
    val encouragement: String,
    val emotion: AvatarEmotion,
    val isBookmarked: Boolean = false,
    val isOfflineInstant: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis()
)

enum class WordStatus {
    STRONG, PRACTICE, MISSED
}

data class PronunciationWordFeedback(
    val word: String,
    val status: WordStatus,
    val tip: String
)

enum class MistakeType(private val labelEn: String, private val labelEs: String) {
    NONE("Great Match", "Excelente"),
    PRONUNCIATION("Pronunciation", "Pronunciación"),
    GRAMMAR("Grammar", "Gramática"),
    VOCABULARY("Vocabulary", "Vocabulario"),
    WORD_ORDER("Word Order", "Orden"),
    MIXED("Mixed", "Mixto");

    fun localizedLabel(isSpanish: Boolean): String = if (isSpanish) labelEs else labelEn

    companion object {
        fun fromAiLabel(raw: String?): MistakeType {
            val normalized = raw?.trim()?.uppercase().orEmpty()
            return entries.firstOrNull { it.name == normalized } ?: NONE
        }
    }
}

fun computeScoreDelta(previousScore: Int?, currentScore: Int): Int? =
    previousScore?.let { currentScore - it }

data class PronunciationEvaluation(
    val targetPhrase: String,
    val spokenAttempt: String,
    val accuracyScore: Int,
    val fluencyScore: Int,
    val wordFeedback: List<PronunciationWordFeedback>,
    val weakSounds: List<String>,
    val coachFeedback: String,
    val nextDrillPhrase: String,
    val nextDrillPhonetic: String,
    val emotion: AvatarEmotion,
    val mistakeType: MistakeType = MistakeType.NONE,
    val originalText: String = spokenAttempt,
    val correctedText: String = "",
    val explanation: String = "",
    val demonstrationText: String = targetPhrase,
    val retryPrompt: String = ""
)

data class LessonPhrase(
    val id: String,
    val text: String,
    val stressDisplay: String,
    val phoneticGuide: String,
    val mouthTip: String,
    val focusSound: String
)

data class LessonItem(
    val id: String,
    val trackId: String,
    val title: String,
    val subtitle: String,
    val level: String,
    val phrases: List<LessonPhrase>,
    val isCustom: Boolean = false,
    val targetLanguageCode: String = "en"
)

data class LessonTrack(
    val id: String,
    val title: String,
    val description: String,
    val iconKey: String,
    val accentHex: Long,
    val lessons: List<LessonItem>
)

data class WeakSoundSummary(
    val soundLabel: String,
    val hitCount: Int,
    val lastTip: String,
    val exampleWord: String
)

enum class CoachTone(val label: String, val instruction: String) {
    ENCOURAGING("Encouraging", "warm, supportive, and gently encouraging"),
    DIRECT("Direct & Fast", "concise, crisp, and efficiency-focused with minimal small talk"),
    PLAYFUL("Playful", "witty, upbeat, light-hearted, and motivating"),
    FORMAL("Formal Tutor", "polished, academic, articulate, and precise");

    fun localizedLabel(isSpanish: Boolean): String = if (isSpanish) when (this) {
        ENCOURAGING -> "Motivadora"
        DIRECT -> "Directa"
        PLAYFUL -> "Divertida"
        FORMAL -> "Formal"
    } else label
}

enum class HoloThemePreset(
    val label: String,
    val primaryColor: Color,
    val secondaryColor: Color = primaryColor,
    val accentGlowColor: Color = primaryColor
) {
    CYAN("Cyan", HoloCyan, Color(0xFF2B8CFF), EmotionListeningTeal),
    AURORA("Aurora", EmotionProudEmerald, Color(0xFF00D4B4), HoloCyan),
    VIOLET("Violet", EmotionThinkingViolet, Color(0xFF5D7CFF), Color(0xFFC38FFF)),
    GOLD("Solar", EmotionHappyGold, EmotionGentleCoral, Color(0xFFFFF0A8)),
    VICE_SUNSET("Vice Sunset", ViceMagenta, ViceCoral, ViceAqua),
    COLOMBIA_TRICOLOR("Colombia", ColombiaGold, ColombiaBlue, ColombiaRed);

    fun localizedLabel(isSpanish: Boolean): String = if (isSpanish) when (this) {
        CYAN -> "Cian"
        AURORA -> "Aurora"
        VIOLET -> "Violeta"
        GOLD -> "Solar"
        VICE_SUNSET -> "Vice"
        COLOMBIA_TRICOLOR -> "Colombia"
    } else label
}

enum class AppLanguage(val code: String, val label: String) {
    EN("en", "English"),
    ES("es", "Español")
}

data class UserSettings(
    val sourceLangCode: String = "es",
    val targetLangCode: String = "en",
    val voiceAccent: VoiceAccent = VoiceAccent.US,
    val speechSpeed: SpeechSpeed = SpeechSpeed.NORMAL,
    val autoSpeak: Boolean = true,
    val twoWayAutoDetect: Boolean = true,
    val glowIntensity: Float = 0.85f,
    val customAiName: String = "Elara",
    val coachTone: CoachTone = CoachTone.ENCOURAGING,
    val holoTheme: HoloThemePreset = HoloThemePreset.CYAN,
    val hybridMode: Boolean = true,
    val appLanguage: AppLanguage = AppLanguage.ES,
    val teacherAvatar: TeacherAvatar = TeacherAvatar.ELARA,
    val avatarStyle: AvatarStyle = AvatarStyle.REALISTIC
)
