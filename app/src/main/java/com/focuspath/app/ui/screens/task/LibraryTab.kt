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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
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

@Composable
fun BookReaderView(
    book: BookEntity,
    vm: TaskViewModel,
    isEnglish: Boolean,
    onDismiss: () -> Unit
) {
    var currentPage by rememberSaveable { mutableStateOf(book.currentPage) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.ArrowBack, null)
                }
                Text(
                    book.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (book.totalPages > 0) {
                    Text(
                        "${currentPage + 1}/${book.totalPages}",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(end = 4.dp)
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
            when (book.fileType) {
                "PDF" -> PdfReaderView(
                    filePath = book.filePath,
                    currentPage = currentPage,
                    onPageChange = { page ->
                        currentPage = page
                        vm.updateReadingProgress(book.id, page)
                    }
                )
                "TXT" -> TxtReaderView(filePath = book.filePath)
                "EPUB" -> EpubReaderView(filePath = book.filePath, book = book)
                else -> Text(
                    if (isEnglish) "Unsupported format" else "Desteklenmeyen format",
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

@Composable
fun PdfReaderView(
    filePath: String,
    currentPage: Int,
    onPageChange: (Int) -> Unit
) {
    val context = LocalContext.current
    var totalPages by remember { mutableStateOf(0) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember { mutableStateOf(true) }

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

    LaunchedEffect(currentPage, totalPages) {
        if (totalPages > 0 && currentPage in 0 until totalPages) {
            isLoading = true
            withContext(Dispatchers.IO) {
                try {
                    val pfd = ParcelFileDescriptor.open(
                        java.io.File(filePath),
                        ParcelFileDescriptor.MODE_READ_ONLY
                    )
                    PdfRenderer(pfd).use { renderer ->
                        renderer.openPage(currentPage).use { page ->
                            val width = page.width
                            val height = page.height
                            val scale = 2
                            val bmp = Bitmap.createBitmap(width * scale, height * scale, Bitmap.Config.ARGB_8888)
                            bmp.eraseColor(android.graphics.Color.WHITE)
                            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            bitmap = bmp
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("PdfReader", "Error rendering page", e)
                } finally {
                    isLoading = false
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator()
            } else {
                bitmap?.let { bmp ->
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Page ${currentPage + 1}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
            }
        }

        if (totalPages > 0) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                ) {
                    BouncyScaleButton(
                        onClick = { if (currentPage > 0) onPageChange(currentPage - 1) },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            Icons.Default.ArrowBack,
                            "Önceki sayfa",
                            tint = Color.Black,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                ) {
                    Text(
                        "${currentPage + 1} / $totalPages",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                ) {
                    BouncyScaleButton(
                        onClick = { if (currentPage < totalPages - 1) onPageChange(currentPage + 1) },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            Icons.Default.ArrowForward,
                            "Sonraki sayfa",
                            tint = Color.Black,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TxtReaderView(filePath: String) {
    val scrollState = rememberScrollState()
    var text by remember { mutableStateOf("") }

    LaunchedEffect(filePath) {
        withContext(Dispatchers.IO) {
            try { text = java.io.File(filePath).readText() } catch (e: Exception) {}
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = text,
            modifier = Modifier.fillMaxSize().verticalScroll(scrollState).padding(12.dp),
            fontSize = 14.sp,
            lineHeight = 22.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun EpubReaderView(filePath: String, book: BookEntity) {
    val scrollState = rememberScrollState()
    var text by remember { mutableStateOf("") }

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
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = text,
            modifier = Modifier.fillMaxSize().verticalScroll(scrollState).padding(12.dp),
            fontSize = 14.sp,
            lineHeight = 22.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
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
