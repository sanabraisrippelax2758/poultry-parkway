package com.pidtino0.hohxit.domain.usecase

import com.pidtino0.hohxit.core.config.GameConfig
import com.pidtino0.hohxit.domain.model.RunEnding
import com.pidtino0.hohxit.domain.model.TrafficKind

data class RunVitals(
    val score: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val crates: Int = 0,
    val charge: Int = 0,
    val feathers: Int = GameConfig.FEATHERS,
    val spareFeather: Boolean = false
)

enum class ResolveEffect { NONE, CAUGHT, DECOY, EGG, SHATTER, HIT }

data class ResolveOutcome(
    val vitals: RunVitals,
    val effect: ResolveEffect,
    val gained: Int = 0,
    val stun: Boolean = false,
    val ending: RunEnding? = null
)

fun multiplierFor(streak: Int): Int {
    var multiplier = 1
    GameConfig.MULTIPLIER_STEPS.forEachIndexed { index, threshold ->
        if (streak >= threshold) multiplier = index + 1
    }
    return multiplier
}

class ResolveCatchUseCase {

    operator fun invoke(
        kind: TrafficKind,
        vitals: RunVitals,
        shieldActive: Boolean,
        stunned: Boolean
    ): ResolveOutcome = when (kind) {
        TrafficKind.SUPPLY -> supply(vitals)
        TrafficKind.DECOY -> decoy(vitals)
        TrafficKind.EGG -> egg(vitals)
        TrafficKind.BARRIER -> barrier(vitals, shieldActive, stunned)
    }

    fun missedSupply(vitals: RunVitals): RunVitals = vitals.copy(streak = 0)

    private fun supply(vitals: RunVitals): ResolveOutcome {
        val streak = vitals.streak + 1
        val gained = GameConfig.CRATE_POINTS * multiplierFor(vitals.streak)
        return ResolveOutcome(
            vitals = vitals.copy(
                score = vitals.score + gained,
                streak = streak,
                bestStreak = maxOf(vitals.bestStreak, streak),
                crates = vitals.crates + 1,
                charge = (vitals.charge + GameConfig.CHARGE_PER_CRATE)
                    .coerceAtMost(GameConfig.SHIELD_MAX)
            ),
            effect = ResolveEffect.CAUGHT,
            gained = gained
        )
    }

    private fun decoy(vitals: RunVitals): ResolveOutcome = ResolveOutcome(
        vitals = vitals.copy(
            score = (vitals.score - GameConfig.DECOY_PENALTY).coerceAtLeast(0),
            streak = 0,
            charge = (vitals.charge - GameConfig.CHARGE_LOST_ON_DECOY).coerceAtLeast(0)
        ),
        effect = ResolveEffect.DECOY,
        gained = -GameConfig.DECOY_PENALTY
    )

    private fun egg(vitals: RunVitals): ResolveOutcome = ResolveOutcome(
        vitals = vitals.copy(
            score = vitals.score + GameConfig.EGG_POINTS,
            charge = (vitals.charge + GameConfig.CHARGE_PER_EGG)
                .coerceAtMost(GameConfig.SHIELD_MAX),
            spareFeather = true
        ),
        effect = ResolveEffect.EGG,
        gained = GameConfig.EGG_POINTS
    )

    private fun barrier(
        vitals: RunVitals,
        shieldActive: Boolean,
        stunned: Boolean
    ): ResolveOutcome {
        if (shieldActive) {
            return ResolveOutcome(
                vitals = vitals.copy(score = vitals.score + GameConfig.BARRIER_SHATTER_POINTS),
                effect = ResolveEffect.SHATTER,
                gained = GameConfig.BARRIER_SHATTER_POINTS
            )
        }
        if (stunned) {
            return ResolveOutcome(
                vitals = vitals.copy(feathers = 0, spareFeather = false),
                effect = ResolveEffect.HIT,
                ending = RunEnding.ROAD_CLOSED
            )
        }
        if (vitals.spareFeather) {
            return ResolveOutcome(
                vitals = vitals.copy(spareFeather = false, streak = 0),
                effect = ResolveEffect.HIT,
                stun = true
            )
        }
        val feathers = vitals.feathers - 1
        return ResolveOutcome(
            vitals = vitals.copy(feathers = feathers, streak = 0),
            effect = ResolveEffect.HIT,
            stun = feathers > 0,
            ending = if (feathers <= 0) RunEnding.OUT_OF_FEATHERS else null
        )
    }
}
