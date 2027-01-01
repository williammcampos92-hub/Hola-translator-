package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.LessonSpanishOverlay
import com.example.model.AvatarEmotion
import com.example.model.PronunciationEvaluation
import com.example.model.SpeechSpeed
import com.example.model.UserSettings
import com.example.model.WordStatus
import com.example.ui.CoachingSessionState
import com.example.ui.components.ArticulationMapper
import com.example.ui.components.EmotionPill
import com.example.ui.components.GlassCard
import com.example.ui.components.HolographicAvatar
import com.example.ui.components.MistakeFeedbackCard
import com.example.ui.components.MouthMotionCoachCard
import com.example.ui.i18n.LocalElaraStrings
import com.example.ui.theme.EmotionListeningTeal
import com.example.ui.theme.ErrorSurface
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.StatusMissed
import com.example.ui.theme.StatusPractice
import com.example.ui.theme.StatusStrong
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.VoidBlack

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CoachingStudioScreen(
    session: CoachingSessionState,
    settings: UserSettings,
    emotion: AvatarEmotion,
    isListening: Boolean,
    isSpeaking: Boolean,
    partialText: String,
    audioLevel: Float,
    speakingPulse: Int,
    statusBanner: String?,
    onBack: () -> Unit,
    onAvatarTap: () -> Unit,
    onSpeakPhrase: (String, SpeechSpeed) -> Unit,
    onStartSpeakingAttempt: () -> Unit,
    onStopListening: () -> Unit,
    onSubmitTypedAttempt: (String) -> Unit,
    onNextPhrase: () -> Unit,
    onPrevPhrase: () -> Unit,
    onLaunchAdaptiveDrill: () -> Unit,
    onDemonstrateCorrection: (String, Boolean) -> Unit = { _, _ -> },
    onStartRetry: () -> Unit = {},
    onDismissCorrection: () -> Unit = {},
    onSelectAppLanguage: (com.example.model.AppLanguage) -> Unit = {}
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val strings = LocalElaraStrings.current
    var typedAttempt by remember { mutableStateOf("") }
    var showPreviewMotion by remember(phraseKey(session)) { mutableStateOf(false) }
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onStartSpeakingAttempt()
    }

    val phrase = session.activePhrase
    val accent = settings.holoTheme.primaryColor
    val isSpanishClass = session.lesson.targetLanguageCode.equals("es", ignoreCase = true)
    val lessonCoach = com.example.model.TeacherAvatar.forCurriculum(session.lesson.targetLanguageCode)
    val lessonCoachName = lessonCoach.defaultName

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("studio_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to lessons",
                    tint = TextPrimary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = LessonSpanishOverlay.lessonTitle(session.lesson.id, session.lesson.title, isSpanishClass),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1
                )
                Text(
                    text = if (session.customDrillPhrase != null) {
                        strings.adaptiveDrillSubtitle
                    } else {
                        strings.drillCounter(
                            session.phraseIndex + 1,
                            session.lesson.phrases.size,
                            LessonSpanishOverlay.phraseFocusSound(phrase.id, phrase.focusSound, isSpanishClass)
                        )
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    maxLines = 1
                )
            }
            com.example.ui.components.AppLanguageToggle(
                currentLanguage = settings.appLanguage,
                accentColor = accent,
                onToggle = onSelectAppLanguage,
                modifier = Modifier.testTag("studio_lang_toggle")
            )
            IconButton(onClick = onPrevPhrase, enabled = session.lesson.phrases.size > 1) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Previous phrase",
                    tint = if (session.lesson.phrases.size > 1) TextSecondary else TextTertiary,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onNextPhrase, enabled = session.lesson.phrases.size > 1) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Next phrase",
                    tint = if (session.lesson.phrases.size > 1) accent else TextTertiary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Reactive Coaching Avatar
            Box(contentAlignment = Alignment.BottomCenter) {
                HolographicAvatar(
                    emotion = emotion,
                    isSpeaking = isSpeaking,
                    isListening = isListening,
                    isThinking = session.isEvaluating,
                    audioLevel = audioLevel,
                    speakingPulse = speakingPulse,
                    glowIntensity = settings.glowIntensity,
                    baseGlowOverride = settings.holoTheme.primaryColor,
                    avatarSize = 188.dp,
                    avatar = lessonCoach,
                    avatarStyle = settings.avatarStyle,
                    onTap = onAvatarTap
                )
                EmotionPill(
                    emotion = emotion,
                    statusLabel = when {
                        isListening -> strings.statusListening
                        session.isEvaluating -> strings.statusScoring
                        isSpeaking -> strings.statusSpeaking
                        else -> emotion.displayLabel(strings.isSpanish)
                    }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Target Phrase Card with Syllable Stress Breakdown
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = GlassBorder,
                containerColor = GlassSurfaceElevated,
                cornerRadius = 22
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = LessonSpanishOverlay.phraseFocusSound(phrase.id, phrase.focusSound, isSpanishClass).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = phrase.stressDisplay,
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    if (phrase.phoneticGuide.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "/ ${phrase.phoneticGuide} /",
                            style = MaterialTheme.typography.labelMedium,
                            color = HoloCyan,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = LessonSpanishOverlay.phraseMouthTip(phrase.id, phrase.mouthTip, isSpanishClass),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onSpeakPhrase(phrase.text, SpeechSpeed.NORMAL) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent.copy(alpha = 0.2f),
                                contentColor = accent
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.listenNormal, style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = { onSpeakPhrase(phrase.text, SpeechSpeed.SLOW) },
                            border = BorderStroke(1.dp, GlassBorderSubtle),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.SlowMotionVideo, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.listenSlow, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { showPreviewMotion = !showPreviewMotion },
                        border = BorderStroke(1.dp, if (showPreviewMotion) accent else GlassBorderSubtle),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("toggle_preview_mouth_motion")
                    ) {
                        Text(
                            text = if (strings.isSpanish) {
                                if (showPreviewMotion) "Ocultar guía de boca" else "Ver movimiento de boca"
                            } else {
                                if (showPreviewMotion) "Hide mouth guide" else "Watch mouth motion"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (showPreviewMotion) accent else TextSecondary
                        )
                    }
                    AnimatedVisibility(visible = showPreviewMotion) {
                        val previewTargets = remember(phrase.id, phrase.focusSound) {
                            ArticulationMapper.buildTargets(
                                weakSounds = listOf(phrase.focusSound),
                                flaggedWords = emptyList(),
                                fallbackFocusSound = phrase.focusSound,
                                fallbackWord = phrase.text.split(" ").firstOrNull().orEmpty()
                            )
                        }
                        MouthMotionCoachCard(
                            targets = previewTargets,
                            accentColor = accent,
                            onSpeakSlow = { word -> onSpeakPhrase(word, SpeechSpeed.SLOW) },
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }
                }
            }

            // Live partial transcript
            AnimatedVisibility(visible = isListening && partialText.isNotBlank()) {
                Text(
                    text = "${strings.hearingPrefix}: \"$partialText\"",
                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    color = EmotionListeningTeal,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }

            // Status Error Banner
            AnimatedVisibility(visible = !statusBanner.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ErrorSurface,
                    border = BorderStroke(1.dp, StatusMissed.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                ) {
                    Text(
                        text = statusBanner.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Primary Speak & Check Control
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                if (isListening) EmotionListeningTeal else accent,
                                accent.copy(alpha = 0.55f)
                            )
                        )
                    )
                    .clickable(enabled = !session.isEvaluating) {
                        if (isListening) {
                            onStopListening()
                        } else {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) onStartSpeakingAttempt()
                            else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                    .testTag("coach_mic_button"),
                contentAlignment = Alignment.Center
            ) {
                if (session.isEvaluating) {
                    CircularProgressIndicator(
                        color = VoidBlack,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(28.dp)
                    )
                } else {
                    Icon(
                        imageVector = if (isListening) Icons.Filled.MicOff else Icons.Filled.Mic,
                        contentDescription = if (isListening) "Stop recording" else "Speak phrase for coaching",
                        tint = VoidBlack,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = when {
                    isListening -> strings.listeningTapDone
                    session.isEvaluating -> strings.analyzingRhythm(lessonCoachName)
                    else -> strings.tapMicPrompt
                },
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            // Optional type-attempt fallback (great for quiet rooms or testing)
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = typedAttempt,
                onValueChange = { typedAttempt = it },
                placeholder = { Text(strings.typedAttemptPlaceholder, style = MaterialTheme.typography.bodySmall) },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = GlassBorderSubtle,
                    focusedContainerColor = GlassSurfaceElevated,
                    unfocusedContainerColor = GlassSurface,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = accent
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (typedAttempt.isNotBlank()) {
                            onSubmitTypedAttempt(typedAttempt)
                            typedAttempt = ""
                        }
                    }
                ),
                trailingIcon = {
                    if (typedAttempt.isNotBlank()) {
                        IconButton(onClick = {
                            onSubmitTypedAttempt(typedAttempt)
                            typedAttempt = ""
                        }) {
                            Icon(Icons.AutoMirrored.Filled.Send, "Check attempt", tint = accent)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("typed_attempt_input")
            )

            // Evaluation Feedback Scorecard
            session.latestEvaluation?.let { eval ->
                Spacer(modifier = Modifier.height(14.dp))
                EvaluationScorecard(
                    aiName = lessonCoachName,
                    eval = eval,
                    focusSound = phrase.focusSound,
                    attemptCount = session.attemptCount,
                    scoreDelta = session.scoreDelta,
                    isRetryMode = session.isRetryMode,
                    accentColor = accent,
                    onSpeakSlow = { word -> onSpeakPhrase(word, SpeechSpeed.SLOW) },
                    onDemonstrateCorrection = onDemonstrateCorrection,
                    onStartRetry = onStartRetry,
                    onLaunchAdaptiveDrill = onLaunchAdaptiveDrill,
                    onNextPhrase = onNextPhrase
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

private fun phraseKey(session: CoachingSessionState): String =
    session.customDrillPhrase?.id ?: "${session.lesson.id}_${session.phraseIndex}"

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EvaluationScorecard(
    aiName: String,
    eval: PronunciationEvaluation,
    focusSound: String,
    attemptCount: Int,
    scoreDelta: Int?,
    isRetryMode: Boolean,
    accentColor: Color,
    onSpeakSlow: (String) -> Unit,
    onDemonstrateCorrection: (String, Boolean) -> Unit,
    onStartRetry: () -> Unit,
    onLaunchAdaptiveDrill: () -> Unit,
    onNextPhrase: () -> Unit
) {
    val strings = LocalElaraStrings.current
    val flaggedWords = remember(eval) {
        eval.wordFeedback
            .filter { it.status != WordStatus.STRONG }
            .map { it.word to it.tip }
    }
    val hasMistakes = eval.accuracyScore < 92 || flaggedWords.isNotEmpty() || eval.weakSounds.isNotEmpty()
    var showMotionEvenOnGreatScore by remember(eval) { mutableStateOf(hasMistakes) }
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = eval.emotion.primaryGlow.copy(alpha = 0.6f),
        containerColor = GlassSurfaceElevated,
        cornerRadius = 22
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ScoreMetric(strings.accuracyLabel, eval.accuracyScore, if (eval.accuracyScore >= 85) StatusStrong else StatusPractice)
                ScoreMetric(strings.fluencyLabel, eval.fluencyScore, if (eval.fluencyScore >= 85) HoloCyan else StatusPractice)
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "$aiName: \"${eval.coachFeedback}\"",
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                color = eval.emotion.primaryGlow
            )

            if (isRetryMode) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = strings.retryBanner,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            MistakeFeedbackCard(
                eval = eval,
                attemptCount = attemptCount,
                scoreDelta = scoreDelta,
                accentColor = accentColor,
                onListenDemo = onDemonstrateCorrection,
                onStartRetry = onStartRetry
            )

            if (eval.wordFeedback.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = strings.wordBreakdownHeader,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    eval.wordFeedback.forEach { wf ->
                        val chipColor = when (wf.status) {
                            WordStatus.STRONG -> StatusStrong
                            WordStatus.PRACTICE -> StatusPractice
                            WordStatus.MISSED -> StatusMissed
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = chipColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, chipColor.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = wf.word,
                                style = MaterialTheme.typography.labelLarge,
                                color = chipColor,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                val actionableTips = eval.wordFeedback.filter { it.tip.isNotBlank() }.take(2)
                if (actionableTips.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    actionableTips.forEach { wf ->
                        Text(
                            text = "• ${wf.word}: ${wf.tip}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Automatic Animated Mouth & Tongue Motion Coach whenever mistakes occur
            if (showMotionEvenOnGreatScore) {
                val motionTargets = remember(eval, focusSound) {
                    ArticulationMapper.buildTargets(
                        weakSounds = eval.weakSounds,
                        flaggedWords = flaggedWords,
                        fallbackFocusSound = focusSound,
                        fallbackWord = flaggedWords.firstOrNull()?.first
                            ?: eval.targetPhrase.split(" ").firstOrNull().orEmpty()
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                MouthMotionCoachCard(
                    targets = motionTargets,
                    accentColor = if (hasMistakes) eval.emotion.primaryGlow else accentColor,
                    onSpeakSlow = onSpeakSlow
                )
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { showMotionEvenOnGreatScore = true },
                    border = BorderStroke(1.dp, GlassBorderSubtle),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (strings.isSpanish) "Ver guía animada de boca" else "Show animated mouth guide",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onLaunchAdaptiveDrill,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = eval.emotion.primaryGlow,
                        contentColor = VoidBlack
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.AutoAwesome, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.targetDrill, style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onNextPhrase,
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, GlassBorderSubtle),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(strings.nextPhrase, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                }
            }
        }
    }
}

@Composable
private fun ScoreMetric(label: String, score: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "$score%",
            style = MaterialTheme.typography.displaySmall,
            color = color
        )
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}
