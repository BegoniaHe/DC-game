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
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.get
import com.aistudio.nightpatrol.R
import java.io.ByteArrayOutputStream
import kotlin.math.abs

enum class CustomAssetSlot(
    @StringRes val titleRes: Int,
    @StringRes val formatRuleRes: Int,
    @StringRes val sizeRuleRes: Int,
    @StringRes val ratioRuleRes: Int,
    @StringRes val noteResIds: List<Int>,
) {
    CHARACTER_PNG(
        titleRes = R.string.asset_slot_character_png_title,
        formatRuleRes = R.string.asset_slot_format_png_only_full,
        sizeRuleRes = R.string.asset_slot_size_256x256,
        ratioRuleRes = R.string.asset_slot_ratio_square,
        noteResIds =
            listOf(
                R.string.asset_slot_character_png_note_1,
                R.string.asset_slot_character_png_note_2,
                R.string.asset_slot_character_png_note_3,
                R.string.asset_slot_character_png_note_4,
                R.string.asset_slot_character_png_note_5,
            ),
    ),
    CHARACTER_GIF(
        titleRes = R.string.asset_slot_character_gif_title,
        formatRuleRes = R.string.asset_slot_format_gif_only,
        sizeRuleRes = R.string.asset_slot_size_256x256_gif,
        ratioRuleRes = R.string.asset_slot_ratio_square,
        noteResIds =
            listOf(
                R.string.asset_slot_character_gif_note_1,
                R.string.asset_slot_character_gif_note_2,
                R.string.asset_slot_character_gif_note_3,
                R.string.asset_slot_character_gif_note_4,
                R.string.asset_slot_character_gif_note_5,
            ),
    ),
    PIPE_CAP(
        titleRes = R.string.asset_slot_pipe_cap_title,
        formatRuleRes = R.string.asset_slot_format_png_only,
        sizeRuleRes = R.string.asset_slot_size_128x256,
        ratioRuleRes = R.string.asset_slot_ratio_tall,
        noteResIds =
            listOf(
                R.string.asset_slot_pipe_cap_note_1,
                R.string.asset_slot_pipe_cap_note_2,
                R.string.asset_slot_pipe_cap_note_3,
                R.string.asset_slot_pipe_cap_note_4,
            ),
    ),
    PIPE_BODY(
        titleRes = R.string.asset_slot_pipe_body_title,
        formatRuleRes = R.string.asset_slot_format_png_only,
        sizeRuleRes = R.string.asset_slot_size_128x128,
        ratioRuleRes = R.string.asset_slot_ratio_square,
        noteResIds =
            listOf(
                R.string.asset_slot_pipe_body_note_1,
                R.string.asset_slot_pipe_body_note_2,
                R.string.asset_slot_pipe_body_note_3,
                R.string.asset_slot_pipe_body_note_4,
            ),
    ),
    BACKGROUND_PNG(
        titleRes = R.string.asset_slot_background_title,
        formatRuleRes = R.string.asset_slot_format_png_only_full,
        sizeRuleRes = R.string.asset_slot_size_background,
        ratioRuleRes = R.string.asset_slot_ratio_background,
        noteResIds =
            listOf(
                R.string.asset_slot_background_note_1,
                R.string.asset_slot_background_note_2,
                R.string.asset_slot_background_note_3,
                R.string.asset_slot_background_note_4,
            ),
    ),
    BGM_AUDIO(
        titleRes = R.string.asset_slot_bgm_title,
        formatRuleRes = R.string.asset_slot_format_audio,
        sizeRuleRes = R.string.asset_slot_size_bgm,
        ratioRuleRes = R.string.asset_slot_ratio_playable,
        noteResIds =
            listOf(
                R.string.asset_slot_bgm_note_1,
                R.string.asset_slot_bgm_note_2,
            ),
    ),
}

sealed class ImageValidationResult {
    data class ValidPng(
        val bytes: ByteArray,
        val bitmap: ImageBitmap,
        val width: Int,
        val height: Int,
        val ratioText: String?,
        /** Percentage of sampled rows whose left and right edge differ, or `null` when seamless. */
        val seamlessWarningPercent: Int? = null,
    ) : ImageValidationResult()

    data class ValidGif(
        val bytes: ByteArray,
        val decoded: DecodedGif,
        val width: Int,
        val height: Int,
        val ratioText: String?,
        val seamlessWarningPercent: Int? = null,
    ) : ImageValidationResult()

    /**
     * A rejected image, described only by [reason] and the metrics the message needs. The UI
     * layer turns this into localised copy.
     */
    data class Invalid(
        val reason: AssetRejectionReason,
        val actualWidth: Int? = null,
        val actualHeight: Int? = null,
        val actualRatio: String? = null,
        val expectedWidth: Int? = null,
        val expectedHeight: Int? = null,
        val frameCount: Int? = null,
    ) : ImageValidationResult()
}

sealed class AudioValidationResult {
    data class Valid(
        val bytes: ByteArray,
        val fileName: String,
        val extension: String,
        val durationMs: Long,
    ) : AudioValidationResult()

    /**
     * A rejected audio file, described only by [reason] plus the file name and duration that the
     * message needs. The UI layer turns this into localised copy.
     */
    data class Invalid(
        val reason: AssetRejectionReason,
        val fileName: String? = null,
        val durationSeconds: Long? = null,
    ) : AudioValidationResult()
}

/**
 * Validates user-supplied assets before they replace the current ones.
 *
 * The validator is deliberately text-free: it reports a structured rejection reason and the
 * metrics behind it, and the UI layer turns that into a localised message.
 */
class AssetValidator(
    private val context: Context,
) {
    private val pngSignature =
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

    private companion object {
        /** Hard cap on how many bytes we are willing to pull out of a content:// URI. */
        const val MAX_IMAGE_BYTES = 20 * 1024 * 1024
        const val MAX_AUDIO_BYTES = 20 * 1024 * 1024
    }

    fun validateImage(
        uri: Uri,
        slot: CustomAssetSlot,
    ): ImageValidationResult {
        val bytes =
            readBytesFromUri(uri, MAX_IMAGE_BYTES)
                ?: return ImageValidationResult.Invalid(
                    reason = AssetRejectionReason.IMAGE_UNREADABLE,
                )

        if (bytes.isEmpty()) {
            return ImageValidationResult.Invalid(
                reason = AssetRejectionReason.IMAGE_EMPTY,
            )
        }

        return when (slot) {
            CustomAssetSlot.CHARACTER_GIF -> {
                validateGifBytes(bytes)
            }

            CustomAssetSlot.CHARACTER_PNG -> {
                validatePngBytes(
                    bytes,
                    expectedW = 256,
                    expectedH = 256,
                    exactMatch = true,
                    checkSeamless = false,
                )
            }

            CustomAssetSlot.PIPE_CAP -> {
                validatePngBytes(
                    bytes,
                    expectedW = 128,
                    expectedH = 256,
                    exactMatch = true,
                    checkSeamless = false,
                )
            }

            CustomAssetSlot.PIPE_BODY -> {
                validatePngBytes(
                    bytes,
                    expectedW = 128,
                    expectedH = 128,
                    exactMatch = true,
                    checkSeamless = false,
                )
            }

            CustomAssetSlot.BACKGROUND_PNG -> {
                validateBackgroundPngBytes(bytes)
            }

            CustomAssetSlot.BGM_AUDIO -> {
                ImageValidationResult.Invalid(
                    reason = AssetRejectionReason.AUDIO_SLOT_WRONG_TYPE,
                )
            }
        }
    }

    private fun isPng(bytes: ByteArray): Boolean {
        if (bytes.size < 8) return false
        for (i in pngSignature.indices) {
            if (bytes[i] != pngSignature[i]) return false
        }
        return true
    }

    private fun isGif(bytes: ByteArray): Boolean {
        if (bytes.size < 6) return false
        val h = String(bytes, 0, 6, Charsets.US_ASCII)
        return h == "GIF87a" || h == "GIF89a"
    }

    private fun validatePngBytes(
        bytes: ByteArray,
        expectedW: Int,
        expectedH: Int,
        exactMatch: Boolean,
        checkSeamless: Boolean,
    ): ImageValidationResult {
        if (!isPng(bytes)) {
            return ImageValidationResult.Invalid(
                reason = AssetRejectionReason.IMAGE_NOT_PNG,
            )
        }
        val bmp =
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                ?: return ImageValidationResult.Invalid(
                    reason = AssetRejectionReason.IMAGE_PNG_DECODE_FAILED,
                )
        val w = bmp.width
        val h = bmp.height
        val ratioText = formatRatio(w, h)

        if (exactMatch && (w != expectedW || h != expectedH)) {
            bmp.recycle()
            return ImageValidationResult.Invalid(
                reason = AssetRejectionReason.IMAGE_PNG_WRONG_SIZE,
                actualWidth = w,
                actualHeight = h,
                actualRatio = ratioText,
                expectedWidth = expectedW,
                expectedHeight = expectedH,
            )
        }

        val warning = if (checkSeamless) checkHorizontalSeamlessPercent(bmp) else null
        return ImageValidationResult.ValidPng(
            bytes = bytes,
            bitmap = bmp.asImageBitmap(),
            width = w,
            height = h,
            ratioText = ratioText,
            seamlessWarningPercent = warning,
        )
    }

    private fun validateBackgroundPngBytes(bytes: ByteArray): ImageValidationResult {
        if (!isPng(bytes)) {
            return ImageValidationResult.Invalid(
                reason = AssetRejectionReason.BACKGROUND_NOT_PNG,
            )
        }
        if (bytes.size > 10 * 1024 * 1024) {
            return ImageValidationResult.Invalid(
                reason = AssetRejectionReason.BACKGROUND_TOO_LARGE,
            )
        }
        val bmp =
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                ?: return ImageValidationResult.Invalid(
                    reason = AssetRejectionReason.BACKGROUND_PNG_DECODE_FAILED,
                )
        val w = bmp.width
        val h = bmp.height
        val ratioText = formatRatio(w, h)

        if (w < 1080 || h < 960) {
            bmp.recycle()
            return ImageValidationResult.Invalid(
                reason = AssetRejectionReason.BACKGROUND_TOO_SMALL,
                actualWidth = w,
                actualHeight = h,
                actualRatio = ratioText,
            )
        }

        val actualAspect = w.toFloat() / h.toFloat()
        val expectedAspect = 9f / 8f // 1.125
        if (abs(actualAspect - expectedAspect) > 0.03f) {
            bmp.recycle()
            return ImageValidationResult.Invalid(
                reason = AssetRejectionReason.BACKGROUND_WRONG_ASPECT_RATIO,
                actualWidth = w,
                actualHeight = h,
                actualRatio = ratioText,
            )
        }

        val warning = checkHorizontalSeamlessPercent(bmp)
        return ImageValidationResult.ValidPng(
            bytes = bytes,
            bitmap = bmp.asImageBitmap(),
            width = w,
            height = h,
            ratioText = ratioText,
            seamlessWarningPercent = warning,
        )
    }

    private fun validateGifBytes(bytes: ByteArray): ImageValidationResult {
        if (!isGif(bytes)) {
            return ImageValidationResult.Invalid(
                reason = AssetRejectionReason.GIF_NOT_GIF,
            )
        }
        if (bytes.size > 5 * 1024 * 1024) {
            return ImageValidationResult.Invalid(
                reason = AssetRejectionReason.GIF_TOO_LARGE,
            )
        }
        val decoded =
            GifDecoder.decode(bytes)
                ?: return ImageValidationResult.Invalid(
                    reason = AssetRejectionReason.GIF_DECODE_FAILED,
                )

        val w = decoded.width
        val h = decoded.height
        val ratioText = formatRatio(w, h)

        if (w != 256 || h != 256) {
            return ImageValidationResult.Invalid(
                reason = AssetRejectionReason.GIF_WRONG_SIZE,
                actualWidth = w,
                actualHeight = h,
                actualRatio = ratioText,
            )
        }

        if (decoded.frames.size < 2) {
            val frameCount = decoded.frames.size
            decoded.recycleFrames()
            return ImageValidationResult.Invalid(
                reason = AssetRejectionReason.GIF_NOT_ANIMATED,
                actualWidth = w,
                actualHeight = h,
                actualRatio = ratioText,
                frameCount = frameCount,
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

    /**
     * Percentage of the sampled rows whose left and right edge colours differ noticeably, or
     * `null` when the background tiles seamlessly enough to go without a warning.
     */
    private fun checkHorizontalSeamlessPercent(bmp: Bitmap): Int? {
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
            diffRows * 100 / sampled
        } else {
            null
        }
    }

    fun validateAudio(uri: Uri): AudioValidationResult {
        val bytes =
            readBytesFromUri(uri, MAX_AUDIO_BYTES)
                ?: return AudioValidationResult.Invalid(
                    reason = AssetRejectionReason.AUDIO_UNREADABLE,
                )
        val displayName = queryFileName(uri) ?: "custom_bgm"
        val ext =
            detectAudioFormat(bytes, displayName, context.contentResolver.getType(uri))
                ?: return AudioValidationResult.Invalid(
                    reason = AssetRejectionReason.AUDIO_UNSUPPORTED_FORMAT,
                    fileName = displayName,
                )

        // Write to a temporary cache file to verify duration and decodability with
        // MediaMetadataRetriever.
        val tempFile = java.io.File.createTempFile("bgm_check_", ".$ext", context.cacheDir)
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
                        reason = AssetRejectionReason.AUDIO_DECODE_FAILED,
                    )
                }
                if (durationMs < 10_000L || durationMs > 300_000L) {
                    return AudioValidationResult.Invalid(
                        reason = AssetRejectionReason.AUDIO_DURATION_OUT_OF_RANGE,
                        durationSeconds = durationMs / 1000,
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
                reason = AssetRejectionReason.AUDIO_PARSE_FAILED,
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

        if (bytes.size >= 2 && (bytes[0].toInt() and 0xFF) == 0xFF &&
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
        uri: Uri,
        maxBytes: Int,
    ): ByteArray? =
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                val output = ByteArrayOutputStream()
                val chunk = ByteArray(DEFAULT_BUFFER_SIZE)
                var total = 0
                var exceededLimit = false
                while (true) {
                    val read = input.read(chunk)
                    if (read == -1) break
                    total += read
                    if (total > maxBytes) {
                        exceededLimit = true
                        break
                    }
                    output.write(chunk, 0, read)
                }
                if (exceededLimit) null else output.toByteArray()
            }
        }.getOrNull()

    /** Releases the bitmaps of a decoded GIF that is about to be rejected. */
    private fun DecodedGif.recycleFrames() {
        frames.forEach { frame -> runCatching { frame.bitmap.asAndroidBitmap().recycle() } }
    }

    private fun queryFileName(uri: Uri): String? =
        runCatching {
            context.contentResolver
                .query(
                    uri,
                    arrayOf(OpenableColumns.DISPLAY_NAME),
                    null,
                    null,
                    null,
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else {
                        null
                    }
                }
        }.getOrNull()

    /** Aspect ratio of a width/height pair, or `null` when either side is not positive. */
    fun formatRatio(
        w: Int,
        h: Int,
    ): String? {
        if (w <= 0 || h <= 0) return null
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
