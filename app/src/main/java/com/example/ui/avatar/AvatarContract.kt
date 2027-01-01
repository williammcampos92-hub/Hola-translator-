package com.example.ui.avatar

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AvatarEmotion
import com.example.model.AvatarStyle
import com.example.model.TeacherAvatar
import com.example.ui.components.HolographicAvatar

/**
 * High-level conversational states exposed to any pluggable talking-avatar renderer
 * (built-in holographic/realistic fallback, future Rive/Live2D, or real-time video avatar).
 */
enum class AvatarExpression {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING,
    ENCOURAGING,
    CORRECTING;

    companion object {
        fun fromEmotion(
            emotion: AvatarEmotion,
            isSpeaking: Boolean = false,
            isListening: Boolean = false,
            isThinking: Boolean = false
        ): AvatarExpression = when {
            isSpeaking -> SPEAKING
            isListening -> LISTENING
            isThinking -> THINKING
            emotion == AvatarEmotion.ENCOURAGING ||
                emotion == AvatarEmotion.HAPPY ||
                emotion == AvatarEmotion.PROUD -> ENCOURAGING
            emotion == AvatarEmotion.CONCERNED -> CORRECTING
            emotion == AvatarEmotion.THINKING -> THINKING
            emotion == AvatarEmotion.LISTENING -> LISTENING
            else -> IDLE
        }
    }
}

/**
 * Lightweight frame-level mouth target driving reactive lip-sync across renderers.
 */
data class LipSyncFrame(
    val openness: Float = 0f,
    val widthFactor: Float = 1f,
    val pulseIndex: Int = 0
)

fun computeLipSyncFrame(
    isSpeaking: Boolean,
    audioLevel: Float,
    speakingPulse: Int
): LipSyncFrame {
    if (!isSpeaking) return LipSyncFrame(openness = 0f, widthFactor = 1f, pulseIndex = speakingPulse)
    val clampedLevel = audioLevel.coerceIn(0f, 1f)
    val pulseMod = if (speakingPulse % 2 == 0) 0.14f else 0.28f
    val openness = (clampedLevel * 0.78f + pulseMod).coerceIn(0.12f, 1f)
    val widthFactor = (0.94f + (speakingPulse % 3) * 0.06f).coerceIn(0.90f, 1.12f)
    return LipSyncFrame(openness = openness, widthFactor = widthFactor, pulseIndex = speakingPulse)
}

/**
 * Renderer-agnostic snapshot describing the active persona and expressive state.
 */
data class AvatarState(
    val persona: TeacherAvatar = TeacherAvatar.defaultPersona,
    val style: AvatarStyle = AvatarStyle.REALISTIC,
    val emotion: AvatarEmotion = AvatarEmotion.SERENE,
    val expression: AvatarExpression = AvatarExpression.fromEmotion(emotion),
    val isSpeaking: Boolean = false,
    val isListening: Boolean = false,
    val isThinking: Boolean = false,
    val audioLevel: Float = 0f,
    val speakingPulse: Int = 0,
    val lipSync: LipSyncFrame = computeLipSyncFrame(isSpeaking, audioLevel, speakingPulse),
    val glowIntensity: Float = 0.85f,
    val baseGlowOverride: Color? = null
)

/**
 * Pluggable renderer contract so future 2D/3D/video talking avatars can be swapped in
 * without changing CoachingStudioScreen, ConverseScreen, or AuthScreen call sites.
 */
interface AvatarRenderer {
    @Composable
    fun Render(
        state: AvatarState,
        avatarSize: Dp,
        modifier: Modifier,
        onTap: (() -> Unit)?
    )
}

/**
 * Default built-in expressive fallback renderer backed by the existing portrait +
 * reactive halo/blink/breathing/lip-sync Compose canvas.
 */
object BuiltInAvatarRenderer : AvatarRenderer {
    @Composable
    override fun Render(
        state: AvatarState,
        avatarSize: Dp,
        modifier: Modifier,
        onTap: (() -> Unit)?
    ) {
        HolographicAvatar(
            emotion = state.emotion,
            isSpeaking = state.isSpeaking,
            isListening = state.isListening,
            isThinking = state.isThinking,
            audioLevel = state.audioLevel,
            speakingPulse = state.speakingPulse,
            glowIntensity = state.glowIntensity,
            baseGlowOverride = state.baseGlowOverride,
            avatarSize = avatarSize,
            avatar = state.persona,
            avatarStyle = state.style,
            modifier = modifier,
            onTap = onTap
        )
    }
}

@Composable
fun PluggableAvatarStage(
    state: AvatarState,
    renderer: AvatarRenderer = BuiltInAvatarRenderer,
    avatarSize: Dp = 250.dp,
    modifier: Modifier = Modifier,
    onTap: (() -> Unit)? = null
) {
    renderer.Render(
        state = state,
        avatarSize = avatarSize,
        modifier = modifier,
        onTap = onTap
    )
}
