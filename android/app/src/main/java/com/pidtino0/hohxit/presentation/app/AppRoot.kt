package com.pidtino0.hohxit.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pidtino0.hohxit.core.di.AppViewModelFactory
import com.pidtino0.hohxit.core.navigation.Screen
import com.pidtino0.hohxit.presentation.game.GameScreen
import com.pidtino0.hohxit.presentation.gameover.GameOverScreen
import com.pidtino0.hohxit.presentation.menu.MenuScreen
import com.pidtino0.hohxit.presentation.rules.GameRulesPanel
import com.pidtino0.hohxit.presentation.splash.SplashScreen
import com.pidtino0.hohxit.presentation.stats.StatsPanel

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = AppViewModelFactory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val canGoBack by appViewModel.canGoBack.collectAsStateWithLifecycle()

    BackHandler(enabled = canGoBack) { appViewModel.back() }

    AnimatedContent(
        targetState = screen,
        transitionSpec = {
            fadeIn(animationSpec = tween(durationMillis = 420)) togetherWith
                fadeOut(animationSpec = tween(durationMillis = 280))
        },
        label = "app_root"
    ) { current ->
        when (current) {
            is Screen.Splash -> SplashScreen(onFinished = appViewModel::openMenu)
            is Screen.Menu -> MenuScreen(
                onStartRun = appViewModel::openGame,
                onRules = appViewModel::openRules,
                onStats = appViewModel::openStats
            )
            is Screen.Game -> GameScreen(
                runToken = current.token,
                onRunFinished = appViewModel::finishRun,
                onMenu = appViewModel::openMenu
            )
            is Screen.GameOver -> GameOverScreen(
                result = current.result,
                onRunAgain = appViewModel::replayRun,
                onMenu = appViewModel::openMenu
            )
            is Screen.Rules -> GameRulesPanel(onMenu = appViewModel::back)
            is Screen.Stats -> StatsPanel(onMenu = appViewModel::back)
        }
    }
}
