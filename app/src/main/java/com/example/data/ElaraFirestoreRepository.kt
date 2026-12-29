package com.example.data

import com.example.model.AvatarEmotion
import com.example.model.TranslationTurn
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.util.Locale

class ElaraFirestoreRepository(
    private val db: FirebaseFirestore
) {
    private val allowedEmotions = AvatarEmotion.entries.map { it.name }.toSet()

    private fun requireUserId(): String =
        Firebase.auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in to sync your progress.")

    private fun translationsCol(uid: String) =
        db.collection("users").document(uid).collection("translations")

    private fun lessonProgressCol(uid: String) =
        db.collection("users").document(uid).collection("lesson_progress")

    private fun weakSoundsCol(uid: String) =
        db.collection("users").document(uid).collection("weak_sounds")

    private fun sanitizeEmotion(raw: String): String {
        val upper = raw.trim().uppercase(Locale.ROOT)
        return if (upper in allowedEmotions) upper else AvatarEmotion.SERENE.name
    }

    private fun safeDocId(raw: String, fallbackPrefix: String): String {
        val cleaned = raw
            .lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9_.-]+"), "_")
            .trim('_')
            .take(80)
        if (cleaned.isNotBlank() && cleaned.matches(Regex("^[a-zA-Z0-9_.-]+$"))) {
            return cleaned
        }
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(raw.toByteArray(Charsets.UTF_8))
            .take(12)
            .joinToString("") { "%02x".format(it) }
        return "${fallbackPrefix}_$digest"
    }

    fun observeHistory(uid: String): Flow<List<TranslationTurn>> {
        return translationsCol(uid)
            .orderBy("timestampMs", Query.Direction.DESCENDING)
            .limit(120)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        FirestoreTranslation::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.toDomain()
                }
            }
    }

    fun observeLessonProgress(uid: String): Flow<List<FirestoreLessonProgress>> {
        return lessonProgressCol(uid)
            .orderBy("lastPracticedMs", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        FirestoreLessonProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
            }
    }

    fun observeWeakSounds(uid: String): Flow<List<FirestoreWeakSound>> {
        return weakSoundsCol(uid)
            .orderBy("hitCount", Query.Direction.DESCENDING)
            .limit(10)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        FirestoreWeakSound::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
            }
    }

    suspend fun createTranslation(turn: TranslationTurn): Result<String> {
        return try {
            val uid = requireUserId()
            val ref = translationsCol(uid).document()
            val safeSource = turn.sourceText.trim().take(5000).ifBlank { "(empty)" }
            val safeTranslated = turn.translatedText.trim().take(5000).ifBlank { "(empty)" }
            val safeSourceLang = turn.sourceLanguage.trim().take(20).ifBlank { "es" }
            val safeTargetLang = turn.targetLanguage.trim().take(20).ifBlank { "en" }
            val payload = hashMapOf<String, Any>(
                "userId" to uid,
                "sourceText" to safeSource,
                "sourceLanguage" to safeSourceLang,
                "translatedText" to safeTranslated,
                "targetLanguage" to safeTargetLang,
                "phoneticGuide" to turn.phoneticGuide.take(2000),
                "formality" to turn.formality.take(120),
                "nuanceTip" to turn.nuanceTip.take(2000),
                "encouragement" to turn.encouragement.take(1000),
                "emotion" to sanitizeEmotion(turn.emotion.name),
                "bookmarked" to turn.isBookmarked,
                "timestampMs" to turn.timestampMs.coerceAtLeast(1L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/*/translations")
            Result.failure(e)
        }
    }

    suspend fun updateBookmark(docId: String, bookmarked: Boolean): Result<Unit> {
        if (docId.isBlank()) return Result.success(Unit)
        return try {
            val uid = requireUserId()
            val path = "users/$uid/translations/$docId"
            try {
                translationsCol(uid).document(docId).update(
                    mapOf(
                        "bookmarked" to bookmarked,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.UPDATE, path)
                Result.failure(e)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/*/translations/$docId")
            Result.failure(e)
        }
    }

    suspend fun deleteTranslation(docId: String): Result<Unit> {
        if (docId.isBlank()) return Result.success(Unit)
        return try {
            val uid = requireUserId()
            val path = "users/$uid/translations/$docId"
            try {
                translationsCol(uid).document(docId).delete().await()
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.DELETE, path)
                Result.failure(e)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/*/translations/$docId")
            Result.failure(e)
        }
    }

    suspend fun recordLessonAttempt(
        rawLessonId: String,
        lessonTitle: String,
        accuracyScore: Int,
        fluencyScore: Int
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val docId = safeDocId(rawLessonId, "lesson")
            val ref = lessonProgressCol(uid).document(docId)
            val path = "users/$uid/lesson_progress/$docId"
            val nowMs = System.currentTimeMillis().coerceAtLeast(1L)
            val clampedAcc = accuracyScore.coerceIn(0, 100)
            val clampedFlu = fluencyScore.coerceIn(0, 100)
            val safeTitle = lessonTitle.trim().take(200).ifBlank { docId }

            try {
                val snap = ref.get().await()
                if (snap.exists()) {
                    val data = snap.data.orEmpty()
                    val prevAcc = (data["bestAccuracy"] as? Number)?.toInt() ?: 0
                    val prevFlu = (data["bestFluency"] as? Number)?.toInt() ?: 0
                    val prevAttempts = (data["attemptsCount"] as? Number)?.toInt() ?: 0
                    val prevCompleted = (data["completed"] as? Boolean) ?: false
                    ref.update(
                        mapOf(
                            "lessonTitle" to safeTitle,
                            "bestAccuracy" to maxOf(prevAcc, clampedAcc).coerceIn(0, 100),
                            "bestFluency" to maxOf(prevFlu, clampedFlu).coerceIn(0, 100),
                            "attemptsCount" to (prevAttempts + 1).coerceIn(0, 100000),
                            "completed" to (prevCompleted || clampedAcc >= 75),
                            "lastPracticedMs" to nowMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    ref.set(
                        mapOf(
                            "userId" to uid,
                            "lessonId" to docId,
                            "lessonTitle" to safeTitle,
                            "bestAccuracy" to clampedAcc,
                            "bestFluency" to clampedFlu,
                            "attemptsCount" to 1,
                            "completed" to (clampedAcc >= 75),
                            "lastPracticedMs" to nowMs,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, path)
                Result.failure(e)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/*/lesson_progress")
            Result.failure(e)
        }
    }

    suspend fun recordWeakSound(
        soundLabel: String,
        tip: String,
        exampleWord: String
    ): Result<Unit> {
        val cleanLabel = soundLabel.trim().take(160)
        if (cleanLabel.isBlank()) return Result.success(Unit)

        return try {
            val uid = requireUserId()
            val docId = safeDocId(cleanLabel, "sound")
            val ref = weakSoundsCol(uid).document(docId)
            val path = "users/$uid/weak_sounds/$docId"
            val nowMs = System.currentTimeMillis().coerceAtLeast(1L)
            val safeTip = tip.trim().take(1000)
            val safeExample = exampleWord.trim().take(200)

            try {
                val snap = ref.get().await()
                if (snap.exists()) {
                    val data = snap.data.orEmpty()
                    val prevHits = (data["hitCount"] as? Number)?.toInt() ?: 0
                    ref.update(
                        mapOf(
                            "hitCount" to (prevHits + 1).coerceIn(0, 100000),
                            "lastTip" to safeTip,
                            "exampleWord" to safeExample,
                            "updatedMs" to nowMs,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    ref.set(
                        mapOf(
                            "userId" to uid,
                            "soundLabel" to cleanLabel,
                            "hitCount" to 1,
                            "lastTip" to safeTip,
                            "exampleWord" to safeExample,
                            "updatedMs" to nowMs,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, path)
                Result.failure(e)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/*/weak_sounds")
            Result.failure(e)
        }
    }
}
