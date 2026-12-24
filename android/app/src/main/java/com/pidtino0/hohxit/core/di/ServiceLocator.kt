package com.pidtino0.hohxit.core.di

import android.content.Context
import com.pidtino0.hohxit.data.local.ParkwayPrefs
import com.pidtino0.hohxit.data.repository.RunRepositoryImpl
import com.pidtino0.hohxit.domain.repository.RunRepository

object ServiceLocator {

    private var runs: RunRepository? = null

    fun init(context: Context) {
        if (runs == null) {
            runs = RunRepositoryImpl(ParkwayPrefs(context.applicationContext))
        }
    }

    val runRepository: RunRepository
        get() = requireNotNull(runs)
}
