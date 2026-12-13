package com.focuspath.app.util

import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Uygulama içi bağlantıları (deep link) tek bir yerde çözer.
 *
 * Desteklenen biçimler:
 *   focuspath://home | tasks | games | timer | office | water | settings
 *   focuspath://game/<oyun adı>      (örn. focuspath://game/top)
 *   focuspath://friend/<kod>         (arkadaş daveti)
 *   https://yigitefebay88.github.io/focuspathyedek/... (aynı yollar)
 */
object DeepLinkRouter {

    sealed interface Route {
        data class Tab(val index: Int) : Route
        data class Game(val name: String) : Route
        data class FriendInvite(val code: String) : Route
    }

    private val _pending = MutableStateFlow<Route?>(null)
    val pending: StateFlow<Route?> = _pending.asStateFlow()

    /** Sekme sırası: 0 ana sayfa, 1 görevler, 2 oyunlar, 3 takvim, 4 ofis, 5 su, 6 ayarlar. */
    private val tabAliases = mapOf(
        "home" to 0, "ana" to 0, "anasyfa" to 0, "anasayfa" to 0,
        "tasks" to 1, "gorev" to 1, "gorevler" to 1, "görev" to 1, "görevler" to 1,
        "games" to 2, "oyun" to 2, "oyunlar" to 2,
        "timer" to 3, "calendar" to 3, "takvim" to 3, "odak" to 3,
        "office" to 4, "ofis" to 4,
        "water" to 5, "su" to 5,
        "settings" to 6, "ayarlar" to 6
    )

    private val gameAliases = mapOf(
        "top" to "Top Bulmacası", "balls" to "Top Bulmacası", "ball" to "Top Bulmacası",
        "sos" to "SOS Oyunu",
        "stroop" to "Stroop Testi",
        "labirent" to "Labirent Serüveni", "maze" to "Labirent Serüveni",
        "yapboz" to "Görsel Yapboz", "puzzle" to "Görsel Yapboz",
        "kup" to "Küp Takibi", "cube" to "Küp Takibi",
        "okcu" to "Okçu Terminali", "archer" to "Okçu Terminali",
        "sudoku" to "Sudoku",
        "kelime" to "Kelime Avcısı", "word" to "Kelime Avcısı",
        "matematik" to "Matematik Fırtınası", "math" to "Matematik Fırtınası",
        "fark" to "Farkı Bul", "difference" to "Farkı Bul",
        "hafiza" to "Hafıza Matrisi", "memory" to "Hafıza Matrisi",
        "hizli" to "Hızlı Toplama", "quicksum" to "Hızlı Toplama"
    )

    /** MainActivity'den çağrılır; gelen niyet bir bağlantı taşıyorsa rotayı kuyruğa alır. */
    fun handle(intent: Intent?) {
        val data = intent?.data ?: return
        val route = parse(data) ?: return
        _pending.value = route
    }

    /** Rota tüketildikten sonra çağrılır; aynı bağlantı tekrar açılmasın. */
    fun consume() {
        _pending.value = null
    }

    fun parse(uri: Uri): Route? {
        val segments = (uri.host?.let { listOf(it) } ?: emptyList()) +
            uri.pathSegments.filter { it.isNotBlank() }
        if (segments.isEmpty()) return null

        val head = segments.first().lowercase()
        val rest = segments.drop(1)

        if (head == "game" && rest.isNotEmpty()) {
            val key = rest.first().lowercase()
            return Route.Game(gameAliases[key] ?: rest.first())
        }
        if ((head == "friend" || head == "davet" || head == "invite") && rest.isNotEmpty()) {
            return Route.FriendInvite(rest.first())
        }
        tabAliases[head]?.let { return Route.Tab(it) }
        return null
    }
}
