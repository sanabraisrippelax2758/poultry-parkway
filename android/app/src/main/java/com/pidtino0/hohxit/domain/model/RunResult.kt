package com.pidtino0.hohxit.domain.model

enum class RunEnding { ROAD_CLOSED, OUT_OF_FEATHERS }

data class RunResult(
    val score: Int,
    val crates: Int,
    val bestStreak: Int,
    val distanceM: Int,
    val seed: Long,
    val ending: RunEnding,
    val newBest: Boolean
)
