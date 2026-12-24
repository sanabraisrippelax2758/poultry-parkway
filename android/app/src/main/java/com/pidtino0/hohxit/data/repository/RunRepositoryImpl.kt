package com.pidtino0.hohxit.data.repository

import com.pidtino0.hohxit.core.config.GameConfig
import com.pidtino0.hohxit.data.local.ParkwayPrefs
import com.pidtino0.hohxit.domain.model.ControlScheme
import com.pidtino0.hohxit.domain.model.RouteOptions
import com.pidtino0.hohxit.domain.model.RunRecord
import com.pidtino0.hohxit.domain.model.RunStats
import com.pidtino0.hohxit.domain.repository.RunRepository

class RunRepositoryImpl(private val prefs: ParkwayPrefs) : RunRepository {

    override fun stats(): RunStats = RunStats(
        bestScore = prefs.readInt(ParkwayPrefs.KEY_BEST_SCORE, 0),
        bestStreak = prefs.readInt(ParkwayPrefs.KEY_BEST_STREAK, 0),
        totalRuns = prefs.readInt(ParkwayPrefs.KEY_TOTAL_RUNS, 0),
        totalCrates = prefs.readInt(ParkwayPrefs.KEY_TOTAL_CRATES, 0),
        longestDistanceM = prefs.readInt(ParkwayPrefs.KEY_LONGEST, 0)
    )

    override fun recentRuns(): List<RunRecord> {
        val raw = prefs.readString(ParkwayPrefs.KEY_LOG, "")
        if (raw.isBlank()) return emptyList()
        return raw.split(ROW_SEPARATOR).mapNotNull { decode(it) }
    }

    override fun nextRunIndex(): Int = prefs.readInt(ParkwayPrefs.KEY_TOTAL_RUNS, 0) + 1

    override fun storeRun(record: RunRecord): Boolean {
        val current = stats()
        val newBest = record.score > current.bestScore
        if (newBest) prefs.writeInt(ParkwayPrefs.KEY_BEST_SCORE, record.score)
        if (record.streak > current.bestStreak) {
            prefs.writeInt(ParkwayPrefs.KEY_BEST_STREAK, record.streak)
        }
        if (record.distanceM > current.longestDistanceM) {
            prefs.writeInt(ParkwayPrefs.KEY_LONGEST, record.distanceM)
        }
        prefs.writeInt(ParkwayPrefs.KEY_TOTAL_RUNS, current.totalRuns + 1)
        prefs.writeInt(ParkwayPrefs.KEY_TOTAL_CRATES, current.totalCrates + record.crates)
        val rows = (listOf(record) + recentRuns()).take(GameConfig.RECENT_RUNS)
        prefs.writeString(
            ParkwayPrefs.KEY_LOG,
            rows.joinToString(ROW_SEPARATOR) { encode(it) }
        )
        return newBest
    }

    override fun options(): RouteOptions {
        val scheme = prefs.readString(ParkwayPrefs.KEY_CONTROLS, ControlScheme.BUTTONS.name)
        return RouteOptions(
            controlScheme = runCatching { ControlScheme.valueOf(scheme) }
                .getOrDefault(ControlScheme.BUTTONS),
            highContrastDecoys = prefs.readBoolean(ParkwayPrefs.KEY_CONTRAST, false),
            hintBanner = prefs.readBoolean(ParkwayPrefs.KEY_HINT, true)
        )
    }

    override fun storeOptions(options: RouteOptions) {
        prefs.writeString(ParkwayPrefs.KEY_CONTROLS, options.controlScheme.name)
        prefs.writeBoolean(ParkwayPrefs.KEY_CONTRAST, options.highContrastDecoys)
        prefs.writeBoolean(ParkwayPrefs.KEY_HINT, options.hintBanner)
    }

    private fun encode(record: RunRecord): String = listOf(
        record.index,
        record.score,
        record.crates,
        record.streak,
        record.distanceM,
        record.seed,
        record.epochSeconds
    ).joinToString(FIELD_SEPARATOR)

    private fun decode(row: String): RunRecord? {
        val parts = row.split(FIELD_SEPARATOR)
        if (parts.size < 7) return null
        return RunRecord(
            index = parts[0].toIntOrNull() ?: return null,
            score = parts[1].toIntOrNull() ?: return null,
            crates = parts[2].toIntOrNull() ?: return null,
            streak = parts[3].toIntOrNull() ?: return null,
            distanceM = parts[4].toIntOrNull() ?: return null,
            seed = parts[5].toLongOrNull() ?: 0L,
            epochSeconds = parts[6].toLongOrNull() ?: 0L
        )
    }

    private companion object {
        const val ROW_SEPARATOR = ";"
        const val FIELD_SEPARATOR = ","
    }
}
