package com.aistudio.nightpatrol.ui.screens.skins

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.nightpatrol.R
import com.aistudio.nightpatrol.media.BitmapLoader
import com.aistudio.nightpatrol.media.CustomAssetSlot
import com.aistudio.nightpatrol.model.AppSettingsState
import com.aistudio.nightpatrol.model.BackgroundSkin
import com.aistudio.nightpatrol.ui.components.AssetSpecCard
import com.aistudio.nightpatrol.ui.components.PixelBackgroundBackdrop
import com.aistudio.nightpatrol.ui.components.PixelSquareBitmap
import com.aistudio.nightpatrol.ui.components.displayName
import com.aistudio.nightpatrol.ui.theme.BatGold
import com.aistudio.nightpatrol.ui.theme.GothamBorder
import com.aistudio.nightpatrol.ui.theme.GothamMidnight
import com.aistudio.nightpatrol.ui.theme.GothamSurface
import com.aistudio.nightpatrol.ui.theme.InkPrimary
import com.aistudio.nightpatrol.ui.theme.InkSecondary

/** Background tab: preview panel, the eight built-in backdrops and the custom PNG slot. */
@Composable
fun BackgroundCategoryContent(
    appState: AppSettingsState,
    previewBackgroundId: String?,
    onPreviewBackground: (String) -> Unit,
    onConfirmApply: (String) -> Unit,
    onCancelPreview: () -> Unit,
    onRestoreDefaultBackground: () -> Unit,
    onUploadBg: () -> Unit,
) {
    val context = LocalContext.current
    val activeBg = appState.resolveActiveBackground()
    val customBg = BackgroundSkin.Custom(appState.customBgPath)
    val allBgs: List<BackgroundSkin> = BackgroundSkin.builtIns + customBg
    val previewSkin = previewBackgroundId?.let { id -> allBgs.find { it.id == id } }
    val shown = previewSkin ?: activeBg

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = GothamSurface),
        border = BorderStroke(1.5.dp, if (previewSkin != null) BatGold else GothamBorder),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text =
                    if (previewSkin != null) {
                        stringResource(R.string.skins_background_preview_title)
                    } else {
                        stringResource(
                            R.string.skins_background_applied_title,
                            activeBg.displayName(),
                        )
                    },
                color = if (previewSkin != null) BatGold else InkSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .border(1.dp, GothamBorder, RoundedCornerShape(8.dp)),
            ) {
                PixelBackgroundBackdrop(
                    backgroundSkin = shown,
                    modifier = Modifier.fillMaxSize(),
                    scrimAlpha = 0f,
                )
            }
            if (shown is BackgroundSkin.BuiltIn) {
                val noteRes = shown.seamlessNoteRes
                if (noteRes != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text =
                            stringResource(
                                R.string.skins_background_note,
                                stringResource(noteRes),
                            ),
                        color = InkSecondary,
                        fontSize = 11.sp,
                    )
                }
            }
            if (previewSkin != null) {
                Spacer(modifier = Modifier.height(12.dp))
                val canApply = previewSkin !is BackgroundSkin.Custom || previewSkin.filePath != null
                PreviewConfirmRow(
                    canApply = canApply,
                    confirmLabel =
                        if (canApply) {
                            stringResource(R.string.common_confirm_apply)
                        } else {
                            stringResource(R.string.skins_background_upload_first)
                        },
                    onCancel = onCancelPreview,
                    onConfirm = { onConfirmApply(previewSkin.id) },
                    confirmTestTag = "confirm_bg_apply",
                )
            }
        }
    }

    OutlinedButton(
        onClick = onRestoreDefaultBackground,
        modifier =
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("restore_default_bg_button"),
        border = BorderStroke(1.dp, BatGold),
    ) {
        Text(
            text = stringResource(R.string.skins_background_restore_default_button),
            color = BatGold,
            fontWeight = FontWeight.Bold,
        )
    }

    Text(
        text = stringResource(R.string.skins_background_builtin_list_title),
        color = InkSecondary,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
    )

    BackgroundSkin.builtIns.chunked(2).forEach { rowItems ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            rowItems.forEach { bg ->
                val bmp = remember(bg.resId) { BitmapLoader.loadDrawable(context, bg.resId) }
                val isApplied = appState.selectedBackgroundId == bg.id
                val isPreviewing = previewBackgroundId == bg.id
                Card(
                    modifier =
                        Modifier
                            .weight(1f)
                            .clickable { onPreviewBackground(bg.id) }
                            .testTag("bg_card_${bg.id}"),
                    colors = CardDefaults.cardColors(containerColor = GothamSurface),
                    border =
                        BorderStroke(
                            if (isPreviewing || isApplied) 2.dp else 1.dp,
                            when {
                                isPreviewing -> BatGold
                                isApplied -> InkPrimary
                                else -> GothamBorder
                            },
                        ),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(86.dp)
                                    .background(GothamMidnight, RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            PixelSquareBitmap(bitmap = bmp, modifier = Modifier.fillMaxSize())
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = bg.displayName(),
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1,
                        )
                        Text(
                            text =
                                if (isApplied) {
                                    stringResource(R.string.common_in_use)
                                } else if (isPreviewing) {
                                    stringResource(R.string.common_previewing)
                                } else {
                                    stringResource(R.string.common_tap_to_preview)
                                },
                            color = if (isApplied || isPreviewing) BatGold else InkSecondary,
                            fontSize = 11.sp,
                        )
                    }
                }
            }
        }
    }

    Text(
        text = stringResource(R.string.skins_background_custom_slot_title),
        color = BatGold,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
    )
    val customIsPreviewing = previewBackgroundId == customBg.id
    val customIsApplied = appState.selectedBackgroundId == customBg.id
    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable { onPreviewBackground(customBg.id) }
                .testTag("bg_card_custom_bg"),
        colors = CardDefaults.cardColors(containerColor = GothamSurface),
        border =
            BorderStroke(
                if (customIsPreviewing || customIsApplied) 2.dp else 1.dp,
                if (customIsPreviewing) BatGold else GothamBorder,
            ),
        shape = RoundedCornerShape(10.dp),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val customBmp =
                remember(appState.customBgPath) {
                    BitmapLoader.loadPngFile(appState.customBgPath)
                }
            Box(
                modifier =
                    Modifier
                        .size(64.dp)
                        .background(GothamMidnight, RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (customBmp != null) {
                    PixelSquareBitmap(bitmap = customBmp, modifier = Modifier.fillMaxSize())
                } else {
                    Text(
                        text = stringResource(R.string.common_not_uploaded),
                        color = InkSecondary,
                        fontSize = 11.sp,
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.skin_custom_background_name),
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text =
                        when {
                            customIsApplied -> {
                                stringResource(R.string.common_in_use)
                            }

                            appState.customBgPath != null -> {
                                stringResource(R.string.skins_background_custom_uploaded)
                            }

                            else -> {
                                stringResource(R.string.skins_background_custom_missing)
                            }
                        },
                    color = InkSecondary,
                    fontSize = 12.sp,
                )
            }
        }
    }

    AssetSpecCard(
        slot = CustomAssetSlot.BACKGROUND_PNG,
        onPickFile = onUploadBg,
        buttonText =
            if (appState.customBgPath == null) {
                stringResource(R.string.skins_background_upload_button)
            } else {
                stringResource(R.string.skins_background_replace_button)
            },
        buttonTestTag = "upload_custom_bg_button",
    )
}
