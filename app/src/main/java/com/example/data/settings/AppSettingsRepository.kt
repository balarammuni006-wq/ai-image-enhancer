package com.example.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")

class AppSettingsRepository(private val context: Context) {

    companion object {
        val KEY_THEME_MODE = intPreferencesKey("theme_mode") // 0: System, 1: Light, 2: Dark
        val KEY_IMAGE_QUALITY = intPreferencesKey("image_quality") // 80..100
        val KEY_DEFAULT_PRESET = stringPreferencesKey("default_preset")
        val KEY_SAVE_FOLDER = stringPreferencesKey("save_folder")
    }

    val themeMode: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_THEME_MODE] ?: 0
    }

    val imageQuality: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_IMAGE_QUALITY] ?: 95
    }

    val defaultPreset: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_DEFAULT_PRESET] ?: "Auto"
    }

    val saveFolder: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_SAVE_FOLDER] ?: "AIImageEnhancer"
    }

    suspend fun setThemeMode(mode: Int) {
        context.dataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = mode
        }
    }

    suspend fun setImageQuality(quality: Int) {
        context.dataStore.edit { prefs ->
            prefs[KEY_IMAGE_QUALITY] = quality
        }
    }

    suspend fun setDefaultPreset(preset: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_DEFAULT_PRESET] = preset
        }
    }

    suspend fun setSaveFolder(folder: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_SAVE_FOLDER] = folder
        }
    }
}
