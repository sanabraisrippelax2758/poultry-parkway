package com.pidtino0.hohxit.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pidtino0.hohxit.domain.repository.RunRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MenuViewModel(private val repository: RunRepository) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val stats = repository.stats()
            _state.update {
                it.copy(
                    bestScore = stats.bestScore,
                    cratesCaught = stats.totalCrates,
                    topStreak = stats.bestStreak,
                    totalRuns = stats.totalRuns
                )
            }
        }
    }
}
