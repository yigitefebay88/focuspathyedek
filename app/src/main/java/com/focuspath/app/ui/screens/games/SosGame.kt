package com.focuspath.app.ui.screens.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.focuspath.app.ui.viewmodel.TaskViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import nl.dionsegijn.konfetti.xml.KonfettiView
import java.util.concurrent.TimeUnit

enum class SosDifficulty(val size: Int) {
    EASY(3), MEDIUM(4), HARD(5)
}

private fun sosLines(size: Int): List<Triple<Int, Int, Int>> {
    val lines = mutableListOf<Triple<Int, Int, Int>>()
    for (r in 0 until size) {
        for (c in 0..size - 3) {
            lines.add(Triple(r * size + c, r * size + c + 1, r * size + c + 2))
        }
    }
    for (c in 0 until size) {
        for (r in 0..size - 3) {
            lines.add(Triple(r * size + c, (r + 1) * size + c, (r + 2) * size + c))
        }
    }
    for (r in 0..size - 3) {
        for (c in 0..size - 3) {
            lines.add(Triple(r * size + c, (r + 1) * size + c + 1, (r + 2) * size + c + 2))
        }
    }
    for (r in 0..size - 3) {
        for (c in 2 until size) {
            lines.add(Triple(r * size + c, (r + 1) * size + c - 1, (r + 2) * size + c - 2))
        }
    }
    return lines
}

private fun sosCount(board: List<Char?>, lines: List<Triple<Int, Int, Int>>): Int =
    lines.count { board[it.first] == 'S' && board[it.second] == 'O' && board[it.third] == 'S' }

private fun sosGain(board: List<Char?>, lines: List<Triple<Int, Int, Int>>, index: Int, symbol: Char): Int {
    val before = sosCount(board, lines)
    val copy = board.toMutableList()
    copy[index] = symbol
    return sosCount(copy, lines) - before
}

private fun sosBestMove(
    board: List<Char?>,
    lines: List<Triple<Int, Int, Int>>,
    smart: Boolean
): Pair<Int, Char>? {
    val empties = board.indices.filter { board[it] == null }
    if (empties.isEmpty()) return null
    if (smart) {
        var bestGain = 0
        var best: Pair<Int, Char>? = null
        for (i in empties) {
            for (sym in charArrayOf('S', 'O')) {
                val gain = sosGain(board, lines, i, sym)
                if (gain > bestGain) {
                    bestGain = gain
                    best = i to sym
                }
            }
        }
        if (best != null) return best
    }
    val index = empties.random()
    return index to if (Math.random() < 0.5) 'S' else 'O'
}

@Composable
fun SosGame(vm: TaskViewModel, onExit: () -> Unit) {
    val langCode = vm.languageCode.value
    fun st(tr: String, en: String, es: String = en): String {
        com.focuspath.app.util.AppStrings.tByEn(langCode, en)?.let { return it }
        return when (langCode) {
            "en" -> en
            "es" -> es
            "tr" -> tr
            else -> en
        }
    }

    val terminalColor = MaterialTheme.colorScheme.primary
    var difficulty by remember { mutableStateOf(SosDifficulty.MEDIUM) }
    var started by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var score by remember { mutableStateOf(0) }
    var board by remember { mutableStateOf<List<Char?>>(emptyList()) }
    var playerScore by remember { mutableStateOf(0) }
    var aiScore by remember { mutableStateOf(0) }
    var playerTurn by remember { mutableStateOf(true) }
    var thinking by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var lastPlaced by remember { mutableStateOf<Int?>(null) }
    var symbol by remember { mutableStateOf('S') }
    var pendingIndex by remember { mutableStateOf<Int?>(null) }
    var level by remember { mutableStateOf(1) }
    var celebrateToken by remember { mutableStateOf(0) }

    val size = difficulty.size
    val lines = remember(size) { sosLines(size) }

    fun clearBoard() {
        board = List(size * size) { null }
        playerScore = 0
        aiScore = 0
        playerTurn = true
        thinking = false
        lastPlaced = null
        pendingIndex = null
    }

    fun reset() {
        clearBoard()
        level = 1
        score = 0
        finished = false
        celebrateToken = 0
        status = st("Sıra sende", "Your turn")
    }

    fun nextLevel() {
        clearBoard()
        level += 1
        vm.onGameLevelCompleted()
        celebrateToken += 1
        vm.playTickSound()
        status = st("Seviye $level", "Level $level")
    }

    fun finishGame() {
        if (playerScore > aiScore) {
            score += 100
            nextLevel()
            return
        }
        status = if (playerScore == aiScore) {
            st("BERABERE", "DRAW")
        } else {
            st("KAYBETTİN", "YOU LOST")
        }
        finished = true
    }

    fun playerPlace(index: Int) {
        if (board.getOrNull(index) != null) return
        val gain = sosGain(board, lines, index, symbol)
        val next = board.toMutableList()
        next[index] = symbol
        board = next
        lastPlaced = index
        if (gain > 0) {
            playerScore += gain
            vm.playTickSound()
            status = st("SOS! Tekrar oyna", "SOS! Play again")
        } else {
            playerTurn = false
            status = st("Rakip düşünüyor...", "Opponent is thinking...")
        }
        if (board.none { it == null }) finishGame()
    }

    suspend fun aiTurn() {
        thinking = true
        delay(1200)
        val current = board
        val move = withContext(Dispatchers.Default) {
            sosBestMove(current, lines, difficulty != SosDifficulty.EASY)
        }
        thinking = false
        if (move == null) {
            finishGame()
            return
        }
        val gain = sosGain(current, lines, move.first, move.second)
        val next = current.toMutableList()
        next[move.first] = move.second
        board = next
        lastPlaced = move.first
        if (gain > 0) {
            aiScore += gain
            vm.playTickSound()
            status = st("Rakip SOS yaptı, tekrar oynuyor", "Opponent scored SOS, plays again")
            aiTurn()
        } else {
            playerTurn = true
            status = st("Sıra sende", "Your turn")
            if (board.none { it == null }) finishGame()
        }
    }

    LaunchedEffect(playerTurn, started, finished) {
        if (started && !finished && !playerTurn && !thinking) {
            aiTurn()
        }
    }

    LaunchedEffect(playerTurn, thinking, pendingIndex) {
        val pending = pendingIndex
        if (pending != null && started && !finished && playerTurn && !thinking) {
            pendingIndex = null
            playerPlace(pending)
        }
    }

    if (finished) {
        GameResult(vm, score, st("SOS Oyunu", "SOS Game"), onOk = {
            if (score > 0) vm.addCoins(score / 2)
            onExit()
        }, onRetry = {
            if (score > 0) vm.addCoins(score / 2)
            reset()
            started = true
        })
        return
    }

    if (!started) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.GridOn, null, tint = terminalColor, modifier = Modifier.size(72.dp))
            Spacer(Modifier.height(16.dp))
            Text(
                st("SOS Oyunu", "SOS Game"),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp,
                color = terminalColor
            )
            Spacer(Modifier.height(8.dp))
            Text(
                st(
                    "Sırayla S veya O koy. S-O-S dizisini tamamlayan puan alır.",
                    "Place S or O in turn. Whoever completes S-O-S scores."
                ),
                textAlign = TextAlign.Center,
                color = Color.Gray,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(20.dp))
            Text(
                st("Zorluk", "Difficulty"),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color.Gray
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SosDifficulty.entries.forEach { level ->
                    val selectedLevel = difficulty == level
                    val label = when (level) {
                        SosDifficulty.EASY -> st("Kolay", "Easy")
                        SosDifficulty.MEDIUM -> st("Orta", "Medium")
                        SosDifficulty.HARD -> st("Zor", "Hard")
                    }
                    Button(
                        onClick = { difficulty = level },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedLevel) terminalColor else Color(0xFF1F3A2E)
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedLevel) Color.Black else Color.White
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = { reset(); started = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(0.6f).height(50.dp)
            ) {
                Text(st("BAŞLAT", "START"), fontWeight = FontWeight.Bold)
            }
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                status,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = terminalColor,
                modifier = Modifier.weight(1f)
            )
            if (thinking) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = terminalColor
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                st("Seviye: ", "Level: ") + level,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )
            Spacer(Modifier.width(8.dp))
            TextButton(onClick = { finishGame() }) {
                Text(st("BİTİR", "FINISH"), color = Color.Gray, fontSize = 12.sp)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ScoreChip(st("Sen", "You"), playerScore, terminalColor, Modifier.weight(1f))
            ScoreChip(st("Rakip", "Opponent"), aiScore, Color(0xFFFF726D), Modifier.weight(1f))
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            charArrayOf('S', 'O').forEach { sym ->
                val selectedSymbol = symbol == sym
                Button(
                    onClick = { symbol = sym },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedSymbol) terminalColor else Color(0xFF1F3A2E)
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        sym.toString(),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = if (selectedSymbol) Color.Black else Color.White
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, terminalColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
        ) {
            for (row in 0 until size) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    for (col in 0 until size) {
                        val index = row * size + col
                        val value = board.getOrNull(index)
                        val isLast = lastPlaced == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(
                                    when {
                                        isLast -> Color(0xFFFFD54F).copy(alpha = 0.25f)
                                        (row + col) % 2 == 0 -> Color(0xFFB9CDBF)
                                        else -> Color(0xFF1F3A2E)
                                    }
                                )
                                .clickable(enabled = value == null && !finished) {
                                    if (playerTurn && !thinking) {
                                        playerPlace(index)
                                    } else {
                                        pendingIndex = index
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (value != null) {
                                Text(
                                    value.toString(),
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (value == 'S') Color(0xFF0D1712) else Color(0xFFFCFCFC)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            st(
                "Bir kare seç, S veya O yerleşir. S-O-S yapan puan alır.",
                "Tap a square to place S or O. Completing S-O-S scores."
            ),
            fontSize = 11.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
        )
    }
        if (celebrateToken > 0) {
            key(celebrateToken) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        KonfettiView(context).apply {
                            start(
                                Party(
                                    speed = 0f,
                                    maxSpeed = 30f,
                                    damping = 0.9f,
                                    spread = 360,
                                    colors = listOf(0xfce18a, 0xff726d, 0xf4306d, 0xb48def).map { it.toLong().toInt() },
                                    position = Position.Relative(0.5, 0.3),
                                    emitter = Emitter(duration = 100, TimeUnit.MILLISECONDS).max(100)
                                )
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun ScoreChip(label: String, value: Int, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF1F3A2E))
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, fontSize = 10.sp, color = Color.Gray)
        Text(value.toString(), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = color)
    }
}
