package com.aistudio.nightpatrol.ui.screens.skins

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.nightpatrol.R
import com.aistudio.nightpatrol.model.CharacterSkin
import com.aistudio.nightpatrol.model.ObstacleSkin
import com.aistudio.nightpatrol.ui.components.CharacterPreviewBox
import com.aistudio.nightpatrol.ui.components.PipePairPreviewBox
import com.aistudio.nightpatrol.ui.components.displayName
import com.aistudio.nightpatrol.ui.theme.BatGold
import com.aistudio.nightpatrol.ui.theme.GothamBorder
import com.aistudio.nightpatrol.ui.theme.GothamMidnight
import com.aistudio.nightpatrol.ui.theme.GothamSurface
import com.aistudio.nightpatrol.ui.theme.GothamSurfaceVariant
import com.aistudio.nightpatrol.ui.theme.InkPrimary
import com.aistudio.nightpatrol.ui.theme.InkSecondary

/** One selectable vigilante: preview thumbnail, name and the applied / previewing badge. */
@Composable
fun CharacterChoiceCard(
    skin: CharacterSkin,
    isApplied: Boolean,
    isPreviewing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor =
        when {
            isPreviewing -> BatGold
            isApplied -> InkPrimary
            else -> GothamBorder
        }
    Card(
        modifier =
            modifier
                .clickable(onClick = onClick)
                .testTag("char_card_${skin.id}"),
        colors = CardDefaults.cardColors(containerColor = GothamSurface),
        border = BorderStroke(if (isPreviewing || isApplied) 2.dp else 1.dp, borderColor),
        shape = RoundedCornerShape(10.dp),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(54.dp)
                        .background(GothamMidnight, RoundedCornerShape(8.dp))
                        .padding(4.dp),
                contentAlignment = Alignment.Center,
            ) {
                CharacterPreviewBox(character = skin, modifier = Modifier.fillMaxSize())
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = skin.displayName(),
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text =
                        when {
                            isApplied -> stringResource(R.string.common_in_use)
                            isPreviewing -> stringResource(R.string.common_previewing)
                            skin.isAnimatedGif -> stringResource(R.string.skins_badge_animated_gif)
                            skin.isCustom -> stringResource(R.string.skins_badge_static_png)
                            else -> stringResource(R.string.common_tap_to_preview)
                        },
                    color = if (isApplied || isPreviewing) BatGold else InkSecondary,
                    fontSize = 11.sp,
                )
            }
            if (isApplied) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = stringResource(R.string.common_in_use),
                    tint = BatGold,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

/** One selectable obstacle: preview thumbnail, name, upload status and the applied badge. */
@Composable
fun ObstacleChoiceCard(
    obstacle: ObstacleSkin,
    statusText: String,
    statusColor: Color,
    border: BorderStroke,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    isApplied: Boolean = false,
) {
    Card(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .testTag(testTag),
        colors = CardDefaults.cardColors(containerColor = GothamSurface),
        border = border,
        shape = RoundedCornerShape(10.dp),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(width = 52.dp, height = 66.dp)
                        .background(GothamMidnight, RoundedCornerShape(6.dp))
                        .padding(3.dp),
                contentAlignment = Alignment.Center,
            ) {
                PipePairPreviewBox(obstacle = obstacle, modifier = Modifier.fillMaxSize())
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = obstacle.displayName(),
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                )
                Text(statusText, color = statusColor, fontSize = 12.sp)
            }
            if (isApplied) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = stringResource(R.string.common_in_use),
                    tint = BatGold,
                )
            }
        }
    }
}

/**
 * Editable nickname of a custom asset slot, capped at
 * [CharacterSkin.MAX_CUSTOM_NICKNAME_LENGTH] characters.
 */
@Composable
fun NicknameEditorRow(
    label: String,
    currentName: String,
    testTag: String,
    onSave: (String) -> Unit,
) {
    var draft by remember(currentName) { mutableStateOf(currentName) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = draft,
            onValueChange = { input ->
                if (input.length <= CharacterSkin.MAX_CUSTOM_NICKNAME_LENGTH) {
                    draft = input
                }
            },
            label = { Text(label, fontSize = 12.sp) },
            singleLine = true,
            colors =
                OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BatGold,
                    unfocusedBorderColor = GothamBorder,
                    focusedTextColor = InkPrimary,
                    unfocusedTextColor = InkPrimary,
                ),
            modifier =
                Modifier
                    .weight(1f)
                    .testTag(testTag),
        )
        Button(
            onClick = { onSave(draft) },
            modifier = Modifier.height(52.dp),
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = GothamSurfaceVariant,
                    contentColor = BatGold,
                ),
            border = BorderStroke(1.dp, BatGold),
        ) {
            Text(
                text = stringResource(R.string.common_save_nickname),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
            )
        }
    }
}

/**
 * The cancel / confirm pair shared by every skin category preview card.
 *
 * [canApply] disables the confirm button while the previewed asset is still incomplete, in which
 * case [confirmLabel] already carries the reason shown to the user.
 */
@Composable
fun PreviewConfirmRow(
    canApply: Boolean,
    confirmLabel: String,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    confirmTestTag: String?,
    modifier: Modifier = Modifier,
    cancelTestTag: String? = null,
    confirmFontSize: TextUnit = TextUnit.Unspecified,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        OutlinedButton(
            onClick = onCancel,
            modifier =
                Modifier
                    .weight(1f)
                    .height(48.dp)
                    .then(
                        if (cancelTestTag != null) Modifier.testTag(cancelTestTag) else Modifier,
                    ),
            border = BorderStroke(1.dp, GothamBorder),
        ) {
            Text(text = stringResource(R.string.common_cancel_preview), color = InkPrimary)
        }
        Button(
            onClick = onConfirm,
            enabled = canApply,
            modifier =
                Modifier
                    .weight(1f)
                    .height(48.dp)
                    .then(
                        if (confirmTestTag != null) Modifier.testTag(confirmTestTag) else Modifier,
                    ),
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = BatGold,
                    contentColor = GothamMidnight,
                ),
        ) {
            Text(confirmLabel, fontWeight = FontWeight.Bold, fontSize = confirmFontSize)
        }
    }
}
