package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawVideoCallHalo(
    center: Offset,
    baseRadius: Float,
    accentColor: Color,
    audioLevel: Float,
    phase: Float,
    glow: Float,
    isActive: Boolean
) {
    // Soft ambient studio depth halo behind portrait
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                accentColor.copy(alpha = (if (isActive) 0.28f else 0.14f) * glow + audioLevel * 0.14f),
                accentColor.copy(alpha = 0.05f * glow),
                Color.Transparent
            ),
            center = center,
            radius = size.minDimension * 0.50f
        ),
        radius = size.minDimension * 0.50f,
        center = center
    )

    // Smooth pulsing outer ring when speaking or listening (video-call active-speaker indicator)
    val pulseRadius = baseRadius * (1.0f + audioLevel * 0.055f + sin(phase) * 0.008f)
    drawCircle(
        color = accentColor.copy(alpha = (if (isActive) 0.55f else 0.24f) * glow),
        radius = pulseRadius,
        center = center,
        style = Stroke(width = (if (isActive) 2.4f else 1.4f).dp.toPx())
    )

    if (isActive) {
        val secondaryWaveRadius = baseRadius * (1.04f + audioLevel * 0.095f + cos(phase * 1.4f) * 0.012f)
        drawCircle(
            color = accentColor.copy(alpha = (0.18f + audioLevel * 0.24f) * glow),
            radius = secondaryWaveRadius,
            center = center,
            style = Stroke(width = 1.2.dp.toPx())
        )
    }

    // Fine studio framing rim
    drawCircle(
        color = Color.White.copy(alpha = 0.14f),
        radius = baseRadius * 0.90f,
        center = center,
        style = Stroke(width = 1.dp.toPx())
    )
}

internal fun DrawScope.drawNaturalCheekWarmth(
    leftEye: Offset,
    rightEye: Offset,
    mouth: Offset,
    faceWidth: Float,
    cheekGlow: Float
) {
    if (cheekGlow <= 0.06f) return
    val radius = faceWidth * 0.075f
    val warmBlush = Color(0xFFE58C82)
    val leftCheek = Offset(leftEye.x - faceWidth * 0.015f, (leftEye.y + mouth.y) * 0.52f)
    val rightCheek = Offset(rightEye.x + faceWidth * 0.015f, (rightEye.y + mouth.y) * 0.52f)
    listOf(leftCheek, rightCheek).forEach { center ->
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    warmBlush.copy(alpha = cheekGlow * 0.12f),
                    Color.Transparent
                ),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )
    }
}

internal fun DrawScope.drawNaturalEye(
    center: Offset,
    eyeWidth: Float,
    eyeHeight: Float,
    blinkAmount: Float,
    smileSquint: Float,
    gazeOffset: Offset,
    skinColor: Color
) {
    val lidShadow = lerp(skinColor, Color(0xFF3E261C), 0.34f)
    val lashColor = lerp(skinColor, Color(0xFF1A110E), 0.86f)
    val closure = blinkAmount.coerceIn(0f, 1f)

    // Soft natural corneal catchlight that gently tracks gaze direction
    val openAlpha = (1f - closure * 1.4f).coerceIn(0f, 1f)
    if (openAlpha > 0.12f) {
        val glintCenter = center + gazeOffset + Offset(-eyeWidth * 0.06f, -eyeHeight * 0.14f)
        drawCircle(
            color = Color(0xFFFFF8F0).copy(alpha = 0.28f * openAlpha),
            radius = (eyeHeight * 0.20f).coerceAtLeast(1.2f),
            center = glintCenter
        )
    }

    // Duchenne smile soft lower-lid lift (authentic warmth when smiling/proud)
    if (smileSquint > 0.08f && closure < 0.7f) {
        val liftH = eyeHeight * (0.28f * smileSquint.coerceIn(0f, 1f))
        val lowerLid = Path().apply {
            moveTo(center.x - eyeWidth * 0.48f, center.y + eyeHeight * 0.46f)
            quadraticTo(
                center.x,
                center.y + eyeHeight * 0.46f - liftH,
                center.x + eyeWidth * 0.48f,
                center.y + eyeHeight * 0.46f
            )
            quadraticTo(
                center.x,
                center.y + eyeHeight * 0.78f,
                center.x - eyeWidth * 0.48f,
                center.y + eyeHeight * 0.46f
            )
            close()
        }
        drawPath(
            path = lowerLid,
            color = skinColor.copy(alpha = 0.36f * smileSquint.coerceIn(0f, 1f))
        )
    }

    // Natural skin-toned upper eyelid closing downward during blinks
    if (closure > 0.04f) {
        val halfW = eyeWidth * 0.56f
        val topY = center.y - eyeHeight * 0.68f
        val bottomY = center.y - eyeHeight * 0.32f + eyeHeight * 0.94f * closure

        val lidPath = Path().apply {
            moveTo(center.x - halfW, center.y + eyeHeight * 0.10f * closure)
            quadraticTo(center.x, topY - eyeHeight * 0.22f, center.x + halfW, center.y + eyeHeight * 0.10f * closure)
            quadraticTo(center.x, bottomY + eyeHeight * 0.16f * closure, center.x - halfW, center.y + eyeHeight * 0.10f * closure)
            close()
        }
        drawPath(
            path = lidPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    lidShadow.copy(alpha = (0.42f + closure * 0.52f).coerceAtMost(0.95f)),
                    skinColor.copy(alpha = (0.68f + closure * 0.30f).coerceAtMost(0.98f)),
                    lerp(skinColor, lidShadow, 0.22f).copy(alpha = (0.65f + closure * 0.30f).coerceAtMost(0.95f))
                ),
                startY = topY,
                endY = bottomY + eyeHeight * 0.14f
            )
        )

        // Subtle curved eyelash line tracing the lower rim of the closing lid
        val lashPath = Path().apply {
            moveTo(center.x - halfW * 0.86f, center.y + eyeHeight * 0.06f * closure)
            quadraticTo(
                center.x,
                bottomY + eyeHeight * 0.05f * closure,
                center.x + halfW * 0.86f,
                center.y + eyeHeight * 0.06f * closure
            )
        }
        drawPath(
            path = lashPath,
            color = lashColor.copy(alpha = (0.28f + closure * 0.62f).coerceAtMost(0.88f)),
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
        )

        // Faint natural eyelid crease shadow above closed eye
        if (closure > 0.45f) {
            val creasePath = Path().apply {
                moveTo(center.x - halfW * 0.68f, topY + eyeHeight * 0.18f)
                quadraticTo(
                    center.x,
                    topY + eyeHeight * 0.02f,
                    center.x + halfW * 0.68f,
                    topY + eyeHeight * 0.18f
                )
            }
            drawPath(
                path = creasePath,
                color = lidShadow.copy(alpha = (closure - 0.45f) * 0.48f),
                style = Stroke(width = 0.9.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

internal fun DrawScope.drawNaturalMouth(
    center: Offset,
    baseWidth: Float,
    mouthOpen: Float,
    mouthWidthScale: Float,
    smileIntensity: Float,
    skinColor: Color,
    lipColor: Color
) {
    val w = baseWidth * mouthWidthScale
    val halfW = w * 0.5f
    val cornerLift = smileIntensity * w * 0.045f

    if (mouthOpen > 0.06f) {
        val openH = w * (0.04f + mouthOpen * 0.21f)
        val innerEdgeY = center.y - cornerLift * 0.35f

        // Soft chin/jaw shadow moving downward as the jaw relaxes open
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF1F0D0B).copy(alpha = (mouthOpen * 0.20f).coerceAtMost(0.18f)),
                    Color.Transparent
                ),
                center = Offset(center.x, center.y + openH * 1.48f),
                radius = halfW * 0.95f
            ),
            topLeft = Offset(center.x - halfW * 0.95f, center.y + openH * 0.85f),
            size = Size(halfW * 1.9f, (openH * 1.25f).coerceAtLeast(4f))
        )

        // Subtle warm oral cavity shaped to follow natural lips
        val cavityPath = Path().apply {
            moveTo(center.x - halfW * 0.80f, innerEdgeY)
            quadraticTo(
                center.x,
                center.y - openH * 0.30f,
                center.x + halfW * 0.80f,
                innerEdgeY
            )
            quadraticTo(
                center.x,
                center.y + openH * 1.15f,
                center.x - halfW * 0.80f,
                innerEdgeY
            )
            close()
        }
        drawPath(
            path = cavityPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF1B0A0C).copy(alpha = (0.65f + mouthOpen * 0.30f).coerceAtMost(0.92f)),
                    Color(0xFF3E191E).copy(alpha = (0.58f + mouthOpen * 0.30f).coerceAtMost(0.86f)),
                    Color(0xFF281014).copy(alpha = (0.68f + mouthOpen * 0.26f).coerceAtMost(0.92f))
                ),
                startY = center.y - openH * 0.3f,
                endY = center.y + openH * 1.1f
            )
        )

        // Subtle warm tongue hint on wider vowels (natural muted rose)
        if (mouthOpen > 0.38f) {
            drawOval(
                color = Color(0xFF9C5156).copy(alpha = ((mouthOpen - 0.32f) * 0.48f).coerceAtMost(0.32f)),
                topLeft = Offset(center.x - halfW * 0.38f, center.y + openH * 0.42f),
                size = Size(halfW * 0.76f, (openH * 0.52f).coerceAtLeast(2f))
            )
        }

        // Soft natural ivory upper teeth hint (warm matte, never harsh neon white)
        if (mouthOpen > 0.22f) {
            drawRoundRect(
                color = Color(0xFFEAE1D5).copy(alpha = (mouthOpen * 0.62f).coerceAtMost(0.55f)),
                topLeft = Offset(center.x - halfW * 0.42f, center.y - openH * 0.14f),
                size = Size(halfW * 0.84f, (openH * 0.34f).coerceAtLeast(1.8f)),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }

        // Soft lower lip blend shifted naturally down below the cavity
        val lipHighlight = lerp(lipColor, skinColor, 0.28f)
        val lowerLipPath = Path().apply {
            moveTo(center.x - halfW * 0.74f, innerEdgeY + openH * 0.06f)
            quadraticTo(
                center.x,
                center.y + openH * 1.24f,
                center.x + halfW * 0.74f,
                innerEdgeY + openH * 0.06f
            )
        }
        drawPath(
            path = lowerLipPath,
            color = lipHighlight.copy(alpha = (0.42f + mouthOpen * 0.25f).coerceAtMost(0.68f)),
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
        )
    } else if (smileIntensity > 0.55f) {
        // Subtle warm smile dimple shadow softening at mouth corners during proud/happy states
        val dimpleAlpha = ((smileIntensity - 0.55f) * 0.22f).coerceAtMost(0.11f)
        val cornerColor = lerp(skinColor, Color(0xFF4A251D), 0.55f).copy(alpha = dimpleAlpha)
        drawCircle(
            color = cornerColor,
            radius = halfW * 0.16f,
            center = Offset(center.x - halfW * 0.90f, center.y - cornerLift * 0.6f)
        )
        drawCircle(
            color = cornerColor,
            radius = halfW * 0.16f,
            center = Offset(center.x + halfW * 0.90f, center.y - cornerLift * 0.6f)
        )
    }
}

internal fun DrawScope.drawNaturalPortraitVignette() {
    val w = size.width
    val h = size.height
    drawCircle(
        brush = Brush.radialGradient(
            0.0f to Color.Transparent,
            0.70f to Color.Transparent,
            0.90f to Color(0xFF070F1C).copy(alpha = 0.28f),
            1.0f to Color(0xFF070F1C).copy(alpha = 0.68f),
            center = Offset(w / 2f, h / 2f),
            radius = w * 0.52f
        ),
        radius = w * 0.52f,
        center = Offset(w / 2f, h / 2f)
    )
}
