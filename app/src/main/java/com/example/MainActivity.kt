package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.UserPreferences
import com.example.model.AppLanguage
import com.example.model.AppTab
import com.example.model.AvatarEmotion
import com.example.model.SpeechSpeed
import com.example.ui.ElaraViewModel
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.signOutUser
import com.example.ui.components.HoloChamberBackground
import com.example.ui.i18n.LocalElaraStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CoachingStudioScreen
import com.example.ui.screens.ConverseScreen
import com.example.ui.screens.LessonsScreen
import com.example.ui.screens.PhrasebookScreen
import com.example.ui.screens.SettingsSheet
import com.example.ui.theme.ChamberNavy
import com.example.ui.theme.ElaraTheme
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before UI or ViewModel creation.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            ElaraTheme {
                ElaraRoot()
            }
        }
    }
}

@Composable
fun ElaraRoot() {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val scope = rememberCoroutineScope()
    val auth = remember { Firebase.auth }
    var currentUser by remember { mutableStateOf<FirebaseUser?>(auth.currentUser) }
    val preferences = remember(application) { UserPreferences(application) }
    val preAuthSettings by preferences.settingsFlow.collectAsStateWithLifecycle(initialValue = com.example.model.UserSettings())

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (auth.currentUser == null) {
            attemptAutoSignIn(context)
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            appLanguage = preAuthSettings.appLanguage,
            onSelectAppLanguage = { lang: AppLanguage ->
                scope.launch { preferences.updateAppLanguage(lang) }
            }
        )
    } else {
        key(user.uid) {
            val vm: ElaraViewModel = viewModel(
                key = user.uid,
                factory = ElaraViewModel.factory(application, user.uid)
            )
            ElaraApp(
                viewModel = vm,
                userDisplayName = user.displayName,
                userEmail = user.email,
                onSignOut = {
                    vm.setSettingsVisible(false)
                    scope.launch { signOutUser(context) }
                }
            )
        }
    }
}

@Composable
fun ElaraApp(
    viewModel: ElaraViewModel,
    userDisplayName: String? = null,
    userEmail: String? = null,
    onSignOut: () -> Unit = {}
) {
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val activeEmotion by viewModel.activeEmotion.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val turns by viewModel.conversationTurns.collectAsStateWithLifecycle()
    val history by viewModel.historyTurns.collectAsStateWithLifecycle()
    val saved by viewModel.bookmarkedTurns.collectAsStateWithLifecycle()
    val customLessons by viewModel.customLessons.collectAsStateWithLifecycle()
    val progressMap by viewModel.lessonProgressMap.collectAsStateWithLifecycle()
    val progressSummary by viewModel.progressSummary.collectAsStateWithLifecycle()
    val coachingSession by viewModel.coachingSession.collectAsStateWithLifecycle()
    val showSettings by viewModel.showSettings.collectAsStateWithLifecycle()
    val isGeneratingLesson by viewModel.isGeneratingLesson.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val isListening by viewModel.isListening.collectAsStateWithLifecycle()
    val partialText by viewModel.partialSpeechText.collectAsStateWithLifecycle()
    val livePreviewTranslation by viewModel.livePreviewTranslation.collectAsStateWithLifecycle()
    val audioLevel by viewModel.audioLevel.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
    val speakingPulse by viewModel.speakingPulse.collectAsStateWithLifecycle()
    val offlineModelStatus by viewModel.offlineModelStatus.collectAsStateWithLifecycle()

    val themeAccent = settings.holoTheme.primaryColor
    val chamberAccent = if (activeEmotion == AvatarEmotion.SERENE) themeAccent else activeEmotion.primaryGlow
    val navTabs = listOf(
        Triple(AppTab.CONVERSE, Icons.Filled.RecordVoiceOver, Icons.Outlined.RecordVoiceOver),
        Triple(AppTab.LESSONS, Icons.Filled.School, Icons.Outlined.School),
        Triple(AppTab.PHRASEBOOK, Icons.Filled.Bookmarks, Icons.Outlined.Bookmarks)
    )

    val strings = stringsFor(settings.appLanguage)

    ElaraTheme(themePreset = settings.holoTheme) {
    CompositionLocalProvider(LocalElaraStrings provides strings) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        HoloChamberBackground(accentColor = chamberAccent, themePreset = settings.holoTheme) {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useRail && coachingSession == null) {
                        NavigationBar(
                            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            navTabs.forEach { (tab, filledIcon, outlinedIcon) ->
                                val selected = activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) filledIcon else outlinedIcon,
                                            contentDescription = strings.tabLabel(tab)
                                        )
                                    },
                                    label = { Text(strings.tabLabel(tab)) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = VoidBlack,
                                        selectedTextColor = themeAccent,
                                        indicatorColor = themeAccent,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail && coachingSession == null) {
                        NavigationRail(
                            containerColor = ChamberNavy.copy(alpha = 0.88f),
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            navTabs.forEach { (tab, filledIcon, outlinedIcon) ->
                                val selected = activeTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) filledIcon else outlinedIcon,
                                            contentDescription = strings.tabLabel(tab)
                                        )
                                    },
                                    label = { Text(strings.tabLabel(tab)) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = VoidBlack,
                                        selectedTextColor = themeAccent,
                                        indicatorColor = themeAccent,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    )
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val activeStudio = coachingSession
                        if (activeStudio != null) {
                            CoachingStudioScreen(
                                session = activeStudio,
                                settings = settings,
                                emotion = activeEmotion,
                                isListening = isListening,
                                isSpeaking = isSpeaking,
                                partialText = partialText,
                                audioLevel = audioLevel,
                                speakingPulse = speakingPulse,
                                statusBanner = statusBanner,
                                onBack = viewModel::closeCoachingSession,
                                onAvatarTap = viewModel::onAvatarTapped,
                                onSpeakPhrase = { text, speed -> viewModel.speakText(text, activeStudio.lesson.targetLanguageCode, speed) },
                                onStartSpeakingAttempt = viewModel::startCoachingListening,
                                onStopListening = viewModel::stopListening,
                                onSubmitTypedAttempt = viewModel::evaluateSpokenAttempt,
                                onNextPhrase = viewModel::selectNextPhrase,
                                onPrevPhrase = viewModel::selectPreviousPhrase,
                                onLaunchAdaptiveDrill = viewModel::launchAdaptiveDrill,
                                onDemonstrateCorrection = viewModel::demonstrateCorrection,
                                onStartRetry = viewModel::startRetry,
                                onDismissCorrection = viewModel::dismissCorrection,
                                onSelectAppLanguage = viewModel::setAppLanguage
                            )
                        } else {
                            when (activeTab) {
                                AppTab.CONVERSE -> ConverseScreen(
                                    emotion = activeEmotion,
                                    aiState = aiState,
                                    settings = settings,
                                    turns = turns,
                                    isListening = isListening,
                                    isSpeaking = isSpeaking,
                                    partialText = partialText,
                                    livePreviewTranslation = livePreviewTranslation,
                                    audioLevel = audioLevel,
                                    speakingPulse = speakingPulse,
                                    statusBanner = statusBanner,
                                    onAvatarTap = viewModel::onAvatarTapped,
                                    onPreviewEmotion = viewModel::previewEmotion,
                                    onSwapLanguages = viewModel::swapLanguages,
                                    onSelectSourceLang = viewModel::setSourceLanguage,
                                    onSelectTargetLang = viewModel::setTargetLanguage,
                                    onToggleTwoWay = viewModel::toggleTwoWayAutoDetect,
                                    onToggleAutoSpeak = viewModel::toggleAutoSpeak,
                                    onSelectAppLanguage = viewModel::setAppLanguage,
                                    onOpenSettings = { viewModel.setSettingsVisible(true) },
                                    onStartListening = viewModel::startTranslateListening,
                                    onStopListening = viewModel::stopListening,
                                    onStopSpeaking = viewModel::stopSpeaking,
                                    onSendText = viewModel::translateText,
                                    onTranslateImageUri = viewModel::translateImageUri,
                                    onTranslateDocumentUri = viewModel::translateDocumentUri,
                                    onSpeakTurn = { turn, speed ->
                                        viewModel.speakText(turn.translatedText, turn.targetLanguage, speed)
                                    },
                                    onBookmarkTurn = viewModel::toggleBookmark,
                                    onPracticeTurn = { turn ->
                                        viewModel.practiceCustomPhrase(
                                            text = turn.translatedText,
                                            phonetic = turn.phoneticGuide,
                                            title = "Practice ${turn.targetLanguage}"
                                        )
                                    },
                                    onClearChat = viewModel::clearActiveConversation,
                                    onDismissBanner = viewModel::dismissBanner
                                )

                                AppTab.LESSONS -> LessonsScreen(
                                    aiName = settings.customAiName,
                                    accentColor = themeAccent,
                                    teacherAvatarRes = settings.teacherAvatar.drawableFor(settings.avatarStyle),
                                    avatarStyle = settings.avatarStyle,
                                    customLessons = customLessons,
                                    progressMap = progressMap,
                                    weakSounds = progressSummary.weakSounds,
                                    isGeneratingLesson = isGeneratingLesson,
                                    statusBanner = statusBanner,
                                    onOpenLesson = viewModel::openLesson,
                                    onSpeakSample = { text, langCode ->
                                        viewModel.speakText(text, langCode, SpeechSpeed.NORMAL)
                                    },
                                    onCreateCustomLesson = viewModel::generateCustomLesson,
                                    onPracticeWeakSound = { weak ->
                                        viewModel.practiceCustomPhrase(
                                            text = weak.exampleWord,
                                            title = "Drill: ${weak.soundLabel}"
                                        )
                                    },
                                    appLanguage = settings.appLanguage,
                                    onSelectAppLanguage = viewModel::setAppLanguage,
                                    onOpenSettings = { viewModel.setSettingsVisible(true) }
                                )

                                AppTab.PHRASEBOOK -> PhrasebookScreen(
                                    accentColor = themeAccent,
                                    savedTurns = saved,
                                    historyTurns = history,
                                    progress = progressSummary,
                                    onSpeakTurn = { turn, speed ->
                                        viewModel.speakText(turn.translatedText, turn.targetLanguage, speed)
                                    },
                                    onBookmarkTurn = viewModel::toggleBookmark,
                                    onPracticeTurn = { turn ->
                                        viewModel.practiceCustomPhrase(
                                            text = turn.translatedText,
                                            phonetic = turn.phoneticGuide,
                                            title = "Practice ${turn.targetLanguage}"
                                        )
                                    },
                                    onDeleteItem = viewModel::deleteHistoryItem,
                                    onPracticeWeakSound = { weak ->
                                        viewModel.practiceCustomPhrase(
                                            text = weak.exampleWord,
                                            title = "Drill: ${weak.soundLabel}"
                                        )
                                    },
                                    appLanguage = settings.appLanguage,
                                    onSelectAppLanguage = viewModel::setAppLanguage,
                                    onOpenSettings = { viewModel.setSettingsVisible(true) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSettings) {
        SettingsSheet(
            settings = settings,
            offlineModelStatus = offlineModelStatus,
            onDismiss = { viewModel.setSettingsVisible(false) },
            onSelectAppLanguage = viewModel::setAppLanguage,
            onSelectTeacherAvatar = viewModel::setTeacherAvatar,
            onSelectAvatarStyle = viewModel::setAvatarStyle,
            onAiNameChange = viewModel::setCustomAiName,
            onSelectCoachTone = viewModel::setCoachTone,
            onSelectHoloTheme = viewModel::setHoloTheme,
            onSelectAccent = viewModel::setVoiceAccent,
            onSelectSpeed = viewModel::setSpeechSpeed,
            onToggleAutoSpeak = viewModel::toggleAutoSpeak,
            onToggleTwoWay = viewModel::toggleTwoWayAutoDetect,
            onToggleHybrid = viewModel::toggleHybridMode,
            onDownloadOfflinePack = viewModel::downloadOfflinePackNow,
            onGlowChange = viewModel::setGlowIntensity,
            userDisplayName = userDisplayName,
            userEmail = userEmail,
            onSignOut = onSignOut
        )
    }
    }
    }
}
