package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AvatarEmotion
import com.example.ui.theme.HoloPortraitBg
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// Exact normalized coordinates measured from img_elara_portrait.jpg (1024x1024)
private const val LEFT_EYE_X = 0.423f
private const val LEFT_EYE_Y = 0.459f
private const val RIGHT_EYE_X = 0.586f
private const val RIGHT_EYE_Y = 0.461f
private const val MOUTH_X = 0.502f
private const val MOUTH_Y = 0.604f

private data class HoloParticle(
    val angleOffset: Float,
    val radiusFactor: Float,
    val speedFactor: Float,
    val sizeDp: Float,
    val verticalPhase: Float
)

@Composable
fun HolographicAvatar(
    emotion: AvatarEmotion,
    isSpeaking: Boolean,
    isListening: Boolean,
    isThinking: Boolean,
    audioLevel: Float,
    speakingPulse: Int,
    glowIntensity: Float = 0.85f,
    baseGlowOverride: Color? = null,
    avatarSize: Dp = 250.dp,
    modifier: Modifier = Modifier,
    onTap: (() -> Unit)? = null
) {
    // Organic blink state machine with occasional double-blinks
    var blinkTarget by remember { mutableFloatStateOf(0f) }
    var tapSmileBoost by remember { mutableStateOf(false) }
    var mouthOpenTarget by remember { mutableFloatStateOf(0f) }
    var mouthWidthFactor by remember { mutableFloatStateOf(1f) }
    var gazeXTarget by remember { mutableFloatStateOf(0f) }
    var gazeYTarget by remember { mutableFloatStateOf(0f) }
    var tapTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(2700L, 5200L))
            blinkTarget = 1f
            delay(115L)
            blinkTarget = 0f
            if (Random.nextFloat() < 0.22f) {
                delay(140L)
                blinkTarget = 1f
                delay(100L)
                blinkTarget = 0f
            }
        }
    }

    // Subtle human gaze shifts based on emotional/cognitive state
    LaunchedEffect(emotion, isThinking, isListening) {
        if (isThinking) {
            while (true) {
                gazeXTarget = if (Random.nextBoolean()) -0.35f else 0.35f
                gazeYTarget = -0.25f
                delay(Random.nextLong(900L, 1500L))
            }
        } else if (isListening) {
            gazeXTarget = 0f
            gazeYTarget = 0.08f
        } else {
            gazeXTarget = 0f
            gazeYTarget = 0f
            while (true) {
                delay(Random.nextLong(2200L, 4200L))
                gazeXTarget = Random.nextFloat() * 0.22f - 0.11f
                gazeYTarget = Random.nextFloat() * 0.12f - 0.06f
            }
        }
    }

    // Tap smile burst
    LaunchedEffect(tapTick) {
        if (tapTick > 0) {
            tapSmileBoost = true
            delay(1100L)
            tapSmileBoost = false
        }
    }

    // Real-time lip-sync viseme cadence synced to TTS speaking state & word boundaries
    LaunchedEffect(isSpeaking, speakingPulse) {
        if (isSpeaking) {
            while (isSpeaking) {
                // Viseme-inspired open & width rhythm
                val phase = Random.nextInt(5)
                when (phase) {
                    0 -> { mouthOpenTarget = 0.92f; mouthWidthFactor = 0.96f } // AA
                    1 -> { mouthOpenTarget = 0.56f; mouthWidthFactor = 1.12f } // EE
                    2 -> { mouthOpenTarget = 0.78f; mouthWidthFactor = 0.80f } // OH
                    3 -> { mouthOpenTarget = 0.26f; mouthWidthFactor = 1.04f } // Soft consonant
                    else -> { mouthOpenTarget = 0.62f; mouthWidthFactor = 0.92f } // Natural mid vowel
                }
                delay(Random.nextLong(95L, 175L))
            }
        } else {
            mouthOpenTarget = 0f
            mouthWidthFactor = 1f
        }
    }

    // Smooth animated emotion color & facial expression parameters
    val resolvedPrimary = if (emotion == AvatarEmotion.SERENE && baseGlowOverride != null) {
        baseGlowOverride
    } else if (baseGlowOverride != null) {
        lerp(emotion.primaryGlow, baseGlowOverride, 0.25f)
    } else {
        emotion.primaryGlow
    }
    val primaryGlow by animateColorAsState(
        targetValue = resolvedPrimary,
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "primary_glow"
    )
    val secondaryGlow by animateColorAsState(
        targetValue = emotion.secondaryGlow,
        animationSpec = tween(650, easing = FastOutSlowInEasing),
        label = "secondary_glow"
    )
    val blinkAmount by animateFloatAsState(
        targetValue = blinkTarget,
        animationSpec = tween(durationMillis = 85),
        label = "blink"
    )
    val browLift by animateFloatAsState(
        targetValue = emotion.browLift + if (tapSmileBoost) 0.35f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.72f),
        label = "brow_lift"
    )
    val browTilt by animateFloatAsState(
        targetValue = emotion.browTilt,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "brow_tilt"
    )
    val eyeOpenness by animateFloatAsState(
        targetValue = emotion.eyeOpenness,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "eye_open"
    )
    val smileIntensity by animateFloatAsState(
        targetValue = (emotion.smileIntensity + if (tapSmileBoost) 0.45f else 0f).coerceIn(0f, 1.1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "smile"
    )
    val cheekGlow by animateFloatAsState(
        targetValue = (emotion.cheekGlow + if (tapSmileBoost) 0.35f else 0f).coerceIn(0f, 1f),
        animationSpec = tween(420),
        label = "cheek_glow"
    )
    val headTilt by animateFloatAsState(
        targetValue = emotion.headTiltDeg + if (tapSmileBoost) -2.4f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.65f),
        label = "head_tilt"
    )
    val mouthOpen by animateFloatAsState(
        targetValue = mouthOpenTarget,
        animationSpec = tween(durationMillis = 90),
        label = "mouth_open"
    )
    val mouthWidth by animateFloatAsState(
        targetValue = mouthWidthFactor,
        animationSpec = tween(durationMillis = 100),
        label = "mouth_width"
    )
    val gazeX by animateFloatAsState(
        targetValue = gazeXTarget,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "gaze_x"
    )
    val gazeY by animateFloatAsState(
        targetValue = gazeYTarget,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "gaze_y"
    )
    val smoothedAudio by animateFloatAsState(
        targetValue = if (isListening) audioLevel.coerceIn(0.15f, 1f) else if (isSpeaking) (0.38f + mouthOpen * 0.55f) else 0.05f,
        animationSpec = tween(90),
        label = "audio_level"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "holo_loop")
    val breathPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(emotion.pulseSpeedMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "breath_phase"
    )
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isThinking) 5500 else 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )
    val scanlineProgress by infiniteTransition.animateFloat(
        initialValue = -0.15f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scanline"
    )
    val particlePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(7200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particles"
    )

    val particles = remember {
        List(18) { idx ->
            HoloParticle(
                angleOffset = (idx * 360f / 18f) * (PI.toFloat() / 180f),
                radiusFactor = 0.34f + (idx % 4) * 0.055f,
                speedFactor = 0.7f + (idx % 3) * 0.25f,
                sizeDp = 1.6f + (idx % 3) * 0.9f,
                verticalPhase = idx / 18f
            )
        }
    }

    val breathSin = sin(breathPhase)
    val breathCos = cos(breathPhase)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_elara_portrait)
    } else {
        null
    }

    val interactionSource = remember { MutableInteractionSource() }
    val clampedGlow = glowIntensity.coerceIn(0.4f, 1f)

    Box(
        modifier = modifier
            .size(avatarSize)
            .semantics {
                contentDescription = "Elara holographic avatar showing ${emotion.displayLabel} expression"
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button
            ) {
                tapTick += 1
                onTap?.invoke()
            },
        contentAlignment = Alignment.Center
    ) {
        // Layer 1: Atmospheric radial emitter glow, orbiting 3D data rings, and audio waveform halo
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = size.minDimension * 0.44f

            // Volumetric back glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryGlow.copy(alpha = (0.34f + smoothedAudio * 0.22f) * clampedGlow),
                        secondaryGlow.copy(alpha = (0.14f + breathSin * 0.04f) * clampedGlow),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension * 0.52f
                ),
                radius = size.minDimension * 0.52f,
                center = center
            )

            // Audio-reactive outer waveform ring
            drawAudioHaloRing(
                center = center,
                radius = baseRadius * (1.0f + smoothedAudio * 0.06f),
                primaryColor = primaryGlow,
                secondaryColor = secondaryGlow,
                audioLevel = smoothedAudio,
                phase = breathPhase,
                glow = clampedGlow,
                isActive = isSpeaking || isListening || isThinking
            )

            // Tilted 3D-foreshortened orbital ring
            rotate(degrees = -18f + breathSin * 2.5f, pivot = center) {
                drawOval(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            primaryGlow.copy(alpha = 0.6f * clampedGlow),
                            secondaryGlow.copy(alpha = 0.25f * clampedGlow),
                            Color.Transparent
                        ),
                        center = center
                    ),
                    topLeft = Offset(center.x - baseRadius * 1.1f, center.y - baseRadius * 0.3f),
                    size = Size(baseRadius * 2.2f, baseRadius * 0.6f),
                    style = Stroke(width = 1.6.dp.toPx())
                )
            }

            // Orbiting segmented radar arcs (speed up while thinking)
            rotate(degrees = orbitAngle, pivot = center) {
                val arcRadius = baseRadius * 0.92f
                for (i in 0..2) {
                    drawArc(
                        color = primaryGlow.copy(alpha = (if (isThinking) 0.72f else 0.38f) * clampedGlow),
                        startAngle = i * 120f + 12f,
                        sweepAngle = if (isThinking) 58f else 38f,
                        useCenter = false,
                        topLeft = Offset(center.x - arcRadius, center.y - arcRadius),
                        size = Size(arcRadius * 2f, arcRadius * 2f),
                        style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }

        // Layer 2: Floating holographic portrait + mathematically-locked reactive face overlay
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize(0.79f)
                .aspectRatio(1f)
                .graphicsLayer {
                    translationY = breathSin * 5.dp.toPx()
                    rotationZ = headTilt + breathCos * 0.7f
                    rotationY = gazeX * 7f + if (isThinking) breathSin * 4f else 0f
                    rotationX = -gazeY * 5f + if (isSpeaking) mouthOpen * 1.6f else 0f
                    cameraDistance = 12f * density
                }
                .clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            // Base high-detail holographic portrait
            AsyncImage(
                model = R.drawable.img_elara_portrait,
                contentDescription = null,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Reactive facial expression & holographic FX canvas strictly aligned to portrait coordinates
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Emotion chromatic tint wash blended softly over hologram
                if (emotion != AvatarEmotion.SERENE || tapSmileBoost || baseGlowOverride != null) {
                    drawRect(
                        color = primaryGlow.copy(alpha = 0.16f * clampedGlow),
                        blendMode = BlendMode.Screen
                    )
                }

                // Soft feathered edge vignette so the hologram dissolves magically into the chamber
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to Color.Transparent,
                        0.68f to Color.Transparent,
                        0.88f to HoloPortraitBg.copy(alpha = 0.65f),
                        1.0f to HoloPortraitBg.copy(alpha = 0.96f),
                        center = Offset(w / 2f, h / 2f),
                        radius = w * 0.52f
                    ),
                    radius = w * 0.52f,
                    center = Offset(w / 2f, h / 2f)
                )

                // Cheek luminescence (encouraging, happy, proud warmth)
                if (cheekGlow > 0.05f) {
                    val cheekRadius = w * 0.085f
                    val cheekColor = if (emotion == AvatarEmotion.ENCOURAGING || emotion == AvatarEmotion.HAPPY) {
                        secondaryGlow
                    } else {
                        primaryGlow
                    }
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                cheekColor.copy(alpha = cheekGlow * 0.28f * clampedGlow),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.36f, h * 0.535f),
                            radius = cheekRadius
                        ),
                        radius = cheekRadius,
                        center = Offset(w * 0.36f, h * 0.535f),
                        blendMode = BlendMode.Screen
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                cheekColor.copy(alpha = cheekGlow * 0.28f * clampedGlow),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.64f, h * 0.535f),
                            radius = cheekRadius
                        ),
                        radius = cheekRadius,
                        center = Offset(w * 0.64f, h * 0.535f),
                        blendMode = BlendMode.Screen
                    )
                }

                // Articulated Eyes (blink shutters + emotional squint/widen + gaze iris sparkle)
                drawReactiveEye(
                    center = Offset(w * LEFT_EYE_X, h * LEFT_EYE_Y),
                    eyeWidth = w * 0.088f,
                    eyeHeight = h * 0.036f,
                    blinkAmount = blinkAmount,
                    openness = eyeOpenness,
                    smileSquint = smileIntensity * 0.22f,
                    gazeOffset = Offset(gazeX * w * 0.011f, gazeY * h * 0.007f),
                    glowColor = primaryGlow,
                    glow = clampedGlow,
                    isLeft = true
                )
                drawReactiveEye(
                    center = Offset(w * RIGHT_EYE_X, h * RIGHT_EYE_Y),
                    eyeWidth = w * 0.088f,
                    eyeHeight = h * 0.036f,
                    blinkAmount = blinkAmount,
                    openness = eyeOpenness,
                    smileSquint = smileIntensity * 0.22f,
                    gazeOffset = Offset(gazeX * w * 0.011f, gazeY * h * 0.007f),
                    glowColor = primaryGlow,
                    glow = clampedGlow,
                    isLeft = false
                )

                // Articulated Eyebrow glow ribbons (lift, furrow, asymmetrical curiosity, empathy)
                val curiousAsym = if (emotion == AvatarEmotion.CURIOUS) 0.45f else 0f
                drawReactiveBrow(
                    eyeCenter = Offset(w * LEFT_EYE_X, h * LEFT_EYE_Y),
                    width = w * 0.095f,
                    baseOffsetY = h * 0.062f,
                    lift = browLift + curiousAsym,
                    tilt = browTilt,
                    glowColor = primaryGlow,
                    isLeft = true
                )
                drawReactiveBrow(
                    eyeCenter = Offset(w * RIGHT_EYE_X, h * RIGHT_EYE_Y),
                    width = w * 0.095f,
                    baseOffsetY = h * 0.062f,
                    lift = browLift - curiousAsym * 0.2f,
                    tilt = browTilt,
                    glowColor = primaryGlow,
                    isLeft = false
                )

                // Real-time lip-sync mouth cavity & glowing lip contour
                drawReactiveMouth(
                    center = Offset(w * MOUTH_X, h * MOUTH_Y),
                    baseWidth = w * 0.162f,
                    mouthOpen = if (isSpeaking) mouthOpen else 0f,
                    mouthWidthScale = mouthWidth,
                    smileIntensity = smileIntensity,
                    glowColor = primaryGlow,
                    secondaryColor = secondaryGlow,
                    glow = clampedGlow
                )

                // Subtle sweeping horizontal holographic scanline shimmer
                val scanY = scanlineProgress * h
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            primaryGlow.copy(alpha = 0.16f * clampedGlow),
                            Color.Transparent
                        ),
                        startY = scanY - h * 0.06f,
                        endY = scanY + h * 0.06f
                    ),
                    topLeft = Offset(0f, (scanY - h * 0.06f).coerceAtLeast(0f)),
                    size = Size(w, h * 0.12f),
                    blendMode = BlendMode.Screen
                )

                // Fine permanent micro scanlines for authentic hologram texture
                val step = 6.dp.toPx()
                var y = 0f
                while (y < h) {
                    drawLine(
                        color = primaryGlow.copy(alpha = 0.045f * clampedGlow),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1f
                    )
                    y += step
                }
            }
        }

        // Layer 3: Rising floating emitter particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxR = size.minDimension * 0.48f
            particles.forEach { p ->
                val progress = (particlePhase * p.speedFactor + p.verticalPhase) % 1f
                val alpha = sin(progress * PI).toFloat() * 0.7f * clampedGlow
                val x = center.x + cos(p.angleOffset + progress * 0.8f) * (maxR * p.radiusFactor * 2.1f)
                val y = size.height * (0.9f - progress * 0.82f)
                drawCircle(
                    color = primaryGlow.copy(alpha = alpha),
                    radius = p.sizeDp.dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }
    }
}

private fun DrawScope.drawAudioHaloRing(
    center: Offset,
    radius: Float,
    primaryColor: Color,
    secondaryColor: Color,
    audioLevel: Float,
    phase: Float,
    glow: Float,
    isActive: Boolean
) {
    val barCount = 56
    val stepAngle = (2f * PI / barCount).toFloat()
    for (i in 0 until barCount) {
        val angle = i * stepAngle
        val wave = sin(angle * 4f + phase * 2f) * 0.5f + cos(angle * 7f - phase * 1.4f) * 0.5f
        val extra = if (isActive) (audioLevel * 18.dp.toPx() * (0.4f + kotlin.math.abs(wave))) else (2.dp.toPx() + kotlin.math.abs(wave) * 3.dp.toPx())
        val start = Offset(
            center.x + cos(angle) * radius,
            center.y + sin(angle) * radius
        )
        val end = Offset(
            center.x + cos(angle) * (radius + extra),
            center.y + sin(angle) * (radius + extra)
        )
        val color = if (i % 2 == 0) primaryColor else secondaryColor
        drawLine(
            color = color.copy(alpha = (if (isActive) 0.72f else 0.28f) * glow),
            start = start,
            end = end,
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawReactiveEye(
    center: Offset,
    eyeWidth: Float,
    eyeHeight: Float,
    blinkAmount: Float,
    openness: Float,
    smileSquint: Float,
    gazeOffset: Offset,
    glowColor: Color,
    glow: Float,
    isLeft: Boolean
) {
    val effectiveClosure = (blinkAmount + smileSquint * (1f - blinkAmount)).coerceIn(0f, 1f)

    // Eyelid shutter drawn smoothly from top & bottom when blinking/smiling
    if (effectiveClosure > 0.04f) {
        val halfW = eyeWidth * 0.52f
        val topCover = eyeHeight * (0.1f + effectiveClosure * 0.92f)
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF0A2442).copy(alpha = 0.92f),
                    Color(0xFF0F355C).copy(alpha = 0.85f * effectiveClosure),
                    Color.Transparent
                ),
                startY = center.y - eyeHeight * 0.65f,
                endY = center.y + topCover
            ),
            topLeft = Offset(center.x - halfW, center.y - eyeHeight * 0.65f),
            size = Size(halfW * 2f, (topCover + eyeHeight * 0.55f).coerceAtLeast(1f))
        )

        // Glowing closed-lash contour when blinked or happy squint
        val lashPath = Path().apply {
            moveTo(center.x - halfW * 0.85f, center.y + eyeHeight * (if (smileSquint > 0.1f) 0.08f else 0.02f))
            quadraticTo(
                center.x,
                center.y + eyeHeight * (if (blinkAmount > 0.5f) 0.25f else -0.35f),
                center.x + halfW * 0.85f,
                center.y + eyeHeight * (if (smileSquint > 0.1f) 0.08f else 0.02f)
            )
        }
        drawPath(
            path = lashPath,
            color = glowColor.copy(alpha = (0.35f + blinkAmount * 0.6f) * glow),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        )
    }

    // Open-eye luminous iris glint & gaze-tracking pupil catchlight
    val openVisibility = (1f - blinkAmount * 1.3f).coerceIn(0f, 1f)
    if (openVisibility > 0.1f) {
        val pupilCenter = center + gazeOffset
        val irisRadius = eyeHeight * (0.42f * openness.coerceIn(0.85f, 1.25f))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.72f * openVisibility * glow),
                    glowColor.copy(alpha = 0.5f * openVisibility * glow),
                    Color.Transparent
                ),
                center = pupilCenter,
                radius = irisRadius * 1.6f
            ),
            radius = irisRadius * 1.6f,
            center = pupilCenter,
            blendMode = BlendMode.Screen
        )
        // Bright crisp catchlight specular dot
        val catchOffset = if (isLeft) Offset(-irisRadius * 0.28f, -irisRadius * 0.3f) else Offset(irisRadius * 0.22f, -irisRadius * 0.3f)
        drawCircle(
            color = Color.White.copy(alpha = 0.88f * openVisibility),
            radius = irisRadius * 0.28f,
            center = pupilCenter + catchOffset
        )
    }
}

private fun DrawScope.drawReactiveBrow(
    eyeCenter: Offset,
    width: Float,
    baseOffsetY: Float,
    lift: Float,
    tilt: Float,
    glowColor: Color,
    isLeft: Boolean
) {
    val liftPx = lift * baseOffsetY * 0.26f
    val tiltPx = tilt * baseOffsetY * 0.14f
    val halfW = width * 0.5f
    val baseY = eyeCenter.y - baseOffsetY - liftPx

    val innerX = if (isLeft) eyeCenter.x + halfW else eyeCenter.x - halfW
    val outerX = if (isLeft) eyeCenter.x - halfW else eyeCenter.x + halfW
    val innerY = baseY - tiltPx
    val outerY = baseY + tiltPx * 0.65f + baseOffsetY * 0.08f
    val controlY = baseY - baseOffsetY * 0.22f - liftPx * 0.35f

    val browPath = Path().apply {
        moveTo(outerX, outerY)
        quadraticTo(eyeCenter.x, controlY, innerX, innerY)
    }

    drawPath(
        path = browPath,
        color = glowColor.copy(alpha = 0.38f),
        style = Stroke(width = 3.6.dp.toPx(), cap = StrokeCap.Round),
        blendMode = BlendMode.Screen
    )
    drawPath(
        path = browPath,
        color = Color.White.copy(alpha = 0.28f),
        style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round),
        blendMode = BlendMode.Screen
    )
}

private fun DrawScope.drawReactiveMouth(
    center: Offset,
    baseWidth: Float,
    mouthOpen: Float,
    mouthWidthScale: Float,
    smileIntensity: Float,
    glowColor: Color,
    secondaryColor: Color,
    glow: Float
) {
    val w = baseWidth * mouthWidthScale
    val halfW = w * 0.5f
    val cornerLift = smileIntensity * w * 0.075f

    if (mouthOpen > 0.06f) {
        val openH = w * (0.045f + mouthOpen * 0.22f)
        // Dark holographic mouth interior cavity
        val cavityPath = Path().apply {
            moveTo(center.x - halfW * 0.88f, center.y - cornerLift * 0.7f)
            quadraticTo(
                center.x,
                center.y - openH * 0.36f,
                center.x + halfW * 0.88f,
                center.y - cornerLift * 0.7f
            )
            quadraticTo(
                center.x,
                center.y + openH * 1.15f,
                center.x - halfW * 0.88f,
                center.y - cornerLift * 0.7f
            )
            close()
        }
        drawPath(
            path = cavityPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF030B18).copy(alpha = 0.88f),
                    Color(0xFF0D2F57).copy(alpha = 0.72f)
                ),
                startY = center.y - openH * 0.3f,
                endY = center.y + openH
            )
        )

        // Subtle luminous upper tooth shimmer on wider vowels
        if (mouthOpen > 0.28f) {
            drawRoundRect(
                color = Color(0xFFE0FAFF).copy(alpha = (mouthOpen * 0.48f).coerceAtMost(0.42f)),
                topLeft = Offset(center.x - halfW * 0.44f, center.y - openH * 0.10f),
                size = Size(halfW * 0.88f, (openH * 0.32f).coerceAtLeast(1.5f)),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }

        // Glowing lower lip reflection contour
        val lowerLipPath = Path().apply {
            moveTo(center.x - halfW * 0.84f, center.y - cornerLift * 0.6f)
            quadraticTo(
                center.x,
                center.y + openH * 1.24f,
                center.x + halfW * 0.84f,
                center.y - cornerLift * 0.6f
            )
        }
        drawPath(
            path = lowerLipPath,
            color = glowColor.copy(alpha = 0.72f * glow),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            blendMode = BlendMode.Screen
        )
    } else if (smileIntensity > 0.15f) {
        // Warm luminous resting smile arc & lifted corners
        val smilePath = Path().apply {
            moveTo(center.x - halfW * 0.92f, center.y - cornerLift)
            quadraticTo(
                center.x,
                center.y + w * 0.03f + cornerLift * 0.45f,
                center.x + halfW * 0.92f,
                center.y - cornerLift
            )
        }
        drawPath(
            path = smilePath,
            color = lerp(glowColor, secondaryColor, smileIntensity * 0.35f).copy(alpha = (0.28f + smileIntensity * 0.42f) * glow),
            style = Stroke(width = 2.1.dp.toPx(), cap = StrokeCap.Round),
            blendMode = BlendMode.Screen
        )
    }
}
