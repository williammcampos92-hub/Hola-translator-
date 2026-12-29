package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class AvatarStyle(val labelEn: String, val labelEs: String) {
    REALISTIC("Real Person", "Persona Real"),
    HOLOGRAM("Hologram", "Holograma");

    fun localizedLabel(isSpanish: Boolean): String = if (isSpanish) labelEs else labelEn
}

data class FaceLandmarks(
    val leftEyeX: Float,
    val leftEyeY: Float,
    val rightEyeX: Float,
    val rightEyeY: Float,
    val mouthX: Float,
    val mouthY: Float,
    val eyeWidth: Float,
    val eyeHeight: Float,
    val browOffsetY: Float,
    val mouthWidth: Float,
    val skinColor: Color,
    val lipColor: Color,
    val portraitScale: Float = 1f,
    val portraitOffsetY: Float = 0f
)

enum class TeacherAvatar(
    val defaultName: String,
    val roleEn: String,
    val roleEs: String,
    val isMale: Boolean,
    val defaultPitch: Float,
    @DrawableRes val realDrawableRes: Int,
    @DrawableRes val holoDrawableRes: Int,
    val realLandmarks: FaceLandmarks,
    val holoLandmarks: FaceLandmarks
) {
    LUCIA(
        defaultName = "Lucía",
        roleEn = "Spanish Coach",
        roleEs = "Tutora de Español",
        isMale = false,
        defaultPitch = 1.00f,
        realDrawableRes = R.drawable.img_real_sofia,
        holoDrawableRes = R.drawable.img_avatar_sofia,
        realLandmarks = FaceLandmarks(
            leftEyeX = 0.448f,
            leftEyeY = 0.268f,
            rightEyeX = 0.556f,
            rightEyeY = 0.266f,
            mouthX = 0.502f,
            mouthY = 0.372f,
            eyeWidth = 0.058f,
            eyeHeight = 0.024f,
            browOffsetY = 0.044f,
            mouthWidth = 0.114f,
            skinColor = Color(0xFFCDA084),
            lipColor = Color(0xFFA76A5D),
            portraitScale = 1.56f,
            portraitOffsetY = 0.250f
        ),
        holoLandmarks = FaceLandmarks(
            leftEyeX = 0.418f,
            leftEyeY = 0.440f,
            rightEyeX = 0.582f,
            rightEyeY = 0.440f,
            mouthX = 0.498f,
            mouthY = 0.602f,
            eyeWidth = 0.088f,
            eyeHeight = 0.034f,
            browOffsetY = 0.062f,
            mouthWidth = 0.166f,
            skinColor = Color(0xFF0A2442),
            lipColor = Color(0xFF56F0FF)
        )
    ),
    JASON(
        defaultName = "Jason",
        roleEn = "English Coach",
        roleEs = "Tutor de Inglés",
        isMale = true,
        defaultPitch = 0.87f,
        realDrawableRes = R.drawable.img_real_mateo,
        holoDrawableRes = R.drawable.img_avatar_mateo,
        realLandmarks = FaceLandmarks(
            leftEyeX = 0.429f,
            leftEyeY = 0.338f,
            rightEyeX = 0.574f,
            rightEyeY = 0.336f,
            mouthX = 0.502f,
            mouthY = 0.494f,
            eyeWidth = 0.080f,
            eyeHeight = 0.031f,
            browOffsetY = 0.056f,
            mouthWidth = 0.156f,
            skinColor = Color(0xFFD9A68B),
            lipColor = Color(0xFFB47369),
            portraitScale = 1.22f,
            portraitOffsetY = 0.110f
        ),
        holoLandmarks = FaceLandmarks(
            leftEyeX = 0.412f,
            leftEyeY = 0.436f,
            rightEyeX = 0.584f,
            rightEyeY = 0.436f,
            mouthX = 0.499f,
            mouthY = 0.605f,
            eyeWidth = 0.092f,
            eyeHeight = 0.035f,
            browOffsetY = 0.060f,
            mouthWidth = 0.180f,
            skinColor = Color(0xFF0A2442),
            lipColor = Color(0xFF56F0FF)
        )
    ),
    ELARA(
        defaultName = "Elara",
        roleEn = "Warm Guide",
        roleEs = "Guía Cálida",
        isMale = false,
        defaultPitch = 1.03f,
        realDrawableRes = R.drawable.img_real_elara,
        holoDrawableRes = R.drawable.img_elara_portrait,
        realLandmarks = FaceLandmarks(
            leftEyeX = 0.425f,
            leftEyeY = 0.345f,
            rightEyeX = 0.573f,
            rightEyeY = 0.340f,
            mouthX = 0.504f,
            mouthY = 0.495f,
            eyeWidth = 0.080f,
            eyeHeight = 0.032f,
            browOffsetY = 0.056f,
            mouthWidth = 0.140f,
            skinColor = Color(0xFFDDB6A2),
            lipColor = Color(0xFFB37467),
            portraitScale = 1.24f,
            portraitOffsetY = 0.104f
        ),
        holoLandmarks = FaceLandmarks(
            leftEyeX = 0.423f,
            leftEyeY = 0.459f,
            rightEyeX = 0.586f,
            rightEyeY = 0.461f,
            mouthX = 0.502f,
            mouthY = 0.604f,
            eyeWidth = 0.088f,
            eyeHeight = 0.036f,
            browOffsetY = 0.062f,
            mouthWidth = 0.162f,
            skinColor = Color(0xFF0A2442),
            lipColor = Color(0xFF56F0FF)
        )
    ),
    KAI(
        defaultName = "Kai",
        roleEn = "Modern Coach",
        roleEs = "Coach Moderno",
        isMale = true,
        defaultPitch = 0.93f,
        realDrawableRes = R.drawable.img_real_kai,
        holoDrawableRes = R.drawable.img_avatar_kai,
        realLandmarks = FaceLandmarks(
            leftEyeX = 0.424f,
            leftEyeY = 0.345f,
            rightEyeX = 0.574f,
            rightEyeY = 0.345f,
            mouthX = 0.502f,
            mouthY = 0.486f,
            eyeWidth = 0.078f,
            eyeHeight = 0.029f,
            browOffsetY = 0.054f,
            mouthWidth = 0.150f,
            skinColor = Color(0xFFD6A88F),
            lipColor = Color(0xFFA86458),
            portraitScale = 1.22f,
            portraitOffsetY = 0.106f
        ),
        holoLandmarks = FaceLandmarks(
            leftEyeX = 0.418f,
            leftEyeY = 0.436f,
            rightEyeX = 0.580f,
            rightEyeY = 0.436f,
            mouthX = 0.499f,
            mouthY = 0.602f,
            eyeWidth = 0.088f,
            eyeHeight = 0.034f,
            browOffsetY = 0.058f,
            mouthWidth = 0.172f,
            skinColor = Color(0xFF0A2442),
            lipColor = Color(0xFF56F0FF)
        )
    );

    @DrawableRes
    fun drawableFor(style: AvatarStyle): Int = when (style) {
        AvatarStyle.REALISTIC -> realDrawableRes
        AvatarStyle.HOLOGRAM -> holoDrawableRes
    }

    fun landmarksFor(style: AvatarStyle): FaceLandmarks = when (style) {
        AvatarStyle.REALISTIC -> realLandmarks
        AvatarStyle.HOLOGRAM -> holoLandmarks
    }

    fun localizedRole(isSpanish: Boolean): String = if (isSpanish) roleEs else roleEn

    companion object {
        val defaultNames: Set<String> = entries.map { it.defaultName.lowercase() }.toSet()

        fun forCurriculum(languageCode: String): TeacherAvatar =
            if (languageCode.equals("es", ignoreCase = true)) LUCIA else JASON
    }
}
