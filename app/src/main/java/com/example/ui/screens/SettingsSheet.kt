package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.CoachTone
import com.example.model.HoloThemePreset
import com.example.model.SpeechSpeed
import com.example.model.UserSettings
import com.example.model.VoiceAccent
import com.example.ui.components.GlassCard
import com.example.ui.theme.ChamberNavy
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    settings: UserSettings,
    onDismiss: () -> Unit,
    onAiNameChange: (String) -> Unit,
    onSelectCoachTone: (CoachTone) -> Unit,
    onSelectHoloTheme: (HoloThemePreset) -> Unit,
    onSelectAccent: (VoiceAccent) -> Unit,
    onSelectSpeed: (SpeechSpeed) -> Unit,
    onToggleAutoSpeak: () -> Unit,
    onToggleTwoWay: () -> Unit,
    onGlowChange: (Float) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var nameDraft by remember(settings.customAiName) { mutableStateOf(settings.customAiName) }
    val accent = settings.holoTheme.primaryColor

    ModalBottomSheet(
        onDismissRequest = {
            onAiNameChange(nameDraft)
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = ChamberNavy,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Customize Your AI",
                style = MaterialTheme.typography.headlineSmall,
                color = accent
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Custom AI Name
            Text("Assistant Name", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = nameDraft,
                onValueChange = {
                    val trimmed = it.take(20)
                    nameDraft = trimmed
                    if (trimmed.isNotBlank()) onAiNameChange(trimmed)
                },
                placeholder = { Text("Elara") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = GlassBorderSubtle,
                    focusedContainerColor = GlassSurface,
                    unfocusedContainerColor = GlassSurface,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = accent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_name_input")
            )

            // Hologram Color Theme
            Spacer(modifier = Modifier.height(16.dp))
            Text("Hologram Color Aura", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HoloThemePreset.entries.forEach { preset ->
                    val selected = settings.holoTheme == preset
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(preset.primaryColor.copy(alpha = if (selected) 1f else 0.45f))
                                .clickable { onSelectHoloTheme(preset) }
                                .testTag("theme_${preset.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(Icons.Filled.Check, contentDescription = "${preset.label} selected", tint = VoidBlack)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = preset.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) preset.primaryColor else TextSecondary
                        )
                    }
                }
            }

            // Coaching Personality Tone
            Spacer(modifier = Modifier.height(16.dp))
            Text("Coaching Personality", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CoachTone.entries.forEach { tone ->
                    FilterChip(
                        selected = settings.coachTone == tone,
                        onClick = { onSelectCoachTone(tone) },
                        label = { Text(tone.label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent.copy(alpha = 0.2f),
                            selectedLabelColor = accent,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = settings.coachTone == tone,
                            borderColor = GlassBorderSubtle,
                            selectedBorderColor = accent
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("English Coaching Accent", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VoiceAccent.entries.forEach { item ->
                    FilterChip(
                        selected = settings.voiceAccent == item,
                        onClick = { onSelectAccent(item) },
                        label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent.copy(alpha = 0.2f),
                            selectedLabelColor = accent,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = settings.voiceAccent == item,
                            borderColor = GlassBorderSubtle,
                            selectedBorderColor = accent
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Speech Speed", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SpeechSpeed.entries.forEach { speed ->
                    FilterChip(
                        selected = settings.speechSpeed == speed,
                        onClick = { onSelectSpeed(speed) },
                        label = { Text(speed.label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent.copy(alpha = 0.2f),
                            selectedLabelColor = accent,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = settings.speechSpeed == speed,
                            borderColor = GlassBorderSubtle,
                            selectedBorderColor = accent
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Auto-speak translations", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Text("${settings.customAiName} speaks replies aloud with lip-sync", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Switch(
                    checked = settings.autoSpeak,
                    onCheckedChange = { onToggleAutoSpeak() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = VoidBlack,
                        checkedTrackColor = accent
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Two-way auto-detect mode", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Text("Automatically translates whichever side speaks", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Switch(
                    checked = settings.twoWayAutoDetect,
                    onCheckedChange = { onToggleTwoWay() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = VoidBlack,
                        checkedTrackColor = accent
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Hologram Glow Intensity (${(settings.glowIntensity * 100).toInt()}%)",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
            Slider(
                value = settings.glowIntensity,
                onValueChange = onGlowChange,
                valueRange = 0.4f..1.0f,
                colors = SliderDefaults.colors(
                    thumbColor = accent,
                    activeTrackColor = accent
                )
            )

            Spacer(modifier = Modifier.height(14.dp))
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = GlassBorderSubtle,
                cornerRadius = 16
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = null,
                        tint = accent
                    )
                    Column {
                        Text(
                            text = "About Live Phone Call Translation",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Android blocks third-party apps from intercepting cellular call audio. For two-party conversations, place your phone on speakerphone or talk side-by-side with Two-Way Live Mode turned on.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
