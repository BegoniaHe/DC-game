package com.aistudio.nightpatrol.media

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.aistudio.nightpatrol.R
import java.io.File

/**
 * Owns background music and sound effects.
 *
 * All methods are called from the main thread. [MediaPlayer] is prepared asynchronously so
 * that a large user-supplied track never blocks the UI thread.
 */
class GameAudioManager(
    context: Context,
) {
    private val appContext: Context = context.applicationContext

    private val soundPool: SoundPool =
        SoundPool
            .Builder()
            .setMaxStreams(SFX_MAX_STREAMS)
            .setAudioAttributes(
                AudioAttributes
                    .Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            ).build()

    private val sfxIds: Map<SfxType, Int> =
        buildMap {
            put(SfxType.FLAP, soundPool.load(appContext, R.raw.sfx_flap, 1))
            put(SfxType.SCORE, soundPool.load(appContext, R.raw.sfx_score, 1))
            put(SfxType.HIT, soundPool.load(appContext, R.raw.sfx_hit, 1))
            put(SfxType.GAME_OVER, soundPool.load(appContext, R.raw.sfx_gameover, 1))
            put(SfxType.BUTTON, soundPool.load(appContext, R.raw.sfx_button, 1))
        }

    private var bgmPlayer: MediaPlayer? = null
    private var bgmPrepared = false
    private var bgmEnabled = true
    private var bgmVolume = 0f
    private var currentCustomBgmPath: String? = null
    private var isAppForeground = true

    private var sfxEnabled = true
    private var sfxVolume = 0f

    /**
     * Applies persisted audio settings. The player is only rebuilt when the track actually
     * changes, so a volume slider drag does not restart the music.
     */
    fun syncConfig(
        bgmEnabled: Boolean,
        bgmVolume: Float,
        customBgmPath: String?,
        sfxEnabled: Boolean,
        sfxVolume: Float,
    ) {
        this.bgmEnabled = bgmEnabled
        this.bgmVolume = bgmVolume.coerceIn(0f, 1f)
        this.sfxEnabled = sfxEnabled
        this.sfxVolume = sfxVolume.coerceIn(0f, 1f)

        val sourceChanged = currentCustomBgmPath != customBgmPath || bgmPlayer == null
        if (sourceChanged) {
            currentCustomBgmPath = customBgmPath
            rebuildBgmPlayer()
        } else {
            applyBgmPlaybackState()
        }
    }

    fun onForegroundChanged(foreground: Boolean) {
        isAppForeground = foreground
        applyBgmPlaybackState()
    }

    fun playSfx(type: SfxType) {
        if (!sfxEnabled || sfxVolume <= MIN_AUDIBLE_VOLUME) return
        val soundId = sfxIds[type] ?: return
        // SoundPool silently ignores samples that have not finished loading yet.
        soundPool.play(soundId, sfxVolume, sfxVolume, SFX_PRIORITY, 0, 1f)
    }

    fun release() {
        releaseBgmPlayer()
        runCatching { soundPool.release() }
    }

    private fun rebuildBgmPlayer() {
        releaseBgmPlayer()

        val player = MediaPlayer()
        val configured =
            runCatching {
                configureBgmPlayer(player)
            }.isSuccess
        if (!configured) {
            runCatching { player.release() }
            return
        }

        bgmPlayer = player
        bgmPrepared = false
        runCatching { player.prepareAsync() }
        applyBgmPlaybackState()
    }

    private fun configureBgmPlayer(player: MediaPlayer) {
        player.setAudioAttributes(
            AudioAttributes
                .Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build(),
        )

        val customPath = currentCustomBgmPath
        if (customPath != null && File(customPath).isFile) {
            player.setDataSource(customPath)
        } else {
            appContext.resources.openRawResourceFd(R.raw.bgm_main).use { descriptor ->
                player.setDataSource(
                    descriptor.fileDescriptor,
                    descriptor.startOffset,
                    descriptor.length,
                )
            }
        }

        player.isLooping = true
        player.setOnPreparedListener { prepared ->
            if (prepared === bgmPlayer) {
                bgmPrepared = true
                applyBgmPlaybackState()
            }
        }
        player.setOnErrorListener { failed, _, _ ->
            if (failed === bgmPlayer) {
                bgmPrepared = false
            }
            true
        }
    }

    private fun applyBgmPlaybackState() {
        val player = bgmPlayer ?: return
        if (!bgmPrepared) return
        runCatching {
            player.setVolume(bgmVolume, bgmVolume)
            val shouldPlay = bgmEnabled && isAppForeground
            if (shouldPlay && !player.isPlaying) {
                player.start()
            } else if (!shouldPlay && player.isPlaying) {
                player.pause()
            }
        }
    }

    private fun releaseBgmPlayer() {
        val player = bgmPlayer
        bgmPlayer = null
        bgmPrepared = false
        if (player == null) return
        runCatching {
            player.setOnPreparedListener(null)
            player.setOnErrorListener(null)
            if (player.isPlaying) {
                player.stop()
            }
            player.release()
        }
    }

    private companion object {
        const val SFX_MAX_STREAMS = 6
        const val SFX_PRIORITY = 1
        const val MIN_AUDIBLE_VOLUME = 0.001f
    }
}
