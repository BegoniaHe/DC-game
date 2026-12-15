package com.aistudio.nightpatrol.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.aistudio.nightpatrol.data.GamePreferencesRepository
import com.aistudio.nightpatrol.di.AppContainer
import com.aistudio.nightpatrol.media.AssetValidator
import com.aistudio.nightpatrol.media.AudioValidationResult
import com.aistudio.nightpatrol.media.CustomAssetSlot
import com.aistudio.nightpatrol.media.GameAudioManager
import com.aistudio.nightpatrol.media.ImageValidationResult
import com.aistudio.nightpatrol.media.SfxType
import com.aistudio.nightpatrol.media.VibrationHelper
import com.aistudio.nightpatrol.model.AppSettingsState
import com.aistudio.nightpatrol.model.Difficulty
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** A validated image waiting for the user to confirm replacing the current asset. */
data class PendingImageUpload(
    val slot: CustomAssetSlot,
    val result: ImageValidationResult,
)

/** Single ViewModel for the whole app: every screen reads the same persisted state. */
class MainViewModel(
    private val repository: GamePreferencesRepository,
    private val audioManager: GameAudioManager,
    private val assetValidator: AssetValidator,
    private val vibrationHelper: VibrationHelper,
) : ViewModel() {
    val appState: StateFlow<AppSettingsState> =
        repository.stateFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = AppSettingsState(),
        )

    private val _pendingImageUpload = MutableStateFlow<PendingImageUpload?>(null)
    val pendingImageUpload: StateFlow<PendingImageUpload?> = _pendingImageUpload.asStateFlow()

    private val _pendingAudioUpload = MutableStateFlow<AudioValidationResult?>(null)
    val pendingAudioUpload: StateFlow<AudioValidationResult?> = _pendingAudioUpload.asStateFlow()

    init {
        viewModelScope.launch {
            appState.collect { state ->
                audioManager.syncConfig(
                    bgmEnabled = state.bgmEnabled,
                    bgmVolume = state.bgmVolume,
                    customBgmPath = state.customBgmPath,
                    sfxEnabled = state.sfxEnabled,
                    sfxVolume = state.sfxVolume,
                )
            }
        }
    }

    fun playButtonSfx() = audioManager.playSfx(SfxType.BUTTON)

    fun playFlapSfx() = audioManager.playSfx(SfxType.FLAP)

    fun playScoreSfx() = audioManager.playSfx(SfxType.SCORE)

    fun playHitSfx() = audioManager.playSfx(SfxType.HIT)

    fun playGameOverSfx() = audioManager.playSfx(SfxType.GAME_OVER)

    fun triggerCollisionVibration() = vibrationHelper.vibrateCollision()

    fun onAppForegroundChanged(foreground: Boolean) {
        audioManager.onForegroundChanged(foreground)
    }

    fun setDifficulty(difficulty: Difficulty) {
        viewModelScope.launch { repository.setDifficulty(difficulty) }
    }

    fun applyCharacterSkin(id: String) {
        viewModelScope.launch { repository.setSelectedCharacter(id) }
    }

    fun applyObstacleSkin(id: String) {
        viewModelScope.launch { repository.setSelectedObstacle(id) }
    }

    fun applyBackgroundSkin(id: String) {
        viewModelScope.launch { repository.setSelectedBackground(id) }
    }

    fun restoreDefaultBackground() {
        viewModelScope.launch { repository.restoreDefaultBackground() }
    }

    fun updateCustomPngName(name: String) {
        viewModelScope.launch { repository.saveCustomPngName(name) }
    }

    fun updateCustomGifName(name: String) {
        viewModelScope.launch { repository.saveCustomGifName(name) }
    }

    fun setBgmEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setBgmEnabled(enabled) }
    }

    fun setBgmVolume(volume: Float) {
        viewModelScope.launch { repository.setBgmVolume(volume) }
    }

    fun setSfxEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSfxEnabled(enabled) }
    }

    fun setSfxVolume(volume: Float) {
        viewModelScope.launch { repository.setSfxVolume(volume) }
    }

    fun restoreDefaultBgm() {
        viewModelScope.launch { repository.restoreDefaultBgm() }
    }

    fun recordScore(
        difficulty: Difficulty,
        score: Int,
    ) {
        viewModelScope.launch { repository.recordScore(difficulty, score) }
    }

    /** Validates the picked image off the main thread and stages it for confirmation. */
    fun validatePickedImage(
        uri: Uri,
        slot: CustomAssetSlot,
    ) {
        viewModelScope.launch {
            val result =
                withContext(Dispatchers.Default) {
                    assetValidator.validateImage(uri, slot)
                }
            _pendingImageUpload.value = PendingImageUpload(slot, result)
        }
    }

    fun confirmImageUpload() {
        val pending = _pendingImageUpload.value ?: return
        viewModelScope.launch {
            when (val result = pending.result) {
                is ImageValidationResult.ValidPng -> {
                    savePngAsset(pending.slot, result.bytes)
                }

                is ImageValidationResult.ValidGif -> {
                    if (pending.slot == CustomAssetSlot.CHARACTER_GIF) {
                        repository.saveCustomGif(result.bytes)
                    }
                }

                is ImageValidationResult.Invalid -> {
                    // Nothing to persist: an invalid pick can only be dismissed.
                }
            }
            _pendingImageUpload.value = null
        }
    }

    fun dismissImageUpload() {
        _pendingImageUpload.value = null
    }

    fun validatePickedAudio(uri: Uri) {
        viewModelScope.launch {
            _pendingAudioUpload.value =
                withContext(Dispatchers.Default) {
                    assetValidator.validateAudio(uri)
                }
        }
    }

    fun confirmAudioUpload() {
        val result = _pendingAudioUpload.value as? AudioValidationResult.Valid ?: return
        viewModelScope.launch {
            repository.saveCustomBgm(result.bytes, result.fileName, result.extension)
            _pendingAudioUpload.value = null
        }
    }

    fun dismissAudioUpload() {
        _pendingAudioUpload.value = null
    }

    override fun onCleared() {
        audioManager.release()
    }

    private suspend fun savePngAsset(
        slot: CustomAssetSlot,
        bytes: ByteArray,
    ) {
        when (slot) {
            CustomAssetSlot.CHARACTER_PNG -> repository.saveCustomPng(bytes)
            CustomAssetSlot.PIPE_CAP -> repository.saveCustomPipeCap(bytes)
            CustomAssetSlot.PIPE_BODY -> repository.saveCustomPipeBody(bytes)
            CustomAssetSlot.BACKGROUND_PNG -> repository.saveCustomBackground(bytes)
            CustomAssetSlot.CHARACTER_GIF, CustomAssetSlot.BGM_AUDIO -> Unit
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    MainViewModel(
                        repository = container.preferencesRepository,
                        audioManager = container.audioManager,
                        assetValidator = container.assetValidator,
                        vibrationHelper = container.vibrationHelper,
                    )
                }
            }
    }
}
