package com.aistudio.nightpatrol.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.aistudio.nightpatrol.R

enum class Difficulty(
    val id: String,
    @StringRes val labelRes: Int,
    val gravity: Float,
    val obstacleSpeed: Float,
    val gapHeightPx: Float,
    val flapForce: Float,
) {
    EASY("easy", R.string.difficulty_easy, 0.13f, 1.45f, 225f, -4.2f),
    NORMAL("normal", R.string.difficulty_normal, 0.15f, 1.70f, 210f, -4.4f),
    MEDIUM("medium", R.string.difficulty_medium, 0.17f, 1.90f, 195f, -4.6f),
    HARD("hard", R.string.difficulty_hard, 0.19f, 2.15f, 160f, -4.8f),
    ;

    companion object {
        fun fromId(id: String?): Difficulty = entries.find { it.id == id } ?: NORMAL
    }
}

enum class SkinCategory(
    @StringRes val titleRes: Int,
) {
    VIGILANTE(R.string.skin_category_vigilante),
    OBSTACLE(R.string.skin_category_obstacle),
    BACKGROUND(R.string.skin_category_background),
}

sealed class CharacterSkin(
    open val id: String,
    open val isCustom: Boolean,
    open val isAnimatedGif: Boolean,
) {
    data class BuiltIn(
        override val id: String,
        @StringRes val nameRes: Int,
        @DrawableRes val resId: Int,
    ) : CharacterSkin(id, isCustom = false, isAnimatedGif = false)

    /** [name] is `null` while the user has not renamed the slot; the UI shows the default then. */
    data class CustomStaticPng(
        val name: String?,
        val filePath: String?,
    ) : CharacterSkin(CUSTOM_PNG_ID, isCustom = true, isAnimatedGif = false)

    /** [name] is `null` while the user has not renamed the slot; the UI shows the default then. */
    data class CustomDynamicGif(
        val name: String?,
        val filePath: String?,
    ) : CharacterSkin(CUSTOM_GIF_ID, isCustom = true, isAnimatedGif = true)

    companion object {
        const val DEFAULT_ID = "bird_01"
        const val CUSTOM_PNG_ID = "custom_png"
        const val CUSTOM_GIF_ID = "custom_gif"
        const val MAX_CUSTOM_NICKNAME_LENGTH = 8

        /** Nickname shown for the custom static slot until the user types their own. */
        @StringRes
        val DEFAULT_CUSTOM_PNG_NAME_RES = R.string.skin_custom_static_default_name

        /** Nickname shown for the custom animated slot until the user types their own. */
        @StringRes
        val DEFAULT_CUSTOM_GIF_NAME_RES = R.string.skin_custom_dynamic_default_name

        val builtIns: List<BuiltIn> =
            listOf(
                BuiltIn("bird_01", R.string.skin_character_bird_01, R.drawable.bird_01),
                BuiltIn("bird_02", R.string.skin_character_bird_02, R.drawable.bird_02),
                BuiltIn("bird_03", R.string.skin_character_bird_03, R.drawable.bird_03),
                BuiltIn("bird_04", R.string.skin_character_bird_04, R.drawable.bird_04),
                BuiltIn("bird_05", R.string.skin_character_bird_05, R.drawable.bird_05),
                BuiltIn("bird_06", R.string.skin_character_bird_06, R.drawable.bird_06),
                BuiltIn("bird_07", R.string.skin_character_bird_07, R.drawable.bird_07),
                BuiltIn("bird_08", R.string.skin_character_bird_08, R.drawable.bird_08),
            )
    }
}

sealed class ObstacleSkin(
    open val id: String,
    @StringRes open val nameRes: Int,
    open val isCustom: Boolean,
) {
    data class BuiltIn(
        override val id: String,
        @StringRes override val nameRes: Int,
        @DrawableRes val capResId: Int,
        @DrawableRes val bodyResId: Int,
    ) : ObstacleSkin(id, nameRes, isCustom = false)

    data class Custom(
        val capPath: String?,
        val bodyPath: String?,
    ) : ObstacleSkin(CUSTOM_ID, R.string.skin_custom_obstacle_name, isCustom = true) {
        /** A custom obstacle is only usable once both halves have been uploaded. */
        val isComplete: Boolean
            get() = capPath != null && bodyPath != null
    }

    companion object {
        const val DEFAULT_ID = "pipe_01"
        const val CUSTOM_ID = "custom_pipe"

        val builtIns: List<BuiltIn> =
            listOf(
                BuiltIn(
                    "pipe_01",
                    R.string.skin_obstacle_pipe_01,
                    R.drawable.pipe_01_cap,
                    R.drawable.pipe_01_body,
                ),
                BuiltIn(
                    "pipe_02",
                    R.string.skin_obstacle_pipe_02,
                    R.drawable.pipe_02_cap,
                    R.drawable.pipe_02_body,
                ),
                BuiltIn(
                    "pipe_03",
                    R.string.skin_obstacle_pipe_03,
                    R.drawable.pipe_03_cap,
                    R.drawable.pipe_03_body,
                ),
                BuiltIn(
                    "pipe_04",
                    R.string.skin_obstacle_pipe_04,
                    R.drawable.pipe_04_cap,
                    R.drawable.pipe_04_body,
                ),
            )
    }
}

sealed class BackgroundSkin(
    open val id: String,
    @StringRes open val nameRes: Int,
    open val isCustom: Boolean,
) {
    data class BuiltIn(
        override val id: String,
        @StringRes override val nameRes: Int,
        @DrawableRes val resId: Int,
        @StringRes val seamlessNoteRes: Int? = null,
    ) : BackgroundSkin(id, nameRes, isCustom = false)

    data class Custom(
        val filePath: String?,
    ) : BackgroundSkin(CUSTOM_ID, R.string.skin_custom_background_name, isCustom = true)

    companion object {
        const val DEFAULT_ID = "bg_01"
        const val CUSTOM_ID = "custom_bg"

        val builtIns: List<BuiltIn> =
            listOf(
                BuiltIn(
                    "bg_01",
                    R.string.skin_background_bg_01,
                    R.drawable.bg_01,
                    R.string.skin_background_bottom_edge_note,
                ),
                BuiltIn(
                    "bg_02",
                    R.string.skin_background_bg_02,
                    R.drawable.bg_02,
                    R.string.skin_background_bottom_edge_note,
                ),
                BuiltIn(
                    "bg_03",
                    R.string.skin_background_bg_03,
                    R.drawable.bg_03,
                    R.string.skin_background_corner_seam_note,
                ),
                BuiltIn("bg_04", R.string.skin_background_bg_04, R.drawable.bg_04),
                BuiltIn("bg_05", R.string.skin_background_bg_05, R.drawable.bg_05),
                BuiltIn("bg_06", R.string.skin_background_bg_06, R.drawable.bg_06),
                BuiltIn("bg_07", R.string.skin_background_bg_07, R.drawable.bg_07),
                BuiltIn("bg_08", R.string.skin_background_bg_08, R.drawable.bg_08),
            )
    }
}

data class DifficultyScores(
    val highScore: Int = 0,
    val recentScores: List<Int> = emptyList(),
)

data class AppSettingsState(
    val selectedDifficulty: Difficulty = Difficulty.NORMAL,
    val selectedCharacterId: String = CharacterSkin.DEFAULT_ID,
    val selectedObstacleId: String = ObstacleSkin.DEFAULT_ID,
    val selectedBackgroundId: String = BackgroundSkin.DEFAULT_ID,
    val customPngName: String? = null,
    val customPngPath: String? = null,
    val customGifName: String? = null,
    val customGifPath: String? = null,
    val customPipeCapPath: String? = null,
    val customPipeBodyPath: String? = null,
    val customBgPath: String? = null,
    val customBgmPath: String? = null,
    val customBgmFileName: String? = null,
    val bgmEnabled: Boolean = true,
    val bgmVolume: Float = 0.55f,
    val sfxEnabled: Boolean = true,
    val sfxVolume: Float = 0.90f,
    val scoresByDifficulty: Map<Difficulty, DifficultyScores> =
        Difficulty.entries.associateWith { DifficultyScores() },
) {
    fun resolveActiveCharacter(): CharacterSkin =
        when (selectedCharacterId) {
            CharacterSkin.CUSTOM_PNG_ID -> {
                if (customPngPath != null) {
                    CharacterSkin.CustomStaticPng(customPngName, customPngPath)
                } else {
                    CharacterSkin.builtIns.first()
                }
            }

            CharacterSkin.CUSTOM_GIF_ID -> {
                if (customGifPath != null) {
                    CharacterSkin.CustomDynamicGif(customGifName, customGifPath)
                } else {
                    CharacterSkin.builtIns.first()
                }
            }

            else -> {
                CharacterSkin.builtIns.find { it.id == selectedCharacterId }
                    ?: CharacterSkin.builtIns.first()
            }
        }

    fun resolveActiveObstacle(): ObstacleSkin =
        if (selectedObstacleId == ObstacleSkin.CUSTOM_ID &&
            customPipeCapPath != null &&
            customPipeBodyPath != null
        ) {
            ObstacleSkin.Custom(customPipeCapPath, customPipeBodyPath)
        } else {
            ObstacleSkin.builtIns.find { it.id == selectedObstacleId }
                ?: ObstacleSkin.builtIns.first()
        }

    fun resolveActiveBackground(): BackgroundSkin =
        if (selectedBackgroundId == BackgroundSkin.CUSTOM_ID && customBgPath != null) {
            BackgroundSkin.Custom(customBgPath)
        } else {
            BackgroundSkin.builtIns.find { it.id == selectedBackgroundId }
                ?: BackgroundSkin.builtIns.first()
        }
}
