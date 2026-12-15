package com.aistudio.nightpatrol.ui.screens.skins

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.nightpatrol.R
import com.aistudio.nightpatrol.media.CustomAssetSlot
import com.aistudio.nightpatrol.model.AppSettingsState
import com.aistudio.nightpatrol.model.CharacterSkin
import com.aistudio.nightpatrol.ui.components.AssetSpecCard
import com.aistudio.nightpatrol.ui.components.CharacterPreviewBox
import com.aistudio.nightpatrol.ui.components.displayName
import com.aistudio.nightpatrol.ui.theme.BatGold
import com.aistudio.nightpatrol.ui.theme.GothamBorder
import com.aistudio.nightpatrol.ui.theme.GothamMidnight
import com.aistudio.nightpatrol.ui.theme.GothamSurface
import com.aistudio.nightpatrol.ui.theme.InkPrimary
import com.aistudio.nightpatrol.ui.theme.InkSecondary

/** The user interactions of the vigilante tab, grouped to keep the content signature short. */
data class VigilanteCallbacks(
    val onPreviewChar: (String) -> Unit,
    val onConfirmApply: (String) -> Unit,
    val onCancelPreview: () -> Unit,
    val onSaveCustomPngName: (String) -> Unit,
    val onSaveCustomGifName: (String) -> Unit,
    val onUploadPng: () -> Unit,
    val onUploadGif: () -> Unit,
)

/** Vigilante tab: preview panel, the eight built-in characters and the two custom slots. */
@Composable
fun VigilanteCategoryContent(
    appState: AppSettingsState,
    previewCharId: String?,
    callbacks: VigilanteCallbacks,
) {
    val activeChar = appState.resolveActiveCharacter()
    val customPngSkin =
        CharacterSkin.CustomStaticPng(
            appState.customPngName,
            appState.customPngPath,
        )
    val customGifSkin =
        CharacterSkin.CustomDynamicGif(
            appState.customGifName,
            appState.customGifPath,
        )
    val allTenCharacters: List<CharacterSkin> =
        CharacterSkin.builtIns + customPngSkin + customGifSkin

    val previewSkin = previewCharId?.let { id -> allTenCharacters.find { it.id == id } }

    // Preview + Confirm Panel (strictly requires confirmation before applying)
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
                        stringResource(R.string.skins_vigilante_preview_title)
                    } else {
                        stringResource(
                            R.string.skins_vigilante_applied_title,
                            activeChar.displayName(),
                        )
                    },
                color = if (previewSkin != null) BatGold else InkSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
            )
            Spacer(modifier = Modifier.height(10.dp))
            val shown = previewSkin ?: activeChar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(84.dp)
                            .background(GothamMidnight, RoundedCornerShape(10.dp))
                            .border(1.dp, GothamBorder, RoundedCornerShape(10.dp))
                            .padding(6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CharacterPreviewBox(character = shown, modifier = Modifier.fillMaxSize())
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = shown.displayName(),
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text =
                            when (shown) {
                                is CharacterSkin.BuiltIn -> {
                                    stringResource(R.string.skins_vigilante_builtin_note)
                                }

                                is CharacterSkin.CustomStaticPng -> {
                                    stringResource(R.string.skins_vigilante_custom_static_note)
                                }

                                is CharacterSkin.CustomDynamicGif -> {
                                    stringResource(R.string.skins_vigilante_custom_gif_note)
                                }
                            },
                        color = InkSecondary,
                        fontSize = 12.sp,
                    )
                }
            }

            if (previewSkin != null) {
                Spacer(modifier = Modifier.height(12.dp))
                val canApply =
                    when (previewSkin) {
                        is CharacterSkin.BuiltIn -> true
                        is CharacterSkin.CustomStaticPng -> previewSkin.filePath != null
                        is CharacterSkin.CustomDynamicGif -> previewSkin.filePath != null
                    }
                PreviewConfirmRow(
                    canApply = canApply,
                    confirmLabel =
                        if (canApply) {
                            stringResource(R.string.common_confirm_apply)
                        } else {
                            stringResource(R.string.skins_vigilante_upload_image_first)
                        },
                    onCancel = callbacks.onCancelPreview,
                    onConfirm = { callbacks.onConfirmApply(previewSkin.id) },
                    confirmTestTag = "confirm_char_apply",
                    cancelTestTag = "cancel_char_preview",
                )
            }
        }
    }

    Text(
        text = stringResource(R.string.skins_vigilante_builtin_list_title),
        color = InkSecondary,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
    )

    // 2-column grid of the 8 built-in characters
    CharacterSkin.builtIns.chunked(2).forEach { rowItems ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            rowItems.forEach { item ->
                CharacterChoiceCard(
                    skin = item,
                    isApplied = appState.selectedCharacterId == item.id,
                    isPreviewing = previewCharId == item.id,
                    onClick = { callbacks.onPreviewChar(item.id) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    // Independent Custom Static PNG Slot
    Text(
        text = stringResource(R.string.skins_vigilante_custom_static_slot_title),
        color = BatGold,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CharacterChoiceCard(
            skin = customPngSkin,
            isApplied = appState.selectedCharacterId == customPngSkin.id,
            isPreviewing = previewCharId == customPngSkin.id,
            onClick = { callbacks.onPreviewChar(customPngSkin.id) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
    NicknameEditorRow(
        label = stringResource(R.string.skins_vigilante_custom_static_nickname_label),
        currentName =
            appState.customPngName
                ?: stringResource(CharacterSkin.DEFAULT_CUSTOM_PNG_NAME_RES),
        testTag = "custom_png_nickname_input",
        onSave = { callbacks.onSaveCustomPngName(it) },
    )
    AssetSpecCard(
        slot = CustomAssetSlot.CHARACTER_PNG,
        onPickFile = callbacks.onUploadPng,
        buttonText =
            if (appState.customPngPath == null) {
                stringResource(R.string.skins_vigilante_upload_static_button)
            } else {
                stringResource(R.string.skins_vigilante_replace_static_button)
            },
        buttonTestTag = "upload_custom_png_button",
    )

    // Independent Custom Dynamic GIF Slot
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = stringResource(R.string.skins_vigilante_custom_gif_slot_title),
        color = BatGold,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
    )
    CharacterChoiceCard(
        skin = customGifSkin,
        isApplied = appState.selectedCharacterId == customGifSkin.id,
        isPreviewing = previewCharId == customGifSkin.id,
        onClick = { callbacks.onPreviewChar(customGifSkin.id) },
        modifier = Modifier.fillMaxWidth(),
    )
    NicknameEditorRow(
        label = stringResource(R.string.skins_vigilante_custom_gif_nickname_label),
        currentName =
            appState.customGifName
                ?: stringResource(CharacterSkin.DEFAULT_CUSTOM_GIF_NAME_RES),
        testTag = "custom_gif_nickname_input",
        onSave = { callbacks.onSaveCustomGifName(it) },
    )
    AssetSpecCard(
        slot = CustomAssetSlot.CHARACTER_GIF,
        onPickFile = callbacks.onUploadGif,
        buttonText =
            if (appState.customGifPath == null) {
                stringResource(R.string.skins_vigilante_upload_gif_button)
            } else {
                stringResource(R.string.skins_vigilante_replace_gif_button)
            },
        buttonTestTag = "upload_custom_gif_button",
    )
}
