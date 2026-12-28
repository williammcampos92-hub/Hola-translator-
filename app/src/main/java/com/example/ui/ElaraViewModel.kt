package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ElaraAiRepository
import com.example.data.ElaraDatabase
import com.example.data.LessonCatalog
import com.example.data.LessonProgressEntity
import com.example.data.TranslationEntity
import com.example.data.UserPreferences
import com.example.data.WeakSoundEntity
import com.example.model.AppTab
import com.example.model.AvatarEmotion
import com.example.model.CoachTone
import com.example.model.HoloThemePreset
import com.example.model.LessonItem
import com.example.model.LessonPhrase
import com.example.model.PronunciationEvaluation
import com.example.model.SpeechSpeed
import com.example.model.TranslationTurn
import com.example.model.UserSettings
import com.example.model.VoiceAccent
import com.example.model.WeakSoundSummary
import com.example.model.findLanguage
import com.example.speech.SpeechController
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "ElaraViewModel"

sealed interface AiTaskState {
    data object Idle : AiTaskState
    data object Thinking : AiTaskState
    data class Error(val message: String) : AiTaskState
}

data class CoachingSessionState(
    val lesson: LessonItem,
    val phraseIndex: Int = 0,
    val customDrillPhrase: LessonPhrase? = null,
    val latestEvaluation: PronunciationEvaluation? = null,
    val isEvaluating: Boolean = false
) {
    val activePhrase: LessonPhrase
        get() = customDrillPhrase ?: lesson.phrases.getOrElse(phraseIndex) { lesson.phrases.first() }
}

data class ProgressSummary(
    val lessonsCompleted: Int = 0,
    val totalLessons: Int = LessonCatalog.allLessons.size,
    val averageAccuracy: Int = 0,
    val totalAttempts: Int = 0,
    val savedCount: Int = 0,
    val weakSounds: List<WeakSoundSummary> = emptyList()
)

class ElaraViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = ElaraDatabase.getInstance(application).elaraDao()
    private val preferences = UserPreferences(application)
    private val aiRepository = ElaraAiRepository()

    val settings: StateFlow<UserSettings> = preferences.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSettings()
    )

    val historyTurns: StateFlow<List<TranslationTurn>> = dao.observeHistory()
        .map { rows -> rows.map { it.toDomain() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val bookmarkedTurns: StateFlow<List<TranslationTurn>> = dao.observeBookmarks()
        .map { rows -> rows.map { it.toDomain() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val lessonProgressMap: StateFlow<Map<String, LessonProgressEntity>> = dao.observeLessonProgress()
        .map { list -> list.associateBy { it.lessonId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val progressSummary: StateFlow<ProgressSummary> = combine(
        dao.observeLessonProgress(),
        dao.observeBookmarks(),
        dao.observeWeakSounds()
    ) { lessons, bookmarks, weak ->
        val completed = lessons.count { it.completed }
        val totalAttempts = lessons.sumOf { it.attemptsCount }
        val avgAcc = if (lessons.isNotEmpty()) {
            lessons.map { it.bestAccuracy }.average().toInt()
        } else {
            0
        }
        ProgressSummary(
            lessonsCompleted = completed,
            totalLessons = LessonCatalog.allLessons.size,
            averageAccuracy = avgAcc,
            totalAttempts = totalAttempts,
            savedCount = bookmarks.size,
            weakSounds = weak.map {
                WeakSoundSummary(
                    soundLabel = it.soundLabel,
                    hitCount = it.hitCount,
                    lastTip = it.lastTip,
                    exampleWord = it.exampleWord
                )
            }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProgressSummary())

    private val _activeTab = MutableStateFlow(AppTab.CONVERSE)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _activeEmotion = MutableStateFlow(AvatarEmotion.SERENE)
    val activeEmotion: StateFlow<AvatarEmotion> = _activeEmotion.asStateFlow()

    private val _aiState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val aiState: StateFlow<AiTaskState> = _aiState.asStateFlow()

    private val _conversationTurns = MutableStateFlow<List<TranslationTurn>>(emptyList())
    val conversationTurns: StateFlow<List<TranslationTurn>> = _conversationTurns.asStateFlow()

    private val _customLessons = MutableStateFlow<List<LessonItem>>(emptyList())
    val customLessons: StateFlow<List<LessonItem>> = _customLessons.asStateFlow()

    private val _coachingSession = MutableStateFlow<CoachingSessionState?>(null)
    val coachingSession: StateFlow<CoachingSessionState?> = _coachingSession.asStateFlow()

    private val _showSettings = MutableStateFlow(false)
    val showSettings: StateFlow<Boolean> = _showSettings.asStateFlow()

    private val _isGeneratingLesson = MutableStateFlow(false)
    val isGeneratingLesson: StateFlow<Boolean> = _isGeneratingLesson.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private var activeVoicePurpose: VoicePurpose = VoicePurpose.TRANSLATE

    private enum class VoicePurpose { TRANSLATE, COACH_ATTEMPT }

    val speechController = SpeechController(
        context = application,
        onFinalTranscript = { transcript ->
            if (activeVoicePurpose == VoicePurpose.COACH_ATTEMPT && _coachingSession.value != null) {
                evaluateSpokenAttempt(transcript)
            } else {
                translateText(transcript)
            }
        },
        onSpeechError = { err ->
            _statusBanner.value = err
            if (_aiState.value !is AiTaskState.Thinking) {
                _activeEmotion.value = AvatarEmotion.CURIOUS
            }
        }
    )

    val isListening: StateFlow<Boolean> = speechController.isListening
    val partialSpeechText: StateFlow<String> = speechController.partialText
    val audioLevel: StateFlow<Float> = speechController.audioLevel
    val isSpeaking: StateFlow<Boolean> = speechController.isSpeaking
    val speakingPulse: StateFlow<Int> = speechController.speakingPulse

    private val encouragingGreetings = listOf(
        AvatarEmotion.HAPPY,
        AvatarEmotion.ENCOURAGING,
        AvatarEmotion.CURIOUS,
        AvatarEmotion.PROUD
    )
    private var tapGreetIndex = 0

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
        _statusBanner.value = null
    }

    fun setSettingsVisible(visible: Boolean) {
        _showSettings.value = visible
    }

    fun dismissBanner() {
        _statusBanner.value = null
        if (_aiState.value is AiTaskState.Error) {
            _aiState.value = AiTaskState.Idle
        }
    }

    fun previewEmotion(emotion: AvatarEmotion) {
        _activeEmotion.value = emotion
    }

    fun onAvatarTapped() {
        val next = encouragingGreetings[tapGreetIndex % encouragingGreetings.size]
        tapGreetIndex += 1
        _activeEmotion.value = next
    }

    fun swapLanguages() {
        viewModelScope.launch {
            val current = settings.value
            preferences.updateLanguages(current.targetLangCode, current.sourceLangCode)
        }
    }

    fun setSourceLanguage(code: String) {
        viewModelScope.launch {
            val current = settings.value
            if (code == current.targetLangCode) {
                preferences.updateLanguages(code, current.sourceLangCode)
            } else {
                preferences.updateLanguages(code, current.targetLangCode)
            }
        }
    }

    fun setTargetLanguage(code: String) {
        viewModelScope.launch {
            val current = settings.value
            if (code == current.sourceLangCode) {
                preferences.updateLanguages(current.targetLangCode, code)
            } else {
                preferences.updateLanguages(current.sourceLangCode, code)
            }
        }
    }

    fun setVoiceAccent(accent: VoiceAccent) {
        viewModelScope.launch { preferences.updateAccent(accent) }
    }

    fun setSpeechSpeed(speed: SpeechSpeed) {
        viewModelScope.launch { preferences.updateSpeed(speed) }
    }

    fun toggleAutoSpeak() {
        viewModelScope.launch { preferences.updateAutoSpeak(!settings.value.autoSpeak) }
    }

    fun toggleTwoWayAutoDetect() {
        viewModelScope.launch { preferences.updateTwoWayAutoDetect(!settings.value.twoWayAutoDetect) }
    }

    fun setGlowIntensity(value: Float) {
        viewModelScope.launch { preferences.updateGlowIntensity(value) }
    }

    fun setCustomAiName(name: String) {
        viewModelScope.launch { preferences.updateCustomAiName(name) }
    }

    fun setCoachTone(tone: CoachTone) {
        viewModelScope.launch { preferences.updateCoachTone(tone) }
    }

    fun setHoloTheme(theme: HoloThemePreset) {
        viewModelScope.launch { preferences.updateHoloTheme(theme) }
    }

    fun startTranslateListening() {
        activeVoicePurpose = VoicePurpose.TRANSLATE
        _statusBanner.value = null
        _activeEmotion.value = AvatarEmotion.LISTENING
        val current = settings.value
        val bcp47 = findLanguage(current.sourceLangCode).bcp47
        speechController.startListening(bcp47)
    }

    fun startCoachingListening() {
        activeVoicePurpose = VoicePurpose.COACH_ATTEMPT
        _statusBanner.value = null
        _activeEmotion.value = AvatarEmotion.LISTENING
        speechController.startListening(settings.value.voiceAccent.locale.toLanguageTag())
    }

    fun stopListening() {
        speechController.stopListening()
        if (_aiState.value !is AiTaskState.Thinking) {
            _activeEmotion.value = AvatarEmotion.SERENE
        }
    }

    fun speakText(text: String, languageCode: String? = null, speedOverride: SpeechSpeed? = null) {
        val current = settings.value
        val speed = speedOverride ?: current.speechSpeed
        speechController.speak(
            text = text,
            languageCode = languageCode,
            accent = current.voiceAccent,
            rate = speed.rate
        )
    }

    fun stopSpeaking() {
        speechController.stopSpeaking()
    }

    fun translateText(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty()) return

        viewModelScope.launch {
            val current = settings.value
            val sourceLang = findLanguage(current.sourceLangCode)
            val targetLang = findLanguage(current.targetLangCode)

            _aiState.value = AiTaskState.Thinking
            _activeEmotion.value = AvatarEmotion.THINKING
            _statusBanner.value = null

            try {
                val result = aiRepository.translateTurn(
                    userText = text,
                    sourceLang = sourceLang,
                    targetLang = targetLang,
                    twoWayAutoDetect = current.twoWayAutoDetect,
                    recentTurns = _conversationTurns.value,
                    aiName = current.customAiName,
                    coachTone = current.coachTone
                )

                val savedId = dao.insertTranslation(
                    TranslationEntity(
                        sourceText = result.sourceText,
                        sourceLanguage = result.sourceLanguage,
                        translatedText = result.translatedText,
                        targetLanguage = result.targetLanguage,
                        phoneticGuide = result.phoneticGuide,
                        formality = result.formality,
                        nuanceTip = result.nuanceTip,
                        encouragement = result.encouragement,
                        emotion = result.emotion.name,
                        isBookmarked = false,
                        timestampMs = result.timestampMs
                    )
                )

                val savedTurn = result.copy(id = savedId)
                _conversationTurns.update { listOf(savedTurn) + it }
                _aiState.value = AiTaskState.Idle
                _activeEmotion.value = result.emotion

                if (current.autoSpeak) {
                    speakText(savedTurn.translatedText, savedTurn.targetLanguage)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Translation timed out", e)
                val msg = "Translation timed out. Please check your connection and try again."
                _aiState.value = AiTaskState.Error(msg)
                _statusBanner.value = msg
                _activeEmotion.value = AvatarEmotion.CONCERNED
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Translation failed", e)
                val msg = e.localizedMessage ?: "Couldn't translate right now. Please try again."
                _aiState.value = AiTaskState.Error(msg)
                _statusBanner.value = msg
                _activeEmotion.value = AvatarEmotion.CONCERNED
            }
        }
    }

    fun toggleBookmark(turn: TranslationTurn) {
        viewModelScope.launch {
            val newValue = !turn.isBookmarked
            if (turn.id > 0L) {
                dao.updateBookmark(turn.id, newValue)
            }
            _conversationTurns.update { list ->
                list.map { if (it.id == turn.id) it.copy(isBookmarked = newValue) else it }
            }
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            dao.deleteTranslation(id)
            _conversationTurns.update { list -> list.filterNot { it.id == id } }
        }
    }

    fun clearActiveConversation() {
        _conversationTurns.value = emptyList()
        _activeEmotion.value = AvatarEmotion.SERENE
    }

    fun openLesson(lesson: LessonItem) {
        _coachingSession.value = CoachingSessionState(lesson = lesson, phraseIndex = 0)
        _activeEmotion.value = AvatarEmotion.ENCOURAGING
        _statusBanner.value = null
    }

    fun practiceCustomPhrase(text: String, phonetic: String = "", title: String = "Phrase Practice") {
        val phrase = LessonPhrase(
            id = "practice_${System.currentTimeMillis()}",
            text = text,
            stressDisplay = text,
            phoneticGuide = phonetic,
            mouthTip = "Speak at a steady, relaxed pace and emphasize the key content words.",
            focusSound = "Natural Rhythm"
        )
        val lesson = LessonItem(
            id = "quick_practice",
            trackId = "custom",
            title = title,
            subtitle = "Targeted pronunciation drill",
            level = "Practice",
            phrases = listOf(phrase),
            isCustom = true
        )
        _coachingSession.value = CoachingSessionState(lesson = lesson, phraseIndex = 0)
        _activeEmotion.value = AvatarEmotion.ENCOURAGING
        _statusBanner.value = null
    }

    fun closeCoachingSession() {
        stopListening()
        stopSpeaking()
        _coachingSession.value = null
        _activeEmotion.value = AvatarEmotion.SERENE
    }

    fun selectNextPhrase() {
        _coachingSession.update { state ->
            if (state == null) return@update null
            if (state.customDrillPhrase != null) {
                state.copy(customDrillPhrase = null, latestEvaluation = null)
            } else {
                val nextIdx = (state.phraseIndex + 1) % state.lesson.phrases.size
                state.copy(phraseIndex = nextIdx, latestEvaluation = null)
            }
        }
        _activeEmotion.value = AvatarEmotion.CURIOUS
    }

    fun selectPreviousPhrase() {
        _coachingSession.update { state ->
            if (state == null) return@update null
            val prevIdx = if (state.phraseIndex == 0) state.lesson.phrases.lastIndex else state.phraseIndex - 1
            state.copy(customDrillPhrase = null, phraseIndex = prevIdx, latestEvaluation = null)
        }
        _activeEmotion.value = AvatarEmotion.SERENE
    }

    fun launchAdaptiveDrill() {
        val eval = _coachingSession.value?.latestEvaluation ?: return
        val drill = LessonPhrase(
            id = "drill_${System.currentTimeMillis()}",
            text = eval.nextDrillPhrase,
            stressDisplay = eval.nextDrillPhrase,
            phoneticGuide = eval.nextDrillPhonetic,
            mouthTip = "Elara crafted this follow-up sentence to reinforce ${eval.weakSounds.firstOrNull() ?: "your rhythm"}.",
            focusSound = eval.weakSounds.firstOrNull() ?: "Adaptive Drill"
        )
        _coachingSession.update { it?.copy(customDrillPhrase = drill, latestEvaluation = null) }
        _activeEmotion.value = AvatarEmotion.ENCOURAGING
        speakText(drill.text, "en", SpeechSpeed.SLOW)
    }

    fun evaluateSpokenAttempt(spokenAttempt: String) {
        val session = _coachingSession.value ?: return
        val cleanAttempt = spokenAttempt.trim()
        if (cleanAttempt.isEmpty()) return

        viewModelScope.launch {
            _coachingSession.update { it?.copy(isEvaluating = true) }
            _activeEmotion.value = AvatarEmotion.THINKING
            _statusBanner.value = null

            try {
                val current = settings.value
                val phrase = session.activePhrase
                val evaluation = aiRepository.evaluatePronunciation(
                    targetPhrase = phrase.text,
                    spokenAttempt = cleanAttempt,
                    focusSound = phrase.focusSound,
                    aiName = current.customAiName,
                    coachTone = current.coachTone
                )

                _coachingSession.update {
                    it?.copy(latestEvaluation = evaluation, isEvaluating = false)
                }
                _activeEmotion.value = evaluation.emotion

                // Persist lesson score locally in Room
                val existing = dao.getLessonProgress(session.lesson.id)
                val bestAcc = maxOf(existing?.bestAccuracy ?: 0, evaluation.accuracyScore)
                val bestFlu = maxOf(existing?.bestFluency ?: 0, evaluation.fluencyScore)
                val attempts = (existing?.attemptsCount ?: 0) + 1
                val completed = (existing?.completed == true) || evaluation.accuracyScore >= 75
                dao.upsertLessonProgress(
                    LessonProgressEntity(
                        lessonId = session.lesson.id,
                        lessonTitle = session.lesson.title,
                        bestAccuracy = bestAcc,
                        bestFluency = bestFlu,
                        attemptsCount = attempts,
                        completed = completed,
                        lastPracticedMs = System.currentTimeMillis()
                    )
                )

                // Track weak sounds for adaptive coaching in Library
                if (evaluation.accuracyScore < 92) {
                    val sampleWord = evaluation.wordFeedback
                        .firstOrNull { it.status != com.example.model.WordStatus.STRONG }
                        ?.word
                        ?: phrase.text.split(" ").firstOrNull().orEmpty()
                    val tip = evaluation.wordFeedback
                        .firstOrNull { it.tip.isNotBlank() }?.tip
                        ?: phrase.mouthTip

                    evaluation.weakSounds.forEach { soundLabel ->
                        val prev = dao.getWeakSound(soundLabel)
                        dao.upsertWeakSound(
                            WeakSoundEntity(
                                soundLabel = soundLabel,
                                hitCount = (prev?.hitCount ?: 0) + 1,
                                lastTip = tip,
                                exampleWord = sampleWord,
                                updatedMs = System.currentTimeMillis()
                            )
                        )
                    }
                }

                // Speak warm feedback aloud so Elara's lips animate naturally
                speakText(evaluation.coachFeedback, "en", SpeechSpeed.NORMAL)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Pronunciation check timed out", e)
                _coachingSession.update { it?.copy(isEvaluating = false) }
                _statusBanner.value = "Coaching check timed out. Please try again."
                _activeEmotion.value = AvatarEmotion.CONCERNED
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Pronunciation check failed", e)
                _coachingSession.update { it?.copy(isEvaluating = false) }
                _statusBanner.value = e.localizedMessage ?: "Couldn't evaluate pronunciation right now."
                _activeEmotion.value = AvatarEmotion.CONCERNED
            }
        }
    }

    fun generateCustomLesson(topic: String) {
        val cleanTopic = topic.trim()
        if (cleanTopic.isEmpty()) return

        viewModelScope.launch {
            _isGeneratingLesson.value = true
            _activeEmotion.value = AvatarEmotion.THINKING
            _statusBanner.value = null
            try {
                val created = aiRepository.generateCustomLesson(cleanTopic)
                _customLessons.update { listOf(created) + it }
                _isGeneratingLesson.value = false
                openLesson(created)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Lesson generation timed out", e)
                _isGeneratingLesson.value = false
                _statusBanner.value = "Lesson creation timed out. Please try again."
                _activeEmotion.value = AvatarEmotion.CONCERNED
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Lesson generation failed", e)
                _isGeneratingLesson.value = false
                _statusBanner.value = e.localizedMessage ?: "Couldn't create that custom lesson right now."
                _activeEmotion.value = AvatarEmotion.CONCERNED
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        speechController.release()
    }
}
