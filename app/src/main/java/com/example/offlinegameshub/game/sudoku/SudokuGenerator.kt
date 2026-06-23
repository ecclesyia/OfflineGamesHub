package com.example.offlinegameshub.game.sudoku

import kotlin.random.Random

enum class SudokuDifficulty(val clues: Int) {
    EASY(46),
    MEDIUM(35),
    HARD(24)
}

class SudokuGame(val difficulty: SudokuDifficulty = SudokuDifficulty.EASY) {
    var solution = Array(9) { IntArray(9) }
        private set
    var initialBoard = Array(9) { IntArray(9) } // 0 means empty
        private set
    var currentBoard = Array(9) { IntArray(9) }
        private set
    // 3D array or map for notes/pencil marks: 9x9 grid, each cell has a set of numbers 1..9
    var notes = Array(9) { Array(9) { mutableSetOf<Int>() } }
        private set
        
    var mistakes = 0
        private set
    val maxMistakes = 3

    init {
        generatePuzzle()
    }

    fun generatePuzzle() {
        solution = Array(9) { IntArray(9) }
        fillDiagonal()
        fillRemaining(0, 3)
        
        initialBoard = Array(9) { IntArray(9) }
        for (r in 0..8) {
            initialBoard[r] = solution[r].clone()
        }
        
        removeKDigits()
        currentBoard = Array(9) { IntArray(9) }
        for (r in 0..8) {
            currentBoard[r] = initialBoard[r].clone()
        }
        notes = Array(9) { Array(9) { mutableSetOf() } }
        mistakes = 0
    }

    private fun fillDiagonal() {
        for (i in 0..8 step 3) {
            fillBox(i, i)
        }
    }

    private fun fillBox(row: Int, col: Int) {
        val numList = (1..9).shuffled()
        var index = 0
        for (i in 0..2) {
            for (j in 0..2) {
                solution[row + i][col + j] = numList[index++]
            }
        }
    }

    private fun fillRemaining(i: Int, j: Int): Boolean {
        var row = i
        var col = j
        if (col >= 9 && row < 8) {
            row += 1
            col = 0
        }
        if (row >= 9 && col >= 9) return true

        if (row < 3) {
            if (col < 3) col = 3
        } else if (row < 6) {
            if (col == (row / 3) * 3) col += 3
        } else {
            if (col == 6) {
                row += 1
                col = 0
                if (row >= 9) return true
            }
        }

        for (num in 1..9) {
            if (checkSafe(row, col, num)) {
                solution[row][col] = num
                if (fillRemaining(row, col + 1)) return true
                solution[row][col] = 0
            }
        }
        return false
    }

    private fun checkSafe(row: Int, col: Int, num: Int): Boolean {
        return !isInRow(row, num) &&
               !isInCol(col, num) &&
               !isInBox(row - row % 3, col - col % 3, num)
    }

    private fun isInRow(row: Int, num: Int): Boolean {
        for (col in 0..8) {
            if (solution[row][col] == num) return true
        }
        return false
    }

    private fun isInCol(col: Int, num: Int): Boolean {
        for (row in 0..8) {
            if (solution[row][col] == num) return true
        }
        return false
    }

    private fun isInBox(rowStart: Int, colStart: Int, num: Int): Boolean {
        for (i in 0..2) {
            for (j in 0..2) {
                if (solution[rowStart + i][colStart + j] == num) return true
            }
        }
        return false
    }

    private fun removeKDigits() {
        val totalCells = 81
        val cellsToRemove = totalCells - difficulty.clues
        var count = 0
        while (count < cellsToRemove) {
            val cellId = Random.nextInt(81)
            val r = cellId / 9
            val c = cellId % 9
            if (initialBoard[r][c] != 0) {
                initialBoard[r][c] = 0
                count++
            }
        }
    }

    // Set a number in a cell
    // Returns true if correct (matches solution), false otherwise
    fun setNumber(row: Int, col: Int, num: Int): Boolean {
        if (initialBoard[row][col] != 0) return true // Cannot modify initial digits
        if (num !in 0..9) return false // 0 represents clearing

        if (num == 0) {
            currentBoard[row][col] = 0
            notes[row][col].clear()
            return true
        }

        if (solution[row][col] == num) {
            currentBoard[row][col] = num
            notes[row][col].clear()
            // Remove this number from notes of neighbors
            removeNoteFromNeighbors(row, col, num)
            return true
        } else {
            mistakes++
            return false
        }
    }

    private fun removeNoteFromNeighbors(r: Int, c: Int, num: Int) {
        // Row
        for (col in 0..8) {
            notes[r][col].remove(num)
        }
        // Column
        for (row in 0..8) {
            notes[row][c].remove(num)
        }
        // Box
        val boxR = r - r % 3
        val boxC = c - c % 3
        for (i in 0..2) {
            for (j in 0..2) {
                notes[boxR + i][boxC + j].remove(num)
            }
        }
    }

    fun toggleNote(row: Int, col: Int, num: Int) {
        if (initialBoard[row][col] != 0 || currentBoard[row][col] != 0) return
        if (num !in 1..9) return

        if (notes[row][col].contains(num)) {
            notes[row][col].remove(num)
        } else {
            notes[row][col].add(num)
        }
    }

    fun isGameWon(): Boolean {
        for (r in 0..8) {
            for (c in 0..8) {
                if (currentBoard[r][c] != solution[r][c]) return false
            }
        }
        return mistakes < maxMistakes
    }

    fun isGameOver(): Boolean {
        return mistakes >= maxMistakes
    }
}
