package com.aistudio.nightpatrol.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.aistudio.nightpatrol.ui.screens.HighScoresScreen
import com.aistudio.nightpatrol.ui.screens.HomeScreen
import com.aistudio.nightpatrol.ui.screens.RecentScoresScreen
import com.aistudio.nightpatrol.ui.screens.SettingsScreen
import com.aistudio.nightpatrol.ui.screens.game.GameScreen
import com.aistudio.nightpatrol.ui.screens.skins.SkinSelectionScreen
import com.aistudio.nightpatrol.viewmodel.MainViewModel

/** Wires every screen to the shared [MainViewModel] and to the navigation graph. */
@Composable
fun NightPatrolNavHost(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val appState by viewModel.appState.collectAsStateWithLifecycle()
    val pendingImageUpload by viewModel.pendingImageUpload.collectAsStateWithLifecycle()
    val pendingAudioUpload by viewModel.pendingAudioUpload.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = NightPatrolDestination.HOME,
    ) {
        composable(NightPatrolDestination.HOME) {
            HomeScreen(
                appState = appState,
                onSelectDifficulty = viewModel::setDifficulty,
                onStartGame = { navController.navigate(NightPatrolDestination.GAME) },
                onOpenHighScores = { navController.navigate(NightPatrolDestination.HIGH_SCORES) },
                onOpenRecentScores = {
                    navController.navigate(NightPatrolDestination.RECENT_SCORES)
                },
                onOpenSkins = { navController.navigate(NightPatrolDestination.SKINS) },
                onOpenSettings = { navController.navigate(NightPatrolDestination.SETTINGS) },
                onPlayButtonSfx = viewModel::playButtonSfx,
            )
        }

        composable(NightPatrolDestination.GAME) {
            GameScreen(
                appState = appState,
                onPlayFlap = viewModel::playFlapSfx,
                onPlayScore = viewModel::playScoreSfx,
                onPlayHit = viewModel::playHitSfx,
                onPlayGameOver = viewModel::playGameOverSfx,
                onPlayButton = viewModel::playButtonSfx,
                onTriggerVibration = viewModel::triggerCollisionVibration,
                onRecordScore = { score ->
                    viewModel.recordScore(appState.selectedDifficulty, score)
                },
                onExitToHome = { navController.popBackStack() },
            )
        }

        composable(NightPatrolDestination.HIGH_SCORES) {
            HighScoresScreen(
                appState = appState,
                onPlayButtonSfx = viewModel::playButtonSfx,
                onBack = { navController.popBackStack() },
            )
        }

        composable(NightPatrolDestination.RECENT_SCORES) {
            RecentScoresScreen(
                appState = appState,
                onPlayButtonSfx = viewModel::playButtonSfx,
                onBack = { navController.popBackStack() },
            )
        }

        composable(NightPatrolDestination.SKINS) {
            SkinSelectionScreen(
                appState = appState,
                pendingImageUpload = pendingImageUpload,
                onApplyCharacter = viewModel::applyCharacterSkin,
                onApplyObstacle = viewModel::applyObstacleSkin,
                onApplyBackground = viewModel::applyBackgroundSkin,
                onRestoreDefaultBackground = viewModel::restoreDefaultBackground,
                onSaveCustomPngName = viewModel::updateCustomPngName,
                onSaveCustomGifName = viewModel::updateCustomGifName,
                onPickImage = viewModel::validatePickedImage,
                onConfirmImageUpload = viewModel::confirmImageUpload,
                onDismissImageUpload = viewModel::dismissImageUpload,
                onPlayButtonSfx = viewModel::playButtonSfx,
                onBack = { navController.popBackStack() },
            )
        }

        composable(NightPatrolDestination.SETTINGS) {
            SettingsScreen(
                appState = appState,
                pendingAudioUpload = pendingAudioUpload,
                onSetBgmEnabled = viewModel::setBgmEnabled,
                onSetBgmVolume = viewModel::setBgmVolume,
                onSetSfxEnabled = viewModel::setSfxEnabled,
                onSetSfxVolume = viewModel::setSfxVolume,
                onPickCustomBgm = viewModel::validatePickedAudio,
                onConfirmCustomBgm = viewModel::confirmAudioUpload,
                onDismissCustomBgm = viewModel::dismissAudioUpload,
                onRestoreDefaultBgm = viewModel::restoreDefaultBgm,
                onPlayButtonSfx = viewModel::playButtonSfx,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
