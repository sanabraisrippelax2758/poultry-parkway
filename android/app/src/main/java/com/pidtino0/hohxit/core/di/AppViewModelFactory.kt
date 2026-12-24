package com.pidtino0.hohxit.core.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.pidtino0.hohxit.domain.usecase.ResolveCatchUseCase
import com.pidtino0.hohxit.domain.usecase.ScoreRunUseCase
import com.pidtino0.hohxit.presentation.app.AppViewModel
import com.pidtino0.hohxit.presentation.game.GameViewModel
import com.pidtino0.hohxit.presentation.gameover.GameOverViewModel
import com.pidtino0.hohxit.presentation.menu.MenuViewModel
import com.pidtino0.hohxit.presentation.rules.GameRulesViewModel
import com.pidtino0.hohxit.presentation.splash.SplashViewModel
import com.pidtino0.hohxit.presentation.stats.StatsViewModel

val AppViewModelFactory: ViewModelProvider.Factory = viewModelFactory {
    initializer { AppViewModel() }
    initializer { SplashViewModel() }
    initializer { MenuViewModel(ServiceLocator.runRepository) }
    initializer {
        GameViewModel(
            repository = ServiceLocator.runRepository,
            resolveCatch = ResolveCatchUseCase(),
            scoreRun = ScoreRunUseCase(ServiceLocator.runRepository)
        )
    }
    initializer { GameOverViewModel(ServiceLocator.runRepository) }
    initializer { GameRulesViewModel(ServiceLocator.runRepository) }
    initializer { StatsViewModel(ServiceLocator.runRepository) }
}
