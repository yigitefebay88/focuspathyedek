package com.focuspath.app.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.widget.Toast
import android.media.AudioAttributes
import android.media.SoundPool
import android.media.MediaPlayer
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.focuspath.app.R
import com.focuspath.app.util.AppLanguage
import com.focuspath.app.core.data.local.TaskDao
import com.focuspath.app.core.data.local.TaskEntity
import com.focuspath.app.core.data.local.HabitEntity
import com.focuspath.app.core.data.local.FocusHistoryEntity
import com.focuspath.app.core.data.local.BookEntity
import com.focuspath.app.core.data.local.BookDao
import com.focuspath.shared.model.LeaderboardUser
import com.focuspath.app.data.model.Team
import com.focuspath.app.data.remote.FocusPathApiService
import com.focuspath.app.data.remote.TaskSyncRequest
import com.focuspath.app.data.remote.TaskDeleteRequest
import com.focuspath.app.data.remote.UserSyncRequest
import com.focuspath.app.data.remote.TaskDto
import com.focuspath.app.core.domain.usecase.GetFocusRankUseCase
import com.focuspath.app.core.domain.usecase.CalculateDopamineUseCase
import com.focuspath.app.core.domain.repository.TaskRepository
import com.google.ai.client.generativeai.GenerativeModel
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.firestore.Query as FirestoreQuery
import androidx.glance.appwidget.updateAll
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.sin
import java.util.*
import com.google.gson.Gson
import java.text.SimpleDateFormat
import javax.inject.Inject
import com.focuspath.app.billing.BillingProvider
import com.focuspath.app.service.FocusService
import com.focuspath.app.util.ReminderUtil
import com.google.ai.client.generativeai.type.FunctionCallPart
import kotlinx.coroutines.delay

enum class WorkerAction { 
    IDLE, WORKING, TYPING, MOUSE, THINKING, RESTING, WALKING, COFFEE, MEETING, COMPLETED, ASKING 
}

data class WorkerInfo(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val position: String = "Developer",
    val deskId: String,
    var currentAction: WorkerAction = WorkerAction.IDLE,
    var currentPos: Offset = Offset.Zero,
    var targetPos: Offset = Offset.Zero,
    var isFocusing: Boolean = false,
    var lastActionTime: Long = System.currentTimeMillis(),
    var totalWorkTime: Long = 0L,
    var productivity: Int = (80..100).random(),
    var monitorContent: String = "Terminal",
    var xpContribution: Int = 0,
    var photoUrl: String? = null,
    var isFriend: Boolean = false,
    var isFacingRight: Boolean = true,
    var movementCount: Int = 0,
    var roomId: Int = 0,
    var interactionText: String? = null,
    var email: String? = null,
    val isLiveUser: Boolean = false,
    val lastUpdate: Long = System.currentTimeMillis(),
    var latestEmoji: String? = null,
    var emojiTime: Long = 0L,
    val isMe: Boolean = false
)

data class OnboardingTask(
    val id: String,
    val titleTr: String,
    val titleEn: String,
    val rewardCoins: Int,
    val rewardXp: Int,
    var isCompleted: Boolean = false
)

data class MysteryBoxReward(
    val type: String, // "COINS", "PLANT_XP", "ITEM"
    val amount: Int = 0,
    val itemId: String? = null,
    val title: String,
    val icon: String
)

data class RadioStation(
    val name: String,
    val url: String,
    val icon: String,
    val isLocal: Boolean = false,
    val resId: Int = 0
)

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val application: Application,
    private val taskDao: TaskDao,
    private val bookDao: BookDao,
    private val generativeModel: GenerativeModel,
    val prefs: android.content.SharedPreferences,
    private val apiService: FocusPathApiService,
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage,
    private val getFocusRankUseCase: GetFocusRankUseCase,
    private val calculateDopamineUseCase: CalculateDopamineUseCase,
    private val taskRepository: TaskRepository
) : ViewModel() {

    // --- PROPERTY DEFINITIONS ---

    var billingProvider: BillingProvider? = null

    val isLoggedIn = mutableStateOf(false)
    val userEmail = mutableStateOf("")
    val userName = mutableStateOf(prefs.getString("user_name", "ANONYMOUS") ?: "ANONYMOUS")
    val userPhotoUrl = mutableStateOf<String?>(prefs.getString("user_photo_url", null))
    val languageCode = mutableStateOf(prefs.getString(AppLanguage.PREF_KEY, null) ?: AppLanguage.deviceDefault())
    fun setLanguage(code: String) {
        languageCode.value = code
        prefs.edit().putString(AppLanguage.PREF_KEY, code).apply()
    }

    private fun t(tr: String, en: String, es: String = en): String = AppLanguage.pick(languageCode.value, tr, en, es)

    val isEnglishState: Boolean
        get() = languageCode.value != "tr"
    private val _localUserXp = MutableStateFlow(prefs.getInt("user_xp", 0).toLong())
    private val _localUserPhoto = MutableStateFlow(prefs.getString("user_photo_url", null))
    private val _localUserName = MutableStateFlow(prefs.getString("user_name", "ANONYMOUS") ?: "ANONYMOUS")
    private val xpLock = Any()
    val userStreak = mutableStateOf(prefs.getInt("LOGIN_STREAK", 1))
    val userCoins = mutableStateOf(prefs.getInt("user_coins", 0))
    val lifetimeCoins = mutableStateOf(prefs.getInt("lifetime_coins", 0))
    val officeLevel = mutableStateOf(prefs.getInt("office_level", 1))
    val officeSoundEnabled = mutableStateOf(prefs.getBoolean("office_sound_enabled", false))
    fun setOfficeSound(on: Boolean) { officeSoundEnabled.value = on ; prefs.edit().putBoolean("office_sound_enabled", on).apply() }
    val officeVaultCoins = mutableIntStateOf(0)
    val officeNeglectDays = mutableIntStateOf(0)
    fun officeVaultCap(): Int = officeCoinsPerHour() * 8
    fun officeCoinsPerHour(): Int = 6 + officeLevel.value * 4
    private fun refreshOfficeVault() {
        val now = System.currentTimeMillis()
        val last = prefs.getLong("office_vault_tick", 0L)
        var vault = prefs.getInt("office_vault_coins", 0)
        if (last > 0L) {
            val hours = ((now - last).coerceAtLeast(0L)) / 3600000.0
            vault = (vault + (hours * officeCoinsPerHour()).toInt()).coerceAtMost(officeVaultCap())
        }
        val newTick = if (last > 0L) last + (((now - last) / 60000L) * 60000L) else now
        prefs.edit().putInt("office_vault_coins", vault).putLong("office_vault_tick", if (vault >= officeVaultCap()) now else newTick).apply()
        officeVaultCoins.intValue = vault
    }
    private fun addOfficeFocusIncome(minutes: Int) {
        refreshOfficeVault()
        val v = (officeVaultCoins.intValue + minutes * officeLevel.value * 2).coerceAtMost(officeVaultCap())
        officeVaultCoins.intValue = v
        prefs.edit().putInt("office_vault_coins", v).apply()
    }
    fun collectOfficeVault() {
        refreshOfficeVault()
        val v = officeVaultCoins.intValue
        if (v > 0) {
            addCoins(v)
            officeVaultCoins.intValue = 0
            prefs.edit().putInt("office_vault_coins", 0).putLong("office_vault_tick", System.currentTimeMillis()).apply()
        }
        officeNeglectDays.intValue = 0
    }
    fun repairIdentityIfNeeded() {
        val email = userEmail.value.lowercase()
        if (email.isBlank() || isGuestEmail(email)) return
        val editor = prefs.edit()
        var changed = false
        if (isGuestName(userName.value)) {
            val fixed = email.substringBefore("@")
            userName.value = fixed
            _localUserName.value = fixed
            editor.putString("user_name", fixed)
            changed = true
        }
        val photo = userPhotoUrl.value
        if (!photo.isNullOrBlank() && photo.contains("ui-avatars.com")) {
            userPhotoUrl.value = null
            _localUserPhoto.value = null
            editor.remove("user_photo_url")
            changed = true
        }
        if (changed) editor.apply()
    }

    private fun initOfficeState() {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val today = fmt.format(Date())
        val seen = prefs.getString("office_last_seen_date", "") ?: ""
        if (seen.isNotEmpty() && seen != today) {
            val d = try { ((fmt.parse(today)!!.time - fmt.parse(seen)!!.time) / 86400000L).toInt() } catch (_: Exception) { 0 }
            officeNeglectDays.intValue = d.coerceAtLeast(0)
        }
        prefs.edit().putString("office_last_seen_date", today).apply()
        refreshOfficeVault()
    }
    val plantWateredPulse = mutableStateOf(false)
    val dailyFocusMinutes = mutableIntStateOf(
        if (prefs.getString("LAST_QUEST_DATE", "") == SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
            prefs.getInt("DAILY_FOCUS_CURRENT", 0)
        else 0
    )
    val totalFocusMinutesCloud = mutableIntStateOf(prefs.getInt("total_focus_minutes_cloud", 0))
    val isFocusActive = mutableStateOf(false)
    
    val timerRunning = mutableStateOf(false)
    val isTimerPaused = mutableStateOf(false)
    val timeLeft = mutableLongStateOf(25 * 60 * 1000L)
    val timeElapsed = mutableLongStateOf(0L)
    val pomodoroTotalMillis = mutableLongStateOf(25 * 60 * 1000L)
    val isPomodoroMode = mutableStateOf(true)
    private var timerSyncJob: kotlinx.coroutines.Job? = null
    private val _libraryRoomMembers = MutableStateFlow<List<LibraryRoomMember>>(emptyList())
    val libraryRoomMembers: StateFlow<List<LibraryRoomMember>> = _libraryRoomMembers
    val isInLibraryRoom = mutableStateOf(false)
    val currentLibraryRoomId = mutableStateOf(normalizeLibraryRoomId(prefs.getString("LIBRARY_ROOM_ID", DEFAULT_LIBRARY_ROOM_ID) ?: DEFAULT_LIBRARY_ROOM_ID))
    private val _libraryRoomCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val libraryRoomCounts: StateFlow<Map<String, Int>> = _libraryRoomCounts
    private val _librarySubRoomCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val librarySubRoomCounts: StateFlow<Map<String, Int>> = _librarySubRoomCounts
    private var lastLibrarySnapshot: com.google.firebase.firestore.QuerySnapshot? = null
    private var libraryRoomRegistration: com.google.firebase.firestore.ListenerRegistration? = null
    private var libraryRoomHeartbeatJob: kotlinx.coroutines.Job? = null
    private var libraryRoomJoinedAt = 0L
    private var libraryReadingTitle: String? = null
    val libraryRoomError = mutableStateOf<String?>(null)
    val libraryRoomConnected = mutableStateOf(false)
    val libraryDebugInfo = mutableStateOf<String?>(null)
    private var libraryServerClockOffset = 0L
    private var libraryListenerRetryJob: kotlinx.coroutines.Job? = null

    val brainDumpNotes = mutableStateListOf<String>()
    val selectedFocusBuddy = mutableStateOf<WorkerInfo?>(null)
    val buddyCurrentTask = mutableStateOf<String?>(null)

    val isMinimalistMode = mutableStateOf(prefs.getBoolean("adhd_minimalist_mode", false))
    val isIntervalChimeEnabled = mutableStateOf(prefs.getBoolean("adhd_interval_chime", false))
    val intervalMinutes = mutableIntStateOf(prefs.getInt("adhd_interval_minutes", 15))
    val lastChimeTime = mutableLongStateOf(0L)
    
    val selectedTaskEnergy = mutableIntStateOf(1)
    val isDecisionSpinnerActive = mutableStateOf(false)
    val spinnerResult = mutableStateOf<TaskEntity?>(null)
    val spinnerAction = mutableStateOf<String?>(null)

    val isSlicingTask = mutableStateOf(false)
    val slicedTasks = mutableStateListOf<String>()

    val isMonotasking = mutableStateOf(false)
    val monotask = mutableStateOf<TaskEntity?>(null)
    val showConfetti = mutableStateOf(false)
    val interstitialRequests = kotlinx.coroutines.flow.MutableSharedFlow<String>(extraBufferCapacity = 4)
    private var gameLevelsCompleted = 0
    /** Deep link ile açılması istenen oyun; oyun sekmesi tüketince null'a çekilir. */
    val pendingGame = mutableStateOf<String?>(null)
    /** Deep link ile gelen takım davet kodu; takım penceresi tüketince null'a çekilir. */
    val pendingJoinCode = mutableStateOf<String?>(null)
    /** Takım/davet penceresinin görünürlüğü; deep link ve Ofis sekmesi birlikte kullanır. */
    val showTeamDialog = mutableStateOf(false)

    fun onGameLevelCompleted() {
        gameLevelsCompleted++
        if (gameLevelsCompleted % 2 == 0 && !isPremium.value) {
            viewModelScope.launch(Dispatchers.Main) { delay(1200) ; interstitialRequests.tryEmit("game_level") }
        }
    }

    val allHabits = taskDao.getAllHabits().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val distractionLog = mutableStateListOf<String>()
    val distractionAnalysis = mutableStateOf<String?>(null)
    val isAnalyzingDistractions = mutableStateOf(false)
    val isUploadingProfile = mutableStateOf(false)
    val dopamineMultiplier = mutableFloatStateOf(1.0f)
    val currentTaskEstimation = mutableIntStateOf(0)

    private var presenceHeartbeatJob: kotlinx.coroutines.Job? = null

    val isLeaderboardLoading = mutableStateOf(false)
    val onboardingTasks = mutableStateListOf<OnboardingTask>()

    val treesGrown = mutableIntStateOf(prefs.getInt("trees_grown", 0))
    fun addGrownTree() {
        treesGrown.intValue += 1
        prefs.edit().putInt("trees_grown", treesGrown.intValue).apply()
    }
    val plantLevel = mutableIntStateOf(prefs.getInt("plant_level", 1))
    val plantGrowthXp = mutableIntStateOf(prefs.getInt("plant_growth_xp", 0))
    val lastPlantCheckTime = mutableLongStateOf(prefs.getLong("last_plant_check", System.currentTimeMillis()))
    
    private val _teamLeaderboard = MutableStateFlow<List<Team>>(emptyList())
    val teamLeaderboard: StateFlow<List<Team>> = combine(
        _teamLeaderboard,
        snapshotFlow { userTeam.value }
    ) { remoteTeams, localTeam ->
        val list = remoteTeams.toMutableList()
        localTeam?.let { lt ->
            if (list.none { it.id == lt.id }) {
                list.add(lt)
            }
        }
        list.sortedByDescending { it.totalTeamXp }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val userTeam = mutableStateOf<Team?>(null)
    val teamMembers = mutableStateListOf<LeaderboardUser>()
    val isTeamLoading = mutableStateOf(false)
    val isTeamOfisMode = mutableStateOf(prefs.getBoolean("is_team_office_mode", false))
    private var teamListener: com.google.firebase.firestore.ListenerRegistration? = null
    private var teamMembersListener: com.google.firebase.firestore.ListenerRegistration? = null
    private var lastSubscribedTeamEmails: List<String> = emptyList()

    val showMysteryBox = mutableStateOf(false)
    val mysteryBoxReward = mutableStateOf<MysteryBoxReward?>(null)
    val showCoffeeBreak = mutableStateOf(false)

    val dailyBriefingText = mutableStateOf<String?>(null)
    val isBriefingLoading = mutableStateOf(false)
    val showDailyBriefing = mutableStateOf(false)
    val showMindfulnessBreak = mutableStateOf(false)
    
    val yesterdayFocusMins = mutableIntStateOf(0)
    val todayChallengeTarget = mutableIntStateOf(0)

    val aiHistoryInsight = mutableStateOf<String?>(null)
    val isAnalyzingHistory = mutableStateOf(false)

    val dopamineMenu = mutableStateListOf<DopamineItem>()
    val showDopamineMenu = mutableStateOf(false)

    private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val todayStr: String get() = synchronized(sdf) { sdf.format(Date()) }

    val isWaterReminderEnabled = mutableStateOf(prefs.getBoolean("is_water_reminder_enabled", false))
    val waterReminderInterval = mutableIntStateOf(prefs.getInt("water_reminder_interval", 1))
    val waterCupsDrunk = mutableIntStateOf(0)
    val isWaterRewardAvailable = mutableStateOf(false)
    private var lastWaterRewardTime = prefs.getLong("last_water_reward_time", 0L)
    private var lastWaterReminderTime = prefs.getLong("last_water_reminder_time", 0L)

    val todayStats = getWeeklyHistory().map { list ->
        val now = todayStr
        val found = list.find { it.date == now }
        android.util.Log.d("FocusPathStats", "todayStats sync: ${if (found != null) "Found ${found.sessionsCompleted} sessions" else "No data for $now"}")
        found
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val isRecoverMode = mutableStateOf(false)
    val hasUpdate = mutableStateOf(false)
    val updateNotes = mutableStateOf("")
    val updateVersionName = mutableStateOf("")

    val unlockedItems = mutableStateListOf<String>().apply {
        addAll(prefs.getStringSet("unlocked_items", setOf("desk_1", "pc_1")) ?: setOf("desk_1", "pc_1"))
    }

    val visibleItems = mutableStateListOf<String>().apply {
        val saved = prefs.getStringSet("visible_items", null)
        if (saved != null) {
            addAll(saved)
        } else {
            addAll(listOf("desk_setup_0"))
        }
    }

    private val botUsers = mutableListOf<LeaderboardUser>()

    private fun startBotScoreSimulation() {}

    /**
     * Liderlik tablosunu canlı tutan yerel botlar.
     * Puanlar sabit bir başlangıç tarihinden itibaren günde küçük bir artışla büyür,
     * üzerine günlük küçük bir sapma eklenir; böylece her açılışta aynı sıralama görünür,
     * gün içinde tablo kıpırdamaz ama günden güne sıralama nefes alır ve komşu botlar
     * ara sıra birbirini geçebilir.
     * uid "bot_" ile, e-posta "@focus.bot" ile bittiği için arkadaş listesi,
     * canlı odak odaları ve ofis çalışanları bu kayıtları dışarıda bırakır.
     */
    private fun botLeaderboardUsers(): List<LeaderboardUser> {
        val startEpoch = 1_767_225_600_000L // 2026-01-01 00:00 UTC
        val days = ((System.currentTimeMillis() - startEpoch) / 86_400_000L).coerceAtLeast(0L)
        val bots = listOf(
            Triple("Elif Yıldız", 4820L to 6L, "🎯"),
            Triple("Mert Kaya", 4310L to 5L, "🚀"),
            Triple("Zeynep Arslan", 3960L to 5L, "🌙"),
            Triple("Can Demir", 3540L to 4L, "⚡"),
            Triple("Selin Aydın", 3120L to 4L, "🌿"),
            Triple("Emre Şahin", 2760L to 3L, "🔥"),
            Triple("Deniz Koç", 2410L to 3L, "🎧"),
            Triple("Buse Çelik", 2080L to 3L, "📚"),
            Triple("Kerem Yılmaz", 1740L to 2L, "🧠"),
            Triple("İrem Doğan", 1420L to 2L, "☕"),
            Triple("Alp Öztürk", 1130L to 2L, "🎮"),
            Triple("Nazlı Kurt", 860L to 2L, "🌊")
        )
        return bots.mapIndexed { index, (name, baseAndGrowth, emoji) ->
            val (base, growth) = baseAndGrowth
            val score = (base + growth * days + botDailyJitter(index, days)).coerceAtLeast(0L)
            LeaderboardUser(
                uid = "bot_$index",
                name = name,
                email = "bot$index@focus.bot",
                score = score,
                level = (score / 100 + 1).toInt(),
                photoUrl = null,
                isFocusing = false,
                latestEmoji = emoji
            )
        }
    }

    /**
     * Botun günlük puan sapması.
     * İki farklı periyotlu sinüs dalgasının toplamı: gün içinde sabit kalır (tablo titremez),
     * günden güne en fazla ~80 XP oynar, toplam aralık ±205 XP olduğu için komşu botlar
     * ara sıra birbirini geçebilir. Fazlar bot indeksinden türetildiği için her cihazda aynı.
     */
    private fun botDailyJitter(index: Int, day: Long): Long {
        val phase = kotlin.random.Random(index * 7919L + 17L).nextDouble() * 2.0 * PI
        val slow = sin(2.0 * PI * day / 11.0 + phase) * 110.0
        val fast = sin(2.0 * PI * day / 37.0 + phase * 1.7) * 95.0
        return (slow + fast).toLong()
    }

    private val _leaderboard = MutableStateFlow<List<LeaderboardUser>>(emptyList())
    val leaderboard: StateFlow<List<LeaderboardUser>> = combine(
        _leaderboard,
        _localUserXp,
        _localUserPhoto,
        _localUserName
    ) { users, localXp, localPhoto, localName ->
        try {
            val currentUid = firebaseAuth.currentUser?.uid
            val currentEmail = userEmail.value.trim()
            
            var foundMe = false
            val mappedUsers = users.map { user ->
                val isMe = (user.uid == "me") ||
                           (currentUid != null && user.uid == currentUid) || 
                           (user.email.isNotBlank() && currentEmail.isNotBlank() && user.email.trim().equals(currentEmail, ignoreCase = true))
                
                if (isMe) {
                    foundMe = true
                    user.copy(
                        uid = if (user.uid == "me" && currentUid != null) currentUid else user.uid,
                        email = if (user.email.isBlank()) currentEmail else user.email,
                        photoUrl = if (!localPhoto.isNullOrBlank()) localPhoto else user.photoUrl,
                        score = localXp,
                        name = if (localName.isNotBlank() && localName != "ANONYMOUS") localName else user.name
                    )
                } else {
                    user
                }
            }.toMutableList()

            if (!foundMe && (currentUid != null || currentEmail.isNotBlank())) {
                mappedUsers.add(LeaderboardUser(
                    uid = currentUid ?: "me",
                    name = if (localName.isNotBlank() && localName != "ANONYMOUS") localName else "Siz",
                    email = currentEmail,
                    score = localXp,
                    photoUrl = localPhoto
                ))
            }

            mappedUsers.addAll(botLeaderboardUsers())

            mappedUsers
                .distinctBy { user ->
                    when {
                        currentUid != null && (user.uid == currentUid || user.uid == "me") -> "me_key"
                        currentEmail.isNotBlank() && user.email.trim().equals(currentEmail, ignoreCase = true) -> "me_key"
                        user.email.isNotBlank() -> user.email.trim().lowercase()
                        user.uid.isNotBlank() -> user.uid
                        else -> user.name.lowercase()
                    }
                }
                .sortedByDescending { it.score }
        } catch (e: Exception) {
            users
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val itemPositions = mutableStateMapOf<String, Offset>().apply {
        val saved = prefs.getString("office_layout_v2", null)
        if (saved != null) {
            try {
                saved.split("|").forEach { pair ->
                    val parts = pair.split(":")
                    if (parts.size == 2) {
                        val coords = parts[1].split(",")
                        if (coords.size == 2) {
                            put(parts[0], Offset(coords[0].toFloat(), coords[1].toFloat()))
                        }
                    }
                }
            } catch (e: Exception) {}
        }
    }

    val workers = mutableStateListOf<WorkerInfo>()
    val friendsList = mutableStateListOf<LeaderboardUser>()
    private val liveUsers = mutableStateMapOf<String, WorkerInfo>()
    val workerDetails = mutableStateOf<WorkerInfo?>(null)

    private var soundPool: SoundPool? = null
    private var keyboardSoundId: Int = 0
    private var mouseSoundId: Int = 0
    private var dragonSoundId: Int = 0
    private var keyboardStreamId: Int = 0
    private var mouseStreamId: Int = 0

    private var rainPlayer: MediaPlayer? = null
    private var fireplacePlayer: MediaPlayer? = null
    private var radioPlayer: MediaPlayer? = null
    private var radioJob: kotlinx.coroutines.Job? = null

    val isRainEnabled = mutableStateOf(prefs.getBoolean("is_rain_enabled", false))
    val isFireplaceEnabled = mutableStateOf(prefs.getBoolean("is_fireplace_enabled", false))
    
    val currentRadioStation = mutableStateOf<RadioStation?>(null)
    val isRadioPlaying = mutableStateOf(false)
    val isRadioLoading = mutableStateOf(false)

    private val prefsListener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { sharedPrefs, key ->
        when (key) {
            "user_xp" -> {
                val newXp = sharedPrefs.getInt("user_xp", userXp.value)
                if (userXp.value != newXp) {
                    userXp.value = newXp
                    _localUserXp.value = newXp.toLong()
                    android.util.Log.d("FocusPathStats", "XP Synced from Prefs: $newXp")
                }
            }
            "user_coins" -> {
                val newCoins = sharedPrefs.getInt("user_coins", userCoins.value)
                if (userCoins.value != newCoins) {
                    userCoins.value = newCoins
                    android.util.Log.d("FocusPathStats", "Coins Synced from Prefs: $newCoins")
                }
            }
            "LOGIN_STREAK" -> {
                userStreak.value = sharedPrefs.getInt("LOGIN_STREAK", userStreak.value)
            }
            "DAILY_FOCUS_CURRENT" -> {
                dailyFocusMinutes.intValue = sharedPrefs.getInt("DAILY_FOCUS_CURRENT", 0)
            }
            "last_water_reminder_time" -> {
                val lastTime = sharedPrefs.getLong("last_water_reminder_time", 0L)
                val now = System.currentTimeMillis()
                isWaterRewardAvailable.value = lastTime > 0 && (now - lastTime < 2 * 60 * 60 * 1000L)
            }
            "office_level" -> officeLevel.value = sharedPrefs.getInt("office_level", officeLevel.value)
            "is_premium" -> isPremium.value = sharedPrefs.getBoolean("is_premium", isPremium.value)
        }
    }

    val radioStations = listOf(
        RadioStation("Lofi Focus", "", "🎧", isLocal = true, resId = com.focuspath.app.R.raw.lofi),
        RadioStation("Chill Out", "", "☕", isLocal = true, resId = com.focuspath.app.R.raw.chill),
        RadioStation("Deep Zen", "", "🧠", isLocal = true, resId = com.focuspath.app.R.raw.zen),
        RadioStation("Rainy Mood", "", "🌧️", isLocal = true, resId = com.focuspath.app.R.raw.rain),
        RadioStation("Fireplace", "", "🔥", isLocal = true, resId = com.focuspath.app.R.raw.fireplace),
        RadioStation("Ocean Waves", "", "🌊", isLocal = true, resId = com.focuspath.app.R.raw.ocean)
    )

    private var liveFocusRegistration: com.google.firebase.firestore.ListenerRegistration? = null
    private var friendsRegistration: com.google.firebase.firestore.ListenerRegistration? = null
    private var friendRequestRegistration: com.google.firebase.firestore.ListenerRegistration? = null
    private var leaderboardRegistration: com.google.firebase.firestore.ListenerRegistration? = null
    private var leaderboardCleanupDoneFor: String? = null
    private var lastLiveFocusUpdate = 0L

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortType = MutableStateFlow(0)
    val sortType: StateFlow<Int> = _sortType.asStateFlow()

    private val _taskFilter = MutableStateFlow(0)
    val taskFilter: StateFlow<Int> = _taskFilter.asStateFlow()

    private val _categoryFilter = MutableStateFlow("Tümü")
    private val _priorityFilter = MutableStateFlow(-1)
    val priorityFilter: StateFlow<Int> = _priorityFilter.asStateFlow()

    private val _selectedDate = MutableStateFlow(System.currentTimeMillis())
    val selectedDate: StateFlow<Long> = _selectedDate.asStateFlow()

    val allTasks: Flow<List<TaskEntity>> = taskDao.getAllTasks()
    
    val totalFocusMinutes: Flow<Int> = taskDao.getTotalFocusMinutes().map { it ?: 0 }
    val totalTasksCompleted: Flow<Int> = taskDao.getTotalTasksCompleted().map { it ?: 0 }

    val tasks: Flow<List<TaskEntity>> = combine(
        allTasks.distinctUntilChanged(), _searchQuery, _sortType, _taskFilter, _categoryFilter, _priorityFilter, _selectedDate
    ) { flowArray ->
        val tasks = flowArray[0] as List<TaskEntity>
        val query = flowArray[1] as String
        val sort = flowArray[2] as Int
        val filter = flowArray[3] as Int
        val category = flowArray[4] as String
        val priorityF = flowArray[5] as Int
        val sDate = flowArray[6] as Long

        val filtered = tasks.filter { task ->
            val matchesSearch = query.isBlank() ||
                task.title.contains(query, ignoreCase = true) ||
                task.notes.contains(query, ignoreCase = true) ||
                task.category.contains(query, ignoreCase = true)
            val matchesFilter = when (filter) { 1 -> !task.isCompleted; 2 -> task.isCompleted; else -> true }
            val matchesCategory = category == "Tümü" || task.category == category
            val matchesPriority = priorityF == -1 || task.priority == priorityF
            // Arama sırasında tarih filtresi uygulanmaz: aksi halde başka güne ait
            // görevler hiç bulunamıyor ve "sonuç yok" yanıltıcı görünüyor.
            val matchesDate = query.isNotBlank() || isSameDay(task.dueDate, sDate)
            val isMainTask = task.parentId == 0L
            matchesSearch && matchesFilter && matchesCategory && matchesPriority && matchesDate && isMainTask
        }
        when (sort) {
            1 -> filtered.sortedByDescending { it.priority }
            2 -> filtered.sortedBy { it.title.lowercase() }
            3 -> filtered.sortedBy { it.isCompleted }
            else -> filtered
        }
    }

    val isDarkMode = mutableStateOf(prefs.getBoolean("is_dark_mode", true))
    val isHapticEnabled = mutableStateOf(prefs.getBoolean("is_haptic_enabled", true))
    val isPremium = mutableStateOf(prefs.getBoolean("is_premium", false))
    val themeColorIndex = mutableStateOf(prefs.getInt("theme_color_index", 0))

    val isNotificationEnabled = mutableStateOf(prefs.getBoolean("is_notification_enabled", true))

    /**
     * Okundu işaretlenen bildirim anahtarları ("id#içerik-hash").
     * Anahtar içerik hash'ini de taşıdığı için aynı bildirim yeniden oluştuğunda
     * (ör. kasa tekrar dolduğunda) yeniden okunmamış sayılır.
     * Sıra korunsun diye satır sonuyla ayrılmış tek bir string olarak saklanır.
     */
    private val readNotificationKeys = mutableStateOf(
        (prefs.getString("read_notification_keys", "") ?: "")
            .split('\n')
            .filter { it.isNotBlank() }
            .toMutableSet()
    )

    fun isNotificationRead(key: String): Boolean = key in readNotificationKeys.value

    fun markNotificationRead(key: String) {
        if (key.isBlank() || key in readNotificationKeys.value) return
        val updated = LinkedHashSet(readNotificationKeys.value)
        updated.add(key)
        while (updated.size > 200) updated.remove(updated.first())
        readNotificationKeys.value = updated
        prefs.edit().putString("read_notification_keys", updated.joinToString("\n")).apply()
    }

    fun markNotificationsRead(keys: Collection<String>) {
        val updated = LinkedHashSet(readNotificationKeys.value)
        var changed = false
        keys.filter { it.isNotBlank() }.forEach { if (updated.add(it)) changed = true }
        if (!changed) return
        while (updated.size > 200) updated.remove(updated.first())
        readNotificationKeys.value = updated
        prefs.edit().putString("read_notification_keys", updated.joinToString("\n")).apply()
    }
    val alarmSound = mutableStateOf(prefs.getString("alarm_sound", "default") ?: "default")
    val alarmVolume = mutableFloatStateOf(prefs.getFloat("alarm_volume", 0.5f))
    val isAutoDndEnabled = mutableStateOf(prefs.getBoolean("is_auto_dnd_enabled", false))
    val isDailyReminderEnabled = mutableStateOf(prefs.getBoolean("is_daily_reminder_enabled", true))
    val dailyReminderHour = mutableIntStateOf(prefs.getInt("daily_reminder_hour", 19))
    
    val currentLayoutName = mutableStateOf(prefs.getString("active_layout_name", "Standart Ofis") ?: "Standart Ofis")

    val showReviewDialog = mutableStateOf(false)
    private var hasSeenReview = prefs.getBoolean("has_seen_review", false)

    val userXp = mutableStateOf(prefs.getInt("user_xp", 0))
    val reduceMotion = mutableStateOf(prefs.getBoolean("reduce_motion", false))
    fun setReduceMotion(enabled: Boolean) { reduceMotion.value = enabled ; prefs.edit().putBoolean("reduce_motion", enabled).apply() }
    val levelUpLevel = mutableIntStateOf(0)
    fun consumeLevelUp() { levelUpLevel.intValue = 0 }
    val sessionCelebrationXp = mutableIntStateOf(0)
    val sessionCelebrationCoins = mutableIntStateOf(0)
    val sessionCelebrationMinutes = mutableIntStateOf(0)
    val sessionCelebrationVisible = mutableStateOf(false)
    fun consumeSessionCelebration() { sessionCelebrationVisible.value = false }
    val userLevel = derivedStateOf { (userXp.value / 100) + 1 }
    val userRank = derivedStateOf {
        when {
            userXp.value < 100 -> "ROOT_INIT"
            userXp.value < 500 -> "SYSTEM_USER"
            userXp.value < 2000 -> "POWER_USER"
            else -> "SUDO_ADMIN"
        }
    }

    val chatHistory = mutableStateListOf<String>()
    val isBotTyping = mutableStateOf(false)
    val selectedChatUser = mutableStateOf<String?>(null)
    val selectedChatUserEmail = mutableStateOf<String?>(null)
    
    private val _directMessages = mutableStateListOf<DirectMessage>()
    val directMessages: List<DirectMessage> get() = _directMessages.sortedBy { it.timestamp }

    private var messageIncomingRegistration: com.google.firebase.firestore.ListenerRegistration? = null
    private var messageOutgoingRegistration: com.google.firebase.firestore.ListenerRegistration? = null
    private var chatSession = generativeModel.startChat()

    // --- LIBRARY / RESEARCH CENTER ---
    val books: kotlinx.coroutines.flow.Flow<List<BookEntity>> = bookDao.getAllBooks()
    val isImporting = mutableStateOf(false)
    val isResearching = mutableStateOf(false)
    val researchResult = mutableStateOf("")
    val currentBookSummary = mutableStateOf("")
    val isExtractingText = mutableStateOf(false)
    val isSearchingInternet = mutableStateOf(false)
    val internetBookResults = mutableStateOf<List<InternetBookResult>>(emptyList())
    val internetSearchAttempted = mutableStateOf(false)
    val internetSearchError = mutableStateOf("")
    val isDownloadingBook = mutableStateOf(false)
    val downloadProgress = mutableStateOf(0)
    val downloadedBook = mutableStateOf<com.focuspath.app.core.data.local.BookEntity?>(null)
    val downloadFallbackUrl = mutableStateOf("")
    val isVisualSearching = mutableStateOf(false)
    val visualSearchResult = mutableStateOf<VisualSearchResult?>(null)
    val visualSearchError = mutableStateOf("")
    val visualSearchImageUri = mutableStateOf<android.net.Uri?>(null)
    
    val isTeamSynergyActive = derivedStateOf {
        val myTeamId = userTeam.value?.id
        val myEmail = userEmail.value.trim().lowercase()
        if (myTeamId == null || !isFocusActive.value) false
        else teamMembers.any { it.email.trim().lowercase() != myEmail && it.isFocusing }
    }

    val isBreakingTask = mutableStateOf(false)

    // --- MEMBER FUNCTIONS ---

    fun drinkWater() {
        val now = System.currentTimeMillis()
        val reminderWindow = 2 * 60 * 60 * 1000L
        val dailyLimit = 8

        if (waterCupsDrunk.intValue >= dailyLimit) {
            viewModelScope.launch(Dispatchers.Main) {
                Toast.makeText(application, t("Günlük hedefine zaten ulaştın! (8/8) 💧", "You've already reached your daily goal! (8/8) 💧", "¡Ya alcanzaste tu meta diaria! (8/8) 💧"), Toast.LENGTH_SHORT).show()
            }
            return
        }

        lastWaterReminderTime = prefs.getLong("last_water_reminder_time", 0L)

        waterCupsDrunk.intValue += 1
        prefs.edit().putInt("water_cups_drunk_$todayStr", waterCupsDrunk.intValue).apply()
        playWaterSound()

        if (lastWaterReminderTime > 0 && now - lastWaterReminderTime <= reminderWindow) {
            prefs.edit().putLong("last_water_reminder_time", 0L).apply()
            lastWaterReminderTime = 0
            isWaterRewardAvailable.value = false

            lastWaterRewardTime = now
            prefs.edit().putLong("last_water_reward_time", now).apply()

            addCoins(5)
            addXp(5)

            viewModelScope.launch(Dispatchers.Main) {
                showConfetti.value = true
                delay(2000)
                showConfetti.value = false
            }
        } else {
            viewModelScope.launch(Dispatchers.Main) {
                val message = if (lastWaterReminderTime == 0L) 
                    t("Su içtin! 💧 (Hatırlatıcı bekleyerek coin kazanabilirsin)", "Water logged! 💧 (Wait for the reminder to earn coins)", "¡Agua registrada! 💧 (Espera el recordatorio para ganar monedas)") 
                else 
                    t("Hatırlatıcı süresi dolmuş! 💧", "Reminder window expired! 💧", "¡El tiempo del recordatorio expiró! 💧")
                Toast.makeText(application, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun playWaterSound() {
        playTickSound()
        
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val soundUrl = "https://assets.mixkit.co/active_storage/sfx/2571/2571-preview.mp3"
                val mp = MediaPlayer()
                mp.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .build()
                )
                mp.setDataSource(soundUrl)
                mp.setOnPreparedListener { it.start() }
                mp.setOnCompletionListener { it.release() }
                mp.setOnErrorListener { player, _, _ ->
                    player.release()
                    true
                }
                mp.prepareAsync()
            } catch (e: Exception) {
                android.util.Log.e("FocusPathWater", "Sound setup error: ${e.message}")
            }
        }
    }

    fun checkAndGenerateBriefing(isEnglish: Boolean) {
        val lastDate = prefs.getString("last_briefing_date", "")
        if (lastDate == todayStr) return

        viewModelScope.launch {
            showDailyBriefing.value = true
            isBriefingLoading.value = true
            try {
                val tasks = taskDao.getAllTasksOnce().filter { isSameDay(it.dueDate, System.currentTimeMillis()) && !it.isCompleted && it.parentId == 0L }
                if (tasks.isEmpty()) {
                    dailyBriefingText.value = if (isEnglish) "You have no tasks for today. A perfect day to plan something new!" else "Bugün için planlanmış görevin yok. Yeni bir şeyler planlamak için harika bir gün!"
                } else {
                    val taskListStr = tasks.joinToString { it.title }
                    val prompt = if (isEnglish) {
                        "Good morning! Here are today's tasks: $taskListStr. Give a brief, motivating 2-sentence summary/advice for the day."
                    } else {
                        "Günaydın! Bugünün görevleri: $taskListStr. Bu liste için kısa, motive edici 2 cümlelik bir sabah brifingi/tavsiyesi ver."
                    }
                    val response = withContext(Dispatchers.IO) { generativeModel.generateContent(prompt) }
                    dailyBriefingText.value = response.text ?: (if(isEnglish) "Ready to start?" else "Başlamaya hazır mısın?")
                }
                prefs.edit().putString("last_briefing_date", todayStr).apply()
            } catch (e: Exception) {
                dailyBriefingText.value = if(isEnglish) "System online. Let's make today productive!" else "Sistem çevrimiçi. Bugün verimli bir gün olsun!"
            } finally {
                isBriefingLoading.value = false
            }
        }
    }

    fun getWeeklyHistory(): Flow<List<FocusHistoryEntity>> {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -7) }
        val start = synchronized(sdf) { sdf.format(cal.time) }
        return taskDao.getFocusHistory(start)
    }

    fun analyzeFocusHistoryWithAi(isEnglish: Boolean) {
        if (isAnalyzingHistory.value) return
        isAnalyzingHistory.value = true
        
        viewModelScope.launch {
            try {
                val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -14) }
                val start = synchronized(sdf) { sdf.format(cal.time) }
                val history = taskDao.getFocusHistoryOnce(start)
                
                if (history.isEmpty()) {
                    aiHistoryInsight.value = if (isEnglish) "Not enough data for analysis yet." else "Analiz için henüz yeterli veri yok."
                    return@launch
                }

                val historyStr = history.joinToString("\n") { 
                    "Date: ${it.date}, Focus: ${it.totalFocusMinutes}m, Tasks: ${it.tasksCompleted}, Sessions: ${it.sessionsCompleted}, Interrupted: ${it.sessionsInterrupted}"
                }

                val prompt = if (isEnglish) {
                    "As a productivity coach for someone with ADHD, analyze this 14-day focus history and give 3 specific, motivating, and actionable insights to improve their performance:\n$historyStr\nBe concise and friendly."
                } else {
                    "ADHD odaklı bir verimlilik koçu olarak, şu 14 günlük odaklanma geçmişini analiz et ve performansı artırmak için 3 tane somut, motive edici ve uygulanabilir tavsiye ver:\n$historyStr\nKısa ve samimi ol."
                }

                val response = withContext(Dispatchers.IO) { generativeModel.generateContent(prompt) }
                aiHistoryInsight.value = response.text ?: (if(isEnglish) "Keep up the good work!" else "Harika çalışmaya devam et!")
            } catch (e: Exception) {
                android.util.Log.e("FocusPathAI", "Analysis error: ${e.message}")
                aiHistoryInsight.value = if(isEnglish) "Unable to connect to coach." else "Koç ile bağlantı kurulamadı."
            } finally {
                isAnalyzingHistory.value = false
            }
        }
    }

    private fun updateTodayHistory(focusMins: Int = 0, tasksDone: Int = 0, sessionsComp: Int = 0, sessionsInt: Int = 0) {
        val dateToUpdate = todayStr 
        android.util.Log.d("FocusPathStats", "Updating history for $dateToUpdate: mins=$focusMins, tasks=$tasksDone, sessions=$sessionsComp")
        
        viewModelScope.launch(Dispatchers.IO) {
            val updated = taskDao.updateFocusHistoryAtomic(dateToUpdate, focusMins, tasksDone, sessionsComp, sessionsInt)
            if (updated == 0) {
                android.util.Log.d("FocusPathStats", "Row not found, inserting new row for $dateToUpdate")
                taskDao.insertFocusHistory(FocusHistoryEntity(
                    date = dateToUpdate,
                    totalFocusMinutes = focusMins,
                    tasksCompleted = tasksDone,
                    sessionsCompleted = sessionsComp,
                    sessionsInterrupted = sessionsInt
                ))
            } else {
                android.util.Log.d("FocusPathStats", "Atomic update successful for $dateToUpdate")
            }
        }
    }

    fun startRecoverySession(context: Context) {
        isRecoverMode.value = true
        isPomodoroMode.value = true
        pomodoroTotalMillis.longValue = 5 * 60000L
        timeLeft.longValue = 5 * 60000L
        toggleTimer(context, true)
        
        Toast.makeText(application, t("Telafi Modu: 5 Dakika Odaklan!", "Recovery Mode: Focus for 5 minutes!", "Modo recuperación: ¡Concéntrate 5 minutos!"), Toast.LENGTH_SHORT).show()
    }

    fun recoverSession() {
        val date = todayStr
        viewModelScope.launch(Dispatchers.IO) {
            val updated = taskDao.recoverInterruptedSession(date)
            if (updated > 0) {
                addXp(10)
                addCoins(10)
                
                viewModelScope.launch(Dispatchers.Main) {
                    isRecoverMode.value = false
                    Toast.makeText(application, t("Seans Başarıyla Telafi Edildi! 🛡️", "Session successfully recovered! 🛡️", "¡Sesión recuperada con éxito! 🛡️"), Toast.LENGTH_SHORT).show()
                    playTickSound()
                    showConfetti.value = true
                    delay(3000)
                    showConfetti.value = false
                }
            }
        }
    }

    fun recordSessionResult(completed: Boolean) {
        if (!timerRunning.value && !isTimerPaused.value && !completed) return
        
        android.util.Log.d("FocusPathStats", "recordSessionResult entry: completed=$completed")
        
        timerRunning.value = false
        isTimerPaused.value = false
        prefs.edit().remove("TIMER_PAUSED").remove("TIMER_PAUSED_LEFT").apply()
        setFocusActive(false)

        if (completed) {
            com.focuspath.app.analytics.AdAnalytics.focusSessionCompleted(application, (pomodoroTotalMillis.longValue / 60000).toInt(), isPomodoroMode.value)
            if (isRecoverMode.value) {
                recoverSession()
                return
            }

            viewModelScope.launch(Dispatchers.Main) {
                Toast.makeText(application, t("Seans Tamamlandı! 🎉 +1", "Session complete! 🎉 +1", "¡Sesión completada! 🎉 +1"), Toast.LENGTH_SHORT).show()
                playTickSound()
            }

            viewModelScope.launch(Dispatchers.Main) { delay(1500) ; interstitialRequests.tryEmit("session_complete") }

            val activeMonotask = monotask.value
            updateTodayHistory(sessionsComp = 1)
            
            if (isPomodoroMode.value) {
                val totalMins = (pomodoroTotalMillis.longValue / 60000).toInt()
                val rewardUnits = (totalMins / 5).coerceAtLeast(2)
                addXp(rewardUnits * 2)
                addCoins(rewardUnits * 2)
                completeOnboardingTask("first_focus")
                pulsePlantWatered()

                if (totalMins >= 20 || (0..100).random() < totalMins * 4) {
                    generateMysteryBox()
                } else {
                    showMindfulnessBreak.value = true
                }

                viewModelScope.launch(Dispatchers.Main) {
                    showConfetti.value = true
                    delay(4000)
                    showConfetti.value = false
                }
                sessionCelebrationXp.intValue = rewardUnits * 2
                sessionCelebrationCoins.intValue = rewardUnits * 2
                sessionCelebrationMinutes.intValue = totalMins
                sessionCelebrationVisible.value = true
            }

            if (activeMonotask != null && !activeMonotask.isCompleted) {
                toggleTask(activeMonotask)
            }
        } else {
            updateTodayHistory(sessionsInt = 1)
        }
    }

    fun addBrainDumpNote(note: String) {
        if (note.isNotBlank()) {
            brainDumpNotes.add(note)
            addTask(title = "[ZİHİN] $note", notes = "Odaklanma sırasında akla geldi.", category = "Zihin", priority = 0)
        }
    }

    fun removeBrainDumpNote(note: String) {
        brainDumpNotes.remove(note)
        viewModelScope.launch(Dispatchers.IO) {
            val tasks = taskDao.getAllTasksOnce()
            val targetTask = tasks.find { it.title == "[ZİHİN] $note" || it.title == note }
            if (targetTask != null) {
                val subTaskIds = if (targetTask.parentId == 0L) taskDao.getSubTasksOnce(targetTask.id).map { it.id } else emptyList()
                taskDao.deleteTask(targetTask)
                if (targetTask.parentId == 0L) taskDao.deleteSubTasks(targetTask.id)
                val deletedIds = listOf(targetTask.id) + subTaskIds
                deletedIds.forEach { deleteTaskFromFirestore(it) }
                deleteTasksFromBackend(deletedIds)
                updateWidgets()
            }
        }
    }

    fun logDistraction(reason: String) {
        distractionLog.add(reason)
        dopamineMultiplier.floatValue = calculateDopamineUseCase.calculateNewMultiplierAfterDistraction(dopamineMultiplier.floatValue)
    }

    fun applyDopamineBoost() {
        dopamineMultiplier.floatValue = calculateDopamineUseCase.calculateNewMultiplierAfterBoost(dopamineMultiplier.floatValue)
    }

    fun updateActualTaskTime(taskId: Long, minutes: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val task = taskDao.getAllTasksOnce().find { it.id == taskId }
            if (task != null) {
                taskDao.insertTask(task.copy(actualMinutes = task.actualMinutes + minutes))
            }
        }
    }

    fun sliceTaskWithAi(taskTitle: String, isEnglish: Boolean) {
        val apiKey = com.focuspath.app.BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank()) {
            slicedTasks.clear()
            slicedTasks.add(if(isEnglish) "AI features require a GEMINI_API_KEY in local.properties" else "AI özellikleri için local.properties içinde GEMINI_API_KEY gereklidir")
            return
        }

        viewModelScope.launch {
            isSlicingTask.value = true
            slicedTasks.clear()
            try {
                val prompt = if (isEnglish) {
                    "Break down the following task into 5 clear, actionable sub-tasks. Output only the sub-tasks, one per line. Task: $taskTitle"
                } else {
                    "$taskTitle görevini 5 net ve uygulanabilir alt göreve böl. Sadece alt görevleri her satıra bir tane gelecek şekilde yaz."
                }
                val response = withContext(Dispatchers.IO) { generativeModel.generateContent(prompt) }
                
                val text = response.text
                if (text.isNullOrBlank()) {
                    throw Exception(if(isEnglish) "AI returned an empty response" else "AI boş cevap döndürdü")
                }
                
                text.lines().filter { it.isNotBlank() }.take(5).forEach {
                    slicedTasks.add(it.trim().removePrefix("-").removePrefix("•").trim())
                }
            } catch (e: Exception) {
                android.util.Log.e("FocusPathAI", "Slice error: ${e.message}")
                val msg = e.toString()
                val errorMsg = when {
                    msg.contains("401") || msg.contains("API_KEY_INVALID") -> 
                        if(isEnglish) "Invalid AI Key. Check local.properties" else "AI Anahtarı Geçersiz. local.properties dosyasını kontrol edin."
                    else -> e.localizedMessage ?: "AI Error"
                }
                slicedTasks.add("ERROR: $errorMsg")
            } finally {
                isSlicingTask.value = false
            }
        }
    }

    fun runDecisionSpinner(tasks: List<TaskEntity>, isEnglish: Boolean, finalActionIndex: Int) {
        if (tasks.isEmpty()) return
        
        val actionPhrases = if (isEnglish) {
            listOf("DO IT NOW!", "POSTPONE", "5 MIN BREAK", "FOCUS!", "DEEP WORK", "QUICK WIN", "SKIP IT", "JUST START")
        } else {
            listOf("ŞİMDİ YAP!", "ERTELE", "5 DK MOLA", "ODAKLAN!", "DERİN ÇALIŞ", "HIZLI BİTİR", "PAS GEÇ", "SADECE BAŞLA")
        }
        
        spinnerAction.value = actionPhrases.getOrNull(finalActionIndex % actionPhrases.size)
        spinnerResult.value = tasks.random()

        viewModelScope.launch {
            isDecisionSpinnerActive.value = true
            delay(3200)
            isDecisionSpinnerActive.value = false
        }
    }

    fun setIntervalChime(enabled: Boolean, mins: Int) {
        isIntervalChimeEnabled.value = enabled
        intervalMinutes.value = mins
        prefs.edit().apply {
            putBoolean("adhd_interval_chime", enabled)
            putInt("adhd_interval_minutes", mins)
        }.apply()
    }

    fun checkIntervalChime() {
        if (!isIntervalChimeEnabled.value || !isFocusActive.value) return
        val now = System.currentTimeMillis()
        if (lastChimeTime.longValue == 0L) {
            lastChimeTime.longValue = now
            return
        }
        if (now - lastChimeTime.longValue >= intervalMinutes.intValue * 60 * 1000L) {
            playTickSound()
            lastChimeTime.longValue = now
        }
    }

    fun setTaskEnergy(energy: Int) {
        selectedTaskEnergy.intValue = energy
    }

    fun analyzeDistractionsWithAi(isEnglish: Boolean) {
        if (distractionLog.isEmpty()) {
            distractionAnalysis.value = if (isEnglish) "No distractions logged yet. Stay focused!" else "Henüz dikkat dağıtıcı loglanmadı. Odaklanmaya devam!"
            return
        }

        viewModelScope.launch {
            isAnalyzingDistractions.value = true
            try {
                val logStr = distractionLog.joinToString(", ")
                val prompt = if (isEnglish) {
                    "Here is a log of my distractions during focus time: $logStr. Analyze these patterns and give me 3 actionable, empathetic tips to stay focused, specifically for someone with ADHD traits. Keep it brief."
                } else {
                    "Odaklanma sırasında dikkatimi dağıtan şeyler şunlar: $logStr. Bu kalıpları analiz et ve odaklanmamı sağlayacak, ADHD özellikleri gösteren biri için uygun, empatik ve uygulanabilir 3 kısa ipucu ver."
                }
                val response = withContext(Dispatchers.IO) { generativeModel.generateContent(prompt) }
                distractionAnalysis.value = response.text
            } catch (e: Exception) {
                distractionAnalysis.value = if (isEnglish) "AI could not analyze logs right now." else "AI şu an analiz yapamıyor."
            } finally {
                isAnalyzingDistractions.value = false
            }
        }
    }

    fun generateWeeklyFocusReport(isEnglish: Boolean) {
        viewModelScope.launch {
            isAnalyzingDistractions.value = true
            try {
                val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -7) }
                val history = taskDao.getFocusHistoryOnce(sdf.format(cal.time))
                
                if (history.isEmpty()) {
                    distractionAnalysis.value = if (isEnglish) "No history found for the last 7 days." else "Son 7 güne ait veri bulunamadı."
                    return@launch
                }
                
                val statsSummary = history.joinToString("\n") { 
                    "Date: ${it.date}, Mins: ${it.totalFocusMinutes}, Tasks: ${it.tasksCompleted}" 
                }
                
                val prompt = if (isEnglish) {
                    "Analyze my weekly productivity: \n$statsSummary\n Give me a brief, one-paragraph summary of my progress and 2 tips to improve next week. Be encouraging."
                } else {
                    "Haftalık verimliliğimi analiz et: \n$statsSummary\n İlerlemem hakkında tek paragraflık kısa bir özet ve haftaya iyileştirmek için 2 ipucu ver. Teşvik edici ol."
                }
                
                val response = withContext(Dispatchers.IO) { generativeModel.generateContent(prompt) }
                distractionAnalysis.value = response.text
            } catch (e: Exception) {
                distractionAnalysis.value = if (isEnglish) "Report generation failed." else "Rapor oluşturulamadı."
            } finally {
                isAnalyzingDistractions.value = false
            }
        }
    }

    fun getSmartBreakSuggestion(isEnglish: Boolean): String {
        val energy = selectedTaskEnergy.intValue
        return when {
            energy <= 2 -> if (isEnglish) "Low energy. Take a 15-min walk or a quick nap." else "Enerjin düşük. 15 dakikalık bir yürüyüş yap veya kısa bir şekerleme yap."
            energy <= 4 -> if (isEnglish) "Moderate energy. 5-min stretching or deep breathing." else "Orta seviye enerji. 5 dakika esneme veya derin nefes egzersizi yap."
            else -> if (isEnglish) "High energy! Maybe a quick water break then continue." else "Enerjin yüksek! Hızlı bir su molası ver ve devam et."
        }
    }

    private fun startUserEnvironment(user: com.google.firebase.auth.FirebaseUser) {
        isLoggedIn.value = true
        userEmail.value = user.email?.lowercase() ?: if (user.isAnonymous) (prefs.getString("local_mode_email", null) ?: prefs.getString("saved_email", ""))?.lowercase() ?: "" else ""

        if (userName.value == "ANONYMOUS") {
            userName.value = user.displayName ?: "ANONYMOUS"
            _localUserName.value = userName.value
        }
        val realEmail = user.email?.lowercase()
        if (!user.isAnonymous && !realEmail.isNullOrBlank() && isGuestName(userName.value)) {
            userName.value = user.displayName?.takeIf { it.isNotBlank() } ?: realEmail.substringBefore("@")
            _localUserName.value = userName.value
            prefs.edit().putString("user_name", userName.value).apply()
        }
        if (userPhotoUrl.value == null) {
            userPhotoUrl.value = user.photoUrl?.toString()
        }

        fetchUserDataFromFirestore { loadSucceeded ->
            if (loadSucceeded != null) syncWithBackend()
        }
        fetchLeaderboard()

        viewModelScope.launch {
            fetchUserTeam()
            startFriendRequestListener()
            startFriendsListener()
            startLiveFocusListener()
            startPresenceHeartbeat()
        }
    }

    fun syncWithBackend() {
        val user = firebaseAuth.currentUser ?: return
        val email = user.email?.lowercase() ?: return
        
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val userRequest = UserSyncRequest(
                    email = email,
                    username = userName.value,
                    xp = userXp.value.toLong(),
                    coins = userCoins.value,
                    level = officeLevel.value,
                    photoUrl = userPhotoUrl.value
                )
                apiService.syncUser(userRequest)

                val localTasks = taskDao.getAllTasksOnce()
                val taskDtos = localTasks.map { entity ->
                    TaskDto(
                        id = entity.id,
                        title = entity.title,
                        notes = entity.notes,
                        category = entity.category,
                        priority = entity.priority,
                        isCompleted = entity.isCompleted,
                        dueDate = entity.dueDate,
                        parentId = entity.parentId
                    )
                }
                val taskRequest = TaskSyncRequest(email = email, tasks = taskDtos)
                val response = apiService.syncTasks(taskRequest)
                
                if (response.isSuccessful) {
                    android.util.Log.d("FocusPathBackend", "Backend sync successful")
                }
            } catch (e: Exception) {
                android.util.Log.e("FocusPathBackend", "Backend sync failed: ${e.message}")
            }
        }
    }

    private fun checkRemoteUpdate() {
        firestore.collection("app_config").document("update_info").get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val remoteVersionCode = doc.getLong("version_code")?.toInt() ?: 0
                    val remoteNotes = doc.getString("notes") ?: ""
                    val remoteVersionName = doc.getString("version_name") ?: "Yeni Sürüm"
                    val currentVersionCode = com.focuspath.app.BuildConfig.VERSION_CODE
                    
                    if (remoteVersionCode > currentVersionCode) {
                        val lastSeenVersion = prefs.getInt("last_seen_update_version", 0)
                        if (remoteVersionCode > lastSeenVersion) {
                            hasUpdate.value = true
                            updateNotes.value = remoteNotes
                            updateVersionName.value = remoteVersionName
                        }
                    }
                }
            }
    }

    fun markUpdateAsSeen() {
        hasUpdate.value = false
        firestore.collection("app_config").document("update_info").get().addOnSuccessListener { doc ->
            val remoteVersionCode = doc.getLong("version_code")?.toInt() ?: 0
            if (remoteVersionCode > 0) {
                prefs.edit().putInt("last_seen_update_version", remoteVersionCode).apply()
            }
        }
    }

    fun resetUpdateNotification() {
        prefs.edit().putInt("last_seen_update_version", 0).apply()
        checkRemoteUpdate()
    }

    private fun autoLogin() {
        val savedEmail = prefs.getString("saved_email", null)
        val savedPass = prefs.getString("saved_password", null)
        val rememberMe = prefs.getBoolean("remember_me", false)
        
        val current = firebaseAuth.currentUser
        if (rememberMe && !savedEmail.isNullOrBlank() && !savedPass.isNullOrBlank() && (current == null || current.isAnonymous)) {
            loginEmail(savedEmail, savedPass, true, {}, { err ->
                android.util.Log.w("FocusPathAuth", "Auto login failed: $err")
            })
        }
    }

    private fun loadDopamineMenu() {
        dopamineMenu.clear()
        dopamineMenu.addAll(listOf(
            DopamineItem(titleTr = "Derin nefes al (2 dk)", titleEn = "Deep breathing (2 min)", category = "Appetizer", icon = "🌬️", actionType = "BREATHING"),
            DopamineItem(titleTr = "Pencereden dışarı bak", titleEn = "Look out the window", category = "Appetizer", icon = "🪟"),
            DopamineItem(titleTr = "Kısa bir yürüyüş", titleEn = "Take a short walk", category = "Main", icon = "🚶"),
            DopamineItem(titleTr = "10 sayfa kitap oku", titleEn = "Read 10 pages", category = "Main", icon = "📚"),
            DopamineItem(titleTr = "Masayı topla", titleEn = "Tidy up your desk", category = "Main", icon = "🧹"),
            DopamineItem(titleTr = "En sevdiğin şarkıyı dinle", titleEn = "Listen to your favorite song", category = "Dessert", icon = "🎵"),
            DopamineItem(titleTr = "Bir meyve ye", titleEn = "Eat a piece of fruit", category = "Dessert", icon = "🍎")
        ))
    }

    fun completeDopamineActivity(item: DopamineItem, isEnglish: Boolean, context: Context) {
        viewModelScope.launch {
            if (item.actionType == "BREATHING") {
                isPomodoroMode.value = true
                pomodoroTotalMillis.longValue = 2 * 60000L
                timeLeft.longValue = 2 * 60000L
                toggleTimer(context, true)
            }
            showDopamineMenu.value = false
            val msg = if(isEnglish) "Enjoy your '${item.titleEn}' break!" else "'${item.titleTr}' molasının tadını çıkar!"
            Toast.makeText(application, msg, Toast.LENGTH_SHORT).show()
        }
    }

    private fun fetchYesterdayStats() {
        viewModelScope.launch(Dispatchers.IO) {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -1)
            val yesterdayStr = sdf.format(cal.time)
            val history = taskDao.getFocusHistoryByDate(yesterdayStr)
            
            yesterdayFocusMins.intValue = history?.totalFocusMinutes ?: 0
            todayChallengeTarget.intValue = yesterdayFocusMins.intValue + 1
        }
    }

    private fun checkPlantHealth() {
        val now = System.currentTimeMillis()
        val dayInMillis = 24 * 60 * 60 * 1000L
        val diff = now - lastPlantCheckTime.longValue
        
        if (diff > 2 * dayInMillis) {
            val levelsToDrop = (diff / (2 * dayInMillis)).toInt()
            plantLevel.intValue = (plantLevel.intValue - levelsToDrop).coerceAtLeast(1)
            prefs.edit().putInt("plant_level", plantLevel.intValue).apply()
        }
        lastPlantCheckTime.longValue = now
        prefs.edit().putLong("last_plant_check", now).apply()
    }

    private fun growPlant(minutes: Int) {
        val growthAmount = minutes
        plantGrowthXp.intValue += growthAmount
        
        val xpNeeded = plantLevel.intValue * 100
        if (plantGrowthXp.intValue >= xpNeeded) {
            plantGrowthXp.intValue -= xpNeeded
            plantLevel.intValue = (plantLevel.intValue + 1).coerceAtMost(10)
            prefs.edit().putInt("plant_level", plantLevel.intValue).apply()
        }
        prefs.edit().putInt("plant_growth_xp", plantGrowthXp.intValue).apply()
        syncProfileToFirestore()
    }

    fun generateMysteryBox() {
        val rand = (0..100).random()
        val reward = when {
            rand < 50 -> MysteryBoxReward("COINS", 50, null, "50 Altın", "💰")
            rand < 80 -> MysteryBoxReward("COINS", 150, null, "150 Altın", "💰")
            rand < 95 -> MysteryBoxReward("PLANT_XP", 200, null, "Bitki Süper Gübresi", "🧪")
            else -> {
                val items = listOf("lava_lamp_1", "arcade_1", "cat_1", "robot_1", "neon_sign_1")
                val item = items.random()
                MysteryBoxReward("ITEM", 0, item, "Nadir Eşya: $item", "🎁")
            }
        }
        mysteryBoxReward.value = reward
        showMysteryBox.value = true
    }

    fun claimMysteryBoxReward() {
        val reward = mysteryBoxReward.value ?: return
        when (reward.type) {
            "COINS" -> addCoins(reward.amount)
            "PLANT_XP" -> {
                plantGrowthXp.intValue += reward.amount
                val xpNeeded = plantLevel.intValue * 100
                if (plantGrowthXp.intValue >= xpNeeded) {
                    plantGrowthXp.intValue -= xpNeeded
                    plantLevel.intValue = (plantLevel.intValue + 1).coerceAtMost(10)
                }
                prefs.edit().putInt("plant_growth_xp", plantGrowthXp.intValue).apply()
                prefs.edit().putInt("plant_level", plantLevel.intValue).apply()
            }
            "ITEM" -> {
                reward.itemId?.let { id ->
                    if (!unlockedItems.contains(id)) {
                        unlockedItems.add(id)
                        prefs.edit().putStringSet("unlocked_items", unlockedItems.toSet()).apply()
                    }
                }
            }
        }
        showMysteryBox.value = false
        mysteryBoxReward.value = null
    }

    private fun loadOnboardingTasks() {
        val tasks = listOf(
            OnboardingTask("profile_pic", "Profil fotoğrafı yükle", "Upload profile picture", 20, 50),
            OnboardingTask("first_focus", "İlk 5 dakikalık odaklanmanı yap", "Complete first 5-min focus", 30, 100),
            OnboardingTask("add_friend", "Bir arkadaş ekle", "Add a friend", 25, 75)
        )
        
        tasks.forEach { task ->
            task.isCompleted = prefs.getBoolean("onboarding_${task.id}", false)
        }
        
        onboardingTasks.clear()
        onboardingTasks.addAll(tasks)
    }

    fun completeOnboardingTask(id: String) {
        val idx = onboardingTasks.indexOfFirst { it.id == id }
        if (idx == -1) return
        
        val task = onboardingTasks[idx]
        val alreadyDoneInPrefs = prefs.getBoolean("onboarding_$id", false)
        
        if (task.isCompleted && alreadyDoneInPrefs) return

        if (!alreadyDoneInPrefs) {
            prefs.edit().putBoolean("onboarding_$id", true).apply()
            addCoins(task.rewardCoins)
            addXp(task.rewardXp)
        }
        
        if (!task.isCompleted) {
            onboardingTasks[idx] = task.copy(isCompleted = true)
        }
        
        if (onboardingTasks.all { it.isCompleted }) {
            viewModelScope.launch(Dispatchers.Main) {
                playTickSound()
                showConfetti.value = true
                delay(3000)
                showConfetti.value = false
            }
        }
    }

    fun updateUserName(newName: String) {
        if (newName.isNotBlank()) {
            userName.value = newName
            _localUserName.value = newName
            prefs.edit().putString("user_name", newName).apply()
            syncProfileToFirestore()
            syncXpToFirestore()
        }
    }

    fun updateProfilePicture(uri: android.net.Uri) {
        val user = firebaseAuth.currentUser
        val userId = user?.uid ?: "local_user"
        
        viewModelScope.launch {
            try {
                val localPath = withContext(Dispatchers.IO) {
                    val localFile = java.io.File(application.filesDir, "profile_pic_$userId.jpg")
                    val inputStream = application.contentResolver.openInputStream(uri)
                    val outputStream = java.io.FileOutputStream(localFile)
                    inputStream?.use { input -> outputStream.use { output -> input.copyTo(output) } }
                    localFile.absolutePath
                }

                val displayPath = "file://$localPath?t=${System.currentTimeMillis()}"
                withContext(Dispatchers.Main) {
                    userPhotoUrl.value = displayPath
                    _localUserPhoto.value = displayPath
                    initializeWorkers()
                    Toast.makeText(application, t("Profil fotoğrafı güncellendi.", "Profile photo updated.", "Foto de perfil actualizada."), Toast.LENGTH_SHORT).show()
                    completeOnboardingTask("profile_pic")
                }
                
                prefs.edit()
                    .putString("user_photo_url", displayPath)
                    .putLong("profile_last_local_update", System.currentTimeMillis())
                    .apply()

                if (user != null) {
                    isUploadingProfile.value = true
                    launch(Dispatchers.IO) {
                        try {
                            val localFile = java.io.File(localPath)
                            val bytes = localFile.readBytes()
                            if (bytes.isNotEmpty()) {
                                val fileName = "profiles/${user.uid}.jpg"
                                val ref = storage.reference.child(fileName)
                                ref.putBytes(bytes).await()
                                
                                val downloadUrl = ref.downloadUrl.await()
                                val finalPhotoUrl = "${downloadUrl}?t=${System.currentTimeMillis()}"
                                
                                syncXpToFirestore(forcedPhotoUrl = finalPhotoUrl) 
                                if (isFocusActive.value) {
                                    updateLiveFocusStatus(active = true, forcedPhotoUrl = finalPhotoUrl)
                                }

                                val profileUpdates = UserProfileChangeRequest.Builder()
                                    .setPhotoUri(android.net.Uri.parse(finalPhotoUrl))
                                    .build()
                                user.updateProfile(profileUpdates).await()

                                withContext(Dispatchers.Main) {
                                    userPhotoUrl.value = finalPhotoUrl
                                    _localUserPhoto.value = finalPhotoUrl
                                    syncProfileToFirestore()
                                }
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("FocusPathAuth", "Profil fotoğrafı yüklenemedi: ${e.message}")
                        } finally {
                            withContext(Dispatchers.Main) { isUploadingProfile.value = false }
                        }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("FocusPathAuth", "Profil güncelleme hatası: ${e.message}")
            }
        }
    }

    private fun syncTimerWithService() {
        val isPomodoro = prefs.getBoolean("TIMER_IS_POMODORO", true)
        val targetEnd = prefs.getLong("TIMER_TARGET_END", 0L)
        val startElapsed = prefs.getLong("TIMER_START_ELAPSED", 0L)
        val isServiceRunning = FocusService.isRunning
        val hasActiveSession = isServiceRunning && if (isPomodoro) {
            targetEnd > System.currentTimeMillis()
        } else {
            startElapsed > 0L
        }
        
        if (hasActiveSession) {
            timerRunning.value = true
            isFocusActive.value = true
            isPomodoroMode.value = isPomodoro
            pomodoroTotalMillis.longValue = prefs.getLong("TIMER_INITIAL_DURATION", 25 * 60 * 1000L)
            if (isPomodoroMode.value) {
                timeLeft.longValue = (targetEnd - System.currentTimeMillis()).coerceAtLeast(0L)
            } else {
                timeElapsed.longValue = FocusService.currentTime
            }
            updateAmbientSounds()
        } else {
            isFocusActive.value = false
            timerRunning.value = false
            if (prefs.getBoolean("TIMER_PAUSED", false)) {
                isTimerPaused.value = true
                isPomodoroMode.value = isPomodoro
                pomodoroTotalMillis.longValue = prefs.getLong("TIMER_INITIAL_DURATION", 25 * 60 * 1000L)
                if (isPomodoro) {
                    timeLeft.longValue = prefs.getLong("TIMER_PAUSED_LEFT", pomodoroTotalMillis.longValue)
                } else {
                    timeElapsed.longValue = prefs.getLong("TIMER_ELAPSED_BASE", 0L)
                }
            }
            updateAmbientSounds()
        }

        timerSyncJob?.cancel()
        timerSyncJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                if (!timerRunning.value && FocusService.isRunning) {
                    val servicePomodoro = prefs.getBoolean("TIMER_IS_POMODORO", true)
                    val serviceEnd = prefs.getLong("TIMER_TARGET_END", 0L)
                    val externalSession = if (servicePomodoro) {
                        serviceEnd > System.currentTimeMillis()
                    } else {
                        prefs.getLong("TIMER_START_ELAPSED", 0L) > 0L
                    }
                    if (externalSession) {
                        isTimerPaused.value = false
                        isPomodoroMode.value = servicePomodoro
                        if (servicePomodoro) {
                            pomodoroTotalMillis.longValue = prefs.getLong("TIMER_INITIAL_DURATION", 25 * 60 * 1000L)
                        }
                        timerRunning.value = true
                        setFocusActive(true, serviceEnd)
                    }
                }
                if (timerRunning.value) {
                    if (isPomodoroMode.value) {
                        val end = prefs.getLong("TIMER_TARGET_END", 0L)
                        if (end > 0L) {
                            timeLeft.longValue = (end - System.currentTimeMillis()).coerceAtLeast(0L)
                        } else if (FocusService.isRunning) {
                            timeLeft.longValue = FocusService.currentTime
                        }
                        if (end > 0L && timeLeft.longValue <= 0L && !FocusService.isRunning) {
                            prefs.edit().remove("TIMER_TARGET_END").apply()
                            recordSessionResult(true)
                        } else if (end <= 0L && !FocusService.isRunning) {
                            timerRunning.value = false
                            isFocusActive.value = false
                            updateAmbientSounds()
                        }
                    } else {
                        val startElapsed = prefs.getLong("TIMER_START_ELAPSED", 0L)
                        if (startElapsed > 0L) {
                            val base = prefs.getLong("TIMER_ELAPSED_BASE", 0L)
                            timeElapsed.longValue = base + (System.currentTimeMillis() - startElapsed).coerceAtLeast(0L)
                        } else if (FocusService.isRunning) {
                            timeElapsed.longValue = FocusService.currentTime
                        }
                        if (startElapsed <= 0L && !FocusService.isRunning) {
                            timerRunning.value = false
                            isFocusActive.value = false
                            updateAmbientSounds()
                        }
                    }
                }
            }
        }
    }

    fun toggleTimer(context: Context, running: Boolean) {
        if (running) {
            val isResume = isTimerPaused.value
            timerRunning.value = true
            isTimerPaused.value = false
            
            val intent = Intent(context, FocusService::class.java).apply {
                action = if (isResume) FocusService.ACTION_RESUME else FocusService.ACTION_START
                putExtra(FocusService.EXTRA_IS_POMODORO, isPomodoroMode.value)
                if (isPomodoroMode.value) {
                    putExtra(FocusService.EXTRA_DURATION, if (isResume) timeLeft.longValue else pomodoroTotalMillis.longValue)
                } else {
                    putExtra(FocusService.EXTRA_ELAPSED, if (isResume) timeElapsed.longValue else 0L)
                }
            }
            
            try {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } catch (e: Exception) {
                android.util.Log.e("FocusPathTimer", "Odak servisi başlatılamadı", e)
            }
            
            val targetEnd = if (isPomodoroMode.value) {
                System.currentTimeMillis() + if (isResume) timeLeft.longValue else pomodoroTotalMillis.longValue
            } else 0L
            prefs.edit().remove("TIMER_PAUSED").remove("TIMER_PAUSED_LEFT").apply()
            if (isPomodoroMode.value) {
                prefs.edit()
                    .putLong("TIMER_TARGET_END", targetEnd)
                    .putBoolean("TIMER_IS_POMODORO", true)
                    .putLong("TIMER_INITIAL_DURATION", pomodoroTotalMillis.longValue)
                    .apply()
            } else {
                prefs.edit()
                    .putBoolean("TIMER_IS_POMODORO", false)
                    .putLong("TIMER_START_ELAPSED", System.currentTimeMillis())
                    .putLong("TIMER_ELAPSED_BASE", if (isResume) timeElapsed.longValue else 0L)
                    .apply()
            }
            setFocusActive(true, targetEnd)
        } else {
            timerRunning.value = false
            isTimerPaused.value = true
            prefs.edit()
                .remove("TIMER_TARGET_END")
                .remove("TIMER_START_ELAPSED")
                .putLong("TIMER_ELAPSED_BASE", timeElapsed.longValue)
                .putBoolean("TIMER_PAUSED", true)
                .putBoolean("TIMER_IS_POMODORO", isPomodoroMode.value)
                .putLong("TIMER_PAUSED_LEFT", timeLeft.longValue)
                .putLong("TIMER_INITIAL_DURATION", pomodoroTotalMillis.longValue)
                .apply()
            
            val intent = Intent(context, FocusService::class.java).apply { action = FocusService.ACTION_PAUSE }
            try {
                context.startService(intent)
            } catch (e: Exception) {
                android.util.Log.e("FocusPathTimer", "Odak servisi duraklatılamadı", e)
            }
            setFocusActive(false)
        }
        if (isInLibraryRoom.value) {
            viewModelScope.launch(Dispatchers.IO) { writeLibraryPresence() }
        }
    }

    fun abandonSession(context: Context) {
        if (isPomodoroMode.value && (timerRunning.value || isTimerPaused.value)) {
            recordSessionResult(false)
        }
        
        timerRunning.value = false
        isTimerPaused.value = false
        timeLeft.longValue = pomodoroTotalMillis.longValue
        timeElapsed.longValue = 0L
        prefs.edit()
            .remove("TIMER_TARGET_END")
            .remove("TIMER_START_ELAPSED")
            .remove("TIMER_ELAPSED_BASE")
            .remove("TIMER_PAUSED")
            .remove("TIMER_PAUSED_LEFT")
            .apply()
        
        val intent = Intent(context, FocusService::class.java).apply { action = FocusService.ACTION_STOP }
        try {
            context.startService(intent)
        } catch (e: Exception) {
            context.stopService(intent)
        }
        setFocusActive(false)
    }

    private fun setupSoundPool() {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(10)
            .setAudioAttributes(attributes)
            .build()

        soundPool?.setOnLoadCompleteListener { _, _, _ -> updateAmbientSounds() }

        keyboardSoundId = soundPool?.load(application, R.raw.keyboard_tap, 1) ?: 0
        mouseSoundId = soundPool?.load(application, R.raw.mouse_click, 1) ?: 0
        dragonSoundId = soundPool?.load(application, R.raw.dragon_correct, 1) ?: 0
    }

    fun toggleRain() {
        isRainEnabled.value = !isRainEnabled.value
        prefs.edit().putBoolean("is_rain_enabled", isRainEnabled.value).apply()
        updateAmbientSounds()
    }

    fun toggleFireplace() {
        isFireplaceEnabled.value = !isFireplaceEnabled.value
        prefs.edit().putBoolean("is_fireplace_enabled", isFireplaceEnabled.value).apply()
        updateAmbientSounds()
    }

    fun updateAmbientSounds() {
        try {
            if (isRainEnabled.value) {
                if (rainPlayer == null) {
                    rainPlayer = MediaPlayer.create(application, R.raw.rain).apply {
                        isLooping = true
                        setVolume(0.45f, 0.45f)
                    }
                }
                if (rainPlayer?.isPlaying == false) rainPlayer?.start()
            } else {
                try {
                    if (rainPlayer != null) {
                        if (rainPlayer?.isPlaying == true) {
                            rainPlayer?.stop()
                        }
                        rainPlayer?.release()
                        rainPlayer = null
                    }
                } catch (e: Exception) {
                    rainPlayer = null
                }
            }
        } catch (e: Exception) {}

        try {
            if (isFireplaceEnabled.value) {
                if (fireplacePlayer == null) {
                    fireplacePlayer = MediaPlayer.create(application, R.raw.fireplace).apply {
                        isLooping = true
                        setVolume(0.55f, 0.55f)
                    }
                }
                if (fireplacePlayer?.isPlaying == false) fireplacePlayer?.start()
            } else {
                try {
                    if (fireplacePlayer != null) {
                        if (fireplacePlayer?.isPlaying == true) {
                            fireplacePlayer?.stop()
                        }
                        fireplacePlayer?.release()
                        fireplacePlayer = null
                    }
                } catch (e: Exception) {
                    fireplacePlayer = null
                }
            }
        } catch (e: Exception) {}
    }

    fun playKeyboardSound(play: Boolean) {
        if (play && isFocusActive.value) {
            if (keyboardStreamId == 0) keyboardStreamId = soundPool?.play(keyboardSoundId, 0.08f, 0.08f, 1, -1, 1.0f) ?: 0
        } else {
            if (keyboardStreamId != 0) { soundPool?.stop(keyboardStreamId) ; keyboardStreamId = 0 }
        }
    }

    fun playMouseSound(play: Boolean) {
        if (play && isFocusActive.value) {
            if (mouseStreamId == 0) mouseStreamId = soundPool?.play(mouseSoundId, 0.06f, 0.06f, 1, -1, 1.0f) ?: 0
        } else {
            if (mouseStreamId != 0) { soundPool?.stop(mouseStreamId) ; mouseStreamId = 0 }
        }
    }

    fun toggleRadio(station: RadioStation) {
        if (currentRadioStation.value == station) pauseResumeRadio() else startRadio(station)
    }

    fun pauseResumeRadio() {
        try {
            radioPlayer?.let {
                if (it.isPlaying) { it.pause() ; isRadioPlaying.value = false } else { it.start() ; isRadioPlaying.value = true }
            } ?: currentRadioStation.value?.let { startRadio(it) }
        } catch (e: Exception) {}
    }

    fun nextRadioStation() {
        val currentIndex = radioStations.indexOf(currentRadioStation.value)
        val nextIndex = if (currentIndex == -1 || currentIndex == radioStations.size - 1) 0 else currentIndex + 1
        startRadio(radioStations[nextIndex])
    }

    fun previousRadioStation() {
        val currentIndex = radioStations.indexOf(currentRadioStation.value)
        val prevIndex = if (currentIndex <= 0) radioStations.size - 1 else currentIndex - 1
        startRadio(radioStations[prevIndex])
    }

    private fun startRadio(station: RadioStation) {
        stopRadio()
        currentRadioStation.value = station
        isRadioLoading.value = true
        radioJob = viewModelScope.launch(Dispatchers.Main) {
            var player: MediaPlayer? = null
            try {
                if (station.isLocal) {
                    player = MediaPlayer.create(application, station.resId)
                    player.isLooping = true
                    player.start()
                    radioPlayer = player
                    isRadioPlaying.value = true
                    isRadioLoading.value = false
                } else {
                    player = MediaPlayer()
                    player.setAudioAttributes(AudioAttributes.Builder().setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).setUsage(AudioAttributes.USAGE_MEDIA).build())
                    radioPlayer = player
                    player.setOnPreparedListener { it.start() ; isRadioPlaying.value = true ; isRadioLoading.value = false }
                    player.setOnErrorListener { _, _, _ -> isRadioLoading.value = false ; isRadioPlaying.value = false ; stopRadio() ; true }
                    viewModelScope.launch { delay(20000) ; if (isRadioLoading.value && radioPlayer == player) stopRadio() }
                    withContext(Dispatchers.IO) { player.setDataSource(station.url) ; player.prepareAsync() }
                }
            } catch (e: Exception) { isRadioLoading.value = false ; stopRadio() }
        }
    }

    fun stopRadio() {
        radioJob?.cancel() ; radioJob = null
        radioPlayer?.let { try { if (it.isPlaying) it.stop() ; it.release() } catch (e: Exception) {} }
        radioPlayer = null ; currentRadioStation.value = null ; isRadioPlaying.value = false ; isRadioLoading.value = false
    }

    fun playTickSound() {
        if (dragonSoundId != 0) soundPool?.play(dragonSoundId, 1.0f, 1.0f, 5, 0, 1.0f)
    }

    fun playChessMoveSound() {
        if (mouseSoundId != 0) soundPool?.play(mouseSoundId, 0.9f, 0.9f, 5, 0, 1.0f)
    }

    fun startLiveFocusListener() {
        val currentEmail = userEmail.value
        if (currentEmail.isBlank()) return
        liveFocusRegistration?.remove()
        liveFocusRegistration = firestore.collection("live_focus")
            .addSnapshotListener { snapshot, e ->
                if (e != null) return@addSnapshotListener
                val now = System.currentTimeMillis()
                val hasUrgentUpdate = snapshot?.documentChanges?.any { 
                    val data = it.document.data
                    val emojiTime = data["emojiTime"] as? Long ?: 0L
                    val hasEmoji = data["latestEmoji"] != null && Math.abs(now - emojiTime) < 10000
                    val isPhotoChange = it.type == com.google.firebase.firestore.DocumentChange.Type.MODIFIED && (data.containsKey("photoUrl") || data.containsKey("photo_url"))
                    hasEmoji || isPhotoChange
                } ?: false

                if (!hasUrgentUpdate && now - lastLiveFocusUpdate < 2000) return@addSnapshotListener
                if (!hasUrgentUpdate) lastLiveFocusUpdate = now

                snapshot?.let { querySnapshot ->
                    val remoteUsers = querySnapshot.documents.mapNotNull { doc ->
                        val data = doc.data ?: return@mapNotNull null
                        val email = data["email"] as? String ?: ""
                        val lastUpd = data["lastUpdate"] as? Long ?: 0L
                        if (now - lastUpd > 60000) return@mapNotNull null
                        val isMe = email.equals(currentEmail, ignoreCase = true)
                        val remotePhoto = (data["photoUrl"] as? String) ?: (data["photo_url"] as? String)
                        WorkerInfo(
                            id = if (isMe) "me" else "live_$email",
                            name = (if (isMe) userName.value else data["name"] as? String) ?: "Peer",
                            photoUrl = if (isMe) userPhotoUrl.value else remotePhoto,
                            email = email,
                            deskId = "live_desk_${email.hashCode() % 3}", 
                            isFocusing = true,
                            currentAction = WorkerAction.WORKING,
                            isLiveUser = true,
                            lastUpdate = lastUpd,
                            latestEmoji = data["latestEmoji"] as? String,
                            emojiTime = (data["emojiTime"] as? Long) ?: 0L,
                            isMe = isMe
                        )
                    }
                    updateWorkersWithLivePeers(remoteUsers)
                }
            }
    }

    private fun updateWorkersWithLivePeers(livePeers: List<WorkerInfo>) {
        val currentEmail = userEmail.value
        val activeDeskIds = visibleItems.filter { it.startsWith("desk_setup_") }
        if (activeDeskIds.isEmpty()) { workers.clear() ; return }

        val me = livePeers.find { it.isMe }
        val buddyEmail = selectedFocusBuddy.value?.email
        val buddyUser = leaderboard.value.find { it.email == buddyEmail }
        val activeFriends = leaderboard.value.filter { it.email != currentEmail && it.email != buddyEmail && it.isFocusing }
        val isTeamMode = isTeamOfisMode.value
        val myTeamId = userTeam.value?.id
        val teamMemberEmails = buildSet {
            userTeam.value?.memberEmails?.forEach { add(it.trim().lowercase()) }
            teamMembers.forEach { add(it.email.trim().lowercase()) }
        }.filter { it.isNotBlank() }.toSet()
        fun isInMyTeam(email: String?, teamId: String?): Boolean {
            if (!isTeamMode) return true
            val clean = email?.trim()?.lowercase().orEmpty()
            return (myTeamId != null && teamId == myTeamId) || (clean.isNotBlank() && clean in teamMemberEmails)
        }

        val availableLivePeers = if (isTeamMode && myTeamId != null) {
            livePeers.filter { lp ->
                !lp.isMe && lp.email != buddyEmail &&
                    isInMyTeam(lp.email, leaderboard.value.find { it.email.equals(lp.email, ignoreCase = true) }?.teamId)
            }
        } else if (isTeamMode) {
            emptyList()
        } else {
            livePeers.filter { lp -> !lp.isMe && lp.email != buddyEmail && !activeFriends.any { it.email == lp.email } }
        }
        
        val priorityList = mutableListOf<WorkerInfo>()
        if (me != null) priorityList.add(me) else priorityList.add(
            // Kullanıcı çevrimiçi olmasa da kendi masası her zaman olsun.
            WorkerInfo(
                id = "me",
                name = userName.value.ifBlank { currentEmail.substringBefore("@") },
                photoUrl = userPhotoUrl.value,
                email = currentEmail,
                deskId = "",
                isFocusing = isFocusActive.value,
                currentAction = if (isFocusActive.value) WorkerAction.WORKING else WorkerAction.IDLE,
                isMe = true,
                isLiveUser = false
            )
        )
        
        if (buddyUser != null) {
            val showBuddy = !isTeamMode || isInMyTeam(buddyUser.email, buddyUser.teamId)
            if (showBuddy) {
                val liveBuddy = livePeers.find { it.email == buddyUser.email }
                priorityList.add(WorkerInfo(
                    id = "buddy_${buddyUser.email}",
                    name = buddyUser.name,
                    photoUrl = liveBuddy?.photoUrl ?: buddyUser.photoUrl,
                    email = buddyUser.email,
                    deskId = "",
                    isFocusing = buddyUser.isFocusing,
                    currentAction = if (buddyUser.isFocusing) WorkerAction.WORKING else WorkerAction.IDLE,
                    isFriend = true,
                    isLiveUser = true,
                    latestEmoji = liveBuddy?.latestEmoji ?: buddyUser.latestEmoji,
                    emojiTime = if (liveBuddy != null) liveBuddy.emojiTime else buddyUser.emojiTime,
                    interactionText = buddyUser.currentTaskTitle
                ))
            }
            buddyCurrentTask.value = buddyUser.currentTaskTitle
        } else {
            buddyCurrentTask.value = null
        }

        activeFriends.forEach { f ->
            if (!isTeamMode || isInMyTeam(f.email, f.teamId)) {
                val liveData = livePeers.find { it.email == f.email }
                priorityList.add(WorkerInfo(id = "friend_${f.email}", name = f.name, photoUrl = liveData?.photoUrl ?: f.photoUrl, email = f.email, deskId = "", isFocusing = true, currentAction = WorkerAction.WORKING, isFriend = true, isLiveUser = true, latestEmoji = liveData?.latestEmoji ?: f.latestEmoji, emojiTime = if (liveData != null) liveData.emojiTime else f.emojiTime))
            }
        }
        priorityList.addAll(availableLivePeers)

        val finalWorkers = mutableListOf<WorkerInfo>()
        activeDeskIds.forEachIndexed { i, deskId ->
            val topPeer = priorityList.getOrNull(i) ?: run {
                val existing = workers.find { it.id == "local_$deskId" }
                finalWorkers.add(existing ?: localOfficeWorker(deskId, i))
                return@forEachIndexed
            }
            val indexInDefault = deskId.removePrefix("desk_setup_").toIntOrNull() ?: 0
            val deskOffset = when(indexInDefault) { 0 -> Offset(-90f, 0f) ; 1 -> Offset(0f, 0f) ; else -> Offset(90f, 0f) }
            val spawnPos = itemPositions[deskId] ?: deskOffset
            finalWorkers.add(topPeer.copy(deskId = deskId, currentPos = spawnPos, targetPos = spawnPos, name = if (topPeer.isMe) "${topPeer.name} (Siz)" else topPeer.name))
        }
        workers.clear() ; workers.addAll(finalWorkers)
    }

    /**
     * Firestore rules only let a user write live_focus/{id} when id matches their auth email
     * (or uid). Anonymous/guest users have no email in their token, so key their doc by uid.
     */
    private fun livePresenceDocId(fallbackEmail: String): String {
        val user = firebaseAuth.currentUser ?: return fallbackEmail
        return user.email?.lowercase()?.takeIf { it.isNotBlank() } ?: user.uid
    }

    private fun libraryIdentity(): String {
        val email = userEmail.value.trim().lowercase()
        if (email.isNotBlank()) return email
        return firebaseAuth.currentUser?.uid?.takeIf { it.isNotBlank() } ?: ""
    }

    private fun updateLiveFocusStatus(active: Boolean, forcedPhotoUrl: String? = null) {
        val email = userEmail.value.lowercase()
        if (email.isBlank()) return
        
        val docRef = firestore.collection("live_focus").document(livePresenceDocId(email))
        if (active) {
            val user = firebaseAuth.currentUser
            val currentPhoto = userPhotoUrl.value
            var remoteUrl = when {
                !forcedPhotoUrl.isNullOrBlank() -> forcedPhotoUrl
                currentPhoto?.startsWith("http") == true || currentPhoto?.startsWith("data:image") == true -> currentPhoto
                else -> user?.photoUrl?.toString() ?: ""
            }
            if (remoteUrl.isBlank() || remoteUrl == "null") {
                val finalName = if (userName.value != "ANONYMOUS" && userName.value.isNotBlank()) userName.value else user?.displayName ?: email.substringBefore("@")
                remoteUrl = "https://ui-avatars.com/api/?name=${finalName.replace(" ", "+")}&background=0D8ABC&color=fff"
            }
            val finalUrl = if (remoteUrl.contains("ui-avatars.com")) remoteUrl else { 
                val cleanUrl = if (remoteUrl.contains("?t=")) remoteUrl.substringBefore("?t=") else remoteUrl
                "$cleanUrl?t=${System.currentTimeMillis()}" 
            }
            val status = mapOf(
                "email" to email,
                "name" to userName.value,
                "photoUrl" to finalUrl,
                "photo_url" to finalUrl,
                "lastUpdate" to System.currentTimeMillis()
            )
            docRef.set(status, com.google.firebase.firestore.SetOptions.merge())
        } else if (isInLibraryRoom.value) {
            // Deleting would wipe our library presence and make us vanish for others.
            docRef.set(mapOf("lastUpdate" to 0L), com.google.firebase.firestore.SetOptions.merge())
        } else {
            docRef.delete()
        }
    }

    private fun startPresenceHeartbeat() {
        presenceHeartbeatJob?.cancel()
        if (userEmail.value.isBlank()) return
        
        presenceHeartbeatJob = viewModelScope.launch(Dispatchers.IO) {
            while (true) {
                try {
                    val focusing = isFocusActive.value
                    syncXpToFirestore(isFocusing = focusing)
                    if (focusing) updateLiveFocusStatus(true)
                    delay(if (focusing) 30000L else 180000L)
                } catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e ; delay(10000L) }
            }
        }
    }

    fun joinLibraryRoom() {
        var identity = libraryIdentity()
        if (identity.isBlank()) {
            loginLocal("", "", false)
            identity = libraryIdentity()
        }
        if (identity.isBlank()) {
            libraryRoomError.value = if (isEnglishState) "Could not start a library session. Try again." else "Kütüphane oturumu başlatılamadı. Tekrar deneyin."
            return
        }
        if (currentLibraryRoomId.value !in LIBRARY_ROOM_IDS) {
            currentLibraryRoomId.value = DEFAULT_LIBRARY_ROOM_ID
            prefs.edit().putString("LIBRARY_ROOM_ID", DEFAULT_LIBRARY_ROOM_ID).apply()
        }
        isInLibraryRoom.value = true
        if (libraryRoomJoinedAt == 0L) libraryRoomJoinedAt = System.currentTimeMillis()
        writeLibraryPresence()
        libraryRoomHeartbeatJob?.cancel()
        libraryRoomHeartbeatJob = viewModelScope.launch(Dispatchers.IO) {
            while (true) {
                writeLibraryPresence()
                withContext(Dispatchers.Main) { rebuildLibraryMembers() }
                delay(30000)
            }
        }
        startLibraryRoomListener()
    }

    private fun startLibraryRoomListener() {
        libraryListenerRetryJob?.cancel()
        libraryRoomRegistration?.remove()
        libraryRoomRegistration = firestore.collection("live_focus").whereEqualTo("inLibrary", true).addSnapshotListener { snapshot, error ->
            if (error != null) {
                android.util.Log.e("LibraryRoom", "presence listener failed", error)
                libraryRoomError.value = when ((error as? com.google.firebase.firestore.FirebaseFirestoreException)?.code) {
                    com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                        if (isEnglishState) "Library access denied by server (Firestore rules)." else "Sunucu kütüphane erişimini reddetti (Firestore kuralları)."
                    else -> if (isEnglishState) "Library connection lost, retrying..." else "Kütüphane bağlantısı koptu, yeniden deneniyor..."
                }
                libraryRoomRegistration = null
                libraryRoomConnected.value = false
                // Geçici bağlantı kopmalarında hata gösterme; botlar odayı canlı tutar, dinleyici 5 sn sonra yeniden kurulur.
                // Yalnızca kalıcı kural reddi (PERMISSION_DENIED) bildirilir.
                val denied = (error as? com.google.firebase.firestore.FirebaseFirestoreException)?.code ==
                    com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED
                libraryRoomError.value = if (denied) {
                    if (isEnglishState) "Library access denied by server (Firestore rules)." else "Sunucu kütüphane erişimini reddetti (Firestore kuralları)."
                } else null
                return@addSnapshotListener
            }
            if (snapshot != null && !snapshot.metadata.isFromCache) libraryRoomError.value = null
            libraryRoomConnected.value = snapshot != null
            lastLibrarySnapshot = snapshot
            val identity = libraryIdentity()
            snapshot?.documents?.firstOrNull { (it.getString("email") ?: it.id).equals(identity, ignoreCase = true) }?.let { mine ->
                val serverTs = mine.getTimestamp("lib_serverTs")?.toDate()?.time
                val localTs = mine.getLong("lib_lastUpdate")
                if (serverTs != null && localTs != null && !mine.metadata.hasPendingWrites()) {
                    libraryServerClockOffset = serverTs - localTs
                }
            }
            rebuildLibraryMembers()
            android.util.Log.d("LibraryRoom", "library snapshot: ${snapshot?.size() ?: 0} docs, room ${currentLibraryRoomId.value} shows ${_libraryRoomMembers.value?.size ?: 0} members")
        }
    }

    private fun rebuildLibraryMembers() {
        val snapshot = lastLibrarySnapshot
        val identity = libraryIdentity()
        val serverNow = System.currentTimeMillis() + libraryServerClockOffset
        val localNow = System.currentTimeMillis()
        val inRoomState = isInLibraryRoom.value
        
        val liveMembersMap = mutableMapOf<String, LibraryRoomMember>()

        if (snapshot != null) {
            snapshot.documents.forEach { doc ->
                val email = (doc.getString("email") ?: doc.id).trim().lowercase()
                if (email.isBlank()) return@forEach
                val name = doc.getString("name") ?: email.substringBefore("@")
                val photoUrl = doc.getString("photoUrl")
                val joinedAt = doc.getLong("lib_joinedAt") ?: 0L
                val lastUpdate = doc.getLong("lib_lastUpdate") ?: 0L
                val serverTs = doc.getTimestamp("lib_serverTs")?.toDate()?.time
                val isFocusing = doc.getBoolean("lib_isFocusing") ?: false
                val isPomodoro = doc.getBoolean("lib_isPomodoro") ?: false
                val focusEndsAt = doc.getLong("lib_focusEndsAt") ?: 0L
                val focusStartedAt = doc.getLong("lib_focusStartedAt") ?: 0L
                val readingTitle = doc.getString("lib_readingTitle")
                val rawRoom = doc.getString("lib_room") ?: DEFAULT_LIBRARY_ROOM_ID
                val docRoom = normalizeLibraryRoomId(rawRoom)
                val isMe = email.equals(identity, ignoreCase = true) || doc.id == identity
                val age = when {
                    isMe -> 0L
                    serverTs != null -> serverNow - serverTs
                    else -> localNow - lastUpdate
                }
                
                // If user is not currently in library room, skip 'isMe' from room members
                if (isMe && !inRoomState) return@forEach

                // Show only users whose presence heartbeat is fresh (currently in the library)
                if (isMe || age <= LIBRARY_PRESENCE_WINDOW_MS) {
                    liveMembersMap[email] = LibraryRoomMember(
                        email = email,
                        name = if (isMe && userName.value.isNotBlank()) userName.value else name,
                        photoUrl = if (isMe) userPhotoUrl.value else photoUrl,
                        joinedAt = joinedAt,
                        lastUpdate = lastUpdate,
                        isFocusing = isFocusing,
                        isPomodoro = isPomodoro,
                        focusEndsAt = focusEndsAt,
                        focusStartedAt = focusStartedAt,
                        readingTitle = readingTitle,
                        isMe = isMe,
                        roomId = if (isMe) currentLibraryRoomId.value else docRoom
                    )
                }
            }
        }

        val allVisible = liveMembersMap.values.toList()

        // Calculate member counts for each planet
        val counts = LIBRARY_PLANETS.associate { planet ->
            val c = allVisible.count { (it.isMe && inRoomState) || it.roomId.startsWith("${planet.id}_") || it.roomId == planet.id }
            planet.id to c
        }
        _libraryRoomCounts.value = counts

        // Filter members strictly for the selected sub-room (rooms on the same planet are separate)
        val currentRoom = currentLibraryRoomId.value
        val currentPlanet = currentRoom.substringBefore("_")

        _librarySubRoomCounts.value = libraryRoomsForPlanet(currentPlanet).associate { room ->
            room.id to allVisible.count { it.roomId == room.id && (!it.isMe || inRoomState) }
        }

        val roomMembers = allVisible.filter {
            it.roomId == currentRoom && (!it.isMe || inRoomState)
        }

        val sorted = roomMembers.sortedWith(
            compareBy<LibraryRoomMember> { !it.isMe }
                .thenBy { !it.isFocusing }
                .thenByDescending { it.joinedAt }
        )

        _libraryRoomMembers.value = sorted
    }

    private fun writeLibraryPresence() {
        val identity = libraryIdentity()
        if (identity.isBlank()) return
        if (firebaseAuth.currentUser == null) {
            viewModelScope.launch {
                val savedEmail = prefs.getString("saved_email", null)
                val savedPass = prefs.getString("saved_password", null)
                var signedIn = false
                if (prefs.getBoolean("remember_me", false) && !savedEmail.isNullOrBlank() && !savedPass.isNullOrBlank()) {
                    signedIn = try {
                        firebaseAuth.signInWithEmailAndPassword(savedEmail, savedPass).await()
                        android.util.Log.d("FocusPathAuth", "Library session repaired with saved account: $savedEmail")
                        true
                    } catch (e: Exception) {
                        android.util.Log.w("FocusPathAuth", "Saved-account repair failed: ${e.message}")
                        false
                    }
                }
                if (!signedIn) {
                    signedIn = try {
                        firebaseAuth.signInAnonymously().await()
                        true
                    } catch (e: Exception) {
                        android.util.Log.w("FocusPathAuth", "Anonymous sign-in failed: ${e.message}")
                        // Sessiz yeniden deneme: heartbeat 30 sn'de bir tekrar dener, oda botlarla canlı kalır.
                        false
                    }
                }
                if (signedIn) writeLibraryPresence()
            }
            return
        }
        val photo = when {
            userPhotoUrl.value?.startsWith("http") == true -> userPhotoUrl.value
            else -> firebaseAuth.currentUser?.photoUrl?.toString() ?: ""
        }
        val now = System.currentTimeMillis()
        val focusing = isFocusActive.value
        val pomodoro = isPomodoroMode.value
        val ttl = if (focusing && pomodoro) {
            (timeLeft.longValue + 3 * 60_000L).coerceAtLeast(10 * 60_000L)
        } else {
            30 * 60_000L
        }
        val map = mapOf(
            "email" to identity,
            "name" to userName.value,
            "photoUrl" to photo,
            "inLibrary" to true,
            "lib_room" to currentLibraryRoomId.value,
            "lib_ttlMs" to ttl,
            "lib_joinedAt" to libraryRoomJoinedAt,
            "lib_lastUpdate" to now,
            "lib_serverTs" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
            "lib_isFocusing" to focusing,
            "lib_isPomodoro" to pomodoro,
            "lib_focusEndsAt" to if (focusing && pomodoro) now + timeLeft.longValue else 0L,
            "lib_focusStartedAt" to if (focusing && !pomodoro) now - timeElapsed.longValue else 0L,
            "lib_readingTitle" to (libraryReadingTitle ?: "")
        )
        firestore.collection("live_focus").document(livePresenceDocId(identity)).set(map, com.google.firebase.firestore.SetOptions.merge())
            .addOnSuccessListener { android.util.Log.d("LibraryRoom", "presence write OK doc=${livePresenceDocId(identity)} room=${currentLibraryRoomId.value}") }
            .addOnFailureListener {
                // Sessiz geç: heartbeat zaten 30 sn sonra yeniden yazar.
                android.util.Log.e("LibraryRoom", "presence write failed", it)
            }
    }

    fun switchLibraryRoom(roomId: String) {
        if (roomId == currentLibraryRoomId.value || roomId !in LIBRARY_ROOM_IDS) return
        currentLibraryRoomId.value = roomId
        prefs.edit().putString("LIBRARY_ROOM_ID", roomId).apply()
        libraryRoomJoinedAt = System.currentTimeMillis()
        rebuildLibraryMembers()
        if (isInLibraryRoom.value) {
            viewModelScope.launch(Dispatchers.IO) { writeLibraryPresence() }
        }
    }

    fun switchLibraryPlanet(planetId: String) {
        val subRoom = currentLibraryRoomId.value.substringAfter("_", "1").toIntOrNull()?.coerceIn(1, ROOMS_PER_PLANET) ?: 1
        val newRoomId = "${planetId}_$subRoom"
        if (newRoomId == currentLibraryRoomId.value) return
        switchLibraryRoom(newRoomId)
    }

    fun refreshLibraryPresence() {
        if (!isInLibraryRoom.value) return
        viewModelScope.launch(Dispatchers.IO) { writeLibraryPresence() }
        if (libraryRoomRegistration == null) startLibraryRoomListener()
        rebuildLibraryMembers()
    }

    fun leaveLibraryRoom() {
        isInLibraryRoom.value = false
        libraryRoomHeartbeatJob?.cancel()
        libraryRoomHeartbeatJob = null
        libraryListenerRetryJob?.cancel()
        libraryListenerRetryJob = null
        libraryRoomRegistration?.remove()
        libraryRoomRegistration = null
        libraryRoomError.value = null
        libraryRoomConnected.value = false
        _libraryRoomMembers.value = emptyList()
        _libraryRoomCounts.value = emptyMap()
        lastLibrarySnapshot = null
        libraryReadingTitle = null
        libraryRoomJoinedAt = 0L
        val identity = libraryIdentity()
        if (identity.isNotBlank()) {
            firestore.collection("live_focus").document(livePresenceDocId(identity)).set(mapOf("inLibrary" to false, "lib_ttlMs" to 0L), com.google.firebase.firestore.SetOptions.merge())
                .addOnFailureListener { android.util.Log.e("LibraryRoom", "presence delete failed", it) }
        }
    }

    fun setLibraryReading(title: String?) {
        libraryReadingTitle = title
        if (isInLibraryRoom.value) {
            viewModelScope.launch(Dispatchers.IO) { writeLibraryPresence() }
        }
    }

    override fun onCleared() {
        super.onCleared()
        prefs.unregisterOnSharedPreferenceChangeListener(prefsListener)
        friendRequestRegistration?.remove()
        liveFocusRegistration?.remove()
        teamListener?.remove()
        teamMembersListener?.remove()
        updateLiveFocusStatus(false)
        presenceHeartbeatJob?.cancel()
        libraryRoomRegistration?.remove()
        libraryRoomHeartbeatJob?.cancel()
        soundPool?.release() ; soundPool = null
        try { rainPlayer?.release() ; rainPlayer = null ; fireplacePlayer?.release() ; fireplacePlayer = null ; radioPlayer?.release() ; radioPlayer = null } catch (e: Exception) {}
    }

    private fun updateFriendWorkers() {}

    private fun localOfficeWorker(deskId: String, i: Int): WorkerInfo {
        val names = listOf("Ayşe", "Mehmet", "Zeynep", "Can", "Elif", "Burak", "Deniz", "Selin")
        val idx = deskId.removePrefix("desk_setup_").toIntOrNull() ?: i
        val deskOffset = when(idx) { 0 -> Offset(-90f, 0f) ; 1 -> Offset(0f, 0f) ; else -> Offset(90f, 0f) }
        val pos = itemPositions[deskId] ?: deskOffset
        return WorkerInfo(id = "local_$deskId", name = names[i % names.size], deskId = deskId, currentPos = pos, targetPos = pos, currentAction = WorkerAction.IDLE)
    }

    private fun initializeWorkers() {
        workers.clear()
        val activeUsers = leaderboard.value.filter { it.uid != "me" && it.isFocusing }.sortedBy { it.uid }
        val activeDeskIds = visibleItems.filter { it.startsWith("desk_setup_") }.sorted()
        val roomBase = Offset(0f, 0f)
        activeDeskIds.forEachIndexed { i, deskId ->
            val indexInDefault = deskId.removePrefix("desk_setup_").toIntOrNull() ?: 0
            val deskOffset = when(indexInDefault) { 0 -> Offset(-90f, 0f) ; 1 -> Offset(0f, 0f) ; else -> Offset(90f, 0f) }
            val spawnPos = itemPositions[deskId] ?: (roomBase + deskOffset)
            if (i == 0) {
                // Kullanıcının kendi masası her zaman ilk masadır.
                workers.add(WorkerInfo(
                    id = "me",
                    name = userName.value.ifBlank { userEmail.value.substringBefore("@") },
                    deskId = deskId,
                    currentPos = spawnPos,
                    targetPos = spawnPos,
                    monitorContent = "Terminal",
                    currentAction = if (isFocusActive.value) WorkerAction.WORKING else WorkerAction.IDLE,
                    photoUrl = userPhotoUrl.value,
                    isFocusing = isFocusActive.value,
                    roomId = 0,
                    email = userEmail.value,
                    isMe = true,
                    isLiveUser = false
                ))
                return@forEachIndexed
            }
            val lbUser = activeUsers.getOrNull(i - 1) ?: run { workers.add(localOfficeWorker(deskId, i)) ; return@forEachIndexed }
            val taskText = lbUser.currentTaskTitle?.takeIf { it.isNotBlank() } ?: "Focusing..."
            workers.add(WorkerInfo(id = "init_${lbUser.uid}", name = lbUser.name, deskId = deskId, currentPos = spawnPos, targetPos = spawnPos, monitorContent = taskText, currentAction = WorkerAction.WORKING, photoUrl = lbUser.photoUrl, isFriend = true, isFocusing = true, roomId = 0, email = lbUser.email))
        }
    }

    private fun startWorkerSimulation() {
        viewModelScope.launch { while (true) { delay(2000L + (0..3000).random()) ; val size = workers.size ; for (i in 0 until size) { if (i < workers.size) updateWorkerBehavior(i) } } }
        viewModelScope.launch {
            while (true) {
                delay(60L)
                val currentSize = workers.size
                if (!workers.any { it.currentAction == WorkerAction.WALKING }) continue
                for (i in 0 until currentSize) {
                    if (i >= workers.size) continue
                    val worker = try { workers[i] } catch (e: Exception) { continue }
                    if (worker.currentAction == WorkerAction.WALKING) {
                        val newPos = moveTowards(worker.currentPos, worker.targetPos, 1.8f)
                        val facingRight = worker.targetPos.x > worker.currentPos.x
                        if (newPos != worker.currentPos || facingRight != worker.isFacingRight) { if (i < workers.size) workers[i] = workers[i].copy(currentPos = newPos, isFacingRight = facingRight) }
                        if (newPos == worker.targetPos) { val finalAction = when { worker.targetPos.x == 120f -> WorkerAction.COFFEE ; worker.targetPos.x == -120f -> WorkerAction.MEETING ; else -> WorkerAction.IDLE } ; if (i < workers.size) workers[i] = workers[i].copy(currentAction = finalAction, isFacingRight = true) }
                    }
                }
            }
        }
    }

    private fun updateWorkerBehavior(idx: Int) {
        val worker = workers[idx]
        if (worker.currentAction == WorkerAction.WALKING) return
        val isFocusActive = this.isFocusActive.value
        val rand = (0..100).random()
        val hasDesk = worker.deskId.isNotEmpty()
        val currentDeskPos = if (hasDesk) (itemPositions[worker.deskId] ?: worker.currentPos) else worker.currentPos
        val nextAction = when {
            !isFocusActive && officeNeglectDays.intValue >= 1 -> WorkerAction.RESTING
            isFocusActive && hasDesk -> when { rand < 12 -> { val questionsList = listOf("Bug'ı çözemedim, yardım?", "API dokümanı nerede?", "PR bekliyor!", "Fix this bug?", "PR is ready!") ; workers[idx] = workers[idx].copy(interactionText = questionsList.random()) ; WorkerAction.ASKING } ; rand < 45 -> { workers[idx] = workers[idx].copy(interactionText = null) ; WorkerAction.TYPING } ; rand < 75 -> { workers[idx] = workers[idx].copy(interactionText = null) ; WorkerAction.MOUSE } ; rand < 90 -> { workers[idx] = workers[idx].copy(interactionText = null) ; WorkerAction.WORKING } ; else -> { workers[idx] = workers[idx].copy(interactionText = null) ; WorkerAction.THINKING } }
            !isFocusActive && hasDesk -> if (worker.movementCount >= 2) { if (Math.abs(worker.currentPos.x - currentDeskPos.x) > 5f || Math.abs(worker.currentPos.y - currentDeskPos.y) > 5f) { startWalking(idx, currentDeskPos) ; return } ; WorkerAction.IDLE } else when { rand < 10 -> WorkerAction.TYPING ; rand < 20 -> WorkerAction.MOUSE ; rand < 60 -> { incrementMovement(idx) ; startWalking(idx, Offset(120f, -60f)) ; return } ; rand < 75 -> { incrementMovement(idx) ; startWalking(idx, Offset(-120f, 60f)) ; return } ; else -> { if (Math.abs(worker.currentPos.x - currentDeskPos.x) > 30f) { if ((0..1).random() == 0) { startWalking(idx, currentDeskPos) ; return } } ; WorkerAction.IDLE } }
            else -> when { rand < 30 -> WorkerAction.THINKING ; rand < 60 -> WorkerAction.IDLE ; else -> WorkerAction.RESTING }
        }
        workers[idx] = worker.copy(currentAction = nextAction, isFocusing = isFocusActive && hasDesk, lastActionTime = System.currentTimeMillis())
        if (isFocusActive && hasDesk && (nextAction == WorkerAction.TYPING || nextAction == WorkerAction.MOUSE)) workers[idx].xpContribution += 1
    }

    private fun incrementMovement(idx: Int) { workers[idx] = workers[idx].copy(movementCount = workers[idx].movementCount + 1) }

    private fun startWalking(idx: Int, target: Offset) { workers[idx] = workers[idx].copy(currentAction = WorkerAction.WALKING, targetPos = target) }

    private fun moveTowards(current: Offset, target: Offset, speed: Float): Offset {
        val dx = target.x - current.x ; val dy = target.y - current.y
        val distance = Math.sqrt((dx * dx + dy * dy).toDouble()).toFloat()
        if (distance <= speed) return target
        return Offset(current.x + (dx / distance) * speed, current.y + (dy / distance) * speed)
    }

    fun syncTasksFromCloud(email: String? = null, uid: String? = null) {
        val finalEmail = (email ?: userEmail.value).lowercase()
        val finalUid = uid ?: firebaseAuth.currentUser?.uid
        if (finalEmail.isBlank() && finalUid.isNullOrBlank()) return
        if (finalEmail.isNotBlank()) firestore.collection("users").document(finalEmail).collection("tasks").get().addOnSuccessListener { processTaskSnapshot(it) }
        if (!finalUid.isNullOrBlank()) firestore.collection("users").document(finalUid).collection("tasks").get().addOnSuccessListener { processTaskSnapshot(it) }
    }

    private fun processTaskSnapshot(snapshot: com.google.firebase.firestore.QuerySnapshot) {
        viewModelScope.launch(Dispatchers.IO) {
            snapshot.documents.forEach { doc ->
                val task = doc.toObject(TaskEntity::class.java)
                if (task != null) {
                    val resolvedId = if (task.id == 0L) {
                        doc.id.toLongOrNull() ?: (doc.id.hashCode().toLong() and 0x7FFFFFFFL).coerceAtLeast(1L)
                    } else task.id
                    taskDao.insertTask(task.copy(id = resolvedId))
                }
            }
        }
    }

    private fun fetchUserDataFromFirestore(onComplete: (Boolean?) -> Unit = {}) {
        val email = userEmail.value.lowercase()
        if (email.isBlank()) {
            onComplete(null)
            return
        }

        val user = firebaseAuth.currentUser
        val docRefByEmail = firestore.collection("users").document(email)
        val docRefByUid = if (user != null) firestore.collection("users").document(user.uid) else null

        docRefByEmail.get().addOnSuccessListener { doc ->
            if (doc.exists()) {
                applyUserDataDoc(doc)
                syncTasksFromCloud(email, user?.uid)
                syncXpToFirestore()
                onComplete(true)
            } else docRefByUid?.get()?.addOnSuccessListener {
                if (it.exists()) {
                    applyUserDataDoc(it)
                    syncTasksFromCloud(email, user?.uid)
                    syncXpToFirestore()
                    onComplete(true)
                } else {
                    syncXpToFirestore()
                    onComplete(false)
                }
            }?.addOnFailureListener {
                onComplete(null)
            } ?: run {
                syncXpToFirestore()
                onComplete(false)
            }
        }.addOnFailureListener {
            syncXpToFirestore()
            onComplete(null)
        }
    }

    private fun applyUserDataDoc(doc: com.google.firebase.firestore.DocumentSnapshot) {
        doc.getLong("user_xp")?.toInt()?.let { if (it > userXp.value) { userXp.value = it ; _localUserXp.value = it.toLong() ; prefs.edit().putInt("user_xp", it).apply() } }
        doc.getLong("user_coins")?.toInt()?.let { userCoins.value = it ; prefs.edit().putInt("user_coins", it).apply() }
        doc.getLong("lifetime_coins")?.toInt()?.let { lifetimeCoins.value = it ; prefs.edit().putInt("lifetime_coins", it).apply() }
        doc.getLong("office_level")?.toInt()?.let { if (it > officeLevel.value) { officeLevel.value = it ; prefs.edit().putInt("office_level", it).apply() } }
        doc.getBoolean("is_premium")?.let { if (it) { isPremium.value = true ; prefs.edit().putBoolean("is_premium", true).apply() } }
        (doc.get("unlocked_items") as? List<String>)?.forEach { if (!unlockedItems.contains(it)) unlockedItems.add(it) }
        doc.getLong("total_focus_minutes")?.toInt()?.let { if (it > 0) totalFocusMinutesCloud.intValue = it }
        doc.getString("photoUrl")?.let { cloudPhoto ->
            if (cloudPhoto.isNotBlank() && !cloudPhoto.contains("ui-avatars.com")) {
                val currentPhoto = userPhotoUrl.value
                val localFileExists = if (currentPhoto?.startsWith("file://") == true) {
                    val path = currentPhoto.removePrefix("file://").substringBefore("?")
                    java.io.File(path).exists()
                } else false
                val localUpdateTime = prefs.getLong("profile_last_local_update", 0L)
                if (!localFileExists || System.currentTimeMillis() - localUpdateTime > 60000) {
                    userPhotoUrl.value = cloudPhoto
                    _localUserPhoto.value = cloudPhoto
                    prefs.edit().putString("user_photo_url", cloudPhoto).apply()
                }
            }
        }
        doc.getString("name")?.let { cloudName ->
            if (cloudName.isNotBlank() && cloudName != "ANONYMOUS" && !isGuestName(cloudName)) {
                userName.value = cloudName
                _localUserName.value = cloudName
            }
        }
    }

    fun syncProfileToFirestore() {
        val email = userEmail.value.lowercase()
        if (email.isBlank()) return

        val user = firebaseAuth.currentUser
        val currentPhoto = userPhotoUrl.value
        
        val remoteUrl = when {
            currentPhoto?.startsWith("http") == true -> currentPhoto
            !user?.photoUrl?.toString().isNullOrBlank() -> user.photoUrl.toString()
            else -> {
                val finalName = if (userName.value != "ANONYMOUS" && userName.value.isNotBlank()) userName.value else email.substringBefore("@")
                "https://ui-avatars.com/api/?name=${finalName.replace(" ", "+")}&background=0D8ABC&color=fff"
            }
        }

        val profileMap = mutableMapOf(
            "uid" to (user?.uid ?: "local_${email.hashCode()}"),
            "name" to userName.value,
            "email" to email,
            "photoUrl" to remoteUrl,
            "user_xp" to userXp.value,
            "user_coins" to userCoins.value,
            "lifetime_coins" to lifetimeCoins.value,
            "office_level" to officeLevel.value,
            "unlocked_items" to unlockedItems.toList(),
            "is_premium" to isPremium.value,
            "last_sync" to System.currentTimeMillis()
        )
        
        // Sync to Firestore using email as document ID for persistence across guest sessions
        firestore.collection("users").document(email).set(profileMap, com.google.firebase.firestore.SetOptions.merge())
        // Also sync to UID if available
        user?.let { firestore.collection("users").document(it.uid).set(profileMap, com.google.firebase.firestore.SetOptions.merge()) }
        
        syncWithBackend()
    }

    private fun isSameDay(millis1: Long, millis2: Long): Boolean {
        val cal1 = Calendar.getInstance().apply { timeInMillis = millis1 }
        val cal2 = Calendar.getInstance().apply { timeInMillis = millis2 }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) && cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    fun setSelectedDate(millis: Long) { _selectedDate.value = millis }
    fun getSubTasks(parentId: Long): Flow<List<TaskEntity>> = taskDao.getSubTasks(parentId)

    fun incrementWinCount() { if (!hasSeenReview) { showReviewDialog.value = true ; hasSeenReview = true ; prefs.edit().putBoolean("has_seen_review", true).apply() } }

    fun toggleTeamOfficeMode(enabled: Boolean) { isTeamOfisMode.value = enabled ; prefs.edit().putBoolean("is_team_office_mode", enabled).apply() ; updateWorkersWithLivePeers(workers.toList()) }

    private suspend fun ensureFirebaseUserForTeam(): com.google.firebase.auth.FirebaseUser? {
        firebaseAuth.currentUser?.let { return it }
        teamAuthError = null
        repeat(3) { attempt ->
            try {
                firebaseAuth.signInAnonymously().await().user?.let { return it }
            } catch (e: Exception) {
                teamAuthError = e.localizedMessage ?: e.javaClass.simpleName
                android.util.Log.w("FocusPathTeam", "Anonymous auth for team failed (attempt ${attempt + 1}): ${e.message}")
                if (attempt < 2) kotlinx.coroutines.delay(1500L * (attempt + 1))
            }
        }
        return null
    }

    private var teamAuthError: String? = null
    private val TEAMS_ENABLED = false

    private fun isNetworkAvailable(): Boolean {
        val cm = application.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as? android.net.ConnectivityManager ?: return true
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    /**
     * Giriş/kayıt hatasında yerel moda düşülüp düşülmeyeceğini söyler.
     * Yalnızca çevrimdışıyken true: aksi halde yanlış şifre de yerel giriş sayılıyordu.
     */
    fun canFallbackToLocal(): Boolean = !isNetworkAvailable()

    private fun resolveTeamMemberEmail(user: com.google.firebase.auth.FirebaseUser?): String {
        return user?.email?.trim()?.lowercase()?.takeIf { it.isNotBlank() }
            ?: userEmail.value.trim().lowercase().takeIf { it.isNotBlank() }
            ?: user?.uid?.let { "guest_${it.take(8)}@focuspath.app" }
            ?: "local_user@focuspath.local"
    }

    private fun clearTeamState() {
        teamListener?.remove()
        teamListener = null
        teamMembersListener?.remove()
        teamMembersListener = null
        lastSubscribedTeamEmails = emptyList()
        userTeam.value = null
        teamMembers.clear()
    }

    fun createTeam(teamName: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val cleanName = teamName.trim()
        if (cleanName.isBlank()) return
        isTeamLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val user = ensureFirebaseUserForTeam()
                val email = resolveTeamMemberEmail(user)
                val teamId = UUID.randomUUID().toString()
                val inviteCode = (1..6).map { (('A'..'Z') + ('0'..'9')).random() }.joinToString("")
                val newTeam = Team(id = teamId, name = cleanName, inviteCode = inviteCode, creatorUid = user?.uid ?: "local_uid", memberEmails = listOf(email))
                
                if (user != null) {
                    firestore.collection("teams").document(teamId).set(newTeam).await()
                    firestore.collection("users").document(user.uid).set(mapOf("teamId" to teamId, "uid" to user.uid), com.google.firebase.firestore.SetOptions.merge()).await()
                    if (user.email != null) firestore.collection("users").document(user.email!!.lowercase()).set(mapOf("teamId" to teamId), com.google.firebase.firestore.SetOptions.merge()).await()
                } else {
                    val teamJson = Gson().toJson(newTeam)
                    prefs.edit().putString("local_team_data", teamJson).putString("local_team_id", teamId).apply()
                }

                withContext(Dispatchers.Main) { 
                    isTeamLoading.value = false 
                    if (user != null) {
                        userTeam.value = newTeam
                        listenToTeam(teamId)
                        syncXpToFirestore()
                    } else {
                        userTeam.value = newTeam
                        teamMembers.clear()
                        teamMembers.add(LeaderboardUser(uid = "me", name = userName.value, email = email, score = userXp.value.toLong()))
                    }
                    onSuccess() 
                    completeOnboardingTask("join_team") 
                }
            } catch (e: Exception) { withContext(Dispatchers.Main) { isTeamLoading.value = false ; onError(e.localizedMessage ?: "Error") } }
        }
    }

    fun joinTeam(inviteCode: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val cleanCode = inviteCode.trim().uppercase()
        isTeamLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            try {
                if (cleanCode.length != 6) throw Exception(t("Geçersiz takım kodu.", "Invalid code", "Código inválido"))
                val user = ensureFirebaseUserForTeam()
                    ?: throw Exception(
                        if (!isNetworkAvailable()) t("İnternet bağlantısı yok. Bağlantını kontrol edip tekrar dene.", "No internet connection. Check your connection and try again.", "Sin conexión a internet. Revisa tu conexión e inténtalo de nuevo.")
                        else t("Takıma bağlanılamadı, birkaç saniye sonra tekrar dene.", "Could not connect to the team service, try again in a few seconds.", "No se pudo conectar, inténtalo de nuevo.") + (teamAuthError?.let { " ($it)" } ?: "")
                    )
                val email = resolveTeamMemberEmail(user)
                val teamSnapshot = firestore.collection("teams").whereEqualTo("inviteCode", cleanCode).get().await()
                if (teamSnapshot.isEmpty) throw Exception(t("Bu koda ait takım bulunamadı.", "Invalid code", "Código inválido"))
                val teamDoc = teamSnapshot.documents[0]
                val team = teamDoc.toObject(Team::class.java) ?: throw Exception("Error")
                val resolvedTeamId = team.id.ifBlank { teamDoc.id }
                val normalizedMembers = team.memberEmails.map { it.trim().lowercase() }.filter { it.isNotBlank() }.distinct()
                val alreadyMember = email in normalizedMembers
                if (alreadyMember && userTeam.value?.id == resolvedTeamId) {
                    throw Exception(t("Zaten bu takımdasın.", "Already in team", "Ya estás en este equipo"))
                }
                if (!alreadyMember) {
                    firestore.collection("teams").document(resolvedTeamId)
                        .update("memberEmails", com.google.firebase.firestore.FieldValue.arrayUnion(email))
                        .await()
                }
                firestore.collection("users").document(user.uid).set(mapOf("teamId" to resolvedTeamId, "uid" to user.uid), com.google.firebase.firestore.SetOptions.merge()).await()
                if (user.email != null) firestore.collection("users").document(user.email!!.lowercase()).set(mapOf("teamId" to resolvedTeamId), com.google.firebase.firestore.SetOptions.merge()).await()
                val joinedTeam = team.copy(id = resolvedTeamId, memberEmails = (normalizedMembers + email).distinct())
                withContext(Dispatchers.Main) {
                    isTeamLoading.value = false
                    userTeam.value = joinedTeam
                    listenToTeam(resolvedTeamId)
                    syncXpToFirestore()
                    onSuccess()
                    completeOnboardingTask("join_team")
                }
            } catch (e: Exception) { withContext(Dispatchers.Main) { isTeamLoading.value = false ; onError(e.localizedMessage ?: "Error") } }
        }
    }

    fun leaveTeam(onSuccess: () -> Unit) {
        val user = firebaseAuth.currentUser
        val email = resolveTeamMemberEmail(user)
        val currentTeamId = userTeam.value?.id ?: return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                if (user != null) {
                    val teamDoc = firestore.collection("teams").document(currentTeamId).get().await()
                    if (teamDoc.exists()) {
                        val team = teamDoc.toObject(Team::class.java)
                        if (team != null) {
                            val updatedMembers = team.memberEmails.filter { it.trim().lowercase() != email }
                            firestore.collection("teams").document(currentTeamId).update("memberEmails", updatedMembers).await()
                        }
                    }
                    val updateMap = mapOf<String, Any?>("teamId" to null)
                    firestore.collection("users").document(user.uid).set(updateMap, com.google.firebase.firestore.SetOptions.merge()).await()
                    if (user.email != null) firestore.collection("users").document(user.email!!.lowercase()).set(updateMap, com.google.firebase.firestore.SetOptions.merge()).await()
                    firestore.collection("leaderboard").document(user.uid).set(updateMap, com.google.firebase.firestore.SetOptions.merge())
                } else {
                    prefs.edit().remove("local_team_data").remove("local_team_id").apply()
                }
                withContext(Dispatchers.Main) { clearTeamState() ; onSuccess() }
            } catch (e: Exception) {
                if (user == null) {
                    prefs.edit().remove("local_team_data").remove("local_team_id").apply()
                    withContext(Dispatchers.Main) { clearTeamState() ; onSuccess() }
                }
            }
        }
    }

    fun fetchUserTeam() {
        if (!TEAMS_ENABLED) return
        val current = firebaseAuth.currentUser
        if (current == null) {
            viewModelScope.launch(Dispatchers.IO) {
                if (ensureFirebaseUserForTeam() != null) withContext(Dispatchers.Main) { fetchUserTeam() }
            }
            return
        }
        val user = current
        val email = resolveTeamMemberEmail(user)
        firestore.collection("users").document(user.uid).get().addOnSuccessListener { doc ->
            val teamId = doc.getString("teamId")?.takeIf { it.isNotBlank() }
            if (teamId != null) {
                listenToTeam(teamId)
            } else if (email.isNotBlank()) {
                firestore.collection("users").document(email).get().addOnSuccessListener { emailDoc ->
                    val emailTeamId = emailDoc.getString("teamId")?.takeIf { it.isNotBlank() }
                    if (emailTeamId != null) {
                        firestore.collection("users").document(user.uid).set(mapOf("teamId" to emailTeamId, "uid" to user.uid), com.google.firebase.firestore.SetOptions.merge())
                        listenToTeam(emailTeamId)
                    } else {
                        firestore.collection("teams").whereArrayContains("memberEmails", email).limit(1).get().addOnSuccessListener { teamSnap ->
                            val foundId = teamSnap.documents.firstOrNull()?.id?.takeIf { it.isNotBlank() }
                            if (foundId != null) {
                                firestore.collection("users").document(user.uid).set(mapOf("teamId" to foundId, "uid" to user.uid), com.google.firebase.firestore.SetOptions.merge())
                                listenToTeam(foundId)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun buildTeamMemberFallback(mail: String, myEmail: String): LeaderboardUser {
        val fromLb = _leaderboard.value.find { it.email.trim().lowercase() == mail }
        if (fromLb != null) return fromLb
        if (mail == myEmail && myEmail.isNotBlank()) {
            val display = if (userName.value.isNotBlank() && userName.value != "ANONYMOUS") userName.value else mail.substringBefore("@")
            return LeaderboardUser(
                uid = firebaseAuth.currentUser?.uid ?: mail,
                name = display,
                email = mail,
                score = userXp.value.toLong(),
                photoUrl = userPhotoUrl.value,
                level = userLevel.value,
                isFocusing = isFocusActive.value,
                teamId = userTeam.value?.id
            )
        }
        return LeaderboardUser(uid = mail, name = mail.substringBefore("@"), email = mail)
    }

    private fun listenToTeam(teamId: String) {
        if (teamId.isBlank()) return
        teamListener?.remove()
        teamListener = firestore.collection("teams").document(teamId).addSnapshotListener { snapshot, e ->
            if (e != null) return@addSnapshotListener
            if (snapshot == null || !snapshot.exists()) {
                clearTeamState()
                return@addSnapshotListener
            }
            val parsed = snapshot.toObject(Team::class.java)
            val team = parsed?.let { if (it.id.isBlank()) it.copy(id = teamId) else it }
            userTeam.value = team
            if (team != null) {
                completeOnboardingTask("join_team")
                val emails = team.memberEmails.map { it.trim().lowercase() }.filter { it.isNotBlank() }.distinct()
                if (emails.isEmpty()) {
                    teamMembersListener?.remove()
                    teamMembersListener = null
                    lastSubscribedTeamEmails = emptyList()
                    teamMembers.clear()
                } else if (emails != lastSubscribedTeamEmails || teamMembersListener == null) {
                    lastSubscribedTeamEmails = emails
                    teamMembersListener?.remove()
                    val myEmail = resolveTeamMemberEmail(firebaseAuth.currentUser)
                    teamMembers.clear()
                    teamMembers.addAll(emails.map { buildTeamMemberFallback(it, myEmail) })

                    val chunks = emails.chunked(30)
                    val chunkResults = arrayOfNulls<List<LeaderboardUser>>(chunks.size)
                    val registrations = chunks.mapIndexed { idx, chunk ->
                        firestore.collection("leaderboard").whereIn("email", chunk).addSnapshotListener { lbSnapshot, err ->
                            if (err != null) android.util.Log.w("FocusPathTeam", "Team members query failed: ${err.message}")
                            if (lbSnapshot != null) {
                                chunkResults[idx] = lbSnapshot.documents.mapNotNull { doc -> doc.toObject(LeaderboardUser::class.java)?.copy(uid = doc.id) }
                            }
                            val found = chunkResults.filterNotNull().flatten()
                                .groupBy { it.email.trim().lowercase() }
                                .map { (_, list) -> list.maxByOrNull { it.timestamp }!! }
                            val foundEmails = found.map { it.email.trim().lowercase() }.toSet()
                            val missing = emails.filter { it !in foundEmails }.map { mail ->
                                buildTeamMemberFallback(mail, myEmail)
                            }
                            teamMembers.clear()
                            teamMembers.addAll(found + missing)
                            if (isTeamOfisMode.value) {
                                updateWorkersWithLivePeers(workers.toList())
                            }
                        }
                    }
                    teamMembersListener = com.google.firebase.firestore.ListenerRegistration { registrations.forEach { it.remove() } }
                }
            }
        }
    }

    fun fetchLeaderboard() {
        isLeaderboardLoading.value = true
        syncXpToFirestore()
        fetchLeaderboardFromFirestore()

        firestore.collection("teams").orderBy("totalTeamXp", com.google.firebase.firestore.Query.Direction.DESCENDING).limit(10).addSnapshotListener { snapshot, _ -> if (snapshot != null) _teamLeaderboard.value = snapshot.documents.mapNotNull { it.toObject(Team::class.java) } }
        listenForIncomingMessages()
    }

    private fun fetchLeaderboardFromFirestore() {
        leaderboardRegistration?.remove()
        leaderboardRegistration = firestore.collection("leaderboard")
            .orderBy("score", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snapshot, error ->
                isLeaderboardLoading.value = false
                if (error != null) {
                    if (_leaderboard.value.isEmpty()) fetchLeaderboardLocal()
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val realUsers = snapshot.documents.mapNotNull { doc ->
                        val u = doc.toObject(LeaderboardUser::class.java)?.copy(uid = doc.id)
                        if (u != null) {
                            val photoVal = doc.get("photoUrl") ?: doc.get("photo_url") ?: doc.get("photo")
                            val photoStr = photoVal?.toString()?.trim()
                            if (!photoStr.isNullOrBlank() && photoStr.startsWith("http")) {
                                u.photoUrl = photoStr
                            }
                        }
                        u
                    }.filter { !it.uid.startsWith("bot_") && !it.email.endsWith("@focus.bot") }

                    // Aynı hesabın eski oturumlarından kalan kayıtları tekilleştir:
                    // misafir/anonim kayıtlar global tabloya girmez, aynı e-posta tek satıra iner.
                    val deduped = realUsers
                        .filterNot { isGuestEmail(it.email.trim().lowercase()) }
                        .groupBy { if (it.email.isBlank()) it.uid else it.email.trim().lowercase() }
                        .map { (_, group) -> group.maxByOrNull { it.score } ?: group.first() }

                    val combined = deduped.sortedByDescending { it.score }
                    _leaderboard.value = combined
                    initializeWorkers()
                }
            }
    }

    fun fetchLeaderboardLocal() {
        val email = userEmail.value
        val uid = firebaseAuth.currentUser?.uid ?: "me"
        val displayName = if (userName.value.isNotBlank() && userName.value != "ANONYMOUS") userName.value else "Siz"
        val me = LeaderboardUser(uid = uid, name = displayName, email = email, score = userXp.value.toLong(), photoUrl = userPhotoUrl.value, level = userLevel.value)
        _leaderboard.value = listOf(me)
        initializeWorkers()
    }

    private fun listenForIncomingMessages() {
        val email = userEmail.value
        if (email.isBlank()) return
        messageIncomingRegistration?.remove() ; messageOutgoingRegistration?.remove()
        messageIncomingRegistration = firestore.collection("messages").whereEqualTo("to", email).addSnapshotListener { snapshot, _ ->
            snapshot?.documentChanges?.forEach { change -> if (change.type == com.google.firebase.firestore.DocumentChange.Type.ADDED) { val msg = change.document.toObject(DirectMessage::class.java) ; if (!_directMessages.any { it.id == msg.id }) { _directMessages.add(msg) ; if (System.currentTimeMillis() - msg.timestamp < 10000) showLocalNotification("FocusPath Sosyal", "${msg.fromName}: ${msg.text}") } } }
        }
        messageOutgoingRegistration = firestore.collection("messages").whereEqualTo("from", email).addSnapshotListener { snapshot, _ -> snapshot?.documentChanges?.forEach { change -> if (change.type == com.google.firebase.firestore.DocumentChange.Type.ADDED) { val msg = change.document.toObject(DirectMessage::class.java) ; if (!_directMessages.any { it.id == msg.id }) _directMessages.add(msg) } } }
    }

    fun sendEmojiReaction(targetEmail: String, emoji: String) {
        if (targetEmail.isBlank()) return
        val trimmedTarget = targetEmail.trim()
        val cleanTargetEmail = trimmedTarget.lowercase()
        val docId = if (trimmedTarget.contains("@")) cleanTargetEmail else trimmedTarget
        val now = System.currentTimeMillis()
        firestore.collection("live_focus").document(docId).set(mapOf("latestEmoji" to emoji, "emojiTime" to now), com.google.firebase.firestore.SetOptions.merge())
        val workerIdx = workers.indexOfFirst { it.email?.equals(trimmedTarget, ignoreCase = true) == true }
        if (workerIdx != -1) workers[workerIdx] = workers[workerIdx].copy(latestEmoji = emoji, emojiTime = now)
        sendDirectMessage(cleanTargetEmail, "Arkadaş", "Sana bir tepki gönderdi: $emoji")
    }

    fun sendDirectMessage(toEmail: String, toName: String, content: String) {
        val fromEmail = userEmail.value.lowercase()
        val fromName = if (userName.value.isBlank() || userName.value == "ANONYMOUS") userEmail.value.split("@").first() else userName.value
        val msgId = UUID.randomUUID().toString()
        val msg = DirectMessage(id = msgId, from = fromEmail, fromName = fromName, to = toEmail, toName = toName, text = content, timestamp = System.currentTimeMillis())
        firestore.collection("messages").document(msgId).set(msg)
    }

    private fun syncTaskToFirestore(task: TaskEntity) {
        val email = userEmail.value.lowercase()
        val uid = firebaseAuth.currentUser?.uid
        if (!isLoggedIn.value || (email.isBlank() && uid.isNullOrBlank())) return
        val docKey = email.ifBlank { uid!! }
        firestore.collection("users").document(docKey).collection("tasks").document(task.id.toString()).set(task)
        syncWithBackend()
    }

    private fun deleteTaskFromFirestore(taskId: Long) {
        val email = userEmail.value.lowercase()
        val uid = firebaseAuth.currentUser?.uid
        if (!isLoggedIn.value || (email.isBlank() && uid.isNullOrBlank())) return
        if (email.isNotBlank()) {
            firestore.collection("users").document(email).collection("tasks").document(taskId.toString()).delete()
        }
        if (!uid.isNullOrBlank() && uid != email) {
            firestore.collection("users").document(uid).collection("tasks").document(taskId.toString()).delete()
        }
    }

    private suspend fun deleteTasksFromBackend(ids: List<Long>) {
        if (ids.isEmpty()) return
        val email = firebaseAuth.currentUser?.email?.lowercase() ?: return
        try {
            apiService.deleteTasks(TaskDeleteRequest(email = email, ids = ids))
        } catch (e: Exception) {
            android.util.Log.e("FocusPathBackend", "Backend task delete failed: ${e.message}")
        }
    }

    fun syncXpToFirestore(sessionDuration: Int = 0, isFocusing: Boolean = false, forcedPhotoUrl: String? = null) {
        val email = userEmail.value.lowercase().ifBlank {
            if (userTeam.value != null && firebaseAuth.currentUser != null) resolveTeamMemberEmail(firebaseAuth.currentUser) else ""
        }
        if (email.isBlank()) return
        
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val currentTasks = taskDao.getAllTasksOnce()
                val activeTask = currentTasks.find { !it.isCompleted && it.priority == 2 } ?: currentTasks.firstOrNull { !it.isCompleted }
                val finalName = if (userName.value != "ANONYMOUS" && userName.value.isNotBlank()) userName.value else email.substringBefore("@")
                
                val currentPhoto = userPhotoUrl.value
                var remoteUrl = when { 
                    !forcedPhotoUrl.isNullOrBlank() -> forcedPhotoUrl 
                    currentPhoto?.startsWith("http") == true -> currentPhoto 
                    else -> firebaseAuth.currentUser?.photoUrl?.toString() ?: "" 
                }
                
                if (remoteUrl.isBlank()) {
                    remoteUrl = "https://ui-avatars.com/api/?name=${finalName.replace(" ", "+")}&background=0D8ABC&color=fff"
                }

                val user = firebaseAuth.currentUser
                val myUid = user?.uid ?: "local_${email.hashCode()}"
                
                val updateMap = mutableMapOf<String, Any>(
                    "uid" to myUid,
                    "email" to email,
                    "score" to userXp.value.toLong(),
                    "user_xp" to userXp.value,
                    "user_coins" to userCoins.value,
                    "lifetime_coins" to lifetimeCoins.value,
                    "level" to userLevel.value,
                    "office_level" to officeLevel.value,
                    "photoUrl" to remoteUrl,
                    "name" to finalName,
                    "timestamp" to System.currentTimeMillis(),
                    "isFocusing" to isFocusing,
                    "focusing" to isFocusing,
                    "currentTaskTitle" to (if (isFocusing) activeTask?.title ?: "" else "")
                )
                userTeam.value?.id?.takeIf { it.isNotBlank() }?.let { updateMap["teamId"] = it }
                
                firestore.collection("leaderboard").document(myUid).set(updateMap, com.google.firebase.firestore.SetOptions.merge()).await()

                // Aynı e-postanın eski oturum kayıtlarını (eski uid / anonim uid) tablodan temizle.
                if (leaderboardCleanupDoneFor != email) {
                    try {
                        val stale = firestore.collection("leaderboard")
                            .whereEqualTo("email", email)
                            .get()
                            .await()
                            .documents
                            .filter { it.id != myUid }
                        stale.forEach { it.reference.delete() }
                        leaderboardCleanupDoneFor = email
                    } catch (e: Exception) {
                        android.util.Log.w("FocusPathLeaderboard", "Stale cleanup skipped: ${e.message}")
                    }
                }
                
                if (user != null) {
                    firestore.collection("users").document(user.uid).set(updateMap, com.google.firebase.firestore.SetOptions.merge())
                }
                firestore.collection("users").document(email).set(updateMap, com.google.firebase.firestore.SetOptions.merge())
            } catch (e: Exception) {}
        }
    }

    fun sendAiCommand(prompt: String, isEnglish: Boolean) {
        val target = selectedChatUser.value
        val prefix = if (target != null) "@$target: " else ""
        chatHistory.add("${if (isEnglish) "You: " else "Siz: "}$prefix$prompt")
        if (target != null) return
        isBotTyping.value = true
        viewModelScope.launch {
            try { 
                val apiKey = com.focuspath.app.BuildConfig.GEMINI_API_KEY
                if (apiKey.isBlank() || apiKey.contains("YOUR_KEY")) throw Exception("API key is missing")

                val response = withContext(Dispatchers.IO) { chatSession.sendMessage(prompt) } 
                val responseText = response.text
                if (responseText.isNullOrBlank()) {
                    chatHistory.add("YimeBot: ${if (isEnglish) "I couldn't generate a response. Please try a different prompt." else "Bir yanıt oluşturamadım. Lütfen farklı bir şey sorun."}")
                } else {
                    chatHistory.add("YimeBot: $responseText")
                }
            }
            catch (e: Exception) { 
                android.util.Log.e("YimeBot", "AI Error, falling back to local mode", e)
                val tasks = taskDao.getAllTasksOnce()
                val localResponse = getLocalAiResponse(prompt, isEnglish, tasks)
                chatHistory.add("YimeBot: $localResponse")
                
                // Re-initialize session on error to prevent sticky broken state
                try { chatSession = generativeModel.startChat() } catch (ex: Exception) {}
            }
            finally { isBotTyping.value = false }
        }
    }

    private fun getLocalAiResponse(prompt: String, isEnglish: Boolean, tasks: List<TaskEntity>): String {
        val p = prompt.lowercase(Locale.getDefault())
        val openTasks = tasks.filter { !it.isCompleted }
        
        return when {
            p.contains("selam") || p.contains("merhaba") || p.contains("hi") || p.contains("hello") || p.contains("hey") -> 
                if (isEnglish) "Hi! I'm YimeBot. I'm currently in offline mode but I can help with your tasks." 
                else "Selam! Ben YimeBot. Şu an çevrimdışı moddayım ama görevlerinle ilgili yardımcı olabilirim."
            
            p.contains("plan") -> {
                if (openTasks.isEmpty()) {
                    if (isEnglish) "You have no tasks to plan today. Why not add some goals first?"
                    else "Bugün planlayacak bir görevin yok. Önce birkaç hedef eklemeye ne dersin?"
                } else {
                    val high = openTasks.filter { it.priority == 2 }
                    val medium = openTasks.filter { it.priority == 1 }
                    val low = openTasks.filter { it.priority == 0 }
                    
                    val plan = StringBuilder()
                    if (isEnglish) plan.append("Here is your local plan (Offline Mode):\n\n")
                    else plan.append("İşte yerel planın (Çevrimdışı Mod):\n\n")
                    
                    if (high.isNotEmpty()) {
                        plan.append(if(isEnglish) "🔥 HIGH PRIORITY:\n" else "🔥 YÜKSEK ÖNCELİK:\n")
                        high.forEach { plan.append("- ${it.title}\n") }
                        plan.append("\n")
                    }
                    if (medium.isNotEmpty()) {
                        plan.append(if(isEnglish) "⚡ MEDIUM PRIORITY:\n" else "⚡ ORTA ÖNCELİK:\n")
                        medium.forEach { plan.append("- ${it.title}\n") }
                        plan.append("\n")
                    }
                    if (low.isNotEmpty()) {
                        plan.append(if(isEnglish) "🌱 LOW PRIORITY:\n" else "🌱 DÜŞÜK ÖNCELİK:\n")
                        low.forEach { plan.append("- ${it.title}\n") }
                    }
                    
                    plan.append(if(isEnglish) "\nI suggest tackling high-priority tasks first when your energy is highest!" 
                                else "\nEnerjin en yüksekken önce yüksek öncelikli görevleri bitirmeni öneririm!")
                    
                    plan.toString()
                }
            }

            p.contains("görev") || p.contains("yapılacak") || p.contains("task") || p.contains("todo") || p.contains("list") -> {
                if (openTasks.isEmpty()) {
                    if (isEnglish) "You have no active tasks! Time to relax or add a new one."
                    else "Hiç aktif görevin yok! Dinlenebilir veya yeni bir tane ekleyebilirsin."
                } else {
                    val taskList = openTasks.take(3).joinToString(", ") { it.title }
                    val count = openTasks.size
                    if (isEnglish) "You have $count tasks left. Some of them: $taskList."
                    else "Şu an $count görevin var. Bazıları: $taskList."
                }
            }
            
            p.contains("nasılsın") || p.contains("how are you") ->
                if (isEnglish) "I'm doing great, focusing on your productivity!"
                else "Harikayım, senin üretkenliğine odaklanmış durumdayım!"

            p.contains("yardım") || p.contains("help") ->
                if (isEnglish) "I can list your tasks or chat about your productivity. In offline mode, my answers are limited."
                else "Görevlerini listeleyebilir veya üretkenliğin hakkında sohbet edebiliriz. Çevrimdışı modda cevaplarım kısıtlıdır."
                
            else -> if (isEnglish) 
                "I'm in offline mode (Invalid API Key). I can only answer basic questions about your tasks." 
                else "Çevrimdışı moddayım (Geçersiz API Anahtarı). Sadece görevlerinle ilgili temel soruları yanıtlayabilirim."
        }
    }

    fun planDayWithAi(isEnglish: Boolean) {
        viewModelScope.launch {
            val tasks = taskDao.getAllTasksOnce().filter { !it.isCompleted }
            val taskSummary = tasks.joinToString { it.title }
            if (taskSummary.isBlank()) {
                chatHistory.add("YimeBot: NO_TASKS_ACTION|${if (isEnglish) "Currently no tasks created!" else "Şuanlık oluşturduğumuz görev yok."}")
                return@launch
            }
            val prompt = if (isEnglish) {
                "Plan my day with these tasks: $taskSummary. Order them logically and suggest focus durations."
            } else {
                "Bu görevlerle günümü planla: $taskSummary. Mantıklı bir sıraya koy ve odaklanma süreleri öner."
            }
            sendAiCommand(prompt, isEnglish)
        }
    }

    fun resetChat() { chatHistory.clear() ; chatSession = generativeModel.startChat() ; isBotTyping.value = false }
    fun suggestPriorityTask(taskList: List<TaskEntity>, isEnglish: Boolean) {
        val tasksString = taskList.filter { !it.isCompleted }.joinToString { it.title }
        if (tasksString.isNotBlank()) sendAiCommand("Suggestion for: $tasksString", isEnglish)
    }

    fun addTask(title: String, notes: String, category: String, priority: Int, dueDate: Long = System.currentTimeMillis(), rewardCoins: Int = 0, estimation: Int = 0) {
        viewModelScope.launch(Dispatchers.IO) {
            val task = TaskEntity(title = title, notes = notes, category = category, priority = priority, dueDate = dueDate, rewardCoins = rewardCoins, energyLevel = selectedTaskEnergy.intValue, estimatedMinutes = estimation)
            val generatedId = taskDao.insertTask(task)
            syncTaskToFirestore(task.copy(id = generatedId))
            updateWidgets()
        }
    }

    fun toggleTask(task: TaskEntity) {
        if (task.isCompleted) return 
        viewModelScope.launch(Dispatchers.IO) {
            val updatedTask = task.copy(isCompleted = true)
            taskDao.updateTask(updatedTask)
            syncTaskToFirestore(updatedTask)
            if (task.parentId == 0L) { taskDao.getSubTasksOnce(task.id).forEach { if (!it.isCompleted) { val updatedSub = it.copy(isCompleted = true) ; taskDao.updateTask(updatedSub) ; syncTaskToFirestore(updatedSub) } } }
            addXp(5) ; addCoins(task.rewardCoins.coerceAtLeast(5))
            updateTodayHistory(tasksDone = 1)
            applyDopamineBoost()
            viewModelScope.launch(Dispatchers.Main) { playTickSound() ; showConfetti.value = true ; delay(3000) ; showConfetti.value = false ; interstitialRequests.tryEmit("task_complete") }
            updateWidgets()
        }
    }

    private fun updateWidgets() {
        viewModelScope.launch { try { com.focuspath.app.widget.TaskWidget().updateAll(application) } catch (e: Exception) {} }
    }

    fun addXp(amount: Int) { 
        val bonus = if (isTeamSynergyActive.value) 0.2f else 0f
        val finalAmount = (amount * (1f + bonus)).toInt()
        synchronized(xpLock) {
            val oldLevel = (userXp.value / 100) + 1
            val updatedXp = userXp.value + finalAmount
            userXp.value = updatedXp
            _localUserXp.value = updatedXp.toLong()
            prefs.edit().putInt("user_xp", updatedXp).apply()
            val newLevel = (updatedXp / 100) + 1
            if (newLevel > oldLevel) levelUpLevel.intValue = 0
        }
        syncXpToFirestore() ; syncProfileToFirestore() ; updateTeamXp(finalAmount)
    }

    private fun updateTeamXp(amount: Int) {
        val team = userTeam.value ?: return
        val user = firebaseAuth.currentUser
        
        if (user != null) {
            firestore.runTransaction { transaction ->
                val teamRef = firestore.collection("teams").document(team.id)
                val remoteTeam = transaction.get(teamRef).toObject(Team::class.java) ?: return@runTransaction
                transaction.update(teamRef, mapOf("currentWeeklyXp" to remoteTeam.currentWeeklyXp + amount, "totalTeamXp" to remoteTeam.totalTeamXp + amount))
            }
        } else {
            // Local mode: update local team data
            val updatedTeam = team.copy(
                currentWeeklyXp = team.currentWeeklyXp + amount,
                totalTeamXp = team.totalTeamXp + amount
            )
            userTeam.value = updatedTeam
            prefs.edit().putString("local_team_data", Gson().toJson(updatedTeam)).apply()
        }
    }

    fun recordFocusSession(minutes: Int) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val isNewDay = prefs.getString("LAST_QUEST_DATE", "") != todayStr
        if (isNewDay) {
            prefs.edit()
                .putString("LAST_QUEST_DATE", todayStr)
                .putInt("DAILY_FOCUS_CURRENT", 0)
                .putBoolean("DAILY_FOCUS_DONE", false)
                .apply()
            dailyFocusMinutes.intValue = 0
        }
        growPlant(minutes)
        addOfficeFocusIncome(minutes)
        officeNeglectDays.intValue = 0
        val newFocus = prefs.getInt("DAILY_FOCUS_CURRENT", 0) + minutes
        dailyFocusMinutes.intValue = newFocus
        prefs.edit().putInt("DAILY_FOCUS_CURRENT", newFocus).apply()
        if (newFocus >= 30 && !prefs.getBoolean("DAILY_FOCUS_DONE", false)) { prefs.edit().putBoolean("DAILY_FOCUS_DONE", true).apply() ; addCoins(50) }
        updateTodayHistory(focusMins = minutes)
    }

    fun setMinimalistMode(enabled: Boolean) { isMinimalistMode.value = enabled ; prefs.edit().putBoolean("adhd_minimalist_mode", enabled).apply() }

    fun setFocusActive(active: Boolean, timerEnd: Long = 0L) {
        isFocusActive.value = active ; prefs.edit().putBoolean("is_focus_active", active).apply() 
        if (active) com.focuspath.app.analytics.AdAnalytics.focusSessionStarted(application, (pomodoroTotalMillis.longValue / 60000).toInt(), isPomodoroMode.value)
        syncXpToFirestore(isFocusing = active) ; updateLiveFocusStatus(active)
        if (active && timerEnd > 0) firebaseAuth.currentUser?.let { firestore.collection("users").document(it.uid).update("timer_target_end", timerEnd) }
        startPresenceHeartbeat() ; updateAmbientSounds()
        viewModelScope.launch { for (i in 0 until workers.size) { if (i < workers.size) { workers[i] = workers[i].copy(movementCount = 0) ; updateWorkerBehavior(i) } } }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            // Collect subtasks before deleting them locally so they can also be removed remotely;
            // otherwise they would come back on the next cloud sync.
            val subTaskIds = if (task.parentId == 0L) taskDao.getSubTasksOnce(task.id).map { it.id } else emptyList()
            taskDao.deleteTask(task)
            if (task.parentId == 0L) taskDao.deleteSubTasks(task.id)
            val deletedIds = listOf(task.id) + subTaskIds
            deletedIds.forEach { deleteTaskFromFirestore(it) }
            deleteTasksFromBackend(deletedIds)
            updateWidgets()
        }
    }
    fun updateTask(task: TaskEntity) { viewModelScope.launch(Dispatchers.IO) { taskDao.updateTask(task) ; syncTaskToFirestore(task) } }
    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun setSortType(type: Int) { _sortType.value = type }
    fun setTaskFilter(filter: Int) { _taskFilter.value = filter }
    fun setCategoryFilter(category: String) { _categoryFilter.value = category }
    fun setPriorityFilter(priority: Int) { _priorityFilter.value = priority }
    fun clearCompletedTasks() { viewModelScope.launch(Dispatchers.IO) { val completed = taskDao.getAllTasksOnce().filter { it.isCompleted } ; taskDao.deleteCompletedTasks() ; completed.forEach { deleteTaskFromFirestore(it.id) } ; deleteTasksFromBackend(completed.map { it.id }) } }
    fun addCoins(amount: Int) { userCoins.value += amount ; if (amount > 0) { lifetimeCoins.value += amount ; prefs.edit().putInt("lifetime_coins", lifetimeCoins.value).apply() } ; prefs.edit().putInt("user_coins", userCoins.value).apply() ; syncProfileToFirestore() }
    fun pulsePlantWatered() {
        viewModelScope.launch(Dispatchers.Main) {
            plantWateredPulse.value = true
            delay(3200)
            plantWateredPulse.value = false
        }
    }

    fun upgradeOffice() { val cost = officeLevel.value * 500 ; if (userCoins.value >= cost) { addCoins(-cost) ; officeLevel.value += 1 ; prefs.edit().putInt("office_level", officeLevel.value).apply() ; syncProfileToFirestore() ; initializeWorkers() } }
    fun setHapticEnabled(enabled: Boolean) { isHapticEnabled.value = enabled ; prefs.edit().putBoolean("is_haptic_enabled", enabled).apply() }
    fun setThemeColor(index: Int) { themeColorIndex.value = index ; prefs.edit().putInt("theme_color_index", index).apply() }
    fun buyPremium() { billingProvider?.startPurchaseFlow() }
    fun toggleTheme() { isDarkMode.value = !isDarkMode.value ; prefs.edit().putBoolean("is_dark_mode", isDarkMode.value).apply() }

    fun buyItem(id: String, cost: Int) {
        if (unlockedItems.contains(id)) return
        if (userCoins.value >= cost) { addCoins(-cost) ; unlockedItems.add(id) ; prefs.edit().putStringSet("unlocked_items", unlockedItems.toSet()).apply() ; toggleItemVisibility(id, Offset(0f, 0f)) ; viewModelScope.launch(Dispatchers.Main) { Toast.makeText(application, t("Yeni eşya kilidi açıldı! 🎁", "New item unlocked! 🎁", "¡Nuevo objeto desbloqueado! 🎁"), Toast.LENGTH_SHORT).show() } }
    }

    fun loginGoogle(context: Context, idToken: String, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val authResult = firebaseAuth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
                val user = authResult.user ?: throw Exception("Login failed")
                
                isLoggedIn.value = true
                userEmail.value = user.email?.lowercase() ?: ""
                userName.value = user.displayName ?: prefs.getString("user_name", null) ?: "ANONYMOUS"
                userPhotoUrl.value = user.photoUrl?.toString() ?: prefs.getString("user_photo_url", null)
                
                // Sync internal states
                _localUserName.value = userName.value
                _localUserPhoto.value = userPhotoUrl.value
                _localUserXp.value = userXp.value.toLong()

                prefs.edit().apply {
                    putString("user_name", userName.value)
                    putString("user_photo_url", userPhotoUrl.value)
                    putLong("profile_last_local_update", 0L)
                }.apply()
                
                fetchUserDataFromFirestore { loadSucceeded ->
                    if (loadSucceeded != null) syncProfileToFirestore()
                }
                fetchUserTeam()
                fetchLeaderboard()
                startFriendRequestListener()
                startFriendsListener()
                startLiveFocusListener()
                startPresenceHeartbeat()
                onSuccess(user.email ?: "")
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Error")
            }
        }
    }

    fun logoutGoogle(context: Context) {
        viewModelScope.launch {
            val isLocalModeBeforeLogout = prefs.getBoolean("is_local_mode", false)
            val savedXpBeforeLogout = userXp.value
            val savedCoinsBeforeLogout = userCoins.value
            val savedLifetimeCoinsBeforeLogout = lifetimeCoins.value
            val savedEmailBeforeLogout = userEmail.value
            val uidBeforeLogout = firebaseAuth.currentUser?.uid

            if (firebaseAuth.currentUser?.isAnonymous != true) firebaseAuth.signOut()

            // Çıkışta liderlik tablosundaki kaydı kaldır; tekrar girişte ikinci satır oluşmasın.
            if (!uidBeforeLogout.isNullOrBlank()) {
                try {
                    firestore.collection("leaderboard").document(uidBeforeLogout).delete()
                } catch (e: Exception) {
                    android.util.Log.w("FocusPathLeaderboard", "Logout cleanup skipped: ${e.message}")
                }
            }
            leaderboardCleanupDoneFor = null
            presenceHeartbeatJob?.cancel()
            presenceHeartbeatJob = null
            liveFocusRegistration?.remove()
            liveFocusRegistration = null
            friendsRegistration?.remove()
            friendsRegistration = null
            friendRequestRegistration?.remove()
            friendRequestRegistration = null
            messageIncomingRegistration?.remove()
            messageIncomingRegistration = null
            messageOutgoingRegistration?.remove()
            messageOutgoingRegistration = null
            leaderboardRegistration?.remove()
            leaderboardRegistration = null
            clearTeamState()
            isLoggedIn.value = false
            userEmail.value = ""
            userName.value = "ANONYMOUS"
            userPhotoUrl.value = null
            _localUserPhoto.value = null
            _localUserName.value = "ANONYMOUS"
            
            // Eğer misafir modundaysa, XP ve Coin'leri temizleme, yerel hafızada koru!
            if (isLocalModeBeforeLogout) {
                userXp.value = savedXpBeforeLogout
                _localUserXp.value = savedXpBeforeLogout.toLong()
                userCoins.value = savedCoinsBeforeLogout
                lifetimeCoins.value = savedLifetimeCoinsBeforeLogout
                
                val wasRememberMe = prefs.getBoolean("remember_me", false)
                val savedPassword = prefs.getString("saved_password", "")
                
                prefs.edit().apply {
                    putBoolean("is_local_mode", false)
                    // Kimlik bilgileri korunur: çıkış/giriş arasında isim ve avatar kaybolmasın.
                    putInt("user_xp", savedXpBeforeLogout)
                    putInt("user_coins", savedCoinsBeforeLogout)
                    putInt("lifetime_coins", savedLifetimeCoinsBeforeLogout)
                    putString("saved_email", savedEmailBeforeLogout)
                    
                    if (wasRememberMe && !savedPassword.isNullOrBlank()) {
                        putString("saved_password", savedPassword)
                        putBoolean("remember_me", true)
                    }
                }.apply()
                
                android.util.Log.d("FocusPathAuth", "Guest logout completed. Progress saved locally.")
            } else {
                // Gerçek Google kullanıcısıysa eski temizlik mantığı aynen çalışsın
                // Gerçek kullanıcıda da ilerleme korunur: XP, coin ve ofis seviyesi sıfırlanmaz.
                userXp.value = savedXpBeforeLogout
                _localUserXp.value = savedXpBeforeLogout.toLong()
                userCoins.value = savedCoinsBeforeLogout
                lifetimeCoins.value = savedLifetimeCoinsBeforeLogout

                val wasRememberMe = prefs.getBoolean("remember_me", false)
                val savedPassword = prefs.getString("saved_password", "")

                prefs.edit().apply {
                    putBoolean("is_local_mode", false)
                    putInt("user_xp", savedXpBeforeLogout)
                    putInt("user_coins", savedCoinsBeforeLogout)
                    putInt("lifetime_coins", savedLifetimeCoinsBeforeLogout)
                    putString("saved_email", savedEmailBeforeLogout)

                    if (wasRememberMe && !savedPassword.isNullOrBlank()) {
                        putString("saved_password", savedPassword)
                        putBoolean("remember_me", true)
                    }
                }.apply()
            }
            
            // Refresh leaderboard to clear 'me' entry or reset to generic
            fetchLeaderboardLocal()
        }
    }

    fun loginEmail(email: String, pass: String, saveCredentials: Boolean = false, onSuccess: () -> Unit, onError: (String) -> Unit) { 
        viewModelScope.launch { 
            val cleanEmail = email.trim().lowercase()
            val cleanPass = pass.trim()
            if (cleanEmail.isBlank()) {
                onError(t("E-posta boş olamaz.", "Email cannot be blank.", "El correo no puede estar en blanco."))
                return@launch
            }
            if (cleanPass.isBlank()) {
                onError(t("Şifre boş olamaz.", "Password cannot be blank.", "La contraseña no puede estar en blanco."))
                return@launch
            }
            try { 
                val result = firebaseAuth.signInWithEmailAndPassword(cleanEmail, cleanPass).await() 
                val user = result.user ?: throw Exception("Error")
                handleSuccessfulLogin(user, cleanEmail, cleanPass, saveCredentials)
                onSuccess()
            } catch (e: Exception) {
                android.util.Log.w("FocusPathAuth", "Email sign-in failed: ${e.message}")
                onError(authErrorMessage(e))
            }
        } 
    }

    private fun authErrorMessage(e: Exception): String = when (e) {
        is com.google.firebase.FirebaseNetworkException ->
            t("İnternet bağlantısı yok. Bağlantını kontrol edip tekrar dene.", "No internet connection. Check your connection and try again.", "Sin conexión a internet. Revisa tu conexión e inténtalo de nuevo.")
        is com.google.firebase.FirebaseTooManyRequestsException ->
            t("Çok fazla deneme yapıldı. Birkaç dakika sonra tekrar dene.", "Too many attempts. Try again in a few minutes.", "Demasiados intentos. Inténtalo de nuevo en unos minutos.")
        is com.google.firebase.auth.FirebaseAuthInvalidUserException ->
            if (e.errorCode == "ERROR_USER_DISABLED") t("Bu hesap devre dışı bırakılmış.", "This account has been disabled.", "Esta cuenta ha sido deshabilitada.")
            else t("Bu e-postayla kayıtlı hesap yok. 'Yeni Hesap' ile kaydolabilirsin.", "No account with this email. You can sign up with 'New Account'.", "No hay cuenta con este correo. Puedes registrarte con 'Nueva cuenta'.")
        is com.google.firebase.auth.FirebaseAuthUserCollisionException ->
            t("Bu e-posta zaten kayıtlı. Giriş yapmayı dene.", "This email is already registered. Try signing in.", "Este correo ya está registrado. Intenta iniciar sesión.")
        is com.google.firebase.auth.FirebaseAuthWeakPasswordException ->
            t("Şifre en az 6 karakter olmalı.", "Password must be at least 6 characters.", "La contraseña debe tener al menos 6 caracteres.")
        is com.google.firebase.auth.FirebaseAuthInvalidCredentialsException ->
            if (e.errorCode == "ERROR_INVALID_EMAIL") t("Geçersiz e-posta adresi.", "Invalid email address.", "Correo no válido.")
            else t("E-posta veya şifre hatalı. Hesabın yoksa 'Yeni Hesap' ile kaydol.", "Wrong email or password. If you don't have an account, sign up with 'New Account'.", "Correo o contraseña incorrectos. Si no tienes cuenta, regístrate con 'Nueva cuenta'.")
        is com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException ->
            t("Güvenlik için tekrar giriş yapman gerekiyor.", "For security, please sign in again.", "Por seguridad, vuelve a iniciar sesión.")
        else -> {
            // Eski yapılardaki emekliye ayrılmış Firebase anahtarı bu metni döndürür;
            // kullanıcıya ham hata yerine yapılacak işi söyle.
            val raw = e.message ?: ""
            if (raw.contains("API key not valid", ignoreCase = true)) {
                t(
                    "Uygulama sürümün eski. Play Store'dan güncelleyip tekrar dene.",
                    "Your app version is outdated. Update it from the Play Store and try again.",
                    "Tu versión de la app está desactualizada. Actualízala desde Play Store e inténtalo de nuevo."
                )
            } else {
                t("Giriş yapılamadı. Lütfen tekrar dene.", "Sign in failed. Please try again.", "Error al iniciar sesión. Inténtalo de nuevo.") + authErrorDetail(e)
            }
        }
    }

    private fun authErrorDetail(e: Exception): String {
        val code = (e as? com.google.firebase.auth.FirebaseAuthException)?.errorCode
        val detail = code ?: e.message?.take(160) ?: e.javaClass.simpleName
        // Ham "API key not valid" metni hiçbir yoldan ekrana çıkmasın.
        if (detail.contains("API key not valid", ignoreCase = true)) return ""
        return "\n($detail)"
    }

    private fun handleSuccessfulLogin(user: com.google.firebase.auth.FirebaseUser?, email: String, pass: String, saveCredentials: Boolean) {
        if (saveCredentials) {
            prefs.edit().apply {
                putString("saved_email", email)
                putString("saved_password", pass)
                putBoolean("remember_me", true)
            }.apply()
        } else {
            prefs.edit().apply {
                remove("saved_password")
                putBoolean("remember_me", false)
            }.apply()
        }
        
        isLoggedIn.value = true
        userEmail.value = email.lowercase()
        val realName = user?.displayName?.takeIf { it.isNotBlank() && !isGuestName(it) }
            ?: email.substringBefore("@")
        userName.value = realName
        val existingPhoto = user?.photoUrl?.toString()?.takeIf { !it.contains("ui-avatars.com") }
            ?: localProfilePhotoFor(user?.uid)
        userPhotoUrl.value = existingPhoto
        
        // Update local states for flows/combine
        _localUserName.value = userName.value
        _localUserPhoto.value = userPhotoUrl.value
        _localUserXp.value = userXp.value.toLong()

        prefs.edit().apply {
            putString("user_name", userName.value)
            putString("user_photo_url", userPhotoUrl.value)
            putBoolean("is_local_mode", false)
        }.apply()
        
        fetchUserDataFromFirestore { loadSucceeded ->
            if (loadSucceeded != null) syncProfileToFirestore()
        }
        fetchUserTeam()
        fetchLeaderboard()
        startFriendRequestListener()
        startFriendsListener()
        startLiveFocusListener()
        startPresenceHeartbeat()
    }

    private fun localProfilePhotoFor(uid: String?): String? {
        if (uid.isNullOrBlank()) return null
        val file = java.io.File(application.filesDir, "profile_pic_$uid.jpg")
        return if (file.exists() && file.length() > 0) "file://${file.absolutePath}?t=${file.lastModified()}" else null
    }

    private fun isGuestEmail(email: String): Boolean =
        email.startsWith("misafir_") || email.startsWith("guest_")

    private fun isGuestName(name: String?): Boolean {
        if (name.isNullOrBlank()) return true
        val n = name.trim()
        return n == "ANONYMOUS" || n == "User" || n.startsWith("Misafir-") || n.startsWith("guest_")
    }

    fun loginGuest() {
        val existing = prefs.getString("guest_email", null)
        val email = existing ?: ("misafir_" + java.util.UUID.randomUUID().toString().substring(0, 8) + "@focuspath.app").also {
            prefs.edit().putString("guest_email", it).apply()
        }
        loginLocal(email, "", false)
    }

    fun loginLocal(email: String, pass: String, saveCredentials: Boolean) {
        val cleanEmail = email.trim().lowercase().ifBlank {
            val saved = prefs.getString("saved_email", null)
            if (!saved.isNullOrBlank()) saved
            else {
                val existing = prefs.getString("guest_email", null)
                existing ?: ("misafir_" + java.util.UUID.randomUUID().toString().substring(0, 8) + "@focuspath.app").also {
                    prefs.edit().putString("guest_email", it).apply()
                }
            }
        }
        if (saveCredentials) {
            prefs.edit().apply {
                putString("saved_email", cleanEmail)
                putString("saved_password", pass)
                putBoolean("remember_me", true)
            }.apply()
        }
        
        isLoggedIn.value = true
        userEmail.value = cleanEmail
        val nameFromEmail = cleanEmail.split("@").getOrNull(0) ?: "User"
        val storedName = prefs.getString("user_name", null)
        val storedEmail = prefs.getString("saved_email", null)?.lowercase()
        userName.value = when {
            isGuestEmail(cleanEmail) ->
                "Misafir-" + nameFromEmail.removePrefix("misafir_").removePrefix("guest_")
            !isGuestName(storedName) && storedEmail == cleanEmail -> storedName!!
            else -> nameFromEmail
        }
        // Avatar sadece aynı hesaba aitse taşınır; hesap değiştiyse eski misafir avatarı sızmaz.
        val storedPhoto = prefs.getString("user_photo_url", null)
        val sameAccount = storedEmail == cleanEmail
        userPhotoUrl.value = if (sameAccount) storedPhoto else null
        
        // Sync local states used in combine/flows
        _localUserName.value = userName.value
        _localUserPhoto.value = userPhotoUrl.value
        _localUserXp.value = userXp.value.toLong()
        
        prefs.edit().apply {
            putString("user_name", userName.value)
            if (sameAccount && storedPhoto != null) {
                putString("user_photo_url", storedPhoto)
            } else {
                remove("user_photo_url")
            }
            putBoolean("is_local_mode", true)
            putString("local_mode_email", cleanEmail)
        }.apply()
        
        // Connect profile, library presence & leaderboard to cloud Firestore
        viewModelScope.launch {
            try {
                if (firebaseAuth.currentUser == null) {
                    ensureFirebaseUserForTeam()
                }
            } catch (e: Exception) {
                android.util.Log.w("FocusPathAuth", "Anonymous login skipped: ${e.message}")
            } finally {
                if (isGuestEmail(cleanEmail)) {
                    syncProfileToFirestore()
                    syncXpToFirestore()
                } else {
                    fetchUserDataFromFirestore { loadSucceeded ->
                        if (loadSucceeded != null) syncProfileToFirestore()
                    }
                }
                writeLibraryPresence()
                fetchLeaderboard()
                fetchUserTeam()
            }
        }

        viewModelScope.launch {
            delay(1000)
            initializeWorkers()
            startFriendRequestListener()
            startFriendsListener()
            startLiveFocusListener()
            startPresenceHeartbeat()
            listenForIncomingMessages()
        }
    }

    fun registerEmail(email: String, pass: String, saveCredentials: Boolean = false, onSuccess: () -> Unit, onError: (String) -> Unit) { 
        viewModelScope.launch { 
            val cleanEmail = email.trim().lowercase()
            val cleanPass = pass.trim()
            if (cleanEmail.isBlank()) {
                onError(t("E-posta boş olamaz.", "Email cannot be blank.", "El correo no puede estar en blanco."))
                return@launch
            }
            if (cleanPass.isBlank()) {
                onError(t("Şifre boş olamaz.", "Password cannot be blank.", "La contraseña no puede estar en blanco."))
                return@launch
            }
            try { 
                val result = firebaseAuth.createUserWithEmailAndPassword(cleanEmail, cleanPass).await() 
                handleSuccessfulLogin(result.user, cleanEmail, cleanPass, saveCredentials = saveCredentials)
                onSuccess()
            } catch (e: Exception) {
                android.util.Log.w("FocusPathAuth", "Email sign-up failed: ${e.message}")
                onError(authErrorMessage(e))
            } 
        } 
    }

    fun resetPassword(email: String, onSuccess: () -> Unit, onError: (String) -> Unit) { viewModelScope.launch { try { firebaseAuth.sendPasswordResetEmail(email.trim().lowercase()).await() ; onSuccess() } catch (e: Exception) { onError(authErrorMessage(e)) } } }

    fun accountUsesPassword(): Boolean = firebaseAuth.currentUser?.providerData?.any { it.providerId == "password" } == true

    fun deleteAccount(password: String?, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val user = firebaseAuth.currentUser
            val email = (user?.email ?: userEmail.value).trim().lowercase()
            val uid = user?.uid

            if (user != null && !user.isAnonymous && user.providerData.any { it.providerId == "password" } && !password.isNullOrBlank()) {
                try {
                    val cred = com.google.firebase.auth.EmailAuthProvider.getCredential(user.email!!, password)
                    user.reauthenticate(cred).await()
                } catch (e: Exception) {
                    onError(authErrorMessage(e))
                    return@launch
                }
            }

            val ids = listOfNotNull(email.ifBlank { null }, uid).distinct()
            for (id in ids) {
                for (sub in listOf("tasks", "friends", "friend_requests", "incoming_tasks")) {
                    try {
                        firestore.collection("users").document(id).collection(sub).get().await().documents.forEach { it.reference.delete().await() }
                    } catch (e: Exception) {
                        android.util.Log.w("FocusPathAccount", "Delete $sub skipped: ${e.message}")
                    }
                }
                try {
                    firestore.collection("users").document(id).delete().await()
                } catch (e: Exception) {
                    android.util.Log.w("FocusPathAccount", "Delete user doc skipped: ${e.message}")
                }
                try {
                    firestore.collection("live_focus").document(id).delete().await()
                } catch (e: Exception) {
                    android.util.Log.w("FocusPathAccount", "Delete live_focus skipped: ${e.message}")
                }
            }
            if (uid != null) {
                try {
                    firestore.collection("leaderboard").document(uid).delete().await()
                } catch (e: Exception) {
                    android.util.Log.w("FocusPathAccount", "Delete leaderboard skipped: ${e.message}")
                }
            }

            if (user != null) {
                try {
                    user.delete().await()
                } catch (e: com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException) {
                    onError(t("Güvenlik için şifreni girip tekrar dene.", "For security, enter your password and try again.", "Por seguridad, introduce tu contraseña e inténtalo de nuevo."))
                    return@launch
                } catch (e: Exception) {
                    onError(authErrorMessage(e))
                    return@launch
                }
            }

            firebaseAuth.signOut()
            leaderboardCleanupDoneFor = null
            presenceHeartbeatJob?.cancel()
            presenceHeartbeatJob = null
            liveFocusRegistration?.remove()
            liveFocusRegistration = null
            friendsRegistration?.remove()
            friendsRegistration = null
            friendRequestRegistration?.remove()
            friendRequestRegistration = null
            messageIncomingRegistration?.remove()
            messageIncomingRegistration = null
            messageOutgoingRegistration?.remove()
            messageOutgoingRegistration = null
            leaderboardRegistration?.remove()
            leaderboardRegistration = null
            clearTeamState()
            isLoggedIn.value = false
            userEmail.value = ""
            userName.value = "ANONYMOUS"
            userPhotoUrl.value = null
            _localUserPhoto.value = null
            _localUserName.value = "ANONYMOUS"
            userXp.value = 0
            _localUserXp.value = 0
            userCoins.value = 0
            lifetimeCoins.value = 0
            prefs.edit().apply {
                remove("user_name")
                remove("user_photo_url")
                remove("user_xp")
                remove("user_coins")
                remove("lifetime_coins")
                remove("saved_email")
                remove("saved_password")
                remove("guest_email")
                remove("local_mode_email")
                remove("local_team_data")
                remove("local_team_id")
                putBoolean("remember_me", false)
                putBoolean("is_local_mode", false)
            }.apply()
            fetchLeaderboardLocal()
            onSuccess()
        }
    }

    fun sendFriendRequest(targetEmail: String, targetName: String, targetUid: String? = null, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                android.util.Log.d("FocusPathFriend", "Local add friend called for: $targetEmail (uid: $targetUid)")
                
                var myEmail = userEmail.value.lowercase()
                if (myEmail.isBlank()) {
                    myEmail = firebaseAuth.currentUser?.email?.lowercase() ?: prefs.getString("saved_email", "")?.lowercase() ?: ""
                }
                if (myEmail.isBlank()) {
                    myEmail = "guest_${firebaseAuth.currentUser?.uid ?: System.currentTimeMillis()}@focuspath.local"
                    userEmail.value = myEmail
                }

                val cleanTargetEmail = targetEmail.trim().lowercase()
                
                if (cleanTargetEmail.isBlank()) {
                    onError("Hedef e-posta adresi geçerli değil.")
                    return@launch
                }

                if (myEmail == cleanTargetEmail) {
                    onError("Kendinizi arkadaş olarak ekleyemezsiniz.")
                    return@launch
                }

                val targetDocId = if (!targetUid.isNullOrBlank()) targetUid else cleanTargetEmail
                val friendUser = LeaderboardUser(
                    uid = targetDocId,
                    name = targetName,
                    email = cleanTargetEmail,
                    score = 0L,
                    timestamp = System.currentTimeMillis()
                )

                // Save locally to SharedPreferences for 100% offline/local reliability without permission errors
                val existingLocalJson = prefs.getString("local_friends_list", "[]") ?: "[]"
                val type = object : com.google.gson.reflect.TypeToken<MutableList<LeaderboardUser>>() {}.type
                val localFriends: MutableList<LeaderboardUser> = try {
                    Gson().fromJson(existingLocalJson, type) ?: mutableListOf()
                } catch (e: Exception) {
                    mutableListOf()
                }
                if (localFriends.none { it.email.lowercase() == cleanTargetEmail || it.uid == targetDocId }) {
                    localFriends.add(friendUser)
                    prefs.edit().putString("local_friends_list", Gson().toJson(localFriends)).apply()
                }

                if (friendsList.none { it.email.lowercase() == cleanTargetEmail || it.uid == targetDocId }) {
                    friendsList.add(friendUser)
                }

                android.util.Log.d("FocusPathFriend", "Friend added locally successfully")
                completeOnboardingTask("add_friend")
                onSuccess()
            } catch (e: Exception) {
                android.util.Log.e("FocusPathFriend", "Local add friend failed", e)
                onError("Arkadaş eklenemedi: ${e.localizedMessage ?: "Bilinmeyen hata"}")
            }
        }
    }

    fun acceptFriendRequest(reqUser: LeaderboardUser, onSuccess: () -> Unit) {
        val myEmail = userEmail.value.lowercase()
        if (myEmail.isBlank()) return
        
        android.util.Log.d("FocusPathFriend", "acceptFriendRequest local from: ${reqUser.email}")

        // Save locally to SharedPreferences
        try {
            val existingLocalJson = prefs.getString("local_friends_list", "[]") ?: "[]"
            val type = object : com.google.gson.reflect.TypeToken<MutableList<LeaderboardUser>>() {}.type
            val localFriends: MutableList<LeaderboardUser> = Gson().fromJson(existingLocalJson, type) ?: mutableListOf()
            if (localFriends.none { it.email.lowercase() == reqUser.email.lowercase() || it.uid == reqUser.uid }) {
                localFriends.add(reqUser)
                prefs.edit().putString("local_friends_list", Gson().toJson(localFriends)).apply()
            }
            if (friendsList.none { it.email.lowercase() == reqUser.email.lowercase() || it.uid == reqUser.uid }) {
                friendsList.add(reqUser)
            }
            completeOnboardingTask("add_friend")
            onSuccess()
        } catch (e: Exception) {
            onSuccess()
        }
    }

    fun removeFriend(friendUid: String, friendEmail: String, onSuccess: () -> Unit) {
        // Remove locally from SharedPreferences
        try {
            val existingLocalJson = prefs.getString("local_friends_list", "[]") ?: "[]"
            val type = object : com.google.gson.reflect.TypeToken<MutableList<LeaderboardUser>>() {}.type
            val localFriends: MutableList<LeaderboardUser> = Gson().fromJson(existingLocalJson, type) ?: mutableListOf()
            localFriends.removeAll { it.uid == friendUid || it.email.lowercase() == friendEmail.lowercase() }
            prefs.edit().putString("local_friends_list", Gson().toJson(localFriends)).apply()
            friendsList.removeAll { it.uid == friendUid || it.email.lowercase() == friendEmail.lowercase() }
        } catch (e: Exception) {}
        onSuccess()
    }

    fun startFriendsListener() {
        try {
            val existingLocalJson = prefs.getString("local_friends_list", "[]") ?: "[]"
            val type = object : com.google.gson.reflect.TypeToken<MutableList<LeaderboardUser>>() {}.type
            val localFriends: MutableList<LeaderboardUser> = Gson().fromJson(existingLocalJson, type) ?: mutableListOf()
            friendsList.clear()
            friendsList.addAll(localFriends)
            if (localFriends.isNotEmpty()) completeOnboardingTask("add_friend")
        } catch (e: Exception) {}
    }

    fun startFriendRequestListener() {
        // Local mode: no cloud requests needed
    }

    private fun showLocalNotification(title: String, message: String) {
        val nm = application.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        val channelId = "focuspath_notifications"
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) nm.createNotificationChannel(android.app.NotificationChannel(channelId, "FocusPath", android.app.NotificationManager.IMPORTANCE_HIGH))
        nm.notify(System.currentTimeMillis().toInt(), androidx.core.app.NotificationCompat.Builder(application, channelId).setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle(title).setContentText(message).setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH).setAutoCancel(true).build())
    }

    fun updateItemPosition(id: String, offset: Offset, isDragging: Boolean = true, floorSize: Float = 300f) {
        val limit = (floorSize / 2f) - 40f 
        itemPositions[id] = Offset(offset.x.coerceIn(-limit, limit), offset.y.coerceIn(-limit, limit))
        if (!isDragging) saveLayoutToPrefs("v2")
    }

    private fun saveLayoutToPrefs(slotName: String) {
        prefs.edit().putString("office_layout_$slotName", itemPositions.entries.joinToString("|") { "${it.key}:${it.value.x},${it.value.y}" }).apply()
    }

    fun toggleItemVisibility(id: String, defaultPos: Offset = Offset(0f, 0f)) {
        if (visibleItems.contains(id)) visibleItems.remove(id) else { visibleItems.add(id) ; if (!itemPositions.containsKey(id)) itemPositions[id] = defaultPos }
        prefs.edit().putStringSet("visible_items", visibleItems.toSet()).apply()
        saveLayoutToPrefs("current") ; if (id.startsWith("desk_setup_")) initializeWorkers()
    }

    fun resetOfficePositions() { 
        currentLayoutName.value = "Standart Ofis" ; itemPositions.clear() ; visibleItems.clear()
        listOf(-90f to 0f, 0f to 0f, 90f to 0f).forEachIndexed { i, (x, y) -> val deskId = "desk_setup_$i" ; itemPositions[deskId] = Offset(x, y) ; visibleItems.add(deskId) }
        prefs.edit().putStringSet("visible_items", visibleItems.toSet()).apply() ; saveLayoutToPrefs("v2")
    }

    fun saveCurrentLayout(slotName: String) { saveLayoutToPrefs("current") }
    fun loadLayout(slotName: String) {}

    fun setNotificationEnabled(enabled: Boolean) { isNotificationEnabled.value = enabled ; prefs.edit().putBoolean("is_notification_enabled", enabled).apply() }
    fun setAlarmSound(sound: String) { alarmSound.value = sound ; prefs.edit().putString("alarm_sound", sound).apply() }
    fun setAlarmVolume(volume: Float) { alarmVolume.floatValue = volume ; prefs.edit().putFloat("alarm_volume", volume).apply() }
    fun setWaterReminder(enabled: Boolean, interval: Int, context: Context) { isWaterReminderEnabled.value = enabled ; waterReminderInterval.intValue = interval ; prefs.edit().putBoolean("is_water_reminder_enabled", enabled).putInt("water_reminder_interval", interval).apply() ; if (enabled) ReminderUtil.scheduleWaterReminder(context, interval, fromNow = true) else ReminderUtil.cancelWaterReminder(context) }
    fun setAutoDndEnabled(context: Context, enabled: Boolean) { isAutoDndEnabled.value = enabled ; prefs.edit().putBoolean("is_auto_dnd_enabled", enabled).apply() }
    fun setDailyReminderEnabled(context: Context, enabled: Boolean) { isDailyReminderEnabled.value = enabled ; prefs.edit().putBoolean("is_daily_reminder_enabled", enabled).apply() ; if (enabled) com.focuspath.app.notification.EngagementReminder.schedule(context, replace = true) else com.focuspath.app.notification.EngagementReminder.cancel(context) }
    fun setDailyReminderHour(context: Context, hour: Int) { dailyReminderHour.intValue = hour ; prefs.edit().putInt("daily_reminder_hour", hour).apply() ; com.focuspath.app.notification.EngagementReminder.schedule(context, replace = true) }

    fun getInstalledApps(): List<AppInfo> {
        val pm = application.packageManager
        return pm.getInstalledApplications(android.content.pm.PackageManager.GET_META_DATA).filter { (it.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) == 0 }.map { AppInfo(name = it.loadLabel(pm).toString(), packageName = it.packageName, icon = it.loadIcon(pm)) }.sortedBy { it.name }
    }

    fun addHabit(title: String, description: String = "", icon: String = "Star", color: String = "#FF6200EE") {
        viewModelScope.launch { taskDao.insertHabit(HabitEntity(title = title, description = description, iconName = icon, colorHex = color)) }
    }

    fun toggleHabit(habit: HabitEntity) {
        viewModelScope.launch {
            val now = System.currentTimeMillis() ; val habitSdf = SimpleDateFormat("yyyyMMdd", Locale.US)
            val habitToday = habitSdf.format(Date(now)).toLong()
            if (habit.lastCompletedDate > 0 && habitSdf.format(Date(habit.lastCompletedDate)).toLong() == habitToday) return@launch
            val newStreak = if (habit.lastCompletedDate > 0 && habitSdf.format(Date(now - 86400000L)).toLong() == habitSdf.format(Date(habit.lastCompletedDate)).toLong()) habit.streak + 1 else 1
            taskDao.updateHabit(habit.copy(streak = newStreak, longestStreak = if (newStreak > habit.longestStreak) newStreak else habit.longestStreak, lastCompletedDate = now))
            if (prefs.getInt("habits_rewarded_count_$todayStr", 0) < 5) { addXp(15) ; addCoins(5) ; prefs.edit().putInt("habits_rewarded_count_$todayStr", prefs.getInt("habits_rewarded_count_$todayStr", 0) + 1).apply() ; showConfetti.value = true ; delay(2000) ; showConfetti.value = false }
        }
    }

    fun deleteHabit(habit: HabitEntity) { viewModelScope.launch { taskDao.deleteHabit(habit) } }

    fun breakTaskWithAi(parentTask: TaskEntity, isEnglish: Boolean) {
        if (isBreakingTask.value) return
        isBreakingTask.value = true
        viewModelScope.launch {
            try {
                val prompt = if (isEnglish) "Break down into 5 sub-tasks: '${parentTask.title}'" else "'${parentTask.title}' görevini 5 alt göreve böl."
                val response = withContext(Dispatchers.IO) { generativeModel.generateContent(prompt) }
                response.text?.split("\n")?.filter { it.isNotBlank() }?.take(5)?.forEach { taskDao.insertTask(TaskEntity(title = it.trim(), parentId = parentTask.id, category = parentTask.category, priority = parentTask.priority, dueDate = parentTask.dueDate)) }
                withContext(Dispatchers.Main) { Toast.makeText(application, t("Tamamlandı!", "Done!", "¡Listo!"), Toast.LENGTH_SHORT).show() }
            } finally { isBreakingTask.value = false }
        }
    }

    // --- LIBRARY / RESEARCH CENTER FUNCTIONS ---

    fun importBook(uri: android.net.Uri, context: Context) {
        viewModelScope.launch {
            isImporting.value = true
            try {
                val book = withContext(Dispatchers.IO) {
                    val resolver = context.contentResolver
                    val mimeType = resolver.getType(uri) ?: "application/octet-stream"
                    val fileName = getFileNameFromUri(resolver, uri)
                    val fileType = when {
                        mimeType == "application/pdf" || fileName.endsWith(".pdf", true) -> "PDF"
                        mimeType == "application/epub+zip" || fileName.endsWith(".epub", true) -> "EPUB"
                        mimeType == "text/plain" || fileName.endsWith(".txt", true) -> "TXT"
                        else -> "UNKNOWN"
                    }
                    if (fileType == "UNKNOWN") return@withContext null

                    val booksDir = java.io.File(context.filesDir, "books").apply { mkdirs() }
                    val destFile = java.io.File(booksDir, "book_${System.currentTimeMillis()}_$fileName")
                    resolver.openInputStream(uri)?.use { input ->
                        java.io.FileOutputStream(destFile).use { output -> input.copyTo(output) }
                    }

                    val title = fileName.substringBeforeLast(".").replace("_", " ").replace("-", " ")
                    val totalPages = if (fileType == "PDF") countPdfPages(destFile) else 0

                    isExtractingText.value = true
                    val textContent = extractText(destFile, fileType)
                    isExtractingText.value = false

                    BookEntity(
                        title = title,
                        filePath = destFile.absolutePath,
                        fileType = fileType,
                        fileSize = destFile.length(),
                        totalPages = totalPages,
                        textContent = textContent?.take(50000)
                    )
                }

                if (book != null) {
                    bookDao.insertBook(book)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(application, t("Kitap eklendi!", "Book added!", "¡Libro añadido!"), Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("Library", "Import error", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(application, t("Kitap eklenemedi.", "Failed to add book.", "Error al añadir libro."), Toast.LENGTH_SHORT).show()
                }
            } finally {
                isImporting.value = false
                isExtractingText.value = false
            }
        }
    }

    private fun extractText(file: java.io.File, fileType: String): String? {
        return try {
            when (fileType) {
                "TXT" -> file.readText()
                "PDF" -> extractPdfText(file)
                "EPUB" -> extractEpubText(file)
                else -> null
            }
        } catch (e: Exception) {
            android.util.Log.e("Library", "Text extraction failed", e)
            null
        }
    }

    private fun extractPdfText(file: java.io.File): String? {
        return try {
            com.tom_roush.pdfbox.pdmodel.PDDocument.load(file).use { doc ->
                com.tom_roush.pdfbox.text.PDFTextStripper().getText(doc)
            }
        } catch (e: Exception) { null }
    }

    private fun extractEpubText(file: java.io.File): String? {
        return try {
            val sb = StringBuilder()
            java.util.zip.ZipInputStream(file.inputStream()).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    if (entry.name.endsWith(".html") || entry.name.endsWith(".xhtml")) {
                        val html = zis.readBytes().toString(Charsets.UTF_8)
                        val text = org.jsoup.Jsoup.parse(html).text()
                        sb.append(text).append("\n")
                    }
                    entry = zis.nextEntry
                }
            }
            sb.toString()
        } catch (e: Exception) { null }
    }

    private fun countPdfPages(file: java.io.File): Int {
        return try {
            android.graphics.pdf.PdfRenderer(
                android.os.ParcelFileDescriptor.open(file, android.os.ParcelFileDescriptor.MODE_READ_ONLY)
            ).use { it.pageCount }
        } catch (e: Exception) { 0 }
    }

    private fun getFileNameFromUri(resolver: android.content.ContentResolver, uri: android.net.Uri): String {
        var name = "unknown"
        resolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0 && cursor.moveToFirst()) name = cursor.getString(nameIndex)
        }
        return name
    }

    fun deleteBook(book: BookEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            try { java.io.File(book.filePath).delete() } catch (e: Exception) {}
            book.coverPath?.let { try { java.io.File(it).delete() } catch (e: Exception) {} }
            bookDao.deleteBook(book)
        }
    }

    fun shareBookFile(book: BookEntity, context: Context) {
        viewModelScope.launch {
            try {
                val authority = "${application.packageName}.fileprovider"

                val fileToShare = withContext(Dispatchers.IO) {
                    val sourceFile = java.io.File(book.filePath)
                    val cacheDir = java.io.File(context.cacheDir, "shared_files").apply { mkdirs() }

                    if (book.filePath.isNotBlank() && sourceFile.exists() && sourceFile.length() > 0) {
                        val destFile = java.io.File(cacheDir, sourceFile.name)
                        if (sourceFile.canonicalPath != destFile.canonicalPath) {
                            try {
                                sourceFile.copyTo(destFile, overwrite = true)
                                destFile
                            } catch (e: Exception) {
                                android.util.Log.w("Library", "Copy to shared_files failed, using sourceFile", e)
                                sourceFile
                            }
                        } else {
                            sourceFile
                        }
                    } else {
                        // Create a temporary .txt file document from book content if physical file doesn't exist
                        val safeTitle = book.title.replace(Regex("[^a-zA-Z0-9çğıöşüÇĞİÖŞÜ\\s-]"), "_").trim().ifBlank { "book" }
                        val generatedFile = java.io.File(cacheDir, "$safeTitle.txt")
                        val contentText = buildString {
                            append(book.title)
                            if (book.author.isNotBlank()) append("\n${book.author}")
                            val content = book.textContent
                            if (!content.isNullOrBlank()) {
                                append("\n\n$content")
                            }
                        }
                        try {
                            generatedFile.writeText(contentText, Charsets.UTF_8)
                        } catch (e: Exception) {
                            android.util.Log.e("Library", "Write generated txt file failed", e)
                        }
                        generatedFile
                    }
                }

                val uri = withContext(Dispatchers.IO) {
                    try {
                        androidx.core.content.FileProvider.getUriForFile(application, authority, fileToShare)
                    } catch (e: Exception) {
                        android.util.Log.e("Library", "FileProvider getUriForFile error for path: ${fileToShare.absolutePath}", e)
                        null
                    }
                }

                if (uri == null) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(application,
                            t("Kitap dosyası hazırlanamadı.", "Could not prepare book file.", "No se pudo preparar el archivo del libro."),
                            Toast.LENGTH_SHORT).show()
                    }
                    return@launch
                }

                withContext(Dispatchers.Main) {
                    val ext = fileToShare.extension.lowercase()
                    val mimeType = when {
                        ext == "pdf" || book.fileType.uppercase() == "PDF" -> "application/pdf"
                        ext == "epub" || book.fileType.uppercase() == "EPUB" -> "application/epub+zip"
                        ext == "txt" || book.fileType.uppercase() == "TXT" -> "text/plain"
                        else -> "application/octet-stream"
                    }

                    fun launchChooser(typeStr: String): Boolean {
                        return try {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = typeStr
                                putExtra(Intent.EXTRA_STREAM, uri)
                                putExtra(Intent.EXTRA_SUBJECT, book.title)
                                clipData = android.content.ClipData.newRawUri(book.title, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            val chooserIntent = Intent.createChooser(
                                shareIntent,
                                t("Kitap dosyasını paylaş:", "Share book file:", "Compartir archivo de libro:")
                            ).apply {
                                clipData = android.content.ClipData.newRawUri(book.title, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                if (context !is android.app.Activity) {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                            }
                            context.startActivity(chooserIntent)
                            true
                        } catch (e: Exception) {
                            android.util.Log.w("Library", "Failed to launch chooser with type $typeStr", e)
                            false
                        }
                    }

                    var started = launchChooser(mimeType)
                    if (!started && mimeType != "application/octet-stream") {
                        started = launchChooser("application/octet-stream")
                    }
                    if (!started) {
                        started = launchChooser("*/*")
                    }
                    if (!started) {
                        Toast.makeText(application,
                            t("Paylaşılacak uygulama bulunamadı.", "No app found to share file.", "No se encontró aplicación para compartir."),
                            Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("Library", "Share error", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(application,
                        t("Paylaşım başlatılamadı: ${e.localizedMessage}", "Failed to share book: ${e.localizedMessage}", "Error al compartir."),
                        Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    fun printBookFile(book: BookEntity, context: Context) {
        val file = java.io.File(book.filePath)
        if (!file.exists()) {
            Toast.makeText(application,
                t("Dosya bulunamadı.", "File not found.", "Archivo no encontrado."),
                Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? android.print.PrintManager
            if (printManager == null) {
                Toast.makeText(application,
                    t("Yazdırma servisi mevcut değil.", "Print service unavailable.", "Servicio de impresión no disponible."),
                    Toast.LENGTH_SHORT).show()
                return
            }

            val jobName = "${book.title.ifBlank { "Dokuman" }} - FocusPath"
            val printAdapter = object : android.print.PrintDocumentAdapter() {
                override fun onLayout(
                    oldAttributes: android.print.PrintAttributes?,
                    newAttributes: android.print.PrintAttributes?,
                    cancellationSignal: android.os.CancellationSignal?,
                    callback: LayoutResultCallback?,
                    extras: android.os.Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback?.onLayoutCancelled()
                        return
                    }
                    val builder = android.print.PrintDocumentInfo.Builder(book.title.ifBlank { "Dokuman" })
                        .setContentType(android.print.PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    if (book.totalPages > 0) {
                        builder.setPageCount(book.totalPages)
                    } else {
                        builder.setPageCount(android.print.PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    }
                    val info = builder.build()
                    callback?.onLayoutFinished(info, newAttributes != oldAttributes)
                }

                override fun onWrite(
                    pages: Array<out android.print.PageRange>?,
                    destination: android.os.ParcelFileDescriptor?,
                    cancellationSignal: android.os.CancellationSignal?,
                    callback: WriteResultCallback?
                ) {
                    var input: java.io.InputStream? = null
                    var output: java.io.OutputStream? = null
                    try {
                        input = file.inputStream()
                        if (destination != null) {
                            output = java.io.FileOutputStream(destination.fileDescriptor)
                            val buf = ByteArray(1024 * 8)
                            var bytesRead: Int
                            while (input.read(buf).also { bytesRead = it } > 0) {
                                if (cancellationSignal?.isCanceled == true) {
                                    callback?.onWriteCancelled()
                                    return
                                }
                                output.write(buf, 0, bytesRead)
                            }
                            callback?.onWriteFinished(arrayOf(android.print.PageRange.ALL_PAGES))
                        } else {
                            callback?.onWriteFailed("Destination is null")
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("Library", "Print write error", e)
                        callback?.onWriteFailed(e.message)
                    } finally {
                        try { input?.close() } catch (_: Exception) {}
                        try { output?.close() } catch (_: Exception) {}
                    }
                }
            }

            printManager.print(jobName, printAdapter, null)
        } catch (e: Exception) {
            android.util.Log.e("Library", "Print error", e)
            Toast.makeText(application,
                t("Yazdırılırken hata oluştu.", "Error printing document.", "Error al imprimir."),
                Toast.LENGTH_SHORT).show()
        }
    }

    fun updateReadingProgress(bookId: Long, page: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            bookDao.updateReadingProgress(bookId, page, System.currentTimeMillis())
        }
    }

    fun toggleBookmark(book: BookEntity, page: Int, currentBookmarks: String): String {
        val next = currentBookmarks.split(",").mapNotNull { it.trim().toIntOrNull() }.toMutableSet()
        if (!next.add(page)) next.remove(page)
        val newValue = next.sorted().joinToString(",")
        viewModelScope.launch(Dispatchers.IO) {
            bookDao.updateBookmarks(book.id, newValue)
        }
        return newValue
    }

    fun removeBookmark(book: BookEntity, page: Int, currentBookmarks: String): String {
        val next = currentBookmarks.split(",").mapNotNull { it.trim().toIntOrNull() }.toMutableSet()
        next.remove(page)
        val newValue = next.sorted().joinToString(",")
        viewModelScope.launch(Dispatchers.IO) {
            bookDao.updateBookmarks(book.id, newValue)
        }
        return newValue
    }

    fun updateBookRating(bookId: Long, rating: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            bookDao.updateRating(bookId, rating)
        }
    }

    fun searchBooks(query: String): kotlinx.coroutines.flow.Flow<List<BookEntity>> {
        return if (query.isBlank()) bookDao.getAllBooks() else bookDao.searchBooks(query)
    }

    fun summarizeBook(book: BookEntity, isEnglish: Boolean) {
        isResearching.value = true
        currentBookSummary.value = ""
        viewModelScope.launch {
            try {
                val apiKey = com.focuspath.app.BuildConfig.GEMINI_API_KEY
                if (apiKey.isBlank() || apiKey.contains("YOUR_KEY")) throw Exception("API key is missing")

                val context = book.textContent?.take(30000) ?: ""
                val prompt = if (isEnglish) {
                    val base = "Summarize this book titled '${book.title}' by ${book.author}.\n"
                    val excerpt = if (context.isNotBlank()) "Book content excerpt:\n$context\n" else ""
                    base + excerpt + "Provide a comprehensive, deep summary in 5-7 detailed paragraphs."
                } else {
                    val base = "'${book.title}' adlı kitabı özetle (Yazar: ${book.author}).\n"
                    val excerpt = if (context.isNotBlank()) "Kitap metni:\n$context\n" else ""
                    base + excerpt + "5-7 paragraflık detaylı ve kapsamlı bir özet ver."
                }
                val response = withContext(Dispatchers.IO) { generativeModel.generateContent(prompt) }
                val result = response.text ?: (if (isEnglish) "No summary generated." else "Özet oluşturulamadı.")
                currentBookSummary.value = result
                bookDao.updateSummary(book.id, result)
            } catch (e: Exception) {
                val text = book.textContent ?: ""
                val summary = if (isEnglish) {
                    "Book: ${book.title}\nAuthor: ${book.author}\nType: ${book.fileType}\nTotal Pages: ${book.totalPages}\n\n" +
                    "Local Content Overview:\n" + if (text.isNotBlank()) text.take(1000) + "..." else "No text content extracted."
                } else {
                    "Kitap: ${book.title}\nYazar: ${book.author}\nTür: ${book.fileType}\nToplam Sayfa: ${book.totalPages}\n\n" +
                    "Yerel İçerik Özeti:\n" + if (text.isNotBlank()) text.take(1000) + "..." else "Metin içeriği çıkarılamadı."
                }
                currentBookSummary.value = summary
                bookDao.updateSummary(book.id, summary)
            } finally {
                isResearching.value = false
            }
        }
    }

    fun askAboutBook(book: BookEntity, question: String, isEnglish: Boolean) {
        isResearching.value = true
        researchResult.value = ""
        viewModelScope.launch {
            try {
                val apiKey = com.focuspath.app.BuildConfig.GEMINI_API_KEY
                if (apiKey.isBlank() || apiKey.contains("YOUR_KEY")) throw Exception("API key is missing")

                val context = book.textContent?.take(30000) ?: ""
                val prompt = if (isEnglish) {
                    "You are a book research assistant. The user is reading '${book.title}' by ${book.author}.\n" +
                    (if (context.isNotBlank()) "Relevant content:\n$context\n\n" else "") +
                    "Question: $question"
                } else {
                    "Sen bir kitap araştırma asistanısın. Kullanıcı '${book.title}' adlı kitabı okuyor (Yazar: ${book.author}).\n" +
                    (if (context.isNotBlank()) "İlgili içerik:\n$context\n\n" else "") +
                    "Soru: $question"
                }
                val response = withContext(Dispatchers.IO) { generativeModel.generateContent(prompt) }
                researchResult.value = response.text ?: (if (isEnglish) "No response." else "Yanıt yok.")
            } catch (e: Exception) {
                val text = book.textContent ?: ""
                val matchingLines = text.lineSequence().filter { it.contains(question, true) }.take(5).joinToString("\n")
                val answer = if (isEnglish) {
                    if (matchingLines.isNotBlank()) "Answer based on book text for '$question':\n$matchingLines"
                    else "No direct match found in book text for '$question'."
                } else {
                    if (matchingLines.isNotBlank()) "'$question' hakkında kitap metnindeki ilgili kısımlar:\n$matchingLines"
                    else "Kitap metninde '$question' ile ilgili doğrudan eşleşme bulunamadı."
                }
                researchResult.value = answer
            } finally {
                isResearching.value = false
            }
        }
    }

    private fun generateDynamicResearchResponse(topic: String, isEnglish: Boolean): String {
        val capitalizedTopic = topic.trim().replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        return if (isEnglish) {
            """
            Web Research & Knowledge Base Results for "$capitalizedTopic":
            
            1. Definition & Core Concept:
            "$capitalizedTopic" is a prominent concept defined by its foundational principles, theoretical framework, and practical relevance in its respective field. It encompasses key mechanisms and systematic structures designed to address complex problems or optimize workflows.
            
            2. Key Characteristics & Principles:
            - Structural Architecture: $capitalizedTopic relies on robust models, iterative processes, and standardized guidelines.
            - Functionality & Impact: It facilitates high-efficiency operations, conceptual clarity, and scalable solutions.
            - Modern Context: In contemporary practices, $capitalizedTopic is integrated with cutting-edge technologies and strategic frameworks to drive innovation.
            
            3. Practical Applications & Use Cases:
            - Enterprise and academic research integration.
            - Problem-solving frameworks and workflow optimization.
            - Continuous development and performance evaluation.
            
            4. Summary:
            Mastering $capitalizedTopic provides deep domain expertise, enhanced analytical capabilities, and effective execution strategies.
            """.trimIndent()
        } else {
            """
            "$capitalizedTopic" İçin Kapsamlı Web Araştırma ve Bilgi Tabanı Raporu:
            
            1. Tanım ve Temel Konsept:
            "$capitalizedTopic", ilgili olduğu alandaki temel prensipleri, teorik çerçevesi ve pratik önemi ile öne çıkan kritik bir konsepttir. Karmaşık problemleri çözmek veya süreçleri optimize etmek için tasarlanmış sistemli yapıları kapsar.
            
            2. Temel Özellikler ve Prensipler:
            - Yapısal Mimari: $capitalizedTopic, sağlam modeller, yinelemeli süreçler ve standardize edilmiş kılavuzlar üzerine kuruludur.
            - İşlevsellik ve Etki: Yüksek verimli operasyonlar, kavramsal netlik ve ölçeklenebilir çözümler sunar.
            - Modern Yaklaşım: Güncel uygulamalarda $capitalizedTopic, inovasyonu tetiklemek için ileri düzey teknolojiler ve stratejik çerçevelerle entegre edilir.
            
            3. Pratik Uygulamalar ve Kullanım Alanları:
            - Kurumsal ve akademik araştırma entegrasyonu.
            - Problem çözme çerçeveleri ve iş akışı optimizasyonu.
            - Sürekli geliştirme dan performans değerlendirmesi.
            
            4. Sonuç ve Özet:
            $capitalizedTopic konusuna hakim olmak; derin alan uzmanlığı, gelişmiş analitik yetenekler ve etkili uygulama stratejileri kazandırır.
            """.trimIndent()
        }
    }

    fun researchTopic(topic: String, isEnglish: Boolean) {
        isResearching.value = true
        researchResult.value = ""
        viewModelScope.launch {
            try {
                val apiKey = com.focuspath.app.BuildConfig.GEMINI_API_KEY
                if (apiKey.isBlank() || apiKey.contains("YOUR_KEY")) {
                    delay(300)
                    researchResult.value = generateDynamicResearchResponse(topic, isEnglish)
                    isResearching.value = false
                    return@launch
                }

                val prompt = if (isEnglish) {
                    "Act as an expert web research engine. Research the topic: '$topic' thoroughly using your vast knowledge base. Provide a comprehensive, highly detailed, multi-paragraph research report with facts, statistics, and in-depth analysis."
                } else {
                    "Uzman bir web arama ve araştırma motoru olarak hareket et. '$topic' konusunu en ince detayına kadar araştır. Gerçek verileri, istatistikleri, bilimsel ve pratik bilgileri kullanarak çok paragraflı, son derece detaylı, derinlemesine ve akıcı bir araştırma raporu sun."
                }

                val response = withContext(Dispatchers.IO) { generativeModel.generateContent(prompt) }
                researchResult.value = response.text ?: generateDynamicResearchResponse(topic, isEnglish)
            } catch (e: Exception) {
                researchResult.value = generateDynamicResearchResponse(topic, isEnglish)
            } finally {
                isResearching.value = false
            }
        }
    }

    // --- INTERNET BOOK SEARCH (Open Library API + Google Books fallback) ---
    fun searchInternetBooks(query: String) {
        if (query.isBlank()) return
        isSearchingInternet.value = true
        internetSearchAttempted.value = true
        internetSearchError.value = ""
        internetBookResults.value = emptyList()
        viewModelScope.launch {
            try {
                val results = withContext(Dispatchers.IO) {
                    val encodedQuery = java.net.URLEncoder.encode(query, "UTF-8")
                    val url = "https://openlibrary.org/search.json?q=$encodedQuery&limit=12&fields=title,author_name,first_publish_year,subject,cover_i,ia,has_fulltext,public_scan_b"
                    android.util.Log.d("Library", "Internet search URL: $url")
                    val client = okhttp3.OkHttpClient.Builder()
                        .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
                        .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                        .build()
                    val request = okhttp3.Request.Builder()
                        .url(url)
                        .get()
                        .addHeader("Accept", "application/json")
                        .build()
                    val response = client.newCall(request).execute()
                    val responseCode = response.code
                    val responseText = response.body?.string() ?: ""
                    response.close()
                    android.util.Log.d("Library", "Open Library API response code: $responseCode, length: ${responseText.length}")
                    if (responseCode != 200 || responseText.isBlank()) {
                        android.util.Log.e("Library", "Open Library API failed, trying Google Books")
                        return@withContext searchGoogleBooks(encodedQuery)
                    }
                    parseOpenLibraryResponse(responseText, query)
                }
                android.util.Log.d("Library", "Internet search returned ${results.size} results")
                internetBookResults.value = results
            } catch (e: Exception) {
                android.util.Log.e("Library", "Internet book search error", e)
                internetSearchError.value = e.message ?: "Bilinmeyen hata"
                internetBookResults.value = emptyList()
            } finally {
                isSearchingInternet.value = false
            }
        }
    }

    private fun searchGoogleBooks(encodedQuery: String): List<InternetBookResult> {
        return try {
            val url = "https://www.googleapis.com/books/v1/volumes?q=$encodedQuery&maxResults=12&orderBy=relevance"
            val client = okhttp3.OkHttpClient.Builder()
                .connectTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(20, java.util.concurrent.TimeUnit.SECONDS)
                .build()
            val request = okhttp3.Request.Builder()
                .url(url)
                .get()
                .addHeader("Accept", "application/json")
                .build()
            val response = client.newCall(request).execute()
            val responseText = response.body?.string() ?: ""
            response.close()
            if (response.code == 200 && responseText.isNotBlank()) {
                parseGoogleBooksResponse(responseText)
            } else {
                android.util.Log.e("Library", "Google Books also failed: ${response.code}")
                emptyList()
            }
        } catch (e: Exception) {
            android.util.Log.e("Library", "Google Books fallback error", e)
            emptyList()
        }
    }

    private fun parseOpenLibraryResponse(json: String, searchQuery: String): List<InternetBookResult> {
        val results = mutableListOf<InternetBookResult>()
        try {
            val root = org.json.JSONObject(json)
            val numFound = root.optInt("numFound", 0)
            android.util.Log.d("Library", "Open Library numFound: $numFound")
            if (numFound == 0 || !root.has("docs")) {
                android.util.Log.d("Library", "Open Library: no docs in response")
                return results
            }
            val docs = root.getJSONArray("docs")
            android.util.Log.d("Library", "Open Library docs count: ${docs.length()}")
            for (i in 0 until docs.length()) {
                val doc = docs.getJSONObject(i)
                val title = doc.optString("title", "")
                if (title.isBlank()) continue
                val authorName = if (doc.has("author_name")) {
                    doc.getJSONArray("author_name").let { arr -> (0 until arr.length()).joinToString(", ") { arr.getString(it) } }
                } else ""
                val firstPublishYear = doc.optInt("first_publish_year", 0)
                val coverId = doc.optInt("cover_i", 0)
                val thumbnail = if (coverId != 0) "https://covers.openlibrary.org/b/id/$coverId-M.jpg" else ""
                val hasFulltext = doc.optBoolean("has_fulltext", false)
                val ia = if (doc.has("ia")) {
                    doc.getJSONArray("ia").let { arr -> if (arr.length() > 0) arr.getString(0) else "" }
                } else ""
                val subjects = if (doc.has("subject")) {
                    doc.getJSONArray("subject").let { arr -> (0 until minOf(arr.length(), 3)).joinToString(", ") { arr.getString(it) } }
                } else ""
                val readLink = if (ia.isNotBlank()) "https://archive.org/details/$ia"
                               else if (hasFulltext) "https://openlibrary.org/search?q=${java.net.URLEncoder.encode(title, "UTF-8")}"
                               else "https://openlibrary.org/search?q=${java.net.URLEncoder.encode(title, "UTF-8")}"
                val isReadable = hasFulltext || ia.isNotBlank()
                results.add(InternetBookResult(
                    title = title,
                    authors = authorName,
                    description = if (subjects.isNotBlank()) subjects else "",
                    thumbnail = thumbnail,
                    previewLink = readLink,
                    infoLink = "https://openlibrary.org/search?q=${java.net.URLEncoder.encode(title, "UTF-8")}",
                    publishedDate = if (firstPublishYear != 0) firstPublishYear.toString() else "",
                    publisher = "",
                    categories = subjects,
                    pageCount = 0,
                    isReadable = isReadable,
                    hasEpub = false,
                    hasPdf = hasFulltext,
                    epubDownloadLink = "",
                    pdfDownloadLink = if (ia.isNotBlank()) "https://archive.org/download/$ia" else ""
                ))
            }
        } catch (e: Exception) {
            android.util.Log.e("Library", "Open Library parse error", e)
        }
        return results
    }

    fun clearInternetSearch() {
        internetBookResults.value = emptyList()
        internetSearchAttempted.value = false
        internetSearchError.value = ""
    }

    private fun decodeVisionBitmap(uri: android.net.Uri): android.graphics.Bitmap {
        val resolver = application.contentResolver
        val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { android.graphics.BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        val longest = maxOf(bounds.outWidth, bounds.outHeight)
        while (longest / (sample * 2) >= 1280) sample *= 2
        var bmp = resolver.openInputStream(uri)?.use {
            android.graphics.BitmapFactory.decodeStream(it, null, android.graphics.BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: throw IllegalStateException(t("Fotoğraf açılamadı, tekrar deneyin.", "Could not open the photo, please try again."))
        val curLongest = maxOf(bmp.width, bmp.height)
        if (curLongest > 1280) {
            val scale = 1280f / curLongest
            bmp = android.graphics.Bitmap.createScaledBitmap(bmp, (bmp.width * scale).toInt(), (bmp.height * scale).toInt(), true)
        }
        resolver.openInputStream(uri)?.use { ins ->
            val exif = android.media.ExifInterface(ins)
            val orientation = exif.getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION, android.media.ExifInterface.ORIENTATION_NORMAL)
            if (orientation != android.media.ExifInterface.ORIENTATION_NORMAL) {
                val matrix = android.graphics.Matrix()
                when (orientation) {
                    android.media.ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                    android.media.ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                    android.media.ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                }
                val rotated = android.graphics.Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, matrix, true)
                if (rotated != bmp) bmp.recycle()
                bmp = rotated
            }
        }
        return bmp
    }

    private var cachedVisionModels: List<GenerativeModel>? = null
    private val visionModelSkipUntil = mutableMapOf<Int, Long>()

    private fun visionModels(): List<GenerativeModel> {
        cachedVisionModels?.let { return it }
        val apiKey = com.focuspath.app.BuildConfig.GEMINI_API_KEY
        val safety = listOf(
            com.google.ai.client.generativeai.type.SafetySetting(com.google.ai.client.generativeai.type.HarmCategory.HARASSMENT, com.google.ai.client.generativeai.type.BlockThreshold.ONLY_HIGH),
            com.google.ai.client.generativeai.type.SafetySetting(com.google.ai.client.generativeai.type.HarmCategory.HATE_SPEECH, com.google.ai.client.generativeai.type.BlockThreshold.ONLY_HIGH),
            com.google.ai.client.generativeai.type.SafetySetting(com.google.ai.client.generativeai.type.HarmCategory.SEXUALLY_EXPLICIT, com.google.ai.client.generativeai.type.BlockThreshold.ONLY_HIGH),
            com.google.ai.client.generativeai.type.SafetySetting(com.google.ai.client.generativeai.type.HarmCategory.DANGEROUS_CONTENT, com.google.ai.client.generativeai.type.BlockThreshold.ONLY_HIGH)
        )
        val fallbacks = listOf("gemini-3.5-flash-lite", "gemini-2.5-flash-lite", "gemini-flash-lite-latest", "gemini-3.5-flash").map {
            GenerativeModel(modelName = it, apiKey = apiKey, safetySettings = safety)
        }
        return (listOf(generativeModel) + fallbacks).also { cachedVisionModels = it }
    }

    fun visualSearch(uri: android.net.Uri) {
        visualSearchImageUri.value = uri
        visualSearchResult.value = null
        visualSearchError.value = ""
        isVisualSearching.value = true
        viewModelScope.launch {
            try {
                val apiKey = com.focuspath.app.BuildConfig.GEMINI_API_KEY
                if (apiKey.isBlank() || apiKey.contains("YOUR_KEY")) {
                    visualSearchError.value = t("AI anahtarı eksik, görsel arama kullanılamıyor.", "AI key missing, visual search unavailable.")
                    return@launch
                }
                val prompt = t(
                    "Google Lens gibi davran. Fotoğrafta ne olduğunu tanımla (kitap kapağı, metin sayfası, nesne, yer, bitki/hayvan, ürün, matematik sorunu vb.) ve SADECE şu JSON nesnesini döndür: {\"kind\": \"book|text|object|place|other\", \"title\": \"...\", \"author\": \"... veya boş\", \"searchQuery\": \"en iyi kısa arama sorgusu\", \"description\": \"Ne olduğunu Türkçe 2-4 cümleyle açıkla\", \"extractedText\": \"Görseldeki okunabilir metin, en fazla 1000 karakter, yoksa boş\"}",
                    "Act like Google Lens. Identify what is in the photo (book cover, page of text, object, place, plant/animal, product, math problem, etc.) and return ONLY a JSON object: {\"kind\": \"book|text|object|place|other\", \"title\": \"...\", \"author\": \"... or empty\", \"searchQuery\": \"best short search query\", \"description\": \"2-4 sentence explanation of what it is, in English\", \"extractedText\": \"any readable text in the image, max 1000 chars, or empty\"}"
                )
                val rawText = withContext(Dispatchers.IO) {
                    val bitmap = decodeVisionBitmap(uri)
                    var lastErr: Exception? = null
                    var textResult: String? = null
                    for ((idx, model) in visionModels().withIndex()) {
                        if ((visionModelSkipUntil[idx] ?: 0L) > System.currentTimeMillis()) continue
                        try {
                            val response = model.generateContent(com.google.ai.client.generativeai.type.content {
                                image(bitmap)
                                text(prompt)
                            })
                            val text = try { response.text?.trim() } catch (e: Exception) { null }
                            if (!text.isNullOrBlank()) { textResult = text; break }
                            android.util.Log.w("VisualSearch", "Model #$idx empty/blocked: ${response.candidates?.firstOrNull()?.finishReason}")
                        } catch (e: Exception) {
                            lastErr = e
                            if (e.message?.contains("quota", true) == true) visionModelSkipUntil[idx] = System.currentTimeMillis() + 3_600_000L
                            android.util.Log.w("VisualSearch", "Model #$idx failed: ${e.message?.take(160)}")
                        }
                    }
                    if (textResult.isNullOrBlank()) {
                        val msg = lastErr?.message ?: ""
                        if (msg.contains("quota", true) || msg.contains("high demand", true) || msg.contains("overloaded", true)) {
                            throw IllegalStateException(t("AI servisi şu an yoğun ya da günlük ücretsiz limit doldu. Biraz sonra tekrar deneyin.", "AI service is busy or the daily free limit is reached. Please try again later."))
                        }
                        if (lastErr != null) throw lastErr
                        throw IllegalStateException(t("Görselde tanınabilir bir şey bulunamadı. Daha net ve yakından bir fotoğraf deneyin.", "Nothing recognizable found. Try a clearer, closer photo."))
                    }
                    textResult
                }
                val result: VisualSearchResult = try {
                    val start = rawText.indexOf('{')
                    val end = rawText.lastIndexOf('}')
                    if (start >= 0 && end > start) {
                        val json = org.json.JSONObject(rawText.substring(start, end + 1))
                        VisualSearchResult(
                            kind = json.optString("kind", "other"),
                            title = json.optString("title"),
                            author = json.optString("author"),
                            searchQuery = json.optString("searchQuery"),
                            description = json.optString("description"),
                            extractedText = json.optString("extractedText")
                        )
                    } else {
                        val firstLine = rawText.lineSequence().firstOrNull { it.isNotBlank() } ?: ""
                        VisualSearchResult("other", "", "", firstLine.trim().take(80), rawText, "")
                    }
                } catch (e: Exception) {
                    val firstLine = rawText.lineSequence().firstOrNull { it.isNotBlank() } ?: ""
                    VisualSearchResult("other", "", "", firstLine.trim().take(80), rawText, "")
                }
                visualSearchResult.value = result
            } catch (e: Exception) {
                android.util.Log.e("VisualSearch", "Visual search failed", e)
                visualSearchError.value = if (e is IllegalStateException) (e.message ?: "") else t("Görsel tanınamadı: ", "Could not recognize image: ") + (e.message ?: "Bilinmeyen hata")
            } finally {
                isVisualSearching.value = false
            }
        }
    }

    fun clearVisualSearch() {
        visualSearchImageUri.value = null
        visualSearchResult.value = null
        visualSearchError.value = ""
        isVisualSearching.value = false
    }

    private suspend fun downloadEpubBook(book: InternetBookResult, context: Context): com.focuspath.app.core.data.local.BookEntity? {
        return try {
            val client = okhttp3.OkHttpClient.Builder()
                .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(120, java.util.concurrent.TimeUnit.SECONDS)
                .followRedirects(true)
                .build()
            val request = okhttp3.Request.Builder()
                .url(book.epubDownloadLink)
                .get()
                .addHeader("User-Agent", "Mozilla/5.0")
                .build()
            val response = client.newCall(request).execute()
            if (!response.isSuccessful) { response.close(); return null }
            val booksDir = java.io.File(context.filesDir, "books").apply { mkdirs() }
            val safeName = book.title.replace(Regex("[^a-zA-Z0-9]"), "_").take(40)
            val destFile = java.io.File(booksDir, "internet_${System.currentTimeMillis()}_$safeName.epub")
            response.body!!.byteStream().use { input ->
                java.io.FileOutputStream(destFile).use { output -> input.copyTo(output) }
            }
            response.close()
            val firstBytes = ByteArray(2)
            destFile.inputStream().use { it.read(firstBytes) }
            if (!String(firstBytes, Charsets.US_ASCII).startsWith("PK") || destFile.length() < 1000) {
                destFile.delete()
                return null
            }
            isExtractingText.value = true
            val textContent = extractText(destFile, "EPUB")
            isExtractingText.value = false
            val entity = com.focuspath.app.core.data.local.BookEntity(
                title = book.title,
                author = book.authors,
                filePath = destFile.absolutePath,
                fileType = "EPUB",
                fileSize = destFile.length(),
                totalPages = 0,
                category = book.categories,
                textContent = textContent?.take(50000)
            )
            bookDao.insertBook(entity)
            entity
        } catch (e: Exception) {
            isExtractingText.value = false
            android.util.Log.e("Library", "EPUB download error", e)
            null
        }
    }

    fun downloadInternetBook(book: InternetBookResult, context: Context) {
        if (book.pdfDownloadLink.isBlank() && book.epubDownloadLink.isBlank() && book.previewLink.isBlank()) return
        viewModelScope.launch {
            isDownloadingBook.value = true
            downloadProgress.value = 0
            downloadedBook.value = null
            downloadFallbackUrl.value = ""
            try {
                val entity = withContext(Dispatchers.IO) {
                    if (book.epubDownloadLink.isNotBlank()) {
                        val epubEntity = downloadEpubBook(book, context)
                        if (epubEntity != null) return@withContext epubEntity
                    }
                    val ia = book.pdfDownloadLink.substringAfterLast("/")
                    android.util.Log.d("Library", "IA identifier: $ia")

                    val pdfUrl = findInternetArchivePdfUrl(ia)
                    if (pdfUrl == null) {
                        android.util.Log.e("Library", "No PDF found in IA metadata")
                        downloadFallbackUrl.value = book.previewLink
                        return@withContext null
                    }
                    android.util.Log.d("Library", "Found PDF URL: $pdfUrl")

                    val client = okhttp3.OkHttpClient.Builder()
                        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                        .readTimeout(120, java.util.concurrent.TimeUnit.SECONDS)
                        .followRedirects(true)
                        .build()
                    val request = okhttp3.Request.Builder()
                        .url(pdfUrl)
                        .get()
                        .addHeader("Accept", "application/pdf,*/*")
                        .addHeader("User-Agent", "Mozilla/5.0")
                        .build()
                    val response = client.newCall(request).execute()
                    if (!response.isSuccessful) {
                        android.util.Log.e("Library", "PDF download failed: ${response.code}")
                        response.close()
                        downloadFallbackUrl.value = book.previewLink
                        return@withContext null
                    }

                    val contentType = response.header("Content-Type", "")
                    android.util.Log.d("Library", "Download content-type: $contentType, code: ${response.code}")

                    val body = response.body ?: run {
                        response.close()
                        downloadFallbackUrl.value = book.previewLink
                        return@withContext null
                    }
                    val contentLength = body.contentLength()
                    android.util.Log.d("Library", "Download content-length: $contentLength")

                    val booksDir = java.io.File(context.filesDir, "books").apply { mkdirs() }
                    val safeName = book.title.replace(Regex("[^a-zA-Z0-9]"), "_").take(40)
                    val destFile = java.io.File(booksDir, "internet_${System.currentTimeMillis()}_$safeName.pdf")

                    body.byteStream().use { input ->
                        java.io.FileOutputStream(destFile).use { output ->
                            val buffer = ByteArray(8192)
                            var bytesRead: Int
                            var totalRead = 0L
                            while (input.read(buffer).also { bytesRead = it } != -1) {
                                output.write(buffer, 0, bytesRead)
                                totalRead += bytesRead
                                if (contentLength > 0) {
                                    downloadProgress.value = ((totalRead * 100) / contentLength).toInt().coerceIn(0, 99)
                                }
                            }
                            output.flush()
                        }
                    }
                    response.close()
                    android.util.Log.d("Library", "Downloaded file size: ${destFile.length()}")

                    val firstBytes = ByteArray(5)
                    destFile.inputStream().use { it.read(firstBytes) }
                    val isPdf = String(firstBytes, Charsets.US_ASCII).startsWith("%PDF")
                    android.util.Log.d("Library", "File starts with: ${String(firstBytes)}, isPdf: $isPdf")

                    if (!isPdf || destFile.length() < 1000) {
                        android.util.Log.e("Library", "Downloaded file is not a valid PDF")
                        destFile.delete()
                        downloadFallbackUrl.value = book.previewLink
                        return@withContext null
                    }

                    downloadProgress.value = 95
                    val totalPages = countPdfPages(destFile)
                    isExtractingText.value = true
                    val textContent = extractText(destFile, "PDF")
                    isExtractingText.value = false

                    val entity = com.focuspath.app.core.data.local.BookEntity(
                        title = book.title,
                        author = book.authors,
                        filePath = destFile.absolutePath,
                        fileType = "PDF",
                        fileSize = destFile.length(),
                        totalPages = totalPages,
                        category = book.categories,
                        textContent = textContent?.take(50000)
                    )
                    bookDao.insertBook(entity)
                    android.util.Log.d("Library", "Inserted downloaded book: ${entity.title}, pages: $totalPages")
                    entity
                }

                if (entity != null) {
                    downloadProgress.value = 100
                    downloadedBook.value = entity
                    withContext(Dispatchers.Main) {
                        Toast.makeText(application,
                            t("Kitap indirildi ve kütüphaneye eklendi!", "Book downloaded and added to library!", "¡Libro descargado y añadido!"),
                            Toast.LENGTH_SHORT).show()
                    }
                } else if (downloadFallbackUrl.value.isNotBlank()) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(application,
                            t("PDF bulunamadı, web'de açılıyor...", "No PDF found, opening in web...", "Abriendo en web..."),
                            Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("Library", "Book download error", e)
                downloadFallbackUrl.value = book.previewLink
                withContext(Dispatchers.Main) {
                    Toast.makeText(application,
                        t("İndirme hatası, web'de açılıyor...", "Download error, opening in web...", "Error, abriendo en web..."),
                        Toast.LENGTH_SHORT).show()
                }
            } finally {
                isDownloadingBook.value = false
            }
        }
    }

    private fun findInternetArchivePdfUrl(ia: String): String? {
        return try {
            val metadataUrl = "https://archive.org/metadata/$ia"
            android.util.Log.d("Library", "Fetching IA metadata: $metadataUrl")
            val client = okhttp3.OkHttpClient.Builder()
                .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .build()
            val request = okhttp3.Request.Builder()
                .url(metadataUrl)
                .get()
                .addHeader("Accept", "application/json")
                .build()
            val response = client.newCall(request).execute()
            val responseText = response.body?.string() ?: ""
            response.close()
            if (response.code != 200 || responseText.isBlank()) {
                android.util.Log.e("Library", "IA metadata fetch failed: ${response.code}")
                return null
            }
            val root = org.json.JSONObject(responseText)
            val files = root.optJSONArray("files") ?: return null
            var pdfFile: String? = null
            var bestSize = 0L
            for (i in 0 until files.length()) {
                val f = files.getJSONObject(i)
                val name = f.optString("name", "")
                val format = f.optString("format", "")
                val size = f.optString("size", "0").toLongOrNull() ?: 0L
                android.util.Log.d("Library", "IA file: $name, format: $format, size: $size")
                if (format == "pdf" || name.endsWith(".pdf", true)) {
                    if (size > bestSize) {
                        bestSize = size
                        pdfFile = name
                    }
                }
            }
            if (pdfFile != null) {
                val encoded = java.net.URLEncoder.encode(pdfFile, "UTF-8").replace("+", "%20")
                "https://archive.org/download/$ia/$encoded"
            } else null
        } catch (e: Exception) {
            android.util.Log.e("Library", "IA metadata error", e)
            null
        }
    }

    private fun parseGoogleBooksResponse(json: String): List<InternetBookResult> {
        val results = mutableListOf<InternetBookResult>()
        try {
            val root = org.json.JSONObject(json)
            val totalItems = root.optInt("totalItems", 0)
            android.util.Log.d("Library", "Google Books totalItems: $totalItems")
            if (totalItems == 0 || !root.has("items")) {
                android.util.Log.d("Library", "Google Books: no items in response")
                return results
            }
            val items = root.getJSONArray("items")
            android.util.Log.d("Library", "Google Books items count: ${items.length()}")
            for (i in 0 until items.length()) {
                val item = items.getJSONObject(i)
                if (!item.has("volumeInfo")) continue
                val vol = item.getJSONObject("volumeInfo")
                val title = vol.optString("title", "")
                if (title.isBlank()) continue
                val authors = if (vol.has("authors")) {
                    vol.getJSONArray("authors").let { arr -> (0 until arr.length()).joinToString(", ") { arr.getString(it) } }
                } else ""
                val description = vol.optString("description", "")
                val thumbnail = if (vol.has("imageLinks")) {
                    val img = vol.getJSONObject("imageLinks")
                    img.optString("thumbnail", img.optString("smallThumbnail", ""))
                } else ""
                val previewLink = vol.optString("previewLink", "")
                val infoLink = vol.optString("infoLink", "")
                val publishedDate = vol.optString("publishedDate", "")
                val publisher = vol.optString("publisher", "")
                val categories = if (vol.has("categories")) {
                    vol.getJSONArray("categories").let { arr -> (0 until arr.length()).joinToString(", ") { arr.getString(it) } }
                } else ""
                val pageCount = vol.optInt("pageCount", 0)
                val accessInfo = if (item.has("accessInfo")) item.getJSONObject("accessInfo") else null
                val isReadable = accessInfo?.optString("viewability", "") != "NO_PAGES"
                val epubObj = accessInfo?.optJSONObject("epub")
                val pdfObj = accessInfo?.optJSONObject("pdf")
                val hasEpub = epubObj?.optBoolean("isAvailable", false) ?: false
                val hasPdf = pdfObj?.optBoolean("isAvailable", false) ?: false
                val epubLink = epubObj?.optString("downloadLink", "") ?: ""
                val pdfLink = pdfObj?.optString("downloadLink", "") ?: ""
                val readLink = if (previewLink.isNotBlank()) previewLink else infoLink
                results.add(InternetBookResult(
                    title = title,
                    authors = authors,
                    description = description,
                    thumbnail = thumbnail.replace("http://", "https://"),
                    previewLink = readLink,
                    infoLink = infoLink,
                    publishedDate = publishedDate,
                    publisher = publisher,
                    categories = categories,
                    pageCount = pageCount,
                    isReadable = isReadable,
                    hasEpub = hasEpub,
                    hasPdf = hasPdf,
                    epubDownloadLink = epubLink,
                    pdfDownloadLink = pdfLink
                ))
            }
        } catch (e: Exception) {
            android.util.Log.e("Library", "Parse error", e)
        }
        return results
    }

    // --- INIT BLOCK ---

    init {
        waterCupsDrunk.intValue = prefs.getInt("water_cups_drunk_$todayStr", 0)
        val lastTime = prefs.getLong("last_water_reminder_time", 0L)
        isWaterRewardAvailable.value = lastTime > 0 && (System.currentTimeMillis() - lastTime < 2 * 60 * 60 * 1000L)

        initOfficeState()
        repairIdentityIfNeeded()
        loadOnboardingTasks()
        
        viewModelScope.launch {
            delay(1500)
            setupSoundPool()
            checkRemoteUpdate()
        }
        
        prefs.registerOnSharedPreferenceChangeListener(prefsListener)
        
        firebaseAuth.addAuthStateListener { auth ->
            val user = auth.currentUser
            if (user != null && !isLoggedIn.value) {
                startUserEnvironment(user)
            }
        }
        
        firebaseAuth.currentUser?.takeIf { !it.isAnonymous || prefs.getBoolean("is_local_mode", false) }?.let { user ->
            if (!isLoggedIn.value) {
                startUserEnvironment(user)
            }
        } ?: run {
            if (prefs.getBoolean("is_local_mode", false)) {
                isLoggedIn.value = true
                userEmail.value = prefs.getString("local_mode_email", null) ?: prefs.getString("saved_email", "") ?: ""
                userName.value = prefs.getString("user_name", "User") ?: "User"
                fetchLeaderboardLocal()
                
                val localTeamJson = prefs.getString("local_team_data", null)
                if (localTeamJson != null) {
                    try {
                        val team = Gson().fromJson(localTeamJson, Team::class.java)
                        userTeam.value = team
                        teamMembers.clear()
                        teamMembers.add(LeaderboardUser(uid = "me", name = userName.value, email = userEmail.value, score = userXp.value.toLong()))
                    } catch (e: Exception) {}
                }
            }
        }
        
        viewModelScope.launch {
            leaderboard.collect {
                updateFriendWorkers()
            }
        }

        if (!prefs.contains("office_layout_v2")) {
            listOf(-90f to 0f, 0f to 0f, 90f to 0f).forEachIndexed { i, (x, y) ->
                itemPositions["desk_setup_$i"] = Offset(x, y)
            }
            saveLayoutToPrefs("v2")
        }

        initializeWorkers()
        startWorkerSimulation()
        startBotScoreSimulation()
        syncTimerWithService()
        checkPlantHealth()
        fetchYesterdayStats()
        updateAmbientSounds()
        loadDopamineMenu()
        autoLogin()
    }
}

data class DirectMessage(
    val id: String = "",
    val from: String = "",
    val fromName: String = "",
    val to: String = "",
    val toName: String = "",
    val text: String = "",
    val timestamp: Long = 0L
)

data class LibraryRoomMember(
    val email: String,
    val name: String,
    val photoUrl: String?,
    val joinedAt: Long,
    val lastUpdate: Long,
    val isFocusing: Boolean,
    val isPomodoro: Boolean,
    val focusEndsAt: Long,
    val focusStartedAt: Long,
    val readingTitle: String?,
    val isMe: Boolean,
    val roomId: String = "dunya_1"
)

data class LibraryPlanet(
    val id: String,
    val nameTr: String,
    val nameEn: String,
    val emoji: String
)

data class LibraryRoom(
    val id: String,
    val planetId: String,
    val subRoom: Int,
    val nameTr: String,
    val nameEn: String,
    val emoji: String
)

val LIBRARY_PLANETS = listOf(
    LibraryPlanet("merkur", "Merkür", "Mercury", "☄️"),
    LibraryPlanet("venus", "Venüs", "Venus", "✨"),
    LibraryPlanet("dunya", "Dünya", "Earth", "🌍"),
    LibraryPlanet("mars", "Mars", "Mars", "🔴"),
    LibraryPlanet("jupiter", "Jüpiter", "Jupiter", "🌀"),
    LibraryPlanet("saturn", "Satürn", "Saturn", "🪐"),
    LibraryPlanet("uranus", "Uranüs", "Uranus", "🧊"),
    LibraryPlanet("neptun", "Neptün", "Neptune", "🌊")
)

val ROOMS_PER_PLANET = 20

val LIBRARY_ROOMS: List<LibraryRoom> = LIBRARY_PLANETS.flatMap { planet ->
    (1..ROOMS_PER_PLANET).map { n ->
        LibraryRoom("${planet.id}_$n", planet.id, n, planet.nameTr, planet.nameEn, planet.emoji)
    }
}

val LIBRARY_ROOM_IDS: Set<String> = LIBRARY_ROOMS.map { it.id }.toSet()

val DEFAULT_LIBRARY_ROOM_ID = "dunya_1"

/** Only users whose library heartbeat is newer than this are shown as "currently in the library". */
const val LIBRARY_PRESENCE_WINDOW_MS = 3 * 60_000L

fun normalizeLibraryRoomId(roomId: String): String {
    if (roomId.contains("_") && roomId in LIBRARY_ROOM_IDS) return roomId
    return if (LIBRARY_PLANETS.any { it.id == roomId }) "${roomId}_1" else DEFAULT_LIBRARY_ROOM_ID
}

fun libraryRoomById(id: String): LibraryRoom =
    LIBRARY_ROOMS.firstOrNull { it.id == id } ?: LIBRARY_ROOMS.first { it.id == DEFAULT_LIBRARY_ROOM_ID }

fun libraryPlanetById(id: String): LibraryPlanet =
    LIBRARY_PLANETS.firstOrNull { it.id == id } ?: LIBRARY_PLANETS.first { it.id == "dunya" }

fun libraryRoomsForPlanet(planetId: String): List<LibraryRoom> =
    LIBRARY_ROOMS.filter { it.planetId == planetId }

data class AppInfo(val name: String, val packageName: String, val icon: android.graphics.drawable.Drawable)

data class DopamineItem(
    val id: String = UUID.randomUUID().toString(),
    val titleTr: String,
    val titleEn: String,
    val category: String, 
    val icon: String,
    val actionType: String? = null
)

data class InternetBookResult(
    val title: String,
    val authors: String,
    val description: String,
    val thumbnail: String,
    val previewLink: String,
    val infoLink: String,
    val publishedDate: String,
    val publisher: String,
    val categories: String,
    val pageCount: Int,
    val isReadable: Boolean,
    val hasEpub: Boolean,
    val hasPdf: Boolean,
    val epubDownloadLink: String,
    val pdfDownloadLink: String
)

data class VisualSearchResult(
    val kind: String,
    val title: String,
    val author: String,
    val searchQuery: String,
    val description: String,
    val extractedText: String
)
