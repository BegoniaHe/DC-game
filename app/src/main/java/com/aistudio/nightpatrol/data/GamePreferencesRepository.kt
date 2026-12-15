package com.aistudio.nightpatrol.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aistudio.nightpatrol.model.AppSettingsState
import com.aistudio.nightpatrol.model.BackgroundSkin
import com.aistudio.nightpatrol.model.CharacterSkin
import com.aistudio.nightpatrol.model.Difficulty
import com.aistudio.nightpatrol.model.DifficultyScores
import com.aistudio.nightpatrol.model.ObstacleSkin
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File

private val Context.gameDataStore: DataStore<Preferences> by
    preferencesDataStore(name = "night_patrol_prefs")

/**
 * Single source of truth for persisted settings, custom assets and scores.
 *
 * All file I/O is dispatched to [ioDispatcher] so callers can safely use
 * `viewModelScope` without blocking the main thread.
 */
class GamePreferencesRepository(
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val customAssetsDir: File by lazy {
        File(context.filesDir, CUSTOM_ASSETS_DIRECTORY).apply { mkdirs() }
    }

    val stateFlow: Flow<AppSettingsState> =
        context.gameDataStore.data.map { preferences ->
            val scores =
                Difficulty.entries.associateWith { difficulty ->
                    DifficultyScores(
                        highScore = preferences[Keys.highScore(difficulty)] ?: 0,
                        recentScores = parseScoreList(preferences[Keys.recentScores(difficulty)]),
                    )
                }
            val customBgmPath = preferences[Keys.CUSTOM_BGM_PATH].existingFile()

            AppSettingsState(
                selectedDifficulty = Difficulty.fromId(preferences[Keys.SELECTED_DIFFICULTY]),
                selectedCharacterId =
                    preferences[Keys.SELECTED_CHARACTER_ID]
                        ?: CharacterSkin.DEFAULT_ID,
                selectedObstacleId =
                    preferences[Keys.SELECTED_OBSTACLE_ID]
                        ?: ObstacleSkin.DEFAULT_ID,
                selectedBackgroundId =
                    preferences[Keys.SELECTED_BACKGROUND_ID]
                        ?: BackgroundSkin.DEFAULT_ID,
                customPngName = preferences[Keys.CUSTOM_PNG_NAME],
                customPngPath = preferences[Keys.CUSTOM_PNG_PATH].existingFile(),
                customGifName = preferences[Keys.CUSTOM_GIF_NAME],
                customGifPath = preferences[Keys.CUSTOM_GIF_PATH].existingFile(),
                customPipeCapPath = preferences[Keys.CUSTOM_PIPE_CAP_PATH].existingFile(),
                customPipeBodyPath = preferences[Keys.CUSTOM_PIPE_BODY_PATH].existingFile(),
                customBgPath = preferences[Keys.CUSTOM_BG_PATH].existingFile(),
                customBgmPath = customBgmPath,
                customBgmFileName =
                    if (customBgmPath != null) {
                        preferences[Keys.CUSTOM_BGM_FILENAME]
                    } else {
                        null
                    },
                bgmEnabled = preferences[Keys.BGM_ENABLED] ?: true,
                bgmVolume = preferences[Keys.BGM_VOLUME] ?: DEFAULT_BGM_VOLUME,
                sfxEnabled = preferences[Keys.SFX_ENABLED] ?: true,
                sfxVolume = preferences[Keys.SFX_VOLUME] ?: DEFAULT_SFX_VOLUME,
                scoresByDifficulty = scores,
            )
        }

    suspend fun setDifficulty(difficulty: Difficulty) {
        edit { it[Keys.SELECTED_DIFFICULTY] = difficulty.id }
    }

    suspend fun setSelectedCharacter(id: String) {
        edit { it[Keys.SELECTED_CHARACTER_ID] = id }
    }

    suspend fun setSelectedObstacle(id: String) {
        edit { it[Keys.SELECTED_OBSTACLE_ID] = id }
    }

    suspend fun setSelectedBackground(id: String) {
        edit { it[Keys.SELECTED_BACKGROUND_ID] = id }
    }

    suspend fun saveCustomPng(bytes: ByteArray) {
        saveAsset(bytes, CUSTOM_CHARACTER_PNG, Keys.CUSTOM_PNG_PATH)
    }

    suspend fun saveCustomGif(bytes: ByteArray) {
        saveAsset(bytes, CUSTOM_CHARACTER_GIF, Keys.CUSTOM_GIF_PATH)
    }

    suspend fun saveCustomPipeCap(bytes: ByteArray) {
        saveAsset(bytes, CUSTOM_PIPE_CAP_PNG, Keys.CUSTOM_PIPE_CAP_PATH)
    }

    suspend fun saveCustomPipeBody(bytes: ByteArray) {
        saveAsset(bytes, CUSTOM_PIPE_BODY_PNG, Keys.CUSTOM_PIPE_BODY_PATH)
    }

    suspend fun saveCustomBackground(bytes: ByteArray) {
        saveAsset(bytes, CUSTOM_BACKGROUND_PNG, Keys.CUSTOM_BG_PATH)
    }

    suspend fun saveCustomPngName(name: String) {
        val nickname = sanitizeNickname(name)
        edit { preferences ->
            if (nickname == null) {
                preferences.remove(Keys.CUSTOM_PNG_NAME)
            } else {
                preferences[Keys.CUSTOM_PNG_NAME] = nickname
            }
        }
    }

    suspend fun saveCustomGifName(name: String) {
        val nickname = sanitizeNickname(name)
        edit { preferences ->
            if (nickname == null) {
                preferences.remove(Keys.CUSTOM_GIF_NAME)
            } else {
                preferences[Keys.CUSTOM_GIF_NAME] = nickname
            }
        }
    }

    suspend fun saveCustomBgm(
        bytes: ByteArray,
        fileName: String,
        extension: String,
    ) {
        val path =
            withContext(ioDispatcher) {
                deleteCustomBgmFiles()
                File(customAssetsDir, "$CUSTOM_BGM_PREFIX$extension")
                    .apply { writeBytes(bytes) }
                    .absolutePath
            }
        edit {
            it[Keys.CUSTOM_BGM_PATH] = path
            it[Keys.CUSTOM_BGM_FILENAME] = fileName
        }
    }

    suspend fun restoreDefaultBgm() {
        edit {
            it.remove(Keys.CUSTOM_BGM_PATH)
            it.remove(Keys.CUSTOM_BGM_FILENAME)
        }
        withContext(ioDispatcher) { deleteCustomBgmFiles() }
    }

    suspend fun restoreDefaultBackground() {
        edit { it[Keys.SELECTED_BACKGROUND_ID] = BackgroundSkin.DEFAULT_ID }
    }

    suspend fun setBgmEnabled(enabled: Boolean) {
        edit { it[Keys.BGM_ENABLED] = enabled }
    }

    suspend fun setBgmVolume(volume: Float) {
        edit { it[Keys.BGM_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setSfxEnabled(enabled: Boolean) {
        edit { it[Keys.SFX_ENABLED] = enabled }
    }

    suspend fun setSfxVolume(volume: Float) {
        edit { it[Keys.SFX_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    /** Records a finished run, keeping the best score and the newest [MAX_RECENT_SCORES] runs. */
    suspend fun recordScore(
        difficulty: Difficulty,
        score: Int,
    ) {
        edit { preferences ->
            val best = preferences[Keys.highScore(difficulty)] ?: 0
            if (score > best) {
                preferences[Keys.highScore(difficulty)] = score
            }
            val recent = parseScoreList(preferences[Keys.recentScores(difficulty)])
            val trimmed = (listOf(score) + recent).take(MAX_RECENT_SCORES)
            preferences[Keys.recentScores(difficulty)] = encodeScoreList(trimmed)
        }
    }

    private suspend fun edit(block: (MutablePreferences) -> Unit) {
        context.gameDataStore.edit(block)
    }

    private suspend fun saveAsset(
        bytes: ByteArray,
        fileName: String,
        key: Preferences.Key<String>,
    ) {
        val path =
            withContext(ioDispatcher) {
                File(customAssetsDir, fileName).apply { writeBytes(bytes) }.absolutePath
            }
        edit { it[key] = path }
    }

    private fun deleteCustomBgmFiles() {
        customAssetsDir
            .listFiles { file -> file.name.startsWith(CUSTOM_BGM_PREFIX) }
            ?.forEach { it.delete() }
    }

    private fun String?.existingFile(): String? = this?.takeIf { File(it).isFile }

    /**
     * Trims [name] to the maximum nickname length, or returns `null` when nothing is left so the
     * stored preference disappears and the UI falls back to its localised default name.
     */
    private fun sanitizeNickname(name: String): String? =
        name
            .trim()
            .take(CharacterSkin.MAX_CUSTOM_NICKNAME_LENGTH)
            .ifEmpty { null }

    private fun parseScoreList(json: String?): List<Int> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            List(array.length()) { index -> array.getInt(index) }
        }.getOrDefault(emptyList())
    }

    private fun encodeScoreList(scores: List<Int>): String {
        val array = JSONArray()
        scores.forEach { array.put(it) }
        return array.toString()
    }

    private object Keys {
        val SELECTED_DIFFICULTY = stringPreferencesKey("selected_difficulty")
        val SELECTED_CHARACTER_ID = stringPreferencesKey("selected_character_id")
        val SELECTED_OBSTACLE_ID = stringPreferencesKey("selected_obstacle_id")
        val SELECTED_BACKGROUND_ID = stringPreferencesKey("selected_background_id")

        val CUSTOM_PNG_NAME = stringPreferencesKey("custom_png_name")
        val CUSTOM_PNG_PATH = stringPreferencesKey("custom_png_path")
        val CUSTOM_GIF_NAME = stringPreferencesKey("custom_gif_name")
        val CUSTOM_GIF_PATH = stringPreferencesKey("custom_gif_path")
        val CUSTOM_PIPE_CAP_PATH = stringPreferencesKey("custom_pipe_cap_path")
        val CUSTOM_PIPE_BODY_PATH = stringPreferencesKey("custom_pipe_body_path")
        val CUSTOM_BG_PATH = stringPreferencesKey("custom_bg_path")
        val CUSTOM_BGM_PATH = stringPreferencesKey("custom_bgm_path")
        val CUSTOM_BGM_FILENAME = stringPreferencesKey("custom_bgm_filename")

        val BGM_ENABLED = booleanPreferencesKey("bgm_enabled")
        val BGM_VOLUME = floatPreferencesKey("bgm_volume")
        val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")

        fun highScore(difficulty: Difficulty) = intPreferencesKey("high_score_${difficulty.id}")

        fun recentScores(difficulty: Difficulty) =
            stringPreferencesKey("recent_scores_${difficulty.id}")
    }

    private companion object {
        const val CUSTOM_ASSETS_DIRECTORY = "custom_assets"
        const val CUSTOM_CHARACTER_PNG = "custom_bird_static.png"
        const val CUSTOM_CHARACTER_GIF = "custom_bird_dynamic.gif"
        const val CUSTOM_PIPE_CAP_PNG = "custom_pipe_cap.png"
        const val CUSTOM_PIPE_BODY_PNG = "custom_pipe_body.png"
        const val CUSTOM_BACKGROUND_PNG = "custom_bg.png"
        const val CUSTOM_BGM_PREFIX = "custom_bgm."
        const val MAX_RECENT_SCORES = 20
        const val DEFAULT_BGM_VOLUME = 0.55f
        const val DEFAULT_SFX_VOLUME = 0.90f
    }
}
