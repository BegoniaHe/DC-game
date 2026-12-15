package com.aistudio.nightpatrol.ui.navigation

/**
 * Every destination in the app.
 *
 * Plain route strings are enough here: there is a single module and no destination takes an
 * argument, so type-safe routes would only add a serialization dependency.
 */
object NightPatrolDestination {
    const val HOME = "home"
    const val GAME = "game"
    const val HIGH_SCORES = "high_scores"
    const val RECENT_SCORES = "recent_scores"
    const val SKINS = "skins"
    const val SETTINGS = "settings"
}
