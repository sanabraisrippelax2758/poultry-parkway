package com.pidtino0.hohxit.presentation.app

import androidx.lifecycle.ViewModel
import com.pidtino0.hohxit.core.navigation.Screen
import com.pidtino0.hohxit.domain.model.RunResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val backStack = ArrayDeque<Screen>()
    private var runToken = 0

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val _canGoBack = MutableStateFlow(false)
    val canGoBack: StateFlow<Boolean> = _canGoBack.asStateFlow()

    fun openMenu() {
        backStack.clear()
        show(Screen.Menu)
    }

    fun openGame() {
        push()
        runToken += 1
        show(Screen.Game(runToken))
    }

    fun openRules() {
        push()
        show(Screen.Rules)
    }

    fun openStats() {
        push()
        show(Screen.Stats)
    }

    fun replayRun() {
        backStack.clear()
        backStack.addLast(Screen.Menu)
        runToken += 1
        show(Screen.Game(runToken))
    }

    fun finishRun(result: RunResult) {
        backStack.clear()
        backStack.addLast(Screen.Menu)
        show(Screen.GameOver(result))
    }

    fun back() {
        val previous = backStack.removeLastOrNull() ?: return
        _screen.value = previous
        _canGoBack.value = backStack.isNotEmpty()
    }

    private fun push() {
        val current = _screen.value
        if (current !is Screen.Splash) backStack.addLast(current)
    }

    private fun show(target: Screen) {
        _screen.value = target
        _canGoBack.value = backStack.isNotEmpty()
    }
}
