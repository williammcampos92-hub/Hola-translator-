package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.data.AdvancedMasteryCatalog
import com.example.ui.i18n.LocalElaraStrings
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.StatusStrong
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

@Composable
fun AdvancedMasteryCard(
    accentColor: Color,
    initialExpanded: Boolean = true,
    onSpeakSample: (String, String) -> Unit,
    onOpenDrillLesson: (String) -> Unit
) {
    val strings = LocalElaraStrings.current
    val isSpanish = strings.isSpanish
    var expanded by remember(initialExpanded) { mutableStateOf(initialExpanded) }
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Power Upgrades, 1 = Subtext & Nuance
    val cardAccent = Color(0xFFB794FF)

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("advanced_mastery_card"),
        borderColor = cardAccent.copy(alpha = 0.5f),
        containerColor = GlassSurfaceElevated,
        cornerRadius = 22
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(cardAccent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = cardAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isSpanish) "Estudio de Dominio C1–C2" else "C1–C2 Mastery Studio",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = cardAccent.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = if (isSpanish) "Avanzado" else "Near-Native",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cardAccent,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = if (isSpanish) {
                                "De inglés cotidiano a precisión ejecutiva y subtexto"
                            } else {
                                "Compare everyday English vs. executive rhetoric & subtext"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = cardAccent
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            0 to if (isSpanish) "Frases de Poder" else "Power Upgrades",
                            1 to if (isSpanish) "Subtexto y Matiz" else "Subtext & Nuance"
                        ).forEach { (idx, label) ->
                            FilterChip(
                                selected = activeTab == idx,
                                onClick = { activeTab = idx },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = cardAccent.copy(alpha = 0.24f),
                                    selectedLabelColor = cardAccent,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = activeTab == idx,
                                    borderColor = GlassBorderSubtle,
                                    selectedBorderColor = cardAccent
                                ),
                                modifier = Modifier.testTag("mastery_tab_$idx")
                            )
                        }
                    }

                    if (activeTab == 0) {
                        AdvancedMasteryCatalog.powerUpgrades.forEach { item ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = GlassSurface,
                                border = BorderStroke(1.dp, GlassBorderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (isSpanish) item.categoryEs.uppercase() else item.categoryEn.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = cardAccent
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isSpanish) "COTIDIANO" else "EVERYDAY",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary
                                            )
                                            Text(
                                                text = "\"${item.casualPhrase}\"",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontStyle = FontStyle.Italic,
                                                color = TextSecondary
                                            )
                                        }
                                        IconButton(onClick = { onSpeakSample(item.casualPhrase, "en") }) {
                                            Icon(
                                                imageVector = Icons.Filled.VolumeUp,
                                                contentDescription = "Hear everyday phrase",
                                                tint = TextSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = cardAccent.copy(alpha = 0.12f),
                                        border = BorderStroke(1.dp, cardAccent.copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = if (isSpanish) "C1–C2 EJECUTIVO" else "C1–C2 EXECUTIVE",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = StatusStrong
                                                )
                                                Text(
                                                    text = "\"${item.executivePhrase}\"",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextPrimary
                                                )
                                            }
                                            IconButton(onClick = { onSpeakSample(item.executivePhrase, "en") }) {
                                                Icon(
                                                    imageVector = Icons.Filled.VolumeUp,
                                                    contentDescription = "Hear executive upgrade",
                                                    tint = cardAccent,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = if (isSpanish) item.whyItLandsEs else item.whyItLandsEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = { onOpenDrillLesson("adv_executive") },
                            shape = RoundedCornerShape(12.dp),
                            color = cardAccent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("practice_executive_drill_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 14.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = VoidBlack,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isSpanish) "Practicar Firmeza Ejecutiva" else "Practice Executive Pushback",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = VoidBlack
                                )
                            }
                        }
                    } else {
                        AdvancedMasteryCatalog.subtextItems.forEach { item ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = GlassSurface,
                                border = BorderStroke(1.dp, GlassBorderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "\"${item.phrase}\"",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(onClick = { onSpeakSample(item.phrase, "en") }) {
                                            Icon(
                                                imageVector = Icons.Filled.VolumeUp,
                                                contentDescription = "Hear subtext phrase",
                                                tint = cardAccent,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${if (isSpanish) "Significado real" else "What it really means"}: ${if (isSpanish) item.realMeaningEs else item.realMeaningEn}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = accentColor
                                    )
                                    Text(
                                        text = if (isSpanish) item.registerNoteEs else item.registerNoteEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = { onOpenDrillLesson("adv_nuance") },
                            shape = RoundedCornerShape(12.dp),
                            color = cardAccent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("practice_subtext_drill_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 14.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = VoidBlack,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isSpanish) "Practicar Subtexto e Ironía" else "Practice Subtext & Irony",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = VoidBlack
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                }
            }
        }
    }
}
