package com.pidtino0.hohxit.presentation.rules

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pidtino0.hohxit.domain.model.ControlScheme
import com.pidtino0.hohxit.domain.model.RouteOptions
import com.pidtino0.hohxit.domain.repository.RunRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameRulesViewModel(private val repository: RunRepository) : ViewModel() {

    private val _state = MutableStateFlow(GameRulesUiState())
    val state: StateFlow<GameRulesUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val stored = repository.options()
            _state.update { it.copy(options = stored) }
        }
    }

    fun selectControlScheme(scheme: ControlScheme) {
        commit { it.copy(controlScheme = scheme) }
    }

    fun toggleContrast() {
        commit { it.copy(highContrastDecoys = !it.highContrastDecoys) }
    }

    fun toggleHintBanner() {
        commit { it.copy(hintBanner = !it.hintBanner) }
    }

    private fun commit(change: (RouteOptions) -> RouteOptions) {
        viewModelScope.launch {
            val updated = change(_state.value.options)
            repository.storeOptions(updated)
            _state.update { it.copy(options = updated) }
        }
    }
}
