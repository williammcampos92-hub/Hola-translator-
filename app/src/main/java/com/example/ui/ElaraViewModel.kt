package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.ElaraAiRepository
import com.example.data.ElaraFirestoreRepository
import com.example.data.FirestoreLessonProgress
import com.example.data.FirestoreWeakSound
import com.example.data.LessonCatalog
import com.example.data.LessonLevelTier
import com.example.data.LessonProgressEntity
import com.example.data.OfflineModelStatus
import com.example.data.OnDeviceTranslatorManager
import com.example.data.OperationType
import com.example.data.UserPreferences
import com.example.data.handleFirestoreError
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.example.model.AppLanguage
import com.example.model.AppTab
import com.example.model.AvatarEmotion
import com.example.model.AvatarStyle
import com.example.model.CoachTone
import com.example.model.HoloThemePreset
import com.example.model.LessonItem
import com.example.model.TeacherAvatar
import com.example.model.LessonPhrase
import com.example.model.PronunciationEvaluation
import com.example.model.SpeechSpeed
import com.example.model.TranslationTurn
import com.example.model.UserSettings
import com.example.model.VoiceAccent
import com.example.model.WeakSoundSummary
import com.example.model.findLanguage
import com.example.model.computeScoreDelta
import com.example.speech.SpeechController
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "ElaraViewModel"

sealed interface AiTaskState {
    data object Idle : AiTaskState
    data object Thinking : AiTaskState
    data class Streaming(val partialTranslation: String) : AiTaskState
    data class Error(val message: String) : AiTaskState
}

data class CoachingSessionState(
    val lesson: LessonItem,
    val phraseIndex: Int = 0,
    val customDrillPhrase: LessonPhrase? = null,
    val latestEvaluation: PronunciationEvaluation? = null,
    val isEvaluating: Boolean = false,
    val attemptCount: Int = 0,
    val previousScore: Int? = null,
    val scoreDelta: Int? = null,
    val isRetryMode: Boolean = false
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

class ElaraViewModel(
    application: Application,
    private val firestoreRepository: ElaraFirestoreRepository,
    private val currentUserId: String
) : AndroidViewModel(application) {

    private val preferences = UserPreferences(application)
    private val aiRepository = ElaraAiRepository()
    private val onDeviceTranslator = OnDeviceTranslatorManager()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    val offlineModelStatus: StateFlow<OfflineModelStatus> = onDeviceTranslator.modelStatus

    val settings: StateFlow<UserSettings> = preferences.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSettings()
    )

    private fun reportStreamError(error: Throwable, path: String) {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (error is CancellationException && fsError == null) throw error
        handleFirestoreError(error, OperationType.LIST, path)
        if (_statusBanner.value == null) {
            _statusBanner.value = fsError?.localizedMessage ?: error.localizedMessage ?: "Cloud sync unavailable."
        }
    }

    val historyTurns: StateFlow<List<TranslationTurn>> = firestoreRepository.observeHistory(currentUserId)
        .catch { error ->
            reportStreamError(error, "users/$currentUserId/translations")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val bookmarkedTurns: StateFlow<List<TranslationTurn>> = historyTurns
        .map { rows -> rows.filter { it.isBookmarked } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val lessonProgressFlow = firestoreRepository.observeLessonProgress(currentUserId)
        .catch { error ->
            reportStreamError(error, "users/$currentUserId/lesson_progress")
            emit(emptyList<FirestoreLessonProgress>())
        }

    private val weakSoundsFlow = firestoreRepository.observeWeakSounds(currentUserId)
        .catch { error ->
            reportStreamError(error, "users/$currentUserId/weak_sounds")
            emit(emptyList<FirestoreWeakSound>())
        }

    val lessonProgressMap: StateFlow<Map<String, LessonProgressEntity>> = lessonProgressFlow
        .map { list -> list.map { it.toLessonProgressEntity() }.associateBy { it.lessonId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val progressSummary: StateFlow<ProgressSummary> = combine(
        lessonProgressFlow,
        bookmarkedTurns,
        weakSoundsFlow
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
            weakSounds = weak.map { it.toSummary() }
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

    private val _livePreviewTranslation = MutableStateFlow("")
    val livePreviewTranslation: StateFlow<String> = _livePreviewTranslation.asStateFlow()

    private var livePreviewJob: Job? = null
    private var activeVoicePurpose: VoicePurpose = VoicePurpose.TRANSLATE

    private enum class VoicePurpose { TRANSLATE, COACH_ATTEMPT }

    val speechController = SpeechController(
        context = application,
        onFinalTranscript = { transcript ->
            livePreviewJob?.cancel()
            _livePreviewTranslation.value = ""
            if (activeVoicePurpose == VoicePurpose.COACH_ATTEMPT && _coachingSession.value != null) {
                evaluateSpokenAttempt(transcript)
            } else {
                translateText(transcript)
            }
        },
        onSpeechError = { err ->
            livePreviewJob?.cancel()
            _livePreviewTranslation.value = ""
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

    init {
        observeLiveSpeechPreview()
        observeOfflineModelPrep()
    }

    private fun observeOfflineModelPrep() {
        viewModelScope.launch {
            settings
                .map { Triple(it.hybridMode, it.sourceLangCode, it.targetLangCode) }
                .distinctUntilChanged()
                .collect { (hybrid, srcCode, tgtCode) ->
                    if (hybrid && onDeviceTranslator.isPairDownloaded(srcCode, tgtCode)) {
                        onDeviceTranslator.ensurePairDownloaded(findLanguage(srcCode), findLanguage(tgtCode))
                    }
                }
        }
    }

    @OptIn(FlowPreview::class)
    private fun observeLiveSpeechPreview() {
        viewModelScope.launch {
            partialSpeechText
                .debounce(260L)
                .distinctUntilChanged()
                .collect { partial ->
                    val cleaned = partial.trim()
                    if (!isListening.value || activeVoicePurpose != VoicePurpose.TRANSLATE || cleaned.split(" ").size < 2) {
                        return@collect
                    }
                    livePreviewJob?.cancel()
                    livePreviewJob = launch {
                        val current = settings.value
                        val source = findLanguage(current.sourceLangCode)
                        val target = findLanguage(current.targetLangCode)

                        // Step 1: Zero-network on-device ML Kit instant preview if pack is ready
                        if (current.hybridMode) {
                            val instant = onDeviceTranslator.translateIfCached(
                                text = cleaned,
                                sourceLang = source,
                                targetLang = target,
                                twoWayAutoDetect = current.twoWayAutoDetect
                            )
                            if (instant != null && isListening.value) {
                                _livePreviewTranslation.value = instant.translatedText
                                return@launch
                            }
                        }

                        // Step 2: Fast Flash-Lite streaming preview fallback
                        try {
                            aiRepository.translateLivePreview(
                                partialText = cleaned,
                                sourceLang = source,
                                targetLang = target,
                                twoWayAutoDetect = current.twoWayAutoDetect
                            ) { liveOut ->
                                if (isListening.value && liveOut.isNotBlank()) {
                                    _livePreviewTranslation.value = liveOut
                                }
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            // Preview is best-effort while speaking; final turn still runs full error-visible pipeline.
                        }
                    }
                }
        }
    }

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

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch { preferences.updateAppLanguage(language) }
    }

    fun setTeacherAvatar(avatar: TeacherAvatar) {
        viewModelScope.launch {
            val currentName = settings.value.customAiName.trim()
            preferences.updateTeacherAvatar(avatar)
            if (currentName.isEmpty() || currentName.lowercase() in TeacherAvatar.defaultNames) {
                preferences.updateCustomAiName(avatar.defaultName)
            }
        }
    }

    fun setAvatarStyle(style: AvatarStyle) {
        viewModelScope.launch { preferences.updateAvatarStyle(style) }
    }

    fun toggleHybridMode() {
        viewModelScope.launch {
            val next = !settings.value.hybridMode
            preferences.updateHybridMode(next)
            if (next) downloadOfflinePackNow()
        }
    }

    fun downloadOfflinePackNow() {
        viewModelScope.launch {
            val current = settings.value
            onDeviceTranslator.ensurePairDownloaded(
                findLanguage(current.sourceLangCode),
                findLanguage(current.targetLangCode)
            )
        }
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
        val langCode = _coachingSession.value?.lesson?.targetLanguageCode ?: "en"
        val bcp47 = if (langCode == "es") "es-ES" else settings.value.voiceAccent.locale.toLanguageTag()
        speechController.startListening(bcp47)
    }

    fun stopListening() {
        livePreviewJob?.cancel()
        _livePreviewTranslation.value = ""
        speechController.stopListening()
        if (_aiState.value !is AiTaskState.Thinking) {
            _activeEmotion.value = AvatarEmotion.SERENE
        }
    }

    fun speakText(text: String, languageCode: String? = null, speedOverride: SpeechSpeed? = null) {
        val current = settings.value
        val speed = speedOverride ?: current.speechSpeed
        val activeLesson = _coachingSession.value?.lesson
        val voiceAvatar = if (activeLesson != null) {
            TeacherAvatar.forCurriculum(activeLesson.targetLanguageCode)
        } else {
            current.teacherAvatar
        }
        val isSpanishVoice = voiceAvatar == TeacherAvatar.LUCIA ||
            languageCode?.equals("es", ignoreCase = true) == true ||
            languageCode?.contains("Spanish", ignoreCase = true) == true
        speechController.speak(
            text = text,
            languageCode = languageCode,
            accent = current.voiceAccent,
            rate = speed.rate * voiceAvatar.defaultSpeechRate,
            pitch = voiceAvatar.defaultPitch,
            genderPresentation = voiceAvatar.genderPresentation,
            preferColombianSpanish = isSpanishVoice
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
            val tempId = -System.currentTimeMillis()
            var instantTurnInserted: TranslationTurn? = null

            _aiState.value = AiTaskState.Thinking
            _activeEmotion.value = AvatarEmotion.THINKING
            _statusBanner.value = null

            // Step 1: Instant zero-network ML Kit card (shows in milliseconds if language pack is cached!)
            if (current.hybridMode) {
                val instant = onDeviceTranslator.translateIfCached(
                    text = text,
                    sourceLang = sourceLang,
                    targetLang = targetLang,
                    twoWayAutoDetect = current.twoWayAutoDetect
                )
                if (instant != null) {
                    val quickTurn = TranslationTurn(
                        id = tempId,
                        sourceText = text,
                        sourceLanguage = instant.sourceLanguage,
                        translatedText = instant.translatedText,
                        targetLanguage = instant.targetLanguage,
                        phoneticGuide = "",
                        formality = "Instant",
                        nuanceTip = "Upgrading with AI slang, tone & pronunciation coaching...",
                        encouragement = "",
                        emotion = AvatarEmotion.ENCOURAGING,
                        isOfflineInstant = true
                    )
                    instantTurnInserted = quickTurn
                    _conversationTurns.update { listOf(quickTurn) + it }
                    _activeEmotion.value = AvatarEmotion.ENCOURAGING
                    if (current.autoSpeak) {
                        speakText(quickTurn.translatedText, quickTurn.targetLanguage)
                    }
                }
            }

            // Step 2: Upgrade with Gemini Flash-Lite natural phrasing, slang nuance, phonetics & emotion
            try {
                val result = aiRepository.translateTurn(
                    userText = text,
                    sourceLang = sourceLang,
                    targetLang = targetLang,
                    twoWayAutoDetect = current.twoWayAutoDetect,
                    recentTurns = _conversationTurns.value.filterNot { it.isOfflineInstant },
                    aiName = current.customAiName,
                    coachTone = current.coachTone,
                    appLanguage = current.appLanguage,
                    onPartialTranslation = { partial ->
                        if (instantTurnInserted == null) {
                            val prev = (_aiState.value as? AiTaskState.Streaming)?.partialTranslation
                            if (partial.isNotBlank() && partial != prev) {
                                _aiState.value = AiTaskState.Streaming(partial)
                            }
                        }
                    }
                )

                val savedTurn = saveTranslationToCloud(result)
                _conversationTurns.update { list ->
                    if (instantTurnInserted != null) {
                        list.map { if (it.id == tempId) savedTurn else it }
                    } else {
                        listOf(savedTurn) + list
                    }
                }
                _aiState.value = AiTaskState.Idle
                _activeEmotion.value = result.emotion

                if (current.autoSpeak && instantTurnInserted == null) {
                    speakText(savedTurn.translatedText, savedTurn.targetLanguage)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Translation timed out", e)
                if (instantTurnInserted != null) {
                    val persistedOffline = saveTranslationToCloud(
                        instantTurnInserted.copy(
                            formality = "Offline",
                            nuanceTip = "Offline instant translation (AI nuance timed out)."
                        )
                    )
                    _conversationTurns.update { list ->
                        list.map { if (it.id == tempId) persistedOffline else it }
                    }
                    _aiState.value = AiTaskState.Idle
                    _statusBanner.value = "Showing offline translation — connect for AI nuance & coaching."
                } else {
                    val msg = "Translation timed out. Please check your connection and try again."
                    _aiState.value = AiTaskState.Error(msg)
                    _statusBanner.value = msg
                    _activeEmotion.value = AvatarEmotion.CONCERNED
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Translation failed", e)
                if (instantTurnInserted != null) {
                    val persistedOffline = saveTranslationToCloud(
                        instantTurnInserted.copy(
                            formality = "Offline",
                            nuanceTip = "Offline instant translation (connect for AI coaching)."
                        )
                    )
                    _conversationTurns.update { list ->
                        list.map { if (it.id == tempId) persistedOffline else it }
                    }
                    _aiState.value = AiTaskState.Idle
                    _statusBanner.value = "Showing offline translation — connect for AI nuance & coaching."
                } else {
                    val msg = e.localizedMessage ?: "Couldn't translate right now. Please try again."
                    _aiState.value = AiTaskState.Error(msg)
                    _statusBanner.value = msg
                    _activeEmotion.value = AvatarEmotion.CONCERNED
                }
            }
        }
    }

    fun translateImageUri(uri: Uri) {
        viewModelScope.launch {
            val current = settings.value
            val sourceLang = findLanguage(current.sourceLangCode)
            val targetLang = findLanguage(current.targetLangCode)
            _aiState.value = AiTaskState.Thinking
            _activeEmotion.value = AvatarEmotion.THINKING
            _statusBanner.value = null
            try {
                val bitmap = withContext(Dispatchers.IO) {
                    val resolver = getApplication<Application>().contentResolver
                    val raw = resolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)
                    } ?: throw IllegalStateException("Couldn't open that photo.")
                    val maxDim = 1440
                    if (raw.width > maxDim || raw.height > maxDim) {
                        val scale = maxDim.toFloat() / maxOf(raw.width, raw.height)
                        val scaled = Bitmap.createScaledBitmap(
                            raw,
                            (raw.width * scale).toInt().coerceAtLeast(1),
                            (raw.height * scale).toInt().coerceAtLeast(1),
                            true
                        )
                        if (scaled !== raw) raw.recycle()
                        scaled
                    } else {
                        raw
                    }
                }
                val result = aiRepository.translateImage(
                    bitmap = bitmap,
                    sourceLang = sourceLang,
                    targetLang = targetLang,
                    aiName = current.customAiName,
                    coachTone = current.coachTone
                )
                val savedTurn = saveTranslationToCloud(result)
                _conversationTurns.update { listOf(savedTurn) + it }
                _aiState.value = AiTaskState.Idle
                _activeEmotion.value = result.emotion
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Image translation failed", e)
                val msg = e.localizedMessage ?: "Couldn't translate that image."
                _aiState.value = AiTaskState.Error(msg)
                _statusBanner.value = msg
                _activeEmotion.value = AvatarEmotion.CONCERNED
            }
        }
    }

    fun translateDocumentUri(uri: Uri) {
        viewModelScope.launch {
            val current = settings.value
            val sourceLang = findLanguage(current.sourceLangCode)
            val targetLang = findLanguage(current.targetLangCode)
            _aiState.value = AiTaskState.Thinking
            _activeEmotion.value = AvatarEmotion.THINKING
            _statusBanner.value = null
            try {
                val (fileName, mimeType, bytes) = withContext(Dispatchers.IO) {
                    val resolver = getApplication<Application>().contentResolver
                    val mime = resolver.getType(uri) ?: "application/pdf"
                    var displayName = "document"
                    resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                        if (c.moveToFirst()) {
                            val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                            if (idx >= 0) displayName = c.getString(idx) ?: displayName
                        }
                    }
                    val data = resolver.openInputStream(uri)?.use { it.readBytes() }
                        ?: throw IllegalStateException("Couldn't read that file.")
                    if (data.size > 12 * 1024 * 1024) {
                        throw IllegalStateException("Please pick a document under 12 MB.")
                    }
                    Triple(displayName, mime, data)
                }
                val result = aiRepository.translateDocumentBytes(
                    fileName = fileName,
                    mimeType = mimeType,
                    bytes = bytes,
                    sourceLang = sourceLang,
                    targetLang = targetLang,
                    aiName = current.customAiName,
                    coachTone = current.coachTone
                )
                val savedTurn = saveTranslationToCloud(result)
                _conversationTurns.update { listOf(savedTurn) + it }
                _aiState.value = AiTaskState.Idle
                _activeEmotion.value = result.emotion
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Document translation failed", e)
                val msg = e.localizedMessage ?: "Couldn't translate that document."
                _aiState.value = AiTaskState.Error(msg)
                _statusBanner.value = msg
                _activeEmotion.value = AvatarEmotion.CONCERNED
            }
        }
    }

    private suspend fun saveTranslationToCloud(turn: TranslationTurn): TranslationTurn {
        val result = firestoreRepository.createTranslation(turn.copy(isOfflineInstant = false))
        return result.fold(
            onSuccess = { docId ->
                val stableId = docId.hashCode().toLong().let { raw ->
                    if (raw == 0L) turn.timestampMs else kotlin.math.abs(raw).coerceAtLeast(1L)
                }
                turn.copy(id = stableId, docId = docId, isOfflineInstant = false)
            },
            onFailure = { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not sync translation to cloud."
                turn.copy(isOfflineInstant = false)
            }
        )
    }

    fun toggleBookmark(turn: TranslationTurn) {
        viewModelScope.launch {
            val newValue = !turn.isBookmarked
            _conversationTurns.update { list ->
                list.map {
                    val match = if (turn.docId.isNotBlank()) it.docId == turn.docId else it.id == turn.id
                    if (match) it.copy(isBookmarked = newValue) else it
                }
            }
            if (turn.docId.isNotBlank()) {
                firestoreRepository.updateBookmark(turn.docId, newValue).onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Could not update bookmark."
                }
            }
        }
    }

    fun deleteHistoryItem(turn: TranslationTurn) {
        viewModelScope.launch {
            if (turn.docId.isNotBlank()) {
                firestoreRepository.deleteTranslation(turn.docId).onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Could not delete item."
                }
            }
            _conversationTurns.update { list ->
                list.filterNot {
                    if (turn.docId.isNotBlank()) it.docId == turn.docId else it.id == turn.id
                }
            }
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
                state.copy(
                    customDrillPhrase = null,
                    latestEvaluation = null,
                    attemptCount = 0,
                    previousScore = null,
                    scoreDelta = null,
                    isRetryMode = false
                )
            } else {
                val nextIdx = (state.phraseIndex + 1) % state.lesson.phrases.size
                state.copy(
                    phraseIndex = nextIdx,
                    latestEvaluation = null,
                    attemptCount = 0,
                    previousScore = null,
                    scoreDelta = null,
                    isRetryMode = false
                )
            }
        }
        _activeEmotion.value = AvatarEmotion.CURIOUS
    }

    fun selectPreviousPhrase() {
        _coachingSession.update { state ->
            if (state == null) return@update null
            val prevIdx = if (state.phraseIndex == 0) state.lesson.phrases.lastIndex else state.phraseIndex - 1
            state.copy(
                customDrillPhrase = null,
                phraseIndex = prevIdx,
                latestEvaluation = null,
                attemptCount = 0,
                previousScore = null,
                scoreDelta = null,
                isRetryMode = false
            )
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
        _coachingSession.update {
            it?.copy(
                customDrillPhrase = drill,
                latestEvaluation = null,
                attemptCount = 0,
                previousScore = null,
                scoreDelta = null,
                isRetryMode = false
            )
        }
        _activeEmotion.value = AvatarEmotion.ENCOURAGING
        val targetCode = _coachingSession.value?.lesson?.targetLanguageCode ?: "en"
        speakText(drill.text, targetCode, SpeechSpeed.SLOW)
    }

    fun demonstrateCorrection(text: String, slow: Boolean) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val targetCode = _coachingSession.value?.lesson?.targetLanguageCode ?: "en"
        speakText(clean, targetCode, if (slow) SpeechSpeed.SLOW else SpeechSpeed.NORMAL)
    }

    fun startRetry() {
        if (_coachingSession.value == null) return
        stopSpeaking()
        _coachingSession.update { it?.copy(isRetryMode = true) }
        _activeEmotion.value = AvatarEmotion.LISTENING
        startCoachingListening()
    }

    fun dismissCorrection() {
        _coachingSession.update { it?.copy(latestEvaluation = null, isRetryMode = false) }
        _activeEmotion.value = AvatarEmotion.SERENE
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
                val classLanguage = if (session.lesson.targetLanguageCode.equals("es", ignoreCase = true)) {
                    AppLanguage.ES
                } else {
                    AppLanguage.EN
                }
                val classCoachName = TeacherAvatar.forCurriculum(session.lesson.targetLanguageCode).defaultName
                val evaluation = aiRepository.evaluatePronunciation(
                    targetPhrase = phrase.text,
                    spokenAttempt = cleanAttempt,
                    focusSound = phrase.focusSound,
                    aiName = classCoachName,
                    coachTone = current.coachTone,
                    appLanguage = classLanguage
                )

                _coachingSession.update { state ->
                    if (state == null) return@update null
                    val priorScore = state.latestEvaluation?.accuracyScore ?: state.previousScore
                    val delta = computeScoreDelta(priorScore, evaluation.accuracyScore)
                    state.copy(
                        latestEvaluation = evaluation,
                        isEvaluating = false,
                        attemptCount = state.attemptCount + 1,
                        previousScore = priorScore,
                        scoreDelta = delta,
                        isRetryMode = false
                    )
                }
                _activeEmotion.value = evaluation.emotion

                // Persist lesson score in Firestore
                firestoreRepository.recordLessonAttempt(
                    rawLessonId = session.lesson.id,
                    lessonTitle = session.lesson.title,
                    accuracyScore = evaluation.accuracyScore,
                    fluencyScore = evaluation.fluencyScore
                ).onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Could not sync lesson score."
                }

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
                        firestoreRepository.recordWeakSound(
                            soundLabel = soundLabel,
                            tip = tip,
                            exampleWord = sampleWord
                        )
                    }
                }

                // Speak warm feedback aloud in the class's language so the coach's instructions always match the lesson
                speakText(evaluation.coachFeedback, classLanguage.code, SpeechSpeed.NORMAL)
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

    fun generateCustomLesson(topic: String, levelTier: LessonLevelTier = LessonLevelTier.INTERMEDIATE) {
        val cleanTopic = topic.trim()
        if (cleanTopic.isEmpty()) return

        viewModelScope.launch {
            _isGeneratingLesson.value = true
            _activeEmotion.value = AvatarEmotion.THINKING
            _statusBanner.value = null
            try {
                val created = aiRepository.generateCustomLesson(
                    topic = cleanTopic,
                    appLanguage = settings.value.appLanguage,
                    levelTier = levelTier
                )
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
        onDeviceTranslator.release()
    }

    companion object {
        fun factory(application: Application, uid: String): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    val dbId = application.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(dbId)
                    ElaraViewModel(
                        application = application,
                        firestoreRepository = ElaraFirestoreRepository(db),
                        currentUserId = uid
                    )
                }
            }
    }
}
