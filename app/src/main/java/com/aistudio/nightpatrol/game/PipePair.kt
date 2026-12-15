package com.aistudio.nightpatrol.game

/**
 * One obstacle pair moving from right to left.
 *
 * [x] and [scored] are mutated every frame, so this is deliberately a plain class rather
 * than a data class: identity matters and the generated `copy`/`hashCode` would be
 * misleading for a value that changes 60 times a second.
 */
class PipePair(
    var x: Float,
    val gapTopY: Float,
    val gapBottomY: Float,
    var scored: Boolean = false,
)
