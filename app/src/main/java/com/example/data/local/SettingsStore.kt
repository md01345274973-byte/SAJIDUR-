package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sajidur_pro_settings")

data class StudioPreferences(
    val defaultResolution: String = "1080p Full HD",
    val defaultFps: Int = 30,
    val defaultBitrateMbps: Int = 12,
    val autoSaveEnabled: Boolean = true,
    val proxyPreviewEnabled: Boolean = true,
    val skinToneGuardDefault: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val darkModeEnabled: Boolean = false
)

class SettingsStore(private val context: Context) {
    private object Keys {
        val DEFAULT_RES = stringPreferencesKey("default_resolution")
        val DEFAULT_FPS = intPreferencesKey("default_fps")
        val DEFAULT_BITRATE = intPreferencesKey("default_bitrate_mbps")
        val AUTO_SAVE = booleanPreferencesKey("auto_save_enabled")
        val PROXY_PREVIEW = booleanPreferencesKey("proxy_preview_enabled")
        val SKIN_TONE_GUARD = booleanPreferencesKey("skin_tone_guard_default")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val DARK_MODE = booleanPreferencesKey("dark_mode_enabled")
    }

    val preferences: Flow<StudioPreferences> = context.dataStore.data.map { prefs ->
        StudioPreferences(
            defaultResolution = prefs[Keys.DEFAULT_RES] ?: "1080p Full HD",
            defaultFps = prefs[Keys.DEFAULT_FPS] ?: 30,
            defaultBitrateMbps = prefs[Keys.DEFAULT_BITRATE] ?: 12,
            autoSaveEnabled = prefs[Keys.AUTO_SAVE] ?: true,
            proxyPreviewEnabled = prefs[Keys.PROXY_PREVIEW] ?: true,
            skinToneGuardDefault = prefs[Keys.SKIN_TONE_GUARD] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            darkModeEnabled = prefs[Keys.DARK_MODE] ?: false
        )
    }

    suspend fun updateDefaultResolution(value: String) {
        context.dataStore.edit { it[Keys.DEFAULT_RES] = value }
    }

    suspend fun updateDefaultFps(value: Int) {
        context.dataStore.edit { it[Keys.DEFAULT_FPS] = value }
    }

    suspend fun updateDefaultBitrate(value: Int) {
        context.dataStore.edit { it[Keys.DEFAULT_BITRATE] = value }
    }

    suspend fun setAutoSave(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_SAVE] = enabled }
    }

    suspend fun setProxyPreview(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PROXY_PREVIEW] = enabled }
    }

    suspend fun setSkinToneGuard(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SKIN_TONE_GUARD] = enabled }
    }

    suspend fun setHaptics(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS] = enabled }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }
}
