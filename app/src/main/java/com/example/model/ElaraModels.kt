@@ -232,6 +232,27 @@ data class PronunciationWordFeedback(
     val tip: String
 )
 
+enum class MistakeType(private val labelEn: String, private val labelEs: String) {
+    NONE("Great Match", "Excelente"),
+    PRONUNCIATION("Pronunciation", "Pronunciación"),
+    GRAMMAR("Grammar", "Gramática"),
+    VOCABULARY("Vocabulary", "Vocabulario"),
+    WORD_ORDER("Word Order", "Orden"),
+    MIXED("Mixed", "Mixto");
+
+    fun localizedLabel(isSpanish: Boolean): String = if (isSpanish) labelEs else labelEn
+
+    companion object {
+        fun fromAiLabel(raw: String?): MistakeType {
+            val normalized = raw?.trim()?.uppercase().orEmpty()
+            return entries.firstOrNull { it.name == normalized } ?: NONE
+        }
+    }
+}
+
+fun computeScoreDelta(previousScore: Int?, currentScore: Int): Int? =
+    previousScore?.let { currentScore - it }
+
 data class PronunciationEvaluation(
     val targetPhrase: String,
     val spokenAttempt: String,
@@ -242,7 +263,13 @@ data class PronunciationEvaluation(
     val coachFeedback: String,
     val nextDrillPhrase: String,
     val nextDrillPhonetic: String,
-    val emotion: AvatarEmotion
+    val emotion: AvatarEmotion,
+    val mistakeType: MistakeType = MistakeType.NONE,
+    val originalText: String = spokenAttempt,
+    val correctedText: String = "",
+    val explanation: String = "",
+    val demonstrationText: String = targetPhrase,
+    val retryPrompt: String = ""
 )
