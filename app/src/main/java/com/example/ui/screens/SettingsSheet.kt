package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.OfflineModelStatus
import com.example.model.AppLanguage
import com.example.model.AvatarStyle
import com.example.model.CoachTone
import com.example.model.HoloThemePreset
import com.example.model.SpeechSpeed
import com.example.model.TeacherAvatar
import com.example.model.UserSettings
import com.example.model.VoiceAccent
import com.example.ui.components.GlassCard
import com.example.ui.i18n.LocalElaraStrings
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
    offlineModelStatus: OfflineModelStatus,
    onDismiss: () -> Unit,
    onSelectAppLanguage: (AppLanguage) -> Unit,
    onSelectTeacherAvatar: (TeacherAvatar) -> Unit = {},
    onSelectAvatarStyle: (AvatarStyle) -> Unit = {},
    onAiNameChange: (String) -> Unit,
    onSelectCoachTone: (CoachTone) -> Unit,
    onSelectHoloTheme: (HoloThemePreset) -> Unit,
    onSelectAccent: (VoiceAccent) -> Unit,
    onSelectSpeed: (SpeechSpeed) -> Unit,
    onToggleAutoSpeak: () -> Unit,
    onToggleTwoWay: () -> Unit,
    onToggleHybrid: () -> Unit,
    onDownloadOfflinePack: () -> Unit,
    onGlowChange: (Float) -> Unit,
    userDisplayName: String? = null,
    userEmail: String? = null,
    onSignOut: () -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var nameDraft by remember(settings.customAiName) { mutableStateOf(settings.customAiName) }
    val accent = settings.holoTheme.primaryColor
    val strings = LocalElaraStrings.current

    ModalBottomSheet(
        onDismissRequest = {
            onAiNameChange(nameDraft)
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = strings.settingsTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = accent
            )
            Spacer(modifier = Modifier.height(14.dp))

            // App Language Switcher (English / Español)
            Text(strings.appLanguageTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AppLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = settings.appLanguage == lang,
                        onClick = { onSelectAppLanguage(lang) },
                        label = { Text(lang.label, style = MaterialTheme.typography.labelLarge) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent.copy(alpha = 0.22f),
                            selectedLabelColor = accent,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = settings.appLanguage == lang,
                            borderColor = GlassBorderSubtle,
                            selectedBorderColor = accent
                        ),
                        modifier = Modifier.testTag("app_lang_${lang.code}")
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))

            // Teacher Avatar & Style Picker
            Text(strings.teacherAvatarTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AvatarStyle.entries.forEach { style ->
                    val selected = settings.avatarStyle == style
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectAvatarStyle(style) },
                        leadingIcon = {
                            Icon(
                                imageVector = if (style == AvatarStyle.REALISTIC) Icons.Filled.Person else Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(style.localizedLabel(strings.isSpanish), style = MaterialTheme.typography.labelLarge) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent.copy(alpha = 0.22f),
                            selectedLabelColor = accent,
                            selectedLeadingIconColor = accent,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = GlassBorderSubtle,
                            selectedBorderColor = accent
                        ),
                        modifier = Modifier.testTag("avatar_style_${style.name.lowercase()}")
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TeacherAvatar.entries.forEach { avatar ->
                    val selected = settings.teacherAvatar == avatar
                    val avatarRes = avatar.drawableFor(settings.avatarStyle)
                    val lm = avatar.landmarksFor(settings.avatarStyle)
                    val previewPainter = if (LocalInspectionMode.current) painterResource(avatarRes) else null
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(74.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onSelectTeacherAvatar(avatar)
                                if (nameDraft.trim().isEmpty() || nameDraft.trim().lowercase() in TeacherAvatar.defaultNames) {
                                    nameDraft = avatar.defaultName
                                }
                            }
                            .padding(vertical = 4.dp)
                            .testTag("teacher_avatar_${avatar.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Surface(
                                shape = CircleShape,
                                border = BorderStroke(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) accent else GlassBorderSubtle
                                ),
                                modifier = Modifier.size(62.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            scaleX = lm.portraitScale
                                            scaleY = lm.portraitScale
                                            translationY = size.height * lm.portraitOffsetY
                                        }
                                ) {
                                    AsyncImage(
                                        model = avatarRes,
                                        contentDescription = avatar.defaultName,
                                        placeholder = previewPainter,
                                        error = previewPainter,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(accent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = VoidBlack,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = avatar.defaultName,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) accent else TextPrimary,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                        Text(
                            text = avatar.localizedRole(strings.isSpanish),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))

            // Custom AI Name
            Text(strings.assistantNameTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = nameDraft,
                onValueChange = {
                    val trimmed = it.take(20)
                    nameDraft = trimmed
                    if (trimmed.isNotBlank()) onAiNameChange(trimmed)
                },
                placeholder = { Text(settings.teacherAvatar.defaultName) },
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

            // Theme / Aura Color Picker (includes Vice Sunset Miami neon preset)
            Spacer(modifier = Modifier.height(16.dp))
            Text(strings.auraColorTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HoloThemePreset.entries.forEach { preset ->
                    val selected = settings.holoTheme == preset
                    val swatchBrush = when (preset) {
                        HoloThemePreset.COLOMBIA_TRICOLOR -> Brush.verticalGradient(
                            0.0f to preset.primaryColor.copy(alpha = if (selected) 1f else 0.85f),
                            0.49f to preset.primaryColor.copy(alpha = if (selected) 1f else 0.85f),
                            0.50f to preset.secondaryColor.copy(alpha = if (selected) 1f else 0.85f),
                            0.74f to preset.secondaryColor.copy(alpha = if (selected) 1f else 0.85f),
                            0.75f to preset.accentGlowColor.copy(alpha = if (selected) 1f else 0.85f),
                            1.0f to preset.accentGlowColor.copy(alpha = if (selected) 1f else 0.85f)
                        )
                        HoloThemePreset.VICE_SUNSET -> Brush.linearGradient(
                            colors = listOf(
                                preset.primaryColor.copy(alpha = if (selected) 1f else 0.72f),
                                preset.secondaryColor.copy(alpha = if (selected) 1f else 0.72f),
                                preset.accentGlowColor.copy(alpha = if (selected) 1f else 0.72f)
                            )
                        )
                        else -> Brush.linearGradient(
                            colors = listOf(
                                preset.primaryColor.copy(alpha = if (selected) 1f else 0.48f),
                                preset.secondaryColor.copy(alpha = if (selected) 1f else 0.48f)
                            )
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(swatchBrush)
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
                            text = preset.localizedLabel(strings.isSpanish),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) preset.primaryColor else TextSecondary
                        )
                    }
                }
            }

            // Coaching Personality Tone
            Spacer(modifier = Modifier.height(16.dp))
            Text(strings.coachToneTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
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
                        label = { Text(tone.localizedLabel(strings.isSpanish), style = MaterialTheme.typography.labelSmall) },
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
            Text(strings.englishAccentTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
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
                        label = { Text(item.localizedLabel(strings.isSpanish), style = MaterialTheme.typography.labelSmall) },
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
            Text(strings.speechSpeedTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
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
                    Text(strings.autoSpeakTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Text(strings.autoSpeakDesc(settings.customAiName), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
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
                    Text(strings.twoWayTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Text(strings.twoWayDesc, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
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

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.hybridTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Text(strings.hybridDesc, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Switch(
                    checked = settings.hybridMode,
                    onCheckedChange = { onToggleHybrid() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = VoidBlack,
                        checkedTrackColor = accent
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = GlassBorderSubtle,
                cornerRadius = 14
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (offlineModelStatus) {
                                is OfflineModelStatus.Ready -> strings.offlineReady(offlineModelStatus.pairLabel)
                                is OfflineModelStatus.Downloading -> strings.offlineDownloading(offlineModelStatus.pairLabel)
                                is OfflineModelStatus.Unavailable -> offlineModelStatus.reason
                                OfflineModelStatus.Idle -> strings.offlineNotChecked
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                    when (offlineModelStatus) {
                        is OfflineModelStatus.Downloading -> {
                            CircularProgressIndicator(
                                color = accent,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        is OfflineModelStatus.Ready -> Unit
                        else -> {
                            Button(
                                onClick = onDownloadOfflinePack,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accent,
                                    contentColor = VoidBlack
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(strings.downloadBtn, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = strings.glowIntensityTitle((settings.glowIntensity * 100).toInt()),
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
                            text = strings.liveCallTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.liveCallDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = GlassBorderSubtle,
                cornerRadius = 16
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = strings.accountTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = userDisplayName?.takeIf { it.isNotBlank() }
                                    ?: userEmail?.takeIf { it.isNotBlank() }
                                    ?: strings.signedInDefault,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            if (!userDisplayName.isNullOrBlank() && !userEmail.isNullOrBlank()) {
                                Text(
                                    text = userEmail,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = strings.signOutBtn,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
