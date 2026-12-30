package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.LessonCatalog
import com.example.data.LessonLevelTier
import com.example.data.LessonProgressEntity
import com.example.data.LessonSpanishOverlay
import com.example.data.SpanishLessonCatalog
import com.example.model.AvatarStyle
import com.example.model.LessonItem
import com.example.model.TeacherAvatar
import com.example.model.WeakSoundSummary
import com.example.ui.components.AdvancedMasteryCard
import com.example.ui.components.CognatesBridgeCard
import com.example.ui.components.GlassCard
import com.example.ui.components.IntermediateBridgeCard
import com.example.ui.components.VowelBridgeCard
import com.example.ui.i18n.LocalElaraStrings
import com.example.ui.theme.ChamberNavy
import com.example.ui.theme.EmotionGentleCoral
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.StatusStrong
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

@Composable
fun LessonsScreen(
    aiName: String,
    accentColor: Color,
    teacherAvatarRes: Int = R.drawable.img_real_elara,
    avatarStyle: AvatarStyle = AvatarStyle.REALISTIC,
    customLessons: List<LessonItem>,
    progressMap: Map<String, LessonProgressEntity>,
    weakSounds: List<WeakSoundSummary>,
    isGeneratingLesson: Boolean,
    statusBanner: String?,
    onOpenLesson: (LessonItem) -> Unit,
    onSpeakSample: (String, String) -> Unit,
    onCreateCustomLesson: (String, LessonLevelTier) -> Unit,
    onPracticeWeakSound: (WeakSoundSummary) -> Unit,
    appLanguage: com.example.model.AppLanguage = com.example.model.AppLanguage.ES,
    onSelectAppLanguage: (com.example.model.AppLanguage) -> Unit = {},
    onOpenSettings: () -> Unit
) {
    val strings = LocalElaraStrings.current
    var showCreateDialog by remember { mutableStateOf(false) }
    var customTopic by remember { mutableStateOf("") }
    // "en" = English classes (Jason), "es" = Spanish classes (Lucía)
    var courseLanguage by remember { mutableStateOf("en") }
    // 0 = All, 1 = Beginner, 2 = Mid, 3 = Advanced
    var selectedTrackFilter by remember { mutableStateOf(0) }
    var selectedCreateTier by remember { mutableStateOf(LessonLevelTier.INTERMEDIATE) }
    val curriculumCoach = TeacherAvatar.forCurriculum(courseLanguage)
    val coachPortraitRes = curriculumCoach.drawableFor(avatarStyle)
    val coachLandmarks = curriculumCoach.landmarksFor(avatarStyle)
    val coachDisplayName = curriculumCoach.defaultName
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(coachPortraitRes)
    } else {
        null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = if (courseLanguage == "es") {
                        if (strings.isSpanish) "Clases de Español" else "Spanish Classes"
                    } else {
                        strings.lessonsTitle
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                Text(
                    text = "${strings.lessonsSubtitle(coachDisplayName)} • ${curriculumCoach.localizedRole(strings.isSpanish)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                com.example.ui.components.AppLanguageToggle(
                    currentLanguage = appLanguage,
                    accentColor = accentColor,
                    onToggle = onSelectAppLanguage,
                    modifier = Modifier.testTag("lessons_lang_toggle")
                )
                IconButton(
                    onClick = { showCreateDialog = true },
                    modifier = Modifier.testTag("create_custom_lesson_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Create custom AI lesson",
                        tint = accentColor
                    )
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Settings",
                        tint = TextSecondary
                    )
                }
            }
        }

        // Study Language Switcher (English classes / Spanish classes)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "en" to if (strings.isSpanish) "Clases de Inglés" else "English Classes",
                "es" to if (strings.isSpanish) "Clases de Español" else "Spanish Classes"
            ).forEach { (code, label) ->
                FilterChip(
                    selected = courseLanguage == code,
                    onClick = { courseLanguage = code },
                    label = { Text(label, style = MaterialTheme.typography.labelLarge) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accentColor,
                        selectedLabelColor = VoidBlack,
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = courseLanguage == code,
                        borderColor = GlassBorderSubtle,
                        selectedBorderColor = accentColor
                    ),
                    modifier = Modifier.testTag("course_lang_$code")
                )
            }
        }

        // Track Focus Filter Chips (All / Beginner / Mid / Advanced)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                0 to strings.filterAll,
                1 to strings.filterBeginner,
                2 to strings.filterMid,
                3 to strings.filterAdvanced
            ).forEach { (idx, label) ->
                FilterChip(
                    selected = selectedTrackFilter == idx,
                    onClick = {
                        selectedTrackFilter = idx
                        selectedCreateTier = when (idx) {
                            1 -> LessonLevelTier.BEGINNER
                            2 -> LessonLevelTier.INTERMEDIATE
                            3 -> LessonLevelTier.ADVANCED
                            else -> selectedCreateTier
                        }
                    },
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accentColor.copy(alpha = 0.22f),
                        selectedLabelColor = accentColor,
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedTrackFilter == idx,
                        borderColor = GlassBorderSubtle,
                        selectedBorderColor = accentColor
                    ),
                    modifier = Modifier.testTag("track_filter_$idx")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Custom AI Lesson Generator Card
            item(key = "hero_custom_lesson") {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = accentColor.copy(alpha = 0.5f),
                    containerColor = GlassSurfaceElevated,
                    cornerRadius = 22
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        scaleX = coachLandmarks.portraitScale
                                        scaleY = coachLandmarks.portraitScale
                                        translationY = size.height * coachLandmarks.portraitOffsetY
                                    }
                            ) {
                                AsyncImage(
                                    model = coachPortraitRes,
                                    contentDescription = "$coachDisplayName coach portrait",
                                    placeholder = previewPainter,
                                    error = previewPainter,
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.customRoleplayTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = strings.customRoleplayDesc(coachDisplayName),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { showCreateDialog = true },
                                enabled = !isGeneratingLesson,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accentColor,
                                    contentColor = VoidBlack
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("launch_custom_lesson_button")
                            ) {
                                if (isGeneratingLesson) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = VoidBlack
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(strings.crafting, style = MaterialTheme.typography.labelLarge)
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.createAiLesson, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }

            // English interactive bridge & mastery cards
            if (courseLanguage == "en") {
                // Beginner Interactive Guides (Vowels & Cognates)
                if (selectedTrackFilter == 0 || selectedTrackFilter == 1) {
                    item(key = "vowel_bridge_chart") {
                        VowelBridgeCard(
                            accentColor = accentColor,
                            onSpeakSample = onSpeakSample,
                            onOpenDrillLesson = { lessonId ->
                                LessonCatalog.findLesson(lessonId)?.let(onOpenLesson)
                            }
                        )
                    }

                    item(key = "cognates_bridge_chart") {
                        CognatesBridgeCard(
                            accentColor = accentColor,
                            onSpeakSample = onSpeakSample,
                            onOpenDrillLesson = { lessonId ->
                                LessonCatalog.findLesson(lessonId)?.let(onOpenLesson)
                            }
                        )
                    }
                }

                // Mid-Level Interactive Fluency Studio (Phrasal Verbs & Natural Reductions)
                if (selectedTrackFilter == 0 || selectedTrackFilter == 2) {
                    item(key = "intermediate_bridge_studio") {
                        IntermediateBridgeCard(
                            accentColor = accentColor,
                            initialExpanded = selectedTrackFilter == 2,
                            onSpeakSample = onSpeakSample,
                            onOpenDrillLesson = { lessonId ->
                                LessonCatalog.findLesson(lessonId)?.let(onOpenLesson)
                            }
                        )
                    }
                }

                // Advanced C1-C2 Interactive Mastery Studio
                if (selectedTrackFilter == 0 || selectedTrackFilter == 3) {
                    item(key = "advanced_mastery_studio") {
                        AdvancedMasteryCard(
                            accentColor = accentColor,
                            initialExpanded = selectedTrackFilter == 3,
                            onSpeakSample = onSpeakSample,
                            onOpenDrillLesson = { lessonId ->
                                LessonCatalog.findLesson(lessonId)?.let(onOpenLesson)
                            }
                        )
                    }
                }
            }

            if (!statusBanner.isNullOrBlank()) {
                item(key = "status_banner") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = EmotionGentleCoral.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, EmotionGentleCoral.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = statusBanner,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            // Adaptive Weak-Sound Spotlight
            if (weakSounds.isNotEmpty()) {
                val topWeak = weakSounds.first()
                item(key = "weak_sound_banner") {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPracticeWeakSound(topWeak) },
                        borderColor = EmotionGentleCoral.copy(alpha = 0.5f),
                        cornerRadius = 18
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(EmotionGentleCoral.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.GraphicEq,
                                    contentDescription = null,
                                    tint = EmotionGentleCoral
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${strings.focusSoundPrefix}: ${topWeak.soundLabel.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmotionGentleCoral
                                )
                                Text(
                                    text = strings.tryDrilling(topWeak.exampleWord),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = topWeak.lastTip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }

            // Custom generated lessons
            if (customLessons.isNotEmpty()) {
                item(key = "custom_header") {
                    Text(
                        text = strings.customLessonsHeader,
                        style = MaterialTheme.typography.titleMedium,
                        color = accentColor,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(customLessons, key = { it.id }) { lesson ->
                    LessonCard(
                        lesson = lesson,
                        progress = progressMap[lesson.id],
                        accentColor = accentColor,
                        onClick = { onOpenLesson(lesson) }
                    )
                }
            }

            // Curated tracks filtered by course language & selected tier
            val visibleTracks = if (courseLanguage == "es") {
                when (selectedTrackFilter) {
                    1 -> SpanishLessonCatalog.tracks.filter { it.id == "es_beginner" }
                    2 -> SpanishLessonCatalog.tracks.filter { it.id == "es_mid" }
                    3 -> SpanishLessonCatalog.tracks.filter { it.id in setOf("es_advanced", "es_native") }
                    else -> SpanishLessonCatalog.tracks
                }
            } else {
                when (selectedTrackFilter) {
                    1 -> LessonCatalog.tracks.filter { it.id in setOf("vowels", "launchpad", "everyday") }
                    2 -> LessonCatalog.tracks.filter { it.id in setOf("sounds", "travel", "slang") }
                    3 -> LessonCatalog.tracks.filter { it.id in setOf("mastery", "en_native", "career") }
                    else -> LessonCatalog.tracks
                }
            }
            visibleTracks.forEach { track ->
                val trackColor = Color(track.accentHex)
                val trackIcon = when (track.iconKey) {
                    "mastery" -> Icons.Filled.WorkspacePremium
                    "wave" -> Icons.Filled.GraphicEq
                    "work" -> Icons.Filled.Work
                    "travel" -> Icons.Filled.FlightTakeoff
                    "slang" -> Icons.Filled.AutoAwesome
                    "vowels" -> Icons.Filled.RecordVoiceOver
                    "launchpad" -> Icons.Filled.CompareArrows
                    else -> Icons.AutoMirrored.Filled.Chat
                }
                item(key = "track_${track.id}") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = trackIcon,
                            contentDescription = null,
                            tint = trackColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            val isSpanishClass = courseLanguage == "es"
                            Text(
                                text = LessonSpanishOverlay.trackTitle(track.id, track.title, isSpanishClass),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = LessonSpanishOverlay.trackDescription(track.id, track.description, isSpanishClass),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
                items(track.lessons, key = { it.id }) { lesson ->
                    LessonCard(
                        lesson = lesson,
                        progress = progressMap[lesson.id],
                        accentColor = trackColor,
                        onClick = { onOpenLesson(lesson) }
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = strings.dialogCreateTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = accentColor
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.dialogCreateBody(coachDisplayName),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = customTopic,
                        onValueChange = { customTopic = it },
                        placeholder = {
                            Text(
                                when (selectedCreateTier) {
                                    LessonLevelTier.BEGINNER -> if (strings.isSpanish) "ej. Pedir café con cortesía" else "e.g. Ordering coffee politely"
                                    LessonLevelTier.INTERMEDIATE -> if (strings.isSpanish) "ej. Resolver un problema en el trabajo" else "e.g. Explaining a delay casually"
                                    LessonLevelTier.ADVANCED -> if (strings.isSpanish) "ej. Defender una propuesta ante directivos" else "e.g. Executive pushback in a review"
                                }
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = GlassBorderSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = accentColor
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_lesson_topic_input")
                    )
                    Text(
                        text = strings.customLevelLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            LessonLevelTier.BEGINNER to strings.levelBeginner,
                            LessonLevelTier.INTERMEDIATE to strings.levelMid,
                            LessonLevelTier.ADVANCED to strings.levelAdvanced
                        ).forEach { (tier, label) ->
                            FilterChip(
                                selected = selectedCreateTier == tier,
                                onClick = { selectedCreateTier = tier },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accentColor.copy(alpha = 0.22f),
                                    selectedLabelColor = accentColor,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selectedCreateTier == tier,
                                    borderColor = GlassBorderSubtle,
                                    selectedBorderColor = accentColor
                                ),
                                modifier = Modifier.testTag("custom_level_${tier.name.lowercase()}")
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val topic = customTopic.trim()
                        if (topic.isNotEmpty()) {
                            showCreateDialog = false
                            customTopic = ""
                            onCreateCustomLesson(topic, selectedCreateTier)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = VoidBlack
                    ),
                    modifier = Modifier.testTag("confirm_create_lesson_button")
                ) {
                    Text(strings.generate)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text(strings.cancel, color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun LessonCard(
    lesson: LessonItem,
    progress: LessonProgressEntity?,
    accentColor: Color,
    onClick: () -> Unit
) {
    val strings = LocalElaraStrings.current
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("lesson_card_${lesson.id}"),
        borderColor = if (progress?.completed == true) StatusStrong.copy(alpha = 0.45f) else GlassBorderSubtle,
        containerColor = GlassSurface,
        cornerRadius = 18
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (progress?.completed == true) Icons.Filled.CheckCircle else Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = if (progress?.completed == true) StatusStrong else accentColor
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isSpanishLesson = lesson.targetLanguageCode.equals("es", ignoreCase = true)
                    Text(
                        text = LessonSpanishOverlay.lessonTitle(lesson.id, lesson.title, isSpanishLesson),
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accentColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = LessonSpanishOverlay.lessonLevel(lesson.id, lesson.level, isSpanishLesson),
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                val isSpanishLessonSub = lesson.targetLanguageCode.equals("es", ignoreCase = true)
                Text(
                    text = "${LessonSpanishOverlay.lessonSubtitle(lesson.id, lesson.subtitle, isSpanishLessonSub)} • ${strings.drillsLabel(lesson.phrases.size)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                if (progress != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.bestAccuracyLabel(progress.bestAccuracy, progress.bestFluency),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (progress.completed) StatusStrong else HoloCyan
                    )
                }
            }
        }
    }
}
