package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.DifficultyMode
import com.example.model.TypingLanguage
import com.example.model.UiLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.raceTypeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "race_type_preferences"
)

data class UserPreferencesState(
    val isLoaded: Boolean = false,
    val hasSelectedInitialLanguage: Boolean = false,
    val uiLanguage: UiLanguage = UiLanguage.ENGLISH,
    val typingLanguage: TypingLanguage = TypingLanguage.ENGLISH,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val crtEffectsEnabled: Boolean = true,
    val difficultyMode: DifficultyMode = DifficultyMode.ARCADE
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val HAS_SELECTED_INITIAL_LANG = booleanPreferencesKey("has_selected_initial_language")
        val UI_LANGUAGE = stringPreferencesKey("ui_language")
        val TYPING_LANGUAGE = stringPreferencesKey("typing_language")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val CRT_EFFECTS_ENABLED = booleanPreferencesKey("crt_effects_enabled")
        val DIFFICULTY_MODE = stringPreferencesKey("difficulty_mode")
    }

    val preferencesFlow: Flow<UserPreferencesState> = context.raceTypeDataStore.data.map { prefs ->
        UserPreferencesState(
            isLoaded = true,
            hasSelectedInitialLanguage = prefs[Keys.HAS_SELECTED_INITIAL_LANG] ?: false,
            uiLanguage = UiLanguage.fromCode(prefs[Keys.UI_LANGUAGE]),
            typingLanguage = TypingLanguage.fromCode(prefs[Keys.TYPING_LANGUAGE]),
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            crtEffectsEnabled = prefs[Keys.CRT_EFFECTS_ENABLED] ?: true,
            difficultyMode = DifficultyMode.fromId(prefs[Keys.DIFFICULTY_MODE])
        )
    }

    suspend fun selectInitialUiLanguage(language: UiLanguage) {
        context.raceTypeDataStore.edit { prefs ->
            prefs[Keys.UI_LANGUAGE] = language.code
            prefs[Keys.HAS_SELECTED_INITIAL_LANG] = true
            // Note: Do NOT touch TYPING_LANGUAGE here so it stays strictly independent.
        }
    }

    suspend fun setUiLanguage(language: UiLanguage) {
        context.raceTypeDataStore.edit { prefs ->
            prefs[Keys.UI_LANGUAGE] = language.code
        }
    }

    suspend fun setTypingLanguage(language: TypingLanguage) {
        context.raceTypeDataStore.edit { prefs ->
            prefs[Keys.TYPING_LANGUAGE] = language.code
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.raceTypeDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.raceTypeDataStore.edit { prefs ->
            prefs[Keys.MUSIC_ENABLED] = enabled
        }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.raceTypeDataStore.edit { prefs ->
            prefs[Keys.VIBRATION_ENABLED] = enabled
        }
    }

    suspend fun setCrtEffectsEnabled(enabled: Boolean) {
        context.raceTypeDataStore.edit { prefs ->
            prefs[Keys.CRT_EFFECTS_ENABLED] = enabled
        }
    }

    suspend fun setDifficultyMode(mode: DifficultyMode) {
        context.raceTypeDataStore.edit { prefs ->
            prefs[Keys.DIFFICULTY_MODE] = mode.id
        }
    }
}
