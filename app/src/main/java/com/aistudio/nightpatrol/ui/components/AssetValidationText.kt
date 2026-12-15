package com.aistudio.nightpatrol.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.aistudio.nightpatrol.R
import com.aistudio.nightpatrol.media.AssetRejectionReason
import com.aistudio.nightpatrol.media.AudioValidationResult
import com.aistudio.nightpatrol.media.ImageValidationResult

/**
 * Turns the structured rejection reported by the asset validator into the copy the validation
 * dialogs show. Every message is byte-for-byte the same text the validator used to build itself.
 */
@Composable
fun imageRejectionMessage(result: ImageValidationResult.Invalid): String =
    when (result.reason) {
        AssetRejectionReason.IMAGE_UNREADABLE -> {
            stringResource(R.string.asset_error_image_unreadable_message)
        }

        AssetRejectionReason.IMAGE_EMPTY -> {
            stringResource(R.string.asset_error_empty_file_message)
        }

        AssetRejectionReason.IMAGE_NOT_PNG -> {
            stringResource(R.string.asset_error_not_png_message)
        }

        AssetRejectionReason.IMAGE_PNG_DECODE_FAILED -> {
            stringResource(R.string.asset_error_png_decode_failed_message)
        }

        AssetRejectionReason.IMAGE_PNG_WRONG_SIZE -> {
            stringResource(
                R.string.asset_error_png_wrong_size_message,
                result.actualWidth ?: 0,
                result.actualHeight ?: 0,
                result.actualRatio ?: stringResource(R.string.common_unknown),
                result.expectedWidth ?: 0,
                result.expectedHeight ?: 0,
            )
        }

        AssetRejectionReason.BACKGROUND_NOT_PNG -> {
            stringResource(R.string.asset_error_background_not_png_message)
        }

        AssetRejectionReason.BACKGROUND_TOO_LARGE -> {
            stringResource(R.string.asset_error_background_too_large_message)
        }

        AssetRejectionReason.BACKGROUND_PNG_DECODE_FAILED -> {
            stringResource(R.string.asset_error_background_decode_failed_message)
        }

        AssetRejectionReason.BACKGROUND_TOO_SMALL -> {
            stringResource(
                R.string.asset_error_background_too_small_message,
                result.actualWidth ?: 0,
                result.actualHeight ?: 0,
            )
        }

        AssetRejectionReason.BACKGROUND_WRONG_ASPECT_RATIO -> {
            stringResource(
                R.string.asset_error_background_aspect_ratio_message,
                result.actualWidth ?: 0,
                result.actualHeight ?: 0,
                result.actualRatio ?: stringResource(R.string.common_unknown),
            )
        }

        AssetRejectionReason.GIF_NOT_GIF -> {
            stringResource(R.string.asset_error_not_gif_message)
        }

        AssetRejectionReason.GIF_TOO_LARGE -> {
            stringResource(R.string.asset_error_gif_too_large_message)
        }

        AssetRejectionReason.GIF_DECODE_FAILED -> {
            stringResource(R.string.asset_error_gif_decode_failed_message)
        }

        AssetRejectionReason.GIF_WRONG_SIZE -> {
            stringResource(
                R.string.asset_error_gif_wrong_size_message,
                result.actualWidth ?: 0,
                result.actualHeight ?: 0,
                result.actualRatio ?: stringResource(R.string.common_unknown),
            )
        }

        AssetRejectionReason.GIF_NOT_ANIMATED -> {
            stringResource(
                R.string.asset_error_gif_not_animated_message,
                result.frameCount ?: 0,
            )
        }

        AssetRejectionReason.AUDIO_SLOT_WRONG_TYPE -> {
            stringResource(R.string.asset_error_audio_slot_wrong_type_message)
        }

        // The remaining reasons are only ever raised by audio validation.
        AssetRejectionReason.AUDIO_UNREADABLE,
        AssetRejectionReason.AUDIO_UNSUPPORTED_FORMAT,
        AssetRejectionReason.AUDIO_DECODE_FAILED,
        AssetRejectionReason.AUDIO_DURATION_OUT_OF_RANGE,
        AssetRejectionReason.AUDIO_PARSE_FAILED,
        -> {
            stringResource(R.string.asset_error_image_unreadable_message)
        }
    }

/** Localised "how to fix it" line of a rejected image upload. */
@Composable
fun imageRejectionSuggestion(result: ImageValidationResult.Invalid): String =
    when (result.reason) {
        AssetRejectionReason.IMAGE_UNREADABLE -> {
            stringResource(R.string.asset_error_image_unreadable_suggestion)
        }

        AssetRejectionReason.IMAGE_EMPTY -> {
            stringResource(R.string.asset_error_empty_file_suggestion)
        }

        AssetRejectionReason.IMAGE_NOT_PNG -> {
            stringResource(R.string.asset_error_not_png_suggestion)
        }

        AssetRejectionReason.IMAGE_PNG_DECODE_FAILED -> {
            stringResource(R.string.asset_error_png_decode_failed_suggestion)
        }

        AssetRejectionReason.IMAGE_PNG_WRONG_SIZE -> {
            stringResource(
                R.string.asset_error_png_wrong_size_suggestion,
                result.expectedWidth ?: 0,
                result.expectedHeight ?: 0,
            )
        }

        AssetRejectionReason.BACKGROUND_NOT_PNG -> {
            stringResource(R.string.asset_error_background_not_png_suggestion)
        }

        AssetRejectionReason.BACKGROUND_TOO_LARGE -> {
            stringResource(R.string.asset_error_background_too_large_suggestion)
        }

        AssetRejectionReason.BACKGROUND_PNG_DECODE_FAILED -> {
            stringResource(R.string.asset_error_background_decode_failed_suggestion)
        }

        AssetRejectionReason.BACKGROUND_TOO_SMALL -> {
            stringResource(R.string.asset_error_background_too_small_suggestion)
        }

        AssetRejectionReason.BACKGROUND_WRONG_ASPECT_RATIO -> {
            stringResource(R.string.asset_error_background_aspect_ratio_suggestion)
        }

        AssetRejectionReason.GIF_NOT_GIF -> {
            stringResource(R.string.asset_error_not_gif_suggestion)
        }

        AssetRejectionReason.GIF_TOO_LARGE -> {
            stringResource(R.string.asset_error_gif_too_large_suggestion)
        }

        AssetRejectionReason.GIF_DECODE_FAILED -> {
            stringResource(R.string.asset_error_gif_decode_failed_suggestion)
        }

        AssetRejectionReason.GIF_WRONG_SIZE -> {
            stringResource(R.string.asset_error_gif_wrong_size_suggestion)
        }

        AssetRejectionReason.GIF_NOT_ANIMATED -> {
            stringResource(R.string.asset_error_gif_not_animated_suggestion)
        }

        AssetRejectionReason.AUDIO_SLOT_WRONG_TYPE -> {
            stringResource(R.string.asset_error_audio_slot_wrong_type_suggestion)
        }

        // The remaining reasons are only ever raised by audio validation.
        AssetRejectionReason.AUDIO_UNREADABLE,
        AssetRejectionReason.AUDIO_UNSUPPORTED_FORMAT,
        AssetRejectionReason.AUDIO_DECODE_FAILED,
        AssetRejectionReason.AUDIO_DURATION_OUT_OF_RANGE,
        AssetRejectionReason.AUDIO_PARSE_FAILED,
        -> {
            stringResource(R.string.asset_error_image_unreadable_suggestion)
        }
    }

/** Localised headline of a rejected audio upload. */
@Composable
fun audioRejectionMessage(result: AudioValidationResult.Invalid): String =
    when (result.reason) {
        AssetRejectionReason.AUDIO_UNREADABLE -> {
            stringResource(R.string.asset_error_audio_unreadable_message)
        }

        AssetRejectionReason.AUDIO_UNSUPPORTED_FORMAT -> {
            stringResource(
                R.string.asset_error_audio_unsupported_format_message,
                result.fileName.orEmpty(),
            )
        }

        AssetRejectionReason.AUDIO_DECODE_FAILED -> {
            stringResource(R.string.asset_error_audio_decode_failed_message)
        }

        AssetRejectionReason.AUDIO_DURATION_OUT_OF_RANGE -> {
            stringResource(
                R.string.asset_error_audio_duration_message,
                result.durationSeconds ?: 0L,
            )
        }

        AssetRejectionReason.AUDIO_PARSE_FAILED -> {
            stringResource(R.string.asset_error_audio_parse_failed_message)
        }

        // The remaining reasons are only ever raised by image validation.
        AssetRejectionReason.IMAGE_UNREADABLE,
        AssetRejectionReason.IMAGE_EMPTY,
        AssetRejectionReason.IMAGE_NOT_PNG,
        AssetRejectionReason.IMAGE_PNG_DECODE_FAILED,
        AssetRejectionReason.IMAGE_PNG_WRONG_SIZE,
        AssetRejectionReason.BACKGROUND_NOT_PNG,
        AssetRejectionReason.BACKGROUND_TOO_LARGE,
        AssetRejectionReason.BACKGROUND_PNG_DECODE_FAILED,
        AssetRejectionReason.BACKGROUND_TOO_SMALL,
        AssetRejectionReason.BACKGROUND_WRONG_ASPECT_RATIO,
        AssetRejectionReason.GIF_NOT_GIF,
        AssetRejectionReason.GIF_TOO_LARGE,
        AssetRejectionReason.GIF_DECODE_FAILED,
        AssetRejectionReason.GIF_WRONG_SIZE,
        AssetRejectionReason.GIF_NOT_ANIMATED,
        AssetRejectionReason.AUDIO_SLOT_WRONG_TYPE,
        -> {
            stringResource(R.string.asset_error_audio_unreadable_message)
        }
    }

/** Localised "how to fix it" line of a rejected audio upload. */
@Composable
fun audioRejectionSuggestion(result: AudioValidationResult.Invalid): String =
    when (result.reason) {
        AssetRejectionReason.AUDIO_UNREADABLE -> {
            stringResource(R.string.asset_error_audio_unreadable_suggestion)
        }

        AssetRejectionReason.AUDIO_UNSUPPORTED_FORMAT -> {
            stringResource(R.string.asset_error_audio_unsupported_format_suggestion)
        }

        AssetRejectionReason.AUDIO_DECODE_FAILED -> {
            stringResource(R.string.asset_error_audio_decode_failed_suggestion)
        }

        AssetRejectionReason.AUDIO_DURATION_OUT_OF_RANGE -> {
            stringResource(R.string.asset_error_audio_duration_suggestion)
        }

        AssetRejectionReason.AUDIO_PARSE_FAILED -> {
            stringResource(R.string.asset_error_audio_parse_failed_suggestion)
        }

        // The remaining reasons are only ever raised by image validation.
        AssetRejectionReason.IMAGE_UNREADABLE,
        AssetRejectionReason.IMAGE_EMPTY,
        AssetRejectionReason.IMAGE_NOT_PNG,
        AssetRejectionReason.IMAGE_PNG_DECODE_FAILED,
        AssetRejectionReason.IMAGE_PNG_WRONG_SIZE,
        AssetRejectionReason.BACKGROUND_NOT_PNG,
        AssetRejectionReason.BACKGROUND_TOO_LARGE,
        AssetRejectionReason.BACKGROUND_PNG_DECODE_FAILED,
        AssetRejectionReason.BACKGROUND_TOO_SMALL,
        AssetRejectionReason.BACKGROUND_WRONG_ASPECT_RATIO,
        AssetRejectionReason.GIF_NOT_GIF,
        AssetRejectionReason.GIF_TOO_LARGE,
        AssetRejectionReason.GIF_DECODE_FAILED,
        AssetRejectionReason.GIF_WRONG_SIZE,
        AssetRejectionReason.GIF_NOT_ANIMATED,
        AssetRejectionReason.AUDIO_SLOT_WRONG_TYPE,
        -> {
            stringResource(R.string.asset_error_audio_unreadable_suggestion)
        }
    }
