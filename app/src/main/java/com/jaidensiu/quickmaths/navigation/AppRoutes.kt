package com.jaidensiu.quickmaths.navigation

import com.jaidensiu.quickmaths.domain.GameMode
import kotlinx.serialization.Serializable

sealed class AppRoute {
    @Serializable
    data object Start : AppRoute()

    @Serializable
    data object Settings : AppRoute()

    @Serializable
    data class Countdown(val mode: GameMode = GameMode.MIXED) : AppRoute()

    @Serializable
    data class Game(val mode: GameMode = GameMode.MIXED) : AppRoute()

    @Serializable
    data class Results(val elapsedTimeMs: Long, val mode: GameMode = GameMode.MIXED) : AppRoute()
}
