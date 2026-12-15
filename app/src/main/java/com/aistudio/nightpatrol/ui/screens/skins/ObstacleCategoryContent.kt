package com.aistudio.nightpatrol.ui.screens.skins

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.aistudio.nightpatrol.model.ObstacleSkin
import com.aistudio.nightpatrol.ui.components.AssetSpecCard
import com.aistudio.nightpatrol.ui.components.PipePairPreviewBox
import com.aistudio.nightpatrol.ui.components.displayName
import com.aistudio.nightpatrol.ui.theme.BatGold
import com.aistudio.nightpatrol.ui.theme.GothamBorder
import com.aistudio.nightpatrol.ui.theme.GothamMidnight
import com.aistudio.nightpatrol.ui.theme.GothamSurface
import com.aistudio.nightpatrol.ui.theme.InkPrimary
import com.aistudio.nightpatrol.ui.theme.InkSecondary

/** Obstacle tab: preview panel, the four built-in pairs and the custom cap / body slots. */
@Composable
fun ObstacleCategoryContent(
    appState: AppSettingsState,
    previewObstacleId: String?,
    onPreviewObstacle: (String) -> Unit,
    onConfirmApply: (String) -> Unit,
    onCancelPreview: () -> Unit,
    onUploadCap: () -> Unit,
    onUploadBody: () -> Unit,
) {
    val activeObstacle = appState.resolveActiveObstacle()
    val customObstacle =
        ObstacleSkin.Custom(
            appState.customPipeCapPath,
            appState.customPipeBodyPath,
        )
    val allObstacles: List<ObstacleSkin> = ObstacleSkin.builtIns + customObstacle
    val previewSkin = previewObstacleId?.let { id -> allObstacles.find { it.id == id } }
    val shown = previewSkin ?: activeObstacle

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
                        stringResource(R.string.skins_obstacle_preview_title)
                    } else {
                        stringResource(
                            R.string.skins_obstacle_applied_title,
                            activeObstacle.displayName(),
                        )
                    },
                color = if (previewSkin != null) BatGold else InkSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(width = 86.dp, height = 112.dp)
                            .background(GothamMidnight, RoundedCornerShape(8.dp))
                            .border(1.dp, GothamBorder, RoundedCornerShape(8.dp))
                            .padding(4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    PipePairPreviewBox(obstacle = shown, modifier = Modifier.fillMaxSize())
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = shown.displayName(),
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.skins_obstacle_note),
                        color = InkSecondary,
                        fontSize = 12.sp,
                    )
                }
            }
            if (previewSkin != null) {
                Spacer(modifier = Modifier.height(12.dp))
                val canApply =
                    previewSkin !is ObstacleSkin.Custom ||
                        (previewSkin.capPath != null && previewSkin.bodyPath != null)
                PreviewConfirmRow(
                    canApply = canApply,
                    confirmLabel =
                        if (canApply) {
                            stringResource(R.string.common_confirm_apply)
                        } else {
                            stringResource(R.string.skins_obstacle_upload_both_first)
                        },
                    onCancel = onCancelPreview,
                    onConfirm = { onConfirmApply(previewSkin.id) },
                    confirmTestTag = "confirm_obstacle_apply",
                    confirmFontSize = 12.sp,
                )
            }
        }
    }

    Text(
        text = stringResource(R.string.skins_obstacle_builtin_list_title),
        color = InkSecondary,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
    )
    ObstacleSkin.builtIns.forEach { obs ->
        val isApplied = appState.selectedObstacleId == obs.id
        val isPreviewing = previewObstacleId == obs.id
        ObstacleChoiceCard(
            obstacle = obs,
            statusText =
                when {
                    isApplied -> stringResource(R.string.common_in_use)
                    isPreviewing -> stringResource(R.string.common_previewing)
                    else -> stringResource(R.string.common_tap_to_preview)
                },
            statusColor = if (isApplied || isPreviewing) BatGold else InkSecondary,
            border =
                BorderStroke(
                    if (isPreviewing || isApplied) 2.dp else 1.dp,
                    when {
                        isPreviewing -> BatGold
                        isApplied -> InkPrimary
                        else -> GothamBorder
                    },
                ),
            onClick = { onPreviewObstacle(obs.id) },
            testTag = "obstacle_card_${obs.id}",
            isApplied = isApplied,
        )
    }

    Text(
        text = stringResource(R.string.skins_obstacle_custom_slot_title),
        color = BatGold,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
    )
    val customIsApplied = appState.selectedObstacleId == customObstacle.id
    val customIsPreviewing = previewObstacleId == customObstacle.id
    val capStatus =
        if (appState.customPipeCapPath != null) {
            stringResource(R.string.skins_obstacle_cap_uploaded)
        } else {
            stringResource(R.string.skins_obstacle_cap_missing)
        }
    val bodyStatus =
        if (appState.customPipeBodyPath != null) {
            stringResource(R.string.skins_obstacle_body_uploaded)
        } else {
            stringResource(R.string.skins_obstacle_body_missing)
        }
    ObstacleChoiceCard(
        obstacle = customObstacle,
        statusText = stringResource(R.string.skins_obstacle_upload_status, capStatus, bodyStatus),
        statusColor = InkSecondary,
        border =
            BorderStroke(
                if (customIsPreviewing || customIsApplied) 2.dp else 1.dp,
                if (customIsPreviewing) BatGold else GothamBorder,
            ),
        onClick = { onPreviewObstacle(customObstacle.id) },
        testTag = "obstacle_card_custom_pipe",
    )

    AssetSpecCard(
        slot = CustomAssetSlot.PIPE_CAP,
        onPickFile = onUploadCap,
        buttonText =
            if (appState.customPipeCapPath == null) {
                stringResource(R.string.skins_obstacle_upload_cap_button)
            } else {
                stringResource(R.string.skins_obstacle_replace_cap_button)
            },
        buttonTestTag = "upload_custom_pipe_cap_button",
    )

    AssetSpecCard(
        slot = CustomAssetSlot.PIPE_BODY,
        onPickFile = onUploadBody,
        buttonText =
            if (appState.customPipeBodyPath == null) {
                stringResource(R.string.skins_obstacle_upload_body_button)
            } else {
                stringResource(R.string.skins_obstacle_replace_body_button)
            },
        buttonTestTag = "upload_custom_pipe_body_button",
    )
}
