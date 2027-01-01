@@ -7,6 +7,7 @@ import com.example.model.AvatarEmotion
 import com.example.model.CoachTone
 import com.example.model.LessonItem
 import com.example.model.LessonPhrase
+import com.example.model.MistakeType
 import com.example.model.PronunciationEvaluation
 import com.example.model.PronunciationWordFeedback
 import com.example.model.SupportedLanguage
@@ -103,6 +104,15 @@ class ElaraAiRepository {
             "coachFeedback" to Schema.string(description = "Short encouraging 1 sentence spoken feedback"),
             "nextDrillPhrase" to Schema.string(description = "Short follow-up sentence targeting weakest sound"),
             "nextDrillPhonetic" to Schema.string(description = "Simple stressed phonetic guide"),
+            "mistakeType" to Schema.enumeration(
+                values = listOf("NONE", "PRONUNCIATION", "GRAMMAR", "VOCABULARY", "WORD_ORDER", "MIXED"),
+                description = "Primary category of mistake, or NONE if accurate"
+            ),
+            "originalText" to Schema.string(description = "What the learner actually said or typed"),
+            "correctedText" to Schema.string(description = "Natural corrected phrasing in the target language, or empty if no correction needed"),
+            "explanation" to Schema.string(description = "One short, encouraging explanation in the learner's native language"),
+            "demonstrationText" to Schema.string(description = "Exact phrase to play back as a clear TTS demonstration"),
+            "retryPrompt" to Schema.string(description = "Focused 1-line tip for the learner's next retry attempt"),
             "emotion" to Schema.enumeration(
                 values = listOf("PROUD", "HAPPY", "ENCOURAGING", "CONCERNED", "CURIOUS"),
                 description = "Elara's reactive facial expression"
@@ -487,53 +497,16 @@ class ElaraAiRepository {
             } else {
                 appendLine("Compare word by word carefully. Give practical mouth, tongue, and rhythm tips tailored to articulate Colombian Spanish.")
             }
+            appendLine("Classify mistakeType as NONE, PRONUNCIATION, GRAMMAR, VOCABULARY, WORD_ORDER, or MIXED.")
+            appendLine("Set originalText to the learner's attempt, correctedText to the natural target-language phrase (empty if none needed), explanation to 1 short encouraging sentence in the learner's native language, demonstrationText to the best phrase for TTS playback, and retryPrompt to a concrete tip for retrying.")
             appendLine("If accuracyScore >= 85 use emotion PROUD or HAPPY; if 65..84 use ENCOURAGING; otherwise use CONCERNED or CURIOUS with kindness.")
         }
 
         val jsonText = streamJson(primaryCoachModel, fallbackCoachModel, prompt)
-        val obj = JSONObject(jsonText)
-
-        val wordsArray = obj.optJSONArray("wordFeedback")
-        val words = mutableListOf<PronunciationWordFeedback>()
-        if (wordsArray != null) {
-            for (i in 0 until wordsArray.length()) {
-                val item = wordsArray.getJSONObject(i)
-                val statusStr = item.optString("status", "STRONG").uppercase()
-                val status = when (statusStr) {
-                    "MISSED" -> WordStatus.MISSED
-                    "PRACTICE" -> WordStatus.PRACTICE
-                    else -> WordStatus.STRONG
-                }
-                words.add(
-                    PronunciationWordFeedback(
-                        word = item.optString("word", ""),
-                        status = status,
-                        tip = item.optString("tip", "")
-                    )
-                )
-            }
-        }
-
-        val weakArray = obj.optJSONArray("weakSounds")
-        val weakSounds = mutableListOf<String>()
-        if (weakArray != null) {
-            for (i in 0 until weakArray.length()) {
-                val label = weakArray.optString(i).trim()
-                if (label.isNotEmpty()) weakSounds.add(label)
-            }
-        }
-
-        return PronunciationEvaluation(
+        return parsePronunciationEvaluation(
+            jsonText = jsonText,
             targetPhrase = targetPhrase,
-            spokenAttempt = spokenAttempt,
-            accuracyScore = obj.optInt("accuracyScore", 70).coerceIn(0, 100),
-            fluencyScore = obj.optInt("fluencyScore", 70).coerceIn(0, 100),
-            wordFeedback = words,
-            weakSounds = weakSounds,
-            coachFeedback = obj.optString("coachFeedback", "Great effort! Try stressing the key words a bit more."),
-            nextDrillPhrase = obj.optString("nextDrillPhrase", targetPhrase),
-            nextDrillPhonetic = obj.optString("nextDrillPhonetic", ""),
-            emotion = AvatarEmotion.fromAiLabel(obj.optString("emotion", "ENCOURAGING"))
+            spokenAttempt = spokenAttempt
         )
     }
 
@@ -628,3 +601,64 @@ class ElaraAiRepository {
         )
     }
 }
+
+
+internal fun parsePronunciationEvaluation(
+    jsonText: String,
+    targetPhrase: String,
+    spokenAttempt: String
+): PronunciationEvaluation {
+    val obj = JSONObject(jsonText)
+
+    val wordsArray = obj.optJSONArray("wordFeedback")
+    val words = mutableListOf<PronunciationWordFeedback>()
+    if (wordsArray != null) {
+        for (i in 0 until wordsArray.length()) {
+            val item = wordsArray.optJSONObject(i) ?: continue
+            val statusStr = item.optString("status", "STRONG").uppercase()
+            val status = when (statusStr) {
+                "MISSED" -> WordStatus.MISSED
+                "PRACTICE" -> WordStatus.PRACTICE
+                else -> WordStatus.STRONG
+            }
+            words.add(
+                PronunciationWordFeedback(
+                    word = item.optString("word", ""),
+                    status = status,
+                    tip = item.optString("tip", "")
+                )
+            )
+        }
+    }
+
+    val weakArray = obj.optJSONArray("weakSounds")
+    val weakSounds = mutableListOf<String>()
+    if (weakArray != null) {
+        for (i in 0 until weakArray.length()) {
+            val label = weakArray.optString(i).trim()
+            if (label.isNotEmpty()) weakSounds.add(label)
+        }
+    }
+
+    val rawOriginal = obj.optString("originalText", "").trim()
+    val rawDemo = obj.optString("demonstrationText", "").trim()
+
+    return PronunciationEvaluation(
+        targetPhrase = targetPhrase,
+        spokenAttempt = spokenAttempt,
+        accuracyScore = obj.optInt("accuracyScore", 70).coerceIn(0, 100),
+        fluencyScore = obj.optInt("fluencyScore", 70).coerceIn(0, 100),
+        wordFeedback = words,
+        weakSounds = weakSounds,
+        coachFeedback = obj.optString("coachFeedback", "Great effort! Try stressing the key words a bit more."),
+        nextDrillPhrase = obj.optString("nextDrillPhrase", targetPhrase),
+        nextDrillPhonetic = obj.optString("nextDrillPhonetic", ""),
+        emotion = AvatarEmotion.fromAiLabel(obj.optString("emotion", "ENCOURAGING")),
+        mistakeType = MistakeType.fromAiLabel(obj.optString("mistakeType", "NONE")),
+        originalText = rawOriginal.ifEmpty { spokenAttempt },
+        correctedText = obj.optString("correctedText", "").trim(),
+        explanation = obj.optString("explanation", "").trim(),
+        demonstrationText = rawDemo.ifEmpty { targetPhrase },
+        retryPrompt = obj.optString("retryPrompt", "").trim()
+    )
+}
