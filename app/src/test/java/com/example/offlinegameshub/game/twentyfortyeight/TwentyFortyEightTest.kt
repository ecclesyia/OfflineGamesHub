package com.example.offlinegameshub.game.twentyfortyeight

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TwentyFortyEightTest {

    @Test
    fun testInitialization() {
        val game = TwentyFortyEightGame()
        assertEquals(0, game.score)
        assertFalse(game.isGameOver)
        assertFalse(game.isWon)

        // Verify exactly 2 tiles spawned initially
        var tileCount = 0
        for (r in 0..3) {
            for (c in 0..3) {
                if (game.board[r][c] != 0) {
                    tileCount++
                }
            }
        }
        assertEquals(2, tileCount)
    }

    @Test
    fun testReset() {
        val game = TwentyFortyEightGame()
        // Force update board to test reset
        game.reset()
        assertEquals(0, game.score)
    }
}
