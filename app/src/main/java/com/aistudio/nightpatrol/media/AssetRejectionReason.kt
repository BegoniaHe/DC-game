package com.aistudio.nightpatrol.media

/**
 * Every distinct reason [AssetValidator] can refuse a user-supplied asset.
 *
 * The enum carries no text: `ui/components/AssetValidationText.kt` maps each entry (plus the
 * metrics recorded next to it) to the localised message shown in the validation dialog.
 */
enum class AssetRejectionReason {
    /** The picked image could not be read, or it exceeds the 20 MB read limit. */
    IMAGE_UNREADABLE,

    /** The picked image file is empty. */
    IMAGE_EMPTY,

    /** The picked file does not start with the PNG signature. */
    IMAGE_NOT_PNG,

    /** The PNG bytes could not be decoded into a bitmap. */
    IMAGE_PNG_DECODE_FAILED,

    /** The PNG does not have the exact width and height the slot requires. */
    IMAGE_PNG_WRONG_SIZE,

    /** The picked background file does not start with the PNG signature. */
    BACKGROUND_NOT_PNG,

    /** The background PNG is larger than the recommended 10 MB limit. */
    BACKGROUND_TOO_LARGE,

    /** The background PNG bytes could not be decoded into a bitmap. */
    BACKGROUND_PNG_DECODE_FAILED,

    /** The background is smaller than the minimum recommended resolution. */
    BACKGROUND_TOO_SMALL,

    /** The background deviates from the 9:8 aspect ratio the game needs. */
    BACKGROUND_WRONG_ASPECT_RATIO,

    /** The picked file does not start with a GIF87a / GIF89a header. */
    GIF_NOT_GIF,

    /** The animated GIF is larger than the recommended 5 MB limit. */
    GIF_TOO_LARGE,

    /** The GIF bytes hold no usable frame data. */
    GIF_DECODE_FAILED,

    /** The GIF is not 256 by 256 pixels. */
    GIF_WRONG_SIZE,

    /** The GIF decodes to a single frame, so it is not animated. */
    GIF_NOT_ANIMATED,

    /** An image was picked through the background music entry, which only accepts audio. */
    AUDIO_SLOT_WRONG_TYPE,

    /** The picked audio file could not be read, or it exceeds the 20 MB read limit. */
    AUDIO_UNREADABLE,

    /** The picked audio container is not MP3, WAV or OGG. */
    AUDIO_UNSUPPORTED_FORMAT,

    /** The audio file exposes neither an audio stream nor a duration. */
    AUDIO_DECODE_FAILED,

    /** The audio duration falls outside the allowed 10 seconds to 5 minutes range. */
    AUDIO_DURATION_OUT_OF_RANGE,

    /** The audio file could not be parsed at all, for example because of a broken codec. */
    AUDIO_PARSE_FAILED,
}
