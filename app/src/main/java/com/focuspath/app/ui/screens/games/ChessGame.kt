package com.focuspath.app.ui.screens.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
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

enum class ChessColor {
    WHITE, BLACK;

    val opposite: ChessColor get() = if (this == WHITE) BLACK else WHITE
}

enum class ChessKind(val value: Int) {
    PAWN(100), KNIGHT(320), BISHOP(330), ROOK(500), QUEEN(900), KING(20000);

    fun symbol(color: ChessColor): String = when (this) {
        KING -> if (color == ChessColor.WHITE) "♔" else "♚"
        QUEEN -> if (color == ChessColor.WHITE) "♕" else "♛"
        ROOK -> if (color == ChessColor.WHITE) "♖" else "♜"
        BISHOP -> if (color == ChessColor.WHITE) "♗" else "♝"
        KNIGHT -> if (color == ChessColor.WHITE) "♘" else "♞"
        PAWN -> if (color == ChessColor.WHITE) "♙" else "♟"
    }
}

data class ChessPiece(val color: ChessColor, val kind: ChessKind) {
    val symbol: String get() = kind.symbol(color)
}

data class ChessState(
    val board: List<ChessPiece?>,
    val whiteKingSide: Boolean = true,
    val whiteQueenSide: Boolean = true,
    val blackKingSide: Boolean = true,
    val blackQueenSide: Boolean = true,
    val enPassant: Int? = null
) {
    companion object {
        fun initial(): ChessState = ChessState(board = ChessEngine.initialBoard())
    }
}

object ChessEngine {

    fun initialBoard(): List<ChessPiece?> {
        val board = MutableList<ChessPiece?>(64) { null }
        val back = listOf(
            ChessKind.ROOK, ChessKind.KNIGHT, ChessKind.BISHOP, ChessKind.QUEEN,
            ChessKind.KING, ChessKind.BISHOP, ChessKind.KNIGHT, ChessKind.ROOK
        )
        for (column in 0 until 8) {
            board[column] = ChessPiece(ChessColor.BLACK, back[column])
            board[8 + column] = ChessPiece(ChessColor.BLACK, ChessKind.PAWN)
            board[48 + column] = ChessPiece(ChessColor.WHITE, ChessKind.PAWN)
            board[56 + column] = ChessPiece(ChessColor.WHITE, back[column])
        }
        return board
    }

    fun row(index: Int): Int = index / 8

    fun col(index: Int): Int = index % 8

    fun inside(row: Int, col: Int): Boolean = row in 0..7 && col in 0..7

    fun attackSquares(board: List<ChessPiece?>, from: Int): List<Int> {
        val piece = board[from] ?: return emptyList()
        val result = mutableListOf<Int>()
        val r = row(from)
        val c = col(from)

        when (piece.kind) {
            ChessKind.PAWN -> {
                val direction = if (piece.color == ChessColor.WHITE) -1 else 1
                for (dc in listOf(-1, 1)) {
                    if (inside(r + direction, c + dc)) result.add((r + direction) * 8 + c + dc)
                }
            }
            ChessKind.KNIGHT -> {
                for ((dr, dc) in listOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2, 1 to -2, 1 to 2, 2 to -1, 2 to 1)) {
                    if (inside(r + dr, c + dc)) result.add((r + dr) * 8 + c + dc)
                }
            }
            ChessKind.KING -> {
                for (dr in -1..1) {
                    for (dc in -1..1) {
                        if (dr == 0 && dc == 0) continue
                        if (inside(r + dr, c + dc)) result.add((r + dr) * 8 + c + dc)
                    }
                }
            }
            ChessKind.BISHOP, ChessKind.ROOK, ChessKind.QUEEN -> {
                val directions = mutableListOf<Pair<Int, Int>>()
                if (piece.kind != ChessKind.ROOK) {
                    directions.addAll(listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1))
                }
                if (piece.kind != ChessKind.BISHOP) {
                    directions.addAll(listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1))
                }
                for ((dr, dc) in directions) {
                    var rr = r + dr
                    var cc = c + dc
                    while (inside(rr, cc)) {
                        result.add(rr * 8 + cc)
                        if (board[rr * 8 + cc] != null) break
                        rr += dr
                        cc += dc
                    }
                }
            }
        }
        return result
    }

    fun isAttacked(board: List<ChessPiece?>, square: Int, by: ChessColor): Boolean {
        for (index in 0 until 64) {
            val piece = board[index] ?: continue
            if (piece.color != by) continue
            if (attackSquares(board, index).contains(square)) return true
        }
        return false
    }

    fun castlingTargets(state: ChessState, kingIndex: Int): List<Int> {
        val board = state.board
        val king = board[kingIndex] ?: return emptyList()
        if (king.kind != ChessKind.KING) return emptyList()
        val homeRow = if (king.color == ChessColor.WHITE) 7 else 0
        if (row(kingIndex) != homeRow || col(kingIndex) != 4) return emptyList()
        val enemy = king.color.opposite
        if (inCheck(board, king.color)) return emptyList()

        val result = mutableListOf<Int>()
        val kingSideAllowed = if (king.color == ChessColor.WHITE) state.whiteKingSide else state.blackKingSide
        val queenSideAllowed = if (king.color == ChessColor.WHITE) state.whiteQueenSide else state.blackQueenSide

        if (kingSideAllowed) {
            val rook = board[homeRow * 8 + 7]
            if (rook != null && rook.kind == ChessKind.ROOK && rook.color == king.color &&
                board[homeRow * 8 + 5] == null && board[homeRow * 8 + 6] == null &&
                !isAttacked(board, homeRow * 8 + 5, enemy) &&
                !isAttacked(board, homeRow * 8 + 6, enemy)
            ) {
                result.add(homeRow * 8 + 6)
            }
        }
        if (queenSideAllowed) {
            val rook = board[homeRow * 8]
            if (rook != null && rook.kind == ChessKind.ROOK && rook.color == king.color &&
                board[homeRow * 8 + 1] == null && board[homeRow * 8 + 2] == null && board[homeRow * 8 + 3] == null &&
                !isAttacked(board, homeRow * 8 + 3, enemy) &&
                !isAttacked(board, homeRow * 8 + 2, enemy)
            ) {
                result.add(homeRow * 8 + 2)
            }
        }
        return result
    }

    fun pseudoMoves(state: ChessState, from: Int): List<Int> {
        val board = state.board
        val piece = board[from] ?: return emptyList()
        val result = mutableListOf<Int>()
        val r = row(from)
        val c = col(from)

        when (piece.kind) {
            ChessKind.PAWN -> {
                val direction = if (piece.color == ChessColor.WHITE) -1 else 1
                val startRow = if (piece.color == ChessColor.WHITE) 6 else 1
                val one = r + direction
                if (inside(one, c) && board[one * 8 + c] == null) {
                    result.add(one * 8 + c)
                    val two = r + 2 * direction
                    if (r == startRow && inside(two, c) && board[two * 8 + c] == null) {
                        result.add(two * 8 + c)
                    }
                }
                for (dc in listOf(-1, 1)) {
                    if (!inside(one, c + dc)) continue
                    val target = one * 8 + c + dc
                    val other = board[target]
                    if (other != null && other.color != piece.color) {
                        result.add(target)
                    } else if (other == null && state.enPassant == target) {
                        result.add(target)
                    }
                }
            }
            ChessKind.KNIGHT -> {
                for ((dr, dc) in listOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2, 1 to -2, 1 to 2, 2 to -1, 2 to 1)) {
                    if (!inside(r + dr, c + dc)) continue
                    val target = (r + dr) * 8 + c + dc
                    val other = board[target]
                    if (other != null && other.color == piece.color) continue
                    result.add(target)
                }
            }
            ChessKind.KING -> {
                for (dr in -1..1) {
                    for (dc in -1..1) {
                        if (dr == 0 && dc == 0) continue
                        if (!inside(r + dr, c + dc)) continue
                        val target = (r + dr) * 8 + c + dc
                        val other = board[target]
                        if (other != null && other.color == piece.color) continue
                        result.add(target)
                    }
                }
                result.addAll(castlingTargets(state, from))
            }
            ChessKind.BISHOP, ChessKind.ROOK, ChessKind.QUEEN -> {
                val directions = mutableListOf<Pair<Int, Int>>()
                if (piece.kind != ChessKind.ROOK) {
                    directions.addAll(listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1))
                }
                if (piece.kind != ChessKind.BISHOP) {
                    directions.addAll(listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1))
                }
                for ((dr, dc) in directions) {
                    var rr = r + dr
                    var cc = c + dc
                    while (inside(rr, cc)) {
                        val target = rr * 8 + cc
                        val other = board[target]
                        if (other != null) {
                            if (other.color != piece.color) result.add(target)
                            break
                        }
                        result.add(target)
                        rr += dr
                        cc += dc
                    }
                }
            }
        }
        return result
    }

    fun apply(state: ChessState, from: Int, to: Int): ChessState {
        val board = state.board.toMutableList()
        var piece = board[from] ?: return state
        val movingColor = piece.color
        val fromRow = row(from)
        val fromCol = col(from)
        val toRow = row(to)
        val toCol = col(to)

        var whiteKingSide = state.whiteKingSide
        var whiteQueenSide = state.whiteQueenSide
        var blackKingSide = state.blackKingSide
        var blackQueenSide = state.blackQueenSide
        var enPassant: Int? = null

        board[from] = null

        if (piece.kind == ChessKind.PAWN && toCol != fromCol && board[to] == null && state.enPassant == to) {
            val capturedRow = if (movingColor == ChessColor.WHITE) toRow + 1 else toRow - 1
            board[capturedRow * 8 + toCol] = null
        }

        if (piece.kind == ChessKind.KING && kotlin.math.abs(toCol - fromCol) == 2) {
            val homeRow = if (movingColor == ChessColor.WHITE) 7 else 0
            if (toCol == 6) {
                board[homeRow * 8 + 5] = board[homeRow * 8 + 7]
                board[homeRow * 8 + 7] = null
            } else if (toCol == 2) {
                board[homeRow * 8 + 3] = board[homeRow * 8]
                board[homeRow * 8] = null
            }
        }

        if (piece.kind == ChessKind.PAWN && kotlin.math.abs(toRow - fromRow) == 2) {
            enPassant = ((fromRow + toRow) / 2) * 8 + fromCol
        }

        if (piece.kind == ChessKind.PAWN && (toRow == 0 || toRow == 7)) {
            piece = ChessPiece(piece.color, ChessKind.QUEEN)
        }
        board[to] = piece

        if (piece.kind == ChessKind.KING) {
            if (movingColor == ChessColor.WHITE) {
                whiteKingSide = false
                whiteQueenSide = false
            } else {
                blackKingSide = false
                blackQueenSide = false
            }
        }
        if (piece.kind == ChessKind.ROOK) {
            if (from == 63) whiteKingSide = false
            if (from == 56) whiteQueenSide = false
            if (from == 7) blackKingSide = false
            if (from == 0) blackQueenSide = false
        }
        if (to == 63) whiteKingSide = false
        if (to == 56) whiteQueenSide = false
        if (to == 7) blackKingSide = false
        if (to == 0) blackQueenSide = false

        return ChessState(
            board = board,
            whiteKingSide = whiteKingSide,
            whiteQueenSide = whiteQueenSide,
            blackKingSide = blackKingSide,
            blackQueenSide = blackQueenSide,
            enPassant = enPassant
        )
    }

    fun kingIndex(board: List<ChessPiece?>, color: ChessColor): Int? {
        for (index in 0 until 64) {
            val piece = board[index] ?: continue
            if (piece.kind == ChessKind.KING && piece.color == color) return index
        }
        return null
    }

    fun inCheck(board: List<ChessPiece?>, color: ChessColor): Boolean {
        val king = kingIndex(board, color) ?: return false
        for (index in 0 until 64) {
            val piece = board[index] ?: continue
            if (piece.color == color) continue
            if (attackSquares(board, index).contains(king)) return true
        }
        return false
    }

    fun legalMoves(state: ChessState, from: Int): List<Int> {
        val piece = state.board[from] ?: return emptyList()
        return pseudoMoves(state, from).filter { target ->
            !inCheck(apply(state, from, target).board, piece.color)
        }
    }

    fun allLegalMoves(state: ChessState, color: ChessColor): List<Pair<Int, Int>> {
        val moves = mutableListOf<Pair<Int, Int>>()
        for (index in 0 until 64) {
            val piece = state.board[index] ?: continue
            if (piece.color != color) continue
            for (target in legalMoves(state, index)) {
                moves.add(index to target)
            }
        }
        return moves
    }

    fun evaluate(board: List<ChessPiece?>): Int {
        var total = 0
        for (index in 0 until 64) {
            val piece = board[index] ?: continue
            val sign = if (piece.color == ChessColor.WHITE) 1 else -1
            val centerDistance = kotlin.math.abs(row(index) - 3) + kotlin.math.abs(col(index) - 3)
            total += sign * (piece.kind.value + (6 - centerDistance) * 2)
        }
        return total
    }

    fun minimax(state: ChessState, depth: Int, maximizing: Boolean, alpha: Int, beta: Int): Int {
        if (depth == 0) return evaluate(state.board)
        val color = if (maximizing) ChessColor.WHITE else ChessColor.BLACK
        val moves = allLegalMoves(state, color)
        if (moves.isEmpty()) {
            if (inCheck(state.board, color)) {
                return if (maximizing) -100000 else 100000
            }
            return 0
        }
        var a = alpha
        var b = beta
        if (maximizing) {
            var best = Int.MIN_VALUE
            for ((from, to) in moves) {
                val score = minimax(apply(state, from, to), depth - 1, false, a, b)
                if (score > best) best = score
                if (best > a) a = best
                if (b <= a) break
            }
            return best
        } else {
            var best = Int.MAX_VALUE
            for ((from, to) in moves) {
                val score = minimax(apply(state, from, to), depth - 1, true, a, b)
                if (score < best) best = score
                if (best < b) b = best
                if (b <= a) break
            }
            return best
        }
    }

    fun bestMove(state: ChessState, color: ChessColor, depth: Int): Pair<Int, Int>? {
        val moves = allLegalMoves(state, color)
        if (moves.isEmpty()) return null
        var bestScore = Int.MAX_VALUE
        val candidates = mutableListOf<Pair<Int, Int>>()
        for ((from, to) in moves) {
            val score = minimax(
                apply(state, from, to),
                depth - 1,
                color == ChessColor.BLACK,
                Int.MIN_VALUE / 2,
                Int.MAX_VALUE / 2
            )
            if (score < bestScore) {
                bestScore = score
                candidates.clear()
                candidates.add(from to to)
            } else if (score == bestScore) {
                candidates.add(from to to)
            }
        }
        return candidates.random()
    }
}

enum class ChessDifficulty(val depth: Int) {
    EASY(1), MEDIUM(2), HARD(3)
}

@Composable
fun ChessGame(vm: TaskViewModel, onExit: () -> Unit) {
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
    var started by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var score by remember { mutableStateOf(0) }
    var state by remember { mutableStateOf(ChessState.initial()) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var targets by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var turn by remember { mutableStateOf(ChessColor.WHITE) }
    var thinking by remember { mutableStateOf(false) }
    var lastMove by remember { mutableStateOf<List<Int>>(emptyList()) }
    var status by remember { mutableStateOf(st("Sıra sende", "Your turn")) }
    var difficulty by remember { mutableStateOf(ChessDifficulty.MEDIUM) }
    var celebrate by remember { mutableStateOf(false) }
    var outcome by remember { mutableStateOf(GameOutcome.AUTOMATIC) }

    fun reset() {
        state = ChessState.initial()
        selected = null
        targets = emptySet()
        turn = ChessColor.WHITE
        thinking = false
        lastMove = emptyList()
        score = 0
        finished = false
        celebrate = false
        outcome = GameOutcome.AUTOMATIC
        status = st("Sıra sende", "Your turn")
    }

    suspend fun evaluatePosition() {
        val moves = ChessEngine.allLegalMoves(state, turn)
        val checked = ChessEngine.inCheck(state.board, turn)
        if (moves.isEmpty()) {
            if (checked) {
                if (turn == ChessColor.BLACK) {
                    score = 100
                    outcome = GameOutcome.WIN
                    status = st("ŞAH MAT! KAZANDIN", "CHECKMATE! YOU WON")
                    celebrate = true
                    vm.playTickSound()
                } else {
                    outcome = GameOutcome.LOSE
                    status = st("ŞAH MAT! KAYBETTİN", "CHECKMATE! YOU LOST")
                }
            } else {
                outcome = GameOutcome.DRAW
                status = st("PAT! BERABERE", "STALEMATE! DRAW")
            }
            finished = true
            return
        }
        status = when {
            checked && turn == ChessColor.WHITE -> st("ŞAH! Sıra sende", "CHECK! Your turn")
            checked -> st("ŞAH!", "CHECK!")
            turn == ChessColor.WHITE -> st("Sıra sende", "Your turn")
            else -> st("Rakip düşünüyor...", "Opponent is thinking...")
        }
        if (turn == ChessColor.BLACK) {
            thinking = true
            delay(3000)
            val snapshot = state
            val move = withContext(Dispatchers.Default) {
                ChessEngine.bestMove(snapshot, ChessColor.BLACK, difficulty.depth)
            }
            thinking = false
            if (move != null) {
                state = ChessEngine.apply(state, move.first, move.second)
                lastMove = listOf(move.first, move.second)
                vm.playChessMoveSound()
                turn = ChessColor.WHITE
                evaluatePosition()
            }
        }
    }

    LaunchedEffect(turn, started, finished) {
        if (started && !finished && turn == ChessColor.BLACK) {
            evaluatePosition()
        }
    }

    if (finished) {
        Box(modifier = Modifier.fillMaxSize()) {
            GameResult(vm, score, st("Satranç", "Chess"), outcome = outcome, onOk = {
                if (score > 0) vm.addCoins(score / 2)
                onExit()
            }, onRetry = {
                if (score > 0) vm.addCoins(score / 2)
                reset()
                started = true
            })
            if (celebrate) {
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
        return
    }

    if (!started) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.EmojiEvents, null, tint = terminalColor, modifier = Modifier.size(72.dp))
            Spacer(Modifier.height(16.dp))
            Text(
                st("Satranç", "Chess"),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp,
                color = terminalColor
            )
            Spacer(Modifier.height(8.dp))
            Text(
                st("Beyaz taşlarla oyna, rakibin şahını mat et.", "Play as white and checkmate the opponent."),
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
                ChessDifficulty.entries.forEach { level ->
                    val selectedLevel = difficulty == level
                    val label = when (level) {
                        ChessDifficulty.EASY -> st("Kolay", "Easy")
                        ChessDifficulty.MEDIUM -> st("Orta", "Medium")
                        ChessDifficulty.HARD -> st("Zor", "Hard")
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

    Column(modifier = Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                status,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = terminalColor,
                modifier = Modifier.weight(1f)
            )
            if (thinking) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = terminalColor
                )
            }
            Spacer(Modifier.width(8.dp))
            TextButton(onClick = { finished = true }) {
                Text(st("BİTİR", "FINISH"), color = Color.Gray, fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(8.dp))

        val checkedKing = if (ChessEngine.inCheck(state.board, turn)) {
            ChessEngine.kingIndex(state.board, turn)
        } else {
            null
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, terminalColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
        ) {
            for (row in 0 until 8) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    for (col in 0 until 8) {
                        val index = row * 8 + col
                        val isLight = (row + col) % 2 == 0
                        val piece = state.board[index]
                        val isSelected = selected == index
                        val isTarget = targets.contains(index)
                        val wasLast = lastMove.contains(index)
                        val isCheckedKing = checkedKing == index

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(
                                    when {
                                        isCheckedKing -> Color(0xFFD32F2F)
                                        isLight -> Color(0xFFB9CDBF)
                                        else -> Color(0xFF1F3A2E)
                                    }
                                )
                                .clickable(enabled = !thinking && turn == ChessColor.WHITE) {
                                    if (selected != null && targets.contains(index)) {
                                        val from = selected!!
                                        state = ChessEngine.apply(state, from, index)
                                        lastMove = listOf(from, index)
                                        vm.playChessMoveSound()
                                        selected = null
                                        targets = emptySet()
                                        turn = ChessColor.BLACK
                                    } else if (selected == index) {
                                        selected = null
                                        targets = emptySet()
                                    } else if (piece != null && piece.color == ChessColor.WHITE) {
                                        selected = index
                                        targets = ChessEngine.legalMoves(state, index).toSet()
                                    } else {
                                        selected = null
                                        targets = emptySet()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (wasLast) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFFFFD54F).copy(alpha = 0.25f))
                                )
                            }
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFF3FDCD9).copy(alpha = 0.35f))
                                )
                            }
                            if (isTarget) {
                                if (piece == null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize(0.24f)
                                            .background(Color(0xFF3FDCD9).copy(alpha = 0.55f), CircleShape)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(2.dp)
                                            .border(2.dp, Color(0xFF3FDCD9), CircleShape)
                                    )
                                }
                            }
                            if (piece != null) {
                                Text(
                                    piece.symbol,
                                    fontSize = 26.sp,
                                    color = if (piece.color == ChessColor.WHITE) Color(0xFFFCFCFC) else Color(0xFF0D1712)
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
                "Beyaz taşlar sende. Bir taşa dokun, sonra hedef kareye dokun.",
                "White pieces are yours. Tap a piece, then tap a target square."
            ),
            fontSize = 11.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
        )
    }
}
