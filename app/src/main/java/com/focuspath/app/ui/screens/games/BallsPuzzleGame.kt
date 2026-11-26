package com.focuspath.app.ui.screens.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsBasketball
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
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import nl.dionsegijn.konfetti.xml.KonfettiView
import java.util.concurrent.TimeUnit

enum class BallsDifficulty(val colors: Int) {
    EASY(3), MEDIUM(4), HARD(5)
}

private const val TUBE_CAPACITY = 4

private val BALL_COLORS = listOf(
    Color(0xFFF4306D),
    Color(0xFF3FDCD9),
    Color(0xFFFCE18A),
    Color(0xFFB48DEF),
    Color(0xFF4CAF50),
    Color(0xFFFF9800)
)

private fun generateTubes(colors: Int): List<List<Int>> {
    val balls = mutableListOf<Int>()
    for (c in 0 until colors) repeat(TUBE_CAPACITY) { balls.add(c) }
    balls.shuffle()
    val tubes = mutableListOf<List<Int>>()
    for (c in 0 until colors) {
        tubes.add(balls.subList(c * TUBE_CAPACITY, (c + 1) * TUBE_CAPACITY).toList())
    }
    repeat(2) { tubes.add(emptyList()) }
    return tubes
}

private fun isSolved(tubes: List<List<Int>>): Boolean = tubes.all { tube ->
    tube.isEmpty() || (tube.size == TUBE_CAPACITY && tube.all { it == tube.first() })
}

@Composable
fun BallsPuzzleGame(vm: TaskViewModel, onExit: () -> Unit) {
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
    var difficulty by remember { mutableStateOf(BallsDifficulty.MEDIUM) }
    var started by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var score by remember { mutableStateOf(0) }
    var tubes by remember { mutableStateOf<List<List<Int>>>(emptyList()) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var moves by remember { mutableStateOf(0) }
    var status by remember { mutableStateOf("") }
    var level by remember { mutableStateOf(1) }
    var celebrateToken by remember { mutableStateOf(0) }

    fun reset() {
        level = 1
        celebrateToken = 0
        tubes = generateTubes(difficulty.colors)
        selected = null
        moves = 0
        score = 0
        finished = false
        status = st("Bir tüp seç, topu taşı", "Pick a tube, move the ball")
    }

    fun nextLevel() {
        score += 100
        level += 1
        vm.onGameLevelCompleted()
        val colors = minOf(BALL_COLORS.size, difficulty.colors + (level - 1) / 2)
        tubes = generateTubes(colors)
        selected = null
        moves = 0
        celebrateToken += 1
        status = st("Seviye $level", "Level $level")
    }

    fun finishGame(won: Boolean) {
        if (won) score = 100
        status = if (won) st("ÇÖZDÜN!", "SOLVED!") else st("BİTTİ", "FINISHED")
        finished = true
    }

    if (finished) {
        GameResult(vm, score, st("Top Bulmacası", "Balls Puzzle"), onOk = {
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
            Icon(Icons.Default.SportsBasketball, null, tint = terminalColor, modifier = Modifier.size(72.dp))
            Spacer(Modifier.height(16.dp))
            Text(
                st("Top Bulmacası", "Balls Puzzle"),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp,
                color = terminalColor
            )
            Spacer(Modifier.height(8.dp))
            Text(
                st(
                    "Her tüpü tek renkle doldur. Aynı renk toplar üst üste taşınır.",
                    "Fill each tube with one color. Move matching balls on top of each other."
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
                BallsDifficulty.entries.forEach { level ->
                    val selectedLevel = difficulty == level
                    val label = when (level) {
                        BallsDifficulty.EASY -> st("Kolay", "Easy")
                        BallsDifficulty.MEDIUM -> st("Orta", "Medium")
                        BallsDifficulty.HARD -> st("Zor", "Hard")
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
            Text(
                st("Seviye: ", "Level: ") + level,
                fontSize = 11.sp,
                color = Color.Gray
            )
            Spacer(Modifier.width(8.dp))
            Text(
                st("Hamle: ", "Moves: ") + moves,
                fontSize = 11.sp,
                color = Color.Gray
            )
            Spacer(Modifier.width(8.dp))
            TextButton(onClick = { finishGame(false) }) {
                Text(st("BİTİR", "FINISH"), color = Color.Gray, fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val rows = tubes.indices.chunked(3)
            rows.forEach { rowIndices ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowIndices.forEach { tubeIndex ->
                        val tube = tubes[tubeIndex]
                        val isSelected = selected == tubeIndex
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF1F3A2E))
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) terminalColor else terminalColor.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    val currentSelected = selected
                                    if (currentSelected == null) {
                                        if (tube.isNotEmpty()) selected = tubeIndex
                                    } else if (currentSelected == tubeIndex) {
                                        selected = null
                                    } else {
                                        val source = tubes[currentSelected]
                                        val ball = source.lastOrNull()
                                        val canMove = ball != null &&
                                            tube.size < TUBE_CAPACITY &&
                                            (tube.isEmpty() || tube.last() == ball)
                                        if (canMove) {
                                            val next = tubes.toMutableList()
                                            next[currentSelected] = source.dropLast(1)
                                            next[tubeIndex] = tube + ball!!
                                            tubes = next
                                            moves += 1
                                            selected = null
                                            vm.playChessMoveSound()
                                            if (isSolved(next)) {
                                                vm.playTickSound()
                                                nextLevel()
                                            }
                                        } else {
                                            selected = if (tube.isNotEmpty()) tubeIndex else null
                                        }
                                    }
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            for (slot in TUBE_CAPACITY - 1 downTo 0) {
                                val ball = tube.getOrNull(slot)
                                Box(
                                    modifier = Modifier
                                        .padding(vertical = 2.dp)
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (ball != null) BALL_COLORS[ball % BALL_COLORS.size]
                                            else Color(0xFF0D1712).copy(alpha = 0.5f)
                                        )
                                )
                            }
                        }
                    }
                    repeat(3 - rowIndices.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            st(
                "Bir tüpe dokun, sonra hedef tüpe dokun. Aynı renk üst üste gelmeli.",
                "Tap a tube, then tap the target tube. Matching colors stack."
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
