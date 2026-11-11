package com.focuspath.app.ui.viewmodel

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Sanal kütüphane odaları için yerel (simüle) çalışma arkadaşı botları.
 *
 * - Belli aralıklarla odaya girip çıkarlar (churn).
 * - Pomodoro veya sonsuz odak seansları yaparlar, mola verirler, kitap okurlar.
 * - Tamamen yereldir: Firestore'a hiçbir şey yazılmaz, diğer kullanıcılara görünmez.
 */
data class LibraryBot(
    val id: String,
    val name: String,
    val avatarUrl: String,
    var roomId: String,
    var joinedAt: Long,
    var isFocusing: Boolean,
    var isPomodoro: Boolean,
    var focusEndsAt: Long,
    var focusStartedAt: Long,
    var readingTitle: String?,
    var leaveAt: Long,
    var nextEventAt: Long
) {
    fun toMember(now: Long): LibraryRoomMember = LibraryRoomMember(
        email = id,
        name = name,
        photoUrl = avatarUrl,
        joinedAt = joinedAt,
        lastUpdate = now,
        isFocusing = isFocusing,
        isPomodoro = isPomodoro,
        focusEndsAt = focusEndsAt,
        focusStartedAt = focusStartedAt,
        readingTitle = readingTitle,
        isMe = false,
        roomId = roomId
    )
}

class LibraryBotManager {

    private companion object {
        const val TICK_MS = 4_000L
        const val MAX_TOTAL_BOTS = 140
        const val TARGET_TOTAL_BOTS = 95
        const val MIN_ROOM_TARGET = 4
        const val MAX_ROOM_TARGET = 10

        val TR_FIRST = listOf(
            "Ahmet", "Mehmet", "Mustafa", "Emre", "Burak", "Mert", "Kerem", "Arda", "Yusuf", "Eren",
            "Can", "Deniz", "Emir", "Baran", "Çınar", "Umut", "Onur", "Berk", "Murat", "Hakan",
            "Selim", "Tolga", "Kaan", "Efe", "Ömer", "İbrahim", "Serkan", "Volkan", "Cihan", "Sinan",
            "Zeynep", "Elif", "Defne", "Azra", "Selin", "Ceren", "Melis", "İrem", "Esra", "Şeyma",
            "Buse", "Duygu", "Ecrin", "Nisa", "Asya", "Merve", "Ayşe", "Gamze", "Pınar", "Nazlı",
            "Berrak", "Hande", "Sude", "Cansu", "Mihriban", "Feyza", "Rabia", "Songül", "Tuğba", "Yasemin"
        )
        val TR_LAST = listOf(
            "Yılmaz", "Kaya", "Demir", "Şahin", "Çelik", "Yıldız", "Yıldırım", "Öztürk", "Aydın", "Özdemir",
            "Arslan", "Doğan", "Kılıç", "Aslan", "Çetin", "Kara", "Koç", "Kurt", "Özkan", "Şimşek",
            "Polat", "Korkmaz", "Erdoğan", "Bulut", "Güneş", "Aktaş", "Turan", "Erdem", "Ateş", "Avcı",
            "Duman", "Tekin", "Keskin", "Uçar", "Sezgin", "Bayrak", "Işık", "Eken", "Aksoy", "Çakır"
        )
        val WORLD_FIRST = listOf(
            "Emma", "Liam", "Olivia", "Noah", "Sofia", "Lucas", "Mia", "Ethan", "Amelia", "Leo",
            "Nora", "Hugo", "Ivy", "Jonas", "Clara", "Felix", "Lena", "Mila", "Aaron", "Sara",
            "Yuki", "Mei", "Kenji", "Aiko", "Omar", "Layla", "Amira", "Karim", "Nadia", "Diego",
            "Lucía", "Mateo", "Valentina", "Alejandro", "Elena", "Marco", "Giulia", "Anna", "Erik",
            "Ingrid", "Freya", "Klaus", "Mateusz", "Anya", "Ivan", "Chen", "Wei", "Priya", "Arjun", "Ananya"
        )
        val WORLD_LAST = listOf(
            "Smith", "Johnson", "Brown", "Wilson", "Martin", "Müller", "Schmidt", "Weber", "Fischer",
            "Rossi", "Moretti", "Silva", "Santos", "Costa", "García", "Rodríguez", "Fernández", "López",
            "Kim", "Park", "Tanaka", "Sato", "Suzuki", "Yamada", "Chen", "Wang", "Patel", "Sharma",
            "Khan", "Ahmed", "Hassan", "Nguyen", "Tran", "Kowalski", "Novak", "Andersson", "Larsen",
            "Dubois", "Moreau", "Rousseau", "Popov", "Ivanov", "Olsen", "Berg", "Carter", "Hayes"
        )
        val BOOKS = listOf(
            "Atomic Habits", "Deep Work", "1984", "Suç ve Ceza", "Kürk Mantolu Madonna",
            "Şeker Portakalı", "Simyacı", "Nutuk", "Tutunamayanlar", "İnce Memed",
            "Beyaz Gemi", "Hayvan Çiftliği", "Dune", "Martin Eden", "Sefiller",
            "Yüzyıllık Yalnızlık", "Sapiens", "Hobbit", "Küçük Prens", "Fareler ve İnsanlar",
            "Cesur Yeni Dünya", "Kırmızı Pazartesi", "Gurur ve Önyargı", "Anna Karenina", "Dönüşüm",
            "Yabancı", "Veba", "Yılanların Öcü", "Tehlikeli Oyunlar", "Beyaz Diş",
            "TYT Deneme Seti", "AYT Biyoloji Notları", "İngilizce Kelime Kartları", "Lehçe Dilbilgisi", "Knan Akademi Math"
        )
        val AVATAR_COLORS = listOf(
            "0D8ABC", "5E35B1", "00897B", "F4511E", "3949AB",
            "C2185B", "00838F", "6D4C41", "2E7D32", "6A1B9A"
        )

        // Popülerliği temsil eden gezegen ağırlıkları (Dünya en kalabalık)
        val PLANET_WEIGHTS = linkedMapOf(
            "dunya" to 22, "mars" to 13, "venus" to 10, "jupiter" to 8,
            "saturn" to 7, "merkur" to 5, "uranus" to 4, "neptun" to 4
        )
    }

    private val bots = LinkedHashMap<String, LibraryBot>()
    private val roomTargets = mutableMapOf<String, Int>()
    private var currentRoom: String = DEFAULT_LIBRARY_ROOM_ID
    private var job: Job? = null
    private val rnd = Random(System.nanoTime())

    val isActive: Boolean get() = job?.isActive == true

    /**
     * Bot yaşam döngüsünü başlatır. Her TICK_MS'te botlar güncellenir,
     * değişiklik sonrası [onChange] (ana thread'de) çağrılır.
     */
    fun start(initialRoomId: String, scope: CoroutineScope, onChange: suspend () -> Unit) {
        stop()
        currentRoom = initialRoomId
        seed(initialRoomId)
        job = scope.launch(Dispatchers.Default) {
            while (isActive) {
                withContext(Dispatchers.Main) { onChange() }
                delay(TICK_MS)
                tick()
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
        synchronized(bots) { bots.clear() }
        roomTargets.clear()
    }

    /** Kullanıcı başka bir odaya geçtiğinde çağrılır; odayı anında doldurur. */
    fun setRoom(roomId: String) {
        if (!isActive) return
        currentRoom = roomId
        synchronized(bots) {
            val now = System.currentTimeMillis()
            val inRoom = bots.values.count { it.roomId == roomId }
            val target = roomTarget(roomId)
            repeat((target - inRoom).coerceAtLeast(0)) { spawnBot(roomId, now, alreadyThere = true) }
        }
    }

    /** Aktif botların o anki görüntüsü. */
    fun snapshotBots(): List<LibraryRoomMember> = synchronized(bots) {
        val now = System.currentTimeMillis()
        bots.values.map { it.toMember(now) }
    }

    // --- İç otomasyon ---

    private fun tick() {
        val now = System.currentTimeMillis()
        synchronized(bots) {
            // 1) Planlanan çıkışlar
            bots.values.filter { now >= it.leaveAt }.forEach { bots.remove(it.id) }

            // 2) Seans durum geçişleri (pomodoro bitti -> mola, mola bitti -> yeni seans)
            for (bot in bots.values.toList()) {
                when {
                    bot.isFocusing && bot.isPomodoro && now >= bot.focusEndsAt -> {
                        if (rnd.nextInt(100) < 80) {
                            bot.isFocusing = false
                            bot.focusEndsAt = 0L
                            bot.focusStartedAt = 0L
                            bot.nextEventAt = now + randMinutes(2, 6)
                        } else {
                            bot.leaveAt = now + randSeconds(20, 90)
                        }
                    }
                    bot.isFocusing && !bot.isPomodoro && now >= bot.nextEventAt -> {
                        if (rnd.nextInt(100) < 60) startSession(bot, now)
                        else bot.leaveAt = now + randSeconds(20, 90)
                    }
                    !bot.isFocusing && now >= bot.nextEventAt -> {
                        if (rnd.nextInt(100) < 75) startSession(bot, now)
                        else bot.leaveAt = now + randSeconds(15, 60)
                    }
                }
            }

            // 3) Odadaki rastgele hareketlilik: biri kalkıp gider
            if (rnd.nextInt(100) < 9) {
                bots.values.filter { it.roomId == currentRoom }.randomOrNull()?.let { bots.remove(it.id) }
            }

            // 4) Odayı hedef yoğunluğa tamamla (yeni biri girer)
            val inRoom = bots.values.count { it.roomId == currentRoom }
            if (inRoom < roomTarget(currentRoom) && bots.size < MAX_TOTAL_BOTS && rnd.nextInt(100) < 65) {
                spawnBot(currentRoom, now)
            }

            // 5) Diğer odaları da canlı tut
            if (bots.size < TARGET_TOTAL_BOTS && rnd.nextInt(100) < 25) {
                spawnBot(randomRoomId(), now)
            }
        }
    }

    private fun startSession(bot: LibraryBot, now: Long) {
        bot.isFocusing = true
        bot.isPomodoro = rnd.nextInt(100) < 45
        if (bot.isPomodoro) {
            val mins = listOf(25, 30, 45, 50, 60).random(rnd)
            bot.focusEndsAt = now + mins * 60_000L
            bot.focusStartedAt = 0L
            bot.nextEventAt = bot.focusEndsAt + 5_000L
        } else {
            bot.focusEndsAt = 0L
            bot.focusStartedAt = now - randMinutes(2, 140)
            bot.nextEventAt = now + randMinutes(15, 70)
        }
        bot.readingTitle = if (rnd.nextInt(100) < 38) BOOKS.random(rnd) else null
    }

    private fun spawnBot(roomId: String, now: Long, alreadyThere: Boolean = false) {
        val name = randomName()
        val bot = LibraryBot(
            id = "bot-${UUID.randomUUID()}",
            name = name,
            avatarUrl = avatarUrl(name),
            roomId = roomId,
            joinedAt = if (alreadyThere) now - randMinutes(1, 150) else now,
            isFocusing = false,
            isPomodoro = false,
            focusEndsAt = 0L,
            focusStartedAt = 0L,
            readingTitle = null,
            leaveAt = now + randMinutes(4, 45),
            nextEventAt = now + randSeconds(30, 240)
        )
        if (rnd.nextInt(100) < 70) startSession(bot, now) else bot.nextEventAt = now + randMinutes(1, 6)
        synchronized(bots) { bots[bot.id] = bot }
    }

    private fun seed(initialRoomId: String) {
        synchronized(bots) {
            val now = System.currentTimeMillis()
            PLANET_WEIGHTS.forEach { (planet, weight) ->
                val count = (weight * 1.2).roundToInt()
                repeat(count) { spawnBot("${planet}_${weightedSubRoom()}", now, alreadyThere = true) }
            }
            val inRoom = bots.values.count { it.roomId == initialRoomId }
            repeat((roomTarget(initialRoomId) - inRoom).coerceAtLeast(0)) {
                spawnBot(initialRoomId, now, alreadyThere = true)
            }
        }
    }

    private fun roomTarget(roomId: String): Int =
        roomTargets.getOrPut(roomId) { MIN_ROOM_TARGET + rnd.nextInt(MAX_ROOM_TARGET - MIN_ROOM_TARGET + 1) }

    private fun randomRoomId(): String {
        val total = PLANET_WEIGHTS.values.sum()
        var roll = rnd.nextInt(total)
        var planet = "dunya"
        for ((p, w) in PLANET_WEIGHTS) {
            roll -= w
            if (roll < 0) { planet = p; break }
        }
        return "${planet}_${weightedSubRoom()}"
    }

    /** Alt oda numarası: küçük numaralar (varsayılan odalar) daha kalabalık. */
    private fun weightedSubRoom(): Int =
        1 + (ROOMS_PER_PLANET.toDouble() * Math.pow(rnd.nextDouble(), 1.7)).toInt()
            .coerceIn(0, ROOMS_PER_PLANET - 1)

    private fun randomName(): String {
        return if (rnd.nextInt(100) < 55) {
            "${TR_FIRST.random(rnd)} ${TR_LAST.random(rnd)}"
        } else {
            val first = WORLD_FIRST.random(rnd)
            val last = WORLD_LAST.random(rnd)
            if (rnd.nextInt(100) < 25) "$first ${last.first()}." else "$first $last"
        }
    }

    private fun avatarUrl(name: String): String =
        "https://ui-avatars.com/api/?name=${name.replace(" ", "+")}&background=${AVATAR_COLORS.random(rnd)}&color=fff"

    private fun randMinutes(from: Int, untilInclusive: Int): Long = randSeconds(from * 60, (untilInclusive + 1) * 60)

    private fun randSeconds(from: Int, untilExclusive: Int): Long =
        rnd.nextLong(from.coerceAtLeast(1).toLong(), untilExclusive.coerceAtLeast(from + 1).toLong()) * 1000L
}
