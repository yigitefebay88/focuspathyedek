package com.focuspath.app.ui.screens

import android.Manifest
import android.R
import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.focuspath.app.ui.components.AdMobBanner
import com.focuspath.app.ui.components.AdMobNativeCard
import com.focuspath.app.ui.screens.task.FocusRobot
import com.focuspath.app.ui.screens.task.SessionSprout

import android.content.pm.PackageManager
import android.content.res.Configuration
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.*
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.IntOffset
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.focuspath.app.core.data.local.TaskEntity
import com.focuspath.app.core.data.local.HabitEntity
import com.focuspath.shared.model.LeaderboardUser
import com.focuspath.app.receiver.ReminderReceiver
import com.focuspath.app.ui.components.AnimatedIconButton
import com.focuspath.app.ui.components.CoolGoogleSignInButton
import com.focuspath.app.ui.components.LocalReduceMotion
import com.focuspath.app.ui.components.ProfileImage
import com.focuspath.app.ui.theme.*
import com.focuspath.app.ui.viewmodel.InternetBookResult
import com.focuspath.app.ui.viewmodel.LIBRARY_PLANETS
import com.focuspath.app.ui.viewmodel.LIBRARY_ROOMS
import com.focuspath.app.ui.viewmodel.LibraryRoomMember
import com.focuspath.app.ui.viewmodel.ROOMS_PER_PLANET
import com.focuspath.app.ui.viewmodel.TaskViewModel
import com.focuspath.app.ui.viewmodel.libraryPlanetById
import com.focuspath.app.ui.viewmodel.libraryRoomById
import com.focuspath.app.ui.viewmodel.libraryRoomsForPlanet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.content.contentReceiver
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import com.focuspath.app.ui.viewmodel.WorkerAction
import com.focuspath.app.ui.viewmodel.WorkerInfo
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview

import androidx.compose.ui.viewinterop.AndroidView
import nl.dionsegijn.konfetti.xml.KonfettiView
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable

fun TaskScreen(vm: TaskViewModel, onLoginClick: () -> Unit) {

    val haptic = LocalHapticFeedback.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val taskList by vm.tasks.collectAsState(initial = emptyList())
    val allTasksList by vm.allTasks.collectAsState(initial = emptyList())
    val totalFocusMins by vm.totalFocusMinutes.collectAsState(initial = 0)
    val totalTasksDone by vm.totalTasksCompleted.collectAsState(initial = 0)
    val selectedDate by vm.selectedDate.collectAsState()

    val activeTaskCount by remember(taskList) {
        derivedStateOf { taskList.count { !it.isCompleted } }
    }

    val pagerState = rememberPagerState(pageCount = { 7 })
    val coroutineScope = rememberCoroutineScope()
    val reduceMotion = LocalReduceMotion.current
    val isOfficeTab by remember { derivedStateOf { pagerState.currentPage == 4 } }
    var showCertificate by remember { mutableStateOf(false) }
    val deepLinkRoute by com.focuspath.app.util.DeepLinkRouter.pending.collectAsState()

    val navigateToTab = remember(pagerState, coroutineScope, reduceMotion) {
        { target: Int ->
            val coerced = target.coerceIn(0, 6)
            if (coerced != pagerState.currentPage) {
                coroutineScope.launch {
                    if (reduceMotion || kotlin.math.abs(coerced - pagerState.currentPage) > 1) {
                        // Uzak sekmeye atlarken ara sekmeleri gereksiz kompoze etmeden anında geç
                        pagerState.scrollToPage(coerced)
                    } else {
                        pagerState.animateScrollToPage(
                            page = coerced,
                            animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
                        )
                    }
                }
            }
        }
    }

    val chatHistory = vm.chatHistory
    val isBotTyping by vm.isBotTyping
    val chatListState = rememberLazyListState()
    val focusActive by vm.isFocusActive
    var showLiveSession by rememberSaveable { mutableStateOf(false) }
    val ctx = LocalContext.current
    val prefsLang = remember { ctx.getSharedPreferences("focuspath_prefs", Context.MODE_PRIVATE) }
    var currentLangCode by remember { mutableStateOf(vm.languageCode.value) }
    var isEnglish by rememberSaveable { mutableStateOf(currentLangCode != "tr") }

    fun st(tr: String, en: String, es: String = en): String {
        com.focuspath.app.util.AppStrings.tByEn(currentLangCode, en)?.let { return it }
        return when (currentLangCode) {
            "en" -> en
            "es" -> es
            "tr" -> tr
            else -> en
        }
    }

    LaunchedEffect(vm.languageCode.value) {
        currentLangCode = vm.languageCode.value
        isEnglish = (currentLangCode != "tr")
        prefsLang.edit().putString("app_language", currentLangCode).apply()
    }

    // Persistent Notification logic in ViewModel or simple UI check
    if (focusActive) {
        val currentTask = taskList.find { !it.isCompleted && it.priority == 2 } ?: taskList.firstOrNull { !it.isCompleted }
        currentTask?.let { task ->
            Surface(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                color = AccentRed.copy(0.1f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AccentRed)
            ) {
                Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PriorityHigh, null, tint = AccentRed, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = st("ŞU ANKİ HEDEF: ${task.title}", "ACTIVE GOAL: ${task.title}", "OBJETIVO ACTIVO: ${task.title}"),
                        fontWeight = FontWeight.Black,
                        fontSize = 10.sp,
                        color = AccentRed,
                        modifier = Modifier.weight(1f).basicMarquee(),
                        maxLines = 1
                    )
                }
            }
        }
    }

    val context = LocalContext.current

    // SES ÇALMA MANTIĞI: SoundPool Kullanımı
    val isAnyTyping by remember { derivedStateOf { vm.workers.any { it.currentAction == WorkerAction.TYPING } } }
    val isAnyMousing by remember { derivedStateOf { vm.workers.any { it.currentAction == WorkerAction.MOUSE } } }

    val officeSoundOn = vm.officeSoundEnabled.value && isOfficeTab
    LaunchedEffect(isAnyTyping, isAnyMousing, focusActive, showLiveSession, officeSoundOn) {
        vm.playKeyboardSound(isAnyTyping && focusActive && !showLiveSession && officeSoundOn)
        vm.playMouseSound(isAnyMousing && focusActive && !showLiveSession && officeSoundOn)
    }
    val prefs = remember { context.getSharedPreferences("focuspath_prefs", android.content.Context.MODE_PRIVATE) }

    val timerRunning = vm.timerRunning.value
    val isPomodoroMode = vm.isPomodoroMode.value

    var selectedDay by rememberSaveable { mutableStateOf(Calendar.getInstance().get(Calendar.DAY_OF_MONTH)) }

    var showClearDialog by rememberSaveable { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf<TaskEntity?>(null) }
    var showEditDialog by remember { mutableStateOf<TaskEntity?>(null) }
    var showDirectChat by remember { mutableStateOf<String?>(null) }
    var showZenMode by rememberSaveable { mutableStateOf(false) }
    var selectedFocusSound by rememberSaveable { mutableStateOf("none") }
    
    val todayStats by vm.todayStats.collectAsState()
    val completedSessions = todayStats?.sessionsCompleted ?: 0
    val interruptedSessions = todayStats?.sessionsInterrupted ?: 0

    var quoteHistory by rememberSaveable { mutableStateOf(listOf<String>()) }
    var showQuoteHistory by remember { mutableStateOf(false) }
    var showUpdateDialog by rememberSaveable { mutableStateOf(false) }
    var showNotifications by rememberSaveable { mutableStateOf(false) }
    // Üst bardaki büyüteç her tıklandığında artar; TaskTabFull bu sayacı görüp
    // arama kutusuna odaklanır. Sayaç yöntemi, aynı sekmedeyken de tetiklenmesini sağlar.
    var searchFocusTick by rememberSaveable { mutableIntStateOf(0) }
    var showWeeklyAnalytics by rememberSaveable { mutableStateOf(false) }

    val onPeerClick: (String) -> Unit = remember { { showDirectChat = it } }

    val quotes = remember(currentLangCode) {
        listOf(
            if (currentLangCode == "tr") com.focuspath.app.util.AppStrings.get(currentLangCode, "quoteAtaturk") else com.focuspath.app.util.AppStrings.get(currentLangCode, "quote1"),
            com.focuspath.app.util.AppStrings.get(currentLangCode, "quote2"),
            com.focuspath.app.util.AppStrings.get(currentLangCode, "quote3"),
            com.focuspath.app.util.AppStrings.get(currentLangCode, "quote4"),
            com.focuspath.app.util.AppStrings.get(currentLangCode, "quote5"),
            com.focuspath.app.util.AppStrings.get(currentLangCode, "quote6"),
            com.focuspath.app.util.AppStrings.get(currentLangCode, "quote7")
        )
    }
    var currentQuote by remember(currentLangCode) { mutableStateOf(quotes.random()) }
    LaunchedEffect(currentQuote) {
        if (quoteHistory.isEmpty() || quoteHistory.last() != currentQuote) {
            val newList = quoteHistory.toMutableList()
            newList.add(currentQuote)
            if (newList.size > 5) newList.removeAt(0)
            quoteHistory = newList
        }
    }
    LaunchedEffect(currentLangCode) {
        while(true) {
            delay(30000L)
            currentQuote = quotes.random()
        }
    }

    // Timer Receiver MainActivity'e taşındı (Arka plan desteği için)

    val lang = remember(currentLangCode) { com.focuspath.app.util.AppStrings.langMap(currentLangCode) }
    /* DEPRECATED LANG MAP - replaced by AppStrings.langMap
    val _langDeprecated = when (currentLangCode) {
        "en" -> mapOf(
            "signedInAs" to "Signed in: ",
            "tasks" to "Tasks", "ai" to "AI Core", "cal" to "Calendar", "water" to "Water",
            "add" to "New Task...", "noteHint" to "Add details...",
            "search" to "Search tasks...", "all" to "All", "active" to "Active", "completed" to "Done",
            "empty" to "No tasks found in terminal.", "emptyChat" to "YimeBot ready. Ask anything.",
            "bot" to "Command AI...", "typing" to "YimeBot is computing...",
            "modeTimer" to "Stopwatch", "modePomo" to "Pomodoro", "start" to "START", "stop" to "PAUSE",
            "quick1" to "💡 Optimize Day", "quick2" to "🚀 Code Refactor",
            "hello" to "System online.", "morningTitle" to "🌅 Good Morning", "afternoonTitle" to "☀️ Good Afternoon", "eveningTitle" to "☀️ Good Evening",
            "nightTitle" to "🌑 Good Night",
            "quote" to "Discipline is the bridge between goals and accomplishment.",
            "clearDone" to "Clear Done", "statsTotal" to "Total", "statsDone" to "Done",
            "productivityTitle" to "📈 Productivity Core", "last12Months" to "Activity",
            "categorySplit" to "Distribution",
            "settings" to "Settings", "appearance" to "System Appearance", "account" to "User Account",
            "data" to "Data & Storage", "about" to "Terminal Intel", "vibe" to "Haptic Feedback",
            "langLabel" to "Display Language", "themeLabel" to "Terminal Vibe", "logout" to "Disconnect Session",
            "login" to "Initialize Session", "clearAll" to "Wipe Database", "version" to "Build Version: 1.0.4-beta",
            "premiumTitle" to "FocusPath Premium", "premiumDesc" to "Removes ads, grants access to mini-games and exclusive features.",
            "upgrade" to "Upgrade Now", "premiumActive" to "Premium Active ⚡",
            "leaderboard" to "GLOBAL_LEADERBOARD",
            "office" to "Office",
            "home" to "Home",
            "games" to "Games",
            "clearChat" to "Clear History"
        )
        "es" -> mapOf(
            "signedInAs" to "Conectado: ",
            "tasks" to "Tareas", "ai" to "IA", "cal" to "Calendario", "water" to "Agua",
            "add" to "Nueva tarea...", "noteHint" to "Añadir detalles...",
            "search" to "Buscar tareas...", "all" to "Todo", "active" to "Activo", "completed" to "Hecho",
            "empty" to "No se encontraron tareas.", "emptyChat" to "YimeBot listo.",
            "bot" to "Comandar IA...", "typing" to "YimeBot calculando...",
            "modeTimer" to "Cronómetro", "modePomo" to "Pomodoro", "start" to "INICIAR", "stop" to "PAUSA",
            "quick1" to "💡 Optimizar día", "quick2" to "🚀 Refactorizar código",
            "hello" to "Sistema en línea.", "morningTitle" to "🌅 Buenos días", "afternoonTitle" to "☀️ Buenas tardes", "eveningTitle" to "🌙 Buenas noches",
            "nightTitle" to "🌑 Buenas noches",
            "quote" to "La disciplina es el puente entre las metas y el logro.",
            "clearDone" to "Limpiar terminadas", "statsTotal" to "Total", "statsDone" to "Hecho",
            "productivityTitle" to "📈 Productividad", "last12Months" to "Actividad",
            "categorySplit" to "Distribución",
            "settings" to "Ajustes", "appearance" to "Apariencia", "account" to "Cuenta",
            "data" to "Datos", "about" to "Acerca de", "vibe" to "Respuesta háptica",
            "langLabel" to "Idioma", "themeLabel" to "Tema", "logout" to "Cerrar sesión",
            "login" to "Iniciar sesión", "clearAll" to "Borrar base de datos", "version" to "Versión: 1.0.4-beta",
            "premiumTitle" to "FocusPath Premium", "premiumDesc" to "Elimina anuncios y desbloquea minijuegos.",
            "upgrade" to "Actualizar", "premiumActive" to "Premium Activo ⚡",
            "leaderboard" to "TABLA_DE_POSICIONES",
            "office" to "Oficina",
            "home" to "Inicio",
            "games" to "Juegos",
            "clearChat" to "Borrar historial"
        )
        else -> mapOf(
            "signedInAs" to "Bağlı: ",
            "tasks" to "Görevler", "ai" to "Yapay Zeka", "cal" to "Takvim",
            "add" to "Yeni Görev Ekle...", "noteHint" to "Not ekle...",
            "search" to "Görevlerde ara...", "all" to "Tümü", "active" to "Aktif", "completed" to "Tamamlanan",
            "empty" to "Terminalde görev bulunamadı.", "emptyChat" to "YimeBot aktif. Soru sorun.",
            "bot" to "YimeBot'a Sor", "typing" to "YimeBot hesaplıyor...",
            "modeTimer" to "Kronometre", "modePomo" to "Pomodoro", "start" to "BAŞLAT", "stop" to "DURDUR",
            "quick1" to "💡 Günü Planla", "quick2" to "🚀 Kod İyileştir",
            "hello" to "Sistem çevrimiçi.", "morningTitle" to "🌅 Günaydın", "afternoonTitle" to "☀️ İyi Günler", "eveningTitle" to "🌙 İyi Akşamlar",
            "nightTitle" to "🌑 İyi Geceler",
            "quote" to "Disiplin, hedefler ile başarı arasındaki köprüdür.",
            "clearDone" to "Temizle", "statsTotal" to "Toplam", "statsDone" to "Biten",
            "productivityTitle" to "📈 Üretkenlik Merkezi", "last12Months" to "Aktivite",
            "categorySplit" to "Dağılım",
            "settings" to "Ayarlar", "appearance" to "Sistem Görünümü", "account" to "Kullanıcı Hesabı",
            "data" to "Veri ve Depolama", "about" to "Terminal Bilgisi", "vibe" to "Titreşim Geri Bildirimi",
            "langLabel" to "Görüntüleme Dili", "themeLabel" to "Terminal Modu", "logout" to "Bağlantıyı Kes",
            "login" to "Sisteme Bağlan", "clearAll" to "Veritabanını Sıfırla", "version" to "Versiyon: 1.0.4-beta",
            "premiumTitle" to "FocusPath Premium", "premiumDesc" to "Reklamları kaldırır, mini oyunlara ve özel özelliklere erişim sağlar.",
            "upgrade" to "Hemen Yükselt", "premiumActive" to "Premium Aktif ⚡",
            "leaderboard" to "LİDERLİK_TABLOSU",
            "office" to "Ofis",
            "home" to "Ana Sayfa",
            "ai" to "AI",
            "tasks" to "Görevler",
            "cal" to "Takvim",
            "water" to "Su",
            "games" to "Oyunlar",
            "clearChat" to "Geçmişi Sil"
        )
    }
    */

    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when (hour) {
        in 6..11 -> lang["morningTitle"]
        in 12..17 -> lang["afternoonTitle"]
        in 18..21 -> lang["eveningTitle"]
        else -> lang["nightTitle"]
    } ?: "⚡ ${lang["hello"]}"
    val currentMonthName = SimpleDateFormat("MMMM yyyy", com.focuspath.app.util.AppLanguage.locale(currentLangCode)).format(Date())

    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    LaunchedEffect(selectedFocusSound, vm.isRainEnabled.value) {
        mediaPlayer?.let { try { if (it.isPlaying) it.stop(); it.release() } catch (e: Exception) {} }
        mediaPlayer = null
        try {
            if (vm.isRainEnabled.value && selectedFocusSound.isNotBlank() && selectedFocusSound != "none") {
                val resId = context.resources.getIdentifier(selectedFocusSound, "raw", context.packageName)
                if (resId != 0) {
                    val player = MediaPlayer.create(context, resId)
                    player?.let { it.isLooping = true; it.setVolume(0.7f, 0.7f); mediaPlayer = it; if (timerRunning) it.start() }
                }
            }
        } catch (e: Exception) {}
    }
    DisposableEffect(Unit) { onDispose { mediaPlayer?.let { try { it.stop(); it.release() } catch (e: Exception) {} } } }
    LaunchedEffect(timerRunning, mediaPlayer) {
        val player = mediaPlayer ?: return@LaunchedEffect
        try {
            if (timerRunning) {
                if (!player.isPlaying) player.start()
            } else {
                if (player.isPlaying) player.pause()
            }
        } catch (e: Exception) {
            android.util.Log.e("FocusPath", "MediaPlayer error: ${e.message}")
        }
    }

    var showDeleteConfirm by remember { mutableStateOf<TaskEntity?>(null) }

    LaunchedEffect(Unit) {
        vm.checkAndGenerateBriefing(isEnglish)
    }

    LaunchedEffect(vm.showConfetti.value) {
        if (vm.showConfetti.value) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val onShowClearDialog = remember { { showClearDialog = true } }
    val onShowEditDialog = remember { { t: TaskEntity -> showEditDialog = t } }
    val onShowDeleteConfirm = remember { { t: TaskEntity -> showDeleteConfirm = t } }
    val onShowReminderDialog = remember { { t: TaskEntity -> showReminderDialog = t } }
    val onShowQuoteHistory = remember { { showQuoteHistory = true } }
    LaunchedEffect(deepLinkRoute) {
        when (val route = deepLinkRoute) {
            is com.focuspath.app.util.DeepLinkRouter.Route.Tab -> {
                navigateToTab(route.index)
                com.focuspath.app.util.DeepLinkRouter.consume()
            }
            is com.focuspath.app.util.DeepLinkRouter.Route.Game -> {
                vm.pendingGame.value = route.name
                navigateToTab(2)
                com.focuspath.app.util.DeepLinkRouter.consume()
            }
            is com.focuspath.app.util.DeepLinkRouter.Route.FriendInvite -> {
                vm.pendingJoinCode.value = route.code.uppercase()
                vm.showTeamDialog.value = true
                // Pencere Ofis sekmesinde çiziliyor; pager komşu sayfayı hazırladığı için
                // önce o sekmeye geçmek gerekiyor.
                navigateToTab(4)
                com.focuspath.app.util.DeepLinkRouter.consume()
            }
            null -> Unit
        }
    }

    val onNavigateToAi = remember(navigateToTab) { { navigateToTab(2) } }
    val onNavigateToSearch = remember(navigateToTab) { { navigateToTab(1); searchFocusTick += 1; Unit } }
    val onNavigateToSettings = remember(navigateToTab) { { navigateToTab(6) } }
    val onShowLiveSession = remember { { showLiveSession = true } }
    val onShowZenMode = remember { { showZenMode = true } }

    Scaffold(
        topBar = {
            TaskTopBar(
                pagerState = pagerState,
                vm = vm,
                lang = lang,
                currentLangCode = currentLangCode,
                context = context,
                onSearchClick = onNavigateToSearch,
                onNotificationClick = { showNotifications = true },
                onSettingsClick = onNavigateToSettings,
                onLoginClick = onLoginClick
            )
        },
        bottomBar = {
            TaskBottomBar(
                pagerState = pagerState,
                vm = vm,
                lang = lang,
                activeTaskCount = activeTaskCount,
                onTabSelect = navigateToTab
            )
        }
    ) { inner ->
        Box(modifier = Modifier.padding(inner).consumeWindowInsets(inner).imePadding()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                // Komşu 1 sayfa önceden kompoze edilir: geçişte ilk kare takılmasını önlüyor.
                // 0 ile ölçüldü, kare süresi belirgin şekilde yükseldi (bkz. commit notu).
                beyondViewportPageCount = 1,
                pageSpacing = 10.dp,
                flingBehavior = androidx.compose.foundation.pager.PagerDefaults.flingBehavior(
                    state = pagerState,
                    // Hızlı kaydırmada en fazla bir sekme ilerle: aksi halde arka arkaya
                    // birden çok ağır sayfa (Ofis 3D, Oyunlar) kompoze edilip kare düşürüyor.
                    pagerSnapDistance = androidx.compose.foundation.pager.PagerSnapDistance.atMost(1),
                    snapAnimationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
                )
            ) { page ->
                val isPageActive by remember(page) {
                    derivedStateOf { pagerState.currentPage == page }
                }
                when (page) {
                    0 -> HomeTabFull(vm, allTasksList, lang, currentLangCode, totalFocusMins, completedSessions, interruptedSessions, navigateToTab)
                    1 -> TaskTabFull(vm, taskList, allTasksList, selectedDate, lang, currentLangCode, greeting, currentQuote, haptic, context, isLandscape, onShowClearDialog, onShowEditDialog, onShowDeleteConfirm, onShowReminderDialog, onShowQuoteHistory, onNavigateToAi, searchFocusTick)
                    2 -> GamesTabFull(vm, currentLangCode, isPageActive = isPageActive)
                    3 -> CalendarTabFull(vm, lang, currentMonthName, selectedDay, { selectedDay = it }, isEnglish, context, timerRunning, isPomodoroMode, selectedFocusSound, completedSessions, { vm.toggleTimer(context, it) }, { if (!vm.timerRunning.value && !vm.isTimerPaused.value) vm.isPomodoroMode.value = it }, { vm.pomodoroTotalMillis.longValue = it ; vm.timeLeft.longValue = it }, { selectedFocusSound = it }, onShowZenMode, isPageActive = isPageActive)
                    4 -> OfficeTabFull(vm, isEnglish, context, allTasksList, completedSessions, onShowLiveSession, onPeerClick, isPageActive = isPageActive)
                    5 -> WaterTabFull(vm, isEnglish, isPageActive = isPageActive)
                    6 -> SettingsTabFull(vm, lang, isEnglish, onLoginClick, {
                        val newLang = vm.languageCode.value
                        currentLangCode = newLang
                        isEnglish = (newLang != "tr")
                        prefsLang.edit().putString("app_language", newLang).apply()
                    })
                }
            }
        }
    }

    if (vm.sessionCelebrationVisible.value) {
        com.focuspath.app.ui.components.SessionCelebrationOverlay(
            xp = vm.sessionCelebrationXp.intValue,
            coins = vm.sessionCelebrationCoins.intValue,
            title = com.focuspath.app.util.AppLanguage.pick(vm.languageCode.value, "Seans tamamlandı!", "Session complete!", "¡Sesión completada!"),
            subtitle = "+${vm.sessionCelebrationXp.intValue} XP  •  +${vm.sessionCelebrationCoins.intValue} 🪙",
            onFinished = { vm.consumeSessionCelebration() },
            onShare = {
                val card = com.focuspath.app.util.SessionCardGenerator.generate(
                    context = context,
                    minutes = vm.sessionCelebrationMinutes.intValue,
                    xp = vm.sessionCelebrationXp.intValue,
                    coins = vm.sessionCelebrationCoins.intValue,
                    streak = vm.userStreak.value,
                    languageCode = vm.languageCode.value,
                    isPomodoro = vm.isPomodoroMode.value
                )
                if (card != null) {
                    try {
                        val uri = androidx.core.content.FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            card
                        )
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "image/png"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            putExtra(
                                Intent.EXTRA_TEXT,
                                com.focuspath.app.util.AppLanguage.pick(
                                    vm.languageCode.value,
                                    "${vm.sessionCelebrationMinutes.intValue} dakika odaklandım. FocusPath",
                                    "I focused for ${vm.sessionCelebrationMinutes.intValue} minutes. FocusPath",
                                    "Me concentré durante ${vm.sessionCelebrationMinutes.intValue} minutos. FocusPath"
                                )
                            )
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(share, null))
                    } catch (e: Exception) {
                        android.util.Log.e("SessionCard", "Paylaşım açılamadı", e)
                    }
                }
            },
            shareLabel = com.focuspath.app.util.AppLanguage.pick(vm.languageCode.value, "Paylaş", "Share", "Compartir"),
            closeLabel = com.focuspath.app.util.AppLanguage.pick(vm.languageCode.value, "Kapat", "Close", "Cerrar")
        )
    }

    if (vm.showDailyBriefing.value) {
        DailyBriefingDialog(vm, isEnglish)
    }

    if (vm.showDopamineMenu.value) {
        com.focuspath.app.ui.screens.task.DopamineMenuDialog(
            vm = vm, 
            isEnglish = isEnglish,
            onDismiss = { vm.showDopamineMenu.value = false },
            onNavigateToTab = navigateToTab
        )
    }

    if (vm.showConfetti.value) {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    KonfettiView(ctx).apply {
                        start(
                            Party(
                                speed = 0f,
                                maxSpeed = 30f,
                                damping = 0.9f,
                                spread = 360,
                                colors = listOf(0xfce18a, 0xff726d, 0xf41c0e, 0xf44336),
                                position = Position.Relative(0.5, 0.3),
                                emitter = Emitter(duration = 100, TimeUnit.MILLISECONDS).max(100)
                            )
                        )
                    }
                }
            )
        }
    }

    if (vm.isMonotasking.value) {
        MonotaskingDialog(vm, isEnglish)
    }

    if (vm.isDecisionSpinnerActive.value || vm.spinnerResult.value != null) {
        DecisionSpinnerDialog(vm, isEnglish)
    }

    if (vm.showCoffeeBreak.value) {
        AlertDialog(
            onDismissRequest = { vm.showCoffeeBreak.value = false },
            confirmButton = {
                Button(onClick = { vm.showCoffeeBreak.value = false }, shape = RoundedCornerShape(12.dp)) {
                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "ÇALIŞMAYA DÖN", "BACK TO WORK"))
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Coffee, null, tint = AccentYellow)
                    Spacer(Modifier.width(8.dp))
                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Mola Vakti!", "Time for a break!"))
                }
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "☕",
                        fontSize = 64.sp
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Kahve molasının tadını çıkar!", "Enjoy your coffee break."),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Bugün çok iyi çalıştın.", "You've worked hard."),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    if (vm.slicedTasks.isNotEmpty() || vm.isSlicingTask.value) {
        TaskSlicerDialog(vm, isEnglish)
    }

    showDirectChat?.let { name ->
        com.focuspath.app.ui.screens.task.DirectChatDialog(
            targetName = name,
            targetEmail = vm.selectedChatUserEmail.value ?: "",
            vm = vm,
            isEnglish = isEnglish,
            onDismiss = { showDirectChat = null ; vm.selectedChatUserEmail.value = null }
        )
    }

    if (showWeeklyAnalytics) {
        com.focuspath.app.ui.screens.task.WeeklyAnalyticsDialog(vm, isEnglish) {
            showWeeklyAnalytics = false
        }
    }

    if (vm.showMysteryBox.value) {
        val reward = vm.mysteryBoxReward.value
        AlertDialog(
            onDismissRequest = { },
            title = { 
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🎁", fontSize = 24.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "SÜRPRİZ KUTU!", "SURPRISE BOX!")) 
                }
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Harika odaklandın! Bir ödül buldun:", "Great focus session! You found a reward:"), textAlign = TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(reward?.icon ?: "✨", fontSize = 48.sp)
                            Spacer(Modifier.height(8.dp))
                            Text(reward?.title ?: "", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { vm.claimMysteryBoxReward() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "ÖDÜLÜ AL", "COLLECT REWARD"))
                }
            },
            shape = RoundedCornerShape(28.dp)
        )
    }

    if (showUpdateDialog) {
        AlertDialog(
            onDismissRequest = { showUpdateDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SystemUpdate, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Sistem Güncellemesi", "System Update"))
                }
            },
            text = {
                Column {
                    Text(
                        text = com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Yeni sürüm ${vm.updateVersionName.value} yayında!", "New version ${vm.updateVersionName.value} is available!"),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(vm.updateNotes.value, fontSize = 13.sp)
                }
            },
            confirmButton = {
                Button(onClick = { vm.markUpdateAsSeen() ; showUpdateDialog = false }) {
                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Anladım", "Got it"))
                }
            }
        )
    }

    if (showNotifications) {
        NotificationSheet(
            vm = vm,
            currentLangCode = currentLangCode,
            onDismiss = { showNotifications = false },
            onNavigate = { tab -> navigateToTab(tab) }
        )
    }

    if (showDeleteConfirm != null) {
        AlertDialog(onDismissRequest = { showDeleteConfirm = null }, title = { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Görevi Sil?", "Delete Task?")) }, text = { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "'${showDeleteConfirm?.title}' görevini silmek istediğinize emin misiniz?", "Are you sure you want to delete '${showDeleteConfirm?.title}'?")) }, confirmButton = { Button(onClick = { showDeleteConfirm?.let { vm.deleteTask(it) }; showDeleteConfirm = null }, colors = ButtonDefaults.buttonColors(containerColor = AccentRed)) { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Sil", "Delete"), color = Color.White) } }, dismissButton = { TextButton(onClick = { showDeleteConfirm = null }) { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "İptal", "Cancel"), color = Color.Gray) } })
    }
    if (showQuoteHistory) {
        AlertDialog(onDismissRequest = { showQuoteHistory = false }, title = { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Söz Geçmişi", "Quote History")) }, text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { quoteHistory.reversed().forEach { quote -> Text("• $quote", style = MaterialTheme.typography.bodySmall) } } }, confirmButton = { TextButton(onClick = { showQuoteHistory = false }) { Text("Close") } })
    }
    if (showClearDialog) {
        AlertDialog(onDismissRequest = { showClearDialog = false }, title = { Text("Tamamlananları Temizle") }, text = { Text("Tamamlanan tüm görevler kalıcı olarak silinecek. Emin misiniz?") }, confirmButton = { Button(onClick = { vm.clearCompletedTasks(); showClearDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = AccentRed)) { Text("Temizle") } }, dismissButton = { TextButton(onClick = { showClearDialog = false }) { Text("İptal") } })
    }
    showEditDialog?.let { task ->
        var editTitle by remember { mutableStateOf(task.title) }; var editNotes by remember { mutableStateOf(task.notes) }
        var editPriority by remember { mutableIntStateOf(task.priority) }
        var editDuration by remember { mutableStateOf(task.estimatedMinutes.let { if(it == 0) "" else it.toString() }) }
        AlertDialog(
            onDismissRequest = { showEditDialog = null },
            title = { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Görevi Düzenle", "Edit Task")) },
            text = {
                Column {
                    OutlinedTextField(value = editTitle, onValueChange = { editTitle = it }, label = { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Başlık", "Title")) }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = editNotes, onValueChange = { editNotes = it }, label = { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Notlar", "Notes")) }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editDuration, 
                        onValueChange = { if (it.all { char -> char.isDigit() }) editDuration = it }, 
                        label = { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Süre (Dakika)", "Duration (Mins)")) }, 
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                    )

                    Spacer(Modifier.height(12.dp))
                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Öncelik", "Priority"), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            (com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "KOLAY", "EASY")) to 0,
                            (com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "ORTA", "MEDIUM")) to 1,
                            (com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "ZOR", "HARD")) to 2
                        ).forEach { (label, p) ->
                            FilterChip(
                                selected = editPriority == p,
                                onClick = { editPriority = p },
                                label = {
                                    Text(
                                        label,
                                        fontSize = 8.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Clip
                                    )
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.updateTask(task.copy(title = editTitle, notes = editNotes, priority = editPriority, estimatedMinutes = editDuration.toIntOrNull() ?: 0))
                        showEditDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Kaydet", "Save"), color = Color.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = null }) {
                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "İptal", "Cancel"))
                }
            }
        )
    }
    showReminderDialog?.let { task ->
        var reminderMinutes by remember { mutableStateOf("10") }
        AlertDialog(onDismissRequest = { showReminderDialog = null }, title = { Text("Hatırlatıcı Kur") }, text = { Column { Text("Görev: ${task.title}", color = Color.Gray, fontSize = 13.sp); Spacer(Modifier.height(8.dp)); OutlinedTextField(value = reminderMinutes, onValueChange = { reminderMinutes = it }, placeholder = { Text("Kaç dakika sonra?", color = Color.Gray) }, singleLine = true, modifier = Modifier.fillMaxWidth()) } }, confirmButton = {
            Button(onClick = {
                val mins = reminderMinutes.toLongOrNull() ?: 10L
                val triggerTime = System.currentTimeMillis() + (mins * 60 * 1000L)
                val intent = Intent(context, ReminderReceiver::class.java).apply { putExtra("task_title", task.title) }
                val pendingIntent = PendingIntent.getBroadcast(context, task.id.toInt(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                try { com.focuspath.app.util.ReminderUtil.setExactOrFallback(alarmManager, triggerTime, pendingIntent) } catch (e: SecurityException) { alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent) }
                showReminderDialog = null
            }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) { Text("Ayarla", color = Color.Black) }
        })
    }
    if (showZenMode) {
        com.focuspath.app.ui.screens.task.ZenModeDialog(
            vm = vm,
            timerRunning = timerRunning,
            isPomodoroMode = isPomodoroMode,
            timeLeft = vm.timeLeft.longValue,
            timeElapsed = vm.timeElapsed.longValue,
            isEnglish = isEnglish,
            onToggleTimer = { vm.toggleTimer(context, !timerRunning) },
            onDismiss = { showZenMode = false }
        )
    }
    if (showLiveSession) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showLiveSession = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            var step by remember { mutableIntStateOf(if (timerRunning) 3 else -1) }
            LaunchedEffect(step) {
                if (step >= 0 && step < 3) {
                    when (step) {
                        0 -> { delay(1000); step = 1 }
                        1 -> { delay(1500); step = 2 }
                        2 -> { delay(1200); step = 3 }
                    }
                }
            }

            Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF0D0D0D)) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // TAM EKRAN ARKA PLAN
                    Image(
                        painter = painterResource(id = com.focuspath.app.R.drawable.ancient_library),
                        contentDescription = "Library",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                    // Karartma Katmanı (Okunabilirlik için)
                    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.5f), Color.Black.copy(alpha = 0.95f)))))

                    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 20.dp).padding(top = 24.dp, bottom = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        if (step == -1) {
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Icon(Icons.Default.MenuBook, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(60.dp))
                                Spacer(Modifier.height(24.dp))
                                Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Sanal Kütüphane", "VIRTUAL LIBRARY"), color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                                Text(
                                    text = com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Dünya çapındaki üyelerle sessizce odaklan.", "Focus with global peers in a quiet space."),
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(top = 4.dp)
                                )

                                var isStrictMode by remember { mutableStateOf(prefs.getBoolean("STRICT_MODE_DEFAULT", false)) }
                                Spacer(Modifier.height(24.dp))

                                Surface(
                                    onClick = { isStrictMode = !isStrictMode },
                                    color = if(isStrictMode) MaterialTheme.colorScheme.primary.copy(0.1f) else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, if(isStrictMode) MaterialTheme.colorScheme.primary else Color.Gray.copy(0.3f))
                                ) {
                                    Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(if(isStrictMode) Icons.Default.Lock else Icons.Default.LockOpen, null, tint = if(isStrictMode) MaterialTheme.colorScheme.primary else Color.Gray, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "SERT MOD", "STRICT MODE"), color = if(isStrictMode) MaterialTheme.colorScheme.primary else Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Otomatik DND (Rahatsız Etmeyin) aktif", "Auto DND (Do Not Disturb) active"), color = Color.Gray, fontSize = 9.sp)
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Switch(
                                            checked = isStrictMode,
                                            onCheckedChange = { isStrictMode = it },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = MaterialTheme.colorScheme.primary,
                                                checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                                checkedBorderColor = MaterialTheme.colorScheme.primary,
                                                uncheckedThumbColor = Color.Gray,
                                                uncheckedTrackColor = Color.Transparent,
                                                uncheckedBorderColor = Color.Gray.copy(alpha = 0.5f)
                                            ),
                                            thumbContent = if (isStrictMode) {
                                                { Icon(Icons.Default.Check, null, modifier = Modifier.size(SwitchDefaults.IconSize), tint = Color.Black) }
                                            } else null
                                        )
                                    }
                                }

                                Spacer(Modifier.height(32.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    listOf(25, 45, 60).forEach { mins ->
                                        Button(onClick = {
                                            if (isStrictMode) {
                                                vm.setAutoDndEnabled(context, true)
                                                prefs.edit().putBoolean("STRICT_MODE_DEFAULT", true).apply()
                                            }
                                            vm.pomodoroTotalMillis.longValue = mins * 60000L; vm.timeLeft.longValue = mins * 60000L;
                                            vm.isPomodoroMode.value = true; vm.toggleTimer(context, true);
                                            step = 0
                                        }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
                                            Text("${mins}m", color = Color.Black, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Button(onClick = {
                                        if (isStrictMode) {
                                            vm.setAutoDndEnabled(context, true)
                                            prefs.edit().putBoolean("STRICT_MODE_DEFAULT", true).apply()
                                        }
                                        vm.isPomodoroMode.value = false; vm.timeElapsed.longValue = 0L;
                                        vm.toggleTimer(context, true);
                                        step = 0
                                    }, colors = ButtonDefaults.buttonColors(containerColor = AccentYellow)) {
                                        Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "∞ Sınırsız", "∞ Unlimited"), color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                                Spacer(Modifier.height(32.dp))
                                TextButton(
                                    onClick = { showLiveSession = false },
                                    modifier = Modifier.alpha(0.8f)
                                ) {
                                    Icon(Icons.Default.ArrowBack, null, modifier = Modifier.size(16.dp), tint = Color.White)
                                    Spacer(Modifier.width(8.dp))
                                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "GERİ DÖN", "GO BACK"), color = Color.White, fontWeight = FontWeight.Medium)
                                }
                            }
                        } else if (step < 3) {
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Icon(Icons.Default.HistoryEdu, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(72.dp))
                                Spacer(Modifier.height(32.dp))
                                Text(text = when (step) {
                                    0 -> com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "KÜTÜPHANE KAPILARI AÇILIYOR...", "OPENING LIBRARY DOORS...")
                                    1 -> com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "SESSİZ MASALAR BULUNUYOR...", "FINDING QUIET DESKS...")
                                    else -> com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "ÇALIŞMA GRUBUNA KATILINIYOR...", "JOINING STUDY GROUP...")
                                }, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Spacer(Modifier.height(24.dp))
                                LinearProgressIndicator(color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(240.dp).height(2.dp))
                            }
                        } else {
                            // AI INTEGRATED RESEARCH CENTER & REAL LIBRARY (24/7 UNLIMITED / NO SHIFTS)
                            val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
                            DisposableEffect(lifecycleOwner) {
                                vm.joinLibraryRoom()
                                val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                                    if (event == androidx.lifecycle.Lifecycle.Event.ON_START) {
                                        vm.refreshLibraryPresence()
                                    }
                                }
                                lifecycleOwner.lifecycle.addObserver(observer)
                                onDispose {
                                    lifecycleOwner.lifecycle.removeObserver(observer)
                                    vm.leaveLibraryRoom()
                                }
                            }
                            val roomMembers by vm.libraryRoomMembers.collectAsState()
                            val roomCounts by vm.libraryRoomCounts.collectAsState()
                            val subRoomCounts by vm.librarySubRoomCounts.collectAsState()
                            val books by vm.books.collectAsState(initial = emptyList())
                            var liveSearchQuery by remember { mutableStateOf("") }
                            var liveReadingBook by remember { mutableStateOf<com.focuspath.app.core.data.local.BookEntity?>(null) }
                            var liveSelectedBook by remember { mutableStateOf<com.focuspath.app.core.data.local.BookEntity?>(null) }
                            var liveInternetBook by remember { mutableStateOf<InternetBookResult?>(null) }
                            var activeSessionTab by remember { mutableIntStateOf(0) }
                            LaunchedEffect(liveReadingBook, liveInternetBook) {
                                vm.setLibraryReading(liveReadingBook?.title ?: liveInternetBook?.title)
                            }

                            val liveFilePickerLauncher = rememberLauncherForActivityResult(
                                contract = ActivityResultContracts.OpenDocument()
                            ) { uri ->
                                uri?.let { vm.importBook(it, context) }
                            }

                            var showLensMenu by remember { mutableStateOf(false) }
                            var pendingCameraUri by remember { mutableStateOf<android.net.Uri?>(null) }
                            val lensCameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
                                val u = pendingCameraUri
                                if (ok && u != null) vm.visualSearch(u)
                            }
                            val launchLensCamera: () -> Unit = {
                                try {
                                    val dir = java.io.File(context.cacheDir, "lens").apply { mkdirs() }
                                    val file = java.io.File(dir, "lens_${System.currentTimeMillis()}.jpg")
                                    val uri = androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                    pendingCameraUri = uri
                                    lensCameraLauncher.launch(uri)
                                } catch (e: Exception) {
                                    Toast.makeText(context, com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Kamera başlatılamadı", "Could not start camera"), Toast.LENGTH_SHORT).show()
                                }
                            }
                            val lensPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                                if (granted) launchLensCamera() else Toast.makeText(context, com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Kamera izni gerekli", "Camera permission required"), Toast.LENGTH_SHORT).show()
                            }
                            val lensGalleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
                                uri?.let { vm.visualSearch(it) }
                            }

                            val filteredBooks = remember(books, liveSearchQuery) {
                                if (liveSearchQuery.isBlank()) books
                                else books.filter {
                                    it.title.contains(liveSearchQuery, true) ||
                                    it.author.contains(liveSearchQuery, true) ||
                                    it.category.contains(liveSearchQuery, true) ||
                                    it.tags.contains(liveSearchQuery, true) ||
                                    (it.textContent?.contains(liveSearchQuery, true) ?: false)
                                }
                            }

                            if (liveReadingBook != null) {
                                com.focuspath.app.ui.screens.task.BookReaderView(
                                    book = liveReadingBook!!,
                                    vm = vm,
                                    isEnglish = isEnglish,
                                    onDismiss = { liveReadingBook = null }
                                )
                            } else if (liveInternetBook != null) {
                                com.focuspath.app.ui.screens.task.InAppBookReader(
                                    book = liveInternetBook!!,
                                    isEnglish = isEnglish,
                                    onDismiss = { liveInternetBook = null }
                                )
                            } else {
                                LaunchedEffect(vm.downloadedBook.value) {
                                    vm.downloadedBook.value?.let { db ->
                                        liveReadingBook = db
                                        vm.downloadedBook.value = null
                                    }
                                }
                                LaunchedEffect(vm.downloadFallbackUrl.value) {
                                    if (vm.downloadFallbackUrl.value.isNotBlank() && !vm.isDownloadingBook.value) {
                                        val url = vm.downloadFallbackUrl.value
                                        vm.downloadFallbackUrl.value = ""
                                        val fallbackBook = InternetBookResult(
                                            title = "", authors = "", description = "",
                                            thumbnail = "", previewLink = url, infoLink = url,
                                            publishedDate = "", publisher = "", categories = "",
                                            pageCount = 0, isReadable = true, hasEpub = false,
                                            hasPdf = false, epubDownloadLink = "", pdfDownloadLink = ""
                                        )
                                        liveInternetBook = fallbackBook
                                    }
                                }
                                Column(modifier = Modifier.fillMaxSize()) {
                                    // Header
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f, fill = false)) {
                                            Text(
                                                text = com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "AI ARAŞTIRMA & KÜTÜPHANE", "AI RESEARCH & LIBRARY"),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "⚡ 7/24 SINIRSIZ ODAK", "⚡ 24/7 UNLIMITED"),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = AccentYellow,
                                                    fontWeight = FontWeight.Black,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (vm.isAutoDndEnabled.value) {
                                                    Spacer(Modifier.width(6.dp))
                                                    Surface(color = AccentRed.copy(0.1f), shape = RoundedCornerShape(8.dp), border = BorderStroke(0.5.dp, AccentRed.copy(alpha = 0.5f))) {
                                                        Text("STRICT", modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp), color = AccentRed.copy(alpha = 0.8f), fontSize = 7.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Surface(
                                                onClick = { vm.toggleRain() },
                                                color = if (vm.isRainEnabled.value) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f),
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, if (vm.isRainEnabled.value) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.3f))
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    Text("🌧️", fontSize = 12.sp)
                                                    Text(
                                                        text = if (vm.isRainEnabled.value) "AÇIK" else "KAPALI",
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (vm.isRainEnabled.value) MaterialTheme.colorScheme.primary else Color.Gray,
                                                        maxLines = 1
                                                    )
                                                }
                                            }

                                            Surface(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))) {
                                                val displayTime = if (vm.isPomodoroMode.value) vm.timeLeft.longValue else vm.timeElapsed.longValue
                                                val totalSecs = displayTime / 1000
                                                val hrs = totalSecs / 3600; val mins = (totalSecs % 3600) / 60; val secs = totalSecs % 60
                                                val timeText = if (hrs > 0) String.format(Locale.getDefault(), "%02d:%02d:%02d", hrs, mins, secs)
                                                               else String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
                                                Text(
                                                    text = timeText,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 14.sp,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(16.dp))

                                    // Sub-Tabs
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf(
                                            com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "📚 Kütüphane", "📚 Library") to 0,
                                            com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "🧠 AI Araştırma", "🧠 AI Research") to 1,
                                            com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "👥 Üyeler & Dosya", "👥 Peers & Files") to 2
                                        ).forEach { (label, tabIdx) ->
                                            FilterChip(
                                                selected = activeSessionTab == tabIdx,
                                                onClick = { activeSessionTab = tabIdx },
                                                label = { Text(label, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Clip) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(12.dp))

                                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                        when (activeSessionTab) {
                                            0 -> {
                                                // Real Library & Search Engine (Books open directly on tap)
                                                Column(modifier = Modifier.fillMaxSize()) {
                                                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        OutlinedTextField(
                                                            value = liveSearchQuery,
                                                            onValueChange = { liveSearchQuery = it; vm.clearInternetSearch() },
                                                            placeholder = { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Kitap ara ve direkt aç...", "Search books..."), color = Color.Gray, fontSize = 12.sp) },
                                                            leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Gray, modifier = Modifier.size(18.dp)) },
                                                            modifier = Modifier.weight(1f),
                                                            singleLine = true,
                                                            shape = RoundedCornerShape(12.dp),
                                                            keyboardActions = KeyboardActions(onSearch = {
                                                                if (liveSearchQuery.isNotBlank()) vm.searchInternetBooks(liveSearchQuery)
                                                            })
                                                        )
                                                        Box {
                                                            IconButton(onClick = { showLensMenu = true }) {
                                                                Icon(Icons.Default.PhotoCamera, null, tint = MaterialTheme.colorScheme.primary)
                                                            }
                                                            DropdownMenu(expanded = showLensMenu, onDismissRequest = { showLensMenu = false }) {
                                                                DropdownMenuItem(
                                                                    text = { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "📷 Fotoğraf Çek", "📷 Take Photo"), fontSize = 12.sp) },
                                                                    onClick = {
                                                                        showLensMenu = false
                                                                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) launchLensCamera()
                                                                        else lensPermissionLauncher.launch(Manifest.permission.CAMERA)
                                                                    }
                                                                )
                                                                DropdownMenuItem(
                                                                    text = { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "🖼️ Galeriden Seç", "🖼️ Choose from Gallery"), fontSize = 12.sp) },
                                                                    onClick = {
                                                                        showLensMenu = false
                                                                        lensGalleryLauncher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                                                    }
                                                                )
                                                            }
                                                        }
                                                        IconButton(onClick = {
                                                            if (liveSearchQuery.isNotBlank()) vm.searchInternetBooks(liveSearchQuery)
                                                        }) {
                                                            Icon(Icons.Default.Language, null, tint = AccentYellow, modifier = Modifier.size(24.dp))
                                                        }
                                                        IconButton(onClick = { liveFilePickerLauncher.launch(arrayOf("application/pdf", "application/epub+zip", "text/plain")) }) {
                                                            Icon(Icons.Default.AddCircle, null, tint = MaterialTheme.colorScheme.primary)
                                                        }
                                                    }
                                                    if (vm.isVisualSearching.value || vm.visualSearchResult.value != null || vm.visualSearchError.value.isNotBlank()) {
                                                        val vsResult = vm.visualSearchResult.value
                                                        var researchShown by remember(vm.visualSearchResult.value) { mutableStateOf(false) }
                                                        AlertDialog(
                                                            onDismissRequest = { vm.clearVisualSearch() },
                                                            confirmButton = {
                                                                TextButton(onClick = { vm.clearVisualSearch() }) {
                                                                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Kapat", "Close"), color = Color.White)
                                                                }
                                                            },
                                                            containerColor = Color(0xFF121212),
                                                            title = { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "🔍 Görsel Arama", "🔍 Visual Search"), color = Color.White) },
                                                            text = {
                                                                Column(
                                                                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                                                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                                                ) {
                                                                    if (vm.visualSearchImageUri.value != null) {
                                                                        AsyncImage(
                                                                            model = vm.visualSearchImageUri.value,
                                                                            contentDescription = null,
                                                                            modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp)),
                                                                            contentScale = ContentScale.Crop
                                                                        )
                                                                    }
                                                                    if (vm.isVisualSearching.value) {
                                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = AccentYellow)
                                                                            Spacer(Modifier.width(10.dp))
                                                                            Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Görsel analiz ediliyor...", "Analyzing image..."), color = AccentYellow, fontSize = 12.sp)
                                                                        }
                                                                    }
                                                                    if (vm.visualSearchError.value.isNotBlank()) {
                                                                        Text(vm.visualSearchError.value, color = Color(0xFFFF5252), fontSize = 12.sp)
                                                                    }
                                                                    vsResult?.let { r ->
                                                                        if (r.title.isNotBlank()) Text(r.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                                                        if (r.author.isNotBlank()) Text(r.author, color = Color.Gray, fontSize = 12.sp)
                                                                        if (r.description.isNotBlank()) Text(r.description, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                                                                        if (r.extractedText.isNotBlank()) {
                                                                            Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Algılanan Metin", "Detected Text"), color = AccentYellow, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                                            Surface(color = Color.Black.copy(alpha = 0.4f), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                                                Text(r.extractedText, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, modifier = Modifier.padding(8.dp))
                                                                            }
                                                                            TextButton(onClick = {
                                                                                (context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager).setPrimaryClip(android.content.ClipData.newPlainText("lens", r.extractedText))
                                                                                Toast.makeText(context, com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Kopyalandı", "Copied"), Toast.LENGTH_SHORT).show()
                                                                            }) {
                                                                                Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Kopyala", "Copy"), color = MaterialTheme.colorScheme.primary)
                                                                            }
                                                                        }
                                                                        Button(
                                                                            onClick = {
                                                                                val bookQuery = if (r.title.isNotBlank()) listOf(r.title, r.author).filter { it.isNotBlank() }.joinToString(" ") else r.searchQuery
                                                                                liveSearchQuery = bookQuery
                                                                                activeSessionTab = 0
                                                                                vm.searchInternetBooks(bookQuery)
                                                                                vm.clearVisualSearch()
                                                                            },
                                                                            modifier = Modifier.fillMaxWidth(),
                                                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                                                        ) {
                                                                            Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "📚 Kitaplarda Ara", "📚 Search Books"), color = Color.Black, fontWeight = FontWeight.Bold)
                                                                        }
                                                                        OutlinedButton(
                                                                            onClick = {
                                                                                try {
                                                                                    val url = "https://www.google.com/search?q=" + java.net.URLEncoder.encode(r.searchQuery, "UTF-8")
                                                                                    context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)))
                                                                                } catch (e: Exception) {
                                                                                    Toast.makeText(context, com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Tarayıcı açılamadı", "Could not open browser"), Toast.LENGTH_SHORT).show()
                                                                                }
                                                                            },
                                                                            modifier = Modifier.fillMaxWidth()
                                                                        ) {
                                                                            Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "🌐 Web'de Ara", "🌐 Search Web"), color = MaterialTheme.colorScheme.primary)
                                                                        }
                                                                        OutlinedButton(
                                                                            onClick = {
                                                                                researchShown = true
                                                                                vm.researchTopic(r.searchQuery, isEnglish)
                                                                            },
                                                                            modifier = Modifier.fillMaxWidth()
                                                                        ) {
                                                                            Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "🧠 AI ile Araştır", "🧠 Research with AI"), color = MaterialTheme.colorScheme.primary)
                                                                        }
                                                                        if (researchShown) {
                                                                            if (vm.isResearching.value) {
                                                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary)
                                                                                    Spacer(Modifier.width(10.dp))
                                                                                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Araştırılıyor...", "Researching..."), color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                                                                                }
                                                                            } else if (vm.researchResult.value.isNotBlank()) {
                                                                                Surface(color = Color.Black.copy(alpha = 0.4f), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                                                    Column(modifier = Modifier.padding(10.dp)) {
                                                                                        Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "🧠 AI Araştırma Sonucu", "🧠 AI Research Result"), color = AccentYellow, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                                                        Spacer(Modifier.height(6.dp))
                                                                                        Text(vm.researchResult.value, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                                                                                    }
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        )
                                                    }
                                                    Spacer(Modifier.height(8.dp))

                                                    if (vm.isSearchingInternet.value) {
                                                        Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = AccentYellow)
                                                                Spacer(Modifier.width(10.dp))
                                                                Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "İnternette aranıyor...", "Searching internet..."), fontSize = 12.sp, color = AccentYellow)
                                                            }
                                                        }
                                                    }

                                                    if (vm.isDownloadingBook.value) {
                                                        Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                                CircularProgressIndicator(
                                                                    modifier = Modifier.size(28.dp),
                                                                    strokeWidth = 3.dp,
                                                                    color = MaterialTheme.colorScheme.primary,
                                                                    progress = if (vm.downloadProgress.value > 0) vm.downloadProgress.value / 100f else 0f
                                                                )
                                                                Spacer(Modifier.height(8.dp))
                                                                Text(
                                                                    if (vm.downloadProgress.value > 0)
                                                                        "${vm.downloadProgress.value}% — " + com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "İ indiriliyor...", "Downloading...")
                                                                    else com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Kitap indiriliyor...", "Downloading book..."),
                                                                    fontSize = 11.sp, color = MaterialTheme.colorScheme.primary
                                                                )
                                                            }
                                                        }
                                                    }

                                                    val internetResults = vm.internetBookResults.value
                                                    if (internetResults.isNotEmpty()) {
                                                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                                            Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "🌐 İnternet Sonuçları", "🌐 Internet Results"), fontSize = 11.sp, color = AccentYellow, fontWeight = FontWeight.Bold)
                                                            Spacer(Modifier.weight(1f))
                                                            TextButton(onClick = { vm.clearInternetSearch() }, contentPadding = PaddingValues(0.dp)) {
                                                                Text("✕", color = Color.Gray, fontSize = 14.sp)
                                                            }
                                                        }
                                                        Spacer(Modifier.height(4.dp))
                                                        LazyColumn(
                                                            modifier = Modifier.weight(1f),
                                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            items(internetResults.take(8)) { book ->
                                                                Surface(
                                                                    color = Color.Black.copy(alpha = 0.3f),
                                                                    shape = RoundedCornerShape(10.dp),
                                                                    border = BorderStroke(1.dp, AccentYellow.copy(alpha = 0.3f))
                                                                ) {
                                                                    Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                                                                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                                                            Column(modifier = Modifier.weight(1f)) {
                                                                                Text(book.title, fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                                                                if (book.authors.isNotBlank()) {
                                                                                    Text(book.authors, fontSize = 10.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                                                }
                                                                                if (book.categories.isNotBlank()) {
                                                                                    Text(book.categories, fontSize = 9.sp, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), maxLines = 1)
                                                                                }
                                                                            }
                                                                            if (book.hasPdf) {
                                                                                Surface(color = Color(0xFF4CAF50).copy(alpha = 0.2f), shape = RoundedCornerShape(4.dp)) {
                                                                                    Text("PDF", modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp), color = Color(0xFF4CAF50), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                                                                }
                                                                            }
                                                                        }
                                                                        Spacer(Modifier.height(6.dp))
                                                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                                            if (book.hasPdf || book.pdfDownloadLink.isNotBlank() || book.hasEpub || book.epubDownloadLink.isNotBlank()) {
                                                                                Button(
                                                                                    onClick = { vm.downloadInternetBook(book, context) },
                                                                                    modifier = Modifier.weight(1f),
                                                                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                                                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                                                                    shape = RoundedCornerShape(8.dp)
                                                                                ) {
                                                                                    Icon(Icons.Default.Download, null, tint = Color.Black, modifier = Modifier.size(14.dp))
                                                                                    Spacer(Modifier.width(4.dp))
                                                                                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "İndir & Oku", "Download & Read"), color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                                                                }
                                                                            }
                                                                            OutlinedButton(
                                                                                onClick = { liveInternetBook = book },
                                                                                modifier = Modifier.weight(1f),
                                                                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                                                                shape = RoundedCornerShape(8.dp),
                                                                                border = BorderStroke(1.dp, AccentYellow.copy(alpha = 0.5f))
                                                                            ) {
                                                                                Icon(Icons.Default.Language, null, tint = AccentYellow, modifier = Modifier.size(14.dp))
                                                                                Spacer(Modifier.width(4.dp))
                                                                                Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Web'de Aç", "Open in Web"), color = AccentYellow, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    } else if (!vm.isSearchingInternet.value) {
                                                        if (vm.internetSearchAttempted.value && vm.internetBookResults.value.isEmpty()) {
                                                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value,
                                                                        "İnternette kitap bulunamadı.",
                                                                        "No books found on the internet."),
                                                                        color = AccentYellow, fontSize = 12.sp, textAlign = TextAlign.Center)
                                                                    if (vm.internetSearchError.value.isNotBlank()) {
                                                                        Spacer(Modifier.height(4.dp))
                                                                        Text(vm.internetSearchError.value, color = Color.Gray, fontSize = 10.sp, textAlign = TextAlign.Center)
                                                                    }
                                                                    Spacer(Modifier.height(8.dp))
                                                                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value,
                                                                        "Cihazınızda kitap yok. + ile ekleyebilirsiniz.",
                                                                        "No local books. Tap + to add."),
                                                                        color = Color.Gray, fontSize = 11.sp, textAlign = TextAlign.Center)
                                                                }
                                                            }
                                                        } else if (filteredBooks.isEmpty()) {
                                                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                                Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Kitap bulunamadı. Eklemek için + tuşuna basın.", "No books found. Tap + to add."), color = Color.Gray, fontSize = 12.sp, textAlign = TextAlign.Center)
                                                            }
                                                        } else {
                                                            if (liveSearchQuery.isNotBlank() && filteredBooks.size == 1) {
                                                                Button(
                                                                    onClick = { liveReadingBook = filteredBooks.first() },
                                                                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                                                    shape = RoundedCornerShape(10.dp)
                                                                ) {
                                                                    Icon(Icons.Default.MenuBook, null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                                                    Spacer(Modifier.width(8.dp))
                                                                    Text(
                                                                        com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value,
                                                                            "Tek sonuç: '${filteredBooks.first().title}' — Direkt Aç",
                                                                            "Single result: '${filteredBooks.first().title}' — Open Directly"),
                                                                        color = Color.Black, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                                                                    )
                                                                }
                                                            }
                                                            androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                                                                columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(2),
                                                                modifier = Modifier.fillMaxSize(),
                                                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                            ) {
                                                                items(filteredBooks) { book ->
                                                                    val matchedInContent = liveSearchQuery.isNotBlank() &&
                                                                        (book.textContent?.contains(liveSearchQuery, true) ?: false) &&
                                                                        !book.title.contains(liveSearchQuery, true) &&
                                                                        !book.author.contains(liveSearchQuery, true)
                                                                    com.focuspath.app.ui.screens.task.BookCard(
                                                                        book = book,
                                                                        isEnglish = isEnglish,
                                                                        lang = lang,
                                                                        onClick = { liveSelectedBook = book },
                                                                        onDelete = { vm.deleteBook(book) },
                                                                        matchedInContent = matchedInContent
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            1 -> {
                                                // AI Research Center Popup Window
                                                var showResearchDialog by remember { mutableStateOf(false) }
                                                Column(
                                                    modifier = Modifier.fillMaxSize(),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center
                                                ) {
                                                    Icon(Icons.Default.Psychology, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(64.dp))
                                                    Spacer(Modifier.height(16.dp))
                                                    Text(
                                                        com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "AI Entegre Araştırma Merkezi", "AI Integrated Research Center"),
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                    )
                                                    Text(
                                                        com.focuspath.app.util.AppLanguage.tt(
                                                            vm.languageCode.value,
                                                            "Kütüphanenizdeki kitaplarla ilgili derinlemesine araştırma yapmak için pencereyi açın.",
                                                            "Open the research window to conduct deep research using books in your library."
                                                        ),
                                                        fontSize = 12.sp,
                                                        color = Color.Gray,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.padding(horizontal = 24.dp)
                                                    )
                                                    Spacer(Modifier.height(24.dp))
                                                    Button(
                                                        onClick = { showResearchDialog = true },
                                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                                        shape = RoundedCornerShape(12.dp)
                                                    ) {
                                                        Icon(Icons.Default.Search, null, tint = Color.Black)
                                                        Spacer(Modifier.width(8.dp))
                                                        Text(
                                                            com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "ARAŞTIRMA PENCERESİNİ AÇ", "OPEN RESEARCH WINDOW"),
                                                            color = Color.Black,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }

                                                if (showResearchDialog) {
                                                    com.focuspath.app.ui.screens.task.ResearchCenterDialog(
                                                        vm = vm,
                                                        lang = lang,
                                                        isEnglish = isEnglish,
                                                        books = books,
                                                        onDismiss = { showResearchDialog = false }
                                                    )
                                                }
                                            }
                                            2 -> {
                                                // Peers & File Sharing / Peer Transfer ("Arkadaşa Dosya/Kitap Gönder")
                                                Column(modifier = Modifier.fillMaxSize()) {
                                                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "ARKADAŞA DOSYA & KİTAP GÖNDER", "SEND FILE & BOOK TO FRIEND"), style = MaterialTheme.typography.labelSmall, color = AccentYellow, fontWeight = FontWeight.Bold)
                                                    Spacer(Modifier.height(6.dp))
                                                    
                                                    if (books.isNotEmpty()) {
                                                        Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Paylaşılacak Kitaplar:", "Books to share:"), fontSize = 11.sp, color = Color.Gray)
                                                        Spacer(Modifier.height(4.dp))
                                                        LazyColumn(modifier = Modifier.height(100.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                            items(books) { book ->
                                                                Surface(
                                                                    color = Color.Black.copy(alpha = 0.4f),
                                                                    shape = RoundedCornerShape(8.dp),
                                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(0.3f))
                                                                ) {
                                                                    Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                                                        Text(book.title, fontSize = 11.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                                            Button(
                                                                                onClick = { vm.shareBookFile(book, context) },
                                                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                                                modifier = Modifier.height(28.dp)
                                                                            ) {
                                                                                Icon(Icons.Default.Share, null, tint = Color.White, modifier = Modifier.size(12.dp))
                                                                                Spacer(Modifier.width(4.dp))
                                                                                Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Gönder", "Send"), fontSize = 10.sp)
                                                                            }
                                                                            OutlinedButton(
                                                                                onClick = { vm.printBookFile(book, context) },
                                                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                                                modifier = Modifier.height(28.dp),
                                                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(0.5f))
                                                                            ) {
                                                                                Icon(Icons.Default.Print, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(12.dp))
                                                                                Spacer(Modifier.width(4.dp))
                                                                                Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Yazdır", "Print"), color = MaterialTheme.colorScheme.primary, fontSize = 10.sp)
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                        Spacer(Modifier.height(12.dp))
                                                    }

                                                    val currentRoom = libraryRoomById(vm.currentLibraryRoomId.value)
                                                    val currentPlanet = libraryPlanetById(currentRoom.planetId)
                                                    val planetRooms = libraryRoomsForPlanet(currentPlanet.id)
                                                    LazyRow(
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
                                                    ) {
                                                        items(LIBRARY_PLANETS, key = { it.id }) { planet ->
                                                            val selected = planet.id == currentPlanet.id
                                                            val planetCount = roomCounts[planet.id] ?: 0
                                                            Surface(
                                                                shape = RoundedCornerShape(16.dp),
                                                                color = if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.08f),
                                                                modifier = Modifier.clickable { vm.switchLibraryPlanet(planet.id) }
                                                            ) {
                                                                Text(
                                                                    "${planet.emoji} ${com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, planet.nameTr, planet.nameEn)} · $planetCount",
                                                                    color = if (selected) Color.Black else Color.White,
                                                                    fontSize = 11.sp,
                                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                    LazyRow(
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
                                                    ) {
                                                        items(planetRooms, key = { it.id }) { room ->
                                                            val selected = room.id == vm.currentLibraryRoomId.value
                                                            Surface(
                                                                shape = RoundedCornerShape(12.dp),
                                                                color = if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.08f),
                                                                modifier = Modifier.clickable { vm.switchLibraryRoom(room.id) }
                                                            ) {
                                                                Text(
                                                                    "${currentPlanet.emoji} ${com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, currentPlanet.nameTr, currentPlanet.nameEn)} ${room.subRoom} · ${subRoomCounts[room.id] ?: 0}",
                                                                    color = if (selected) Color.Black else Color.White,
                                                                    fontSize = 10.sp,
                                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "${currentRoom.emoji} ${currentRoom.nameTr} ${currentRoom.subRoom} Odası (${roomMembers.size})", "${currentRoom.emoji} ${currentRoom.nameEn} ${currentRoom.subRoom} Room (${roomMembers.size})"), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                                    Spacer(Modifier.height(4.dp))
                                                    vm.libraryDebugInfo.value?.let { dbg ->
                                                        Column(modifier = Modifier.fillMaxWidth()) {
                                                            Text("DEBUG:", color = Color.Yellow.copy(alpha = 0.7f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                            dbg.split("\n").forEach { line ->
                                                                Text(line, color = Color.Yellow.copy(alpha = 0.5f), fontSize = 8.sp)
                                                            }
                                                        }
                                                        Spacer(Modifier.height(4.dp))
                                                    }
                                                    vm.libraryRoomError.value?.let { err ->
                                                        Text(err, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                                                        Spacer(Modifier.height(4.dp))
                                                    }
                                                    if (roomMembers.isEmpty()) {
                                                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                                            Text(
                                                                if (vm.libraryRoomConnected.value)
                                                                    com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Bu odada şu an kimse yok", "This room is empty right now")
                                                                else
                                                                    com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Kütüphaneye bağlanılıyor...", "Connecting to library..."),
                                                                color = Color.Gray,
                                                                fontSize = 11.sp
                                                            )
                                                        }
                                                    } else {
                                                        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                            items(roomMembers, key = { it.email }) { member ->
                                                                LibraryMemberRow(member, vm)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(12.dp))
                                    Button(
                                        onClick = { vm.syncXpToFirestore(isFocusing = false); showLiveSession = false ; vm.toggleTimer(context, false) },
                                        colors = ButtonDefaults.buttonColors(containerColor = AccentRed),
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.ExitToApp, null, tint = Color.White)
                                        Spacer(Modifier.width(8.dp))
                                        Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "KÜTÜPHANEDEN AYRIL", "LEAVE LIBRARY"), color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            liveSelectedBook?.let { b ->
                                com.focuspath.app.ui.screens.task.BookDetailDialog(
                                    book = b,
                                    vm = vm,
                                    lang = lang,
                                    isEnglish = isEnglish,
                                    onDismiss = { liveSelectedBook = null },
                                    onRead = {
                                        liveSelectedBook = null
                                        liveReadingBook = b
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class AppNotification(
    val id: String,
    val emoji: String,
    val title: String,
    val body: String,
    val targetTab: Int
) {
    /** Okundu takibi için anahtar: içerik değişince bildirim yeniden okunmamış sayılır. */
    val readKey: String get() = "$id#${body.hashCode()}"
}

private fun buildNotifications(vm: TaskViewModel, currentLangCode: String): List<AppNotification> {
    val out = mutableListOf<AppNotification>()
    val tt: (String, String) -> String = { tr, en ->
        com.focuspath.app.util.AppLanguage.tt(currentLangCode, tr, en)
    }

    if (vm.hasUpdate.value) {
        out += AppNotification(
            id = "update",
            emoji = "⬆️",
            title = tt("Güncelleme hazır", "Update available"),
            body = vm.updateVersionName.value.ifBlank { tt("Yeni sürüm yayında", "A new version is out") },
            targetTab = 6
        )
    }

    val vault = vm.officeVaultCoins.intValue
    val cap = vm.officeVaultCap()
    if (cap > 0 && vault >= cap) {
        out += AppNotification(
            id = "vault",
            emoji = "💰",
            title = tt("Ofis kasası doldu", "Office vault is full"),
            body = tt("$vault altın bekliyor, topla", "$vault coins waiting, collect now"),
            targetTab = 4
        )
    }

    if (vm.isWaterRewardAvailable.value) {
        out += AppNotification(
            id = "water",
            emoji = "💧",
            title = tt("Su ödülün hazır", "Water reward ready"),
            body = tt("Ödülünü almak için dokun", "Tap to claim your reward"),
            targetTab = 5
        )
    }

    if (vm.showMysteryBox.value) {
        out += AppNotification(
            id = "mystery",
            emoji = "🎁",
            title = tt("Gizemli kutu açılmayı bekliyor", "Mystery box is waiting"),
            body = tt("Kutunu aç, ödülünü gör", "Open your box to see the reward"),
            targetTab = 0
        )
    }

    if (!vm.dailyBriefingText.value.isNullOrBlank()) {
        out += AppNotification(
            id = "briefing",
            emoji = "📋",
            title = tt("Günün özeti hazır", "Daily briefing ready"),
            body = vm.dailyBriefingText.value!!.take(90),
            targetTab = 0
        )
    }

    return out
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotificationSheet(
    vm: TaskViewModel,
    currentLangCode: String,
    onDismiss: () -> Unit,
    onNavigate: (Int) -> Unit
) {
    val items = buildNotifications(vm, currentLangCode)
    val tt: (String, String) -> String = { tr, en ->
        com.focuspath.app.util.AppLanguage.tt(currentLangCode, tr, en)
    }
    val unreadCount = items.count { !vm.isNotificationRead(it.readKey) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    tt("BİLDİRİMLER", "NOTIFICATIONS"),
                    style = MaterialTheme.typography.labelLarge,
                    color = TerminalGreen,
                    letterSpacing = 2.sp
                )
                if (items.isNotEmpty()) {
                    TextButton(
                        onClick = { vm.markNotificationsRead(items.map { it.readKey }) },
                        enabled = unreadCount > 0
                    ) {
                        Text(
                            tt("Tümünü okundu işaretle", "Mark all as read"),
                            fontSize = 11.sp,
                            color = if (unreadCount > 0) TerminalGreen else Color.Gray
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))

            if (items.isEmpty()) {
                Text(
                    tt("Şu an bildirim yok.", "No notifications right now."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                )
            } else {
                items.forEach { n ->
                    val isRead = vm.isNotificationRead(n.readKey)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clickable {
                                vm.markNotificationRead(n.readKey)
                                onDismiss()
                                onNavigate(n.targetTab)
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isRead) 0.18f else 0.35f),
                        border = BorderStroke(1.dp, TerminalGreen.copy(alpha = if (isRead) 0.10f else 0.22f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(n.emoji, fontSize = 20.sp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    n.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isRead) FontWeight.Normal else FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (isRead) 0.6f else 1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    n.body,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (isRead) 0.4f else 0.6f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (!isRead) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .background(AccentRed, CircleShape)
                                )
                                Spacer(Modifier.width(8.dp))
                            }
                            Icon(
                                Icons.Default.ChevronRight,
                                null,
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskTopBar(
    pagerState: androidx.compose.foundation.pager.PagerState,
    vm: TaskViewModel,
    lang: Map<String, String>,
    currentLangCode: String,
    context: Context,
    onSearchClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLoginClick: () -> Unit
) {
    val selectedTab by remember { derivedStateOf { pagerState.currentPage } }
    val title = remember(selectedTab, currentLangCode, lang) {
        when (selectedTab) {
            0 -> lang["home"] ?: "Ana Sayfa"
            1 -> lang["tasks"] ?: "Görevler"
            2 -> lang["games"] ?: "Oyunlar"
            3 -> lang["cal"] ?: "Takvim"
            4 -> lang["office"] ?: "Sanal Ofis"
            5 -> lang["waterReminder"] ?: "Water Reminder"
            6 -> lang["settings"] ?: "Ayarlar"
            else -> "FocusPath"
        }
    }

    Column {
        TopAppBar(
            title = {
                Column {
                    Text(title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    Text(
                        text = if (vm.isLoggedIn.value) vm.userEmail.value else (lang["offlineMode"] ?: "OFFLINE MODE"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            actions = {
                IconButton(onClick = onSearchClick) {
                    Icon(Icons.Default.Search, contentDescription = lang["search"] ?: "Search")
                }

                IconButton(onClick = onNotificationClick) {
                    val notifCount = buildNotifications(vm, currentLangCode).count { !vm.isNotificationRead(it.readKey) }
                    BadgedBox(
                        badge = {
                            if (notifCount > 0) {
                                Badge(containerColor = AccentRed) {
                                    Text(if (notifCount > 9) "9+" else notifCount.toString())
                                }
                            }
                        }
                    ) {
                        Icon(
                            if (notifCount > 0) Icons.Default.NotificationsActive else Icons.Default.NotificationsNone,
                            null,
                            tint = if (notifCount > 0) AccentRed else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Default.Settings, null)
                }

                IconButton(onClick = { if (vm.isLoggedIn.value) vm.logoutGoogle(context) else onLoginClick() }) {
                    if (vm.isLoggedIn.value) {
                        ProfileImage(
                            photoUrl = vm.userPhotoUrl.value,
                            name = vm.userName.value,
                            email = vm.userEmail.value,
                            size = 32.dp
                        )
                    } else {
                        Icon(Icons.Default.Login, null)
                    }
                }
            }
        )

        val terminalColor = MaterialTheme.colorScheme.primary
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val navItems = remember(lang) {
                    listOf(
                        (lang["nav_quest"] ?: "QUEST") to { com.focuspath.app.MainActivity.showQuestDialogState.value = true },
                        (lang["nav_incoming"] ?: "INCOMING") to { com.focuspath.app.MainActivity.showIncomingTasksDialogState.value = true },
                        (lang["nav_achieve"] ?: "ACHIEVE") to { com.focuspath.app.MainActivity.showAchievementDialogState.value = true },
                        (lang["nav_notes"] ?: "NOTES") to { com.focuspath.app.MainActivity.showNotesDialogState.value = true }
                    )
                }

                navItems.forEach { (label, action) ->
                    TextButton(
                        onClick = action,
                        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.textButtonColors(containerColor = terminalColor.copy(alpha = 0.14f)),
                        modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                    ) {
                        Text(
                            text = label,
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp
                            ),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskBottomBar(
    pagerState: androidx.compose.foundation.pager.PagerState,
    vm: TaskViewModel,
    lang: Map<String, String>,
    activeTaskCount: Int,
    onTabSelect: (Int) -> Unit
) {
    // targetPage okuması sayesinde dokunulan sekme vurgusu animasyon yarısını beklemeden anında tepki verir.
    val activeTab by remember { derivedStateOf { pagerState.targetPage } }
    val bannerScreen = remember(activeTab) {
        when (activeTab) {
            0 -> "home"
            1 -> "tasks"
            2 -> "games"
            3 -> "timer"
            4 -> "office"
            5 -> "water"
            else -> "settings"
        }
    }
    val bannerAllowed = !vm.isPremium.value &&
        activeTab != 6 &&
        !(activeTab == 3 && vm.isFocusActive.value)

    val tabs = remember(lang) {
        listOf(
            Triple(0, Icons.Default.Home, lang["home"] ?: ""),
            Triple(1, Icons.Default.CheckCircle, lang["tasks"] ?: ""),
            Triple(2, Icons.Default.SportsEsports, lang["games"] ?: ""),
            Triple(3, Icons.Default.CalendarMonth, lang["cal"] ?: ""),
            Triple(4, Icons.Default.Business, lang["office"] ?: ""),
            Triple(5, Icons.Default.WaterDrop, lang["water"] ?: "")
        )
    }

    Column {
        AdMobBanner(
            placement = "bottom_bar",
            screenName = bannerScreen,
            visible = bannerAllowed
        )
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            shadowElevation = 10.dp
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().height(70.dp)
            ) {
                val itemWidth = maxWidth / tabs.size
                val isTabInBottomBar = activeTab in tabs.indices
                val clampedIndex = activeTab.coerceIn(0, tabs.lastIndex)
                val indicatorX = animateDpAsState(
                    targetValue = itemWidth * clampedIndex,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                    label = "tabIndicatorX"
                )
                val indicatorAlpha = animateFloatAsState(
                    targetValue = if (isTabInBottomBar) 1f else 0f,
                    animationSpec = tween(150),
                    label = "tabIndicatorAlpha"
                )
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            translationX = indicatorX.value.toPx()
                            alpha = indicatorAlpha.value
                        }
                        .width(itemWidth)
                        .fillMaxHeight()
                        .padding(horizontal = 8.dp, vertical = 9.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(TerminalGreen.copy(alpha = 0.13f))
                        .border(1.dp, TerminalGreen.copy(alpha = 0.32f), RoundedCornerShape(16.dp))
                )
                Row(modifier = Modifier.fillMaxSize()) {
                    tabs.forEach { (index, icon, label) ->
                        val isSelected = activeTab == index
                        val animatedScale = animateFloatAsState(
                            targetValue = if (isSelected) 1.14f else 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "tabScale"
                        )
                        val lift = animateDpAsState(
                            targetValue = if (isSelected) (-2).dp else 0.dp,
                            animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
                            label = "tabLift"
                        )
                        val iconTint by animateColorAsState(
                            targetValue = if (isSelected) TerminalGreen else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                            animationSpec = tween(140),
                            label = "tabTint"
                        )
                        val labelColor by animateColorAsState(
                            targetValue = if (isSelected) TerminalGreen else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            animationSpec = tween(140),
                            label = "tabLabel"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onTabSelect(index) },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.graphicsLayer { translationY = lift.value.toPx() }
                            ) {
                                Box(modifier = Modifier.graphicsLayer {
                                    scaleX = animatedScale.value; scaleY = animatedScale.value
                                }) {
                                    if (index == 1) {
                                        BadgedBox(badge = {
                                            if (activeTaskCount > 0) {
                                                Badge(containerColor = AccentRed) { Text("$activeTaskCount") }
                                            }
                                        }) { Icon(icon, null, tint = iconTint) }
                                    } else {
                                        Icon(icon, null, tint = iconTint)
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = label,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    color = labelColor,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = if (label.length > 8) 9.sp else 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UserLiveRow(user: LeaderboardUser, isEnglish: Boolean, isMe: Boolean, vm: TaskViewModel) {
    val displayPhoto = if (isMe) vm.userPhotoUrl.value else user.photoUrl

    Surface(
        color = if (isMe) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.Black.copy(alpha = 0.6f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, if (isMe) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            ProfileImage(
                photoUrl = displayPhoto,
                name = user.name,
                email = user.email,
                size = 36.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    user.name.uppercase(),
                    color = if (isMe) MaterialTheme.colorScheme.primary.copy(alpha = 0.9f) else Color.White.copy(alpha = 0.8f),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "DURUM: DERİN_ODAK", "STATUS: DEEP_FOCUS"),
                    color = if (isMe) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp
                )
            }

            // CANLI EMOJİ GÖSTERİMİ (Kaldırıldı)

            if (user.isFocusing) {
                Icon(Icons.Default.Bolt, null, tint = AccentYellow, modifier = Modifier.size(20.dp))
            }
        }
    }

}

@Composable
fun LibraryMemberRow(member: LibraryRoomMember, vm: TaskViewModel) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            now = System.currentTimeMillis()
        }
    }

    val isFocusing = if (member.isMe) vm.isFocusActive.value else member.isFocusing
    val isPomodoro = if (member.isMe) vm.isPomodoroMode.value else member.isPomodoro
    val focusEndsAt = if (member.isMe) System.currentTimeMillis() + vm.timeLeft.longValue else member.focusEndsAt
    val focusStartedAt = if (member.isMe) System.currentTimeMillis() - vm.timeElapsed.longValue else member.focusStartedAt

    val statusText = when {
        isFocusing && isPomodoro && focusEndsAt > now -> {
            val remaining = (focusEndsAt - now).coerceAtLeast(0) / 1000
            val timeStr = String.format("%02d:%02d", remaining / 60, remaining % 60)
            com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "ODAKTA • $timeStr kaldı", "FOCUSING • $timeStr left")
        }
        isFocusing && !isPomodoro && focusStartedAt > 0 -> {
            val elapsed = (now - focusStartedAt).coerceAtLeast(0) / 1000
            val timeStr = if (elapsed >= 3600) String.format("%d:%02d:%02d", elapsed / 3600, (elapsed % 3600) / 60, elapsed % 60)
            else String.format("%02d:%02d", elapsed / 60, elapsed % 60)
            com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "ODAKTA • ∞ $timeStr", "FOCUSING • ∞ $timeStr")
        }
        isFocusing -> com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "ODAKTA", "FOCUSING")
        else -> com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "MOLADA", "ON BREAK")
    }

    Surface(
        color = if (member.isMe) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.Black.copy(alpha = 0.6f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, if (member.isMe) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            ProfileImage(
                photoUrl = member.photoUrl,
                name = member.name,
                email = member.email,
                size = 36.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    (member.name + if (member.isMe) com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, " (Siz)", " (You)") else "").uppercase(),
                    color = if (member.isMe) MaterialTheme.colorScheme.primary.copy(alpha = 0.9f) else Color.White.copy(alpha = 0.8f),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    statusText,
                    color = if (member.isMe) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp
                )
                if (!member.readingTitle.isNullOrBlank()) {
                    Text(
                        "📖 ${member.readingTitle}",
                        color = Color.Gray,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (isFocusing) {
                Icon(Icons.Default.Bolt, null, tint = AccentYellow, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun TaskTabFull(
    vm: TaskViewModel,
    taskList: List<TaskEntity>,
    allTasksList: List<TaskEntity>,
    selectedDate: Long,
    lang: Map<String, String>,
    currentLangCode: String,
    greeting: String,
    currentQuote: String,
    haptic: androidx.compose.ui.hapticfeedback.HapticFeedback,
    context: Context,
    isLandscape: Boolean,
    onShowClearDialog: () -> Unit,
    onShowEditDialog: (TaskEntity) -> Unit,
    onShowDeleteConfirm: (TaskEntity) -> Unit,
    onShowReminderDialog: (TaskEntity) -> Unit,
    onShowQuoteHistory: () -> Unit,
    onNavigateToAi: () -> Unit,
    searchFocusTick: Int = 0
) {
    fun st(tr: String, en: String, es: String = en): String {
        com.focuspath.app.util.AppStrings.tByEn(currentLangCode, en)?.let { return it }
        return when (currentLangCode) {
            "en" -> en
            "es" -> es
            "tr" -> tr
            else -> en
        }
    }
    val isEnglish = currentLangCode != "tr"

    var tabTaskInput by rememberSaveable { mutableStateOf("") }; var tabTaskNotes by rememberSaveable { mutableStateOf("") }
    var tabSelectedCategory by rememberSaveable { mutableStateOf("Genel") }; var tabSelectedPriority by rememberSaveable { mutableStateOf(1) }
    var tabDailyFocus by rememberSaveable { mutableStateOf("") }
    var tabSearchQuery by rememberSaveable { mutableStateOf("") }
    var tabTaskFilter by rememberSaveable { mutableStateOf(0) }; var tabCategoryFilter by rememberSaveable { mutableStateOf("Tümü") }; var tabPriorityFilter by rememberSaveable { mutableStateOf(-1) }

    var showTomorrowDialog by remember { mutableStateOf(false) }
    var habitToDelete by remember { mutableStateOf<HabitEntity?>(null) }

    val searchFocusRequester = remember { FocusRequester() }
    val searchKeyboard = LocalSoftwareKeyboardController.current

    // Her tuş vuruşunda sorguyu göndermek yerine 250 ms bekle: LaunchedEffect iptal
    // edildiği için bu doğal bir debounce olur ve liste gereksiz yeniden filtrelenmez.
    LaunchedEffect(tabSearchQuery) {
        delay(250)
        vm.setSearchQuery(tabSearchQuery)
    }

    // Üst bardaki büyüteç tıklandığında arama kutusuna odaklan ve klavyeyi aç.
    // Sayfa geçişi bitmeden odak istenirse FocusRequester henüz bağlı olmayabilir;
    // bu yüzden kısa bir bekleme ve güvenli çağrı kullanılıyor.
    LaunchedEffect(searchFocusTick) {
        if (searchFocusTick > 0) {
            delay(150)
            runCatching { searchFocusRequester.requestFocus() }
            searchKeyboard?.show()
        }
    }
    LaunchedEffect(tabTaskFilter) { vm.setTaskFilter(tabTaskFilter) }
    LaunchedEffect(tabCategoryFilter) { vm.setCategoryFilter(tabCategoryFilter) }
    LaunchedEffect(tabPriorityFilter) { vm.setPriorityFilter(tabPriorityFilter) }

    LaunchedEffect(vm.isFocusActive.value) {
        while(vm.isFocusActive.value) {
            vm.checkIntervalChime()
            delay(10000L)
        }
    }

    val counts = remember(allTasksList) {
        derivedStateOf {
            val done = allTasksList.count { it.isCompleted }
            allTasksList.size to done
        }
    }.value
    val totalCount = counts.first
    val doneCount = counts.second
    val isMinimalist = vm.isMinimalistMode.value
    
    // Smooth scrolling physics optimized for ADHD focus
    val flingBehavior = ScrollableDefaults.flingBehavior()
    val itemAnimationSpec = remember {
        spring<IntOffset>(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        flingBehavior = flingBehavior
    ) {

        item(key = "habit_chain_section", contentType = "habit") {
            val habits by vm.allHabits.collectAsState()
            var showAddHabit by remember { mutableStateOf(false) }
            var newHabitName by remember { mutableStateOf("") }

            Column(modifier = Modifier.fillMaxWidth().animateItemPlacement(itemAnimationSpec)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = st("🔥 ALIŞKANLIK ZİNCİRİ", "🔥 HABIT CHAIN", "🔥 CADENA DE HÁBITOS"),
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentRed,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                    )
                }
                
                if (habits.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.2f)),
                        border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.1f))
                    ) {
                        Text(
                            text = st("Zinciri kırma! İlk alışkanlığını ekle.", "Don't break the chain! Add your first habit.", "¡No rompas la cadena! Añade tu primer hábito."),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    androidx.compose.foundation.lazy.LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    ) {
                        items(habits, key = { it.id }) { habit ->
                            val isDoneToday = isSameDay(habit.lastCompletedDate, System.currentTimeMillis())
                            Card(
                                modifier = Modifier
                                    .width(120.dp)
                                    .combinedClickable(
                                        onClick = { if(!isDoneToday) vm.toggleHabit(habit) },
                                        onLongClick = { 
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            habitToDelete = habit 
                                        }
                                    ),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if(isDoneToday) TerminalGreen.copy(alpha = 0.2f) else Color.Black.copy(alpha = 0.4f)
                                ),
                                border = BorderStroke(1.dp, if(isDoneToday) TerminalGreen.copy(0.5f) else Color.Gray.copy(alpha = 0.2f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(40.dp)) {
                                        CircularProgressIndicator(
                                            progress = { 1f },
                                            color = if(isDoneToday) TerminalGreen else Color.Gray.copy(alpha = 0.1f),
                                            strokeWidth = 2.dp
                                        )
                                        Icon(
                                            if(isDoneToday) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                            null,
                                            tint = if(isDoneToday) TerminalGreen else Color.Gray,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(habit.title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${habit.streak} 🔥", style = MaterialTheme.typography.labelSmall, color = AccentRed, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
                Surface(
                    onClick = { showAddHabit = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(11.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = st("ALIŞKANLIK EKLE", "ADD HABIT", "AÑADIR HÁBITO"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (showAddHabit) {
                AlertDialog(
                    onDismissRequest = { showAddHabit = false },
                    title = { Text(st("Alışkanlık Ekle", "Add Habit", "Añadir Hábito")) },
                    text = {
                        OutlinedTextField(
                            value = newHabitName,
                            onValueChange = { newHabitName = it },
                            placeholder = { Text(st("örn. Kitap Oku", "e.g. Read Book", "ej. Leer Libro")) },
                            singleLine = true
                        )
                    },
                    confirmButton = {
                        Button(onClick = {
                            if (newHabitName.isNotBlank()) {
                                vm.addHabit(newHabitName)
                                newHabitName = ""
                                showAddHabit = false
                            }
                        }) { Text(st("Ekle", "Add", "Añadir")) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showAddHabit = false }) { Text(st("İptal", "Cancel", "Cancelar")) }
                    }
                )
            }
        }

        item(key = "greeting_card", contentType = "greeting") {
            Card(modifier = Modifier.fillMaxWidth().animateItemPlacement(itemAnimationSpec), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        Text(text = greeting, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)

                        val showInfo = vm.isLoggedIn.value || vm.userXp.value > 0
                        if (showInfo) {
                            Column {
                                val userTitle = com.focuspath.app.util.FocusRank.getTitle(vm.userXp.value.toLong(), currentLangCode)
                                val statusText = if (vm.isLoggedIn.value) "${vm.userEmail.value} | $userTitle" else st("Çevrimdışı | $userTitle", "Offline | $userTitle", "Desconectado | $userTitle")

                                Text(
                                    text = "$statusText / ${vm.userXp.value}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!isMinimalist) {
                                    Spacer(Modifier.height(4.dp))
                                    val xpProgress = (vm.userXp.value % 100) / 100f
                                    LinearProgressIndicator(progress = { xpProgress }, modifier = Modifier.width(120.dp).height(2.dp), color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                }
                            }
                        }
                        if (!isMinimalist) {
                            Text(text = currentQuote, style = MaterialTheme.typography.bodySmall, color = Color.Gray, modifier = Modifier.clickable { onShowQuoteHistory() }, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(8.dp))
                        }
                        Row(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Adjust, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(text = st("GÜNÜN ODAĞI: ", "TODAY'S GOAL: ", "ENFOQUE DEL DÍA: "), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            BasicTextField(value = tabDailyFocus, onValueChange = { tabDailyFocus = it }, textStyle = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium), cursorBrush = SolidColor(MaterialTheme.colorScheme.primary), modifier = Modifier.fillMaxWidth(), singleLine = true, decorationBox = { inner -> if (tabDailyFocus.isEmpty()) Text(st("Neye odaklanacaksın?", "What will you focus on?", "¿En qué te enfocarás?"), color = Color.Gray, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis); inner() })
                        }
                    if (!isMinimalist) {
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))) { Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) { Text(lang["statsTotal"] ?: st("Toplam", "Total", "Total"), fontSize = 9.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis); Text("$totalCount", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 16.sp) } }
                            Surface(modifier = Modifier.weight(1f), color = TerminalGreen.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, TerminalGreen.copy(alpha = 0.5f))) { Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) { Text(lang["statsDone"] ?: st("Biten", "Done", "Completadas"), fontSize = 9.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis); Text("$doneCount", color = TerminalGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp) } }
                            Surface(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)) { Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) { Text(st("Seri", "Streak", "Racha"), fontSize = 9.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis); Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.LocalFireDepartment, null, tint = AccentYellow, modifier = Modifier.size(13.dp)); Text("${vm.userStreak.value}d", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 13.sp) } } }
                        }
                    }
                }
            }
        }

        item(key = "progress_indicator", contentType = "progress") {
            if (totalCount > 0) {
                val progress = doneCount.toFloat() / totalCount.toFloat()
                Column(modifier = Modifier.fillMaxWidth().animateItemPlacement(itemAnimationSpec)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(st("İlerleme", "Progress", "Progreso"), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(4.dp), color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                }
            }
        }

        item(key = "add_task_form", contentType = "form") {
            Column(modifier = Modifier.animateItemPlacement(itemAnimationSpec)) {
                OutlinedTextField(
                    value = tabTaskInput,
                    onValueChange = { tabTaskInput = it },
                    label = { Text(st("Görev Başlığı", "Task Title", "Título de la Tarea")) },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tabTaskNotes,
                        onValueChange = { tabTaskNotes = it },
                        label = { Text(st("Notlar", "Details", "Detalles")) },
                        modifier = Modifier.weight(1f),
                        maxLines = 3,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )
                    OutlinedTextField(
                        value = vm.currentTaskEstimation.intValue.let { if(it == 0) "" else it.toString() },
                        onValueChange = { vm.currentTaskEstimation.intValue = it.toIntOrNull() ?: 0 },
                        label = { Text(st("Süre", "Mins", "Mins")) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { if (tabTaskInput.isNotBlank()) { vm.addTask(tabTaskInput, tabTaskNotes, tabSelectedCategory, tabSelectedPriority, selectedDate, 0, vm.currentTaskEstimation.intValue); tabTaskInput = "" ; tabTaskNotes = "" ; vm.currentTaskEstimation.intValue = 0 ; haptic.performHapticFeedback(HapticFeedbackType.LongPress) } })
                    )
                }
                Spacer(Modifier.height(6.dp))
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(
                            st("Genel", "General", "General") to "Genel",
                            st("İş", "Work", "Trabajo") to "İş",
                            st("Kod", "Code", "Código") to "Kod",
                            st("Okul", "School", "Escuela") to "Okul"
                        ).forEach { (displayCat, catVal) ->
                            FilterChip(
                                selected = tabSelectedCategory == catVal,
                                onClick = { tabSelectedCategory = catVal },
                                label = { Text(displayCat, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                leadingIcon = null,
                                modifier = Modifier.weight(1f).height(32.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                st("KOLAY", "EASY", "FÁCIL") to 0,
                                st("ORTA", "MEDIUM", "MEDIO") to 1,
                                st("ZOR", "HARD", "DIFÍCIL") to 2
                            ).forEach { (label, p) ->
                                FilterChip(
                                    selected = tabSelectedPriority == p,
                                    onClick = { tabSelectedPriority = p },
                                    label = { Text(label, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    leadingIcon = null,
                                    modifier = Modifier.weight(1f).height(32.dp)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("🪫", "🔋", "⚡").forEachIndexed { index, icon ->
                                Surface(
                                    onClick = { vm.setTaskEnergy(index) },
                                    shape = CircleShape,
                                    color = if(vm.selectedTaskEnergy.intValue == index) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    border = BorderStroke(1.dp, if(vm.selectedTaskEnergy.intValue == index) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.5f)),
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) { Text(icon, fontSize = 14.sp) }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Button(onClick = { if (tabTaskInput.isNotBlank()) { vm.addTask(tabTaskInput, tabTaskNotes, tabSelectedCategory, tabSelectedPriority, selectedDate, 0, vm.currentTaskEstimation.intValue); tabTaskInput = "" ; tabTaskNotes = "" ; vm.currentTaskEstimation.intValue = 0 ; haptic.performHapticFeedback(HapticFeedbackType.LongPress) } }, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) { Icon(Icons.Default.Add, null, tint = Color.Black); Spacer(Modifier.width(8.dp)); Text(st("EKLE", "ADD", "AÑADIR"), color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            }
        }

        stickyHeader {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 0.dp
            ) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    // ARA KISMI GÖRSEL İPUCU: Küçük bir aşağı ok veya belirgin border
                    OutlinedTextField(
                        value = tabSearchQuery,
                        onValueChange = { tabSearchQuery = it },
                        placeholder = { Text(lang["search"] ?: "", color = Color.Gray) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = lang["search"], tint = MaterialTheme.colorScheme.primary) },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (tabSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { tabSearchQuery = "" }) { Icon(Icons.Default.Close, contentDescription = st("Aramayı temizle", "Clear search", "Borrar búsqueda"), tint = Color.Gray) }
                                }
                                IconButton(onClick = { if (vm.isPremium.value) vm.setSortType((vm.sortType.value + 1) % 3) }) { Icon(when(vm.sortType.collectAsState().value) { 1 -> Icons.Default.Sort ; 2 -> Icons.Default.SortByAlpha ; else -> Icons.Default.LowPriority }, contentDescription = st("Sırala", "Sort", "Ordenar")) }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().focusRequester(searchFocusRequester),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { searchKeyboard?.hide() }),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                        )
                    )
                    if (tabSearchQuery.isNotBlank()) {
                        Text(
                            text = if (isEnglish) "${taskList.size} result(s)" else "${taskList.size} sonuç",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    // KAYDIRMA İPUCU: Liste başlarken minik bir gölge veya divider
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        ScrollableTabRow(selectedTabIndex = tabTaskFilter, edgePadding = 0.dp, containerColor = Color.Transparent, divider = {}, modifier = Modifier.weight(1f)) {
                            listOf(lang["all"] to 0, lang["active"] to 1, lang["completed"] to 2).forEach { (label, index) -> Tab(selected = tabTaskFilter == index, onClick = { tabTaskFilter = index }, text = { Text(label ?: "", fontSize = 11.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Clip, fontWeight = if(tabTaskFilter == index) FontWeight.Bold else FontWeight.Normal) }) }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (doneCount > 0) {
                                IconButton(onClick = {
                                    val summary = taskList.filter { it.isCompleted }.joinToString("\n") { "- ${it.title}" }
                                    context.startActivity(Intent.createChooser(Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, "FocusPath:\n$summary")
                                        type = "text/plain"
                                    }, null))
                                }) {
                                    Icon(Icons.Default.Share, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                }
                            }

                            if (taskList.any { !it.isCompleted }) {
                                IconButton(onClick = {
                                    val finalIndex = (0..7).random()
                                    vm.runDecisionSpinner(taskList.filter { !it.isCompleted }, isEnglish, finalIndex)
                                }) {
                                    Icon(Icons.Default.Casino, null, tint = AccentYellow, modifier = Modifier.size(16.dp))
                                }
                            }

                            if (doneCount > 0) {
                                TextButton(onClick = onShowClearDialog, contentPadding = PaddingValues(horizontal = 4.dp)) {
                                    Text(lang["clearDone"] ?: st("Temizle", "Clear", "Limpiar"), color = AccentRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                }
            }
        }

        itemsIndexed(taskList, key = { _, task -> task.id }, contentType = { _, _ -> "task" }) { index, task ->
            TaskItemCard(
                task = task,
                isPremium = vm.isPremium.value,
                itemModifier = Modifier
                    .fillMaxWidth()
                    .animateItemPlacement(animationSpec = itemAnimationSpec)
                    .graphicsLayer { clip = true },
                st = ::st,
                onToggle = {
                    vm.toggleTask(task)
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                },
                onFocus = {
                    vm.monotask.value = task
                    vm.isMonotasking.value = true
                },
                onSliceWithAi = {
                    if (vm.isPremium.value) {
                        vm.sliceTaskWithAi(task.title, isEnglish)
                    } else {
                        Toast.makeText(
                            context,
                            st("AI ile parçalama Premium özelliğidir.", "AI breakdown is a Premium feature.", "El desglose con IA es una función Premium."),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                onReminder = { onShowReminderDialog(task) },
                onEdit = { onShowEditDialog(task) },
                onDelete = { onShowDeleteConfirm(task) },
                onLongPress = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onShowEditDialog(task)
                }
            )
            if ((index + 1) % 8 == 0) {
                AdMobNativeCard(
                    placement = "task_list",
                    screenName = "tasks",
                    accentColor = MaterialTheme.colorScheme.primary,
                    cardIndex = index / 8
                )
            }
        }
        item(key = "task_list_spacer", contentType = "spacer") { Spacer(Modifier.height(80.dp)) } // Bottom bar için boşluk
    }

    if (showTomorrowDialog) {
        TomorrowPlanningDialog(vm, isEnglish) { showTomorrowDialog = false }
    }

    if (habitToDelete != null) {
        AlertDialog(
            onDismissRequest = { habitToDelete = null },
            title = { Text(st("Alışkanlığı Sil?", "Delete Habit?", "¿Eliminar hábito?")) },
            text = { Text(st("'${habitToDelete?.title}' alışkanlığını silmek istediğinize emin misiniz?", "Are you sure you want to delete '${habitToDelete?.title}'?", "¿Estás seguro de que deseas eliminar '${habitToDelete?.title}'?")) },
            confirmButton = {
                Button(
                    onClick = { 
                        habitToDelete?.let { vm.deleteHabit(it) }
                        habitToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentRed)
                ) { Text(st("Sil", "Delete", "Eliminar"), color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { habitToDelete = null }) { Text(st("İptal", "Cancel", "Cancelar")) }
            }
        )
    }
}

/**
 * Görev kartı: başlık ve notlara maksimum alan bırakır; ikincil aksiyonları ⋮ menüsünde toplar.
 */
@Composable
private fun TaskItemCard(
    task: TaskEntity,
    isPremium: Boolean,
    itemModifier: Modifier,
    st: (String, String, String) -> String,
    onToggle: () -> Unit,
    onFocus: () -> Unit,
    onSliceWithAi: () -> Unit,
    onReminder: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onLongPress: () -> Unit
) {
    var menuExpanded by remember(task.id) { mutableStateOf(false) }

    val (priorityLabel, priorityColor) = when (task.priority) {
        0 -> st("KOLAY", "EASY", "FÁCIL") to Color.Gray
        2 -> st("ZOR", "HARD", "DIFÍCIL") to AccentRed
        else -> st("ORTA", "MEDIUM", "MEDIO") to MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = itemModifier.pointerInput(task.id) {
            detectTapGestures(onLongPress = { onLongPress() })
        },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            when {
                task.isCompleted -> Color.Gray.copy(alpha = 0.2f)
                task.priority == 2 -> AccentRed.copy(alpha = 0.5f)
                else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onToggle() },
                enabled = !task.isCompleted
            )
            Spacer(Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = if (task.isCompleted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    )
                )
                if (task.notes.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = task.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TaskMetaChip(
                        text = task.category,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    TaskMetaChip(
                        text = priorityLabel,
                        tint = priorityColor
                    )
                    if (task.estimatedMinutes > 0) {
                        TaskMetaChip(
                            text = "${task.estimatedMinutes} ${st("dk", "m", "m")}",
                            tint = AccentYellow
                        )
                    }
                }
            }
            Spacer(Modifier.width(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onFocus,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Default.FilterCenterFocus,
                        contentDescription = st("Odaklan", "Focus", "Enfocar"),
                        tint = AccentYellow,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = st("İşlemler", "Actions", "Acciones"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(st("AI ile Parçala", "AI Breakdown", "Desglose IA")) },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    null,
                                    tint = if (isPremium) MaterialTheme.colorScheme.primary else Color.Gray
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onSliceWithAi()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(st("Hatırlatıcı Kur", "Set Reminder", "Recordatorio")) },
                            leadingIcon = { Icon(Icons.Default.Alarm, null, tint = AccentYellow) },
                            onClick = {
                                menuExpanded = false
                                onReminder()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(st("Düzenle", "Edit", "Editar")) },
                            leadingIcon = { Icon(Icons.Default.Edit, null, tint = MaterialTheme.colorScheme.primary) },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text(st("Sil", "Delete", "Eliminar"), color = AccentRed) },
                            leadingIcon = { Icon(Icons.Default.Delete, null, tint = AccentRed) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskMetaChip(
    text: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = tint.copy(alpha = 0.12f),
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun AiTabFull(vm: TaskViewModel, lang: Map<String, String>, isEnglish: Boolean, context: Context, chatHistory: List<String>, isBotTyping: Boolean, chatListState: LazyListState, taskList: List<TaskEntity>, onNavigateToTasks: () -> Unit) {
    var aiInput by rememberSaveable { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }

    val speechRecognizer = remember { SpeechRecognizer.createSpeechRecognizer(context) }

    DisposableEffect(Unit) {
        onDispose {
            speechRecognizer.destroy()
        }
    }

    val recognizerIntent = remember {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, when (vm.languageCode.value) { "tr" -> "tr-TR"; "es" -> "es-ES"; "de" -> "de-DE"; "fr" -> "fr-FR"; "it" -> "it-IT"; "pt" -> "pt-BR"; "ru" -> "ru-RU"; "ar" -> "ar-SA"; "zh" -> "zh-CN"; "ja" -> "ja-JP"; "ko" -> "ko-KR"; "hi" -> "hi-IN"; "nl" -> "nl-NL"; "pl" -> "pl-PL"; else -> "en-US" })
        intent
    }

    val startListening = {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            isListening = true
            speechRecognizer.setRecognitionListener(object : RecognitionListener {
                override fun onResults(results: Bundle?) {
                    isListening = false
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    if (!matches.isNullOrEmpty()) vm.sendAiCommand(matches[0], isEnglish)
                }
                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { isListening = false }
                override fun onError(error: Int) { isListening = false }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            speechRecognizer.startListening(recognizerIntent)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startListening()
        } else {
            Toast.makeText(context, com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Sesli girdi için mikrofon izni gereklidir.", "Microphone permission required for voice input."), Toast.LENGTH_SHORT).show()
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        // CHAT BOT HEADER (Profil ve Durum)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        modifier = Modifier.size(42.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            Icons.Default.SmartToy,
                            null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    // Yeşil Durum Simgesi
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .align(Alignment.BottomEnd)
                            .background(Color(0xFF4CAF50), CircleShape)
                            .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "YimeBot",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Yapay Zeka Asistanı", "AI Productivity Assistant"),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                }
            }
            IconButton(onClick = { vm.resetChat() }) {
                Icon(Icons.Default.DeleteSweep, contentDescription = "Clear Chat", tint = AccentRed)
            }
        }

        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { vm.planDayWithAi(isEnglish) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text(lang["quick1"] ?: "", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) };
            OutlinedButton(onClick = { vm.sendAiCommand(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Kod önerisi ver.", "Code refactor advice?"), isEnglish) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text(lang["quick2"] ?: "", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }

        Card(modifier = Modifier.weight(1f).fillMaxWidth(), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))) {
            Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                if (chatHistory.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.SmartToy,
                            null,
                            modifier = Modifier.size(64.dp),
                            tint = Color.Gray.copy(alpha = 0.3f)
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Merhaba, Ben YimeBot", "Hi, I'm YimeBot"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = lang["emptyChat"] ?: "",
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp, vertical = 8.dp)
                        )
                    }
                } else {
                    LazyColumn(state = chatListState, modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(chatHistory) { message ->
                            val isUser = message.startsWith("Siz: ") || message.startsWith("You: ");
                            val isNoTasksAction = !isUser && message.contains("NO_TASKS_ACTION|");
                            
                            val text = if (isNoTasksAction) {
                                message.replace("NO_TASKS_ACTION|", "")
                            } else {
                                message
                            }
                            
                            val copyText = text.substringAfter(": ");
                            
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if(!isUser) IconButton(onClick = { (context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager).setPrimaryClip(android.content.ClipData.newPlainText("YimeBot", copyText)) ; Toast.makeText(context, "Kopyalandı", Toast.LENGTH_SHORT).show() }) { Icon(Icons.Default.ContentCopy, null, modifier = Modifier.size(14.dp), tint = Color.Gray) };
                                    Surface(color = if (isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, if (isUser) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.3f))) {
                                        if (isNoTasksAction) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                                                Text(text = text, fontSize = 13.sp, modifier = Modifier.weight(1f, fill = false))
                                                Spacer(Modifier.width(8.dp))
                                                Button(
                                                    onClick = {
                                                        vm.addTask(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Yeni Odak Görevi", "New Focus Task"), "", "Genel", 1)
                                                        onNavigateToTasks()
                                                    },
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                                    modifier = Modifier.height(30.dp),
                                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                                ) {
                                                    Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp), tint = Color.Black)
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Oluştur", "Create"), fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        } else {
                                            Text(text = text, modifier = Modifier.padding(8.dp), fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (isBotTyping) { Spacer(Modifier.height(4.dp)); Text(lang["typing"] ?: "", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, modifier = Modifier.padding(start = 4.dp)) }; Spacer(Modifier.height(8.dp)); Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                startListening()
            } else {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "Voice Input",
                tint = if (isListening) AccentRed else MaterialTheme.colorScheme.primary
            )
        }
        OutlinedTextField(
            value = aiInput,
            onValueChange = { aiInput = it },
            placeholder = { Text(lang["bot"] ?: "", color = Color.Gray) },
            modifier = Modifier.weight(1f),
            singleLine = false,
            maxLines = 3,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { if (aiInput.isNotBlank() && !isBotTyping) { vm.sendAiCommand(aiInput, isEnglish); aiInput = "" } })
        );
        Button(onClick = { if (aiInput.isNotBlank() && !isBotTyping) { vm.sendAiCommand(aiInput, isEnglish); aiInput = "" } }, modifier = Modifier.padding(start = 8.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) { Icon(Icons.Default.Send, null, tint = Color.Black) } }
    }
}



@Composable
private fun CalendarTabFull(
    vm: TaskViewModel,
    lang: Map<String, String>,
    currentMonthName: String,
    selectedDay: Int,
    onDaySelect: (Int) -> Unit,
    isEnglish: Boolean,
    context: Context,
    timerRunning: Boolean,
    isPomodoroMode: Boolean,
    selectedFocusSound: String,
    completedPomodorosToday: Int,
    onTimerToggle: (Boolean) -> Unit,
    onModeToggle: (Boolean) -> Unit,
    onTimerSet: (Long) -> Unit,
    onSoundSelect: (String) -> Unit,
    onZenShow: () -> Unit,
    isPageActive: Boolean = true
) {
    val timeLeft = vm.timeLeft.longValue
    val timeElapsed = vm.timeElapsed.longValue
    val pomodoroTotalMillis = vm.pomodoroTotalMillis.longValue
    val reduceMotion = LocalReduceMotion.current
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    var showBrainDump by remember { mutableStateOf(false) }
    var brainDumpText by remember { mutableStateOf("") }
    var showTomorrowDialog by remember { mutableStateOf(false) }
    var habitToDelete by remember { mutableStateOf<HabitEntity?>(null) }

    val lbUsers by vm.leaderboard.collectAsState()
    LaunchedEffect(isPageActive) {
        if (isPageActive && lbUsers.isEmpty()) {
            vm.fetchLeaderboard()
        }
    }
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = currentMonthName.uppercase(), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    for (i in -3..3) {
                        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, i) }
                        val dayNum = cal.get(Calendar.DAY_OF_MONTH)
                        val dateMillis = cal.timeInMillis
                        val isSelected = dayNum == selectedDay

                        Surface(
                            onClick = {
                                onDaySelect(dayNum)
                                vm.setSelectedDate(dateMillis)
                                showTomorrowDialog = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.3f)),
                            modifier = Modifier.weight(1f).height(56.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Text(text = SimpleDateFormat("E", Locale.getDefault()).format(cal.time).uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray)
                                Text(text = "$dayNum", color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            }
                        }
                    }
                }
            }
        };
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))) { Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            // ADHD FEATURE: Brain Dump Button
            if (timerRunning) {
                Button(
                    onClick = { showBrainDump = true },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentYellow),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Icon(Icons.Default.Psychology, null, tint = Color.Black)
                    Spacer(Modifier.width(8.dp))
                    Text("ZİHNİNİ BOŞALT (BRAIN DUMP)", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("FOCUS TIMER", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    if (completedPomodorosToday > 0) Text("${com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Bugün:", "Today:")} $completedPomodorosToday", fontSize = 10.sp, color = AccentYellow)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("rain" to "🌧️", "fireplace" to "🔥").forEach { (snd, ico) ->
                        val sel = selectedFocusSound == snd
                        Surface(
                            onClick = { onSoundSelect(snd) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (sel) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = if (sel) 0.8f else 0.25f)),
                            modifier = Modifier.size(36.dp)
                        ) { Box(contentAlignment = Alignment.Center) { Text(ico, fontSize = 16.sp, modifier = Modifier.alpha(if (sel) 1f else 0.7f)) } }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(25, 45, 60, 90, 120).forEach { m ->
                    val sel = pomodoroTotalMillis == m * 60000L
                    Surface(
                        onClick = { onTimerSet(m * 60000L) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (sel) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = if (sel) 0.8f else 0.25f)),
                        modifier = Modifier.weight(1f)
                    ) { Text("${m}m", fontSize = 12.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center, maxLines = 1, modifier = Modifier.padding(vertical = 8.dp)) }
                }
            }
            Spacer(Modifier.height(10.dp))
            var customMinutes by remember(pomodoroTotalMillis) { mutableFloatStateOf((pomodoroTotalMillis / 60000).toFloat()) }
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(text = com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Özel Süre:", "Custom Duration:"), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text(text = "${customMinutes.toInt()} ${com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "dk", "min")}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = customMinutes,
                    onValueChange = { customMinutes = it.toInt().toFloat() ; onTimerSet(it.toInt() * 60000L) },
                    valueRange = 1f..180f,
                    colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary, inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), activeTickColor = Color.Transparent, inactiveTickColor = Color.Transparent)
                )
            }
            Spacer(Modifier.height(10.dp)); val displayTime = if (isPomodoroMode) { val mins = (timeLeft / 1000) / 60; val secs = (timeLeft / 1000) % 60; String.format(Locale.getDefault(), "%02d:%02d", mins, secs) } else { val h = (timeElapsed / 3600000); val m = (timeElapsed % 3600000) / 60000; val s = (timeElapsed % 60000) / 1000; String.format(Locale.getDefault(), "%02d:%02d:%02d", h, m, s) };

            Box(contentAlignment = Alignment.Center) {
                // ADHD FEATURE: Visual Time Timer (Eksilen Kırmızı Halkalı)
                val progress = if (isPomodoroMode) (timeLeft.toFloat() / pomodoroTotalMillis.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f) else 1f

                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.size(180.dp),
                    strokeWidth = 8.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                )

                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.size(180.dp),
                    strokeWidth = 8.dp,
                    color = if (progress < 0.2f) AccentRed.copy(alpha = 0.7f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                )

                // Dopamine Multiplier Ring
                val dMulti = vm.dopamineMultiplier.floatValue
                val multiplierProgress by animateFloatAsState(
                    targetValue = (dMulti - 0.5f) / 2.5f,
                    animationSpec = spring(stiffness = Spring.StiffnessLow),
                    label = "DopamineMultiplier"
                )
                CircularProgressIndicator(
                    progress = { multiplierProgress },
                    modifier = Modifier.size(210.dp),
                    strokeWidth = 6.dp, // Biraz daha kalın
                    color = AccentYellow.copy(alpha = 0.9f) // Daha parlak
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(displayTime, style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    if (dMulti > 1.0f) {
                        val scale: Float = if (isPageActive && !reduceMotion) {
                            val infiniteTransition = rememberInfiniteTransition(label = "boostPulse")
                            val s by infiniteTransition.animateFloat(
                                initialValue = 1f,
                                targetValue = 1.1f,
                                animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
                                label = "boostScale"
                            )
                            s
                        } else 1f
                        Text(
                            text = "x${String.format(Locale.getDefault(), "%.1f", dMulti)} BOOST ⚡",
                            color = AccentYellow,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.graphicsLayer(scaleX = scale, scaleY = scale)
                        )
                    }

                    // ADHD FOCUS FLAME
                    if (timerRunning) {
                        val flameScale: Float = if (isPageActive && !reduceMotion) {
                            val flameTransition = rememberInfiniteTransition(label = "flamePulse")
                            val s by flameTransition.animateFloat(
                                initialValue = 0.9f,
                                targetValue = 1.2f,
                                animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
                                label = "flameScale"
                            )
                            s
                        } else 1f
                        Icon(
                            Icons.Default.LocalFireDepartment,
                            null,
                            tint = if (dMulti > 1.5f) Color.Cyan else AccentYellow,
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(30.dp)
                                .graphicsLayer(scaleX = flameScale, scaleY = flameScale)
                        )
                    }
                }
            };

            val growthProgress = if (isPomodoroMode) {
                if (pomodoroTotalMillis > 0L) (1f - timeLeft.toFloat() / pomodoroTotalMillis.toFloat()).coerceIn(0f, 1f) else 0f
            } else {
                ((timeElapsed % 3600000L).toFloat() / 3600000f).coerceIn(0f, 1f)
            }
            var prevRunning by remember { mutableStateOf(timerRunning) }
            var celebrating by remember { mutableStateOf(false) }
            var lastProgress by remember { mutableStateOf(0f) }
            val wiltAnim = remember { Animatable(0f) }
            var completedTree by remember { mutableStateOf(false) }
            var completedSpecies by remember { mutableStateOf(0) }

            LaunchedEffect(growthProgress) { lastProgress = growthProgress }
            LaunchedEffect(timerRunning) {
                if (timerRunning) completedTree = false
                if (prevRunning && !timerRunning) {
                    if (lastProgress > 0.98f) {
                        completedSpecies = vm.treesGrown.intValue
                        completedTree = true
                        vm.addGrownTree()
                        celebrating = true
                        wiltAnim.snapTo(0f)
                        delay(2600)
                        celebrating = false
                    } else {
                        wiltAnim.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
                        delay(450)
                        wiltAnim.animateTo(0f, tween(500, easing = FastOutSlowInEasing))
                    }
                }
                prevRunning = timerRunning
            }

            val sessionMins = (pomodoroTotalMillis / 60000L).toInt()
            val rewardUnits = (sessionMins / 5).coerceAtLeast(2)
            val rewardXp = rewardUnits * 2

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    SessionSprout(
                        progress = if (completedTree) 1f else growthProgress,
                        running = timerRunning,
                        accent = MaterialTheme.colorScheme.primary,
                        size = 112.dp,
                        wilt = wiltAnim.value,
                        species = if (completedTree) completedSpecies else vm.treesGrown.intValue
                    )
                    Text(
                        text = if (completedTree) com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Odak Ağacı • 🌳 ${vm.treesGrown.intValue}", "Focus Tree • 🌳 ${vm.treesGrown.intValue}") else com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Odak Filizi", "Focus Sprout"),
                        fontSize = 9.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    FocusRobot(
                        running = timerRunning,
                        progress = growthProgress,
                        accent = MaterialTheme.colorScheme.primary,
                        size = 76.dp,
                        celebrating = celebrating
                    )
                    Text(
                        text = "Path Bot",
                        fontSize = 9.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (isPomodoroMode && sessionMins > 0) {
                Text(
                    text = com.focuspath.app.util.AppLanguage.tt(
                        vm.languageCode.value,
                        "$sessionMins dk → +$rewardXp XP • +$rewardXp 🪙",
                        "$sessionMins min → +$rewardXp XP • +$rewardXp 🪙"
                    ),
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            // ADHD FEATURES: "Distraction Logger"
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (timerRunning) {
                    Button(
                        onClick = {
                            vm.logDistraction("DİKKAT DAĞILDI")
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentRed.copy(0.1f)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, AccentRed.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Default.Warning, null, tint = AccentRed, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("⚠️ DİKKATİM DAĞILDI (ODAK BOZULDU)", fontSize = 10.sp, color = AccentRed, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) { 
                Button(
                    onClick = { onTimerToggle(!timerRunning) }, 
                    shape = RoundedCornerShape(12.dp), 
                    colors = ButtonDefaults.buttonColors(containerColor = if(timerRunning) AccentRed else MaterialTheme.colorScheme.primary)
                ) { 
                    Text(if(timerRunning) (lang["stop"] ?: "DURAKLAT") else (lang["start"] ?: "BAŞLAT"), color = Color.Black) 
                }

                // TEST İÇİN: SEANSI YARIM BIRAKMA BUTONU
                if (timerRunning || (isPomodoroMode && timeLeft < pomodoroTotalMillis)) {
                    IconButton(
                        onClick = { vm.abandonSession(context) },
                        modifier = Modifier
                            .background(Color.Red.copy(alpha = 0.1f), CircleShape)
                            .border(1.dp, Color.Red.copy(alpha = 0.3f), CircleShape)
                    ) { 
                        Icon(Icons.Default.Close, null, tint = Color.Red, modifier = Modifier.size(20.dp)) 
                    }
                }

                val modeToggleEnabled = !timerRunning && !vm.isTimerPaused.value
                IconButton(onClick = { onModeToggle(!isPomodoroMode) }, enabled = modeToggleEnabled) { 
                    Icon(if(isPomodoroMode) Icons.Default.Timer else Icons.Default.HourglassEmpty, null, tint = MaterialTheme.colorScheme.primary.copy(alpha = if (modeToggleEnabled) 1f else 0.3f)) 
                }
                
                if(vm.isPremium.value) {
                    IconButton(onZenShow) { 
                        Icon(Icons.Default.FilterCenterFocus, null, tint = AccentYellow) 
                    }
                }
            } 
        } 
    };
 Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))) { Column(modifier = Modifier.padding(16.dp)) { Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(text = lang["leaderboard"] ?: "LEADERBOARD", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f), fontWeight = FontWeight.Bold); IconButton(onClick = { vm.fetchLeaderboard() }) { Icon(Icons.Default.Refresh, null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), modifier = Modifier.size(20.dp)) } }; Spacer(Modifier.height(12.dp)); Row(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) { Text("#", modifier = Modifier.width(28.dp), color = Color.Gray, fontSize = 10.sp, textAlign = TextAlign.Center); Text("USER", modifier = Modifier.weight(1f), color = Color.Gray, fontSize = 10.sp); Text("RANK", modifier = Modifier.width(70.dp), color = Color.Gray, fontSize = 10.sp, textAlign = TextAlign.Center); Text("XP", modifier = Modifier.width(45.dp), color = Color.Gray, fontSize = 10.sp, textAlign = TextAlign.End) }; HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)); if (lbUsers.isEmpty()) { Text("FETCHING DATA...", modifier = Modifier.padding(16.dp).fillMaxWidth(), textAlign = TextAlign.Center, color = Color.Gray, fontSize = 11.sp) } else { lbUsers.forEachIndexed { index, user -> val isMe = vm.userEmail.value.isNotBlank() && user.email.equals(vm.userEmail.value, ignoreCase = true) ; Row(modifier = Modifier.fillMaxWidth().background(if (isMe) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f) else Color.Transparent).padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) { Text("${index + 1}", modifier = Modifier.width(28.dp), color = if (index < 3) AccentYellow.copy(alpha = 0.9f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), fontWeight = FontWeight.Black, fontSize = 12.sp, textAlign = TextAlign.Center);                                 Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                    com.focuspath.app.ui.components.ProfileImage(
                                        photoUrl = if (isMe) vm.userPhotoUrl.value else user.photoUrl,
                                        name = user.name,
                                        email = user.email,
                                        size = 24.dp
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    val displayName = if (user.name.isNullOrBlank()) "ANONYMOUS" else user.name.uppercase()
                                    Text(text = displayName, color = if (isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = if(isMe) FontWeight.Bold else FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }; val rank = com.focuspath.app.util.FocusRank.getTitle(user.score, isEnglish); Text(rank, modifier = Modifier.width(70.dp), color = Color.Gray.copy(alpha = 0.7f), fontSize = 9.sp, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Clip); Text("${user.score}", modifier = Modifier.width(45.dp), color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End) } } } } }
    }

    if (showBrainDump) {
        AlertDialog(
            onDismissRequest = { showBrainDump = false },
            title = { Text("Zihni Temizle", color = AccentYellow) },
            shape = RoundedCornerShape(12.dp),
            text = {
                Column {
                    Text("Aklına takılan alakasız düşünceyi buraya yaz ve odaklanmaya geri dön. Biz onu senin için saklayacağız.", fontSize = 12.sp, color = Color.Gray)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = brainDumpText,
                        onValueChange = { brainDumpText = it },
                        placeholder = { Text("Örn: Sütü almayı unutma...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.addBrainDumpNote(brainDumpText)
                    brainDumpText = ""
                    showBrainDump = false
                }) { Text("KAYDET VE UNUT") }
            },
            dismissButton = { TextButton(onClick = { showBrainDump = false }) { Text("İPTAL") } }
        )
    }

    if (showTomorrowDialog) {
        TomorrowPlanningDialog(vm, isEnglish) { showTomorrowDialog = false }
    }

    if (habitToDelete != null) {
        AlertDialog(
            onDismissRequest = { habitToDelete = null },
            title = { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Alışkanlığı Sil?", "Delete Habit?")) },
            text = { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "'${habitToDelete?.title}' alışkanlığını silmek istediğinize emin misiniz?", "Are you sure you want to delete '${habitToDelete?.title}'?")) },
            confirmButton = {
                Button(
                    onClick = { 
                        habitToDelete?.let { vm.deleteHabit(it) }
                        habitToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentRed)
                ) { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Sil", "Delete"), color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { habitToDelete = null }) { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "İptal", "Cancel")) }
            }
        )
    }
}

@Composable
private fun LanguagePickerMenu(currentCode: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val accent = MaterialTheme.colorScheme.primary
    Box {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(accent.copy(alpha = 0.12f))
                .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(50))
                .clickable { expanded = true }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(com.focuspath.app.util.AppLanguage.LANGUAGE_FLAGS[currentCode] ?: "")
            Text(com.focuspath.app.util.AppLanguage.LANGUAGE_NAMES[currentCode] ?: currentCode, color = accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Icon(Icons.Default.KeyboardArrowDown, null, tint = accent, modifier = Modifier.size(16.dp))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            com.focuspath.app.util.AppLanguage.SUPPORTED.forEach { code ->
                DropdownMenuItem(
                    text = { Text("${com.focuspath.app.util.AppLanguage.LANGUAGE_FLAGS[code]} ${com.focuspath.app.util.AppLanguage.LANGUAGE_NAMES[code]}") },
                    trailingIcon = { if (code == currentCode) Icon(Icons.Default.Check, null, tint = accent) },
                    onClick = { expanded = false; onSelect(code) }
                )
            }
        }
    }
}

@Composable
private fun SettingsTabFull(vm: TaskViewModel, lang: Map<String, String>, isEnglish: Boolean, onLoginClick: () -> Unit, onToggleLanguage: () -> Unit) {
    val context = LocalContext.current
    fun st(tr: String, en: String, es: String = en): String {
        return when (vm.languageCode.value) {
            "en" -> en
            "es" -> es
            else -> tr
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        uri?.let { vm.updateProfilePicture(it) }
    }

    var showNameEditDialog by remember { mutableStateOf(false) }
    var newNameInput by remember { mutableStateOf(vm.userName.value) }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.5.dp, if (vm.isPremium.value) TerminalGreen.copy(alpha = 0.5f) else AccentYellow.copy(alpha = 0.3f))) { Column(modifier = Modifier.padding(16.dp)) { Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Column(modifier = Modifier.weight(1f)) { Text(text = lang["premiumTitle"] ?: "", style = MaterialTheme.typography.titleMedium, color = if (vm.isPremium.value) TerminalGreen.copy(alpha = 0.8f) else AccentYellow.copy(alpha = 0.8f), fontWeight = FontWeight.Bold); Text(text = if (vm.isPremium.value) (lang["premiumActive"] ?: "") else (lang["premiumDesc"] ?: ""), style = MaterialTheme.typography.bodySmall, color = Color.Gray) }; if (!vm.isPremium.value) { Button(onClick = { vm.buyPremium() }, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentYellow.copy(alpha = 0.8f))) { Text(lang["upgrade"] ?: "", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) } } else { Icon(Icons.Default.Verified, null, tint = TerminalGreen.copy(alpha = 0.8f)) } } } };
        
        // Ödüllü Reklam Kartı
        if (!vm.isPremium.value) {
            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val prefsAd = context.getSharedPreferences("focuspath_prefs", Context.MODE_PRIVATE)
            var hasWatchedToday by remember { mutableStateOf(prefsAd.getString("LAST_REWARDED_WATCH_DATE", "") == todayStr) }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, if (hasWatchedToday) Color.Gray.copy(alpha = 0.2f) else AccentYellow.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = st("🔥 BEDAVA ÖDÜL KAZAN", "🔥 FREE REWARDS", "🔥 RECOMPENSAS GRATIS"),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (hasWatchedToday) Color.Gray else AccentYellow,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (hasWatchedToday) {
                                    st("Bugünün ödülünü aldın! Yarın tekrar gel.", "You have claimed today's reward! Come back tomorrow.", "¡Has reclamado la recompensa de hoy! Vuelve mañana.")
                                } else {
                                    st("Kısa bir video izleyerek anında +50 Jetton ve +20 XP kazan!", "Watch a short video to earn +50 Coins & +20 XP instantly!", "¡Mira un video corto para ganar +50 monedas y +20 XP al instante!")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (hasWatchedToday) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Button(
                            onClick = {
                                if (hasWatchedToday) {
                                    Toast.makeText(context, st("Bugünlük sınır doldu! Yarın tekrar bekleriz.", "Today's limit reached! Come back tomorrow.", "¡Límite alcanzado por hoy! Vuelve mañana."), Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                (context as? android.app.Activity)?.let { act ->
                                    com.focuspath.app.ui.components.AdMobRewardedManager.showAd(act) {
                                        vm.addXp(20)
                                        vm.addCoins(50)
                                        prefsAd.edit().putString("LAST_REWARDED_WATCH_DATE", todayStr).apply()
                                        hasWatchedToday = true
                                        Toast.makeText(context, st("Başarılı! Ödüller hesabınıza eklendi.", "Success! Rewards added.", "¡Éxito! Recompensas añadidas."), Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            enabled = !hasWatchedToday,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (hasWatchedToday) Color.Gray.copy(alpha = 0.3f) else MaterialTheme.colorScheme.primary,
                                disabledContainerColor = Color.Gray.copy(alpha = 0.2f)
                            )
                        ) {
                            Text(
                                text = if (hasWatchedToday) st("Alındı", "Done", "Hecho") else st("İzle & Kazan", "Watch & Earn", "Ver y Ganar"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (hasWatchedToday) Color.Gray else Color.White
                            )
                        }
                    }
                }
            }
        }
        
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))) { Column(modifier = Modifier.padding(16.dp)) { Text(lang["appearance"] ?: "", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)); Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(lang["themeLabel"] ?: ""); Switch(checked = vm.isDarkMode.value, onCheckedChange = { vm.toggleTheme() }) }; if (vm.isPremium.value) { Spacer(Modifier.height(8.dp));                         Text(st("Terminal Renk Şeması (Premium)", "Terminal Color Scheme (Premium)", "Esquema de color de terminal (Premium)"), style = MaterialTheme.typography.labelSmall, color = Color.Gray); Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) { listOf(0 to TerminalGreen, 1 to Color(0xFFFFB000), 2 to Color(0xFF00E5FF), 3 to Color(0xFFFF5252)).forEach { (idx, color) -> Box(modifier = Modifier.size(32.dp).background(color.copy(alpha = 0.8f), RoundedCornerShape(4.dp)).border(width = if (vm.themeColorIndex.value == idx) 2.dp else 0.dp, color = Color.White.copy(alpha = 0.5f), shape = RoundedCornerShape(4.dp)).clickable { vm.setThemeColor(idx) }) } } }; Spacer(Modifier.height(8.dp)); Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(lang["langLabel"] ?: "Language"); LanguagePickerMenu(vm.languageCode.value) { code -> if (vm.languageCode.value != code) { vm.setLanguage(code); onToggleLanguage() } } }; Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(lang["vibe"] ?: "Haptic Feedback"); Switch(checked = vm.isHapticEnabled.value, onCheckedChange = { vm.setHapticEnabled(it) }) }; Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Column(modifier = Modifier.weight(1f)) { Text(st("Animasyonları Azalt", "Reduce Motion", "Reducir movimiento")); Text(st("Geçişleri ve kutlamaları sadeleştirir", "Simplifies transitions and celebrations", "Simplifica transiciones y celebraciones"), style = MaterialTheme.typography.labelSmall, color = Color.Gray) }; Switch(checked = vm.reduceMotion.value, onCheckedChange = { vm.setReduceMotion(it) }) } } }
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(st("DEHB ARAÇLARI", "ADHD TOOLS", "HERRAMIENTAS TDAH"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(st("Zaman Farkındalığı Sinyalleri", "Interval Chimes", "Campanas de intervalo"))
                        Text(st("Her ${vm.intervalMinutes.intValue} dakikada bir hafif uyarı", "Subtle alert every ${vm.intervalMinutes.intValue} mins", "Alerta sutil cada ${vm.intervalMinutes.intValue} min"), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    }
                    Switch(checked = vm.isIntervalChimeEnabled.value, onCheckedChange = { vm.setIntervalChime(it, vm.intervalMinutes.intValue) })
                }

                if (vm.isIntervalChimeEnabled.value) {
                    Spacer(Modifier.height(8.dp))
                    Text(text = st("Sinyal Aralığı: ", "Chime Interval: ", "Intervalo de campana: ") + "${vm.intervalMinutes.intValue} " + st("dk", "min", "min"), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Slider(
                        value = vm.intervalMinutes.intValue.toFloat(),
                        onValueChange = { vm.setIntervalChime(true, it.toInt()) },
                        valueRange = 5f..60f,
                        steps = 10,
                        colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))) { Column(modifier = Modifier.padding(16.dp)) { Text(st("BİLDİRİM VE SES", "NOTIFICATIONS & SOUND", "NOTIFICACIONES Y SONIDO"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)); Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(st("Seans Bitiş Bildirimi", "End Session Notification", "Notificación de fin de sesión")); Switch(checked = vm.isNotificationEnabled.value, onCheckedChange = { vm.setNotificationEnabled(it) }) }; Spacer(Modifier.height(8.dp)); Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Column(modifier = Modifier.weight(1f)) { Text(st("Otomatik Rahatsız Etmeyin", "Auto Do Not Disturb", "No molestar automático")); Text(st("Odaklanınca modu otomatik aç", "Enable DND when focus starts", "Activar MN al comenzar la concentración"), style = MaterialTheme.typography.labelSmall, color = Color.Gray) }; val contextInner = LocalContext.current ; Switch(checked = vm.isAutoDndEnabled.value, onCheckedChange = { vm.setAutoDndEnabled(contextInner, it) }) }; 
            
            Spacer(Modifier.height(12.dp))
            Text(st("AMBİYANS SESLERİ (DÖNGÜ)", "AMBIENT SOUNDS (LOOP)", "SONIDOS AMBIENTALES (BUCLE)"), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(st("Ambiyans Yağmuru", "Ambient Rain", "Lluvia ambiental"))
                    Text(st("Odaklanırken yağmur sesi çalar", "Plays rain sound during focus", "Reproduce sonido de lluvia durante la concentración"), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
                Switch(checked = vm.isRainEnabled.value, onCheckedChange = { vm.toggleRain() })
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(st("Ambiyans Şöminesi", "Ambient Fireplace", "Chimenea ambiental"))
                    Text(st("Odaklanırken çıtırtı sesi çalar", "Plays crackling sound during focus", "Reproduce sonido de crujido durante la concentración"), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
                Switch(checked = vm.isFireplaceEnabled.value, onCheckedChange = { vm.toggleFireplace() })
            }

            Spacer(Modifier.height(16.dp))
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (vm.alarmVolume.floatValue <= 0.01f) "🔇" else if (vm.alarmVolume.floatValue < 0.5f) "🔉" else "🔊", fontSize = 20.sp)
                        Spacer(Modifier.width(10.dp))
                        Text(st("Alarm Ses Seviyesi", "Alarm Volume", "Volumen de alarma"), fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)) {
                            Text("${(vm.alarmVolume.floatValue * 100).toInt()}%", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                        }
                    }
                    Slider(value = vm.alarmVolume.floatValue, onValueChange = { vm.setAlarmVolume(it) }, valueRange = 0f..1f, colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary, inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)))
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(st("Alarm Sesi", "Alarm Sound", "Sonido de alarma"), fontWeight = FontWeight.SemiBold)
            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(Triple("default", "🎶", st("Melodi", "Melody", "Melodía")), Triple("beep", "🔔", st("Zil", "Bell", "Campana")), Triple("alarm", "🚨", st("Alarm", "Alarm", "Alarma"))).forEach { (id, icon, label) ->
                    val selected = vm.alarmSound.value == id
                    Surface(onClick = { vm.setAlarmSound(id) }, shape = RoundedCornerShape(14.dp), color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(0.3f), border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Gray.copy(0.2f)), modifier = Modifier.weight(1f)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 10.dp)) {
                            Text(icon, fontSize = 24.sp, modifier = Modifier.alpha(if (selected) 1f else 0.55f))
                            Spacer(Modifier.height(4.dp))
                            Text(label, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, color = if (selected) MaterialTheme.colorScheme.primary else Color.Gray)
                        }
                    }
                }
            } } };         Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(lang["account"] ?: "", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f))
                
                val showProfile = vm.isLoggedIn.value || vm.userPhotoUrl.value != null
                
                if (showProfile) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ProfileImage(
                                photoUrl = vm.userPhotoUrl.value,
                                name = vm.userName.value,
                                email = vm.userEmail.value,
                                size = 48.dp,
                                border = if (!vm.isLoggedIn.value) BorderStroke(1.dp, Color.Gray) else null
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(vm.userName.value, fontWeight = FontWeight.Bold, color = if (vm.isLoggedIn.value) MaterialTheme.colorScheme.onSurface else Color.Gray, fontSize = 14.sp)
                                    if (vm.isLoggedIn.value) {
                                        IconButton(onClick = { 
                                            newNameInput = vm.userName.value
                                            showNameEditDialog = true 
                                        }, modifier = Modifier.size(24.dp)) {
                                            Icon(Icons.Default.Edit, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                                Text(if (vm.isLoggedIn.value) vm.userEmail.value else st("ÇEVRİMDIŞI OTURUM", "OFFLINE SESSION", "SESIÓN SIN CONEXIÓN"), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), fontSize = 11.sp)
                            }
                        }
                        
                        if (vm.isLoggedIn.value) {
                            if (vm.isUploadingProfile.value) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                            } else {
                                TextButton(onClick = { galleryLauncher.launch("image/*") }) {
                                    Text(st("Değiştir", "Change", "Cambiar"), fontSize = 12.sp)
                                }
                            }
                        } else {
                            Button(onClick = onLoginClick, shape = RoundedCornerShape(8.dp)) {
                                Text(lang["login"] ?: "Login", fontSize = 11.sp)
                            }
                        }
                    }
                    if (vm.isLoggedIn.value) {
                        Button(onClick = { vm.logoutGoogle(context) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(top = 12.dp), colors = ButtonDefaults.buttonColors(containerColor = AccentRed.copy(alpha = 0.8f))) { Text(lang["logout"] ?: "", color = Color.White) }
                        com.focuspath.app.ui.screens.task.DeleteAccountSection(vm)
                    }
                } else {
                    Button(onClick = onLoginClick, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(top = 8.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f))) { Text(lang["login"] ?: "Giriş Yap / Kayıt Ol", color = Color.Black) }
                }
            }
        }
    }

    if (showNameEditDialog) {
        AlertDialog(
            onDismissRequest = { showNameEditDialog = false },
            title = { Text(st("Adı Düzenle", "Edit Name", "Editar nombre")) },
            text = {
                OutlinedTextField(
                    value = newNameInput,
                    onValueChange = { newNameInput = it },
                    label = { Text(st("Ad Soyad", "Full Name", "Nombre completo")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.updateUserName(newNameInput)
                    showNameEditDialog = false
                }) {
                    Text(st("Kaydet", "Save", "Guardar"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameEditDialog = false }) {
                    Text(st("İptal", "Cancel", "Cancelar"))
                }
            }
        )
    }
}

@Composable
fun WorkerDetailDialog(vm: TaskViewModel, worker: WorkerInfo, currentLangCode: String, onPeerClick: (String) -> Unit, onDismiss: () -> Unit) {
    fun st(tr: String, en: String, es: String = en): String {
        com.focuspath.app.util.AppStrings.tByEn(currentLangCode, en)?.let { return it }
        return when (currentLangCode) {
            "en" -> en
            "es" -> es
            "tr" -> tr
            else -> en
        }
    }
    val isEnglish = currentLangCode != "tr"

    val onSendReaction: (String) -> Unit = { emoji ->
        worker.email?.let { vm.sendEmojiReaction(it, emoji) }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Badge, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(worker.name.uppercase(), fontWeight = FontWeight.ExtraBold)
                }
                if (worker.isFriend) {
                    Icon(Icons.Default.Star, null, tint = AccentYellow)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // FOCUS BUDDY STATUS (Eğer buddy ise)
                val isMyBuddy = vm.selectedFocusBuddy.value?.id == worker.id
                if (isMyBuddy && worker.interactionText != null) {
                    Surface(color = AccentYellow.copy(0.1f), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, AccentYellow)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Bolt, null, tint = AccentYellow, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(text = st("ODAKLANDIĞI KONU: ${worker.interactionText}", "FOCUSING ON: ${worker.interactionText}", "ENFOCADO EN: ${worker.interactionText}"), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AccentYellow)
                        }
                    }
                }

                // EMOJİ PANELİ (Dialog'un en başında, çok daha görünür)
                if (worker.email != null && !worker.isMe) {
                    Text(st("DEHB ARAÇLARI", "ADHD TOOLS", "HERRAMIENTAS TDAH"), style = MaterialTheme.typography.labelSmall, color = AccentYellow, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (isMyBuddy) vm.selectedFocusBuddy.value = null
                                else vm.selectedFocusBuddy.value = worker
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = if(isMyBuddy) AccentRed else Color.DarkGray),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(if(isMyBuddy) Icons.Default.LinkOff else Icons.Default.Groups, null, tint = if(isMyBuddy) Color.White else AccentYellow)
                            Spacer(Modifier.width(8.dp))
                            Text(if(isMyBuddy) st("BAĞI KOPAR", "DISCONNECT", "DESCONECTAR") else "BODY DOUBLING", fontSize = 8.sp, color = Color.White)
                        }

                        if (worker.isFriend) {
                            Button(
                                onClick = {
                                    vm.selectedChatUserEmail.value = worker.email
                                    onPeerClick(worker.name)
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Chat, null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(st("MESAJ", "MESSAGE", "MENSAJE"), fontSize = 9.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // EMOJİ REAKSİYONLARI (Gelen Kutusu İçin)
                    Text(st("HIZLI REAKSİYON", "QUICK REACTION", "REACCIÓN RÁPIDA"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        listOf("🔥", "👏", "☕", "🚀", "💡", "🎮").forEach { emoji ->
                            Surface(
                                onClick = { onSendReaction(emoji); onDismiss() },
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.1f),
                                modifier = Modifier.size(44.dp),
                                border = BorderStroke(1.dp, Color.Gray.copy(0.3f))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(emoji, fontSize = 24.sp)
                                }
                            }
                        }
                    }
                }

                Surface(color = MaterialTheme.colorScheme.primary.copy(0.1f), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(0.3f))) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Rol", "Role"), style = MaterialTheme.typography.labelSmall, color = Color.Gray); Text(worker.position, fontWeight = FontWeight.Bold) }
                        Column(horizontalAlignment = Alignment.End) {
                            Box(modifier = Modifier.background(TerminalGreen.copy(0.2f), RoundedCornerShape(8.dp)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                                Text(worker.currentAction.name, color = TerminalGreen, fontSize = 10.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Card(modifier = Modifier.weight(1f), border = BorderStroke(1.dp, Color.Gray.copy(0.2f))) {
                        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Çalışma", "Work Time"), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Text("${worker.totalWorkTime}m", fontWeight = FontWeight.Bold)
                        }
                    }
                    Card(modifier = Modifier.weight(1f), border = BorderStroke(1.dp, Color.Gray.copy(0.2f))) {
                        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Verim", "Productivity"), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Text("%${worker.productivity}", fontWeight = FontWeight.Bold, color = TerminalGreen)
                        }
                    }
                }
                LinearProgressIndicator(progress = { (worker.xpContribution / 100f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(8.dp), color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.primary.copy(0.1f))
                Text(text = "${com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "XP Katkısı:", "XP Contribution:")} ${worker.xpContribution}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
                Text("KAPAT", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun BoxScope.WorkerModel(worker: WorkerInfo, fixedRotationX: Float, mePhotoUrl: String? = null, selectedBuddy: WorkerInfo? = null, onClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition()

    // Typing animation
    val typingOffset by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 2f,
        animationSpec = infiniteRepeatable(animation = tween(150, easing = LinearEasing), repeatMode = RepeatMode.Reverse)
    )

    // Head bobbing (Thinking/Idle)
    val headBob by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1.5f,
        animationSpec = infiniteRepeatable(animation = tween(2000, easing = EaseInOutSine), repeatMode = RepeatMode.Reverse)
    )

    val isTyping = worker.currentAction == WorkerAction.TYPING
    val isMouse = worker.currentAction == WorkerAction.MOUSE
    val isThinking = worker.currentAction == WorkerAction.THINKING
    val isAsking = worker.currentAction == WorkerAction.ASKING

    // Emoji Reaksiyonu Kontrolü (Anlık temizleme için)
    var emojiVisible by remember(worker.latestEmoji, worker.emojiTime) {
        mutableStateOf(worker.latestEmoji != null && (System.currentTimeMillis() - worker.emojiTime < 5000))
    }
    LaunchedEffect(worker.latestEmoji, worker.emojiTime) {
        if (emojiVisible) {
            val remaining = 5000 - (System.currentTimeMillis() - worker.emojiTime)
            if (remaining > 0) {
                kotlinx.coroutines.delay(remaining)
                emojiVisible = false
            }
        }
    }

    // Oturma mantığı: Odaklanma aktifse ve masadaysa oturur. Yürürken veya kahve molasında ayaktadır.
    val isSitting = worker.isFocusing && worker.deskId.isNotEmpty() && worker.currentAction != WorkerAction.WALKING && worker.currentAction != WorkerAction.COFFEE

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.align(Alignment.BottomCenter)) {
        // EMOJİ BALONU (En Üstte)
        if (emojiVisible && worker.latestEmoji != null) {
            Surface(
                color = Color.White.copy(alpha = 0.9f),
                shape = CircleShape,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                modifier = Modifier.offset(y = (-25).dp).size(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = worker.latestEmoji!!, fontSize = 16.sp)
                }
            }
        }

        // FOCUS AURA (Sadece kendimiz ve odaklanıyorsak)
        if (worker.isMe && worker.isFocusing) {
            val auraTransition = rememberInfiniteTransition()
            val auraScale by auraTransition.animateFloat(initialValue = 0.8f, targetValue = 1.4f, animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse))
            val auraAlpha by auraTransition.animateFloat(initialValue = 0.1f, targetValue = 0.4f, animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse))
            
            Box(modifier = Modifier
                .size(60.dp)
                .graphicsLayer { scaleX = auraScale; scaleY = auraScale; alpha = auraAlpha; rotationX = 90f }
                .background(Brush.radialGradient(listOf(MaterialTheme.colorScheme.primary, Color.Transparent)), CircleShape)
            )
        }

        if (worker.interactionText != null && isAsking) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.offset(y = (-20).dp)) {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, TerminalGreen),
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Text(
                        text = worker.interactionText!!,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        } else {
            // İSİM ETİKETİ (Online kullanıcılar için her zaman, botlar için sadece tıklanınca veya hep - Tercihen online vurgusu)
            val nameTagColor = if (worker.isLiveUser) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.5f)
            Surface(
                color = Color.Black.copy(alpha = 0.6f),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.offset(y = (-10).dp),
                border = if (worker.isFocusing) BorderStroke(1.dp, TerminalGreen) else null
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)) {
                    if (worker.isFocusing) {
                        Box(modifier = Modifier.size(4.dp).background(TerminalGreen, CircleShape))
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(
                        text = worker.name.uppercase(),
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }
        }

        // 3D UYUMU: Karakteri dik tutmak yerine ofis zeminine göre 3D derinlik katıyoruz.
        val isMyBuddy = selectedBuddy?.id == worker.id
        Box(modifier = Modifier
            .offset(y = if (isSitting) 18.dp else 0.dp) // Ayaktayken daha yukarıda (y=0) durur
            .size(44.dp, 54.dp)
            .then(
                if (isMyBuddy) Modifier.border(2.dp, AccentYellow, RoundedCornerShape(12.dp)) else Modifier
            )
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onClick() }
            .graphicsLayer {
                // Zemindeki 55 derecelik açıyı tersine çevirip biraz daha öne eğiyoruz (Monitöre bakış açısı)
                rotationX = -fixedRotationX + (if (isSitting) 5f else 0f)

                // GERÇEKÇİ YÜRÜYÜŞ: Sağa/Sola giderken tüm vücudu (ve saçın açısını) belirgin şekilde çeviriyoruz
                if (worker.currentAction == WorkerAction.WALKING) {
                    // Yürürken vücudu 50 derece çevirerek profil görünümü veriyoruz
                    rotationY = if (worker.isFacingRight) -50f else 50f
                    // Yürürken karakteri biraz daha dikleştirerek hareket ivmesi katıyoruz
                    rotationX += 10f
                } else {
                    rotationY = 0f
                }

                cameraDistance = 12f * density
                transformOrigin = TransformOrigin(0.5f, 1f) // Ayaklardan itibaren dönme
            }) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width ; val h = size.height
                val clothesColor = when(worker.name.length % 3) {
                    0 -> Color(0xFF1B5E20); 1 -> Color(0xFF0D47A1); else -> Color(0xFF37474F)
                }

                // Torso (Gövdeye hafif gölge ile derinlik katma)
                drawRoundRect(color = clothesColor, topLeft = Offset(w * 0.22f, h * 0.28f), size = Size(w * 0.56f, h * 0.38f), cornerRadius = CornerRadius(8f, 8f))

                // Legs (Ayaktayken bacaklar daha uzun)
                val legHeight = if (isSitting) h * 0.34f else h * 0.42f
                drawRoundRect(color = Color(0xFF212121), topLeft = Offset(w * 0.18f, h * 0.58f), size = Size(w * 0.28f, legHeight), cornerRadius = CornerRadius(6f, 6f))
                drawRoundRect(color = Color(0xFF212121), topLeft = Offset(w * 0.54f, h * 0.58f), size = Size(w * 0.28f, legHeight), cornerRadius = CornerRadius(6f, 6f))

                // Arms (Animated)
                val leftArmOffset = if(isTyping) typingOffset else 0f
                val rightArmOffset = if(isTyping) -typingOffset else if(isMouse) typingOffset else 0f

                drawRoundRect(color = clothesColor, topLeft = Offset(w * 0.08f, h * 0.32f + leftArmOffset), size = Size(w * 0.18f, h * 0.22f), cornerRadius = CornerRadius(4f, 4f))
                drawRoundRect(color = clothesColor, topLeft = Offset(w * 0.74f, h * 0.32f + rightArmOffset), size = Size(w * 0.18f, h * 0.22f), cornerRadius = CornerRadius(4f, 4f))

                // Head (Kafayı hafif monitöre doğru eğik çiziyoruz)
                val headY = h * 0.18f + (if(isThinking || isAsking) headBob else 0f)

                // ARKADAŞ FOTOĞRAFI VEYA STANDART KAFA
                if (worker.photoUrl == null) {
                    // Arka görünüm için ten rengi yerine saç rengini tüm kafaya yayıyoruz (Yüz görünmesin)
                    val hairColor = if (worker.name.length % 2 == 0) Color(0xFF3E2723) else Color(0xFF212121)
                    drawCircle(color = hairColor, radius = w * 0.21f, center = Offset(w * 0.50f, headY))
                    // Hair Detail (Arka saç yapısı)
                    drawArc(color = hairColor, startAngle = 0f, sweepAngle = 360f, useCenter = true, topLeft = Offset(w * 0.28f, headY - h * 0.14f), size = Size(w * 0.44f, h * 0.24f))
                }
            }

            // Arkadaş fotoğrafı varsa Canvas dışına (AsyncImage ile) kafa olarak çiz
            val displayPhoto = if (worker.isMe) mePhotoUrl else worker.photoUrl
            if (displayPhoto != null) {
                val headBobPx = if(isThinking || isAsking) headBob else 0f
                AsyncImage(
                    model = displayPhoto,
                    contentDescription = null,
                    modifier = Modifier
                        .size(24.dp)
                        .align(Alignment.TopCenter)
                        .offset(y = 2.dp + headBobPx.dp)
                        .clip(CircleShape)
                        .border(1.dp, if(worker.isFocusing) TerminalGreen else Color.Gray, CircleShape)
                        .graphicsLayer { rotationY = 180f }, // Fotoğrafı da arkaya bakıyormuş gibi hissettirmek için çevirebiliriz (Opsiyonel)
                    contentScale = ContentScale.Crop
                )
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width ; val h = size.height
                val headY = h * 0.18f + (if(isThinking || isAsking) headBob else 0f)

                // Eyes silindi çünkü arkadan bakıyoruz

                // Status Dot
                val statusColor = when(worker.currentAction) {
                    WorkerAction.WORKING, WorkerAction.TYPING, WorkerAction.MOUSE -> TerminalGreen
                    WorkerAction.COFFEE, WorkerAction.RESTING -> AccentYellow
                    WorkerAction.ASKING -> Color.Cyan
                    else -> Color.Gray
                }
                drawCircle(color = statusColor, radius = 4f, center = Offset(w * 0.85f, headY - h * 0.1f))
            }
        }
    }
}

@Composable
fun PlantModel(level: Int, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(24.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            
            // Saksı
            drawRoundRect(
                color = Color(0xFF5D4037),
                topLeft = Offset(w * 0.2f, h * 0.6f),
                size = Size(w * 0.6f, h * 0.35f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            
            // Bitki Büyüme Evreleri
            val plantColor = if (level > 5) Color(0xFF2E7D32) else Color(0xFF4CAF50)
            
            when {
                level <= 2 -> { // Filiz
                    drawRect(color = plantColor, topLeft = Offset(w * 0.45f, h * 0.4f), size = Size(w * 0.1f, h * 0.25f))
                    drawArc(color = plantColor, startAngle = 180f, sweepAngle = 90f, useCenter = true, topLeft = Offset(w * 0.25f, h * 0.35f), size = Size(w * 0.3f, h * 0.2f))
                }
                level <= 5 -> { // Küçük Bitki
                    drawRect(color = plantColor, topLeft = Offset(w * 0.45f, h * 0.2f), size = Size(w * 0.1f, h * 0.45f))
                    drawCircle(color = plantColor, radius = w * 0.15f, center = Offset(w * 0.35f, h * 0.4f))
                    drawCircle(color = plantColor, radius = w * 0.15f, center = Offset(w * 0.65f, h * 0.3f))
                }
                level <= 8 -> { // Çiçekli Bitki
                    drawRect(color = plantColor, topLeft = Offset(w * 0.45f, h * 0.1f), size = Size(w * 0.1f, h * 0.55f))
                    repeat(3) { i ->
                        drawCircle(color = plantColor, radius = w * 0.18f, center = Offset(w * (0.3f + i * 0.2f), h * (0.2f + i * 0.15f)))
                    }
                    // Çiçek
                    drawCircle(color = Color.Yellow, radius = w * 0.1f, center = Offset(w * 0.5f, h * 0.15f))
                }
                else -> { // Küçük Ağaç
                    drawRect(color = Color(0xFF3E2723), topLeft = Offset(w * 0.42f, h * 0.1f), size = Size(w * 0.16f, h * 0.55f))
                    repeat(5) { i ->
                        drawCircle(color = Color(0xFF1B5E20), radius = w * 0.22f, center = Offset(w * (0.2f + (i % 3) * 0.3f), h * (0.1f + (i / 2) * 0.2f)))
                    }
                }
            }
        }
    }
}

@Composable
private fun GamesTabFull(vm: TaskViewModel, currentLangCode: String, isPageActive: Boolean = true) {
    var activeGame by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(vm.pendingGame.value) {
        vm.pendingGame.value?.let { requested ->
            activeGame = requested
            vm.pendingGame.value = null
        }
    }
    val terminalColor = MaterialTheme.colorScheme.primary
    val analyticsContext = LocalContext.current
    val gamesPlayed = remember { mutableIntStateOf(0) }

    DisposableEffect(isPageActive) {
        if (!isPageActive) {
            onDispose { }
        } else {
            com.focuspath.app.analytics.GameAnalytics.menuOpen(analyticsContext)
            val sessionStart = System.currentTimeMillis()
            onDispose {
                com.focuspath.app.analytics.GameAnalytics.sessionEnd(
                    analyticsContext,
                    (System.currentTimeMillis() - sessionStart) / 1000,
                    gamesPlayed.intValue
                )
            }
        }
    }

    fun st(tr: String, en: String, es: String = en): String {
        com.focuspath.app.util.AppStrings.tByEn(currentLangCode, en)?.let { return it }
        return when (currentLangCode) {
            "en" -> en
            "es" -> es
            "tr" -> tr
            else -> en
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Icon(Icons.Default.SportsEsports, null, tint = terminalColor, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (activeGame == null) st("DİKKAT OYUNLARI", "FOCUS GAMES", "JUEGOS DE ENFOQUE") else com.focuspath.app.ui.screens.games.getGameDisplayName(activeGame!!, currentLangCode).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = terminalColor,
                modifier = Modifier.weight(1f)
            )
            if (activeGame != null) {
                IconButton(onClick = { activeGame = null }) {
                    Icon(Icons.Default.ArrowBack, null, tint = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (activeGame == null) {
                com.focuspath.app.ui.screens.games.GameSelectionMenu(vm, langCode = currentLangCode) { activeGame = it }
            } else {
                val currentGame = activeGame
                var gameSession by remember(activeGame) { mutableStateOf(0) }
                DisposableEffect(currentGame, gameSession) {
                    if (currentGame == null) {
                        onDispose { }
                    } else {
                        com.focuspath.app.analytics.GameAnalytics.gameStart(analyticsContext, currentGame)
                        gamesPlayed.intValue++
                        val startedAt = System.currentTimeMillis()
                        onDispose {
                            com.focuspath.app.analytics.GameAnalytics.gameEnd(
                                analyticsContext,
                                currentGame,
                                (System.currentTimeMillis() - startedAt) / 1000
                            )
                            (analyticsContext as? android.app.Activity)?.let { act ->
                                act.runOnUiThread {
                                    com.focuspath.app.ui.components.AdMobInterstitialManager.maybeShow(
                                        act,
                                        "game_exit",
                                        vm.isPremium.value,
                                        vm.isFocusActive.value,
                                        "games"
                                    )
                                }
                            }
                        }
                    }
                }
                CompositionLocalProvider(
                    com.focuspath.app.ui.screens.games.LocalGameRetry provides { gameSession++ },
                    com.focuspath.app.ui.screens.games.LocalActiveGameKey provides currentGame
                ) {
                key(gameSession) {
                when (activeGame) {
                    "Stroop Testi" -> com.focuspath.app.ui.screens.games.StroopGame(vm) { activeGame = null }
                    "Hafıza Kartları" -> com.focuspath.app.ui.screens.games.MemoryGame(vm) { activeGame = null }
                    "Hızlı Tepki" -> com.focuspath.app.ui.screens.games.ReactionGame(vm) { activeGame = null }
                    "Küp Takibi" -> com.focuspath.app.ui.screens.games.CubeCountGame(vm) { activeGame = null }
                    "Okçu Terminali" -> com.focuspath.app.ui.screens.games.ArcherGame(vm) { activeGame = null }
                    "Sayı Bulmacası" -> com.focuspath.app.ui.screens.games.NumberPuzzleGame(vm) { activeGame = null }
                    "Görsel Yapboz" -> com.focuspath.app.ui.screens.games.SlidingPuzzleGame(vm) { activeGame = null }
                    "Desen Tekrarı" -> com.focuspath.app.ui.screens.games.PatternRepeatGame(vm) { activeGame = null }
                    "Halka ve Çivi" -> com.focuspath.app.ui.screens.games.RingNailGame(vm) { activeGame = null }
                    "Küp Kulesi" -> com.focuspath.app.ui.screens.games.CubeTowerGame(vm) { activeGame = null }
                    "Labirent Serüveni" -> com.focuspath.app.ui.screens.games.MazeGame(vm) { activeGame = null }
                    "Farkı Bul" -> com.focuspath.app.ui.screens.games.SpotDifferenceGame(vm) { activeGame = null }
                    "Hafıza Matrisi" -> com.focuspath.app.ui.screens.games.MemoryMatrixGame(vm) { activeGame = null }
                    "Bardak Bulmacası" -> com.focuspath.app.ui.screens.games.FindBallGame(vm) { activeGame = null }
                    "IQ Testi" -> com.focuspath.app.ui.screens.games.IQTestGame(vm) { activeGame = null }
                    "Sudoku" -> com.focuspath.app.ui.screens.games.SudokuGame(vm) { activeGame = null }
                    "Kelime Avcısı" -> com.focuspath.app.ui.screens.games.WordScrambleGame(vm) { activeGame = null }
                    "Matematik Fırtınası" -> com.focuspath.app.ui.screens.games.MathBallGame(vm) { activeGame = null }
                    "Ne Eksik?" -> com.focuspath.app.ui.screens.games.WhatIsMissingGame(vm) { activeGame = null }
                    "Satranç" -> com.focuspath.app.ui.screens.games.ChessGame(vm) { activeGame = null }
                    "SOS Oyunu" -> com.focuspath.app.ui.screens.games.SosGame(vm) { activeGame = null }
                    "Top Bulmacası" -> com.focuspath.app.ui.screens.games.BallsPuzzleGame(vm) { activeGame = null }
                    "Hızlı Toplama" -> com.focuspath.app.ui.screens.games.QuickSumGame(vm) { activeGame = null }
                }
                }
                }
            }
        }
    }
}

@Composable
private fun BoxScope.OfficeWorkersLayer(content: @Composable BoxScope.() -> Unit) {
    content()
}

@Composable
private fun OfficeTabFull(vm: TaskViewModel, isEnglish: Boolean, context: Context, allTasksList: List<TaskEntity>, completedPomodorosToday: Int, onShowLiveSession: () -> Unit, onPeerClick: (String) -> Unit, isPageActive: Boolean = true) {
    val currentLangCode = vm.languageCode.value
    val reduceMotion = LocalReduceMotion.current
    val animateOfficeEffects = isPageActive && !reduceMotion
    val sharedLedPhase: Float
    val sharedFlickerAlpha: Float
    if (animateOfficeEffects) {
        val officeTransition = rememberInfiniteTransition(label = "officeEffects")
        val ledPhase by officeTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
            label = "officeLed"
        )
        val flicker by officeTransition.animateFloat(
            initialValue = 0.8f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(120), RepeatMode.Reverse),
            label = "officeNeon"
        )
        sharedLedPhase = ledPhase
        sharedFlickerAlpha = flicker
    } else {
        sharedLedPhase = 0.7f
        sharedFlickerAlpha = 1f
    }
    var showWeeklyAnalytics by rememberSaveable { mutableStateOf(false) }

    if (showWeeklyAnalytics) {
        com.focuspath.app.ui.screens.task.WeeklyAnalyticsDialog(vm, isEnglish) {
            showWeeklyAnalytics = false
        }
    }

    if (vm.showTeamDialog.value) {
        com.focuspath.app.ui.screens.task.TeamManagementDialog(vm, isEnglish) {
            vm.showTeamDialog.value = false
        }
    }

    val currentDensity = androidx.compose.ui.platform.LocalDensity.current
    val isFocusActive by vm.isFocusActive // Odanın ışık durumunu bu belirler
    
    // ODA KARARTMA ANİMASYONU
    val ambientAlpha by animateFloatAsState(
        targetValue = if (isFocusActive) 0.5f else if (vm.officeNeglectDays.intValue >= 1) 0.6f else 1f,
        animationSpec = tween(1500), label = "OfficeLight"
    )

    var scale by remember { mutableFloatStateOf(0.85f) } ; val officeLevel = vm.officeLevel.value ; val coins = vm.userCoins.value ; val upgradeCost = officeLevel * 500 ; val employeeCount = 3 ; val deskCount = 3 ; val unlocked = vm.unlockedItems ; val fixedRotationX = 55f ; val fixedRotationY = 0f ; val baseFloorSize = 400f
    val dynamicFloorSize = remember<Float>(officeLevel) { baseFloorSize + (officeLevel - 1) * 40f }
    val wallHalfSize = dynamicFloorSize / 2f 
    var showLayoutDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    
    Column(modifier = Modifier.fillMaxSize().verticalScroll(scrollState), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {

        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(text = com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "YİME CENTER", "YİME CENTER"), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                Text(text = "${com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "SVL", "LVL")} $officeLevel • $coins 🪙", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                // SİNERJİ BONUSU GÖSTERGESİ
                val isSynergy by vm.isTeamSynergyActive
                if (isSynergy) {
                    Surface(
                        color = AccentYellow.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AccentYellow.copy(alpha = 0.5f)),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Bolt, null, tint = AccentYellow, modifier = Modifier.size(14.dp))
                            Text("x1.2 BONUS", fontSize = 8.sp, fontWeight = FontWeight.Black, color = AccentYellow)
                        }
                    }
                }

                IconButton(onClick = { vm.setOfficeSound(!vm.officeSoundEnabled.value) }) {
                    Icon(if (vm.officeSoundEnabled.value) Icons.Default.VolumeUp else Icons.Default.VolumeOff, null, tint = if (vm.officeSoundEnabled.value) AccentYellow else Color.Gray)
                }
                IconButton(onClick = { vm.resetOfficePositions() }) {
                    Icon(Icons.Default.RestartAlt, null, tint = AccentRed)
                }
            }
        }
        run {
            val vault = vm.officeVaultCoins.intValue ; val cap = vm.officeVaultCap() ; val neglect = vm.officeNeglectDays.intValue
            fun st(tr: String, en: String, es: String) = com.focuspath.app.util.AppLanguage.pick(vm.languageCode.value, tr, en, es)
            Surface(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, AccentYellow.copy(alpha = 0.4f))) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (neglect >= 1) Text(st("Ofisin seni bekliyor! Çalışanlar tembelleşti, ofis tozlandı. Bir seans başlat ya da kasayı topla.", "Your office is waiting! Workers got lazy and dust piled up. Start a session or collect the vault.", "¡Tu oficina te espera! Los empleados se han vuelto perezosos. Inicia una sesión o recoge la caja."), fontSize = 12.sp, color = AccentRed, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(st("OFİS KASASI", "OFFICE VAULT", "CAJA DE LA OFICINA"), fontSize = 11.sp, fontWeight = FontWeight.Black, color = AccentYellow)
                            com.focuspath.app.ui.components.AnimatedCounter(
                                value = vault,
                                suffix = " / $cap 🪙",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            )
                            Text(st("Ofis saatte ${vm.officeCoinsPerHour()} altın kazanır (en çok 8 saat). Odaklanınca daha hızlı dolar.", "Office earns ${vm.officeCoinsPerHour()} coins/hour (max 8 hours). Focusing fills it faster.", "La oficina gana ${vm.officeCoinsPerHour()} monedas/hora (máx. 8 horas). Concentrarte la llena más rápido."), fontSize = 10.sp, color = Color.Gray)
                        }
                        Button(onClick = { vm.collectOfficeVault() }, enabled = vault > 0) { Text(st("TOPLA", "COLLECT", "RECOGER"), fontWeight = FontWeight.Black) }
                    }
                    LinearProgressIndicator(progress = { (vault.toFloat() / cap.coerceAtLeast(1)).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)), color = AccentYellow)
                }
            }
        }
        if (showLayoutDialog) { AlertDialog(onDismissRequest = { showLayoutDialog = false }, title = { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Ofis Düzenleri", "Office Layouts")) }, text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { listOf(Triple("Yazılım Ofisi", "💻", com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Yazılım Ofisi", "Software Office")), Triple("Tasarım Ofisi", "🎨", com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Tasarım Ofisi", "Design Office")), Triple("Gaming Ofisi", "🎮", com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Gaming Ofisi", "Gaming Office")), Triple("CEO Ofisi", "🏆", com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "CEO Ofisi", "CEO Office"))).forEach { (internalName, emoji, displayName) -> val hasSaved = vm.prefs.getString("office_layout_$internalName", null) != null ; Row(modifier = Modifier.fillMaxWidth().clickable { if (hasSaved) vm.loadLayout(internalName) else vm.saveCurrentLayout(internalName) ; showLayoutDialog = false }.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Row(verticalAlignment = Alignment.CenterVertically) { Text(emoji, fontSize = 20.sp); Spacer(Modifier.width(12.dp)); Text(displayName, fontWeight = FontWeight.Bold) }; Text(if (hasSaved) (com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "YÜKLE", "LOAD")) else (com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "KAYDET", "SAVE")), color = if(hasSaved) MaterialTheme.colorScheme.primary else Color.Gray, fontSize = 10.sp) } } } }, confirmButton = { TextButton(onClick = { showLayoutDialog = false }) { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Kapat", "Close")) } }) }
        Box(modifier = Modifier.fillMaxWidth().height(500.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF020202)).border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(16.dp)).pointerInput(Unit) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                do {
                    val event = awaitPointerEvent()
                    val zoom = event.calculateZoom()
                    if (event.changes.size > 1 && zoom != 1f) {
                        scale = (scale * zoom).coerceIn(0.6f, 2.2f)
                        event.changes.forEach { it.consume() }
                    }
                } while (event.changes.any { it.pressed })
            }
        }, contentAlignment = Alignment.Center) {
            
            // ANA 3D SAHNE - STABİL PERSPEKTİF
            Box(modifier = Modifier.size(dynamicFloorSize.dp).graphicsLayer { 
                rotationX = 55f // Sadece öne eğerek stabiliteyi sağlıyoruz
                scaleX = scale
                scaleY = scale
                alpha = ambientAlpha // ODA KARARMASI
                cameraDistance = 30f * density 
                transformOrigin = TransformOrigin.Center 
            }) {
                OfficeWorkersLayer {
                val workersCopy = vm.workers.toList()
                
                // 1. ARKA DUVAR
                Box(modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(180.dp)
                    .graphicsLayer {
                        rotationX = -90f 
                        transformOrigin = TransformOrigin(0.5f, 1f)
                    }
                    .background(Brush.verticalGradient(listOf(Color(0xFF151515), Color(0xFF0A0A0A))))
                    .border(1.dp, Color.White.copy(alpha = 0.05f))
                )

                // 2. SOL DUVAR
                Box(modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(180.dp)
                    .fillMaxHeight()
                    .graphicsLayer {
                        rotationY = 90f
                        transformOrigin = TransformOrigin(1f, 0.5f)
                    }
                    .background(Brush.horizontalGradient(listOf(Color(0xFF1E1E1E), Color(0xFF0D0D0D))))
                    .border(1.dp, Color.White.copy(alpha = 0.05f))
                )

                // 3. ZEMİN (Spot Işığı Buraya Eklenecek)
                Box(modifier = Modifier
                    .align(Alignment.Center)
                    .size(dynamicFloorSize.dp)
                    .background(Brush.radialGradient(listOf(Color(0xFF222222), Color(0xFF050505))))
                    .border(2.dp, Color.Black)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val step = size.width / 10
                        for (i in 0..10) {
                            drawLine(Color.White.copy(alpha = 0.04f), Offset(i * step, 0f), Offset(i * step, size.height), strokeWidth = 1.5f)
                            drawLine(Color.White.copy(alpha = 0.04f), Offset(0f, i * step), Offset(size.width, i * step), strokeWidth = 1.5f)
                        }
                    }

                    // MASAYA SPOT IŞIĞI (Sadece odaklanırken)
                    if (isFocusActive) {
                        val myDesk = workersCopy.find { it.isMe }?.deskId
                        if (myDesk != null) {
                            val deskPos = vm.itemPositions[myDesk] ?: Offset.Zero
                            Box(modifier = Modifier
                                .offset { IntOffset(deskPos.x.toInt(), deskPos.y.toInt()) }
                                .size(200.dp)
                                .background(Brush.radialGradient(listOf(MaterialTheme.colorScheme.primary.copy(0.2f), Color.Transparent)))
                            )
                        }
                    }
                }
                
                // 4. KÖŞE BİRLEŞİM ÇİZGİSİ
                Box(modifier = Modifier.align(Alignment.TopStart).width(2.dp).height(180.dp).graphicsLayer { rotationX = -90f ; transformOrigin = TransformOrigin(0.5f, 1f) }.background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)))

                // Masalar ve Çalışanlar
                val deskPositionsList = listOf(
                    -90f to 0f, 0f to 0f, 90f to 0f
                )
                val totalWorkerCount = 3
                // Saksı, Zeynep'in oturduğu masada dursun; Zeynep yoksa varsayılan masa.
                val zeynepDeskId = workersCopy.firstOrNull { it.name.equals("Zeynep", ignoreCase = true) }?.deskId
                    ?: "desk_setup_2"
                // Kullanıcının kendi masası sabit bir köşede durur; köşe kişiye göre değişir.
                val myDeskCorner = remember(vm.userEmail.value) {
                    val h = (vm.userEmail.value.ifBlank { "guest" }.hashCode() and 0x7fffffff) % 4
                    when (h) {
                        0 -> Offset(-105f, -78f)
                        1 -> Offset(105f, -78f)
                        2 -> Offset(-105f, 78f)
                        else -> Offset(105f, 78f)
                    }
                }

                deskPositionsList.take(totalWorkerCount).forEachIndexed { idx, coords ->
                    key("desk_$idx") {
                        val (defaultDx, defaultDy) = coords
                        val deskId = "desk_setup_$idx"
                        val isVisible = vm.visibleItems.contains(deskId)
                        // desk_setup_0 her zaman kullanıcının kendi masasıdır.
                        val isMyDesk = idx == 0
                        val savedDeskPos = if (isMyDesk) myDeskCorner else (vm.itemPositions[deskId] ?: Offset(defaultDx, defaultDy))

                        if (isVisible) {
                            // MASA VE OTURAN ÇALIŞAN ANİMASYONU
                            val animatedDeskOffset by androidx.compose.animation.core.animateIntOffsetAsState(
                                targetValue = IntOffset(
                                    (savedDeskPos.x * currentDensity.density).toInt(),
                                    (savedDeskPos.y * currentDensity.density).toInt()
                                ),
                                label = "DeskMovement"
                            )

                            Box(modifier = Modifier
                                .align(Alignment.Center)
                                .graphicsLayer {
                                    translationX = animatedDeskOffset.x.toFloat()
                                    translationY = animatedDeskOffset.y.toFloat()
                                }
                                .pointerInput(deskId, isMyDesk) {
                                    if (isMyDesk) {
                                        detectTapGestures(
                                            onTap = {
                                                val myWorker = workersCopy.find { it.deskId == deskId && it.isMe }
                                                    ?: workersCopy.find { it.deskId == deskId }
                                                vm.workerDetails.value = myWorker ?: com.focuspath.app.ui.viewmodel.WorkerInfo(
                                                    id = "me",
                                                    name = vm.userName.value.ifBlank { vm.userEmail.value.substringBefore("@") },
                                                    deskId = deskId,
                                                    photoUrl = vm.userPhotoUrl.value,
                                                    email = vm.userEmail.value,
                                                    isMe = true
                                                )
                                            }
                                        )
                                    } else detectDragGestures(
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            val sensitivity = 5.0f // Hassasiyeti artırdık (3.8f -> 5.0f)
                                            val currentPos = vm.itemPositions[deskId] ?: Offset(defaultDx, defaultDy)
                                            vm.updateItemPosition(
                                                id = deskId,
                                                offset = Offset(currentPos.x + (dragAmount.x * sensitivity / currentDensity.density), currentPos.y + (dragAmount.y * sensitivity / currentDensity.density)),
                                                isDragging = true,
                                                floorSize = dynamicFloorSize
                                            )
                                        },
                                        onDragEnd = {
                                            val currentPos = vm.itemPositions[deskId] ?: Offset(defaultDx, defaultDy)
                                            vm.updateItemPosition(deskId, currentPos, isDragging = false, floorSize = dynamicFloorSize)
                                        }
                                    )
                                }
                            ) {
                                // Sandalye
                                Box(modifier = Modifier.align(Alignment.BottomCenter).offset(y = 45.dp)) { Box(modifier = Modifier.align(Alignment.Center).offset(y = 14.dp).size(34.dp, 34.dp)) { repeat(5) { i -> Box(modifier = Modifier.align(Alignment.Center).width(3.dp).height(16.dp).graphicsLayer { rotationZ = i * 72f }.background(Color(0xFF1A1A1A))) } }; Box(modifier = Modifier.align(Alignment.BottomCenter).offset(y = 4.dp).size(6.dp, 12.dp).background(Brush.horizontalGradient(listOf(Color(0xFF222222), Color(0xFF444444), Color(0xFF111111))))); Box(modifier = Modifier.size(36.dp, 26.dp).background(Brush.verticalGradient(listOf(Color(0xFF2C2C2C), Color(0xFF121212))), RoundedCornerShape(12.dp)).border(1.2.dp, Color.Black.copy(0.6f), RoundedCornerShape(12.dp))); Box(modifier = Modifier.align(Alignment.TopCenter).offset(y = (-20).dp).size(36.dp, 32.dp).graphicsLayer { rotationX = -105f; transformOrigin = TransformOrigin(0.5f, 1f) }.background(Brush.verticalGradient(listOf(Color(0xFF3A3A3A), Color(0xFF1E1E1E))), RoundedCornerShape(12.dp)).border(1.2.dp, Color.Gray.copy(0.3f), RoundedCornerShape(12.dp))) { repeat(3) { i -> Box(modifier = Modifier.fillMaxWidth().height(1.dp).align(Alignment.TopCenter).offset(y = (8 + i * 8).dp).background(Color.Black.copy(0.2f))) } } }
                                // Masa
                                Box(modifier = Modifier.width(if (vm.isPremium.value) 76.dp else 70.dp).height(if (vm.isPremium.value) 36.dp else 34.dp)) {
                                    Box(modifier = Modifier.fillMaxSize().offset(y = 4.dp).background(if (vm.isPremium.value) Color(0xFF000000) else Color(0xFF3E2723), RoundedCornerShape(12.dp)));
                                    Box(modifier = Modifier.fillMaxSize().background(if (vm.isPremium.value) Brush.verticalGradient(listOf(Color(0xFF212121), Color(0xFF000000))) else Brush.verticalGradient(listOf(Color(0xFFA1887F), Color(0xFF6D4C41))), RoundedCornerShape(12.dp)).border(if (vm.isPremium.value) 1.dp else 0.5.dp, if (vm.isPremium.value) AccentYellow.copy(alpha = 0.5f) else Color(0xFFBCAAA4).copy(0.5f), RoundedCornerShape(12.dp))) {
                                        if (vm.isPremium.value) { Box(modifier = Modifier.fillMaxWidth().height(1.dp).align(Alignment.TopCenter).offset(y = 2.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(0.1f), Color.Transparent)))) }

                                        // Klavye ve Mouse (Görsel)
                                        Box(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 6.dp)) {
                                            // Keyboard
                                            Box(modifier = Modifier.align(Alignment.CenterStart).size(width = 30.dp, height = 12.dp).background(Color(0xFF111111), RoundedCornerShape(1.dp)).border(0.5.dp, Color.Gray.copy(0.3f), RoundedCornerShape(1.dp))) {
                                                Row(modifier = Modifier.fillMaxSize().padding(1.dp), horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                                    repeat(4) { Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color.White.copy(0.05f))) }
                                                }
                                            }
                                            // Mouse
                                            Box(modifier = Modifier.align(Alignment.CenterEnd).offset(x = 4.dp).size(width = 6.dp, height = 9.dp).background(Color(0xFF111111), RoundedCornerShape(3.dp)).border(0.5.dp, Color.Gray.copy(0.3f), RoundedCornerShape(3.dp)))
                                        }
                                    }
                                }
                                // Monitör ve Glow
                                Box(modifier = Modifier.align(Alignment.TopCenter).offset(y = (-30).dp).width(44.dp).height(32.dp)) {
                                    val isAnyWorkerFocusing = workersCopy.any { it.deskId == deskId && it.isFocusing }
                                    Box(modifier = Modifier.align(Alignment.BottomCenter).offset(y = 12.dp).size(16.dp, 8.dp).background(Color(0xFF1A1A1A), RoundedCornerShape(2.dp))); Box(modifier = Modifier.align(Alignment.BottomCenter).offset(y = 4.dp).size(4.dp, 12.dp).background(Color(0xFF111111))); Box(modifier = Modifier.fillMaxSize().offset(x = 2.dp, y = 2.dp).background(Color.Black, RoundedCornerShape(4.dp))); Box(modifier = Modifier.fillMaxSize().background(Color(0xFF121212), RoundedCornerShape(4.dp)).border(1.dp, Color(0xFF333333), RoundedCornerShape(4.dp))) { Box(modifier = Modifier.fillMaxSize().padding(2.dp).background(Color.Black, RoundedCornerShape(2.dp))) { Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primary.copy(alpha = if(isAnyWorkerFocusing) 0.6f else 0.3f), Color.Transparent, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))))); if(isAnyWorkerFocusing) { Text(text = workersCopy.find { it.deskId == deskId }?.monitorContent ?: "...", color = TerminalGreen.copy(0.7f), fontSize = 5.sp, modifier = Modifier.padding(2.dp).align(Alignment.Center)) } } }
                                }

                                // FOCUS TREE (Zeynep'in masasında)
                                if (deskId == zeynepDeskId) {
                                    PlantModel(level = vm.plantLevel.intValue, modifier = Modifier.align(Alignment.TopEnd).offset(x = 0.dp, y = (-2).dp))
                                }

                                // Çalışanlar (Masada Olanlar) - Z-INDEX: Masa karakterin arkasında kalsın (Y-sıralaması Box içinde)
                                workersCopy.filter { it.deskId == deskId && it.currentAction != WorkerAction.WALKING && it.currentAction != WorkerAction.COFFEE }.forEach { worker ->
                                    key(worker.id) {
                                        WorkerModel(worker = worker, fixedRotationX = fixedRotationX, mePhotoUrl = vm.userPhotoUrl.value, selectedBuddy = vm.selectedFocusBuddy.value) {
                                            vm.workerDetails.value = worker
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Ofis içinde dolaşan çalışanlar - Y-Sıralaması: Y pozisyonuna göre sırala (Öndekiler daha sonra çizilsin)
                workersCopy
                    .filter { it.currentAction == WorkerAction.WALKING || it.currentAction == WorkerAction.COFFEE || (it.deskId.isEmpty() && it.currentAction != WorkerAction.WORKING) }
                    .forEach { worker ->
                        key(worker.id) {
                            // YÜRÜME ANİMASYONU: Pozisyon değişimlerini yumuşatıyoruz (Işınlanmayı engeller)
                            val animatedOffset by androidx.compose.animation.core.animateIntOffsetAsState(
                                targetValue = IntOffset(
                                    (worker.currentPos.x * currentDensity.density).toInt(),
                                    (worker.currentPos.y * currentDensity.density).toInt()
                                ),
                                animationSpec = androidx.compose.animation.core.spring(
                                    dampingRatio = androidx.compose.animation.core.Spring.DampingRatioNoBouncy,
                                    stiffness = androidx.compose.animation.core.Spring.StiffnessLow
                                ),
                                label = "WorkerMovement"
                            )

                            Box(modifier = Modifier
                                .align(Alignment.Center)
                                .graphicsLayer {
                                    translationX = animatedOffset.x.toFloat()
                                    translationY = animatedOffset.y.toFloat()
                                }
                            ) {
                                WorkerModel(worker = worker, fixedRotationX = fixedRotationX, mePhotoUrl = vm.userPhotoUrl.value, selectedBuddy = vm.selectedFocusBuddy.value) {
                                    vm.workerDetails.value = worker
                                }
                            }
                        }
                    }
                }

                val sceneItems = listOf(
                    "plant_1" to "🪴",
                    "coffee_1" to "☕",
                    "server_1" to "🖥️",
                    "glass_office_1" to "🪟",
                    "whiteboard_1" to "📋",
                    "lamp_1" to "💡",
                    "pc_1" to "💻",
                    "meeting_table_1" to "🤝",
                    "lava_lamp_1" to "🏮",
                    "arcade_1" to "🕹️",
                    "cat_1" to "🐱",
                    "robot_1" to "🤖",
                    "neon_sign_1" to "✨"
                )
                sceneItems.forEach { (id, emoji) ->
                    val isUnlocked = unlocked.contains(id) || id == "pc_1" || (id == "plant_1" && officeLevel >= 2) || (id == "glass_office_1" && officeLevel >= 3) || (id == "whiteboard_1" && officeLevel >= 4) || (id == "meeting_table_1" && officeLevel >= 4) || (id == "server_1" && officeLevel >= 5) || (id == "coffee_1" && officeLevel >= 6) || (id == "lamp_1" && officeLevel >= 7)
                    val isVisible = vm.visibleItems.contains(id) || (id == "meeting_table_1" && officeLevel >= 4 && !vm.visibleItems.contains(id))

                    if (isVisible && isUnlocked) {
                        val defaultPos = when(id) {
                            "meeting_table_1" -> Offset(-120f, 60f)
                            "coffee_1" -> Offset(120f, -60f)
                            "server_1" -> Offset(-120f, -60f)
                            else -> Offset(0f, 0f)
                        }
                        val savedPos = vm.itemPositions[id] ?: defaultPos

                        // 3D DUVAR EŞYALARI MANTIĞI (Pencere, Beyaz Tahta ve Neon Tabela duvarda durmalı)
                        val isWallItem = id == "glass_office_1" || id == "whiteboard_1" || id == "neon_sign_1"

                        Box(modifier = Modifier
                            .align(Alignment.Center)
                            .offset { 
                                if (isWallItem) {
                                    // X moves left/right. Y is fixed at back wall.
                                    IntOffset((savedPos.x * currentDensity.density).toInt(), (-dynamicFloorSize/2 * currentDensity.density).toInt())
                                } else {
                                    IntOffset((savedPos.x * currentDensity.density).toInt(), (savedPos.y * currentDensity.density).toInt())
                                }
                            }
                            .graphicsLayer {
                                if (isWallItem) {
                                    // Move UP the wall based on savedPos.y (Dragging down on floor -> moves UP on wall)
                                    translationY = (savedPos.y * currentDensity.density) - 100f // Base height offset
                                }
                            }
                            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                            .pointerInput(id) {
                                detectDragGestures(
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val sensitivity = 5.0f
                                        val currentPos = vm.itemPositions[id] ?: defaultPos
                                        vm.updateItemPosition(
                                            id = id,
                                            offset = Offset(
                                                currentPos.x + (dragAmount.x * sensitivity / currentDensity.density),
                                                currentPos.y + (dragAmount.y * sensitivity / currentDensity.density)
                                            ),
                                            isDragging = true,
                                            floorSize = dynamicFloorSize
                                        )
                                    },
                                    onDragEnd = {
                                        val currentPos = vm.itemPositions[id] ?: defaultPos
                                        vm.updateItemPosition(id, currentPos, isDragging = false, floorSize = dynamicFloorSize)
                                    }
                                )
                            },
                            contentAlignment = Alignment.Center
                        ) {
                            if (id == "server_1") {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    // Server Gölgesi
                                    Box(modifier = Modifier.size(36.dp, 12.dp).offset(y = 55.dp).background(Color.Black.copy(0.3f), CircleShape))
                                    Box(modifier = Modifier.size(40.dp, 60.dp).background(Color(0xFF111111), RoundedCornerShape(8.dp)).border(1.dp, Color.Gray.copy(0.3f), RoundedCornerShape(8.dp))) {
                                        Column(modifier = Modifier.padding(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            repeat(6) { i ->
                                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    val ledAlpha = (0.25f + 0.75f * ((sharedLedPhase + i * 0.17f) % 1f)).coerceIn(0.2f, 1f)
                                                    Box(modifier = Modifier.size(4.dp, 2.dp).background(if(i % 2 == 0) TerminalGreen.copy(ledAlpha) else Color.Cyan.copy(ledAlpha)))
                                                    Box(modifier = Modifier.weight(1f).height(2.dp).background(Color.Gray.copy(0.2f)))
                                                }
                                            }
                                        }
                                    }
                                    Text("RACK-0${officeLevel}", fontSize = 6.sp, color = TerminalGreen.copy(0.5f))
                                }
                            } else if (id == "meeting_table_1") {
                                Box(modifier = Modifier.size(80.dp, 40.dp).background(Color(0xFF2C2C2C), RoundedCornerShape(12.dp)).border(2.dp, Color.Gray.copy(0.3f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "MEETING CENTER", "MEETING CENTER"), fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                }
                            } else if (id == "lava_lamp_1") {
                                // 3D LAVA LAMBASI VE GÜÇLÜ IŞIK
                                Box(contentAlignment = Alignment.Center) {
                                    // Işık Haresi (Glow) - DAHA GÜÇLÜ
                                    Box(modifier = Modifier.size(150.dp).background(Brush.radialGradient(listOf(Color.Red.copy(0.6f), Color.Transparent)), CircleShape))
                                    // Lamba Tabanı
                                    Box(modifier = Modifier.size(24.dp, 8.dp).offset(y = 12.dp).background(Color.DarkGray, CircleShape))
                                    Text(emoji, fontSize = 28.sp)
                                }
                            } else if (id == "neon_sign_1") {
                                // 3D NEON TABELA: Duvarda parlar
                                Box(modifier = Modifier
                                    .size(100.dp, 40.dp)
                                    .graphicsLayer {
                                        rotationX = -90f
                                        transformOrigin = TransformOrigin(0.5f, 1f)
                                        alpha = sharedFlickerAlpha
                                    }
                                    .background(Color.Black.copy(0.8f), RoundedCornerShape(8.dp))
                                    .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Neon Işığı (Glow) - DAHA GÜÇLÜ
                                    Box(modifier = Modifier.fillMaxSize().background(Brush.radialGradient(listOf(MaterialTheme.colorScheme.primary.copy(0.4f), Color.Transparent))))
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "ODAK", "FOCUS"), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black, fontSize = 16.sp)
                                        Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "+5% XP BONUSU", "+5% XP BOOST"), color = MaterialTheme.colorScheme.primary.copy(0.7f), fontSize = 6.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            } else if (id == "lamp_1") {
                                // MASA LAMBASI IŞIĞI - DAHA GÜÇLÜ
                                Box(contentAlignment = Alignment.Center) {
                                    Box(modifier = Modifier.size(120.dp).background(Brush.radialGradient(listOf(AccentYellow.copy(0.5f), Color.Transparent)), CircleShape))
                                    Text(emoji, fontSize = 24.sp)
                                }
                            } else if (id == "arcade_1") {
                                // ATARİ MAKİNESİ IŞIĞI
                                Box(contentAlignment = Alignment.Center) {
                                    Box(modifier = Modifier.size(110.dp).background(Brush.radialGradient(listOf(Color.Magenta.copy(0.3f), Color.Transparent)), CircleShape))
                                    Text(emoji, fontSize = 32.sp)
                                }
                            } else if (id == "robot_1") {
                                // ROBOT GÖZ IŞIĞI
                                Box(contentAlignment = Alignment.Center) {
                                    Box(modifier = Modifier.size(70.dp).background(Brush.radialGradient(listOf(Color.Cyan.copy(0.5f), Color.Transparent)), CircleShape))
                                    Text(emoji, fontSize = 24.sp)
                                }
                            } else if (id == "plant_1") {
                                val watered = vm.plantWateredPulse.value
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (watered) {
                                            Box(
                                                modifier = Modifier
                                                    .size(46.dp)
                                                    .background(
                                                        Brush.radialGradient(
                                                            listOf(
                                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                                                                Color.Transparent
                                                            )
                                                        ),
                                                        CircleShape
                                                    )
                                            )
                                        }
                                        Box(modifier = Modifier.size(24.dp, 8.dp).background(Color.Black.copy(alpha = 0.2f), CircleShape))
                                        Text(emoji, fontSize = 24.sp, modifier = Modifier.offset(y = (-20).dp))
                                    }
                                    if (watered) {
                                        Text(
                                            text = com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Sulandı 💧", "Watered 💧"),
                                            fontSize = 8.sp,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            } else {
                                // Diğer eşyalar için yer gölgesi
                                Box(modifier = Modifier.size(24.dp, 8.dp).offset(y = 12.dp).background(Color.Black.copy(0.2f), CircleShape))
                                Text(emoji, fontSize = 24.sp)
                            }
                        }
                    }
                }
            }
        }
        val performanceData = remember(allTasksList) {
            derivedStateOf {
                val total = allTasksList.size
                val done = allTasksList.count { it.isCompleted }
                val rate = if (total > 0) (done.toFloat() / total) else 0f
                Triple(total, done, rate)
            }
        }.value
        val totalTasks = performanceData.first
        val doneTasks = performanceData.second
        val completionRate = performanceData.third
        
        Card(modifier = Modifier.fillMaxWidth().pointerInput(Unit) { detectTapGestures { showWeeklyAnalytics = true } }, border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.3f))) { Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "PERFORMANS ANALİZİ", "PERFORMANCE ANALYTICS"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), fontWeight = FontWeight.Bold)
                Icon(Icons.Default.Analytics, null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(16.dp)); Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) { Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) { Box(contentAlignment = Alignment.Center) { CircularProgressIndicator(progress = { 1f }, modifier = Modifier.size(60.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f), strokeWidth = 4.dp); Icon(Icons.Default.Timer, null, tint = AccentYellow.copy(alpha = 0.6f), modifier = Modifier.size(24.dp)) }; Spacer(Modifier.height(8.dp)); Text("$completedPomodorosToday", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)); Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Odak", "Focus"), fontSize = 10.sp, color = Color.Gray) }; Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) { Box(contentAlignment = Alignment.Center) { CircularProgressIndicator(progress = { completionRate }, modifier = Modifier.size(60.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), strokeWidth = 4.dp, trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)); Text("${(completionRate * 100).toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)) }; Spacer(Modifier.height(8.dp)); Text("$doneTasks/$totalTasks", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)); Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Görev", "Tasks"), fontSize = 10.sp, color = Color.Gray) }; Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) { Box(contentAlignment = Alignment.Center) { CircularProgressIndicator(progress = { 1f }, modifier = Modifier.size(60.dp), color = AccentRed.copy(alpha = 0.05f), strokeWidth = 4.dp); Icon(Icons.Default.Whatshot, null, tint = AccentRed.copy(alpha = 0.6f), modifier = Modifier.size(24.dp)) }; Spacer(Modifier.height(8.dp)); Text("${vm.userStreak.value}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)); Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Seri", "Streak"), fontSize = 10.sp, color = Color.Gray) } } } }

        Card(modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))) { 
            Column(modifier = Modifier.padding(16.dp)) { 
                Text(text = com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "AÇILAN EŞYALAR", "UNLOCKED ASSETS"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f))
                Spacer(Modifier.height(8.dp))
                
                val otherItems = listOf(
                    "pc_1" to "💻", "plant_1" to "🪴", "glass_office_1" to "🪟", "whiteboard_1" to "📋", 
                    "server_1" to "🖥️", "coffee_1" to "☕", "lamp_1" to "💡",
                    "arcade_1" to "🕹️", "cat_1" to "🐱", "robot_1" to "🤖", "lava_lamp_1" to "🏮", "neon_sign_1" to "✨"
                )

                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    // MASALARI TEK BİR BUTONDA TOPLADIK (SADECE AÇIK OLANLARI GÖSTER)
                    val totalAllowedDesks = (officeLevel * 3).coerceAtMost(12)
                    val activeDesks = (0 until totalAllowedDesks).filter { vm.visibleItems.contains("desk_setup_$it") }.size

                    Box(modifier = Modifier.size(48.dp).background(MaterialTheme.colorScheme.primary.copy(0.1f), RoundedCornerShape(12.dp)).border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "🪑", fontSize = 18.sp)
                            Text(text = "$activeDesks/$totalAllowedDesks", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                        }
                    }

                    otherItems.forEach { (id, emoji) ->
                        val isUnlocked = unlocked.contains(id) || id.startsWith("desk_setup_") || id == "pc_1" || (id == "plant_1" && officeLevel >= 2) || (id == "glass_office_1" && officeLevel >= 3) || (id == "whiteboard_1" && officeLevel >= 4) || (id == "server_1" && officeLevel >= 5) || (id == "coffee_1" && officeLevel >= 6) || (id == "lamp_1" && officeLevel >= 7)
                        if (isUnlocked) { 
                            val isVisibleInScene = vm.visibleItems.contains(id) 
                            Box(modifier = Modifier.size(48.dp).background(if (isVisibleInScene) MaterialTheme.colorScheme.primary.copy(0.1f) else Color.Gray.copy(0.05f), RoundedCornerShape(12.dp)).border(1.dp, if (isVisibleInScene) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else Color.Gray.copy(0.2f), RoundedCornerShape(12.dp)).clickable { val defaultPos = if (id.startsWith("desk_setup_")) Offset(0f, -30f) else Offset(0f, 0f) ; vm.toggleItemVisibility(id, defaultPos) }, contentAlignment = Alignment.Center) { 
                                Text(text = emoji, fontSize = 24.sp, modifier = Modifier.alpha(if (isVisibleInScene) 1f else 0.4f))
                                if (!isVisibleInScene) Icon(Icons.Default.Add, null, tint = Color.Gray, modifier = Modifier.size(12.dp).align(Alignment.TopEnd).padding(2.dp)) 
                                else Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), modifier = Modifier.size(12.dp).align(Alignment.TopEnd).padding(2.dp)) 
                            } 
                        } else { 
                            Surface(shape = RoundedCornerShape(12.dp), color = Color.Gray.copy(alpha = 0.1f), border = BorderStroke(1.dp, Color.Gray.copy(0.3f)), modifier = Modifier.size(48.dp)) { 
                                Box(contentAlignment = Alignment.Center) { Text(text = "🔒", fontSize = 18.sp) } 
                            } 
                        }
                    }
                }
            }
        }
        Card(modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))) { Column(modifier = Modifier.padding(16.dp)) { Text(text = com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "OFİS YÜKSELTMELERİ", "OFFICE UPGRADES") ?: com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "OFİS YÜKSELTMELERİ", "OFFICE UPGRADES"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)); Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Column { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Maliyet", "Cost"), fontSize = 12.sp, color = Color.Gray); Text("$upgradeCost 🪙", fontWeight = FontWeight.Bold, color = AccentYellow.copy(alpha = 0.9f)) }; Button(onClick = { if (coins >= upgradeCost) vm.upgradeOffice() }, colors = ButtonDefaults.buttonColors(containerColor = if (coins >= upgradeCost) MaterialTheme.colorScheme.primary.copy(alpha = 0.8f) else Color.Gray.copy(alpha = 0.5f))) { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "YÜKSELT", "UPGRADE") ?: com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "YÜKSELT", "UPGRADE"), color = Color.Black) } } } }
        Card(modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))) { Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceEvenly) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("$deskCount", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 18.sp); Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Masa", "Desks"), fontSize = 11.sp, color = Color.Gray) }; Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("$employeeCount", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 18.sp); Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Çalışan", "Staff"), fontSize = 11.sp, color = Color.Gray) }; Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("$officeLevel", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 18.sp); Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Seviye", "Level"), fontSize = 11.sp, color = Color.Gray) }; Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("$coins", fontWeight = FontWeight.Bold, color = AccentYellow, fontSize = 18.sp); Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Coin", "Coins"), fontSize = 11.sp, color = Color.Gray) } } }
        Button(onClick = onShowLiveSession, modifier = Modifier.fillMaxWidth().height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "AKTİF OTURUMA KATIL", "JOIN ACTIVE SESSION"), color = Color.Black, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) }; Spacer(Modifier.height(32.dp))
    }

    vm.workerDetails.value?.let { worker ->
        WorkerDetailDialog(
            vm = vm,
            worker = worker,
            currentLangCode = currentLangCode,
            onPeerClick = onPeerClick
        ) {
            vm.workerDetails.value = null
        }
    }
}


@Composable
fun MonotaskingDialog(vm: TaskViewModel, isEnglish: Boolean) {
    val task = vm.monotask.value ?: return
    androidx.compose.ui.window.Dialog(
        onDismissRequest = { vm.isMonotasking.value = false },
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "TEK GÖREV MODU", "MONOTASKING MODE"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 2.sp
                )

                Spacer(Modifier.height(48.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        if (task.notes.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(text = task.notes, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                        }
                    }
                }

                Spacer(Modifier.height(64.dp))

                Button(
                    onClick = { vm.toggleTask(task) ; vm.isMonotasking.value = false },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !task.isCompleted
                ) {
                    Icon(Icons.Default.Check, null)
                    Spacer(Modifier.width(8.dp))
                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "GÖREVİ TAMAMLA", "COMPLETE TASK"), fontWeight = FontWeight.Bold)
                }

                TextButton(
                    onClick = { vm.isMonotasking.value = false },
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "ÇIK", "EXIT"), color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun DailyBriefingDialog(vm: TaskViewModel, isEnglish: Boolean) {
    AlertDialog(
        onDismissRequest = { vm.showDailyBriefing.value = false },
        shape = RoundedCornerShape(12.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.WbSunny, null, tint = AccentYellow)
                Spacer(Modifier.width(8.dp))
                Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Sabah Brifingi", "Morning Briefing"))
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                if (vm.isBriefingLoading.value) {
                    CircularProgressIndicator(modifier = Modifier.size(40.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "YimeBot gününü analiz ediyor...", "YimeBot is analyzing your day..."), fontSize = 12.sp, color = Color.Gray)
                } else {
                    Text(
                        text = vm.dailyBriefingText.value ?: "",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 20.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { vm.showDailyBriefing.value = false }) {
                Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "BAŞLAYALIM!", "LET'S WORK!"))
            }
        }
    )
}

@Composable
fun DecisionSpinnerDialog(vm: TaskViewModel, isEnglish: Boolean) {
    val taskList by vm.tasks.collectAsState(initial = emptyList())
    val rotation = remember { Animatable(0f) }
    val resultTask = vm.spinnerResult.value
    val resultAction = vm.spinnerAction.value
    val isActive = vm.isDecisionSpinnerActive.value

    // Çarkın duracağı rastgele açıyı ViewModel üzerinden veya tıklama anında yönetmeliyiz
    // Senkronizasyon için tıklama anındaki randomDegrees'i kullanacağız
    LaunchedEffect(isActive) {
        if (isActive) {
            // ViewModel'deki bekleme süresiyle uyumlu (3.2s)
            val actionPhrasesCount = 8
            val segmentAngle = 360f / actionPhrasesCount

            // ViewModel'deki finalIndex'e karşılık gelen açıyı hesapla
            val actionPhrases = if (isEnglish) {
                listOf("DO IT NOW!", "POSTPONE", "5 MIN BREAK", "FOCUS!", "DEEP WORK", "QUICK WIN", "SKIP IT", "JUST START")
            } else {
                listOf("ŞİMDİ YAP!", "ERTELE", "5 DK MOLA", "ODAKLAN!", "DERİN ÇALIŞ", "HIZLI BİTİR", "PAS GEÇ", "SADECE BAŞLA")
            }
            val targetIdx = actionPhrases.indexOf(resultAction)

            // pointerPos = 270. finalIndex = (270 - finalDegrees) / segmentAngle
            // finalDegrees = 270 - (targetIdx * segmentAngle) - (segmentAngle/2)
            val targetAngle = (270f - (targetIdx * segmentAngle) - (segmentAngle / 2f) + 360f) % 360f

            rotation.animateTo(
                targetValue = rotation.value + 1440f + targetAngle,
                animationSpec = tween(durationMillis = 3000, easing = FastOutSlowInEasing)
            )
        } else if (resultAction == null) {
            rotation.snapTo(0f)
        }
    }

    AlertDialog(
        onDismissRequest = { vm.spinnerResult.value = null ; vm.spinnerAction.value = null },
        title = { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Karar Çarkı", "Decision Spinner"), color = AccentYellow, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
        shape = RoundedCornerShape(12.dp),
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Kaderin bir sonraki görevini seçmesine izin ver!", "Let the fate decide your next task!"),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(24.dp))

                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(200.dp)) {
                    // THE WHEEL
                    val activeTasks = taskList.filter { !it.isCompleted }
                    Canvas(modifier = Modifier.fillMaxSize().graphicsLayer { rotationZ = rotation.value }) {
                        val canvasSize = size.minDimension
                        val center = Offset(size.width / 2, size.height / 2)
                        val radius = canvasSize / 2

                        val segmentCount = 8
                        val sweepAngle = 360f / segmentCount
                        val colors = listOf(
                            Color(0xFFE91E63), Color(0xFF9C27B0), Color(0xFF673AB7),
                            Color(0xFF3F51B5), Color(0xFF2196F3), Color(0xFF03A9F4),
                            Color(0xFF00BCD4), Color(0xFF009688)
                        )

                        val actionPhrases = if (isEnglish) {
                            listOf("DO IT NOW!", "POSTPONE", "5 MIN BREAK", "FOCUS!", "DEEP WORK", "QUICK WIN", "SKIP IT", "JUST START")
                        } else {
                            listOf("ŞİMDİ YAP!", "ERTELE", "5 DK MOLA", "ODAKLAN!", "DERİN ÇALIŞ", "HIZLI BİTİR", "PAS GEÇ", "SADECE BAŞLA")
                        }

                        for (i in 0 until segmentCount) {
                            val startAngle = i * sweepAngle
                            drawArc(
                                color = colors[i % colors.size],
                                startAngle = startAngle,
                                sweepAngle = sweepAngle,
                                useCenter = true,
                                size = Size(canvasSize, canvasSize),
                                topLeft = Offset((size.width - canvasSize) / 2, (size.height - canvasSize) / 2)
                            )

                            // Yazı çizme mantığı (Eylem cümleleri)
                            val phrase = actionPhrases[i % actionPhrases.size]
                            val angleRad = Math.toRadians((startAngle + sweepAngle / 2).toDouble())
                            val textRadius = radius * 0.65f
                            val x = center.x + Math.cos(angleRad).toFloat() * textRadius
                            val y = center.y + Math.sin(angleRad).toFloat() * textRadius

                            drawContext.canvas.nativeCanvas.apply {
                                save()
                                translate(x, y)
                                rotate(startAngle + sweepAngle / 2 + 90f)
                                val paint = android.graphics.Paint().apply {
                                    color = android.graphics.Color.WHITE
                                    textSize = 22f // Daha okunaklı boyut
                                    textAlign = android.graphics.Paint.Align.CENTER
                                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                                    isAntiAlias = true
                                }
                                drawText(phrase, 0f, 0f, paint)
                                restore()
                            }
                        }

                        // Wheel border
                        drawCircle(
                            color = Color.White.copy(alpha = 0.2f),
                            radius = radius,
                            center = center,
                            style = Stroke(width = 4.dp.toPx())
                        )
                    }

                    // Center point
                    Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(12.dp), border = BorderStroke(2.dp, Color.Black)) {}

                    // Pointer (Fixed at top)
                    Icon(
                        Icons.Default.ArrowDropDown,
                        null,
                        tint = AccentYellow,
                        modifier = Modifier.size(48.dp).align(Alignment.TopCenter).offset(y = (-20).dp)
                    )
                }

                Spacer(Modifier.height(24.dp))

                AnimatedVisibility(visible = !isActive && resultTask != null) {
                    Card(
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            if (resultAction != null) {
                                Text(
                                    text = resultAction,
                                    color = AccentYellow,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                            Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "GÖREV:", "FOR TASK:"), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Text(resultTask?.title ?: "", fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { vm.spinnerResult.value = null ; vm.spinnerAction.value = null },
                enabled = !isActive,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "HADİ BAŞLAYALIM!", "LET'S GO!"), color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun TomorrowPlanningDialog(vm: TaskViewModel, isEnglish: Boolean, onDismiss: () -> Unit) {
    val allTasks by vm.allTasks.collectAsState(initial = emptyList())
    val selectedDate by vm.selectedDate.collectAsState()
    val context = LocalContext.current

    val targetCal = Calendar.getInstance().apply { timeInMillis = selectedDate }
    val targetDateStr = SimpleDateFormat("dd MMMM", com.focuspath.app.util.AppLanguage.locale(vm.languageCode.value)).format(targetCal.time).uppercase()
    val dayNameStr = SimpleDateFormat("EEEE", com.focuspath.app.util.AppLanguage.locale(vm.languageCode.value)).format(targetCal.time).uppercase()

    val targetTasks = allTasks.filter { isSameDay(it.dueDate, selectedDate) }
    var newTaskTitle by remember { mutableStateOf("") }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .clip(RoundedCornerShape(28.dp))
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(28.dp)),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 12.dp
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                // HEADER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Event, 
                                null, 
                                tint = MaterialTheme.colorScheme.primary, 
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "GÜNLÜK PLAN", "DAILY PLAN"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.5.sp
                            )
                        }
                        Text(
                            text = targetDateStr,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = dayNameStr,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.background(Color.Gray.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(Icons.Default.Close, null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                    }
                }

                Spacer(Modifier.height(20.dp))

                // TASK LIST
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 100.dp, max = 300.dp),
                    color = Color.Black.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
                ) {
                    if (targetTasks.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.Inbox, null, modifier = Modifier.size(40.dp), tint = Color.Gray.copy(alpha = 0.2f))
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Henüz bir plan yok.", "No plans yet."),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(targetTasks, key = { it.id }) { task ->
                                Surface(
                                    modifier = Modifier.animateItem(),
                                    color = if (task.isCompleted) Color.Gray.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(0.5.dp, if (task.isCompleted) Color.Transparent else Color.Gray.copy(alpha = 0.2f))
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.Circle,
                                            contentDescription = null,
                                            tint = if (task.isCompleted) TerminalGreen else MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Text(
                                            text = task.title,
                                            modifier = Modifier.weight(1f),
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                                color = if (task.isCompleted) Color.Gray else MaterialTheme.colorScheme.onSurface
                                            )
                                        )
                                        IconButton(
                                            onClick = { vm.deleteTask(task) }, 
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Default.DeleteOutline, null, tint = AccentRed.copy(alpha = 0.4f), modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // QUICK ADD AREA
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "HIZLI EKLE", "QUICK ADD"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "KOMUT", "COMMAND"),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        fontSize = 8.sp
                    )
                }

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = newTaskTitle,
                    onValueChange = { newTaskTitle = it },
                    placeholder = { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "Ne yapılması gerekiyor?", "What needs to be done?"), color = Color.Gray, fontSize = 14.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Gray.copy(alpha = 0.3f),
                        cursorColor = MaterialTheme.colorScheme.primary
                    ),
                    leadingIcon = {
                        Text(">", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 12.dp))
                    },
                    trailingIcon = {
                        if (newTaskTitle.isNotBlank()) {
                            IconButton(
                                onClick = {
                                    val taskId = System.currentTimeMillis()
                                    vm.addTask(newTaskTitle, "", "Genel", 1, selectedDate)

                                    val reminderCal = Calendar.getInstance().apply {
                                        timeInMillis = selectedDate
                                        set(Calendar.HOUR_OF_DAY, 9)
                                        set(Calendar.MINUTE, 0)
                                        set(Calendar.SECOND, 0)
                                    }
                                    
                                    // Eğer seçilen saat geçmişse, 10 dakika sonraya kur (Bugün için)
                                    val finalTriggerTime = if (reminderCal.timeInMillis <= System.currentTimeMillis()) {
                                        System.currentTimeMillis() + (10 * 60 * 1000L) 
                                    } else {
                                        reminderCal.timeInMillis
                                    }
                                    
                                    // ID çakışmasını önlemek için güvenli bir integer oluştur
                                    val safeId = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
                                    setTaskAlarm(context, newTaskTitle, safeId, finalTriggerTime)
                                    
                                    newTaskTitle = ""
                                },
                                modifier = Modifier.padding(end = 4.dp)
                            ) {
                                Icon(Icons.Default.AddCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        if (newTaskTitle.isNotBlank()) {
                            val taskId = System.currentTimeMillis()
                            vm.addTask(newTaskTitle, "", "Genel", 1, selectedDate)

                            val reminderCal = Calendar.getInstance().apply {
                                timeInMillis = selectedDate
                                set(Calendar.HOUR_OF_DAY, 9)
                                set(Calendar.MINUTE, 0)
                                set(Calendar.SECOND, 0)
                            }
                            
                            val finalTriggerTime = if (reminderCal.timeInMillis <= System.currentTimeMillis()) {
                                System.currentTimeMillis() + (10 * 60 * 1000L)
                            } else {
                                reminderCal.timeInMillis
                            }

                            val safeId = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
                            setTaskAlarm(context, newTaskTitle, safeId, finalTriggerTime)
                            
                            newTaskTitle = ""
                        }
                    })
                )

                Spacer(Modifier.height(28.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "TAMAM", "DONE"), fontWeight = FontWeight.Black, color = Color.Black, letterSpacing = 1.sp)
                }
            }
        }
    }
}

private fun setTaskAlarm(context: Context, title: String, id: Int, triggerTime: Long) {
    val intent = Intent(context, ReminderReceiver::class.java).apply { 
        putExtra("task_title", title) 
    }
    // FLAG_MUTABLE ekledik çünkü bazı Android sürümlerinde Intent ekstraları için gerekli olabiliyor
    val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    } else {
        PendingIntent.FLAG_UPDATE_CURRENT
    }
    
    val pendingIntent = PendingIntent.getBroadcast(context, id, intent, flags)
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
        }
    } catch (e: Exception) {
        // Herhangi bir hata durumunda en temel yöntemle kurmaya çalış
        alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
    }
}


@Composable
fun TaskSlicerDialog(vm: TaskViewModel, isEnglish: Boolean) {
    AlertDialog(
        onDismissRequest = { vm.slicedTasks.clear() },
        shape = RoundedCornerShape(12.dp),
        title = { Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "AI Görev Parçalayıcı", "AI Task Slicer"), color = MaterialTheme.colorScheme.primary) },
        text = {
            Column {
                if (vm.isSlicingTask.value) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Text(com.focuspath.app.util.AppLanguage.tt(vm.languageCode.value, "DEHB dostu adımlara bölünüyor...", "Slicing with ADHD brain in mind..."), fontSize = 10.sp)
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                        items(vm.slicedTasks) { step ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                                Icon(Icons.Default.SubdirectoryArrowRight, null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                                Spacer(Modifier.width(8.dp))
                                Text(step, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { vm.slicedTasks.clear() }) { Text("OK") }
        }
    )
}

private fun isSameMonth(millis1: Long, millis2: Long): Boolean {
    val cal1 = Calendar.getInstance().apply { timeInMillis = millis1 }
    val cal2 = Calendar.getInstance().apply { timeInMillis = millis2 }
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) && cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH)
}

private fun isSameDay(millis1: Long, millis2: Long): Boolean {
    val cal1 = Calendar.getInstance().apply { timeInMillis = millis1 }
    val cal2 = Calendar.getInstance().apply { timeInMillis = millis2 }
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) && cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)

    }

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeTabFull(vm: TaskViewModel, allTasks: List<TaskEntity>, lang: Map<String, String>, currentLangCode: String, totalFocusMinutes: Int, completedSessions: Int, interruptedSessions: Int, onTabChange: (Int) -> Unit) {
    val context = LocalContext.current
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val leaderboard by vm.leaderboard.collectAsState()
    
    fun st(tr: String, en: String, es: String = en): String {
        com.focuspath.app.util.AppStrings.tByEn(currentLangCode, en)?.let { return it }
        return when (currentLangCode) {
            "en" -> en
            "es" -> es
            "tr" -> tr
            else -> en
        }
    }
    val isEnglish = currentLangCode != "tr"

    val onlineCount by remember { derivedStateOf { leaderboard.count { it.isFocusing } } }
    val top3 by remember { derivedStateOf { leaderboard.take(3) } }
    
    val totalCoins = vm.userCoins.value
    val totalXp = vm.userXp.value
    var showLofiFocusDialog by remember { mutableStateOf(false) }
    
    // Bugünün başlangıcını bul (00:00:00)
    val startOfToday = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    val upcomingTasks by remember(allTasks, startOfToday) {
        derivedStateOf {
            allTasks.filter { !it.isCompleted && it.dueDate >= startOfToday && it.parentId == 0L }.sortedBy { it.dueDate }
        }
    }

    val flingBehavior = ScrollableDefaults.flingBehavior()
    val itemAnimationSpec = remember {
        spring<IntOffset>(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        flingBehavior = flingBehavior
    ) {
        item(key = "home_header", contentType = "header") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = TerminalGreen.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, TerminalGreen.copy(alpha = 0.5f))
                ) {
                    Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(6.dp).background(TerminalGreen, CircleShape))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = st("$onlineCount AKTİF", "$onlineCount ONLINE", "$onlineCount EN LÍNEA"),
                            style = MaterialTheme.typography.labelSmall,
                            color = TerminalGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // DAILY CHALLENGE CARD
        val yesterdayMins = vm.yesterdayFocusMins.intValue
        val targetMins = vm.todayChallengeTarget.intValue
        if (yesterdayMins > 0) {
            item(key = "daily_challenge", contentType = "challenge") {
                Card(
                    modifier = Modifier.fillMaxWidth().animateItemPlacement(itemAnimationSpec),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = AccentYellow.copy(alpha = 0.05f)),
                    border = BorderStroke(1.dp, AccentYellow.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🎯", fontSize = 24.sp)
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(
                                text = st("GÜNLÜK MEYDAN OKUMA", "DAILY CHALLENGE", "DESAFÍO DIARIO"),
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentYellow,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = st(
                                    "Dün $yesterdayMins dakika odaklandın. Bugün $targetMins dakikayı geçebilir miyiz?",
                                    "Yesterday you focused for $yesterdayMins min. Can we beat $targetMins min today?",
                                    "Ayer te enfocaste por $yesterdayMins min. ¿Podemos superar $targetMins min hoy?"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        item(key = "home_radio", contentType = "radio") {
            val currentStation by vm.currentRadioStation
            val isRadioPlaying by vm.isRadioPlaying
            val isRadioLoading by vm.isRadioLoading

            Card(
                modifier = Modifier.fillMaxWidth().animateItemPlacement(itemAnimationSpec),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = st("📻 ODAK RADYOSU", "📻 FOCUS RADIO", "📻 RADIO DE ENFOQUE"),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                        if (currentStation != null) {
                            TextButton(onClick = { vm.stopRadio() }, contentPadding = PaddingValues(0.dp)) {
                                Text(st("DURDUR", "STOP", "DETENER"), color = AccentRed, fontSize = 10.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        vm.radioStations.forEach { station ->
                            val isSelected = currentStation == station
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if(isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.28f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
                                    .border(if (isSelected) 1.5.dp else 1.dp, MaterialTheme.colorScheme.primary.copy(alpha = if (isSelected) 0.9f else 0.35f), RoundedCornerShape(8.dp))
                                    .clickable { vm.toggleRadio(station) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected && isRadioLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Text(
                                        text = station.icon, 
                                        fontSize = 18.sp, 
                                        modifier = Modifier.alpha(if(isSelected) 1f else 0.9f)
                                    )
                                }
                            }
                        }
                    }
                    if (currentStation != null) {
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            IconButton(onClick = { vm.previousRadioStation() }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.SkipPrevious, null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                            }
                            
                            Spacer(Modifier.width(16.dp))
                            
                            Surface(
                                onClick = { vm.pauseResumeRadio() },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isRadioLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    } else {
                                        Icon(
                                            if (isRadioPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.width(16.dp))

                            IconButton(onClick = { vm.nextRadioStation() }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.SkipNext, null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                            }
                        }
                        
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "${st("Çalıyor", "Playing", "Reproduciendo")}: ${currentStation?.name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.fillMaxWidth().basicMarquee(),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        if (!vm.isPremium.value) {
            item(key = "home_rewarded", contentType = "rewarded") {
                val rewardContext = LocalContext.current
                val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                val prefsAd = rewardContext.getSharedPreferences("focuspath_prefs", Context.MODE_PRIVATE)
                var watched by remember { mutableStateOf(prefsAd.getString("LAST_REWARDED_WATCH_DATE", "") == todayStr) }
                if (!watched) {
                    Card(
                        onClick = {
                            (rewardContext as? android.app.Activity)?.let { act ->
                                com.focuspath.app.ui.components.AdMobRewardedManager.showAd(act, placement = "home_reward", screenName = "home") {
                                    vm.addXp(20)
                                    vm.addCoins(50)
                                    prefsAd.edit().putString("LAST_REWARDED_WATCH_DATE", todayStr).apply()
                                    watched = true
                                    Toast.makeText(rewardContext, st("Başarılı! +50 coin ve +20 XP eklendi.", "Success! +50 coins and +20 XP added.", "¡Éxito! +50 monedas y +20 XP añadidos."), Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().animateItemPlacement(itemAnimationSpec),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = AccentYellow.copy(alpha = 0.08f)),
                        border = BorderStroke(1.dp, AccentYellow.copy(alpha = 0.35f))
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("🎬", fontSize = 24.sp)
                            Spacer(Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(st("GÜNLÜK ÖDÜL", "DAILY REWARD", "RECOMPENSA DIARIA"), style = MaterialTheme.typography.labelSmall, color = AccentYellow, fontWeight = FontWeight.Bold)
                                Text(st("Kısa bir video izle, +50 coin ve +20 XP kazan.", "Watch a short video, earn +50 coins and +20 XP.", "Mira un video corto y gana +50 monedas y +20 XP."), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                            }
                            Icon(Icons.Default.PlayCircle, null, tint = AccentYellow)
                        }
                    }
                }
            }
        }

        item(key = "home_dopamenu", contentType = "dopamenu") {
            Card(
                onClick = { vm.showDopamineMenu.value = true },
                modifier = Modifier.fillMaxWidth().animateItemPlacement(itemAnimationSpec),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("☕", fontSize = 24.sp)
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = st("DOPAMİN MENÜSÜ", "DOPAMINE MENU", "MENÚ DE DOPAMINA"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = st("Molaya mı ihtiyacın var? Sağlıklı bir aktivite seç.", "Need a break? Choose a healthy activity.", "¿Necesitas un descanso? Elige una actividad saludable."),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item(key = "home_leaderboard", contentType = "leaderboard") {
            Card(
                modifier = Modifier.fillMaxWidth().animateItemPlacement(itemAnimationSpec),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    var lbTabState by remember { mutableIntStateOf(0) }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(st("LİDERLİK TABLOSU", "LEADERBOARD", "TABLA DE CLASIFICACIÓN"), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        Row {
                            TextButton(onClick = { lbTabState = 0 }) {
                                Text(st("OYUNCULAR", "PLAYERS", "JUGADORES"), fontSize = 10.sp, color = if(lbTabState == 0) MaterialTheme.colorScheme.primary else Color.Gray)
                            }
                        }
                    }
                    
                    Spacer(Modifier.height(12.dp))
                    
                    if (lbTabState == 0) {
                        // OYUNCULAR (TOP 3)
                        if (vm.isLeaderboardLoading.value && top3.isEmpty()) {
                            Text(st("Oyuncular yükleniyor...", "Loading players...", "Cargando jugadores..."), fontSize = 12.sp, color = Color.Gray)
                        } else if (top3.isEmpty()) {
                            Text(st("Henüz oyuncu yok.", "No data found.", "No hay datos de jugadores."), fontSize = 12.sp, color = Color.Gray)
                        } else {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                top3.forEachIndexed { index, user ->
                                    val isMe = vm.userEmail.value.isNotBlank() && user.email.equals(vm.userEmail.value, ignoreCase = true)
                                    val displayPhoto = if (isMe) vm.userPhotoUrl.value else user.photoUrl
                                    
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(contentAlignment = Alignment.Center) {
                                            ProfileImage(
                                                photoUrl = displayPhoto,
                                                name = user.name,
                                                email = user.email,
                                                size = 48.dp,
                                                border = BorderStroke(
                                                    width = 2.dp,
                                                    color = when(index) {
                                                        0 -> Color(0xFFFFD700) // Gold
                                                        1 -> Color(0xFFC0C0C0) // Silver
                                                        else -> Color(0xFFCD7F32) // Bronze
                                                    }
                                                )
                                            )
                                            if (user.isFocusing) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(10.dp)
                                                        .align(Alignment.BottomEnd)
                                                        .background(TerminalGreen, CircleShape)
                                                        .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = user.name.split(" ").firstOrNull() ?: "User",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${user.score} XP",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 8.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // TAKIMLAR (TOP 3)
                        val teamLb by vm.teamLeaderboard.collectAsState()
                        val top3Teams = teamLb.take(3)
                        
                        if (top3Teams.isEmpty()) {
                            Text(st("Henüz takım bulunamadı.", "No teams found.", "No se encontraron equipos."), fontSize = 12.sp, color = Color.Gray)
                        } else {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                top3Teams.forEachIndexed { index, team ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Surface(
                                            modifier = Modifier.size(48.dp),
                                            shape = CircleShape,
                                            color = Color.Black.copy(alpha = 0.4f),
                                            border = BorderStroke(
                                                width = 2.dp,
                                                color = when(index) {
                                                    0 -> Color(0xFFFFD700) 
                                                    1 -> Color(0xFFC0C0C0) 
                                                    else -> Color(0xFFCD7F32) 
                                                }
                                            )
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(team.name.take(1).uppercase(), fontWeight = FontWeight.Black, color = Color.White)
                                            }
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = team.name.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${team.totalTeamXp} XP",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 8.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "home_rewards", contentType = "rewards") {
            Card(
                modifier = Modifier.fillMaxWidth().animateItemPlacement(itemAnimationSpec),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(st("ÖDÜLLER VE İLERLEME", "REWARDS & PROGRESS", "RECOMPENSAS Y PROGRESO"), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text("🪙", fontSize = 24.sp)
                            Text("$totalCoins", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(st("Coin", "Coins", "Monedas"), fontSize = 10.sp, color = Color.Gray)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text("⭐", fontSize = 24.sp)
                            Text("${com.focuspath.app.util.FocusRank.getTitle(totalXp.toLong(), currentLangCode)} / $totalXp", fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(st("Unvan / XP", "Title / XP", "Título / XP"), fontSize = 10.sp, color = Color.Gray)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text("🔥", fontSize = 24.sp)
                            Text("${vm.userStreak.value}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(st("Seri", "Streak", "Racha"), fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }

        item(key = "home_sessions", contentType = "sessions") {
            Card(
                modifier = Modifier.fillMaxWidth().animateItemPlacement(itemAnimationSpec),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(st("ODAKLANMA SEANSLARI (BUGÜN)", "FOCUS SESSIONS (TODAY)", "SESIONES DE ENFOQUE (HOY)"), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(color = TerminalGreen.copy(0.1f), shape = RoundedCornerShape(12.dp)) {
                                Text("$completedSessions", modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), color = TerminalGreen, fontWeight = FontWeight.Black, fontSize = 20.sp)
                            }
                            Text(st("TAMAMLANAN", "COMPLETED", "COMPLETADAS"), fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(color = AccentRed.copy(0.1f), shape = RoundedCornerShape(12.dp)) {
                                Text("$interruptedSessions", modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), color = AccentRed, fontWeight = FontWeight.Black, fontSize = 20.sp)
                            }
                            Text(st("YARIM KALAN", "INTERRUPTED", "INTERRUMPIDAS"), fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                    
                    if (interruptedSessions > 0) {
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = st("Yarım kalan seansların var.", "You have interrupted sessions.", "Tienes sesiones interrumpidas."),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { 
                                    vm.startRecoverySession(context)
                                    onTabChange(3) // Takvim/Timer tabına at
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text(
                                    st("TELAFİ ET", "RECOVER", "RECUPERAR"), 
                                    color = MaterialTheme.colorScheme.primary, 
                                    fontSize = 10.sp, 
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "home_reminders", contentType = "reminders") {
            Card(
                modifier = Modifier.fillMaxWidth().animateItemPlacement(itemAnimationSpec),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(st("HATIRLATMALAR VE SIRADAKİLER", "REMINDERS & UPCOMING", "RECORDATORIOS Y PRÓXIMOS"), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        Icon(Icons.Default.Notifications, null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                    }
                    Spacer(Modifier.height(12.dp))
                    
                    if (upcomingTasks.isEmpty()) {
                        Text(st("Yaklaşan hatırlatıcı yok.", "No upcoming reminders.", "No hay recordatorios próximos."), color = Color.Gray, fontSize = 12.sp)
                    } else {
                        upcomingTasks.take(5).forEach { task ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).background(if(task.priority == 2) AccentRed else MaterialTheme.colorScheme.primary, CircleShape))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        task.title, 
                                        fontWeight = FontWeight.Bold, 
                                        fontSize = 13.sp,
                                        modifier = Modifier.basicMarquee(),
                                        maxLines = 1
                                    )
                                    val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(task.dueDate))
                                    Text(timeStr, fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "home_motivation", contentType = "motivation") {
            val homeQuotes = listOf(
                com.focuspath.app.util.AppStrings.get(currentLangCode, "homeQuote1"),
                com.focuspath.app.util.AppStrings.get(currentLangCode, "homeQuote2"),
                com.focuspath.app.util.AppStrings.get(currentLangCode, "homeQuote3"),
                com.focuspath.app.util.AppStrings.get(currentLangCode, "homeQuote4"),
                com.focuspath.app.util.AppStrings.get(currentLangCode, "homeQuote5")
            )

            val hourIndex = Calendar.getInstance().get(Calendar.HOUR_OF_DAY) % homeQuotes.size
            val currentQuoteText = homeQuotes[hourIndex]

            Card(
                modifier = Modifier.fillMaxWidth().animateItemPlacement(itemAnimationSpec),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = st("GÜNLÜK MOTİVASYON", "DAILY MOTIVATION", "MOTIVACIÓN DIARIA"),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    AsyncImage(
                        model = com.focuspath.app.R.drawable.ancient_library,
                        contentDescription = "Focus Motivation",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = currentQuoteText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        fontWeight = FontWeight.Bold,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
            }
        }
        item(key = "home_spacer", contentType = "spacer") { Spacer(Modifier.height(80.dp).animateItemPlacement(itemAnimationSpec)) }
    }

    if (showLofiFocusDialog) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showLofiFocusDialog = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            com.focuspath.app.ui.screens.games.LofiFocusDialog(vm, isEnglish) { showLofiFocusDialog = false }
        }
    }
}





