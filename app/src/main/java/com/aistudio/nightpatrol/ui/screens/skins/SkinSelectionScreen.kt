package com.aistudio.nightpatrol.ui.screens.skins

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aistudio.nightpatrol.R
import com.aistudio.nightpatrol.media.CustomAssetSlot
import com.aistudio.nightpatrol.model.AppSettingsState
import com.aistudio.nightpatrol.model.SkinCategory
import com.aistudio.nightpatrol.ui.components.AdaptiveContentContainer
import com.aistudio.nightpatrol.ui.components.ImageValidationPreviewDialog
import com.aistudio.nightpatrol.ui.components.title
import com.aistudio.nightpatrol.ui.theme.BatGold
import com.aistudio.nightpatrol.ui.theme.GothamMidnight
import com.aistudio.nightpatrol.ui.theme.GothamSurface
import com.aistudio.nightpatrol.ui.theme.InkPrimary
import com.aistudio.nightpatrol.ui.theme.InkSecondary
import com.aistudio.nightpatrol.viewmodel.PendingImageUpload

/**
 * Skin picker shell: the category tabs, the shared image picker wiring and the validation
 * dialog. Each tab body lives in its own `*CategoryContent` file.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkinSelectionScreen(
    appState: AppSettingsState,
    pendingImageUpload: PendingImageUpload?,
    onApplyCharacter: (String) -> Unit,
    onApplyObstacle: (String) -> Unit,
    onApplyBackground: (String) -> Unit,
    onRestoreDefaultBackground: () -> Unit,
    onSaveCustomPngName: (String) -> Unit,
    onSaveCustomGifName: (String) -> Unit,
    onPickImage: (Uri, CustomAssetSlot) -> Unit,
    onConfirmImageUpload: () -> Unit,
    onDismissImageUpload: () -> Unit,
    onPlayButtonSfx: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler {
        onPlayButtonSfx()
        onBack()
    }

    var activeCategory by remember { mutableStateOf(SkinCategory.VIGILANTE) }
    var previewCharId by remember { mutableStateOf<String?>(null) }
    var previewObstacleId by remember { mutableStateOf<String?>(null) }
    var previewBackgroundId by remember { mutableStateOf<String?>(null) }

    var pendingSlotForPicker by remember { mutableStateOf<CustomAssetSlot?>(null) }
    val documentLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument(),
        ) { uri ->
            val slot = pendingSlotForPicker
            if (uri != null && slot != null) {
                onPickImage(uri, slot)
            }
        }

    fun pickAsset(slot: CustomAssetSlot) {
        onPlayButtonSfx()
        pendingSlotForPicker = slot
        val mime =
            if (slot == CustomAssetSlot.CHARACTER_GIF) {
                arrayOf("image/gif")
            } else {
                arrayOf("image/png")
            }
        documentLauncher.launch(mime)
    }

    if (pendingImageUpload != null) {
        ImageValidationPreviewDialog(
            slot = pendingImageUpload.slot,
            result = pendingImageUpload.result,
            onConfirm = {
                onPlayButtonSfx()
                onConfirmImageUpload()
            },
            onDismiss = {
                onPlayButtonSfx()
                onDismissImageUpload()
            },
        )
    }

    Scaffold(
        containerColor = GothamMidnight,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.skins_title),
                        fontWeight = FontWeight.Bold,
                        color = BatGold,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            onPlayButtonSfx()
                            onBack()
                        },
                        modifier = Modifier.testTag("skins_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.common_back),
                            tint = InkPrimary,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GothamSurface),
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TabRow(
                selectedTabIndex = activeCategory.ordinal,
                containerColor = GothamSurface,
                contentColor = BatGold,
                indicator = { tabPositions ->
                    val activeTab = tabPositions[activeCategory.ordinal]
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(activeTab),
                        color = BatGold,
                    )
                },
            ) {
                SkinCategory.entries.forEach { cat ->
                    Tab(
                        selected = activeCategory == cat,
                        onClick = {
                            onPlayButtonSfx()
                            activeCategory = cat
                        },
                        text = {
                            Text(
                                text = cat.title(),
                                fontWeight =
                                    if (activeCategory == cat) {
                                        FontWeight.Bold
                                    } else {
                                        FontWeight.Normal
                                    },
                                color = if (activeCategory == cat) BatGold else InkSecondary,
                            )
                        },
                        modifier = Modifier.testTag("skin_tab_${cat.name.lowercase()}"),
                    )
                }
            }

            AdaptiveContentContainer(
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (activeCategory) {
                    SkinCategory.VIGILANTE -> {
                        VigilanteCategoryContent(
                            appState = appState,
                            previewCharId = previewCharId,
                            callbacks =
                                VigilanteCallbacks(
                                    onPreviewChar = { id ->
                                        onPlayButtonSfx()
                                        previewCharId = id
                                    },
                                    onConfirmApply = { id ->
                                        onPlayButtonSfx()
                                        onApplyCharacter(id)
                                        previewCharId = null
                                    },
                                    onCancelPreview = {
                                        onPlayButtonSfx()
                                        previewCharId = null
                                    },
                                    onSaveCustomPngName = {
                                        onPlayButtonSfx()
                                        onSaveCustomPngName(it)
                                    },
                                    onSaveCustomGifName = {
                                        onPlayButtonSfx()
                                        onSaveCustomGifName(it)
                                    },
                                    onUploadPng = { pickAsset(CustomAssetSlot.CHARACTER_PNG) },
                                    onUploadGif = { pickAsset(CustomAssetSlot.CHARACTER_GIF) },
                                ),
                        )
                    }

                    SkinCategory.OBSTACLE -> {
                        ObstacleCategoryContent(
                            appState = appState,
                            previewObstacleId = previewObstacleId,
                            onPreviewObstacle = { id ->
                                onPlayButtonSfx()
                                previewObstacleId = id
                            },
                            onConfirmApply = { id ->
                                onPlayButtonSfx()
                                onApplyObstacle(id)
                                previewObstacleId = null
                            },
                            onCancelPreview = {
                                onPlayButtonSfx()
                                previewObstacleId = null
                            },
                            onUploadCap = { pickAsset(CustomAssetSlot.PIPE_CAP) },
                            onUploadBody = { pickAsset(CustomAssetSlot.PIPE_BODY) },
                        )
                    }

                    SkinCategory.BACKGROUND -> {
                        BackgroundCategoryContent(
                            appState = appState,
                            previewBackgroundId = previewBackgroundId,
                            onPreviewBackground = { id ->
                                onPlayButtonSfx()
                                previewBackgroundId = id
                            },
                            onConfirmApply = { id ->
                                onPlayButtonSfx()
                                onApplyBackground(id)
                                previewBackgroundId = null
                            },
                            onCancelPreview = {
                                onPlayButtonSfx()
                                previewBackgroundId = null
                            },
                            onRestoreDefaultBackground = {
                                onPlayButtonSfx()
                                previewBackgroundId = null
                                onRestoreDefaultBackground()
                            },
                            onUploadBg = { pickAsset(CustomAssetSlot.BACKGROUND_PNG) },
                        )
                    }
                }
            }
        }
    }
}
