package com.example.offlinegameshub.game.sudoku

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SudokuTest {

    @Test
    fun testSudokuGeneration() {
        val game = SudokuGame(SudokuDifficulty.EASY)
        assertEquals(0, game.mistakes)
        assertFalse(game.isGameOver())

        // Count clues/filled cells initially
        var clueCount = 0
        for (r in 0..8) {
            for (c in 0..8) {
                if (game.initialBoard[r][c] != 0) {
                    clueCount++
                }
            }
        }
        assertEquals(SudokuDifficulty.EASY.clues, clueCount)
    }

    @Test
    fun testSetCorrectNumber() {
        val game = SudokuGame(SudokuDifficulty.EASY)
        // Find an empty cell
        var emptyR = -1
        var emptyC = -1
        for (r in 0..8) {
            for (c in 0..8) {
                if (game.initialBoard[r][c] == 0) {
                    emptyR = r
                    emptyC = c
                    break
                }
            }
            if (emptyR != -1) break
        }

        assertTrue(emptyR != -1)
        val correctVal = game.solution[emptyR][emptyC]
        val success = game.setNumber(emptyR, emptyC, correctVal)
        
        assertTrue(success)
        assertEquals(correctVal, game.currentBoard[emptyR][emptyC])
        assertEquals(0, game.mistakes)
    }
}
