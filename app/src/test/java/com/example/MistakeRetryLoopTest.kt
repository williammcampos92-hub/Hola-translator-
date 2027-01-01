package com.example

import com.example.data.parsePronunciationEvaluation
import com.example.model.MistakeType
import com.example.model.computeScoreDelta
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MistakeRetryLoopTest {

    @Test
    fun mistakeType_parsesValidAndFallsBackSafely() {
        assertEquals(MistakeType.GRAMMAR, MistakeType.fromAiLabel("grammar"))
        assertEquals(MistakeType.WORD_ORDER, MistakeType.fromAiLabel(" WORD_ORDER "))
        assertEquals(MistakeType.NONE, MistakeType.fromAiLabel("UNKNOWN_LABEL"))
        assertEquals(MistakeType.NONE, MistakeType.fromAiLabel(null))
        assertEquals(MistakeType.NONE, MistakeType.fromAiLabel(""))
    }

    @Test
    fun parsePronunciationEvaluation_readsFullMistakePayload() {
        val json = """
            {
              "accuracyScore": 78,
              "fluencyScore": 82,
              "mistakeType": "GRAMMAR",
              "originalText": "She go to work yesterday",
              "correctedText": "She went to work yesterday",
              "explanation": "Use past tense 'went' for finished actions yesterday.",
              "demonstrationText": "She went to work yesterday.",
              "retryPrompt": "Say 'went' clearly and keep the rhythm smooth.",
              "coachFeedback": "Great flow! One quick verb tense fix.",
              "nextDrillPhrase": "I went to the store yesterday.",
              "nextDrillPhonetic": "ai WENT tu da stor YES-ter-dei",
              "weakSounds": ["Past Tense -ed / Irregular"],
              "emotion": "ENCOURAGING",
              "wordFeedback": [
                {"word": "went", "status": "PRACTICE", "tip": "Use past tense"}
              ]
            }
        """.trimIndent()

        val result = parsePronunciationEvaluation(
            jsonText = json,
            targetPhrase = "She went to work yesterday",
            spokenAttempt = "She go to work yesterday"
        )

        assertEquals(78, result.accuracyScore)
        assertEquals(82, result.fluencyScore)
        assertEquals(MistakeType.GRAMMAR, result.mistakeType)
        assertEquals("She go to work yesterday", result.originalText)
        assertEquals("She went to work yesterday", result.correctedText)
        assertEquals("Use past tense 'went' for finished actions yesterday.", result.explanation)
        assertEquals("She went to work yesterday.", result.demonstrationText)
        assertEquals("Say 'went' clearly and keep the rhythm smooth.", result.retryPrompt)
        assertEquals(1, result.wordFeedback.size)
    }

    @Test
    fun parsePronunciationEvaluation_handlesLegacyPartialPayloadAndClampsScores() {
        val json = """
            {
              "accuracyScore": 145,
              "fluencyScore": -5,
              "coachFeedback": "Nice try!"
            }
        """.trimIndent()

        val result = parsePronunciationEvaluation(
            jsonText = json,
            targetPhrase = "Hello there",
            spokenAttempt = "Helo dere"
        )

        assertEquals(100, result.accuracyScore)
        assertEquals(0, result.fluencyScore)
        assertEquals(MistakeType.NONE, result.mistakeType)
        assertEquals("Helo dere", result.originalText)
        assertEquals("", result.correctedText)
        assertEquals("", result.explanation)
        assertEquals("Hello there", result.demonstrationText)
        assertEquals("", result.retryPrompt)
    }

    @Test
    fun computeScoreDelta_calculatesFirstImprovementAndRegression() {
        assertNull(computeScoreDelta(previousScore = null, currentScore = 70))
        assertEquals(12, computeScoreDelta(previousScore = 70, currentScore = 82))
        assertEquals(-5, computeScoreDelta(previousScore = 80, currentScore = 75))
        assertEquals(0, computeScoreDelta(previousScore = 85, currentScore = 85))
    }
}
