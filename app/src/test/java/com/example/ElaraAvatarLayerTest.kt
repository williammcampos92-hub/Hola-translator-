package com.example

import com.example.model.AvatarEmotion
import com.example.model.GenderPresentation
import com.example.model.TeacherAvatar
import com.example.speech.rankVoiceNameForPresentation
import com.example.ui.avatar.AvatarExpression
import com.example.ui.avatar.computeLipSyncFrame
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ElaraAvatarLayerTest {

    @Test
    fun elaraIsDefaultAndrogynousPersonaWithNeutralVoiceTuning() {
        assertEquals(TeacherAvatar.ELARA, TeacherAvatar.defaultPersona)
        assertEquals(GenderPresentation.ANDROGYNOUS, TeacherAvatar.ELARA.genderPresentation)
        assertTrue(TeacherAvatar.ELARA.defaultPitch in 0.90f..1.00f)
        assertEquals(1.0f, TeacherAvatar.ELARA.defaultSpeechRate, 0.001f)
        assertEquals(
            setOf(TeacherAvatar.ELARA, TeacherAvatar.LUCIA, TeacherAvatar.JASON, TeacherAvatar.KAI),
            TeacherAvatar.entries.toSet()
        )
    }

    @Test
    fun genderPresentationHandlesLegacySerialization() {
        assertEquals(GenderPresentation.MASCULINE, GenderPresentation.fromLegacyIsMale(true))
        assertEquals(GenderPresentation.FEMININE, GenderPresentation.fromLegacyIsMale(false))
        assertEquals(
            GenderPresentation.ANDROGYNOUS,
            GenderPresentation.fromSerialized("androgynous")
        )
        assertEquals(
            GenderPresentation.MASCULINE,
            GenderPresentation.fromSerialized("unknown", fallbackIsMale = true)
        )
        assertEquals(
            GenderPresentation.ANDROGYNOUS,
            GenderPresentation.fromSerialized(null, fallbackIsMale = null)
        )
    }

    @Test
    @Suppress("DEPRECATION")
    fun legacyIsMaleDelegatesToGenderPresentation() {
        assertFalse(TeacherAvatar.ELARA.isMale)
        assertFalse(TeacherAvatar.LUCIA.isMale)
        assertTrue(TeacherAvatar.JASON.isMale)
        assertTrue(TeacherAvatar.KAI.isMale)
    }

    @Test
    fun voiceRankingMatchesPresentation() {
        val neutralRank = rankVoiceNameForPresentation("en-us-neutral-local", GenderPresentation.ANDROGYNOUS)
        val femaleRankForAndro = rankVoiceNameForPresentation("en-us-x-sfg-female", GenderPresentation.ANDROGYNOUS)
        assertTrue(neutralRank > femaleRankForAndro)

        assertTrue(
            rankVoiceNameForPresentation("en-us-x-sfg-female", GenderPresentation.FEMININE) >
                rankVoiceNameForPresentation("en-us-x-sfb-male", GenderPresentation.FEMININE)
        )
        assertTrue(
            rankVoiceNameForPresentation("en-us-x-sfb-male", GenderPresentation.MASCULINE) >
                rankVoiceNameForPresentation("en-us-x-sfg-female", GenderPresentation.MASCULINE)
        )
    }

    @Test
    fun avatarExpressionMapsAllCoreStates() {
        assertEquals(
            AvatarExpression.SPEAKING,
            AvatarExpression.fromEmotion(AvatarEmotion.SERENE, isSpeaking = true)
        )
        assertEquals(
            AvatarExpression.LISTENING,
            AvatarExpression.fromEmotion(AvatarEmotion.SERENE, isListening = true)
        )
        assertEquals(
            AvatarExpression.THINKING,
            AvatarExpression.fromEmotion(AvatarEmotion.SERENE, isThinking = true)
        )
        assertEquals(
            AvatarExpression.ENCOURAGING,
            AvatarExpression.fromEmotion(AvatarEmotion.PROUD)
        )
        assertEquals(
            AvatarExpression.CORRECTING,
            AvatarExpression.fromEmotion(AvatarEmotion.CONCERNED)
        )
        assertEquals(
            AvatarExpression.IDLE,
            AvatarExpression.fromEmotion(AvatarEmotion.SERENE)
        )
    }

    @Test
    fun lipSyncFrameClampsBoundsForSpeakingAndIdle() {
        val idle = computeLipSyncFrame(isSpeaking = false, audioLevel = 0.9f, speakingPulse = 3)
        assertEquals(0f, idle.openness, 0.001f)
        assertEquals(1f, idle.widthFactor, 0.001f)

        val speaking = computeLipSyncFrame(isSpeaking = true, audioLevel = 1.8f, speakingPulse = 1)
        assertTrue(speaking.openness in 0.12f..1.0f)
        assertTrue(speaking.widthFactor in 0.90f..1.12f)
    }
}
