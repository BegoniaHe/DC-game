package com.aistudio.nightpatrol.game

/**
 * Fixed parameters of the virtual playfield.
 *
 * The simulation works in a coordinate space whose height is always
 * [VIRTUAL_HEIGHT]; the renderer scales that space to the real surface so the game
 * plays identically on every screen size.
 */
object GameConstants {
    const val VIRTUAL_HEIGHT = 640f

    /** Duration of one frame at 60 Hz, used to normalise per-frame physics. */
    const val FRAME_MS = 16.666666f

    const val PIPE_WIDTH = 64f
    const val PIPE_SPAWN_SPACING = 210f

    /** Distance between the right screen edge and a newly spawned pipe. */
    const val PIPE_SPAWN_AHEAD_DISTANCE = 80f

    /** Extra distance the very first pipe starts beyond the right edge. */
    const val PIPE_FIRST_OFFSET = 60f

    /** How far past the left edge a pipe travels before it is recycled. */
    const val PIPE_OFFSCREEN_MARGIN = 16f

    const val BIRD_DRAW_SIZE = 46f
    const val BIRD_HITBOX_HALF = 14f

    const val GAP_MARGIN_TOP = 84f
    const val GAP_MARGIN_BOTTOM = 84f

    const val SCREEN_SHAKE_DURATION_MS = 260f

    /** The background scrolls at this fraction of the obstacle speed. */
    const val BACKGROUND_SCROLL_FACTOR = 0.45f

    /** Clamp for the per-frame delta so a stalled frame cannot teleport the bird. */
    const val MIN_DT_FRAMES = 0.05f
    const val MAX_DT_FRAMES = 2.5f
}
