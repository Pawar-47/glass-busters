package com.glassblast.app.data

import android.content.Context
import com.glassblast.app.model.GameSettings
import com.glassblast.app.model.GameStats
import com.glassblast.app.model.ThemeMode
import org.json.JSONObject

/** Persists settings and career stats locally; no network, no accounts, no keys. */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("glass-blast", Context.MODE_PRIVATE)

    fun loadSettings(): GameSettings {
        val raw = prefs.getString(KEY_SETTINGS, null) ?: return GameSettings()
        return try {
            val json = JSONObject(raw)
            GameSettings(
                theme = if (json.optString("theme", "dark") == "light") ThemeMode.LIGHT else ThemeMode.DARK,
                soundEnabled = json.optBoolean("soundEnabled", true),
                voiceEnabled = json.optBoolean("voiceEnabled", true),
                hapticsEnabled = json.optBoolean("hapticsEnabled", true),
                shakeEnabled = json.optBoolean("shakeEnabled", true),
            )
        } catch (_: Throwable) {
            GameSettings()
        }
    }

    fun saveSettings(settings: GameSettings) {
        try {
            val json = JSONObject()
                .put("theme", if (settings.theme == ThemeMode.LIGHT) "light" else "dark")
                .put("soundEnabled", settings.soundEnabled)
                .put("voiceEnabled", settings.voiceEnabled)
                .put("hapticsEnabled", settings.hapticsEnabled)
                .put("shakeEnabled", settings.shakeEnabled)
            prefs.edit().putString(KEY_SETTINGS, json.toString()).apply()
        } catch (_: Throwable) {
            // Storage unavailable; keep in-memory state only
        }
    }

    fun loadStats(): GameStats {
        val raw = prefs.getString(KEY_STATS, null) ?: return GameStats()
        return try {
            val json = JSONObject(raw)
            GameStats(
                bestScoreQuest = json.optInt("bestScoreQuest", 0),
                bestScoreBlitz = json.optInt("bestScoreBlitz", 0),
                bestScoreAlchemy = json.optInt("bestScoreAlchemy", 0),
                bestScoreVault = json.optInt("bestScoreVault", 0),
                bestScoreClassic = json.optInt("bestScoreClassic", 0),
                highestQuestLevel = json.optInt("highestQuestLevel", 1),
                highestAlchemyStage = json.optInt("highestAlchemyStage", 1),
                highestVaultStage = json.optInt("highestVaultStage", 1),
                totalLinesCleared = json.optInt("totalLinesCleared", 0),
                totalBottlesCollected = json.optInt("totalBottlesCollected", 0),
            )
        } catch (_: Throwable) {
            GameStats()
        }
    }

    fun saveStats(stats: GameStats) {
        try {
            val json = JSONObject()
                .put("bestScoreQuest", stats.bestScoreQuest)
                .put("bestScoreBlitz", stats.bestScoreBlitz)
                .put("bestScoreAlchemy", stats.bestScoreAlchemy)
                .put("bestScoreVault", stats.bestScoreVault)
                .put("bestScoreClassic", stats.bestScoreClassic)
                .put("highestQuestLevel", stats.highestQuestLevel)
                .put("highestAlchemyStage", stats.highestAlchemyStage)
                .put("highestVaultStage", stats.highestVaultStage)
                .put("totalLinesCleared", stats.totalLinesCleared)
                .put("totalBottlesCollected", stats.totalBottlesCollected)
            prefs.edit().putString(KEY_STATS, json.toString()).apply()
        } catch (_: Throwable) {
            // Storage unavailable; keep in-memory state only
        }
    }

    private companion object {
        const val KEY_SETTINGS = "glass-blast-settings-v2"
        const val KEY_STATS = "glass-blast-stats-v2"
    }
}
