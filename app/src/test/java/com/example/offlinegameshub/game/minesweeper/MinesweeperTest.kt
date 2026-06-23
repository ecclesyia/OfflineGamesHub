package com.example.offlinegameshub.game.minesweeper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MinesweeperTest {

    @Test
    fun testInitialization() {
        val game = MinesweeperGame(Difficulty.EASY)
        assertEquals(Difficulty.EASY, game.difficulty)
        assertEquals(GameStatus.IDLE, game.status)
        assertEquals(0, game.timeElapsed)
        assertEquals(Difficulty.EASY.mines, game.remainingMines)
        assertEquals(Difficulty.EASY.rows, game.board.size)
        assertEquals(Difficulty.EASY.cols, game.board[0].size)
    }

    @Test
    fun testFirstClickNoMine() {
        val game = MinesweeperGame(Difficulty.EASY)
        // Clicking at 0, 0
        game.revealCell(0, 0)
        assertEquals(GameStatus.PLAYING, game.status)
        // Clicked cell should be revealed and MUST NOT have a mine
        assertTrue(game.board[0][0].isRevealed)
        assertFalse(game.board[0][0].hasMine)
    }

    @Test
    fun testToggleFlag() {
        val game = MinesweeperGame(Difficulty.EASY)
        game.toggleFlag(2, 2)
        assertTrue(game.board[2][2].isFlagged)
        assertEquals(Difficulty.EASY.mines - 1, game.remainingMines)

        game.toggleFlag(2, 2)
        assertFalse(game.board[2][2].isFlagged)
        assertEquals(Difficulty.EASY.mines, game.remainingMines)
    }
}
