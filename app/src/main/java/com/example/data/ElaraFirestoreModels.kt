package com.example.data

import androidx.annotation.Keep
import com.example.model.AvatarEmotion
import com.example.model.TranslationTurn
import com.example.model.WeakSoundSummary
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FirestoreTranslation(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sourceText: String = "",
    val sourceLanguage: String = "es",
    val translatedText: String = "",
    val targetLanguage: String = "en",
    val phoneticGuide: String = "",
    val formality: String = "",
    val nuanceTip: String = "",
    val encouragement: String = "",
    val emotion: String = AvatarEmotion.SERENE.name,
    val bookmarked: Boolean = false,
    val timestampMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): TranslationTurn {
        val stableLongId = id.hashCode().toLong().let { raw ->
            if (raw == 0L) timestampMs else kotlin.math.abs(raw).coerceAtLeast(1L)
        }
        return TranslationTurn(
            id = stableLongId,
            docId = id,
            sourceText = sourceText,
            sourceLanguage = sourceLanguage,
            translatedText = translatedText,
            targetLanguage = targetLanguage,
            phoneticGuide = phoneticGuide,
            formality = formality,
            nuanceTip = nuanceTip,
            encouragement = encouragement,
            emotion = AvatarEmotion.fromAiLabel(emotion),
            isBookmarked = bookmarked,
            isOfflineInstant = false,
            timestampMs = if (timestampMs > 0L) timestampMs else (createdAt?.toDate()?.time ?: System.currentTimeMillis())
        )
    }
}

@Keep
@IgnoreExtraProperties
data class FirestoreLessonProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val lessonId: String = "",
    val lessonTitle: String = "",
    val bestAccuracy: Int = 0,
    val bestFluency: Int = 0,
    val attemptsCount: Int = 0,
    val completed: Boolean = false,
    val lastPracticedMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toLessonProgressEntity(): LessonProgressEntity = LessonProgressEntity(
        lessonId = lessonId.ifBlank { id },
        lessonTitle = lessonTitle,
        bestAccuracy = bestAccuracy,
        bestFluency = bestFluency,
        attemptsCount = attemptsCount,
        completed = completed,
        lastPracticedMs = lastPracticedMs
    )
}

@Keep
@IgnoreExtraProperties
data class FirestoreWeakSound(
    @DocumentId val id: String = "",
    val userId: String = "",
    val soundLabel: String = "",
    val hitCount: Int = 0,
    val lastTip: String = "",
    val exampleWord: String = "",
    val updatedMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toSummary(): WeakSoundSummary = WeakSoundSummary(
        soundLabel = soundLabel,
        hitCount = hitCount,
        lastTip = lastTip,
        exampleWord = exampleWord
    )
}
