package com.pidtino0.hohxit.domain.model

data class RunRecord(
    val index: Int,
    val score: Int,
    val crates: Int,
    val streak: Int,
    val distanceM: Int,
    val seed: Long,
    val epochSeconds: Long
)

data class RunStats(
    val bestScore: Int = 0,
    val bestStreak: Int = 0,
    val totalRuns: Int = 0,
    val totalCrates: Int = 0,
    val longestDistanceM: Int = 0
)
