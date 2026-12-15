package com.example.media

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.R
import java.io.File

enum class SfxType {
    FLAP,
    SCORE,
    HIT,
    GAME_OVER,
    BUTTON
}

class GameAudioManager(context: Context) {
    private val appContext = context.applicationContext

    private var bgmPlayer: MediaPlayer? = null
    private var bgmEnabled = true
    private var bgmVolume = 0.55f
    private var currentCustomBgmPath: String? = null
    private var isAppForeground = true

    private var sfxEnabled = true
    private var sfxVolume = 0.90f

    private val soundPool: SoundPool
    private val sfxMap = mutableMapOf<SfxType, Int>()
    private val loadedIds = mutableSetOf<Int>()

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(attrs)
            .build()
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedIds.add(sampleId)
            }
        }
        sfxMap[SfxType.FLAP] = soundPool.load(appContext, R.raw.sfx_flap, 1)
        sfxMap[SfxType.SCORE] = soundPool.load(appContext, R.raw.sfx_score, 1)
        sfxMap[SfxType.HIT] = soundPool.load(appContext, R.raw.sfx_hit, 1)
        sfxMap[SfxType.GAME_OVER] = soundPool.load(appContext, R.raw.sfx_gameover, 1)
        sfxMap[SfxType.BUTTON] = soundPool.load(appContext, R.raw.sfx_button, 1)
    }

    fun syncConfig(
        bgmEnabled: Boolean,
        bgmVolume: Float,
        customBgmPath: String?,
        sfxEnabled: Boolean,
        sfxVolume: Float
    ) {
        val bgmSourceChanged = currentCustomBgmPath != customBgmPath || bgmPlayer == null
        this.bgmEnabled = bgmEnabled
        this.bgmVolume = bgmVolume.coerceIn(0f, 1f)
        this.sfxEnabled = sfxEnabled
        this.sfxVolume = sfxVolume.coerceIn(0f, 1f)

        if (bgmSourceChanged) {
            currentCustomBgmPath = customBgmPath
            rebuildBgmPlayer()
        } else {
            applyBgmPlaybackState()
        }
    }

    private fun rebuildBgmPlayer() {
        bgmPlayer?.let {
            runCatching {
                if (it.isPlaying) it.stop()
                it.release()
            }
        }
        bgmPlayer = null

        val path = currentCustomBgmPath
        val player = runCatching {
            if (path != null && File(path).exists()) {
                MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    setDataSource(path)
                    isLooping = true
                    prepare()
                }
            } else {
                MediaPlayer.create(appContext, R.raw.bgm_main)?.apply {
                    isLooping = true
                }
            }
        }.getOrNull() ?: runCatching {
            MediaPlayer.create(appContext, R.raw.bgm_main)?.apply {
                isLooping = true
            }
        }.getOrNull()

        bgmPlayer = player
        applyBgmPlaybackState()
    }

    private fun applyBgmPlaybackState() {
        val player = bgmPlayer ?: return
        runCatching {
            player.setVolume(bgmVolume, bgmVolume)
            if (bgmEnabled && isAppForeground) {
                if (!player.isPlaying) {
                    player.start()
                }
            } else {
                if (player.isPlaying) {
                    player.pause()
                }
            }
        }
    }

    fun onForegroundChanged(foreground: Boolean) {
        isAppForeground = foreground
        applyBgmPlaybackState()
    }

    fun playSfx(type: SfxType) {
        if (!sfxEnabled || sfxVolume <= 0.001f) return
        val soundId = sfxMap[type] ?: return
        if (soundId !in loadedIds) {
            // Even if callback wasn't recorded yet, attempt play safely
            soundPool.play(soundId, sfxVolume, sfxVolume, 1, 0, 1f)
            return
        }
        soundPool.play(soundId, sfxVolume, sfxVolume, 1, 0, 1f)
    }

    fun release() {
        runCatching {
            bgmPlayer?.stop()
            bgmPlayer?.release()
        }
        bgmPlayer = null
        runCatching { soundPool.release() }
    }
}

object VibrationHelper {
    fun vibrateCollision(context: Context, durationMs: Long = 120L) {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator == null || !vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        }
    }
}
