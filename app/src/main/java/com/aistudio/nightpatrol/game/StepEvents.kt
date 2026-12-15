package com.aistudio.nightpatrol.game

/** Side effects produced by a single [FlappyGameSimulation.step] call. */
data class StepEvents(
    val scored: Boolean,
    val collided: Boolean,
)
