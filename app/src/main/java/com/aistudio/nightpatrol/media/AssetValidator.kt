package com.aistudio.nightpatrol.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.IntSize
import androidx.core.graphics.get
import com.aistudio.nightpatrol.R
import java.util.Locale
import kotlin.math.abs

enum class CustomAssetSlot(
    @StringRes val titleRes: Int,
    /** Exact pixel size a PNG must have, or `null` when the slot accepts a size range. */
    val expectedPngSize: IntSize? = null,
) {
    CHARACTER_PNG(
        titleRes = R.string.asset_slot_character_png_title,
        expectedPngSize = IntSize(256, 256),
    ),
    CHARACTER_GIF(
        titleRes = R.string.asset_slot_character_gif_title,
    ),
    PIPE_CAP(
        titleRes = R.string.asset_slot_pipe_cap_title,
        expectedPngSize = IntSize(128, 256),
    ),
    PIPE_BODY(
        titleRes = R.string.asset_slot_pipe_body_title,
        expectedPngSize = IntSize(128, 128),
    ),
    BACKGROUND_PNG(
        titleRes = R.string.asset_slot_background_title,
    ),
    BGM_AUDIO(
        titleRes = R.string.asset_slot_bgm_title,
    ),
}

sealed class ImageValidationResult {
    data class ValidPng(
        val bytes: ByteArray,
        val bitmap: ImageBitmap,
        val width: Int,
        val height: Int,
        val ratioText: String,
        val warningMessage: String? = null,
    ) : ImageValidationResult() {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is ValidPng) return false
            return bytes.contentEquals(other.bytes) &&
                bitmap === other.bitmap &&
                width == other.width &&
                height == other.height &&
                ratioText == other.ratioText &&
                warningMessage == other.warningMessage
        }

        override fun hashCode(): Int {
            var result = bytes.contentHashCode()
            result = HASH_MULTIPLIER * result + System.identityHashCode(bitmap)
            result = HASH_MULTIPLIER * result + width
            result = HASH_MULTIPLIER * result + height
            result = HASH_MULTIPLIER * result + ratioText.hashCode()
            result = HASH_MULTIPLIER * result + (warningMessage?.hashCode() ?: 0)
            return result
        }
    }

    data class ValidGif(
        val bytes: ByteArray,
        val decoded: DecodedGif,
        val width: Int,
        val height: Int,
        val ratioText: String,
        val warningMessage: String? = null,
    ) : ImageValidationResult() {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is ValidGif) return false
            return bytes.contentEquals(other.bytes) &&
                decoded === other.decoded &&
                width == other.width &&
                height == other.height &&
                ratioText == other.ratioText &&
                warningMessage == other.warningMessage
        }

        override fun hashCode(): Int {
            var result = bytes.contentHashCode()
            result = HASH_MULTIPLIER * result + System.identityHashCode(decoded)
            result = HASH_MULTIPLIER * result + width
            result = HASH_MULTIPLIER * result + height
            result = HASH_MULTIPLIER * result + ratioText.hashCode()
            result = HASH_MULTIPLIER * result + (warningMessage?.hashCode() ?: 0)
            return result
        }
    }

    data class Invalid(
        val actualWidth: Int? = null,
        val actualHeight: Int? = null,
        val actualRatio: String? = null,
        val errorMessage: String,
        val suggestion: String,
    ) : ImageValidationResult()
}

sealed class AudioValidationResult {
    data class Valid(
        val bytes: ByteArray,
        val fileName: String,
        val extension: String,
        val durationMs: Long,
    ) : AudioValidationResult() {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Valid) return false
            return bytes.contentEquals(other.bytes) &&
                fileName == other.fileName &&
                extension == other.extension &&
                durationMs == other.durationMs
        }

        override fun hashCode(): Int {
            var result = bytes.contentHashCode()
            result = HASH_MULTIPLIER * result + fileName.hashCode()
            result = HASH_MULTIPLIER * result + extension.hashCode()
            result = HASH_MULTIPLIER * result + durationMs.hashCode()
            return result
        }
    }

    data class Invalid(
        val errorMessage: String,
        val suggestion: String,
    ) : AudioValidationResult()
}

private const val HASH_MULTIPLIER = 31

object AssetValidator {
    private val PNG_SIGNATURE =
        byteArrayOf(
            0x89.toByte(),
            0x50,
            0x4E,
            0x47,
            0x0D,
            0x0A,
            0x1A,
            0x0A,
        )

    fun validateImage(
        context: Context,
        uri: Uri,
        slot: CustomAssetSlot,
    ): ImageValidationResult {
        val bytes =
            readBytesFromUri(context, uri)
                ?: return ImageValidationResult.Invalid(
                    errorMessage =
                        context.getString(
                            R.string.asset_error_image_unreadable_short_message,
                        ),
                    suggestion =
                        context.getString(
                            R.string.asset_error_image_unreadable_suggestion,
                        ),
                )

        if (bytes.isEmpty()) {
            return ImageValidationResult.Invalid(
                errorMessage = context.getString(R.string.asset_error_empty_file_message),
                suggestion = context.getString(R.string.asset_error_empty_file_suggestion),
            )
        }

        return when (slot) {
            CustomAssetSlot.CHARACTER_GIF -> {
                validateGifBytes(context, bytes)
            }

            CustomAssetSlot.BACKGROUND_PNG -> {
                validateBackgroundPngBytes(context, bytes)
            }

            CustomAssetSlot.CHARACTER_PNG,
            CustomAssetSlot.PIPE_CAP,
            CustomAssetSlot.PIPE_BODY,
            -> {
                validateFixedSizePng(context, bytes, slot)
            }

            CustomAssetSlot.BGM_AUDIO -> {
                ImageValidationResult.Invalid(
                    errorMessage =
                        context.getString(
                            R.string.asset_error_audio_slot_wrong_type_message,
                        ),
                    suggestion =
                        context.getString(
                            R.string.asset_error_audio_slot_wrong_type_suggestion,
                        ),
                )
            }
        }
    }

    private fun isPng(bytes: ByteArray): Boolean {
        if (bytes.size < 8) return false
        for (i in PNG_SIGNATURE.indices) {
            if (bytes[i] != PNG_SIGNATURE[i]) return false
        }
        return true
    }

    private fun isGif(bytes: ByteArray): Boolean {
        if (bytes.size < 6) return false
        val h = String(bytes, 0, 6, Charsets.US_ASCII)
        return h == "GIF87a" || h == "GIF89a"
    }

    private fun validateFixedSizePng(
        context: Context,
        bytes: ByteArray,
        slot: CustomAssetSlot,
    ): ImageValidationResult {
        val expectedSize =
            checkNotNull(slot.expectedPngSize) {
                "Slot ${slot.name} does not declare a fixed PNG size"
            }
        return validatePngBytes(context, bytes, expectedSize.width, expectedSize.height)
    }

    private fun validatePngBytes(
        context: Context,
        bytes: ByteArray,
        expectedW: Int,
        expectedH: Int,
    ): ImageValidationResult {
        if (!isPng(bytes)) {
            return ImageValidationResult.Invalid(
                errorMessage = context.getString(R.string.asset_error_not_png_message),
                suggestion = context.getString(R.string.asset_error_not_png_suggestion),
            )
        }
        val bmp =
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                ?: return ImageValidationResult.Invalid(
                    errorMessage =
                        context.getString(
                            R.string.asset_error_png_decode_failed_message,
                        ),
                    suggestion =
                        context.getString(
                            R.string.asset_error_png_decode_failed_suggestion,
                        ),
                )
        val w = bmp.width
        val h = bmp.height
        val ratioText = formatRatio(w, h).ifEmpty { context.getString(R.string.common_unknown) }

        if (w != expectedW || h != expectedH) {
            bmp.recycle()
            return ImageValidationResult.Invalid(
                actualWidth = w,
                actualHeight = h,
                actualRatio = ratioText,
                errorMessage =
                    context.getString(
                        R.string.asset_error_png_wrong_size_message,
                        w,
                        h,
                        ratioText,
                        expectedW,
                        expectedH,
                    ),
                suggestion =
                    context.getString(
                        R.string.asset_error_png_wrong_size_suggestion,
                        expectedW,
                        expectedH,
                    ),
            )
        }

        return ImageValidationResult.ValidPng(
            bytes = bytes,
            bitmap = bmp.asImageBitmap(),
            width = w,
            height = h,
            ratioText = ratioText,
        )
    }

    private fun validateBackgroundPngBytes(
        context: Context,
        bytes: ByteArray,
    ): ImageValidationResult {
        if (!isPng(bytes)) {
            return ImageValidationResult.Invalid(
                errorMessage = context.getString(R.string.asset_error_background_not_png_message),
                suggestion = context.getString(R.string.asset_error_background_not_png_suggestion),
            )
        }
        if (bytes.size > 10 * 1024 * 1024) {
            return ImageValidationResult.Invalid(
                errorMessage = context.getString(R.string.asset_error_background_too_large_message),
                suggestion =
                    context.getString(
                        R.string.asset_error_background_too_large_suggestion,
                    ),
            )
        }
        val bmp =
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                ?: return ImageValidationResult.Invalid(
                    errorMessage =
                        context.getString(
                            R.string.asset_error_background_decode_failed_message,
                        ),
                    suggestion =
                        context.getString(
                            R.string.asset_error_background_decode_failed_suggestion,
                        ),
                )
        val w = bmp.width
        val h = bmp.height
        val ratioText = formatRatio(w, h).ifEmpty { context.getString(R.string.common_unknown) }

        if (w < 1080 || h < 960) {
            bmp.recycle()
            return ImageValidationResult.Invalid(
                actualWidth = w,
                actualHeight = h,
                actualRatio = ratioText,
                errorMessage =
                    context.getString(
                        R.string.asset_error_background_too_small_message,
                        w,
                        h,
                    ),
                suggestion =
                    context.getString(
                        R.string.asset_error_background_too_small_suggestion,
                    ),
            )
        }

        val actualAspect = w.toFloat() / h.toFloat()
        val expectedAspect = 9f / 8f // 1.125
        if (abs(actualAspect - expectedAspect) > 0.03f) {
            bmp.recycle()
            return ImageValidationResult.Invalid(
                actualWidth = w,
                actualHeight = h,
                actualRatio = ratioText,
                errorMessage =
                    context.getString(
                        R.string.asset_error_background_aspect_ratio_message,
                        w,
                        h,
                        ratioText,
                    ),
                suggestion =
                    context.getString(
                        R.string.asset_error_background_aspect_ratio_suggestion,
                    ),
            )
        }

        val warning = checkHorizontalSeamlessWarning(context, bmp)
        return ImageValidationResult.ValidPng(
            bytes = bytes,
            bitmap = bmp.asImageBitmap(),
            width = w,
            height = h,
            ratioText = ratioText,
            warningMessage = warning,
        )
    }

    private fun validateGifBytes(
        context: Context,
        bytes: ByteArray,
    ): ImageValidationResult {
        if (!isGif(bytes)) {
            return ImageValidationResult.Invalid(
                errorMessage = context.getString(R.string.asset_error_not_gif_message),
                suggestion = context.getString(R.string.asset_error_not_gif_suggestion),
            )
        }
        if (bytes.size > 5 * 1024 * 1024) {
            return ImageValidationResult.Invalid(
                errorMessage = context.getString(R.string.asset_error_gif_too_large_message),
                suggestion = context.getString(R.string.asset_error_gif_too_large_suggestion),
            )
        }
        val decoded =
            GifDecoder.decode(bytes)
                ?: return ImageValidationResult.Invalid(
                    errorMessage =
                        context.getString(
                            R.string.asset_error_gif_decode_failed_message,
                        ),
                    suggestion =
                        context.getString(
                            R.string.asset_error_gif_decode_failed_suggestion,
                        ),
                )

        val w = decoded.width
        val h = decoded.height
        val ratioText = formatRatio(w, h).ifEmpty { context.getString(R.string.common_unknown) }

        if (w != 256 || h != 256) {
            return ImageValidationResult.Invalid(
                actualWidth = w,
                actualHeight = h,
                actualRatio = ratioText,
                errorMessage =
                    context.getString(
                        R.string.asset_error_gif_wrong_size_message,
                        w,
                        h,
                        ratioText,
                    ),
                suggestion = context.getString(R.string.asset_error_gif_wrong_size_suggestion),
            )
        }

        if (decoded.frames.size < 2) {
            return ImageValidationResult.Invalid(
                actualWidth = w,
                actualHeight = h,
                actualRatio = ratioText,
                errorMessage =
                    context.getString(
                        R.string.asset_error_gif_not_animated_message,
                        decoded.frames.size,
                    ),
                suggestion = context.getString(R.string.asset_error_gif_not_animated_suggestion),
            )
        }

        return ImageValidationResult.ValidGif(
            bytes = bytes,
            decoded = decoded,
            width = w,
            height = h,
            ratioText = ratioText,
        )
    }

    private fun checkHorizontalSeamlessWarning(
        context: Context,
        bmp: Bitmap,
    ): String? {
        val w = bmp.width
        val h = bmp.height
        if (w < 2 || h < 2) return null
        var diffRows = 0
        val step = maxOf(1, h / 240)
        var sampled = 0
        for (y in 0 until h step step) {
            sampled++
            val left = bmp[0, y]
            val right = bmp[w - 1, y]
            val dr = abs(Color.red(left) - Color.red(right))
            val dg = abs(Color.green(left) - Color.green(right))
            val db = abs(Color.blue(left) - Color.blue(right))
            if ((dr + dg + db) / 3 > 22) {
                diffRows++
            }
        }
        return if (sampled > 0 && diffRows.toFloat() / sampled > 0.08f) {
            context.getString(
                R.string.asset_background_seamless_warning,
                diffRows * 100 / sampled,
            )
        } else {
            null
        }
    }

    fun validateAudio(
        context: Context,
        uri: Uri,
        isSfx: Boolean = false,
    ): AudioValidationResult {
        val bytes =
            readBytesFromUri(context, uri)
                ?: return AudioValidationResult.Invalid(
                    errorMessage =
                        context.getString(
                            R.string.asset_error_audio_unreadable_short_message,
                        ),
                    suggestion =
                        context.getString(
                            R.string.asset_error_audio_unreadable_suggestion,
                        ),
                )
        val displayName = queryFileName(context, uri) ?: if (isSfx) "custom_sfx" else "custom_bgm"
        val ext =
            detectAudioFormat(bytes, displayName, context.contentResolver.getType(uri))
                ?: return AudioValidationResult.Invalid(
                    errorMessage =
                        context.getString(
                            R.string.asset_error_audio_unsupported_format_message,
                            displayName,
                        ),
                    suggestion =
                        context.getString(
                            R.string.asset_error_audio_unsupported_format_suggestion,
                        ),
                )

        val tempFile = java.io.File.createTempFile("audio_check_", ".$ext", context.cacheDir)
        return try {
            tempFile.writeBytes(bytes)
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(tempFile.absolutePath)
                val durationStr =
                    retriever.extractMetadata(
                        MediaMetadataRetriever.METADATA_KEY_DURATION,
                    )
                val hasAudio =
                    retriever.extractMetadata(
                        MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO,
                    )
                val durationMs = durationStr?.toLongOrNull() ?: 0L
                if (hasAudio == null && durationMs <= 0L) {
                    return AudioValidationResult.Invalid(
                        errorMessage =
                            context.getString(
                                R.string.asset_error_audio_decode_failed_message,
                            ),
                        suggestion =
                            context.getString(
                                R.string.asset_error_audio_decode_failed_suggestion,
                            ),
                    )
                }
                val minMs = if (isSfx) 100L else 10_000L
                val maxMs = if (isSfx) 3_000L else 300_000L
                if (durationMs < minMs || durationMs > maxMs) {
                    val secText = String.format(Locale.getDefault(), "%.1f", durationMs / 1000f)
                    return AudioValidationResult.Invalid(
                        errorMessage =
                            context.getString(
                                R.string.asset_error_audio_duration_seconds_message,
                                secText,
                            ),
                        suggestion =
                            if (isSfx) {
                                context.getString(
                                    R.string.asset_error_audio_sfx_duration_suggestion,
                                )
                            } else {
                                context.getString(R.string.asset_error_audio_duration_suggestion)
                            },
                    )
                }
                AudioValidationResult.Valid(
                    bytes = bytes,
                    fileName = displayName,
                    extension = ext,
                    durationMs = durationMs,
                )
            } finally {
                retriever.release()
            }
        } catch (_: Exception) {
            AudioValidationResult.Invalid(
                errorMessage = context.getString(R.string.asset_error_audio_parse_failed_message),
                suggestion = context.getString(R.string.asset_error_audio_parse_failed_suggestion),
            )
        } finally {
            tempFile.delete()
        }
    }

    private fun detectAudioFormat(
        bytes: ByteArray,
        name: String,
        mime: String?,
    ): String? {
        if (bytes.size >= 12 &&
            bytes[0] == 'R'.code.toByte() && bytes[1] == 'I'.code.toByte() &&
            bytes[2] == 'F'.code.toByte() && bytes[3] == 'F'.code.toByte() &&
            bytes[8] == 'W'.code.toByte() && bytes[9] == 'A'.code.toByte() &&
            bytes[10] == 'V'.code.toByte() && bytes[11] == 'E'.code.toByte()
        ) {
            return "wav"
        }

        if (bytes.size >= 4 &&
            bytes[0] == 'O'.code.toByte() && bytes[1] == 'g'.code.toByte() &&
            bytes[2] == 'g'.code.toByte() && bytes[3] == 'S'.code.toByte()
        ) {
            return "ogg"
        }

        if (bytes.size >= 3 &&
            bytes[0] == 'I'.code.toByte() && bytes[1] == 'D'.code.toByte() &&
            bytes[2] == '3'.code.toByte()
        ) {
            return "mp3"
        }

        if (bytes.size >= 2 &&
            (bytes[0].toInt() and 0xFF) == 0xFF &&
            (bytes[1].toInt() and 0xE0) == 0xE0
        ) {
            return "mp3"
        }

        val lower = name.lowercase()
        return when {
            lower.endsWith(".mp3") || mime == "audio/mpeg" || mime == "audio/mp3" -> "mp3"
            lower.endsWith(".wav") || mime == "audio/wav" || mime == "audio/x-wav" -> "wav"
            lower.endsWith(".ogg") || mime == "audio/ogg" || mime == "application/ogg" -> "ogg"
            else -> null
        }
    }

    private fun readBytesFromUri(
        context: Context,
        uri: Uri,
    ): ByteArray? =
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        }.getOrNull()

    private fun queryFileName(
        context: Context,
        uri: Uri,
    ): String? =
        runCatching {
            context.contentResolver
                .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else {
                        null
                    }
                }
        }.getOrNull()

    /**
     * Reduced width/height ratio such as "1:1". Returns an empty string when the dimensions are
     * unusable, so callers can fall back to their own localized label.
     */
    fun formatRatio(
        w: Int,
        h: Int,
    ): String {
        if (w <= 0 || h <= 0) return ""
        val g = gcd(w, h)
        return "${w / g}:${h / g}"
    }

    private fun gcd(
        a: Int,
        b: Int,
    ): Int {
        var x = a
        var y = b
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        return x
    }
}
