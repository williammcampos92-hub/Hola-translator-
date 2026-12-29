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
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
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
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.LocalElaraStrings
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

private data class MidBridgeEntry(
    val title: String,
    val textbookForm: String,
    val naturalForm: String,
    val meaningEn: String,
    val meaningEs: String,
    val tipEn: String,
    val tipEs: String
)

private val phrasalVerbEntries = listOf(
    MidBridgeEntry(
        title = "Figure out",
        textbookForm = "Understand / solve the problem",
        naturalForm = "Let me figure it out and get back to you.",
        meaningEn = "Solve through thinking or testing.",
        meaningEs = "Resolver o entender algo analizándolo.",
        tipEn = "Link smoothly: 'FIG-yur it OUT' as one flowing beat.",
        tipEs = "Únelo fluido: 'FIG-yur it OUT' en un solo ritmo."
    ),
    MidBridgeEntry(
        title = "Bring up",
        textbookForm = "Mention a topic",
        naturalForm = "I am glad you brought that up early.",
        meaningEn = "Introduce a topic into conversation.",
        meaningEs = "Sacar un tema en la conversación.",
        tipEn = "Separate 'brought' + 'that' + 'up' cleanly; soft 't' flap in 'brought'.",
        tipEs = "Suaviza la 't' de 'brought' al enlazar con 'that up'."
    ),
    MidBridgeEntry(
        title = "Keep up with",
        textbookForm = "Stay at the same speed or level",
        naturalForm = "It is tough to keep up with every update.",
        meaningEn = "Stay informed or match someone's pace.",
        meaningEs = "Mantener el ritmo o estar al día.",
        tipEn = "Blend 'keep-UP-with' without pausing between words.",
        tipEs = "Enlaza 'keep-UP-with' sin pausar entre palabras."
    ),
    MidBridgeEntry(
        title = "Turn out",
        textbookForm = "End up having a result",
        naturalForm = "The trip turned out way better than expected.",
        meaningEn = "Final result, especially a surprise.",
        meaningEs = "Resultar de cierta manera al final.",
        tipEn = "Smoothly glide the 'd' in 'turned' into 'out': 'turnd-OUT'.",
        tipEs = "Desliza la 'd' de 'turned' directo hacia 'out'."
    )
)

private val naturalReductionEntries = listOf(
    MidBridgeEntry(
        title = "Going to → Gonna",
        textbookForm = "I am going to check it later.",
        naturalForm = "I'm gonna check it later.",
        meaningEn = "Everyday spoken future tense in natural US English.",
        meaningEs = "Forma hablada cotidiana del futuro en EE. UU.",
        tipEn = "Use 'gonna' in speech; keep 'going to' in formal writing.",
        tipEs = "Usa 'gonna' al hablar; 'going to' en textos formales."
    ),
    MidBridgeEntry(
        title = "Could have → Could've",
        textbookForm = "We could have left earlier.",
        naturalForm = "We could've left earlier.",
        meaningEn = "Unstressed 'have' shrinks to a tiny 'uhv' sound.",
        meaningEs = "'Have' sin acento se reduce a un suave 'uhv'.",
        tipEn = "Say 'KUD-uv', never 'could OF' in writing.",
        tipEs = "Suena 'KUD-uv', pero nunca escribas 'could of'."
    ),
    MidBridgeEntry(
        title = "Let me → Lemme",
        textbookForm = "Let me double-check that for you.",
        naturalForm = "Let me double-check that right now.",
        meaningEn = "Fast relaxed linking in polite everyday speech.",
        meaningEs = "Enlace rápido y relajado al hablar con cortesía.",
        tipEn = "Drop the heavy 't' puff in 'let' so it flows warmly.",
        tipEs = "Suaviza la 't' fuerte de 'let' para sonar natural."
    ),
    MidBridgeEntry(
        title = "Kind of → Kinda",
        textbookForm = "I am kind of tired today.",
        naturalForm = "I'm kind of tired today.",
        meaningEn = "Softens statements in friendly daily conversation.",
        meaningEs = "Suaviza frases en charlas cotidianas.",
        tipEn = "Keep the second syllable tiny and relaxed ('KYNE-duh').",
        tipEs = "Haz la segunda sílaba corta y relajada ('KYNE-duh')."
    )
)

@Composable
fun IntermediateBridgeCard(
    accentColor: Color,
    initialExpanded: Boolean = true,
    onSpeakSample: (String, String) -> Unit,
    onOpenDrillLesson: (String) -> Unit
) {
    val strings = LocalElaraStrings.current
    val isSpanish = strings.isSpanish
    var expanded by remember(initialExpanded) { mutableStateOf(initialExpanded) }
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Phrasal Verbs, 1 = Reductions
    val cardAccent = Color(0xFF00F5D4)

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("intermediate_bridge_card"),
        borderColor = cardAccent.copy(alpha = 0.45f),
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
                            .background(cardAccent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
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
                                text = if (isSpanish) "Estudio Intermedio (B1–B2)" else "Mid-Level Fluency Studio",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = cardAccent.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = if (isSpanish) "Intermedio" else "Mid",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cardAccent,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = if (isSpanish) {
                                "Verbos compuestos y enlaces reales más allá del libro"
                            } else {
                                "Phrasal verbs & natural connected speech reductions"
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            0 to if (isSpanish) "Verbos Compuestos" else "Phrasal Verbs",
                            1 to if (isSpanish) "Reducciones Reales" else "Natural Linking"
                        ).forEach { (idx, label) ->
                            FilterChip(
                                selected = activeTab == idx,
                                onClick = { activeTab = idx },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = cardAccent.copy(alpha = 0.22f),
                                    selectedLabelColor = cardAccent,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = activeTab == idx,
                                    borderColor = GlassBorderSubtle,
                                    selectedBorderColor = cardAccent
                                )
                            )
                        }
                    }

                    val entries = if (activeTab == 0) phrasalVerbEntries else naturalReductionEntries
                    entries.forEach { entry ->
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = cardAccent
                                        )
                                        Text(
                                            text = entry.textbookForm,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    IconButton(onClick = { onSpeakSample(entry.naturalForm, "en") }) {
                                        Icon(
                                            imageVector = Icons.Filled.VolumeUp,
                                            contentDescription = "Hear natural phrase",
                                            tint = cardAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "\"${entry.naturalForm}\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${if (isSpanish) entry.meaningEs else entry.meaningEn} — ${if (isSpanish) entry.tipEs else entry.tipEn}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = { onOpenDrillLesson(if (activeTab == 0) "sl_everyday" else "sn_th") },
                        shape = RoundedCornerShape(12.dp),
                        color = cardAccent,
                        modifier = Modifier.fillMaxWidth()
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
                                text = if (isSpanish) {
                                    if (activeTab == 0) "Practicar Jerga y Ritmo" else "Practicar Sonidos TH"
                                } else {
                                    if (activeTab == 0) "Practice Everyday Flow" else "Practice TH & Linking"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = VoidBlack
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                }
            }
        }
    }
}
