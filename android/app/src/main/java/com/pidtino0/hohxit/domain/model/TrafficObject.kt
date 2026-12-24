package com.pidtino0.hohxit.domain.model

enum class TrafficKind { SUPPLY, DECOY, BARRIER, EGG }

data class TrafficObject(
    val id: Long,
    val kind: TrafficKind,
    val lane: Int,
    val row: Int
)
