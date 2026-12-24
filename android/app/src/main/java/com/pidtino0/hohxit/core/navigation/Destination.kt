package com.pidtino0.hohxit.core.navigation

import com.pidtino0.hohxit.domain.model.RunResult

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data class Game(val token: Int) : Screen
    data class GameOver(val result: RunResult) : Screen
    data object Rules : Screen
    data object Stats : Screen
}
