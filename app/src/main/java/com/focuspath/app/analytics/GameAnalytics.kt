package com.focuspath.app.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

object GameAnalytics {

    private val GAME_IDS = mapOf(
        "Stroop Testi" to "stroop",
        "Hafıza Kartları" to "memory_cards",
        "Hızlı Tepki" to "reaction",
        "Küp Takibi" to "cube_count",
        "Okçu Terminali" to "archer",
        "Sayı Bulmacası" to "number_puzzle",
        "Görsel Yapboz" to "sliding_puzzle",
        "Desen Tekrarı" to "pattern_repeat",
        "Halka ve Çivi" to "ring_nail",
        "Küp Kulesi" to "cube_tower",
        "Labirent Serüveni" to "maze",
        "Farkı Bul" to "spot_difference",
        "Hafıza Matrisi" to "memory_matrix",
        "Bardak Bulmacası" to "find_ball",
        "IQ Testi" to "iq_test",
        "Sudoku" to "sudoku",
        "Kelime Avcısı" to "word_scramble",
        "Matematik Fırtınası" to "math_ball",
        "Ne Eksik?" to "what_is_missing",
        "Satranç" to "chess",
        "SOS Oyunu" to "sos",
        "Top Bulmacası" to "balls_puzzle",
        "Hızlı Toplama" to "quick_sum"
    )

    private const val LONG_SESSION_SECONDS = 600L

    private fun analytics(context: Context): FirebaseAnalytics? = try {
        FirebaseAnalytics.getInstance(context.applicationContext)
    } catch (_: Exception) {
        null
    }

    fun gameId(gameKey: String): String = GAME_IDS[gameKey] ?: gameKey

    fun menuOpen(context: Context) {
        analytics(context)?.logEvent("mini_games_menu_open", null)
    }

    fun gameStart(context: Context, gameKey: String) {
        analytics(context)?.logEvent("mini_game_start", Bundle().apply {
            putString("game_id", gameId(gameKey))
            putString("game_name", gameKey)
        })
        analytics(context)?.logEvent("game_started", Bundle().apply {
            putString("game_id", gameId(gameKey))
            putString("game_name", gameKey)
            putString("screen_name", "games")
        })
    }

    fun gameEnd(context: Context, gameKey: String, durationSec: Long) {
        analytics(context)?.logEvent("mini_game_end", Bundle().apply {
            putString("game_id", gameId(gameKey))
            putString("game_name", gameKey)
            putLong("duration_sec", durationSec)
            putDouble(FirebaseAnalytics.Param.VALUE, durationSec.toDouble())
        })
        analytics(context)?.logEvent("game_completed", Bundle().apply {
            putString("game_id", gameId(gameKey))
            putString("game_name", gameKey)
            putString("screen_name", "games")
            putLong("duration_sec", durationSec)
            putDouble(FirebaseAnalytics.Param.VALUE, durationSec.toDouble())
        })
    }

    fun gameResult(context: Context, gameKey: String, score: Int, outcome: String) {
        analytics(context)?.logEvent("mini_game_result", Bundle().apply {
            putString("game_id", gameId(gameKey))
            putString("game_name", gameKey)
            putLong("score", score.toLong())
            putString("outcome", outcome)
            putDouble(FirebaseAnalytics.Param.VALUE, score.toDouble())
        })
    }

    fun sessionEnd(context: Context, totalSec: Long, gamesPlayed: Int) {
        analytics(context)?.logEvent("mini_games_session_end", Bundle().apply {
            putLong("total_sec", totalSec)
            putLong("games_played", gamesPlayed.toLong())
            putString("is_long_session", if (totalSec >= LONG_SESSION_SECONDS) "yes" else "no")
            putDouble(FirebaseAnalytics.Param.VALUE, totalSec.toDouble())
        })
    }
}
