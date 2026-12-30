package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.model.AvatarEmotion
import com.example.model.SUPPORTED_LANGUAGES
import com.example.model.SpeechSpeed
import com.example.model.SupportedLanguage
import com.example.model.TranslationTurn
import com.example.model.UserSettings
import com.example.model.findLanguage
import com.example.ui.AiTaskState
import com.example.ui.components.EmotionPill
import com.example.ui.components.GlassCard
import com.example.ui.components.HolographicAvatar
import com.example.ui.i18n.LocalElaraStrings
import com.example.ui.theme.EmotionListeningTeal
import com.example.ui.theme.ErrorSurface
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.StatusMissed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.VoidBlack

@Composable
fun ConverseScreen(
    emotion: AvatarEmotion,
    aiState: AiTaskState,
    settings: UserSettings,
    turns: List<TranslationTurn>,
    isListening: Boolean,
    isSpeaking: Boolean,
    partialText: String,
    livePreviewTranslation: String,
    audioLevel: Float,
    speakingPulse: Int,
    statusBanner: String?,
    onAvatarTap: () -> Unit,
    onPreviewEmotion: (AvatarEmotion) -> Unit,
    onSwapLanguages: () -> Unit,
    onSelectSourceLang: (String) -> Unit,
    onSelectTargetLang: (String) -> Unit,
    onToggleTwoWay: () -> Unit,
    onToggleAutoSpeak: () -> Unit,
    onSelectAppLanguage: (com.example.model.AppLanguage) -> Unit = {},
    onOpenSettings: () -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onStopSpeaking: () -> Unit,
    onSendText: (String) -> Unit,
    onTranslateImageUri: (Uri) -> Unit,
    onTranslateDocumentUri: (Uri) -> Unit,
    onSpeakTurn: (TranslationTurn, SpeechSpeed?) -> Unit,
    onBookmarkTurn: (TranslationTurn) -> Unit,
    onPracticeTurn: (TranslationTurn) -> Unit,
    onClearChat: () -> Unit,
    onDismissBanner: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalElaraStrings.current
    var inputText by remember { mutableStateOf("") }
    var swapRotation by remember { mutableStateOf(0f) }
    val animatedSwap by animateFloatAsState(
        targetValue = swapRotation,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "swap_rot"
    )
    var showEmotionStrip by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onStartListening()
        }
    }
    var showAttachMenu by remember { mutableStateOf(false) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onTranslateImageUri(uri)
    }
    val docPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onTranslateDocumentUri(uri)
    }

    val sourceLang = findLanguage(settings.sourceLangCode)
    val targetLang = findLanguage(settings.targetLangCode)
    val isThinking = aiState is AiTaskState.Thinking || aiState is AiTaskState.Streaming
    val streamingPartial = (aiState as? AiTaskState.Streaming)?.partialTranslation
    val statusText = when {
        isListening -> strings.statusListening
        aiState is AiTaskState.Streaming -> strings.statusTranslating
        aiState is AiTaskState.Thinking -> strings.statusThinking
        isSpeaking -> strings.statusSpeaking
        else -> emotion.displayLabel(strings.isSpanish)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top HUD Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = settings.customAiName.uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    color = settings.holoTheme.primaryColor
                )
                Text(
                    text = "${settings.coachTone.localizedLabel(strings.isSpanish)} • ${if (settings.twoWayAutoDetect) strings.twoWayLive else strings.voiceTranslator}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                com.example.ui.components.AppLanguageToggle(
                    currentLanguage = settings.appLanguage,
                    accentColor = settings.holoTheme.primaryColor,
                    onToggle = onSelectAppLanguage,
                    modifier = Modifier.testTag("converse_lang_toggle")
                )
                if (turns.isNotEmpty()) {
                    IconButton(
                        onClick = onClearChat,
                        modifier = Modifier.testTag("clear_chat_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteSweep,
                            contentDescription = "Clear active conversation",
                            tint = TextSecondary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("open_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Voice and hologram settings",
                        tint = settings.holoTheme.accentGlowColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Language Pair Bar
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = GlassBorder,
            containerColor = GlassSurface,
            cornerRadius = 18
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LanguagePickerButton(
                    selected = sourceLang,
                    onSelect = onSelectSourceLang,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("source_lang_button")
                )
                IconButton(
                    onClick = {
                        swapRotation += 180f
                        onSwapLanguages()
                    },
                    modifier = Modifier.testTag("swap_languages_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SwapHoriz,
                        contentDescription = "Swap languages",
                        tint = HoloCyan,
                        modifier = Modifier
                            .size(24.dp)
                            .rotate(animatedSwap)
                    )
                }
                LanguagePickerButton(
                    selected = targetLang,
                    onSelect = onSelectTargetLang,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("target_lang_button")
                )
            }
        }

        // Hero Holographic Avatar Stage (shrinks gracefully once conversation grows so cards stay generous)
        val avatarTargetSize = if (turns.isEmpty()) 232.dp else 156.dp
        val avatarScaleSpacer = if (turns.isEmpty()) 6.dp else 2.dp
        Spacer(modifier = Modifier.height(avatarScaleSpacer))

        Box(contentAlignment = Alignment.BottomCenter) {
            HolographicAvatar(
                emotion = emotion,
                isSpeaking = isSpeaking,
                isListening = isListening,
                isThinking = isThinking,
                audioLevel = audioLevel,
                speakingPulse = speakingPulse,
                glowIntensity = settings.glowIntensity,
                baseGlowOverride = settings.holoTheme.primaryColor,
                avatarSize = avatarTargetSize,
                avatar = settings.teacherAvatar,
                avatarStyle = settings.avatarStyle,
                modifier = Modifier.testTag("elara_avatar"),
                onTap = {
                    onAvatarTap()
                    showEmotionStrip = !showEmotionStrip
                }
            )
            EmotionPill(
                emotion = emotion,
                statusLabel = statusText,
                modifier = Modifier
                    .padding(bottom = 2.dp)
                    .clickable { showEmotionStrip = !showEmotionStrip }
                    .testTag("emotion_pill")
            )
        }

        // Expandable expression preview bar when user taps the hologram / emotion pill
        AnimatedVisibility(
            visible = showEmotionStrip,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AvatarEmotion.entries.forEach { mood ->
                    FilterChip(
                        selected = emotion == mood,
                        onClick = { onPreviewEmotion(mood) },
                        label = {
                            Text(
                                text = mood.displayLabel(strings.isSpanish),
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = mood.primaryGlow.copy(alpha = 0.2f),
                            selectedLabelColor = mood.primaryGlow,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = emotion == mood,
                            borderColor = GlassBorderSubtle,
                            selectedBorderColor = mood.primaryGlow
                        )
                    )
                }
            }
        }

        // Mode quick chips (Two-Way Auto-Detect, Auto-Speak)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = settings.twoWayAutoDetect,
                onClick = onToggleTwoWay,
                label = {
                    Text(
                        text = if (settings.twoWayAutoDetect) strings.twoWayLive else strings.oneWay,
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = EmotionListeningTeal.copy(alpha = 0.16f),
                    selectedLabelColor = EmotionListeningTeal,
                    labelColor = TextSecondary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = settings.twoWayAutoDetect,
                    borderColor = GlassBorderSubtle,
                    selectedBorderColor = EmotionListeningTeal.copy(alpha = 0.65f)
                ),
                modifier = Modifier.testTag("two_way_chip")
            )
            FilterChip(
                selected = settings.autoSpeak,
                onClick = onToggleAutoSpeak,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                },
                label = {
                    Text(
                        text = if (settings.autoSpeak) strings.autoSpeak else strings.muted,
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = HoloCyan.copy(alpha = 0.16f),
                    selectedLabelColor = HoloCyan,
                    selectedLeadingIconColor = HoloCyan,
                    labelColor = TextSecondary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = settings.autoSpeak,
                    borderColor = GlassBorderSubtle,
                    selectedBorderColor = HoloCyan.copy(alpha = 0.65f)
                ),
                modifier = Modifier.testTag("auto_speak_chip")
            )
            if (isSpeaking) {
                FilterChip(
                    selected = true,
                    onClick = onStopSpeaking,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Stop,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    label = { Text(strings.stop, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StatusMissed.copy(alpha = 0.2f),
                        selectedLabelColor = StatusMissed,
                        selectedLeadingIconColor = StatusMissed
                    )
                )
            }
        }

        // Live partial transcript or error banner
        AnimatedVisibility(visible = isListening && (partialText.isNotBlank() || livePreviewTranslation.isNotBlank())) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                borderColor = EmotionListeningTeal.copy(alpha = 0.6f),
                cornerRadius = 14
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    if (partialText.isNotBlank()) {
                        Text(
                            text = "\"$partialText\"",
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = TextSecondary
                        )
                    }
                    if (livePreviewTranslation.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = livePreviewTranslation,
                            style = MaterialTheme.typography.titleMedium,
                            color = EmotionListeningTeal
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = !statusBanner.isNullOrBlank()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(14.dp),
                color = ErrorSurface,
                border = BorderStroke(1.dp, StatusMissed.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = statusBanner.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismissBanner) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Dismiss message",
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Conversation feed (or welcoming empty prompt)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (turns.isEmpty() && !isThinking) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = strings.readyTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = strings.readySubtitle(sourceLang.nativeName, targetLang.nativeName),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        strings.starterPrompts.forEach { prompt ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = GlassSurface,
                                border = BorderStroke(1.dp, GlassBorderSubtle),
                                modifier = Modifier.clickable { onSendText(prompt) }
                            ) {
                                Text(
                                    text = prompt,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = HoloCyan,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    reverseLayout = true,
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isThinking) {
                        item(key = "thinking_card") {
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                borderColor = emotion.primaryGlow.copy(alpha = 0.55f),
                                cornerRadius = 18
                            ) {
                                if (!streamingPartial.isNullOrBlank()) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(14.dp),
                                                strokeWidth = 2.dp,
                                                color = emotion.primaryGlow
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = strings.translatingLive,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = emotion.primaryGlow
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = streamingPartial,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = TextPrimary
                                        )
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = emotion.primaryGlow
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = strings.translatingWithName(settings.customAiName),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                    items(turns, key = { "${it.id}_${it.timestampMs}" }) { turn ->
                        TranslationTurnCard(
                            turn = turn,
                            onSpeakNormal = { onSpeakTurn(turn, null) },
                            onSpeakSlow = { onSpeakTurn(turn, SpeechSpeed.SLOW) },
                            onBookmark = { onBookmarkTurn(turn) },
                            onPractice = { onPracticeTurn(turn) }
                        )
                    }
                }
            }
        }

        // Bottom Voice + Text Input Dock
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box {
                IconButton(
                    onClick = { showAttachMenu = true },
                    modifier = Modifier.testTag("attach_doc_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AttachFile,
                        contentDescription = "Translate photo or document",
                        tint = settings.holoTheme.primaryColor
                    )
                }
                DropdownMenu(
                    expanded = showAttachMenu,
                    onDismissRequest = { showAttachMenu = false },
                    containerColor = GlassSurfaceElevated
                ) {
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.Image, null, tint = HoloCyan) },
                        text = { Text(strings.attachPhoto, color = TextPrimary) },
                        onClick = {
                            showAttachMenu = false
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.Description, null, tint = EmotionListeningTeal) },
                        text = { Text(strings.attachDoc, color = TextPrimary) },
                        onClick = {
                            showAttachMenu = false
                            docPickerLauncher.launch(arrayOf("application/pdf", "text/plain"))
                        }
                    )
                }
            }
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier
                    .weight(1f)
                    .testTag("translate_input"),
                placeholder = {
                    Text(
                        text = if (isListening) strings.listeningPlaceholder else strings.inputPlaceholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = HoloCyan,
                    unfocusedBorderColor = GlassBorderSubtle,
                    focusedContainerColor = GlassSurfaceElevated,
                    unfocusedContainerColor = GlassSurface,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = HoloCyan
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (inputText.isNotBlank()) {
                            onSendText(inputText)
                            inputText = ""
                        }
                    }
                ),
                trailingIcon = {
                    if (inputText.isNotBlank()) {
                        IconButton(
                            onClick = {
                                onSendText(inputText)
                                inputText = ""
                            },
                            modifier = Modifier.testTag("send_text_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send translation",
                                tint = HoloCyan
                            )
                        }
                    }
                }
            )

            // Primary Luminous Mic Trigger
            val micBg = if (isListening) EmotionListeningTeal else emotion.primaryGlow
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(micBg, HoloCyan.copy(alpha = 0.72f))
                        )
                    )
                    .clickable {
                        if (isListening) {
                            onStopListening()
                        } else {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                onStartListening()
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    }
                    .testTag("mic_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isListening) Icons.Filled.MicOff else Icons.Filled.Mic,
                    contentDescription = if (isListening) "Stop listening" else "Speak to translate",
                    tint = VoidBlack,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun LanguagePickerButton(
    selected: SupportedLanguage,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        Surface(
            onClick = { expanded = true },
            color = Color.Transparent,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = selected.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = selected.nativeName,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = GlassSurfaceElevated
        ) {
            SUPPORTED_LANGUAGES.forEach { lang ->
                DropdownMenuItem(
                    text = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(lang.name, color = TextPrimary)
                            Text(
                                lang.nativeName,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelect(lang.code)
                    }
                )
            }
        }
    }
}

@Composable
fun TranslationTurnCard(
    turn: TranslationTurn,
    onSpeakNormal: () -> Unit,
    onSpeakSlow: () -> Unit,
    onBookmark: () -> Unit,
    onPractice: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = turn.emotion.primaryGlow.copy(alpha = 0.4f),
        containerColor = GlassSurfaceElevated,
        cornerRadius = 20
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${turn.sourceLanguage} → ${turn.targetLanguage}".uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = turn.emotion.primaryGlow
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = turn.emotion.primaryGlow.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = turn.formality,
                        style = MaterialTheme.typography.labelSmall,
                        color = turn.emotion.primaryGlow,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = turn.sourceText,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = turn.translatedText,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )

            if (turn.phoneticGuide.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "/ ${turn.phoneticGuide} /",
                    style = MaterialTheme.typography.labelMedium,
                    color = HoloCyan
                )
            }

            if (turn.nuanceTip.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = turn.nuanceTip,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            if (turn.encouragement.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Elara: \"${turn.encouragement}\"",
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = turn.emotion.primaryGlow
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onSpeakNormal) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Speak translation",
                            tint = HoloCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onSpeakSlow) {
                        Icon(
                            imageVector = Icons.Filled.SlowMotionVideo,
                            contentDescription = "Speak slowly at 0.75x",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onPractice) {
                        Icon(
                            imageVector = Icons.Filled.RecordVoiceOver,
                            contentDescription = "Practice pronunciation with Elara",
                            tint = EmotionListeningTeal,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                IconButton(onClick = onBookmark) {
                    Icon(
                        imageVector = if (turn.isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (turn.isBookmarked) "Remove bookmark" else "Save to library",
                        tint = if (turn.isBookmarked) HoloCyan else TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
