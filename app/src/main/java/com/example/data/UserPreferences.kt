package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.AvatarStyle
import com.example.model.CoachTone
import com.example.model.HoloThemePreset
import com.example.model.SpeechSpeed
import com.example.model.TeacherAvatar
import com.example.model.UserSettings
import com.example.model.VoiceAccent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.elaraDataStore by preferencesDataStore(name = "elara_prefs")

class UserPreferences(private val context: Context) {

    private object Keys {
        val SOURCE_LANG = stringPreferencesKey("source_lang_code")
        val TARGET_LANG = stringPreferencesKey("target_lang_code")
        val ACCENT = stringPreferencesKey("voice_accent")
        val SPEED = stringPreferencesKey("speech_speed")
        val AUTO_SPEAK = booleanPreferencesKey("auto_speak")
        val TWO_WAY_AUTO = booleanPreferencesKey("two_way_auto_detect")
        val GLOW_INTENSITY = floatPreferencesKey("glow_intensity")
        val AI_NAME = stringPreferencesKey("custom_ai_name")
        val COACH_TONE = stringPreferencesKey("coach_tone")
        val HOLO_THEME = stringPreferencesKey("holo_theme")
        val HYBRID_MODE = booleanPreferencesKey("hybrid_mode")
        val APP_LANG = stringPreferencesKey("app_language")
        val TEACHER_AVATAR = stringPreferencesKey("teacher_avatar")
        val AVATAR_STYLE = stringPreferencesKey("avatar_style")
    }

    val settingsFlow: Flow<UserSettings> = context.elaraDataStore.data.map { prefs ->
        val accentName = prefs[Keys.ACCENT] ?: VoiceAccent.US.name
        val speedName = prefs[Keys.SPEED] ?: SpeechSpeed.NORMAL.name
        val toneName = prefs[Keys.COACH_TONE] ?: CoachTone.ENCOURAGING.name
        val themeName = prefs[Keys.HOLO_THEME] ?: HoloThemePreset.CYAN.name
        val defaultAppLang = AppLanguage.ES
        val appLangName = prefs[Keys.APP_LANG] ?: defaultAppLang.name
        val avatarName = prefs[Keys.TEACHER_AVATAR] ?: TeacherAvatar.ELARA.name
        val styleName = prefs[Keys.AVATAR_STYLE] ?: AvatarStyle.REALISTIC.name
        UserSettings(
            sourceLangCode = prefs[Keys.SOURCE_LANG] ?: "es",
            targetLangCode = prefs[Keys.TARGET_LANG] ?: "en",
            voiceAccent = runCatching { VoiceAccent.valueOf(accentName) }.getOrDefault(VoiceAccent.US),
            speechSpeed = runCatching { SpeechSpeed.valueOf(speedName) }.getOrDefault(SpeechSpeed.NORMAL),
            autoSpeak = prefs[Keys.AUTO_SPEAK] ?: true,
            twoWayAutoDetect = prefs[Keys.TWO_WAY_AUTO] ?: true,
            glowIntensity = (prefs[Keys.GLOW_INTENSITY] ?: 0.85f).coerceIn(0.4f, 1.0f),
            customAiName = prefs[Keys.AI_NAME]?.takeIf { it.isNotBlank() } ?: "Elara",
            coachTone = runCatching { CoachTone.valueOf(toneName) }.getOrDefault(CoachTone.ENCOURAGING),
            holoTheme = runCatching { HoloThemePreset.valueOf(themeName) }.getOrDefault(HoloThemePreset.CYAN),
            hybridMode = prefs[Keys.HYBRID_MODE] ?: true,
            appLanguage = runCatching { AppLanguage.valueOf(appLangName) }.getOrDefault(defaultAppLang),
            teacherAvatar = runCatching { TeacherAvatar.valueOf(avatarName) }.getOrDefault(TeacherAvatar.ELARA),
            avatarStyle = runCatching { AvatarStyle.valueOf(styleName) }.getOrDefault(AvatarStyle.REALISTIC)
        )
    }

    suspend fun updateLanguages(sourceCode: String, targetCode: String) {
        context.elaraDataStore.edit {
            it[Keys.SOURCE_LANG] = sourceCode
            it[Keys.TARGET_LANG] = targetCode
        }
    }

    suspend fun updateAccent(accent: VoiceAccent) {
        context.elaraDataStore.edit { it[Keys.ACCENT] = accent.name }
    }

    suspend fun updateSpeed(speed: SpeechSpeed) {
        context.elaraDataStore.edit { it[Keys.SPEED] = speed.name }
    }

    suspend fun updateAutoSpeak(enabled: Boolean) {
        context.elaraDataStore.edit { it[Keys.AUTO_SPEAK] = enabled }
    }

    suspend fun updateTwoWayAutoDetect(enabled: Boolean) {
        context.elaraDataStore.edit { it[Keys.TWO_WAY_AUTO] = enabled }
    }

    suspend fun updateGlowIntensity(value: Float) {
        context.elaraDataStore.edit { it[Keys.GLOW_INTENSITY] = value.coerceIn(0.4f, 1.0f) }
    }

    suspend fun updateCustomAiName(name: String) {
        context.elaraDataStore.edit { it[Keys.AI_NAME] = name.trim().ifBlank { "Elara" }.take(20) }
    }

    suspend fun updateCoachTone(tone: CoachTone) {
        context.elaraDataStore.edit { it[Keys.COACH_TONE] = tone.name }
    }

    suspend fun updateHoloTheme(theme: HoloThemePreset) {
        context.elaraDataStore.edit { it[Keys.HOLO_THEME] = theme.name }
    }

    suspend fun updateHybridMode(enabled: Boolean) {
        context.elaraDataStore.edit { it[Keys.HYBRID_MODE] = enabled }
    }

    suspend fun updateAppLanguage(language: AppLanguage) {
        context.elaraDataStore.edit { it[Keys.APP_LANG] = language.name }
    }

    suspend fun updateTeacherAvatar(avatar: TeacherAvatar) {
        context.elaraDataStore.edit { it[Keys.TEACHER_AVATAR] = avatar.name }
    }

    suspend fun updateAvatarStyle(style: AvatarStyle) {
        context.elaraDataStore.edit { it[Keys.AVATAR_STYLE] = style.name }
    }
}
