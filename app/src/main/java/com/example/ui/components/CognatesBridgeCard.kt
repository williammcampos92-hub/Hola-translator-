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
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import com.example.data.CognateEntry
import com.example.data.CognatesCatalog
import com.example.data.FalseFriendEntry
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

private enum class BridgeTab(val label: String) {
    COGNATES("Shared Roots"),
    FALSE_FRIENDS("False Friends")
}

/**
 * Collapsible Spanish-to-English Cognates & False Friends reference card.
 * Helps learners turn shared Latin roots into a vocabulary launchpad while avoiding look-alike traps.
 */
@Composable
fun CognatesBridgeCard(
    accentColor: Color,
    onSpeakSample: (text: String, langCode: String) -> Unit,
    onOpenDrillLesson: (lessonId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalElaraStrings.current
    var expanded by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf(BridgeTab.FALSE_FRIENDS) }

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = EmotionHappyGold.copy(alpha = 0.45f),
        containerColor = GlassSurfaceElevated,
        cornerRadius = 22
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { expanded = !expanded }
                    .testTag("cognates_bridge_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(EmotionHappyGold.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CompareArrows,
                        contentDescription = null,
                        tint = EmotionHappyGold
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.cognatesTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = strings.cognatesSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse cognates guide" else "Expand cognates guide",
                    tint = TextSecondary
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BridgeTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        val tabColor = if (tab == BridgeTab.FALSE_FRIENDS) EmotionGentleCoral else StatusStrong
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) tabColor else GlassSurface,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (selected) tabColor else GlassBorderSubtle
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { activeTab = tab }
                                .testTag("cognates_tab_${tab.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = if (tab == BridgeTab.FALSE_FRIENDS) strings.tabFalseFriends else strings.tabSharedRoots,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = if (selected) VoidBlack else TextPrimary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "cognates_tab_transition"
                ) { tab ->
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        when (tab) {
                            BridgeTab.COGNATES -> {
                                CognatesCatalog.cognates.forEach { entry ->
                                    CognateRow(
                                        entry = entry,
                                        accentColor = StatusStrong,
                                        onSpeakEnglish = { onSpeakSample(entry.englishWord, "en") },
                                        onSpeakSpanish = { onSpeakSample(entry.spanishWord, "es") }
                                    )
                                }
                            }
                            BridgeTab.FALSE_FRIENDS -> {
                                CognatesCatalog.falseFriends.forEach { entry ->
                                    FalseFriendRow(
                                        entry = entry,
                                        onSpeakEnglish = { onSpeakSample(entry.englishWord, "en") },
                                        onSpeakSpanish = { onSpeakSample(entry.spanishTrapWord, "es") }
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Button(
                                        onClick = { onOpenDrillLesson("lp_false_friends") },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = accentColor.copy(alpha = 0.2f),
                                            contentColor = accentColor
                                        ),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("drill_false_friends_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.practiceFalseFriends, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CognateRow(
    entry: CognateEntry,
    accentColor: Color,
    onSpeakEnglish: () -> Unit,
    onSpeakSpanish: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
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
                Text(
                    text = "${entry.englishWord}  ↔  ${entry.spanishWord}",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accentColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = entry.rootHint(LocalElaraStrings.current.isSpanish),
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = entry.exampleEn,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniAudioChip(
                    tag = "EN",
                    label = entry.englishWord,
                    color = accentColor,
                    onClick = onSpeakEnglish,
                    testTag = "cog_play_en_${entry.id}",
                    modifier = Modifier.weight(1f)
                )
                MiniAudioChip(
                    tag = "ES",
                    label = entry.spanishWord,
                    color = EmotionHappyGold,
                    onClick = onSpeakSpanish,
                    testTag = "cog_play_es_${entry.id}",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun FalseFriendRow(
    entry: FalseFriendEntry,
    onSpeakEnglish: () -> Unit,
    onSpeakSpanish: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = GlassSurface,
        border = BorderStroke(1.dp, EmotionGentleCoral.copy(alpha = 0.35f)),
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
                Text(
                    text = "${entry.englishWord}  ≠  ${entry.spanishTrapWord}",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = EmotionGentleCoral.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = LocalElaraStrings.current.trapLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmotionGentleCoral,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            val isEs = LocalElaraStrings.current.isSpanish
            Text(
                text = "EN \"${entry.englishWord}\" = ${entry.actualMeaning(isEs)} (ES: ${entry.trueSpanishMatch})",
                style = MaterialTheme.typography.bodySmall,
                color = StatusStrong
            )
            Text(
                text = "ES \"${entry.spanishTrapWord}\" = ${entry.spanishMeaning(isEs)}",
                style = MaterialTheme.typography.bodySmall,
                color = EmotionGentleCoral
            )
            Text(
                text = entry.tip(isEs),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniAudioChip(
                    tag = "EN",
                    label = entry.englishWord,
                    color = StatusStrong,
                    onClick = onSpeakEnglish,
                    testTag = "ff_play_en_${entry.id}",
                    modifier = Modifier.weight(1f)
                )
                MiniAudioChip(
                    tag = "ES",
                    label = entry.spanishTrapWord,
                    color = EmotionGentleCoral,
                    onClick = onSpeakSpanish,
                    testTag = "ff_play_es_${entry.id}",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MiniAudioChip(
    tag: String,
    label: String,
    color: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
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
                        .background(color.copy(alpha = 0.22f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = tag,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = color
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = "Hear $label in $tag",
                tint = color,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
