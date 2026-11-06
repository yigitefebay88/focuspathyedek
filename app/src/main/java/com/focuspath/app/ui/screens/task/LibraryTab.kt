package com.focuspath.app.ui.screens.task

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.focuspath.app.core.data.local.BookEntity
import com.focuspath.app.ui.components.BouncyScaleButton
import com.focuspath.app.ui.theme.AccentRed
import com.focuspath.app.ui.viewmodel.InternetBookResult
import com.focuspath.app.ui.viewmodel.TaskViewModel
import kotlinx.coroutines.Dispatchers
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookCard(
    book: BookEntity,
    isEnglish: Boolean,
    lang: Map<String, String>,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    matchedInContent: Boolean = false
) {
    val typeIcon = when (book.fileType) {
        "PDF" -> Icons.Default.PictureAsPdf
        "EPUB" -> Icons.Default.AutoStories
        "TXT" -> Icons.Default.Description
        else -> Icons.Default.Article
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(typeIcon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                    Text(
                        book.fileType,
                        fontSize = 9.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                    if (matchedInContent) {
                        Spacer(Modifier.width(4.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                if (isEnglish) "📖 content" else "📖 içerik",
                                fontSize = 8.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                book.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (book.author.isNotBlank()) {
                Text(
                    book.author,
                    fontSize = 10.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (book.totalPages > 0) {
                Spacer(Modifier.height(4.dp))
                val progress = if (book.totalPages > 0) book.currentPage.toFloat() / book.totalPages else 0f
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(3.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                )
                Text(
                    "${book.currentPage}/${book.totalPages}",
                    fontSize = 9.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailDialog(
    book: BookEntity,
    vm: TaskViewModel,
    lang: Map<String, String>,
    isEnglish: Boolean,
    onDismiss: () -> Unit,
    onRead: () -> Unit
) {
    val isResearching by vm.isResearching
    val summary by vm.currentBookSummary
    var showAskSection by remember { mutableStateOf(false) }
    var question by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth(0.95f)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        lang["bookDetails"] ?: "Kitap Detayları",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))

                Text(book.title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                if (book.author.isNotBlank()) {
                    Text(book.author, fontSize = 12.sp, color = Color.Gray, fontStyle = FontStyle.Italic)
                }
                Spacer(Modifier.height(6.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AssistChip(onClick = {}, label = { Text(book.fileType, fontSize = 10.sp) })
                    if (book.category.isNotBlank()) {
                        AssistChip(onClick = {}, label = { Text(book.category, fontSize = 10.sp) })
                    }
                    if (book.totalPages > 0) {
                        AssistChip(onClick = {}, label = { Text("${book.totalPages} ${if (isEnglish) "pages" else "sayfa"}", fontSize = 10.sp) })
                    }
                }

                if (book.totalPages > 0) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${lang["readingProgress"] ?: "Okuma İlerlemesi"}: ${book.currentPage}/${book.totalPages}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    LinearProgressIndicator(
                        progress = { if (book.totalPages > 0) book.currentPage.toFloat() / book.totalPages else 0f },
                        modifier = Modifier.fillMaxWidth().height(4.dp).padding(top = 2.dp)
                    )
                }

                Spacer(Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BouncyScaleButton(onClick = onRead, modifier = Modifier.weight(1f)) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.MenuBook, null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(lang["readBook"] ?: "Oku", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                    BouncyScaleButton(
                        onClick = { vm.summarizeBook(book, isEnglish) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(lang["aiSummary"] ?: "AI Özeti", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }

                val context = LocalContext.current
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BouncyScaleButton(
                        onClick = { vm.shareBookFile(book, context) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.Share, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(lang["shareBook"] ?: if (isEnglish) "Share" else "Paylaş", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                    BouncyScaleButton(
                        onClick = { vm.printBookFile(book, context) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.Print, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(lang["printBook"] ?: if (isEnglish) "Print" else "Yazdır", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }

                if (isResearching) {
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(lang["typing"] ?: "...", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }

                if (summary.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            summary,
                            modifier = Modifier.padding(10.dp),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                TextButton(onClick = { showAskSection = !showAskSection }) {
                    Icon(Icons.Default.QuestionAnswer, null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(lang["askAboutBook"] ?: "Kitap Hakkında Sor", fontSize = 12.sp)
                }

                if (showAskSection) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = question,
                            onValueChange = { question = it },
                            placeholder = { Text(lang["askQuestion"] ?: "Soru sor...", fontSize = 12.sp, color = Color.Gray) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            keyboardOptions = KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (question.isNotBlank()) vm.askAboutBook(book, question, isEnglish)
                                }
                            )
                        )
                        BouncyScaleButton(
                            onClick = {
                                if (question.isNotBlank()) vm.askAboutBook(book, question, isEnglish)
                            },
                            modifier = Modifier.padding(start = 4.dp)
                        ) {
                            Icon(Icons.Default.Send, null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }

                    val researchResult by vm.researchResult
                    if (researchResult.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                researchResult,
                                modifier = Modifier.padding(10.dp),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { vm.deleteBook(book); onDismiss() }) {
                        Icon(Icons.Default.Delete, null, tint = AccentRed, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(lang["deleteBook"] ?: "Sil", color = AccentRed, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

object PageFlipSoundPlayer {
    private var soundPool: android.media.SoundPool? = null
    private var soundId: Int = 0

    fun play(context: Context) {
        try {
            if (soundPool == null) {
                val attributes = android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                soundPool = android.media.SoundPool.Builder()
                    .setMaxStreams(5)
                    .setAudioAttributes(attributes)
                    .build()
                soundId = soundPool?.load(context.applicationContext, com.focuspath.app.R.raw.page_flip, 1) ?: 0
            }
            if (soundPool != null && soundId != 0) {
                soundPool?.play(soundId, 0.9f, 0.9f, 1, 0, 1f)
            }
        } catch (e: Exception) {
            android.util.Log.e("PageFlipSound", "Error playing sound", e)
        }
    }
}

fun paginateText(text: String, charsPerPage: Int = 1200): List<String> {
    if (text.isBlank()) return listOf("İçerik yüklenemedi.")
    val pages = mutableListOf<String>()
    var currentIndex = 0
    while (currentIndex < text.length) {
        val endIndex = (currentIndex + charsPerPage).coerceAtMost(text.length)
        val breakIndex = if (endIndex < text.length) {
            val spaceIndex = text.lastIndexOf(' ', endIndex)
            val newlineIndex = text.lastIndexOf('\n', endIndex)
            val bestBreak = maxOf(spaceIndex, newlineIndex)
            if (bestBreak > currentIndex + (charsPerPage / 2)) bestBreak else endIndex
        } else {
            endIndex
        }
        val pageText = text.substring(currentIndex, breakIndex).trim()
        if (pageText.isNotBlank()) {
            pages.add(pageText)
        }
        currentIndex = breakIndex
    }
    return if (pages.isEmpty()) listOf(text) else pages
}

@Composable
fun Book3DPageFlipper(
    pageCount: Int,
    currentPage: Int,
    onPageChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    soundEnabled: Boolean = true,
    nightMode: Boolean = false,
    isRtl: Boolean = false,
    bookmarkedPages: Set<Int> = emptySet(),
    pageBitmap: suspend (pageIndex: Int, widthPx: Int, heightPx: Int) -> Bitmap?
) {
    if (pageCount <= 0) return

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pageDensity = LocalDensity.current.density

    val clampedInitial = currentPage.coerceIn(0, (pageCount - 1).coerceAtLeast(0))
    var shownPage by remember { mutableIntStateOf(clampedInitial) }

    var flipActive by remember { mutableStateOf(false) }
    var flipFrom by remember { mutableIntStateOf(0) }
    var flipTo by remember { mutableIntStateOf(0) }
    var flipForward by remember { mutableStateOf(true) }
    var flipManual by remember { mutableStateOf(false) }
    val flipProgress = remember { Animatable(0f) }
    val zoomAnim = remember { Animatable(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var renderTick by remember { mutableIntStateOf(0) }
    val dogEarProgress = remember { Animatable(if (shownPage in bookmarkedPages) 1f else 0f) }

    // Page changed (flip landed): fold state of the new page applies instantly, no animation.
    LaunchedEffect(shownPage) {
        dogEarProgress.snapTo(if (shownPage in bookmarkedPages) 1f else 0f)
    }

    // Ayraç added/removed while standing on this page: fold in / unfold visibly.
    LaunchedEffect(shownPage, bookmarkedPages) {
        dogEarProgress.animateTo(
            if (shownPage in bookmarkedPages) 1f else 0f,
            tween(420, easing = FastOutSlowInEasing)
        )
    }

    val pageCache = remember(pageCount) { mutableMapOf<Int, Bitmap>() }
    val pendingPages = remember(pageCount) { mutableSetOf<Int>() }

    fun requestPage(index: Int): Bitmap? {
        if (index !in 0 until pageCount || canvasSize.width <= 0 || canvasSize.height <= 0) return null
        pageCache[index]?.let { return it }
        if (pendingPages.add(index)) {
            val ss = min(1.5f, 2560f / maxOf(canvasSize.width, canvasSize.height))
            val w = (canvasSize.width * ss).toInt().coerceAtLeast(200)
            val h = (canvasSize.height * ss).toInt().coerceAtLeast(200)
            scope.launch(Dispatchers.IO) {
                val bmp = runCatching { pageBitmap(index, w, h) }.getOrNull()
                if (bmp != null) pageCache[index] = bmp
                pendingPages.remove(index)
                if (pageCache.size > 8) {
                    pageCache.keys.filter { kotlin.math.abs(it - shownPage) > 3 }.forEach { pageCache.remove(it) }
                }
                renderTick++
            }
        }
        return null
    }

    LaunchedEffect(canvasSize) {
        if (canvasSize.width > 0) {
            pageCache.clear()
            pendingPages.clear()
            requestPage(shownPage)
        }
    }

    LaunchedEffect(canvasSize, shownPage, flipActive, flipFrom, flipTo) {
        requestPage(shownPage)
        requestPage(shownPage - 1)
        requestPage(shownPage + 1)
        if (flipActive) {
            requestPage(flipTo)
            requestPage(flipFrom)
        }
    }

    fun notifyChange(page: Int) { if (page != currentPage) onPageChange(page) }

    fun beginFlip(target: Int, forward: Boolean) {
        if (flipActive || target !in 0 until pageCount) return
        flipFrom = shownPage
        flipTo = target
        flipForward = forward
        flipManual = false
        flipActive = true
        if (soundEnabled) PageFlipSoundPlayer.play(context)
        scope.launch {
            flipProgress.snapTo(0f)
            flipProgress.animateTo(1f, tween(620, easing = FastOutSlowInEasing))
            shownPage = target
            flipActive = false
            flipProgress.snapTo(0f)
            notifyChange(target)
        }
    }

    suspend fun settleFlip(complete: Boolean) {
        if (complete) {
            flipProgress.animateTo(1f, tween(200, easing = FastOutSlowInEasing))
            shownPage = flipTo
        } else {
            flipProgress.animateTo(0f, tween(200, easing = FastOutSlowInEasing))
        }
        val finalPage = flipTo
        flipActive = false
        flipManual = false
        flipProgress.snapTo(0f)
        if (complete) notifyChange(finalPage)
    }

    LaunchedEffect(currentPage) {
        if (!flipActive && currentPage != shownPage && currentPage in 0 until pageCount) {
            beginFlip(currentPage, forward = currentPage > shownPage)
        }
    }

    val pageBackground = if (nightMode) Color(0xFF1A1A2E) else Color(0xFF16161A)
    val paperTint = if (nightMode) Color(0xFF2E2E40).copy(alpha = 0.60f) else Color(0xFFFDFBF3).copy(alpha = 0.45f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(pageBackground)
            .pointerInput(pageCount, isRtl) {
                detectTapGestures(
                    onDoubleTap = {
                        scope.launch {
                            if (zoomAnim.value > 1.01f) {
                                panOffset = Offset.Zero
                                zoomAnim.animateTo(1f, tween(250, easing = FastOutSlowInEasing))
                            } else {
                                zoomAnim.animateTo(2.5f, tween(250, easing = FastOutSlowInEasing))
                            }
                        }
                    },
                    onTap = { offset ->
                        if (zoomAnim.value <= 1.01f) {
                            val w = size.width.toFloat()
                            val nextFromRight = offset.x > w * 0.62f
                            val nextFromLeft = offset.x < w * 0.38f
                            if (nextFromRight || nextFromLeft) {
                                val wantNext = nextFromRight != isRtl
                                if (wantNext) beginFlip(shownPage + 1, forward = !isRtl)
                                else beginFlip(shownPage - 1, forward = isRtl)
                            }
                        }
                    }
                )
            }
            .pointerInput(pageCount, isRtl) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    var dragging = false
                    var accumulated = 0f
                    do {
                        val event = awaitPointerEvent()
                        val pressed = event.changes.filter { it.pressed }
                        if (pressed.isEmpty()) break
                        if (pressed.size >= 2) {
                            val z = event.calculateZoom()
                            if (z != 1f) {
                                val newZoom = (zoomAnim.value * z).coerceIn(1f, 4f)
                                scope.launch { zoomAnim.snapTo(newZoom) }
                            }
                            val pan = event.calculatePan()
                            val zx = zoomAnim.value
                            if (zx > 1.01f) {
                                val w = size.width.toFloat() * zx
                                val h = size.height.toFloat() * zx
                                val maxX = ((w - size.width) / 2f).coerceAtLeast(0f)
                                val maxY = ((h - size.height) / 2f).coerceAtLeast(0f)
                                val nx = (panOffset.x + pan.x).coerceIn(-maxX, maxX)
                                val ny = (panOffset.y + pan.y).coerceIn(-maxY, maxY)
                                panOffset = Offset(nx, ny)
                            }
                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                        } else {
                            val change = pressed.first()
                            if (zoomAnim.value > 1.01f) {
                                val dx = change.positionChange().x
                                val dy = change.positionChange().y
                                val w = size.width.toFloat() * zoomAnim.value
                                val h = size.height.toFloat() * zoomAnim.value
                                val maxX = ((w - size.width) / 2f).coerceAtLeast(0f)
                                val maxY = ((h - size.height) / 2f).coerceAtLeast(0f)
                                panOffset = Offset(
                                    (panOffset.x + dx).coerceIn(-maxX, maxX),
                                    (panOffset.y + dy).coerceIn(-maxY, maxY)
                                )
                                if (change.positionChanged()) change.consume()
                            } else {
                                val dx = change.positionChange().x
                                accumulated += dx
                                if (!dragging && kotlin.math.abs(accumulated) > viewConfiguration.touchSlop * 2f) {
                                    dragging = true
                                    val forward = (accumulated < 0f) != isRtl
                                    val target = if (forward) shownPage + 1 else shownPage - 1
                                    if (target in 0 until pageCount) {
                                        flipFrom = shownPage
                                        flipTo = target
                                        flipForward = forward
                                        flipManual = true
                                        flipActive = true
                                        if (soundEnabled) PageFlipSoundPlayer.play(context)
                                        scope.launch { flipProgress.snapTo(0f) }
                                    } else {
                                        dragging = false
                                    }
                                }
                                if (dragging && flipActive && flipManual) {
                                    val delta = (if (flipForward) -dx else dx) / size.width
                                    val next = (flipProgress.value + delta).coerceIn(0f, 1f)
                                    scope.launch { flipProgress.snapTo(next) }
                                    if (change.positionChanged()) change.consume()
                                }
                            }
                        }
                    } while (true)
                    if (dragging && flipActive && flipManual) {
                        val complete = flipProgress.value > 0.35f
                        scope.launch { settleFlip(complete) }
                    }
                }
            }
    ) {
        Canvas(Modifier.fillMaxSize().onSizeChanged { canvasSize = it }) {
            renderTick
            val w = size.width
            val h = size.height
            if (w <= 0 || h <= 0) return@Canvas
            drawRect(color = pageBackground)

            val zoom = zoomAnim.value
            withTransform({
                scale(zoom, zoom, pivot = Offset(w / 2f, h / 2f))
                translate(panOffset.x, panOffset.y)
            }) {
                if (!flipActive) {
                    requestPage(shownPage)?.let { drawPageBitmap(it, w, h) }
                } else {
                    val p = flipProgress.value
                    val dir = if (flipForward) 1f else -1f
                    val fromBmp = requestPage(flipFrom)
                    val toBmp = requestPage(flipTo)

                    toBmp?.let { drawPageBitmap(it, w, h) }

                    if (fromBmp != null) {
                        val s = min(w / fromBmp.width, h / fromBmp.height)
                        val pageLeft = (w - fromBmp.width * s) / 2f
                        val pageTop = (h - fromBmp.height * s) / 2f
                        val pageRight = pageLeft + fromBmp.width * s
                        val pageBottom = pageTop + fromBmp.height * s

                        val lift = kotlin.math.sin(kotlin.math.PI * p).toFloat()
                        val tiltTan = 0.34f * lift
                        val rollW = (6f + 26f * lift) * pageDensity
                        val shadowW = rollW * 1.7f
                        val xMid = if (dir > 0) w - p * w * 1.04f else -w * 0.04f + p * w * 1.08f

                        val n = 96
                        for (i in 0 until n) {
                            val y0 = (i * h / n).toInt()
                            val y1 = ((i + 1) * h / n).toInt()
                            if (y1 <= pageTop || y0 >= pageBottom) continue
                            val yc = (y0 + y1) / 2f
                            val xc = xMid + dir * (yc - h / 2f) * tiltTan
                            val rem = if (dir > 0) pageRight - xc else xc - pageLeft
                            if (rem <= 0f) continue
                            val fy0 = y0.toFloat()
                            val fy1 = y1.toFloat()

                            val un0 = if (dir > 0) pageLeft else xc
                            val un1 = if (dir > 0) xc else pageRight
                            if (un1 > un0) {
                                clipRect(un0, fy0, un1, fy1) { drawPageBitmap(fromBmp, w, h) }
                            }

                            withTransform({
                                translate(2f * xc, 0f)
                                scale(-1f, 1f, pivot = Offset.Zero)
                            }) {
                                val fl0 = if (dir > 0) xc else pageLeft
                                val fl1 = if (dir > 0) pageRight else xc
                                clipRect(fl0, fy0, fl1, fy1) { drawPageBitmap(fromBmp, w, h) }
                            }

                            val flapL = if (dir > 0) 2f * xc - pageRight else xc
                            val flapR = if (dir > 0) xc else 2f * xc - pageLeft
                            if (flapR > flapL) {
                                drawRect(paperTint, Offset(flapL, fy0), Size(flapR - flapL, fy1 - fy0))
                            }
                        }

                        val creaseTopX = xMid + dir * (0f - h / 2f) * tiltTan
                        val creaseBotX = xMid + dir * (h / 2f) * tiltTan
                        val angleDeg = Math.toDegrees(
                            kotlin.math.atan2((creaseBotX - creaseTopX).toDouble(), h.toDouble())
                        ).toFloat()
                        withTransform({
                            translate(xMid, h / 2f)
                            rotate(-angleDeg, pivot = Offset.Zero)
                            scale(dir, 1f, pivot = Offset.Zero)
                        }) {
                            drawRect(
                                Brush.horizontalGradient(
                                    listOf(Color.Black.copy(alpha = 0.28f), Color.Transparent),
                                    startX = 0f, endX = shadowW
                                ),
                                Offset(0f, -h), Size(shadowW, 2f * h)
                            )
                            drawRect(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Black.copy(alpha = 0.10f),
                                        Color.White.copy(alpha = if (nightMode) 0.10f else 0.40f),
                                        Color.White.copy(alpha = if (nightMode) 0.13f else 0.55f),
                                        Color.Black.copy(alpha = 0.34f)
                                    ),
                                    startX = -rollW, endX = 0f
                                ),
                                Offset(-rollW, -h), Size(rollW, 2f * h)
                            )
                        }
                    }
                }

                val cornerBmp = if (!flipActive && dogEarProgress.value > 0f) requestPage(shownPage) else null
                if (cornerBmp != null) {
                    val cs = min(w / cornerBmp.width, h / cornerBmp.height)
                    val cw = cornerBmp.width * cs
                    val ch = cornerBmp.height * cs
                    drawDogEar(
                        progress = dogEarProgress.value,
                        nightMode = nightMode,
                        pageLeft = (w - cw) / 2f,
                        pageTop = (h - ch) / 2f,
                        pageRight = (w - cw) / 2f + cw,
                        isRtl = isRtl
                    )
                }
            }

            if (nightMode) drawRect(Color(0xFF1A1A2E).copy(alpha = 0.72f))
        }

        PageProgressBar(
            fraction = (shownPage + 1f) / pageCount,
            isRtl = isRtl,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp)
        )
        PageProgressBar(
            fraction = (shownPage + 1f) / pageCount,
            isRtl = isRtl,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp)
        )
    }
}
@Composable
private fun PageProgressBar(fraction: Float, isRtl: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth(0.9f)
            .height(3.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(Color.White.copy(alpha = 0.12f))
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction.coerceIn(0.02f, 1f))
                .align(if (isRtl) Alignment.CenterEnd else Alignment.CenterStart)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.primary)
        )
    }
}

private fun DrawScope.drawDogEar(
    progress: Float,
    nightMode: Boolean,
    pageLeft: Float,
    pageTop: Float,
    pageRight: Float,
    isRtl: Boolean
) {
    if (progress <= 0.005f) return
    val pageW = pageRight - pageLeft
    if (pageW <= 0f) return
    val fold = 44.dp.toPx().coerceAtMost(pageW / 5f)
    val f = fold * progress
    val flap = Path().apply { moveTo(-f, 0f); lineTo(0f, f); lineTo(-f, f); close() }
    withTransform({
        if (isRtl) {
            translate(pageLeft, pageTop)
            scale(-1f, 1f, pivot = Offset.Zero)
        } else {
            translate(pageRight, pageTop)
        }
    }) {
        drawPath(
            Path().apply { moveTo(-f, 0f); lineTo(0f, 0f); lineTo(0f, f); close() },
            Color.Black.copy(alpha = if (nightMode) 0.65f else 0.45f)
        )
        drawPath(
            Path().apply { addPath(flap, Offset(-2.dp.toPx(), 2.dp.toPx())) },
            Color.Black.copy(alpha = 0.25f)
        )
        drawPath(
            flap,
            Brush.linearGradient(
                colors = listOf(
                    if (nightMode) Color(0xFF3E3E58) else Color(0xFFFFFBF0),
                    if (nightMode) Color(0xFF2A2A3E) else Color(0xFFDCD4BC)
                ),
                start = Offset(-f * 0.5f, f * 0.5f),
                end = Offset(-f, f)
            )
        )
        drawLine(Color.Black.copy(alpha = 0.22f), Offset(-f, 0f), Offset(0f, f), strokeWidth = 1.2f)
    }
}

/** Rendered PDF pages are cached so page flips are instant (no spinner on every turn). */
private object PdfPageBitmapCache {
    private val cache = object : android.util.LruCache<String, Bitmap>(96 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }
    fun get(key: String): Bitmap? = cache.get(key)
    fun put(key: String, bmp: Bitmap) { cache.put(key, bmp) }
}

/** Rendered text pages (TXT/EPUB) are cached so flips are instant. */
private object TextPageBitmapCache {
    private val cache = object : android.util.LruCache<String, Bitmap>(64 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }
    fun get(key: String): Bitmap? = cache.get(key)
    fun put(key: String, bmp: Bitmap) { cache.put(key, bmp) }
}

suspend fun renderTextPageCached(pageText: String, widthPx: Int, heightPx: Int, density: Float): Bitmap =
    withContext(Dispatchers.IO) {
        val key = "${pageText.length}#${pageText.hashCode()}#$widthPx#$heightPx"
        TextPageBitmapCache.get(key)?.let { return@withContext it }
        val pad = (20 * density).toInt().coerceAtLeast(8)
        val textWidth = (widthPx - 2 * pad).coerceAtLeast(100)
        val textPaint = android.text.TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 15f * density
            color = 0xFF2B2B2B.toInt()
        }
        val layout = android.text.StaticLayout.Builder
            .obtain(pageText, 0, pageText.length, textPaint, textWidth)
            .setLineSpacing(9f * density, 1f)
            .setAlignment(android.text.Layout.Alignment.ALIGN_NORMAL)
            .setIncludePad(true)
            .build()
        val bmp = Bitmap.createBitmap(
            widthPx.coerceIn(200, 2560),
            heightPx.coerceIn(200, 2560),
            Bitmap.Config.ARGB_8888
        )
        val canvas = android.graphics.Canvas(bmp)
        canvas.drawColor(android.graphics.Color.WHITE)
        canvas.save()
        canvas.translate(pad.toFloat(), pad.toFloat())
        layout.draw(canvas)
        canvas.restore()
        TextPageBitmapCache.put(key, bmp)
        bmp
    }

private fun DrawScope.drawPageBitmap(bmp: Bitmap, viewW: Float, viewH: Float) {
    val s = min(viewW / bmp.width, viewH / bmp.height)
    val dw = bmp.width * s
    val dh = bmp.height * s
    val left = (viewW - dw) / 2f
    val top = (viewH - dh) / 2f
    drawImage(
        bmp.asImageBitmap(),
        dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
        dstSize = IntSize(dw.roundToInt(), dh.roundToInt()),
        filterQuality = FilterQuality.Medium
    )
}
private suspend fun renderPdfPageCached(filePath: String, pageIndex: Int, targetWidthPx: Int): Bitmap? =
    withContext(Dispatchers.IO) {
        val key = "$filePath#$pageIndex"
        PdfPageBitmapCache.get(key)?.let { return@withContext it }
        try {
            val pfd = ParcelFileDescriptor.open(java.io.File(filePath), ParcelFileDescriptor.MODE_READ_ONLY)
            PdfRenderer(pfd).use { renderer ->
                if (pageIndex !in 0 until renderer.pageCount) return@withContext null
                renderer.openPage(pageIndex).use { page ->
                    val scale = (targetWidthPx.toFloat() / page.width.coerceAtLeast(1)).coerceIn(1f, 2f)
                    val bmp = Bitmap.createBitmap(
                        (page.width * scale).toInt().coerceAtLeast(1),
                        (page.height * scale).toInt().coerceAtLeast(1),
                        Bitmap.Config.ARGB_8888
                    )
                    bmp.eraseColor(android.graphics.Color.WHITE)
                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    PdfPageBitmapCache.put(key, bmp)
                    bmp
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("PdfReader", "Error rendering page $pageIndex", e)
            null
        }
    }

@Composable
fun BookReaderView(
    book: BookEntity,
    vm: TaskViewModel,
    isEnglish: Boolean,
    onDismiss: () -> Unit
) {
    var currentPage by rememberSaveable { mutableStateOf(book.currentPage) }
    var soundOn by rememberSaveable { mutableStateOf(true) }
    var nightOn by rememberSaveable { mutableStateOf(false) }
    var bookmarks by rememberSaveable { mutableStateOf(book.bookmarks) }
    var showBookmarkList by rememberSaveable { mutableStateOf(false) }
    val bookmarkPages = remember(bookmarks) { bookmarks.split(",").mapNotNull { it.trim().toIntOrNull() }.distinct().sorted() }
    val bookmarkPageSet = remember(bookmarkPages) { bookmarkPages.toSet() }
    val isBookmarked = bookmarkPages.contains(currentPage)
    val isRtl = remember {
        java.util.Locale.getDefault().language in setOf("ar", "he", "iw", "fa", "ur")
    }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.ArrowBack, null)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        book.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (book.author.isNotBlank()) {
                        Text(
                            book.author,
                            fontSize = 11.sp,
                            color = Color.Gray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(onClick = { bookmarks = vm.toggleBookmark(book, currentPage, bookmarks) }) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (isEnglish) "Bookmark" else "Ayraç",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(onClick = { showBookmarkList = true }) {
                    Icon(
                        imageVector = Icons.Default.Bookmarks,
                        contentDescription = if (isEnglish) "Bookmark list" else "Ayraç listesi",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(onClick = { soundOn = !soundOn }) {
                    Icon(
                        imageVector = if (soundOn) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                        contentDescription = if (isEnglish) "Page sound" else "Sayfa sesi",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(onClick = { nightOn = !nightOn }) {
                    Icon(
                        imageVector = if (nightOn) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = if (isEnglish) "Night mode" else "Gece modu",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(onClick = { vm.shareBookFile(book, context) }) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = if (isEnglish) "Share" else "Paylaş",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(onClick = { vm.printBookFile(book, context) }) {
                    Icon(
                        imageVector = Icons.Default.Print,
                        contentDescription = if (isEnglish) "Print" else "Yazdır",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    ) { inner ->
        Box(modifier = Modifier.padding(inner).fillMaxSize()) {
            when (book.fileType.uppercase()) {
                "PDF" -> PdfReaderView(
                    filePath = book.filePath,
                    currentPage = currentPage,
                    soundEnabled = soundOn,
                    nightMode = nightOn,
                    isRtl = isRtl,
                    bookmarkedPages = bookmarkPageSet,
                    onPageChange = { page ->
                        currentPage = page
                        vm.updateReadingProgress(book.id, page)
                    }
                )
                "TXT" -> TxtReaderView(
                    filePath = book.filePath,
                    currentPage = currentPage,
                    soundEnabled = soundOn,
                    nightMode = nightOn,
                    isRtl = isRtl,
                    bookmarkedPages = bookmarkPageSet,
                    onPageChange = { page ->
                        currentPage = page
                        vm.updateReadingProgress(book.id, page)
                    }
                )
                "EPUB" -> EpubReaderView(
                    filePath = book.filePath,
                    book = book,
                    currentPage = currentPage,
                    soundEnabled = soundOn,
                    nightMode = nightOn,
                    isRtl = isRtl,
                    bookmarkedPages = bookmarkPageSet,
                    onPageChange = { page ->
                        currentPage = page
                        vm.updateReadingProgress(book.id, page)
                    }
                )
                else -> Text(
                    if (isEnglish) "Unsupported format" else "Desteklenmeyen format",
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }

    if (showBookmarkList) {
        AlertDialog(
            onDismissRequest = { showBookmarkList = false },
            title = {
                Text(
                    if (isEnglish) "Bookmarks" else "Ayraçlar",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                if (bookmarkPages.isEmpty()) {
                    Text(
                        if (isEnglish) "No bookmarks yet. Tap the bookmark icon in the top bar to mark the current page."
                        else "Henüz ayraç yok. Bulunduğun sayfayı işaretlemek için üst bardaki ayraç simgesine dokun.",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        items(bookmarkPages, key = { it }) { p ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        currentPage = p
                                        showBookmarkList = false
                                    }
                                    .padding(horizontal = 4.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Bookmark,
                                    null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (isEnglish) "Page ${p + 1}" else "Sayfa ${p + 1}",
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { bookmarks = vm.removeBookmark(book, p, bookmarks) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Close, null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBookmarkList = false }) {
                    Text(if (isEnglish) "Close" else "Kapat")
                }
            }
        )
    }
}

@Composable
fun PdfReaderView(
    filePath: String,
    currentPage: Int,
    soundEnabled: Boolean = true,
    nightMode: Boolean = false,
    isRtl: Boolean = false,
    bookmarkedPages: Set<Int> = emptySet(),
    onPageChange: (Int) -> Unit
) {
    var totalPages by remember { mutableStateOf(0) }

    LaunchedEffect(filePath) {
        withContext(Dispatchers.IO) {
            try {
                val pfd = ParcelFileDescriptor.open(
                    java.io.File(filePath),
                    ParcelFileDescriptor.MODE_READ_ONLY
                )
                PdfRenderer(pfd).use { renderer ->
                    totalPages = renderer.pageCount
                }
            } catch (e: Exception) {
                android.util.Log.e("PdfReader", "Error opening PDF", e)
            }
        }
    }

    if (totalPages <= 0) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            Book3DPageFlipper(
                pageCount = totalPages,
                currentPage = currentPage,
                soundEnabled = soundEnabled,
                nightMode = nightMode,
                isRtl = isRtl,
                bookmarkedPages = bookmarkedPages,
                onPageChange = onPageChange
            ) { pageIndex, renderW, _ ->
                renderPdfPageCached(filePath, pageIndex, renderW)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { if (currentPage > 0) onPageChange(currentPage - 1) },
                enabled = currentPage > 0
            ) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Önceki Sayfa",
                    tint = if (currentPage > 0) MaterialTheme.colorScheme.primary else Color.Gray
                )
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                Text(
                    "${currentPage + 1} / $totalPages",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            IconButton(
                onClick = { if (currentPage < totalPages - 1) onPageChange(currentPage + 1) },
                enabled = currentPage < totalPages - 1
            ) {
                Icon(
                    Icons.Default.ArrowForward,
                    contentDescription = "Sonraki Sayfa",
                    tint = if (currentPage < totalPages - 1) MaterialTheme.colorScheme.primary else Color.Gray
                )
            }
        }
    }
}

@Composable
fun TxtReaderView(
    filePath: String,
    currentPage: Int = 0,
    soundEnabled: Boolean = true,
    nightMode: Boolean = false,
    isRtl: Boolean = false,
    bookmarkedPages: Set<Int> = emptySet(),
    onPageChange: (Int) -> Unit = {}
) {
    var text by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    val textDensity = LocalDensity.current.density

    LaunchedEffect(filePath) {
        withContext(Dispatchers.IO) {
            try { text = java.io.File(filePath).readText() } catch (e: Exception) {}
            isLoading = false
        }
    }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val pages = remember(text) { paginateText(text) }
    val pageCount = pages.size

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            Book3DPageFlipper(
                pageCount = pageCount,
                currentPage = currentPage.coerceIn(0, (pageCount - 1).coerceAtLeast(0)),
                soundEnabled = soundEnabled,
                nightMode = nightMode,
                isRtl = isRtl,
                bookmarkedPages = bookmarkedPages,
                onPageChange = onPageChange
            ) { pageIndex, renderW, renderH ->
                pages.getOrNull(pageIndex)?.let { renderTextPageCached(it, renderW, renderH, textDensity) }
            }
        }

        if (pageCount > 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (currentPage > 0) onPageChange(currentPage - 1) },
                    enabled = currentPage > 0
                ) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Önceki Sayfa",
                        tint = if (currentPage > 0) MaterialTheme.colorScheme.primary else Color.Gray
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                ) {
                    Text(
                        "${currentPage + 1} / $pageCount",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                IconButton(
                    onClick = { if (currentPage < pageCount - 1) onPageChange(currentPage + 1) },
                    enabled = currentPage < pageCount - 1
                ) {
                    Icon(
                        Icons.Default.ArrowForward,
                        contentDescription = "Sonraki Sayfa",
                        tint = if (currentPage < pageCount - 1) MaterialTheme.colorScheme.primary else Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
fun EpubReaderView(
    filePath: String,
    book: BookEntity,
    currentPage: Int = 0,
    soundEnabled: Boolean = true,
    nightMode: Boolean = false,
    isRtl: Boolean = false,
    bookmarkedPages: Set<Int> = emptySet(),
    onPageChange: (Int) -> Unit = {}
) {
    var text by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    val textDensity = LocalDensity.current.density

    LaunchedEffect(filePath) {
        withContext(Dispatchers.IO) {
            try {
                val sb = StringBuilder()
                java.util.zip.ZipInputStream(java.io.File(filePath).inputStream()).use { zis ->
                    var entry = zis.nextEntry
                    while (entry != null) {
                        if (entry.name.endsWith(".html") || entry.name.endsWith(".xhtml")) {
                            val html = zis.readBytes().toString(Charsets.UTF_8)
                            val parsed = org.jsoup.Jsoup.parse(html).text()
                            sb.append(parsed).append("\n\n")
                        }
                        entry = zis.nextEntry
                    }
                }
                text = sb.toString()
            } catch (e: Exception) {}
            isLoading = false
        }
    }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val pages = remember(text) { paginateText(text) }
    val pageCount = pages.size

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            Book3DPageFlipper(
                pageCount = pageCount,
                currentPage = currentPage.coerceIn(0, (pageCount - 1).coerceAtLeast(0)),
                soundEnabled = soundEnabled,
                nightMode = nightMode,
                isRtl = isRtl,
                bookmarkedPages = bookmarkedPages,
                onPageChange = onPageChange
            ) { pageIndex, renderW, renderH ->
                pages.getOrNull(pageIndex)?.let { renderTextPageCached(it, renderW, renderH, textDensity) }
            }
        }

        if (pageCount > 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (currentPage > 0) onPageChange(currentPage - 1) },
                    enabled = currentPage > 0
                ) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Önceki Sayfa",
                        tint = if (currentPage > 0) MaterialTheme.colorScheme.primary else Color.Gray
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                ) {
                    Text(
                        "${currentPage + 1} / $pageCount",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                IconButton(
                    onClick = { if (currentPage < pageCount - 1) onPageChange(currentPage + 1) },
                    enabled = currentPage < pageCount - 1
                ) {
                    Icon(
                        Icons.Default.ArrowForward,
                        contentDescription = "Sonraki Sayfa",
                        tint = if (currentPage < pageCount - 1) MaterialTheme.colorScheme.primary else Color.Gray
                    )
                }
            }
        }
    }
}


@Composable
fun ResearchCenterDialog(
    vm: TaskViewModel,
    lang: Map<String, String>,
    isEnglish: Boolean,
    books: List<BookEntity>,
    onDismiss: () -> Unit
) {
    var topic by remember { mutableStateOf("") }
    val isResearching by vm.isResearching
    val result by vm.researchResult

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.92f).wrapContentHeight(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Psychology, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            lang["researchCenter"] ?: "Araştırma Merkezi",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.height(12.dp))

                if (books.isNotEmpty()) {
                    Text(
                        if (isEnglish) "Your library: ${books.size} books available for AI research"
                        else "Kütüphanenizde AI araştırması için ${books.size} kitap var",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    Spacer(Modifier.height(8.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = topic,
                        onValueChange = { topic = it },
                        placeholder = { Text(lang["researchTopic"] ?: "Araştırma konusu...", fontSize = 13.sp, color = Color.Gray) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        keyboardOptions = KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                if (topic.isNotBlank()) vm.researchTopic(topic, isEnglish)
                            }
                        )
                    )
                    BouncyScaleButton(
                        onClick = {
                            if (topic.isNotBlank()) vm.researchTopic(topic, isEnglish)
                        },
                        modifier = Modifier.padding(start = 6.dp)
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                lang["research"] ?: "Araştır",
                                color = Color.Black,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }
                }

                if (isResearching) {
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(lang["typing"] ?: "Araştırılıyor...", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }

                if (result.isNotBlank()) {
                    Spacer(Modifier.height(16.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                lang["researchResult"] ?: "Araştırma Sonucu:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                result,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InAppBookReader(
    book: InternetBookResult,
    isEnglish: Boolean,
    onDismiss: () -> Unit
) {
    var isLoading by remember { mutableStateOf(true) }
    var canGoBack by remember { mutableStateOf(false) }
    var pageTitle by remember { mutableStateOf(book.title) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, null, tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        pageTitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (book.authors.isNotBlank()) {
                        Text(book.authors, fontSize = 10.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    val context = LocalContext.current
                    IconButton(onClick = {
                        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(android.content.Intent.EXTRA_SUBJECT, book.title)
                            putExtra(android.content.Intent.EXTRA_TEXT, "${book.title}\n${book.previewLink}")
                        }
                        context.startActivity(android.content.Intent.createChooser(intent, if (isEnglish) "Share Link" else "Paylaş"))
                    }) {
                        Icon(Icons.Default.Share, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = {
                            if (canGoBack && webViewRef?.canGoBack() == true) {
                                webViewRef?.goBack()
                            }
                        },
                        enabled = canGoBack
                    ) {
                        Icon(Icons.Default.ArrowBack, null, tint = if (canGoBack) Color.White else Color.Gray, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    ) { inner ->
        Box(modifier = Modifier.padding(inner).fillMaxSize()) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        settings.allowFileAccess = true
                        settings.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                isLoading = true
                            }
                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                                canGoBack = view?.canGoBack() ?: false
                                pageTitle = view?.title ?: book.title
                            }
                            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                                return false
                            }
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onReceivedTitle(view: WebView?, title: String?) {
                                pageTitle = title ?: book.title
                            }
                        }
                        loadUrl(book.previewLink)
                        webViewRef = this
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, strokeWidth = 3.dp, modifier = Modifier.size(32.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (isEnglish) "Loading book..." else "Kitap yükleniyor...",
                            color = Color.Gray, fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
