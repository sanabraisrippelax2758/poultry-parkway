package com.pidtino0.hohxit.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pidtino0.hohxit.core.config.GameConfig
import com.pidtino0.hohxit.domain.model.HazardWave
import com.pidtino0.hohxit.domain.model.RunEnding
import com.pidtino0.hohxit.domain.model.TrafficKind
import com.pidtino0.hohxit.domain.model.TrafficObject
import com.pidtino0.hohxit.domain.model.clampLane
import com.pidtino0.hohxit.domain.repository.RunRepository
import com.pidtino0.hohxit.domain.usecase.ParkwayGenerator
import com.pidtino0.hohxit.domain.usecase.ResolveCatchUseCase
import com.pidtino0.hohxit.domain.usecase.ResolveEffect
import com.pidtino0.hohxit.domain.usecase.RunVitals
import com.pidtino0.hohxit.domain.usecase.ScoreRunUseCase
import com.pidtino0.hohxit.domain.usecase.multiplierFor
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GameViewModel(
    private val repository: RunRepository,
    private val resolveCatch: ResolveCatchUseCase,
    private val scoreRun: ScoreRunUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val _events = Channel<GameEvent>(Channel.BUFFERED)
    val events: Flow<GameEvent> = _events.receiveAsFlow()

    private var vitals = RunVitals()
    private var traffic = listOf<TrafficObject>()
    private var generator = ParkwayGenerator(0L)

    private var nextId = 1L
    private var elapsedMs = 0L
    private var stepMs = GameConfig.STEP_MS_PHASES[0]
    private var paceIndex = 0
    private var distance = 0
    private var nextWaveAtMs = GameConfig.WAVE_FIRST_DELAY_MS
    private var telegraphCountdown = 0
    private var pendingWave: HazardWave? = null
    private var shieldMsLeft = 0L
    private var stunMsLeft = 0L
    private var bannerSteps = 0
    private var scorePublishedAt = -GameConfig.SCORE_PUBLISH_MS
    private var effectCounter = 0

    private var runIndex = 1
    private var seed = 0L
    private var startedAt = 0L
    private var pausedAt = 0L
    private var countdownLeftMs = GameConfig.READY_AUTO_MS
    private var backstopDeadline = 0L
    private var ceilingDeadline = 0L
    private var inputCount = 0
    private var phaseBeforePause = GamePhase.READY
    private var hintForced = false
    private var finished = false

    private var loop: Job? = null
    private var countdown: Job? = null
    private var backstop: Job? = null

    init {
        prepare()
    }

    private fun prepare() {
        val options = repository.options()
        runIndex = repository.nextRunIndex()
        val epochSeconds = System.currentTimeMillis() / 1000L
        seed = ParkwayGenerator.seedFor(runIndex, epochSeconds)
        generator = ParkwayGenerator(seed)
        startedAt = System.currentTimeMillis()
        backstopDeadline = startedAt + GameConfig.IDLE_BACKSTOP_MS
        ceilingDeadline = startedAt + GameConfig.RUN_CEILING_MS
        inputCount = 0
        hintForced = false
        val preview = generator.nextWave(GameConfig.START_LANE, GameConfig.CLOSED_LANES[0])
        pendingWave = preview
        _state.value = GameUiState(
            phase = GamePhase.READY,
            countdown = (GameConfig.READY_AUTO_MS / 1000L).toInt(),
            telegraphLanes = preview.closedLanes,
            hintVisible = options.hintBanner,
            options = options
        )
        startCountdown()
        armBackstop()
    }

    private fun startCountdown() {
        countdown?.cancel()
        countdown = viewModelScope.launch {
            while (isActive && countdownLeftMs > 0L) {
                delay(GameConfig.READY_TICK_MS)
                countdownLeftMs -= GameConfig.READY_TICK_MS
                _state.update {
                    it.copy(countdown = (countdownLeftMs / 1000L).toInt().coerceAtLeast(0))
                }
            }
            if (_state.value.phase == GamePhase.READY) dispatch()
        }
    }

    private fun armBackstop() {
        backstop?.cancel()
        backstop = viewModelScope.launch {
            val idleWait = backstopDeadline - System.currentTimeMillis()
            if (idleWait > 0L) delay(idleWait)
            if (finished) return@launch
            if (inputCount == 0) {
                finishRun(RunEnding.ROAD_CLOSED)
                return@launch
            }
            val ceilingWait = ceilingDeadline - System.currentTimeMillis()
            if (ceilingWait > 0L) delay(ceilingWait)
            if (!finished) finishRun(RunEnding.ROAD_CLOSED)
        }
    }

    private fun startLoop() {
        loop?.cancel()
        loop = viewModelScope.launch {
            while (isActive) {
                delay(stepMs)
                step()
            }
        }
    }

    fun dispatch() {
        if (_state.value.phase != GamePhase.READY) return
        countdown?.cancel()
        val waited = ((System.currentTimeMillis() - startedAt) / 1000L).toInt()
        val bonus = (GameConfig.HEAD_START_BASE - GameConfig.HEAD_START_DECAY_PER_SEC * waited)
            .coerceAtLeast(0)
        vitals = vitals.copy(score = vitals.score + bonus)
        bannerSteps = GameConfig.BANNER_STEPS + 1
        _state.update {
            it.copy(
                phase = GamePhase.RUNNING,
                banner = if (bonus > 0) GameBanner.HEAD_BONUS else GameBanner.NONE,
                bannerValue = bonus,
                score = vitals.score
            )
        }
        startLoop()
    }

    fun shiftLane(delta: Int) {
        inputCount += 1
        if (_state.value.phase == GamePhase.READY) {
            dispatch()
            return
        }
        if (_state.value.phase != GamePhase.RUNNING || stunMsLeft > 0L) return
        _state.update { it.copy(henLane = clampLane(it.henLane + delta)) }
    }

    fun fireShield() {
        inputCount += 1
        if (_state.value.phase == GamePhase.READY) {
            dispatch()
            return
        }
        if (_state.value.phase != GamePhase.RUNNING) return
        if (vitals.charge < GameConfig.SHIELD_COST) return
        vitals = vitals.copy(charge = vitals.charge - GameConfig.SHIELD_COST)
        shieldMsLeft = GameConfig.SHIELD_MS
        _state.update {
            it.copy(shieldCharge = vitals.charge, shieldActive = true)
        }
    }

    fun pause() {
        if (finished) return
        val phase = _state.value.phase
        if (phase == GamePhase.PAUSED) return
        phaseBeforePause = phase
        pausedAt = System.currentTimeMillis()
        loop?.cancel()
        countdown?.cancel()
        backstop?.cancel()
        _state.update { it.copy(phase = GamePhase.PAUSED) }
    }

    fun resume() {
        if (finished || _state.value.phase != GamePhase.PAUSED) return
        val away = System.currentTimeMillis() - pausedAt
        backstopDeadline += away
        ceilingDeadline += away
        startedAt += away
        _state.update { it.copy(phase = phaseBeforePause) }
        armBackstop()
        if (phaseBeforePause == GamePhase.READY) startCountdown() else startLoop()
    }

    fun toggleHint() {
        hintForced = !hintForced
        _state.update { it.copy(hintVisible = hintForced || it.options.hintBanner) }
    }

    fun abandon() {
        if (finished) return
        finished = true
        loop?.cancel()
        countdown?.cancel()
        backstop?.cancel()
    }

    private fun step() {
        if (finished) return
        elapsedMs += stepMs
        distance += 1
        if (shieldMsLeft > 0L) shieldMsLeft = (shieldMsLeft - stepMs).coerceAtLeast(0L)
        if (stunMsLeft > 0L) stunMsLeft = (stunMsLeft - stepMs).coerceAtLeast(0L)

        var banner = _state.value.banner
        var bannerValue = _state.value.bannerValue
        var pop = _state.value.popValue
        var popId = _state.value.popId
        var shakeId = _state.value.shakeId
        var ending: RunEnding? = null

        val pace = paceFor(elapsedMs)
        if (pace != paceIndex) {
            paceIndex = pace
            stepMs = GameConfig.STEP_MS_PHASES[pace]
            banner = GameBanner.PACE
            bannerValue = 0
            bannerSteps = GameConfig.BANNER_STEPS + 1
        }

        val henLane = _state.value.henLane
        val moved = ArrayList<TrafficObject>(traffic.size + 4)
        for (item in traffic) {
            val next = item.copy(row = item.row + 1)
            if (next.row < GameConfig.CATCH_ROW) {
                moved.add(next)
                continue
            }
            if (next.row > GameConfig.CATCH_ROW) {
                if (next.kind == TrafficKind.SUPPLY) vitals = resolveCatch.missedSupply(vitals)
                continue
            }
            if (next.lane != henLane) {
                moved.add(next)
                continue
            }
            val outcome = resolveCatch(next.kind, vitals, shieldMsLeft > 0L, stunMsLeft > 0L)
            vitals = outcome.vitals
            effectCounter += 1
            when (outcome.effect) {
                ResolveEffect.CAUGHT, ResolveEffect.EGG, ResolveEffect.SHATTER -> {
                    pop = outcome.gained
                    popId = effectCounter
                }
                ResolveEffect.DECOY -> {
                    banner = GameBanner.STREAK_LOST
                    bannerValue = 0
                    bannerSteps = GameConfig.BANNER_STEPS
                    pop = outcome.gained
                    popId = effectCounter
                }
                ResolveEffect.HIT -> {
                    shakeId = effectCounter
                    if (outcome.stun) stunMsLeft = GameConfig.STUN_MS
                }
                ResolveEffect.NONE -> Unit
            }
            if (outcome.ending != null) ending = outcome.ending
        }

        if (telegraphCountdown > 0) {
            telegraphCountdown -= 1
            if (telegraphCountdown == 0) {
                val wave = pendingWave
                if (wave != null) {
                    for (lane in wave.closedLanes) {
                        moved.add(TrafficObject(nextId, TrafficKind.BARRIER, lane, 0))
                        nextId += 1
                    }
                }
                pendingWave = null
                nextWaveAtMs = elapsedMs + GameConfig.WAVE_CADENCE_MS[paceIndex]
            }
        } else if (elapsedMs >= nextWaveAtMs) {
            val wave = pendingWave
                ?: generator.nextWave(henLane, GameConfig.CLOSED_LANES[paceIndex])
            pendingWave = wave
            telegraphCountdown = GameConfig.TELEGRAPH_STEPS
            banner = GameBanner.WAVE
            bannerValue = 0
            bannerSteps = GameConfig.BANNER_STEPS + 1
        }

        if (telegraphCountdown == 0) {
            val occupied = moved.filter { it.row <= 1 }.map { it.lane }.toSet()
            val spawn = generator.nextSpawn(
                id = nextId,
                decoyShare = GameConfig.DECOY_SHARE[paceIndex],
                occupiedLanes = occupied,
                telegraphedLanes = pendingWave?.closedLanes ?: emptySet()
            )
            if (spawn != null) {
                moved.add(spawn)
                nextId += 1
            }
        }

        if (bannerSteps > 0) {
            bannerSteps -= 1
            if (bannerSteps == 0) {
                banner = GameBanner.NONE
                bannerValue = 0
            }
        }

        traffic = moved
        val blocked = moved.filter { it.kind == TrafficKind.BARRIER }.map { it.lane }.toSet()
        val publishScore = ending != null ||
            elapsedMs - scorePublishedAt >= GameConfig.SCORE_PUBLISH_MS
        if (publishScore) scorePublishedAt = elapsedMs

        _state.update {
            it.copy(
                objects = moved.toList(),
                blockedLanes = blocked,
                telegraphLanes = if (telegraphCountdown > 0) {
                    pendingWave?.closedLanes ?: emptySet()
                } else {
                    emptySet()
                },
                score = if (publishScore) vitals.score + distance else it.score,
                distanceM = distance,
                crates = vitals.crates,
                streak = vitals.streak,
                multiplier = multiplierFor(vitals.streak),
                feathers = vitals.feathers,
                spareFeather = vitals.spareFeather,
                shieldCharge = vitals.charge,
                shieldActive = shieldMsLeft > 0L,
                stunned = stunMsLeft > 0L,
                banner = banner,
                bannerValue = bannerValue,
                popValue = pop,
                popId = popId,
                shakeId = shakeId,
                hintVisible = hintForced ||
                    (it.options.hintBanner && elapsedMs < HINT_WINDOW_MS)
            )
        }

        val outcome = ending
        if (outcome != null) finishRun(outcome)
    }

    private fun paceFor(elapsed: Long): Int {
        var index = 0
        GameConfig.PHASE_THRESHOLDS_MS.forEachIndexed { position, threshold ->
            if (elapsed >= threshold) index = position
        }
        return index
    }

    private fun finishRun(ending: RunEnding) {
        if (finished) return
        finished = true
        loop?.cancel()
        countdown?.cancel()
        backstop?.cancel()
        val result = scoreRun(
            runIndex = runIndex,
            seed = seed,
            vitals = vitals,
            distanceM = distance,
            ending = ending,
            epochSeconds = System.currentTimeMillis() / 1000L
        )
        _state.update { it.copy(phase = GamePhase.FINISHED, score = result.score) }
        viewModelScope.launch { _events.send(GameEvent.Finished(result)) }
    }

    private companion object {
        const val HINT_WINDOW_MS = 6000L
    }
}
