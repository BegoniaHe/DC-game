package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HighScoresScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RecentScoresScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SkinSelectionScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MainViewModel

object Routes {
    const val HOME = "home"
    const val GAME = "game"
    const val HIGH_SCORES = "high_scores"
    const val RECENT_SCORES = "recent_scores"
    const val SKINS = "skins"
    const val SETTINGS = "settings"
}

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                NightPatrolApp(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppForegroundChanged(true)
    }

    override fun onPause() {
        super.onPause()
        viewModel.onAppForegroundChanged(false)
    }
}

@Composable
fun NightPatrolApp(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val appState by viewModel.appState.collectAsStateWithLifecycle()
    val pendingImageUpload by viewModel.pendingImageUpload.collectAsStateWithLifecycle()
    val pendingAudioUpload by viewModel.pendingAudioUpload.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                appState = appState,
                onSelectDifficulty = viewModel::setDifficulty,
                onStartGame = { navController.navigate(Routes.GAME) },
                onOpenHighScores = { navController.navigate(Routes.HIGH_SCORES) },
                onOpenRecentScores = { navController.navigate(Routes.RECENT_SCORES) },
                onOpenSkins = { navController.navigate(Routes.SKINS) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onPlayButtonSfx = viewModel::playButtonSfx
            )
        }
        composable(Routes.GAME) {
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
                onExitToHome = { navController.popBackStack() }
            )
        }
        composable(Routes.HIGH_SCORES) {
            HighScoresScreen(
                appState = appState,
                onPlayButtonSfx = viewModel::playButtonSfx,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.RECENT_SCORES) {
            RecentScoresScreen(
                appState = appState,
                onPlayButtonSfx = viewModel::playButtonSfx,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.SKINS) {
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
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.SETTINGS) {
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
                onBack = { navController.popBackStack() }
            )
        }
    }
}
