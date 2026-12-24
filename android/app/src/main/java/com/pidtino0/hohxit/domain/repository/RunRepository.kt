package com.pidtino0.hohxit.domain.repository

import com.pidtino0.hohxit.domain.model.RouteOptions
import com.pidtino0.hohxit.domain.model.RunRecord
import com.pidtino0.hohxit.domain.model.RunStats

interface RunRepository {
    fun stats(): RunStats
    fun recentRuns(): List<RunRecord>
    fun nextRunIndex(): Int
    fun storeRun(record: RunRecord): Boolean
    fun options(): RouteOptions
    fun storeOptions(options: RouteOptions)
}
