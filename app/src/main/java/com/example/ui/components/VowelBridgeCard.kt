package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.VowelBridgeCatalog
import com.example.data.VowelGroup
import com.example.data.VowelMatchType
import com.example.data.VowelSoundEntry
import com.example.ui.i18n.LocalElaraStrings
import com.example.ui.theme.EmotionGentleCoral
import com.example.ui.theme.EmotionHappyGold
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.StatusStrong
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

/**
 * Interactive English-to-Spanish vowel sound explorer.
 * Lets learners tap A, E, I, O, or U, hear English vs. Spanish anchor words side-by-side,
 * and jump directly into the matching pronunciation drill.
 */
@Composable
fun VowelBridgeCard(
    accentColor: Color,
    onSpeakSample: (text: String, langCode: String) -> Unit,
    onOpenDrillLesson: (lessonId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalElaraStrings.current
    var expanded by remember { mutableStateOf(true) }
    var selectedLetter by remember { mutableStateOf("A") }
    val activeGroup: VowelGroup = remember(selectedLetter) {
        VowelBridgeCatalog.groups.firstOrNull { it.letter == selectedLetter }
            ?: VowelBridgeCatalog.groups.first()
    }

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = accentColor.copy(alpha = 0.5f),
        containerColor = GlassSurfaceElevated,
        cornerRadius = 22
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header row (expand/collapse)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { expanded = !expanded }
                    .testTag("vowel_bridge_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.GraphicEq,
                        contentDescription = null,
                        tint = accentColor
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.vowelChartTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = strings.vowelChartSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse vowel chart" else "Expand vowel chart",
                    tint = TextSecondary
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(10.dp))

                // A E I O U selector pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VowelBridgeCatalog.groups.forEach { group ->
                        val isSelected = group.letter == selectedLetter
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) accentColor else GlassSurface,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) accentColor else GlassBorderSubtle
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedLetter = group.letter }
                                .testTag("vowel_tab_${group.letter}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = group.letter,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (isSelected) VoidBlack else TextPrimary
                                )
                                Text(
                                    text = group.spanishBaseSound,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) VoidBlack.copy(alpha = 0.78f) else TextSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                AnimatedContent(
                    targetState = activeGroup,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "vowel_group_transition"
                ) { group ->
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Spanish pure baseline banner
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = GlassSurface,
                            border = BorderStroke(1.dp, GlassBorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = group.summary(strings.isSpanish),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onSpeakSample(group.spanishBaseExample, "es") },
                                    modifier = Modifier.testTag("vowel_play_base_${group.letter}")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Hear Spanish example ${group.spanishBaseExample}",
                                        tint = accentColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // Individual English-to-Spanish sound rows
                        group.entries.forEach { entry ->
                            VowelSoundRow(
                                entry = entry,
                                accentColor = accentColor,
                                onSpeakEnglish = { onSpeakSample(entry.englishWord, "en") },
                                onSpeakSpanish = { onSpeakSample(entry.spanishWord, "es") },
                                onDrill = { onOpenDrillLesson(entry.drillLessonId) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VowelSoundRow(
    entry: VowelSoundEntry,
    accentColor: Color,
    onSpeakEnglish: () -> Unit,
    onSpeakSpanish: () -> Unit,
    onDrill: () -> Unit
) {
    val strings = LocalElaraStrings.current
    val matchColor = when (entry.matchType) {
        VowelMatchType.EXACT -> StatusStrong
        VowelMatchType.SLIDE -> EmotionHappyGold
        VowelMatchType.NEW_SOUND -> EmotionGentleCoral
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = GlassSurface,
        border = BorderStroke(1.dp, GlassBorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = entry.soundLabel(strings.isSpanish),
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accentColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = entry.ipa,
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = matchColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = entry.matchType.label(strings.isSpanish),
                        style = MaterialTheme.typography.labelSmall,
                        color = matchColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            // Side-by-side English & Spanish audio buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AudioCompareChip(
                    languageTag = "EN",
                    word = entry.englishWord,
                    chipColor = accentColor,
                    onClick = onSpeakEnglish,
                    contentDesc = "Hear English word ${entry.englishWord}",
                    testTag = "vowel_play_en_${entry.id}",
                    modifier = Modifier.weight(1f)
                )
                AudioCompareChip(
                    languageTag = "ES",
                    word = entry.spanishWord,
                    chipColor = EmotionHappyGold,
                    onClick = onSpeakSpanish,
                    contentDesc = "Hear Spanish word ${entry.spanishWord}",
                    testTag = "vowel_play_es_${entry.id}",
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = "${strings.wordsPrefix} ${entry.englishHint}",
                style = MaterialTheme.typography.labelSmall,
                color = accentColor.copy(alpha = 0.9f)
            )
            Text(
                text = "${strings.spanishLinkPrefix} ${entry.spanishComparison(strings.isSpanish)}",
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary.copy(alpha = 0.92f)
            )
            Text(
                text = "${strings.mouthCuePrefix} ${entry.mouthTip(strings.isSpanish)}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onDrill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor.copy(alpha = 0.18f),
                        contentColor = accentColor
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("vowel_drill_${entry.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.practiceDrill, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun AudioCompareChip(
    languageTag: String,
    word: String,
    chipColor: Color,
    onClick: () -> Unit,
    contentDesc: String,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = chipColor.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, chipColor.copy(alpha = 0.4f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(chipColor.copy(alpha = 0.22f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = languageTag,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = chipColor
                    )
                }
                Text(
                    text = word,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = contentDesc,
                tint = chipColor,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
