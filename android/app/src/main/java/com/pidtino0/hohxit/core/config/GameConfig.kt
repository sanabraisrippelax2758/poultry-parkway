package com.pidtino0.hohxit.core.config

object GameConfig {
    const val LOADER_DURATION_MS = 8000L

    const val LANES = 4
    const val ROWS = 9
    const val CATCH_ROW = 8
    const val START_LANE = 2

    const val READY_AUTO_MS = 20000L
    const val READY_TICK_MS = 1000L
    const val IDLE_BACKSTOP_MS = 90000L
    const val RUN_CEILING_MS = 300000L
    const val SCORE_PUBLISH_MS = 1000L

    val STEP_MS_PHASES = longArrayOf(520L, 440L, 350L, 230L)
    val PHASE_THRESHOLDS_MS = longArrayOf(0L, 20000L, 45000L, 80000L)

    const val WAVE_FIRST_DELAY_MS = 7000L
    val WAVE_CADENCE_MS = longArrayOf(6000L, 5000L, 4000L, 3200L)
    val CLOSED_LANES = intArrayOf(2, 3, 3, 3)
    val DECOY_SHARE = doubleArrayOf(0.0, 0.20, 0.32, 0.40)
    const val TELEGRAPH_STEPS = 3
    const val MAX_WAVE_ATTEMPTS = 20

    const val GOLDEN_EGG_CHANCE = 0.06
    const val CRATE_SPAWN_CHANCE_PER_STEP = 0.55

    const val FEATHERS = 3
    const val STUN_MS = 900L
    const val SHIELD_MS = 2200L
    const val SHIELD_COST = 50
    const val SHIELD_MAX = 100
    const val CHARGE_PER_CRATE = 9
    const val CHARGE_PER_EGG = 25
    const val CHARGE_LOST_ON_DECOY = 20

    const val CRATE_POINTS = 10
    const val EGG_POINTS = 60
    const val BARRIER_SHATTER_POINTS = 15
    const val DECOY_PENALTY = 25

    val MULTIPLIER_STEPS = intArrayOf(0, 4, 8, 14, 22)

    const val HEAD_START_BASE = 150
    const val HEAD_START_DECAY_PER_SEC = 6

    const val BANNER_STEPS = 2
    const val RECENT_RUNS = 10
}
