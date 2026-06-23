package com.example.offlinegameshub.game.chess

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessTest {

    @Test
    fun testSetup() {
        val engine = ChessEngine()
        assertEquals(ChessColor.WHITE, engine.turn)
        assertEquals(0, engine.moveHistory.size)
        assertEquals(0, engine.capturedPieces.size)
        assertNull(engine.checkedKingPos)

        // Verify some initial pieces
        val whiteKing = engine.board[7][4]
        assertNotNull(whiteKing)
        assertEquals(PieceType.KING, whiteKing?.type)
        assertEquals(ChessColor.WHITE, whiteKing?.color)

        val blackPawn = engine.board[1][0]
        assertNotNull(blackPawn)
        assertEquals(PieceType.PAWN, blackPawn?.type)
        assertEquals(ChessColor.BLACK, blackPawn?.color)
    }

    @Test
    fun testLegalMovesForPawn() {
        val engine = ChessEngine()
        // White Pawn at (6, 0) should be able to move to (5, 0) and (4, 0)
        val legalMoves = engine.getLegalMoves(6, 0)
        assertEquals(2, legalMoves.size)
        assertTrue(legalMoves.contains(5 to 0))
        assertTrue(legalMoves.contains(4 to 0))
    }

    @Test
    fun testIllegalMove() {
        val engine = ChessEngine()
        // Moving a piece of wrong turn
        val moved = engine.makeMove(1, 0, 2, 0) // Black pawn on White turn
        assertFalse(moved)
    }
}
