package com.pidtino0.hohxit.domain.model

data class HazardWave(val closedLanes: Set<Int>) {
    val openLanes: Set<Int>
        get() = (1..LANE_COUNT).toSet() - closedLanes

    companion object {
        const val LANE_COUNT = 4

        fun fallbackFor(henLane: Int, closedCount: Int): HazardWave {
            val closed = (1..LANE_COUNT).filter { it != henLane }.take(closedCount).toSet()
            return HazardWave(closed)
        }
    }
}

fun clampLane(lane: Int): Int = lane.coerceIn(1, HazardWave.LANE_COUNT)
