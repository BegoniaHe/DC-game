package com.example.model

import androidx.annotation.DrawableRes
import com.example.R

enum class Difficulty(
    val id: String,
    val displayName: String,
    val gravity: Float,
    val obstacleSpeed: Float,
    val gapHeightPx: Float,
    val flapForce: Float
) {
    EASY("easy", "简单", 0.13f, 1.45f, 225f, -4.2f),
    NORMAL("normal", "普通", 0.15f, 1.70f, 210f, -4.4f),
    MEDIUM("medium", "中等", 0.17f, 1.90f, 195f, -4.6f),
    HARD("hard", "困难", 0.19f, 2.15f, 160f, -4.8f);

    companion object {
        fun fromId(id: String?): Difficulty = entries.find { it.id == id } ?: NORMAL
    }
}

enum class SkinCategory(val title: String) {
    VIGILANTE("义警"),
    OBSTACLE("障碍"),
    BACKGROUND("背景")
}

sealed class CharacterSkin(
    open val id: String,
    open val name: String,
    open val isCustom: Boolean,
    open val isAnimatedGif: Boolean
) {
    data class BuiltIn(
        override val id: String,
        override val name: String,
        @DrawableRes val resId: Int
    ) : CharacterSkin(id, name, isCustom = false, isAnimatedGif = false)

    data class CustomStaticPng(
        override val name: String,
        val filePath: String?
    ) : CharacterSkin(CUSTOM_PNG_ID, name, isCustom = true, isAnimatedGif = false)

    data class CustomDynamicGif(
        override val name: String,
        val filePath: String?
    ) : CharacterSkin(CUSTOM_GIF_ID, name, isCustom = true, isAnimatedGif = true)

    companion object {
        const val DEFAULT_ID = "bird_01"
        const val CUSTOM_PNG_ID = "custom_png"
        const val CUSTOM_GIF_ID = "custom_gif"
        const val DEFAULT_CUSTOM_PNG_NAME = "自定义静态"
        const val DEFAULT_CUSTOM_GIF_NAME = "自定义动态"
        const val MAX_CUSTOM_NICKNAME_LENGTH = 8

        val builtIns: List<BuiltIn> = listOf(
            BuiltIn("bird_01", "蝙蝠侠_布鲁斯", R.drawable.bird_01),
            BuiltIn("bird_02", "夜翼_迪克", R.drawable.bird_02),
            BuiltIn("bird_03", "红头罩_杰森", R.drawable.bird_03),
            BuiltIn("bird_04", "红罗宾_提姆", R.drawable.bird_04),
            BuiltIn("bird_05", "罗宾_达米安", R.drawable.bird_05),
            BuiltIn("bird_06", "超级小子_小乔", R.drawable.bird_06),
            BuiltIn("bird_07", "超级小子_康纳", R.drawable.bird_07),
            BuiltIn("bird_08", "超人_克拉克", R.drawable.bird_08)
        )
    }
}

sealed class ObstacleSkin(
    open val id: String,
    open val name: String,
    open val isCustom: Boolean
) {
    data class BuiltIn(
        override val id: String,
        override val name: String,
        @DrawableRes val capResId: Int,
        @DrawableRes val bodyResId: Int
    ) : ObstacleSkin(id, name, isCustom = false)

    data class Custom(
        val capPath: String?,
        val bodyPath: String?
    ) : ObstacleSkin(CUSTOM_ID, "自定义障碍", isCustom = true)

    companion object {
        const val DEFAULT_ID = "pipe_01"
        const val CUSTOM_ID = "custom_pipe"

        val builtIns: List<BuiltIn> = listOf(
            BuiltIn("pipe_01", "哥谭亮窗大厦", R.drawable.pipe_01_cap, R.drawable.pipe_01_body),
            BuiltIn("pipe_02", "暗夜蝙蝠塔", R.drawable.pipe_02_cap, R.drawable.pipe_02_body),
            BuiltIn("pipe_03", "红头罩高塔", R.drawable.pipe_03_cap, R.drawable.pipe_03_body),
            BuiltIn("pipe_04", "哨兵黄线塔", R.drawable.pipe_04_cap, R.drawable.pipe_04_body)
        )
    }
}

sealed class BackgroundSkin(
    open val id: String,
    open val name: String,
    open val isCustom: Boolean
) {
    data class BuiltIn(
        override val id: String,
        override val name: String,
        @DrawableRes val resId: Int,
        val seamlessNote: String? = null
    ) : BackgroundSkin(id, name, isCustom = false)

    data class Custom(
        val filePath: String?
    ) : BackgroundSkin(CUSTOM_ID, "自定义背景", isCustom = true)

    companion object {
        const val DEFAULT_ID = "bg_01"
        const val CUSTOM_ID = "custom_bg"

        val builtIns: List<BuiltIn> = listOf(
            BuiltIn("bg_01", "01号 深红哥谭", R.drawable.bg_01, "底部边缘建筑轮廓存在轻微色差"),
            BuiltIn("bg_02", "02号 炽红哥谭", R.drawable.bg_02, "底部边缘建筑轮廓存在轻微色差"),
            BuiltIn("bg_03", "03号 霓虹幽蓝", R.drawable.bg_03, "底角存在极细微接缝像素"),
            BuiltIn("bg_04", "04号 灰雾都市", R.drawable.bg_04),
            BuiltIn("bg_05", "05号 暗红天际", R.drawable.bg_05),
            BuiltIn("bg_06", "06号 赤红天际", R.drawable.bg_06),
            BuiltIn("bg_07", "07号 墨绿天际", R.drawable.bg_07),
            BuiltIn("bg_08", "08号 深蓝天际", R.drawable.bg_08)
        )
    }
}

data class DifficultyScores(
    val highScore: Int = 0,
    val recentScores: List<Int> = emptyList()
)

data class AppSettingsState(
    val selectedDifficulty: Difficulty = Difficulty.NORMAL,
    val selectedCharacterId: String = CharacterSkin.DEFAULT_ID,
    val selectedObstacleId: String = ObstacleSkin.DEFAULT_ID,
    val selectedBackgroundId: String = BackgroundSkin.DEFAULT_ID,
    val customPngName: String = CharacterSkin.DEFAULT_CUSTOM_PNG_NAME,
    val customPngPath: String? = null,
    val customGifName: String = CharacterSkin.DEFAULT_CUSTOM_GIF_NAME,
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
    val scoresByDifficulty: Map<Difficulty, DifficultyScores> = Difficulty.entries.associateWith { DifficultyScores() }
) {
    fun resolveActiveCharacter(): CharacterSkin {
        return when (selectedCharacterId) {
            CharacterSkin.CUSTOM_PNG_ID -> if (customPngPath != null) {
                CharacterSkin.CustomStaticPng(customPngName, customPngPath)
            } else CharacterSkin.builtIns.first()
            CharacterSkin.CUSTOM_GIF_ID -> if (customGifPath != null) {
                CharacterSkin.CustomDynamicGif(customGifName, customGifPath)
            } else CharacterSkin.builtIns.first()
            else -> CharacterSkin.builtIns.find { it.id == selectedCharacterId } ?: CharacterSkin.builtIns.first()
        }
    }

    fun resolveActiveObstacle(): ObstacleSkin {
        return if (selectedObstacleId == ObstacleSkin.CUSTOM_ID && customPipeCapPath != null && customPipeBodyPath != null) {
            ObstacleSkin.Custom(customPipeCapPath, customPipeBodyPath)
        } else {
            ObstacleSkin.builtIns.find { it.id == selectedObstacleId } ?: ObstacleSkin.builtIns.first()
        }
    }

    fun resolveActiveBackground(): BackgroundSkin {
        return if (selectedBackgroundId == BackgroundSkin.CUSTOM_ID && customBgPath != null) {
            BackgroundSkin.Custom(customBgPath)
        } else {
            BackgroundSkin.builtIns.find { it.id == selectedBackgroundId } ?: BackgroundSkin.builtIns.first()
        }
    }
}
