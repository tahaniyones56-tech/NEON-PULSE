package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.localization.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class GraphicsQuality {
    AUTO, LOW, MEDIUM, HIGH
}

data class UserSettings(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val musicVolume: Float = 0.78f,
    val sfxVolume: Float = 0.85f,
    val musicMuted: Boolean = false,
    val sfxMuted: Boolean = false,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.AUTO,
    val holdToAutoJump: Boolean = true,
    val splitAbilityControls: Boolean = false,
    val vibrationIntensity: Float = 0.7f,
    val screenShakeEnabled: Boolean = true,
    val reducedGlow: Boolean = false,
    val reducedMotion: Boolean = false,
    val minimalHud: Boolean = false,
    val uiScale: Float = 1.0f
)

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "neon_pulse_settings")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val MUSIC_MUTED = booleanPreferencesKey("music_muted")
        val SFX_MUTED = booleanPreferencesKey("sfx_muted")
        val GRAPHICS_QUALITY = stringPreferencesKey("graphics_quality")
        val HOLD_AUTO_JUMP = booleanPreferencesKey("hold_auto_jump")
        val SPLIT_ABILITY = booleanPreferencesKey("split_ability")
        val VIBRATION_INTENSITY = floatPreferencesKey("vibration_intensity")
        val SCREEN_SHAKE = booleanPreferencesKey("screen_shake")
        val REDUCED_GLOW = booleanPreferencesKey("reduced_glow")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val MINIMAL_HUD = booleanPreferencesKey("minimal_hud")
        val UI_SCALE = floatPreferencesKey("ui_scale")
    }

    val settingsFlow: Flow<UserSettings> = context.settingsDataStore.data.map { prefs ->
        val langCode = prefs[Keys.LANGUAGE] ?: AppLanguage.ENGLISH.code
        val qualityStr = prefs[Keys.GRAPHICS_QUALITY] ?: GraphicsQuality.AUTO.name
        UserSettings(
            language = if (langCode == AppLanguage.PERSIAN.code) AppLanguage.PERSIAN else AppLanguage.ENGLISH,
            musicVolume = prefs[Keys.MUSIC_VOLUME] ?: 0.78f,
            sfxVolume = prefs[Keys.SFX_VOLUME] ?: 0.85f,
            musicMuted = prefs[Keys.MUSIC_MUTED] ?: false,
            sfxMuted = prefs[Keys.SFX_MUTED] ?: false,
            graphicsQuality = runCatching { GraphicsQuality.valueOf(qualityStr) }.getOrDefault(GraphicsQuality.AUTO),
            holdToAutoJump = prefs[Keys.HOLD_AUTO_JUMP] ?: true,
            splitAbilityControls = prefs[Keys.SPLIT_ABILITY] ?: false,
            vibrationIntensity = prefs[Keys.VIBRATION_INTENSITY] ?: 0.7f,
            screenShakeEnabled = prefs[Keys.SCREEN_SHAKE] ?: true,
            reducedGlow = prefs[Keys.REDUCED_GLOW] ?: false,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            minimalHud = prefs[Keys.MINIMAL_HUD] ?: false,
            uiScale = prefs[Keys.UI_SCALE] ?: 1.0f
        )
    }

    suspend fun update(transform: (UserSettings) -> UserSettings) {
        context.settingsDataStore.edit { prefs ->
            val current = UserSettings(
                language = if ((prefs[Keys.LANGUAGE] ?: "en") == "fa") AppLanguage.PERSIAN else AppLanguage.ENGLISH,
                musicVolume = prefs[Keys.MUSIC_VOLUME] ?: 0.78f,
                sfxVolume = prefs[Keys.SFX_VOLUME] ?: 0.85f,
                musicMuted = prefs[Keys.MUSIC_MUTED] ?: false,
                sfxMuted = prefs[Keys.SFX_MUTED] ?: false,
                graphicsQuality = runCatching {
                    GraphicsQuality.valueOf(prefs[Keys.GRAPHICS_QUALITY] ?: GraphicsQuality.AUTO.name)
                }.getOrDefault(GraphicsQuality.AUTO),
                holdToAutoJump = prefs[Keys.HOLD_AUTO_JUMP] ?: true,
                splitAbilityControls = prefs[Keys.SPLIT_ABILITY] ?: false,
                vibrationIntensity = prefs[Keys.VIBRATION_INTENSITY] ?: 0.7f,
                screenShakeEnabled = prefs[Keys.SCREEN_SHAKE] ?: true,
                reducedGlow = prefs[Keys.REDUCED_GLOW] ?: false,
                reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
                minimalHud = prefs[Keys.MINIMAL_HUD] ?: false,
                uiScale = prefs[Keys.UI_SCALE] ?: 1.0f
            )
            val next = transform(current)
            prefs[Keys.LANGUAGE] = next.language.code
            prefs[Keys.MUSIC_VOLUME] = next.musicVolume.coerceIn(0f, 1f)
            prefs[Keys.SFX_VOLUME] = next.sfxVolume.coerceIn(0f, 1f)
            prefs[Keys.MUSIC_MUTED] = next.musicMuted
            prefs[Keys.SFX_MUTED] = next.sfxMuted
            prefs[Keys.GRAPHICS_QUALITY] = next.graphicsQuality.name
            prefs[Keys.HOLD_AUTO_JUMP] = next.holdToAutoJump
            prefs[Keys.SPLIT_ABILITY] = next.splitAbilityControls
            prefs[Keys.VIBRATION_INTENSITY] = next.vibrationIntensity.coerceIn(0f, 1f)
            prefs[Keys.SCREEN_SHAKE] = next.screenShakeEnabled
            prefs[Keys.REDUCED_GLOW] = next.reducedGlow
            prefs[Keys.REDUCED_MOTION] = next.reducedMotion
            prefs[Keys.MINIMAL_HUD] = next.minimalHud
            prefs[Keys.UI_SCALE] = next.uiScale.coerceIn(0.85f, 1.25f)
        }
    }
}
