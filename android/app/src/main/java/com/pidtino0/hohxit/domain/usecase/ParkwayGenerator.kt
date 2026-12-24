package com.pidtino0.hohxit.domain.usecase

import com.pidtino0.hohxit.core.config.GameConfig
import com.pidtino0.hohxit.domain.model.HazardWave
import com.pidtino0.hohxit.domain.model.TrafficKind
import com.pidtino0.hohxit.domain.model.TrafficObject
import kotlin.math.abs
import kotlin.random.Random

class ParkwayGenerator(val seed: Long) {

    private val random = Random(seed)
    private var previousSingleOpen: Set<Int>? = null

    fun nextWave(henLane: Int, closedCount: Int): HazardWave {
        val count = closedCount.coerceIn(1, HazardWave.LANE_COUNT - 1)
        var attempts = 0
        while (attempts < GameConfig.MAX_WAVE_ATTEMPTS) {
            attempts++
            val candidate = HazardWave(pickLanes(count))
            if (isWaveSolvable(candidate, henLane)) {
                remember(candidate)
                return candidate
            }
        }
        val fallback = HazardWave.fallbackFor(henLane, count)
        remember(fallback)
        return fallback
    }

    fun isWaveSolvable(wave: HazardWave, henLane: Int): Boolean {
        val open = wave.openLanes
        if (open.isEmpty()) return false
        if (open.none { abs(it - henLane) <= 3 }) return false
        if (open.size == 1 && open == previousSingleOpen) return false
        return true
    }

    fun nextSpawn(
        id: Long,
        decoyShare: Double,
        occupiedLanes: Set<Int>,
        telegraphedLanes: Set<Int>
    ): TrafficObject? {
        if (random.nextDouble() >= GameConfig.CRATE_SPAWN_CHANCE_PER_STEP) return null
        val free = (1..HazardWave.LANE_COUNT).filterNot { occupiedLanes.contains(it) }
        if (free.isEmpty()) return null
        if (random.nextDouble() < GameConfig.GOLDEN_EGG_CHANCE) {
            val risky = free.filter { lane -> telegraphedLanes.any { abs(it - lane) == 1 } }
            if (risky.isNotEmpty()) {
                return TrafficObject(id, TrafficKind.EGG, risky[random.nextInt(risky.size)], 0)
            }
        }
        val kind = if (random.nextDouble() < decoyShare) TrafficKind.DECOY else TrafficKind.SUPPLY
        return TrafficObject(id, kind, free[random.nextInt(free.size)], 0)
    }

    private fun pickLanes(count: Int): Set<Int> {
        val pool = (1..HazardWave.LANE_COUNT).toMutableList()
        val picked = mutableSetOf<Int>()
        while (picked.size < count && pool.isNotEmpty()) {
            picked.add(pool.removeAt(random.nextInt(pool.size)))
        }
        return picked
    }

    private fun remember(wave: HazardWave) {
        val open = wave.openLanes
        previousSingleOpen = if (open.size == 1) open else null
    }

    companion object {
        fun seedFor(runIndex: Int, startEpochSeconds: Long): Long =
            (runIndex.toLong() * 7919L) xor (startEpochSeconds * 104729L)
    }
}
