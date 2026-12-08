package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AudioSettingsState
import com.example.model.GameSettingsState
import com.example.model.GraphicsSettingsState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.mindcraftPrefs: DataStore<Preferences> by preferencesDataStore(name = "mindcraft_settings")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val FOV = floatPreferencesKey("game_fov")
        val TOUCH_SENSITIVITY = floatPreferencesKey("game_touch_sensitivity")
        val AUTO_JUMP = booleanPreferencesKey("game_auto_jump")
        val SHOW_COORDS = booleanPreferencesKey("game_show_coords")
        val SPLIT_CONTROLS = booleanPreferencesKey("game_split_controls")
        val PEACEFUL_REGEN = booleanPreferencesKey("game_peaceful_regen")

        val MASTER_VOL = floatPreferencesKey("audio_master")
        val MUSIC_VOL = floatPreferencesKey("audio_music")
        val SFX_VOL = floatPreferencesKey("audio_sfx")
        val AMBIENT_BIOMES = booleanPreferencesKey("audio_ambient")
        val BLOCK_FOOTSTEPS = booleanPreferencesKey("audio_footsteps")
        val UI_CLICKS = booleanPreferencesKey("audio_ui_clicks")

        val RENDER_DISTANCE = intPreferencesKey("gfx_render_distance")
        val FANCY_CLOUDS = booleanPreferencesKey("gfx_fancy_clouds")
        val SMOOTH_LIGHTING = booleanPreferencesKey("gfx_smooth_lighting")
        val ENTITY_SHADOWS = booleanPreferencesKey("gfx_entity_shadows")
        val MAX_FPS = intPreferencesKey("gfx_max_fps")
        val ANTI_ALIASING = booleanPreferencesKey("gfx_aa")

        val LANGUAGE_CODE = stringPreferencesKey("language_code")
    }

    val gameSettings: Flow<GameSettingsState> = context.mindcraftPrefs.data.map { prefs ->
        GameSettingsState(
            fov = prefs[Keys.FOV] ?: 72f,
            touchSensitivity = prefs[Keys.TOUCH_SENSITIVITY] ?: 1.0f,
            autoJump = prefs[Keys.AUTO_JUMP] ?: true,
            showCoordinates = prefs[Keys.SHOW_COORDS] ?: true,
            splitControls = prefs[Keys.SPLIT_CONTROLS] ?: false,
            peacefulRegen = prefs[Keys.PEACEFUL_REGEN] ?: true
        )
    }

    val audioSettings: Flow<AudioSettingsState> = context.mindcraftPrefs.data.map { prefs ->
        AudioSettingsState(
            masterVolume = prefs[Keys.MASTER_VOL] ?: 0.85f,
            musicVolume = prefs[Keys.MUSIC_VOL] ?: 0.65f,
            sfxVolume = prefs[Keys.SFX_VOL] ?: 0.90f,
            ambientBiomes = prefs[Keys.AMBIENT_BIOMES] ?: true,
            blockFootsteps = prefs[Keys.BLOCK_FOOTSTEPS] ?: true,
            uiClicks = prefs[Keys.UI_CLICKS] ?: true
        )
    }

    val graphicsSettings: Flow<GraphicsSettingsState> = context.mindcraftPrefs.data.map { prefs ->
        GraphicsSettingsState(
            renderDistanceChunks = prefs[Keys.RENDER_DISTANCE] ?: 8,
            fancyClouds = prefs[Keys.FANCY_CLOUDS] ?: true,
            smoothLighting = prefs[Keys.SMOOTH_LIGHTING] ?: true,
            entityShadows = prefs[Keys.ENTITY_SHADOWS] ?: true,
            maxFps = prefs[Keys.MAX_FPS] ?: 60,
            antiAliasing = prefs[Keys.ANTI_ALIASING] ?: true
        )
    }

    val languageCode: Flow<String> = context.mindcraftPrefs.data.map { prefs ->
        prefs[Keys.LANGUAGE_CODE] ?: "en-US"
    }

    suspend fun updateGameSettings(state: GameSettingsState) {
        context.mindcraftPrefs.edit { prefs ->
            prefs[Keys.FOV] = state.fov
            prefs[Keys.TOUCH_SENSITIVITY] = state.touchSensitivity
            prefs[Keys.AUTO_JUMP] = state.autoJump
            prefs[Keys.SHOW_COORDS] = state.showCoordinates
            prefs[Keys.SPLIT_CONTROLS] = state.splitControls
            prefs[Keys.PEACEFUL_REGEN] = state.peacefulRegen
        }
    }

    suspend fun updateAudioSettings(state: AudioSettingsState) {
        context.mindcraftPrefs.edit { prefs ->
            prefs[Keys.MASTER_VOL] = state.masterVolume
            prefs[Keys.MUSIC_VOL] = state.musicVolume
            prefs[Keys.SFX_VOL] = state.sfxVolume
            prefs[Keys.AMBIENT_BIOMES] = state.ambientBiomes
            prefs[Keys.BLOCK_FOOTSTEPS] = state.blockFootsteps
            prefs[Keys.UI_CLICKS] = state.uiClicks
        }
    }

    suspend fun updateGraphicsSettings(state: GraphicsSettingsState) {
        context.mindcraftPrefs.edit { prefs ->
            prefs[Keys.RENDER_DISTANCE] = state.renderDistanceChunks
            prefs[Keys.FANCY_CLOUDS] = state.fancyClouds
            prefs[Keys.SMOOTH_LIGHTING] = state.smoothLighting
            prefs[Keys.ENTITY_SHADOWS] = state.entityShadows
            prefs[Keys.MAX_FPS] = state.maxFps
            prefs[Keys.ANTI_ALIASING] = state.antiAliasing
        }
    }

    suspend fun updateLanguage(code: String) {
        context.mindcraftPrefs.edit { prefs ->
            prefs[Keys.LANGUAGE_CODE] = code
        }
    }
}
