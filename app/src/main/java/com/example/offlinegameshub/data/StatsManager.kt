package com.example.offlinegameshub.data

import android.content.Context

class StatsManager(context: Context) {
    private val prefs = context.getSharedPreferences("offline_games_stats", Context.MODE_PRIVATE)

    fun getHighScore2048(): Int {
        return prefs.getInt("high_score_2048", 0)
    }

    fun saveHighScore2048(score: Int) {
        val current = getHighScore2048()
        if (score > current) {
            prefs.edit().putInt("high_score_2048", score).apply()
        }
    }

    fun incrementGamesPlayed(game: String) {
        val current = prefs.getInt("${game}_played", 0)
        prefs.edit().putInt("${game}_played", current + 1).apply()
    }

    fun incrementGamesWon(game: String) {
        val current = prefs.getInt("${game}_won", 0)
        prefs.edit().putInt("${game}_won", current + 1).apply()
    }

    fun getStats(game: String): GameStats {
        val played = prefs.getInt("${game}_played", 0)
        val won = prefs.getInt("${game}_won", 0)
        return GameStats(played, won)
    }

    fun clearAllStats() {
        prefs.edit().clear().apply()
    }
}

data class GameStats(val played: Int, val won: Int) {
    val winRate: Int
        get() = if (played == 0) 0 else ((won.toFloat() / played.toFloat()) * 100).toInt()
}
