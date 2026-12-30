package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.SpeechSpeed
import com.example.model.TranslationTurn
import com.example.model.WeakSoundSummary
import com.example.ui.ProgressSummary
import com.example.ui.components.GlassCard
import com.example.ui.i18n.LocalElaraStrings
import com.example.ui.theme.EmotionGentleCoral
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.StatusStrong
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun PhrasebookScreen(
    accentColor: Color,
    savedTurns: List<TranslationTurn>,
    historyTurns: List<TranslationTurn>,
    progress: ProgressSummary,
    onSpeakTurn: (TranslationTurn, SpeechSpeed?) -> Unit,
    onBookmarkTurn: (TranslationTurn) -> Unit,
    onPracticeTurn: (TranslationTurn) -> Unit,
    onDeleteItem: (TranslationTurn) -> Unit,
    onPracticeWeakSound: (WeakSoundSummary) -> Unit,
    appLanguage: com.example.model.AppLanguage = com.example.model.AppLanguage.ES,
    onSelectAppLanguage: (com.example.model.AppLanguage) -> Unit = {},
    onOpenSettings: () -> Unit
) {
    val strings = LocalElaraStrings.current
    var selectedSection by remember { mutableIntStateOf(0) } // 0 = Saved, 1 = History, 2 = Progress
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = strings.libraryTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                Text(
                    text = strings.librarySubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                com.example.ui.components.AppLanguageToggle(
                    currentLanguage = appLanguage,
                    accentColor = accentColor,
                    onToggle = onSelectAppLanguage,
                    modifier = Modifier.testTag("library_lang_toggle")
                )
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Settings",
                        tint = TextSecondary
                    )
                }
            }
        }

        // Section Filter Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val sections = listOf(
                Triple(0, strings.savedTab(savedTurns.size), Icons.Filled.Bookmark),
                Triple(1, strings.historyTab(historyTurns.size), Icons.Filled.History),
                Triple(2, strings.progressTab, Icons.Filled.TrendingUp)
            )
            sections.forEach { (idx, label, icon) ->
                FilterChip(
                    selected = selectedSection == idx,
                    onClick = { selectedSection = idx },
                    leadingIcon = { Icon(icon, null, modifier = Modifier.size(16.dp)) },
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accentColor.copy(alpha = 0.2f),
                        selectedLabelColor = accentColor,
                        selectedLeadingIconColor = accentColor,
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedSection == idx,
                        borderColor = GlassBorderSubtle,
                        selectedBorderColor = accentColor
                    ),
                    modifier = Modifier.testTag("library_tab_$idx")
                )
            }
        }

        if (selectedSection != 2) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchPlaceholder, style = MaterialTheme.typography.bodySmall) },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = TextTertiary, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = GlassBorderSubtle,
                    focusedContainerColor = GlassSurfaceElevated,
                    unfocusedContainerColor = GlassSurface,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (selectedSection) {
            2 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "stats_grid") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatTile(
                                value = "${progress.averageAccuracy}%",
                                label = strings.avgAccuracy,
                                color = StatusStrong,
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                value = "${progress.lessonsCompleted}/${progress.totalLessons}",
                                label = strings.lessonsDone,
                                color = accentColor,
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                value = "${progress.totalAttempts}",
                                label = strings.drillsSpoken,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item(key = "weak_header") {
                        Text(
                            text = strings.weakSoundTracker,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }

                    if (progress.weakSounds.isEmpty()) {
                        item(key = "no_weak_sounds") {
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                borderColor = GlassBorderSubtle,
                                cornerRadius = 18
                            ) {
                                Text(
                                    text = strings.noWeakSounds,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(progress.weakSounds, key = { it.soundLabel }) { weak ->
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                borderColor = EmotionGentleCoral.copy(alpha = 0.45f),
                                cornerRadius = 18
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${weak.soundLabel}  •  ${strings.flaggedSuffix(weak.hitCount)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmotionGentleCoral
                                        )
                                        Text(
                                            text = "${strings.examplePrefix}: \"${weak.exampleWord}\"",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = weak.lastTip,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    Surface(
                                        onClick = { onPracticeWeakSound(weak) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = EmotionGentleCoral.copy(alpha = 0.2f),
                                        border = BorderStroke(1.dp, EmotionGentleCoral.copy(alpha = 0.6f))
                                    ) {
                                        Text(
                                            text = strings.drillBtn,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = EmotionGentleCoral,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                val rawList = if (selectedSection == 0) savedTurns else historyTurns
                val filtered = rawList.filter {
                    searchQuery.isBlank() ||
                        it.sourceText.contains(searchQuery, ignoreCase = true) ||
                        it.translatedText.contains(searchQuery, ignoreCase = true) ||
                        it.targetLanguage.contains(searchQuery, ignoreCase = true)
                }

                if (filtered.isEmpty()) {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = GlassBorderSubtle,
                        cornerRadius = 18
                    ) {
                        Text(
                            text = if (selectedSection == 0) {
                                strings.emptySaved
                            } else {
                                strings.emptyHistory("Elara")
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.docId.ifBlank { "${it.id}_${it.timestampMs}" } }) { turn ->
                            Column {
                                TranslationTurnCard(
                                    turn = turn,
                                    onSpeakNormal = { onSpeakTurn(turn, null) },
                                    onSpeakSlow = { onSpeakTurn(turn, SpeechSpeed.SLOW) },
                                    onBookmark = { onBookmarkTurn(turn) },
                                    onPractice = { onPracticeTurn(turn) }
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    IconButton(onClick = { onDeleteItem(turn) }) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Delete saved item",
                                            tint = TextTertiary,
                                            modifier = Modifier.size(18.dp)
                                        )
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
private fun StatTile(
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        borderColor = GlassBorderSubtle,
        cornerRadius = 16
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = color
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}
