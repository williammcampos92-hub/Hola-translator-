package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.LocalElaraStrings
import com.example.ui.theme.ChamberNavy
import com.example.ui.theme.EmotionGentleCoral
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.StatusPractice
import com.example.ui.theme.StatusStrong
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import kotlin.math.PI
import kotlin.math.sin

enum class MouthMotionType(
    val badgeEn: String,
    val badgeEs: String,
    val lipLabelEn: String,
    val lipLabelEs: String,
    val stepCueEn: String,
    val stepCueEs: String,
    val jawOpen: Float,          // 0.15f closed .. 1.0f wide open
    val lipRound: Float,         // -1f spread smile .. 0f neutral .. 1f tight rounded
    val tongueTipX: Float,       // 0f front/teeth .. 1f back
    val tongueTipY: Float,       // 0f high/roof .. 1f low/floor
    val tongueBodyArch: Float,   // 0f flat .. 1f high arch
    val hasAirflow: Boolean,
    val isVoiced: Boolean,
    val isGlide: Boolean = false
) {
    TH_SOUND(
        badgeEn = "TH /θ/ /ð/",
        badgeEs = "TH /θ/ /ð/",
        lipLabelEn = "Parted",
        lipLabelEs = "Entreabiertos",
        stepCueEn = "1. Slide tongue tip lightly between teeth  →  2. Blow steady air (add soft hum for 'the/this').",
        stepCueEs = "1. Desliza la punta de la lengua entre los dientes  →  2. Sopla aire constante (vibra suavemente en 'the/this').",
        jawOpen = 0.32f,
        lipRound = -0.1f,
        tongueTipX = 0.04f,
        tongueTipY = 0.44f,
        tongueBodyArch = 0.35f,
        hasAirflow = true,
        isVoiced = true
    ),
    R_SOUND(
        badgeEn = "English R /ɹ/",
        badgeEs = "R Inglesa /ɹ/",
        lipLabelEn = "Softly Round",
        lipLabelEs = "Redondos",
        stepCueEn = "1. Round lips slightly  →  2. Curl tongue tip back WITHOUT touching the roof of your mouth.",
        stepCueEs = "1. Redondea labios levemente  →  2. Curva la punta hacia atrás SIN tocar el paladar.",
        jawOpen = 0.38f,
        lipRound = 0.6f,
        tongueTipX = 0.56f,
        tongueTipY = 0.30f,
        tongueBodyArch = 0.55f,
        hasAirflow = false,
        isVoiced = true
    ),
    L_SOUND(
        badgeEn = "Clear L /l/",
        badgeEs = "L Clara /l/",
        lipLabelEn = "Relaxed",
        lipLabelEs = "Relajados",
        stepCueEn = "1. Lift tongue tip firmly to the ridge behind upper teeth  →  2. Let voice flow around both sides.",
        stepCueEs = "1. Apoya la punta firme detrás de los dientes superiores  →  2. Deja salir la voz por los lados.",
        jawOpen = 0.44f,
        lipRound = 0f,
        tongueTipX = 0.24f,
        tongueTipY = 0.14f,
        tongueBodyArch = 0.25f,
        hasAirflow = false,
        isVoiced = true
    ),
    SH_CH(
        badgeEn = "SH /ʃ/ & CH /tʃ/",
        badgeEs = "SH /ʃ/ y CH /tʃ/",
        lipLabelEn = "Flared Round",
        lipLabelEs = "Proyectados",
        stepCueEn = "1. Push lips forward gently  →  2. Keep steady hiss for SH, or tap tongue first for crisp CH.",
        stepCueEs = "1. Empuja labios adelante  →  2. Sostén aire suave en SH, o corta seco arriba para CH.",
        jawOpen = 0.28f,
        lipRound = 0.85f,
        tongueTipX = 0.38f,
        tongueTipY = 0.22f,
        tongueBodyArch = 0.65f,
        hasAirflow = true,
        isVoiced = false
    ),
    SHORT_A(
        badgeEn = "Short A /æ/ (cat)",
        badgeEs = "A Corta /æ/ (cat)",
        lipLabelEn = "Wide Spread",
        lipLabelEs = "Abiertos",
        stepCueEn = "1. Drop your jaw wider than Spanish 'a'  →  2. Pull lip corners slightly back with tongue low & forward.",
        stepCueEs = "1. Abre la mandíbula más que la 'a' española  →  2. Lleva comisuras atrás con lengua baja y adelante.",
        jawOpen = 0.90f,
        lipRound = -0.65f,
        tongueTipX = 0.22f,
        tongueTipY = 0.82f,
        tongueBodyArch = 0.18f,
        hasAirflow = false,
        isVoiced = true
    ),
    SHORT_I(
        badgeEn = "Short I /ɪ/ (ship)",
        badgeEs = "I Corta /ɪ/ (ship)",
        lipLabelEn = "Un-smiled",
        lipLabelEs = "Relajados",
        stepCueEn = "1. Relax your cheeks (no smile!)  →  2. Drop tongue slightly lower than Spanish 'i' for a quick pulse.",
        stepCueEs = "1. Relaja las mejillas (¡sin sonreír!)  →  2. Baja un poco la lengua vs. 'i' española en un toque corto.",
        jawOpen = 0.45f,
        lipRound = -0.15f,
        tongueTipX = 0.30f,
        tongueTipY = 0.44f,
        tongueBodyArch = 0.62f,
        hasAirflow = false,
        isVoiced = true
    ),
    LONG_EE(
        badgeEn = "Long EE /iː/ (sheep)",
        badgeEs = "EE Larga /iː/ (sheep)",
        lipLabelEn = "Bright Smile",
        lipLabelEs = "Sonrisa",
        stepCueEn = "1. Spread lips into a gentle smile  →  2. Raise front tongue high and hold cleanly like Spanish 'sí'.",
        stepCueEs = "1. Estira labios en sonrisa suave  →  2. Eleva el frente de la lengua y sostén como 'sí'.",
        jawOpen = 0.24f,
        lipRound = -0.90f,
        tongueTipX = 0.22f,
        tongueTipY = 0.26f,
        tongueBodyArch = 0.88f,
        hasAirflow = false,
        isVoiced = true
    ),
    SOFT_OO(
        badgeEn = "Soft OO /ʊ/ (book)",
        badgeEs = "OO Suave /ʊ/ (book)",
        lipLabelEn = "Loose Round",
        lipLabelEs = "Sueltos",
        stepCueEn = "1. Keep lips loosely rounded (not tight)  →  2. Quick relaxed back tongue pulse for 'book/good/look'.",
        stepCueEs = "1. Redondea labios sin apretar  →  2. Da un pulso rápido y relajado atrás para 'book/good/look'.",
        jawOpen = 0.42f,
        lipRound = 0.50f,
        tongueTipX = 0.58f,
        tongueTipY = 0.48f,
        tongueBodyArch = 0.64f,
        hasAirflow = false,
        isVoiced = true
    ),
    GLIDE_O(
        badgeEn = "Glide O /oʊ/ (go)",
        badgeEs = "O Deslizada /oʊ/ (go)",
        lipLabelEn = "Open → Round",
        lipLabelEs = "Abre → Cierra",
        stepCueEn = "1. Start with relaxed open 'o'  →  2. Smoothly round lips smaller at the end to glide into 'u'.",
        stepCueEs = "1. Inicia con 'o' abierta y relajada  →  2. Redondea suavemente los labios al final hacia una 'u'.",
        jawOpen = 0.62f,
        lipRound = 0.90f,
        tongueTipX = 0.54f,
        tongueTipY = 0.52f,
        tongueBodyArch = 0.58f,
        hasAirflow = false,
        isVoiced = true,
        isGlide = true
    ),
    S_CLUSTER(
        badgeEn = "S-Cluster (school)",
        badgeEs = "Grupo S (school)",
        lipLabelEn = "Narrow Teeth",
        lipLabelEs = "Dientes Cerca",
        stepCueEn = "1. Bring teeth nearly closed and hiss 'ssss-'  →  2. Jump straight into p/k/t with NO extra 'e' before S.",
        stepCueEs = "1. Junta casi los dientes y sisea 'ssss-'  →  2. Salta directo a p/k/t SIN meter 'e' antes de la S.",
        jawOpen = 0.22f,
        lipRound = -0.35f,
        tongueTipX = 0.20f,
        tongueTipY = 0.22f,
        tongueBodyArch = 0.40f,
        hasAirflow = true,
        isVoiced = false
    ),
    STRESS_RHYTHM(
        badgeEn = "Jaw & Cadence",
        badgeEs = "Mandíbula y Ritmo",
        lipLabelEn = "Open → Land",
        lipLabelEs = "Abre → Cierra",
        stepCueEn = "1. Open cleanly on stressed key words  →  2. Pause briefly and drop your pitch smoothly to finish.",
        stepCueEs = "1. Abre con claridad en palabras clave  →  2. Pausa breve y baja el tono con calma al terminar.",
        jawOpen = 0.72f,
        lipRound = 0.05f,
        tongueTipX = 0.34f,
        tongueTipY = 0.62f,
        tongueBodyArch = 0.32f,
        hasAirflow = false,
        isVoiced = true,
        isGlide = true
    )
}

data class MouthMotionTarget(
    val label: String,
    val sampleWord: String,
    val motionType: MouthMotionType
)

object ArticulationMapper {

    fun classify(rawText: String): MouthMotionType {
        val t = rawText.lowercase()
        return when {
            t.contains("th") || t.contains("θ") || t.contains("ð") -> MouthMotionType.TH_SOUND
            t.contains("sh") || t.contains("ch") || t.contains("ʃ") || t.contains("tʃ") -> MouthMotionType.SH_CH
            t.contains("s-cluster") || t.contains("school") || t.contains("stop") || t.contains("station") || t.contains("speak") -> MouthMotionType.S_CLUSTER
            t.contains("/æ/") || t.contains("short a") || t.contains("cat") || t.contains("bad") || t.contains("habit") -> MouthMotionType.SHORT_A
            t.contains("/iː/") || t.contains("sheep") || t.contains("seat") || t.contains("long ee") || t.contains("leave") -> MouthMotionType.LONG_EE
            t.contains("/ɪ/") || t.contains("short i") || t.contains("ship") || t.contains("sit") || t.contains("bit") -> MouthMotionType.SHORT_I
            t.contains("/ʊ/") || t.contains("book") || t.contains("good") || t.contains("look") || t.contains("pull") -> MouthMotionType.SOFT_OO
            t.contains("/oʊ/") || t.contains("glide") || t.contains("home") || t.contains("hope") || t.contains("slow") -> MouthMotionType.GLIDE_O
            t.contains("r vs l") || t.contains("curl") || t.contains("/ɹ/") || t.contains("river") || t.contains("red") || t.contains("really") -> MouthMotionType.R_SOUND
            t.contains("clear l") || t.contains("light") || t.contains("lovely") -> MouthMotionType.L_SOUND
            else -> MouthMotionType.STRESS_RHYTHM
        }
    }

    fun buildTargets(
        weakSounds: List<String>,
        flaggedWords: List<Pair<String, String>>, // (word, tip)
        fallbackFocusSound: String,
        fallbackWord: String
    ): List<MouthMotionTarget> {
        val results = mutableListOf<MouthMotionTarget>()
        val seenTypes = mutableSetOf<MouthMotionType>()

        weakSounds.forEach { sound ->
            val type = classify(sound)
            if (seenTypes.add(type)) {
                val matchedWord = flaggedWords.firstOrNull { (w, tip) ->
                    classify("$w $tip") == type
                }?.first ?: fallbackWord
                results.add(MouthMotionTarget(label = sound, sampleWord = matchedWord, motionType = type))
            }
        }

        flaggedWords.forEach { (word, tip) ->
            val type = classify("$word $tip")
            if (seenTypes.add(type)) {
                results.add(MouthMotionTarget(label = word, sampleWord = word, motionType = type))
            }
        }

        if (results.isEmpty()) {
            val type = classify("$fallbackFocusSound $fallbackWord")
            results.add(
                MouthMotionTarget(
                    label = fallbackFocusSound.ifBlank { fallbackWord },
                    sampleWord = fallbackWord,
                    motionType = type
                )
            )
        }
        return results.take(4)
    }
}

@Composable
fun MouthMotionCoachCard(
    targets: List<MouthMotionTarget>,
    accentColor: Color,
    onSpeakSlow: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (targets.isEmpty()) return
    val strings = LocalElaraStrings.current
    val isSpanish = strings.isSpanish

    var selectedIdx by remember(targets) { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(true) }
    var slowMo by remember { mutableStateOf(true) }

    val activeTarget = targets.getOrElse(selectedIdx) { targets.first() }
    val profile = activeTarget.motionType

    val infiniteTransition = rememberInfiniteTransition(label = "mouth_motion")
    val animPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (slowMo) 2600 else 1350,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    // Smooth eased articulation curve: rest (0) -> hold target (1) -> release (0)
    val effectivePhase = if (isPlaying) animPhase else 0.45f
    val motionProgress = when {
        effectivePhase < 0.30f -> effectivePhase / 0.30f
        effectivePhase < 0.72f -> 1f
        else -> (1f - effectivePhase) / 0.28f
    }.coerceIn(0f, 1f)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ChamberNavy.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("mouth_motion_coach_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isSpanish) "GUÍA ANIMADA DE BOCA Y LENGUA" else "ANIMATED MOUTH & TONGUE COACH",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor
                    )
                    Text(
                        text = if (isSpanish) {
                            "Mira cómo mover labios, mandíbula y lengua"
                        } else {
                            "Slow-motion movement guide for this sound"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (profile.isVoiced) StatusStrong.copy(alpha = 0.16f) else EmotionGentleCoral.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = if (profile.isVoiced) {
                            if (isSpanish) "Sonora" else "Voiced"
                        } else {
                            if (isSpanish) "Aire" else "Unvoiced"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (profile.isVoiced) StatusStrong else EmotionGentleCoral,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Switch chips when multiple sounds/words are flagged
            if (targets.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    targets.forEachIndexed { idx, target ->
                        FilterChip(
                            selected = idx == selectedIdx,
                            onClick = { selectedIdx = idx },
                            label = { Text(target.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accentColor.copy(alpha = 0.24f),
                                selectedLabelColor = accentColor,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = idx == selectedIdx,
                                borderColor = GlassBorderSubtle,
                                selectedBorderColor = accentColor
                            )
                        )
                    }
                }
            }

            // Side-profile + Front-lip dual animated stage
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1.7f)
                        .height(148.dp)
                        .background(VoidBlack.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                        .padding(6.dp)
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawSagittalMouth(
                            profile = profile,
                            progress = motionProgress,
                            rawPhase = effectivePhase,
                            accent = accentColor
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ChamberNavy.copy(alpha = 0.85f),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = if (isSpanish) profile.badgeEs else profile.badgeEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (activeTarget.sampleWord.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = accentColor.copy(alpha = 0.16f),
                            modifier = Modifier.align(Alignment.BottomEnd)
                        ) {
                            Text(
                                text = "\"${activeTarget.sampleWord}\"",
                                style = MaterialTheme.typography.labelSmall,
                                color = accentColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                // Front Lip Shape Indicator
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(148.dp)
                        .background(VoidBlack.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isSpanish) "LABIOS" else "LIP SHAPE",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(74.dp)
                    ) {
                        drawFrontLips(
                            profile = profile,
                            progress = motionProgress,
                            accent = accentColor
                        )
                    }
                    Text(
                        text = if (isSpanish) profile.lipLabelEs else profile.lipLabelEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor
                    )
                }
            }

            // Step-by-step cue
            Text(
                text = if (isSpanish) profile.stepCueEs else profile.stepCueEn,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary
            )

            // Playback controls: Play/Pause, 0.5x Slow-Mo, Hear Word
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { isPlaying = !isPlaying },
                    border = BorderStroke(1.dp, GlassBorderSubtle),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isPlaying) (if (isSpanish) "Pausa" else "Pause") else (if (isSpanish) "Reproducir" else "Play"),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary
                    )
                }
                OutlinedButton(
                    onClick = { slowMo = !slowMo },
                    border = BorderStroke(1.dp, if (slowMo) accentColor else GlassBorderSubtle),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (slowMo) accentColor.copy(alpha = 0.16f) else Color.Transparent
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.SlowMotionVideo,
                        contentDescription = null,
                        tint = if (slowMo) accentColor else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (slowMo) "0.5x" else "1.0x",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (slowMo) accentColor else TextPrimary
                    )
                }
                OutlinedButton(
                    onClick = { onSpeakSlow(activeTarget.sampleWord.ifBlank { activeTarget.label }) },
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Hear sound slowly",
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isSpanish) "Oír" else "Hear",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawSagittalMouth(
    profile: MouthMotionType,
    progress: Float,
    rawPhase: Float,
    accent: Color
) {
    val w = size.width
    val h = size.height

    val activeJaw = lerpF(0.22f, profile.jawOpen, progress)
    val activeRound = if (profile.isGlide) lerpF(0.10f, profile.lipRound, progress) else lerpF(0f, profile.lipRound, progress)
    val tipXFrac = lerpF(0.32f, profile.tongueTipX, progress)
    val tipYFrac = lerpF(0.66f, profile.tongueTipY, progress)
    val archFrac = lerpF(0.25f, profile.tongueBodyArch, progress)

    val lipBaseX = w * 0.16f - (activeRound.coerceAtLeast(0f) * w * 0.04f)
    val upperLipY = h * 0.40f - activeJaw * h * 0.05f
    val lowerLipY = h * 0.48f + activeJaw * h * 0.25f

    // Soft oral cavity backdrop
    val cavity = Path().apply {
        moveTo(lipBaseX, upperLipY + 4f)
        quadraticTo(w * 0.42f, h * 0.18f, w * 0.78f, h * 0.30f)
        lineTo(w * 0.84f, h * 0.88f)
        lineTo(w * 0.62f, h * 0.88f)
        quadraticTo(w * 0.44f, lowerLipY + h * 0.12f, lipBaseX, lowerLipY)
        close()
    }
    drawPath(
        path = cavity,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF14273D), Color(0xFF0A1422))
        )
    )

    // Upper palate & alveolar ridge
    val palate = Path().apply {
        moveTo(lipBaseX, upperLipY)
        quadraticTo(w * 0.27f, h * 0.28f, w * 0.36f, h * 0.28f)
        quadraticTo(w * 0.56f, h * 0.19f, w * 0.76f, h * 0.32f)
        quadraticTo(w * 0.82f, h * 0.38f, w * 0.83f, h * 0.52f)
    }
    drawPath(
        path = palate,
        color = HoloCyan.copy(alpha = 0.75f),
        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Upper teeth
    drawRoundRect(
        color = Color(0xFFEAF7FF),
        topLeft = Offset(lipBaseX + w * 0.07f, upperLipY + 2f),
        size = Size(w * 0.06f, h * 0.13f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f, 5f)
    )
    // Lower teeth (move down with jaw)
    drawRoundRect(
        color = Color(0xFFD2EAF8),
        topLeft = Offset(lipBaseX + w * 0.07f, lowerLipY - h * 0.13f),
        size = Size(w * 0.055f, h * 0.12f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f, 5f)
    )

    // Animated flexible tongue
    val tongueTipX = w * (0.14f + tipXFrac * 0.52f)
    val tongueTipY = h * (0.28f + tipYFrac * 0.48f)
    val tongueArchY = h * (0.72f - archFrac * 0.44f)
    val tonguePath = Path().apply {
        moveTo(w * 0.78f, h * 0.88f)
        quadraticTo(w * 0.76f, h * 0.62f, w * 0.56f, tongueArchY)
        quadraticTo(w * 0.38f, tongueArchY, tongueTipX, tongueTipY)
        quadraticTo(tongueTipX + w * 0.03f, lowerLipY + h * 0.04f, w * 0.46f, h * 0.86f)
        close()
    }
    drawPath(
        path = tonguePath,
        brush = Brush.linearGradient(
            colors = listOf(EmotionGentleCoral.copy(alpha = 0.85f), Color(0xFF9C3D58).copy(alpha = 0.78f))
        )
    )
    drawPath(
        path = tonguePath,
        color = Color(0xFFFFB4C2),
        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Tongue tip marker dot
    drawCircle(
        color = StatusPractice,
        radius = 4.dp.toPx(),
        center = Offset(tongueTipX, tongueTipY)
    )

    // Upper & lower lips profile
    drawCircle(
        color = accent,
        radius = 5.5.dp.toPx(),
        center = Offset(lipBaseX, upperLipY)
    )
    drawCircle(
        color = accent,
        radius = 5.5.dp.toPx(),
        center = Offset(lipBaseX, lowerLipY)
    )

    // Animated airflow lines exiting mouth
    if (profile.hasAirflow) {
        val midY = (upperLipY + lowerLipY) / 2f
        repeat(3) { idx ->
            val drift = ((rawPhase * 2f + idx * 0.33f) % 1f)
            val startX = lipBaseX - drift * w * 0.14f
            val yOff = (idx - 1) * 7.dp.toPx()
            drawLine(
                color = HoloCyan.copy(alpha = (1f - drift) * 0.85f),
                start = Offset(startX, midY + yOff),
                end = Offset(startX - 10.dp.toPx(), midY + yOff + (idx - 1) * 2f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }

    // Throat voicing wave pulse when sound is voiced
    if (profile.isVoiced) {
        val pulse = (sin(rawPhase * PI * 8.0).toFloat() * 0.5f + 0.5f)
        val throatCenter = Offset(w * 0.79f, h * 0.80f)
        drawCircle(
            color = StatusStrong.copy(alpha = 0.25f + pulse * 0.45f),
            radius = (5f + pulse * 5f).dp.toPx(),
            center = throatCenter,
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

private fun DrawScope.drawFrontLips(
    profile: MouthMotionType,
    progress: Float,
    accent: Color
) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val activeJaw = lerpF(0.22f, profile.jawOpen, progress)
    val activeRound = if (profile.isGlide) lerpF(0.05f, profile.lipRound, progress) else lerpF(0f, profile.lipRound, progress)

    val mouthWidth = size.width * (0.58f - activeRound * 0.20f)
    val mouthHeight = size.height * (0.16f + activeJaw * 0.46f)

    // Dark interior
    drawOval(
        color = Color(0xFF0A1422),
        topLeft = Offset(cx - mouthWidth / 2f, cy - mouthHeight / 2f),
        size = Size(mouthWidth, mouthHeight)
    )
    // Subtle tooth bar when slightly open
    if (mouthHeight > 12f) {
        drawRoundRect(
            color = Color(0xFFEAF7FF).copy(alpha = 0.8f),
            topLeft = Offset(cx - mouthWidth * 0.30f, cy - mouthHeight * 0.38f),
            size = Size(mouthWidth * 0.60f, mouthHeight * 0.28f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f)
        )
    }
    // Glowing lip outline
    drawOval(
        color = accent,
        topLeft = Offset(cx - mouthWidth / 2f, cy - mouthHeight / 2f),
        size = Size(mouthWidth, mouthHeight),
        style = Stroke(width = 3.dp.toPx())
    )
}

private fun lerpF(start: Float, end: Float, t: Float): Float = start + (end - start) * t
