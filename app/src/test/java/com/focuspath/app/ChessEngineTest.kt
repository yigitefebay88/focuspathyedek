package com.focuspath.app

import com.focuspath.app.ui.screens.games.ChessColor
import com.focuspath.app.ui.screens.games.ChessEngine
import com.focuspath.app.ui.screens.games.ChessKind
import com.focuspath.app.ui.screens.games.ChessPiece
import com.focuspath.app.ui.screens.games.ChessState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessEngineTest {

    private fun empty(): MutableList<ChessPiece?> = MutableList(64) { null }

    private fun state(board: MutableList<ChessPiece?>, enPassant: Int? = null) =
        ChessState(board = board, enPassant = enPassant)

    @Test
    fun shortCastlingIsGeneratedAndMovesRook() {
        val board = empty()
        board[60] = ChessPiece(ChessColor.WHITE, ChessKind.KING)
        board[63] = ChessPiece(ChessColor.WHITE, ChessKind.ROOK)
        board[4] = ChessPiece(ChessColor.BLACK, ChessKind.KING)
        val start = state(board)

        assertTrue(ChessEngine.legalMoves(start, 60).contains(62))

        val next = ChessEngine.apply(start, 60, 62)
        assertEquals(ChessKind.KING, next.board[62]?.kind)
        assertEquals(ChessKind.ROOK, next.board[61]?.kind)
        assertNull(next.board[63])
        assertTrue(!next.whiteKingSide && !next.whiteQueenSide)
    }

    @Test
    fun castlingBlockedWhenPathAttacked() {
        val board = empty()
        board[60] = ChessPiece(ChessColor.WHITE, ChessKind.KING)
        board[63] = ChessPiece(ChessColor.WHITE, ChessKind.ROOK)
        board[4] = ChessPiece(ChessColor.BLACK, ChessKind.KING)
        board[53] = ChessPiece(ChessColor.BLACK, ChessKind.ROOK)
        val start = state(board)

        assertTrue(!ChessEngine.legalMoves(start, 60).contains(62))
    }

    @Test
    fun longCastlingMovesRookToD1() {
        val board = empty()
        board[60] = ChessPiece(ChessColor.WHITE, ChessKind.KING)
        board[56] = ChessPiece(ChessColor.WHITE, ChessKind.ROOK)
        board[4] = ChessPiece(ChessColor.BLACK, ChessKind.KING)
        val start = state(board)

        assertTrue(ChessEngine.legalMoves(start, 60).contains(58))

        val next = ChessEngine.apply(start, 60, 58)
        assertEquals(ChessKind.KING, next.board[58]?.kind)
        assertEquals(ChessKind.ROOK, next.board[59]?.kind)
        assertNull(next.board[56])
    }

    @Test
    fun enPassantCapturesPawn() {
        val board = empty()
        board[28] = ChessPiece(ChessColor.WHITE, ChessKind.PAWN)
        board[27] = ChessPiece(ChessColor.BLACK, ChessKind.PAWN)
        board[60] = ChessPiece(ChessColor.WHITE, ChessKind.KING)
        board[4] = ChessPiece(ChessColor.BLACK, ChessKind.KING)
        val start = state(board, enPassant = 19)

        assertTrue(ChessEngine.legalMoves(start, 28).contains(19))

        val next = ChessEngine.apply(start, 28, 19)
        assertEquals(ChessKind.PAWN, next.board[19]?.kind)
        assertEquals(ChessColor.WHITE, next.board[19]?.color)
        assertNull(next.board[27])
        assertNull(next.enPassant)
    }

    @Test
    fun kingMoveDropsCastlingRights() {
        val board = empty()
        board[60] = ChessPiece(ChessColor.WHITE, ChessKind.KING)
        board[63] = ChessPiece(ChessColor.WHITE, ChessKind.ROOK)
        board[56] = ChessPiece(ChessColor.WHITE, ChessKind.ROOK)
        board[4] = ChessPiece(ChessColor.BLACK, ChessKind.KING)
        val start = state(board)

        val next = ChessEngine.apply(start, 60, 61)
        assertTrue(!next.whiteKingSide && !next.whiteQueenSide)
    }

    @Test
    fun checkmateIsDetected() {
        val board = empty()
        board[4] = ChessPiece(ChessColor.BLACK, ChessKind.KING)
        board[11] = ChessPiece(ChessColor.WHITE, ChessKind.QUEEN)
        board[12] = ChessPiece(ChessColor.WHITE, ChessKind.KING)
        val start = state(board)

        assertTrue(ChessEngine.inCheck(start.board, ChessColor.BLACK))
        assertTrue(ChessEngine.allLegalMoves(start, ChessColor.BLACK).isEmpty())
    }

    @Test
    fun stalemateIsDetected() {
        val board = empty()
        board[0] = ChessPiece(ChessColor.BLACK, ChessKind.KING)
        board[10] = ChessPiece(ChessColor.WHITE, ChessKind.QUEEN)
        board[18] = ChessPiece(ChessColor.WHITE, ChessKind.KING)
        val start = state(board)

        assertFalse(ChessEngine.inCheck(start.board, ChessColor.BLACK))
        assertTrue(ChessEngine.allLegalMoves(start, ChessColor.BLACK).isEmpty())
    }

    @Test
    fun initialPositionHasTwentyMovesPerSide() {
        val start = ChessState.initial()
        assertEquals(20, ChessEngine.allLegalMoves(start, ChessColor.WHITE).size)
        assertEquals(20, ChessEngine.allLegalMoves(start, ChessColor.BLACK).size)
    }

    @Test
    fun aiReturnsLegalMove() {
        val start = ChessState.initial()
        val move = ChessEngine.bestMove(start, ChessColor.BLACK, 2)
        assertTrue(move != null)
        assertTrue(ChessEngine.allLegalMoves(start, ChessColor.BLACK).contains(move))
    }
}
