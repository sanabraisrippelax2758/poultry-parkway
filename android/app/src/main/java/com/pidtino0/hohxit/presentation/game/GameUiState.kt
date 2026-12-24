package com.pidtino0.hohxit.presentation.game

import com.pidtino0.hohxit.core.config.GameConfig
import com.pidtino0.hohxit.domain.model.RouteOptions
import com.pidtino0.hohxit.domain.model.RunResult
import com.pidtino0.hohxit.domain.model.TrafficObject

enum class GamePhase { READY, RUNNING, PAUSED, FINISHED }

enum class GameBanner { NONE, WAVE, HEAD_BONUS, STREAK_LOST, PACE }

data class GameUiState(
    val phase: GamePhase = GamePhase.READY,
    val countdown: Int = (GameConfig.READY_AUTO_MS / 1000L).toInt(),
    val henLane: Int = GameConfig.START_LANE,
    val objects: List<TrafficObject> = emptyList(),
    val blockedLanes: Set<Int> = emptySet(),
    val telegraphLanes: Set<Int> = emptySet(),
    val score: Int = 0,
    val distanceM: Int = 0,
    val crates: Int = 0,
    val streak: Int = 0,
    val multiplier: Int = 1,
    val feathers: Int = GameConfig.FEATHERS,
    val spareFeather: Boolean = false,
    val shieldCharge: Int = 0,
    val shieldActive: Boolean = false,
    val stunned: Boolean = false,
    val banner: GameBanner = GameBanner.NONE,
    val bannerValue: Int = 0,
    val popValue: Int = 0,
    val popId: Int = 0,
    val shakeId: Int = 0,
    val hintVisible: Boolean = true,
    val options: RouteOptions = RouteOptions()
) {
    val shieldReady: Boolean
        get() = shieldCharge >= GameConfig.SHIELD_COST
}

sealed interface GameEvent {
    data class Finished(val result: RunResult) : GameEvent
}
