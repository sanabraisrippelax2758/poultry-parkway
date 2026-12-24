package com.pidtino0.hohxit.domain.usecase

import com.pidtino0.hohxit.domain.model.RunEnding
import com.pidtino0.hohxit.domain.model.RunRecord
import com.pidtino0.hohxit.domain.model.RunResult
import com.pidtino0.hohxit.domain.repository.RunRepository

class ScoreRunUseCase(private val repository: RunRepository) {

    operator fun invoke(
        runIndex: Int,
        seed: Long,
        vitals: RunVitals,
        distanceM: Int,
        ending: RunEnding,
        epochSeconds: Long
    ): RunResult {
        val totalScore = vitals.score + distanceM
        val record = RunRecord(
            index = runIndex,
            score = totalScore,
            crates = vitals.crates,
            streak = vitals.bestStreak,
            distanceM = distanceM,
            seed = seed,
            epochSeconds = epochSeconds
        )
        val newBest = repository.storeRun(record)
        return RunResult(
            score = totalScore,
            crates = vitals.crates,
            bestStreak = vitals.bestStreak,
            distanceM = distanceM,
            seed = seed,
            ending = ending,
            newBest = newBest
        )
    }
}
