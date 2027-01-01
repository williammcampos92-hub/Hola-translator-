package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.MistakeType
import com.example.model.PronunciationEvaluation
import com.example.ui.i18n.LocalElaraStrings
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.StatusMissed
import com.example.ui.theme.StatusPractice
import com.example.ui.theme.StatusStrong
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

@Composable
fun MistakeFeedbackCard(
    eval: PronunciationEvaluation,
    attemptCount: Int,
    scoreDelta: Int?,
    accentColor: Color,
    onListenDemo: (String, Boolean) -> Unit,
    onStartRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalElaraStrings.current
    val badgeColor = when (eval.mistakeType) {
        MistakeType.NONE -> StatusStrong
        MistakeType.PRONUNCIATION, MistakeType.WORD_ORDER -> StatusPractice
        MistakeType.GRAMMAR, MistakeType.VOCABULARY, MistakeType.MIXED -> StatusMissed
    }
    val demoText = eval.demonstrationText.ifBlank {
        eval.correctedText.ifBlank { eval.targetPhrase }
    }
    val improvedText = eval.correctedText.ifBlank { eval.targetPhrase }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = GlassSurface,
        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = badgeColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = eval.mistakeType.localizedLabel(strings.isSpanish).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                if (attemptCount > 0) {
                    val deltaSuffix = when {
                        scoreDelta == null -> ""
                        scoreDelta > 0 -> " • +$scoreDelta%"
                        scoreDelta < 0 -> " • $scoreDelta%"
                        else -> " • 0%"
                    }
                    val deltaColor = when {
                        scoreDelta != null && scoreDelta > 0 -> StatusStrong
                        scoreDelta != null && scoreDelta < 0 -> StatusMissed
                        else -> TextSecondary
                    }
                    Text(
                        text = strings.attemptBadge(attemptCount) + deltaSuffix,
                        style = MaterialTheme.typography.labelSmall,
                        color = deltaColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "${strings.youSaidLabel}: \"${eval.originalText}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = "${strings.betterWayLabel}: \"$improvedText\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
            }

            if (eval.explanation.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${strings.explanationLabel}: ${eval.explanation}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            if (eval.retryPrompt.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = eval.retryPrompt,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onListenDemo(demoText, false) },
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, GlassBorderSubtle),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, null, modifier = Modifier.size(15.dp), tint = TextPrimary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.listenDemo, style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                }
                OutlinedButton(
                    onClick = { onListenDemo(demoText, true) },
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, GlassBorderSubtle),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Filled.SlowMotionVideo, null, modifier = Modifier.size(15.dp), tint = TextPrimary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.slowDemo, style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                }
                Button(
                    onClick = onStartRetry,
                    modifier = Modifier.weight(1.25f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = VoidBlack
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Filled.Replay, null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.tryAgain, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
