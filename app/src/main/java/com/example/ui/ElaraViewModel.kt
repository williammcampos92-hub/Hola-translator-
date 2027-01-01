@@ -42,6 +42,7 @@ import com.example.model.UserSettings
 import com.example.model.VoiceAccent
 import com.example.model.WeakSoundSummary
 import com.example.model.findLanguage
+import com.example.model.computeScoreDelta
 import com.example.speech.SpeechController
 import kotlinx.coroutines.CancellationException
 import kotlinx.coroutines.Dispatchers
@@ -76,7 +77,11 @@ data class CoachingSessionState(
     val phraseIndex: Int = 0,
     val customDrillPhrase: LessonPhrase? = null,
     val latestEvaluation: PronunciationEvaluation? = null,
-    val isEvaluating: Boolean = false
+    val isEvaluating: Boolean = false,
+    val attemptCount: Int = 0,
+    val previousScore: Int? = null,
+    val scoreDelta: Int? = null,
+    val isRetryMode: Boolean = false
 ) {
     val activePhrase: LessonPhrase
         get() = customDrillPhrase ?: lesson.phrases.getOrElse(phraseIndex) { lesson.phrases.first() }
@@ -810,10 +815,24 @@ class ElaraViewModel(
         _coachingSession.update { state ->
             if (state == null) return@update null
             if (state.customDrillPhrase != null) {
-                state.copy(customDrillPhrase = null, latestEvaluation = null)
+                state.copy(
+                    customDrillPhrase = null,
+                    latestEvaluation = null,
+                    attemptCount = 0,
+                    previousScore = null,
+                    scoreDelta = null,
+                    isRetryMode = false
+                )
             } else {
                 val nextIdx = (state.phraseIndex + 1) % state.lesson.phrases.size
-                state.copy(phraseIndex = nextIdx, latestEvaluation = null)
+                state.copy(
+                    phraseIndex = nextIdx,
+                    latestEvaluation = null,
+                    attemptCount = 0,
+                    previousScore = null,
+                    scoreDelta = null,
+                    isRetryMode = false
+                )
             }
         }
         _activeEmotion.value = AvatarEmotion.CURIOUS
@@ -823,7 +842,15 @@ class ElaraViewModel(
         _coachingSession.update { state ->
             if (state == null) return@update null
             val prevIdx = if (state.phraseIndex == 0) state.lesson.phrases.lastIndex else state.phraseIndex - 1
-            state.copy(customDrillPhrase = null, phraseIndex = prevIdx, latestEvaluation = null)
+            state.copy(
+                customDrillPhrase = null,
+                phraseIndex = prevIdx,
+                latestEvaluation = null,
+                attemptCount = 0,
+                previousScore = null,
+                scoreDelta = null,
+                isRetryMode = false
+            )
         }
         _activeEmotion.value = AvatarEmotion.SERENE
     }
@@ -838,12 +865,41 @@ class ElaraViewModel(
             mouthTip = "Elara crafted this follow-up sentence to reinforce ${eval.weakSounds.firstOrNull() ?: "your rhythm"}.",
             focusSound = eval.weakSounds.firstOrNull() ?: "Adaptive Drill"
         )
-        _coachingSession.update { it?.copy(customDrillPhrase = drill, latestEvaluation = null) }
+        _coachingSession.update {
+            it?.copy(
+                customDrillPhrase = drill,
+                latestEvaluation = null,
+                attemptCount = 0,
+                previousScore = null,
+                scoreDelta = null,
+                isRetryMode = false
+            )
+        }
         _activeEmotion.value = AvatarEmotion.ENCOURAGING
         val targetCode = _coachingSession.value?.lesson?.targetLanguageCode ?: "en"
         speakText(drill.text, targetCode, SpeechSpeed.SLOW)
     }
 
+    fun demonstrateCorrection(text: String, slow: Boolean) {
+        val clean = text.trim()
+        if (clean.isEmpty()) return
+        val targetCode = _coachingSession.value?.lesson?.targetLanguageCode ?: "en"
+        speakText(clean, targetCode, if (slow) SpeechSpeed.SLOW else SpeechSpeed.NORMAL)
+    }
+
+    fun startRetry() {
+        if (_coachingSession.value == null) return
+        stopSpeaking()
+        _coachingSession.update { it?.copy(isRetryMode = true) }
+        _activeEmotion.value = AvatarEmotion.LISTENING
+        startCoachingListening()
+    }
+
+    fun dismissCorrection() {
+        _coachingSession.update { it?.copy(latestEvaluation = null, isRetryMode = false) }
+        _activeEmotion.value = AvatarEmotion.SERENE
+    }
+
     fun evaluateSpokenAttempt(spokenAttempt: String) {
         val session = _coachingSession.value ?: return
         val cleanAttempt = spokenAttempt.trim()
@@ -872,8 +928,18 @@ class ElaraViewModel(
                     appLanguage = classLanguage
                 )
 
-                _coachingSession.update {
-                    it?.copy(latestEvaluation = evaluation, isEvaluating = false)
+                _coachingSession.update { state ->
+                    if (state == null) return@update null
+                    val priorScore = state.latestEvaluation?.accuracyScore ?: state.previousScore
+                    val delta = computeScoreDelta(priorScore, evaluation.accuracyScore)
+                    state.copy(
+                        latestEvaluation = evaluation,
+                        isEvaluating = false,
+                        attemptCount = state.attemptCount + 1,
+                        previousScore = priorScore,
+                        scoreDelta = delta,
+                        isRetryMode = false
+                    )
                 }
                 _activeEmotion.value = evaluation.emotion
