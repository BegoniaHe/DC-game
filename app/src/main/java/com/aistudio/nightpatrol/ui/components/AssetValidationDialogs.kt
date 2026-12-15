package com.aistudio.nightpatrol.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.nightpatrol.R
import com.aistudio.nightpatrol.media.AudioValidationResult
import com.aistudio.nightpatrol.media.CustomAssetSlot
import com.aistudio.nightpatrol.media.ImageValidationResult
import com.aistudio.nightpatrol.ui.theme.BatGold
import com.aistudio.nightpatrol.ui.theme.GothamBorder
import com.aistudio.nightpatrol.ui.theme.GothamMidnight
import com.aistudio.nightpatrol.ui.theme.GothamSurface
import com.aistudio.nightpatrol.ui.theme.InkPrimary
import com.aistudio.nightpatrol.ui.theme.InkSecondary
import com.aistudio.nightpatrol.ui.theme.VigilanteCrimson

/** Previews a validated image (or explains why it was rejected) before it replaces an asset. */
@Composable
fun ImageValidationPreviewDialog(
    slot: CustomAssetSlot,
    result: ImageValidationResult,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GothamSurface,
        title = {
            Text(
                text =
                    when (result) {
                        is ImageValidationResult.Invalid -> {
                            stringResource(R.string.asset_validation_failed_title)
                        }

                        else -> {
                            stringResource(
                                R.string.asset_preview_confirm_title,
                                stringResource(slot.titleRes),
                            )
                        }
                    },
                color =
                    if (result is ImageValidationResult.Invalid) {
                        VigilanteCrimson
                    } else {
                        BatGold
                    },
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                when (result) {
                    is ImageValidationResult.ValidPng -> {
                        Box(
                            modifier =
                                Modifier
                                    .size(150.dp)
                                    .background(GothamMidnight, RoundedCornerShape(8.dp))
                                    .border(1.dp, GothamBorder, RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            PixelSquareBitmap(
                                bitmap = result.bitmap,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text =
                                stringResource(
                                    R.string.asset_preview_actual_size_and_ratio,
                                    result.width,
                                    result.height,
                                    result.ratioText ?: stringResource(R.string.common_unknown),
                                ),
                            color = InkPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        result.seamlessWarningPercent?.let { percent ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                color = Color(0xFF3A280A),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, BatGold),
                            ) {
                                Text(
                                    text =
                                        stringResource(
                                            R.string.asset_background_seamless_warning,
                                            percent,
                                        ),
                                    color = BatGold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }
                    }

                    is ImageValidationResult.ValidGif -> {
                        Box(
                            modifier =
                                Modifier
                                    .size(150.dp)
                                    .background(GothamMidnight, RoundedCornerShape(8.dp))
                                    .border(1.dp, GothamBorder, RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            AnimatedGifCanvas(
                                decodedGif = result.decoded,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text =
                                stringResource(
                                    R.string.asset_preview_actual_size_and_ratio,
                                    result.width,
                                    result.height,
                                    result.ratioText ?: stringResource(R.string.common_unknown),
                                ),
                            color = InkPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text =
                                pluralStringResource(
                                    R.plurals.asset_preview_gif_frames,
                                    result.decoded.frames.size,
                                    result.decoded.frames.size,
                                    result.decoded.totalDurationMs,
                                ),
                            color = InkSecondary,
                            fontSize = 12.sp,
                        )
                    }

                    is ImageValidationResult.Invalid -> {
                        val actualWidth = result.actualWidth
                        val actualHeight = result.actualHeight
                        if (actualWidth != null && actualHeight != null) {
                            val actualRatio =
                                result.actualRatio ?: stringResource(R.string.common_unknown)
                            Text(
                                text =
                                    stringResource(
                                        R.string.asset_preview_detected_size,
                                        actualWidth,
                                        actualHeight,
                                        actualRatio,
                                    ),
                                color = InkPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        Text(
                            text = imageRejectionMessage(result),
                            color = Color(0xFFFF8A8E),
                            fontSize = 13.sp,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text =
                                stringResource(
                                    R.string.asset_preview_suggestion,
                                    imageRejectionSuggestion(result),
                                ),
                            color = InkSecondary,
                            fontSize = 12.sp,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.asset_preview_existing_assets_kept),
                            color = BatGold,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (result !is ImageValidationResult.Invalid) {
                Button(
                    onClick = onConfirm,
                    modifier = Modifier.testTag("confirm_upload_button"),
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = BatGold,
                            contentColor = GothamMidnight,
                        ),
                ) {
                    Text(
                        text = stringResource(R.string.asset_confirm_replace_button),
                        fontWeight = FontWeight.Bold,
                    )
                }
            } else {
                Button(
                    onClick = onDismiss,
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = BatGold,
                            contentColor = GothamMidnight,
                        ),
                ) {
                    Text(
                        text = stringResource(R.string.common_got_it),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        },
        dismissButton = {
            if (result !is ImageValidationResult.Invalid) {
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, GothamBorder),
                ) {
                    Text(text = stringResource(R.string.common_cancel), color = InkPrimary)
                }
            }
        },
    )
}

/** Previews a validated audio file (or explains why it was rejected) before it becomes the BGM. */
@Composable
fun AudioValidationPreviewDialog(
    result: AudioValidationResult,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GothamSurface,
        title = {
            Text(
                text =
                    if (result is AudioValidationResult.Valid) {
                        stringResource(R.string.asset_audio_confirm_title)
                    } else {
                        stringResource(R.string.asset_audio_validation_failed_title)
                    },
                color = if (result is AudioValidationResult.Valid) BatGold else VigilanteCrimson,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                when (result) {
                    is AudioValidationResult.Valid -> {
                        val totalSec = result.durationMs / 1000
                        val min = totalSec / 60
                        val sec = totalSec % 60
                        val durFormatted =
                            stringResource(
                                R.string.asset_audio_duration_format,
                                min,
                                sec,
                            )
                        Text(
                            text = stringResource(R.string.asset_audio_file_name, result.fileName),
                            color = InkPrimary,
                            fontSize = 14.sp,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text =
                                stringResource(
                                    R.string.asset_audio_format_and_duration,
                                    result.extension.uppercase(),
                                    durFormatted,
                                ),
                            color = BatGold,
                            fontSize = 13.sp,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.asset_audio_confirm_hint),
                            color = InkSecondary,
                            fontSize = 12.sp,
                        )
                    }

                    is AudioValidationResult.Invalid -> {
                        Text(
                            text = audioRejectionMessage(result),
                            color = Color(0xFFFF8A8E),
                            fontSize = 13.sp,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text =
                                stringResource(
                                    R.string.asset_preview_suggestion,
                                    audioRejectionSuggestion(result),
                                ),
                            color = InkSecondary,
                            fontSize = 12.sp,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.asset_audio_existing_kept),
                            color = BatGold,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (result is AudioValidationResult.Valid) {
                Button(
                    onClick = onConfirm,
                    modifier = Modifier.testTag("confirm_audio_upload_button"),
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = BatGold,
                            contentColor = GothamMidnight,
                        ),
                ) {
                    Text(
                        text = stringResource(R.string.asset_audio_confirm_button),
                        fontWeight = FontWeight.Bold,
                    )
                }
            } else {
                Button(
                    onClick = onDismiss,
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = BatGold,
                            contentColor = GothamMidnight,
                        ),
                ) {
                    Text(
                        text = stringResource(R.string.common_got_it),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        },
        dismissButton = {
            if (result is AudioValidationResult.Valid) {
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, GothamBorder),
                ) {
                    Text(text = stringResource(R.string.common_cancel), color = InkPrimary)
                }
            }
        },
    )
}
