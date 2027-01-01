@@ -78,6 +78,7 @@ import com.example.ui.components.ArticulationMapper
 import com.example.ui.components.EmotionPill
 import com.example.ui.components.GlassCard
 import com.example.ui.components.HolographicAvatar
+import com.example.ui.components.MistakeFeedbackCard
 import com.example.ui.components.MouthMotionCoachCard
 import com.example.ui.i18n.LocalElaraStrings
 import com.example.ui.theme.EmotionListeningTeal
@@ -116,6 +117,9 @@ fun CoachingStudioScreen(
     onNextPhrase: () -> Unit,
     onPrevPhrase: () -> Unit,
     onLaunchAdaptiveDrill: () -> Unit,
+    onDemonstrateCorrection: (String, Boolean) -> Unit = { _, _ -> },
+    onStartRetry: () -> Unit = {},
+    onDismissCorrection: () -> Unit = {},
     onSelectAppLanguage: (com.example.model.AppLanguage) -> Unit = {}
 ) {
     BackHandler { onBack() }
@@ -479,8 +483,13 @@ fun CoachingStudioScreen(
                     aiName = lessonCoachName,
                     eval = eval,
                     focusSound = phrase.focusSound,
+                    attemptCount = session.attemptCount,
+                    scoreDelta = session.scoreDelta,
+                    isRetryMode = session.isRetryMode,
                     accentColor = accent,
                     onSpeakSlow = { word -> onSpeakPhrase(word, SpeechSpeed.SLOW) },
+                    onDemonstrateCorrection = onDemonstrateCorrection,
+                    onStartRetry = onStartRetry,
                     onLaunchAdaptiveDrill = onLaunchAdaptiveDrill,
                     onNextPhrase = onNextPhrase
                 )
@@ -500,8 +509,13 @@ private fun EvaluationScorecard(
     aiName: String,
     eval: PronunciationEvaluation,
     focusSound: String,
+    attemptCount: Int,
+    scoreDelta: Int?,
+    isRetryMode: Boolean,
     accentColor: Color,
     onSpeakSlow: (String) -> Unit,
+    onDemonstrateCorrection: (String, Boolean) -> Unit,
+    onStartRetry: () -> Unit,
     onLaunchAdaptiveDrill: () -> Unit,
     onNextPhrase: () -> Unit
 ) {
@@ -535,6 +549,25 @@ private fun EvaluationScorecard(
                 color = eval.emotion.primaryGlow
             )
 
+            if (isRetryMode) {
+                Spacer(modifier = Modifier.height(8.dp))
+                Text(
+                    text = strings.retryBanner,
+                    style = MaterialTheme.typography.labelSmall,
+                    color = accentColor
+                )
+            }
+
+            Spacer(modifier = Modifier.height(12.dp))
+            MistakeFeedbackCard(
+                eval = eval,
+                attemptCount = attemptCount,
+                scoreDelta = scoreDelta,
+                accentColor = accentColor,
+                onListenDemo = onDemonstrateCorrection,
+                onStartRetry = onStartRetry
+            )
+
             if (eval.wordFeedback.isNotEmpty()) {
                 Spacer(modifier = Modifier.height(12.dp))
                 Text(
