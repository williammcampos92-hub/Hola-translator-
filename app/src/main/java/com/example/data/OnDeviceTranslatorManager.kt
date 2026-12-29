package com.example.data

import android.util.Log
import com.example.model.SupportedLanguage
import com.example.model.findLanguage
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.languageid.LanguageIdentifier
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private const val TAG = "OnDeviceTranslator"

sealed interface OfflineModelStatus {
    data object Idle : OfflineModelStatus
    data class Downloading(val pairLabel: String) : OfflineModelStatus
    data class Ready(val pairLabel: String) : OfflineModelStatus
    data class Unavailable(val reason: String) : OfflineModelStatus
}

data class InstantTranslationResult(
    val translatedText: String,
    val sourceLanguage: String,
    val targetLanguage: String
)

/**
 * Manages Google ML Kit on-device language identification and zero-network translation packs.
 * Runs locally on the device chip for millisecond instant captions and offline fallback.
 */
class OnDeviceTranslatorManager {

    private val modelManager = RemoteModelManager.getInstance()
    private val languageIdentifier: LanguageIdentifier = LanguageIdentification.getClient()
    private val translatorCache = mutableMapOf<String, Translator>()
    private val downloadedCodes = mutableSetOf<String>()

    private val _modelStatus = MutableStateFlow<OfflineModelStatus>(OfflineModelStatus.Idle)
    val modelStatus: StateFlow<OfflineModelStatus> = _modelStatus.asStateFlow()

    private fun toMlKitCode(code: String): String? = when (code.lowercase()) {
        "en" -> TranslateLanguage.ENGLISH
        "es" -> TranslateLanguage.SPANISH
        "pt" -> TranslateLanguage.PORTUGUESE
        "fr" -> TranslateLanguage.FRENCH
        "de" -> TranslateLanguage.GERMAN
        "it" -> TranslateLanguage.ITALIAN
        "ja" -> TranslateLanguage.JAPANESE
        "ko" -> TranslateLanguage.KOREAN
        "zh" -> TranslateLanguage.CHINESE
        "hi" -> TranslateLanguage.HINDI
        "ar" -> TranslateLanguage.ARABIC
        else -> null
    }

    private fun getOrCreateTranslator(srcMl: String, tgtMl: String): Translator {
        val key = "${srcMl}_$tgtMl"
        return translatorCache.getOrPut(key) {
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(srcMl)
                .setTargetLanguage(tgtMl)
                .build()
            Translation.getClient(options)
        }
    }

    suspend fun isPairDownloaded(sourceCode: String, targetCode: String): Boolean {
        val src = toMlKitCode(sourceCode) ?: return false
        val tgt = toMlKitCode(targetCode) ?: return false
        if (src in downloadedCodes && tgt in downloadedCodes) return true
        return try {
            val models = suspendCancellableCoroutine<Set<TranslateRemoteModel>> { cont ->
                modelManager.getDownloadedModels(TranslateRemoteModel::class.java)
                    .addOnSuccessListener { cont.resume(it) }
                    .addOnFailureListener { cont.resumeWithException(it) }
            }
            val codes = models.map { it.language }.toSet()
            downloadedCodes.clear()
            downloadedCodes.addAll(codes)
            src in codes && tgt in codes
        } catch (e: Exception) {
            Log.w(TAG, "Failed checking downloaded ML Kit models", e)
            false
        }
    }

    suspend fun ensurePairDownloaded(sourceLang: SupportedLanguage, targetLang: SupportedLanguage): Boolean {
        val src = toMlKitCode(sourceLang.code) ?: run {
            _modelStatus.value = OfflineModelStatus.Unavailable("Language pack not available")
            return false
        }
        val tgt = toMlKitCode(targetLang.code) ?: run {
            _modelStatus.value = OfflineModelStatus.Unavailable("Language pack not available")
            return false
        }
        val label = "${sourceLang.name} ↔ ${targetLang.name}"

        if (isPairDownloaded(sourceLang.code, targetLang.code)) {
            _modelStatus.value = OfflineModelStatus.Ready(label)
            return true
        }

        _modelStatus.value = OfflineModelStatus.Downloading(label)
        return try {
            val translator = getOrCreateTranslator(src, tgt)
            val conditions = DownloadConditions.Builder().build()
            suspendCancellableCoroutine { cont ->
                translator.downloadModelIfNeeded(conditions)
                    .addOnSuccessListener { cont.resume(Unit) }
                    .addOnFailureListener { cont.resumeWithException(it) }
            }
            downloadedCodes.add(src)
            downloadedCodes.add(tgt)
            _modelStatus.value = OfflineModelStatus.Ready(label)
            true
        } catch (e: Exception) {
            Log.w(TAG, "Offline model download failed for $label", e)
            _modelStatus.value = OfflineModelStatus.Unavailable("Offline pack download needs internet once.")
            false
        }
    }

    suspend fun detectLanguageCode(text: String): String? {
        if (text.trim().length < 2) return null
        return try {
            val tag = suspendCancellableCoroutine<String> { cont ->
                languageIdentifier.identifyLanguage(text)
                    .addOnSuccessListener { cont.resume(it) }
                    .addOnFailureListener { cont.resumeWithException(it) }
            }
            if (tag == "und") null else tag.substringBefore("-").lowercase()
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Performs zero-network on-device translation if the language pack is already downloaded.
     * Returns null cleanly if not cached locally so callers can fall back to Gemini immediately.
     */
    suspend fun translateIfCached(
        text: String,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage,
        twoWayAutoDetect: Boolean
    ): InstantTranslationResult? {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return null
        if (!isPairDownloaded(sourceLang.code, targetLang.code)) return null

        val detectedCode = if (twoWayAutoDetect) detectLanguageCode(cleaned) else null
        val (effectiveSource, effectiveTarget) = if (
            detectedCode != null && detectedCode.equals(targetLang.code, ignoreCase = true)
        ) {
            targetLang to sourceLang
        } else if (detectedCode != null && !detectedCode.equals(sourceLang.code, ignoreCase = true) && toMlKitCode(detectedCode) != null) {
            findLanguage(detectedCode) to sourceLang
        } else {
            sourceLang to targetLang
        }

        val srcMl = toMlKitCode(effectiveSource.code) ?: return null
        val tgtMl = toMlKitCode(effectiveTarget.code) ?: return null
        if (srcMl == tgtMl) return null
        if (!isPairDownloaded(effectiveSource.code, effectiveTarget.code)) return null

        return try {
            val translator = getOrCreateTranslator(srcMl, tgtMl)
            val output = suspendCancellableCoroutine<String> { cont ->
                translator.translate(cleaned)
                    .addOnSuccessListener { cont.resume(it) }
                    .addOnFailureListener { cont.resumeWithException(it) }
            }
            InstantTranslationResult(
                translatedText = output,
                sourceLanguage = effectiveSource.name,
                targetLanguage = effectiveTarget.name
            )
        } catch (e: Exception) {
            Log.w(TAG, "On-device instant translation failed", e)
            null
        }
    }

    fun release() {
        try {
            languageIdentifier.close()
        } catch (_: Exception) {
        }
        translatorCache.values.forEach {
            try {
                it.close()
            } catch (_: Exception) {
            }
        }
        translatorCache.clear()
    }
}
