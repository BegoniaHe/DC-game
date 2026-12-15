package com.aistudio.nightpatrol.di

import android.content.Context
import com.aistudio.nightpatrol.data.GamePreferencesRepository
import com.aistudio.nightpatrol.media.AssetValidator
import com.aistudio.nightpatrol.media.GameAudioManager
import com.aistudio.nightpatrol.media.VibrationHelper

/**
 * Manual dependency container.
 *
 * The graph is a handful of long-lived objects, so plain constructor injection is clearer and
 * cheaper than a DI framework, and it keeps [com.aistudio.nightpatrol.viewmodel.MainViewModel]
 * free of `Application` references.
 */
class AppContainer(
    context: Context,
) {
    private val appContext: Context = context.applicationContext

    val preferencesRepository: GamePreferencesRepository = GamePreferencesRepository(appContext)

    val audioManager: GameAudioManager = GameAudioManager(appContext)

    val assetValidator: AssetValidator = AssetValidator(appContext)

    val vibrationHelper: VibrationHelper = VibrationHelper(appContext)
}
