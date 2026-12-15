package com.aistudio.nightpatrol.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.nightpatrol.R
import com.aistudio.nightpatrol.media.AudioValidationResult
import com.aistudio.nightpatrol.media.CustomAssetSlot
import com.aistudio.nightpatrol.model.AppSettingsState
import com.aistudio.nightpatrol.ui.components.AdaptiveContentContainer
import com.aistudio.nightpatrol.ui.components.AssetSpecCard
import com.aistudio.nightpatrol.ui.components.AudioValidationPreviewDialog
import com.aistudio.nightpatrol.ui.theme.BatGold
import com.aistudio.nightpatrol.ui.theme.GothamBorder
import com.aistudio.nightpatrol.ui.theme.GothamMidnight
import com.aistudio.nightpatrol.ui.theme.GothamSurface
import com.aistudio.nightpatrol.ui.theme.InkMuted
import com.aistudio.nightpatrol.ui.theme.InkPrimary
import com.aistudio.nightpatrol.ui.theme.InkSecondary
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    appState: AppSettingsState,
    pendingAudioUpload: AudioValidationResult?,
    onSetBgmEnabled: (Boolean) -> Unit,
    onSetBgmVolume: (Float) -> Unit,
    onSetSfxEnabled: (Boolean) -> Unit,
    onSetSfxVolume: (Float) -> Unit,
    onPickCustomBgm: (Uri) -> Unit,
    onConfirmCustomBgm: () -> Unit,
    onDismissCustomBgm: () -> Unit,
    onRestoreDefaultBgm: () -> Unit,
    onPlayButtonSfx: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler {
        onPlayButtonSfx()
        onBack()
    }

    val audioLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument(),
        ) { uri ->
            if (uri != null) {
                onPickCustomBgm(uri)
            }
        }

    if (pendingAudioUpload != null) {
        AudioValidationPreviewDialog(
            result = pendingAudioUpload,
            onConfirm = {
                onPlayButtonSfx()
                onConfirmCustomBgm()
            },
            onDismiss = {
                onPlayButtonSfx()
                onDismissCustomBgm()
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
                        text = stringResource(R.string.settings_title),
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
                        modifier = Modifier.testTag("settings_back_button"),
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
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AdaptiveContentContainer(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Mandatory Author Attribution at top of Settings BEFORE settings controls
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(R.string.settings_attribution_art),
                        color = InkMuted,
                        fontSize = 11.sp,
                        modifier = Modifier.testTag("attribution_art"),
                    )
                    Text(
                        text = stringResource(R.string.settings_attribution_dev),
                        color = InkMuted,
                        fontSize = 11.sp,
                        modifier = Modifier.testTag("attribution_dev"),
                    )
                }

                // Independent BGM Control Panel
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = GothamSurface),
                    border = BorderStroke(1.dp, GothamBorder),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.settings_bgm_section_title),
                            color = BatGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                        )
                        Text(
                            text =
                                if (appState.customBgmFileName != null) {
                                    stringResource(
                                        R.string.settings_bgm_current_custom,
                                        appState.customBgmFileName,
                                    )
                                } else {
                                    stringResource(R.string.settings_bgm_current_default)
                                },
                            color = InkSecondary,
                            fontSize = 13.sp,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.settings_bgm_switch_label),
                                color = InkPrimary,
                                fontSize = 15.sp,
                            )
                            Switch(
                                checked = appState.bgmEnabled,
                                onCheckedChange = {
                                    onPlayButtonSfx()
                                    onSetBgmEnabled(it)
                                },
                                colors =
                                    SwitchDefaults.colors(
                                        checkedThumbColor = GothamMidnight,
                                        checkedTrackColor = BatGold,
                                    ),
                                modifier = Modifier.testTag("bgm_switch"),
                            )
                        }

                        Column {
                            Text(
                                text =
                                    stringResource(
                                        R.string.settings_bgm_volume_label,
                                        (appState.bgmVolume * 100).roundToInt(),
                                    ),
                                color = InkPrimary,
                                fontSize = 14.sp,
                            )
                            Slider(
                                value = appState.bgmVolume,
                                onValueChange = onSetBgmVolume,
                                valueRange = 0f..1f,
                                colors =
                                    SliderDefaults.colors(
                                        thumbColor = BatGold,
                                        activeTrackColor = BatGold,
                                    ),
                                modifier = Modifier.testTag("bgm_volume_slider"),
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                onPlayButtonSfx()
                                onRestoreDefaultBgm()
                            },
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("restore_default_bgm_button"),
                            border = BorderStroke(1.dp, BatGold),
                        ) {
                            Text(
                                text = stringResource(R.string.settings_restore_default_bgm_button),
                                color = BatGold,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        AssetSpecCard(
                            slot = CustomAssetSlot.BGM_AUDIO,
                            onPickFile = {
                                onPlayButtonSfx()
                                audioLauncher.launch(
                                    arrayOf(
                                        "audio/mpeg",
                                        "audio/mp3",
                                        "audio/wav",
                                        "audio/x-wav",
                                        "audio/ogg",
                                        "application/ogg",
                                        "audio/*",
                                    ),
                                )
                            },
                            buttonText = stringResource(R.string.settings_upload_custom_bgm_button),
                            buttonTestTag = "upload_custom_bgm_button",
                        )
                    }
                }

                // Independent SFX Control Panel
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = GothamSurface),
                    border = BorderStroke(1.dp, GothamBorder),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.settings_sfx_section_title),
                            color = BatGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                        )
                        Text(
                            text = stringResource(R.string.settings_sfx_description),
                            color = InkSecondary,
                            fontSize = 12.sp,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.settings_sfx_switch_label),
                                color = InkPrimary,
                                fontSize = 15.sp,
                            )
                            Switch(
                                checked = appState.sfxEnabled,
                                onCheckedChange = { enabled ->
                                    onSetSfxEnabled(enabled)
                                    if (enabled) onPlayButtonSfx()
                                },
                                colors =
                                    SwitchDefaults.colors(
                                        checkedThumbColor = GothamMidnight,
                                        checkedTrackColor = BatGold,
                                    ),
                                modifier = Modifier.testTag("sfx_switch"),
                            )
                        }

                        Column {
                            Text(
                                text =
                                    stringResource(
                                        R.string.settings_sfx_volume_label,
                                        (appState.sfxVolume * 100).roundToInt(),
                                    ),
                                color = InkPrimary,
                                fontSize = 14.sp,
                            )
                            Slider(
                                value = appState.sfxVolume,
                                onValueChange = onSetSfxVolume,
                                valueRange = 0f..1f,
                                colors =
                                    SliderDefaults.colors(
                                        thumbColor = BatGold,
                                        activeTrackColor = BatGold,
                                    ),
                                modifier = Modifier.testTag("sfx_volume_slider"),
                            )
                        }

                        OutlinedButton(
                            onClick = onPlayButtonSfx,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("test_sfx_button"),
                            border = BorderStroke(1.dp, GothamBorder),
                        ) {
                            Text(
                                text = stringResource(R.string.settings_test_sfx_button),
                                color = InkPrimary,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
