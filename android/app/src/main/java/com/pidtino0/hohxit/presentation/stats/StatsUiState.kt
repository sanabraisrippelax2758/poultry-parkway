package com.pidtino0.hohxit.presentation.stats

import com.pidtino0.hohxit.domain.model.RunRecord
import com.pidtino0.hohxit.domain.model.RunStats

data class StatsUiState(
    val stats: RunStats = RunStats(),
    val runs: List<RunRecord> = emptyList()
)
