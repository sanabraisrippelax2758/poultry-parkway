package com.pidtino0.hohxit.data.local

import android.content.Context
import android.content.SharedPreferences

class ParkwayPrefs(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(STORE, Context.MODE_PRIVATE)

    fun readInt(key: String, fallback: Int): Int = prefs.getInt(key, fallback)

    fun writeInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    fun readBoolean(key: String, fallback: Boolean): Boolean = prefs.getBoolean(key, fallback)

    fun writeBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    fun readString(key: String, fallback: String): String =
        prefs.getString(key, fallback) ?: fallback

    fun writeString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    companion object {
        private const val STORE = "poultry_parkway_store"
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_BEST_STREAK = "best_streak"
        const val KEY_TOTAL_RUNS = "total_runs"
        const val KEY_TOTAL_CRATES = "total_crates"
        const val KEY_LONGEST = "longest_distance"
        const val KEY_LOG = "route_log"
        const val KEY_CONTROLS = "opt_controls"
        const val KEY_CONTRAST = "opt_contrast"
        const val KEY_HINT = "opt_hint"
    }
}
