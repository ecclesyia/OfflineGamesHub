package com.example.offlinegameshub.game.twentyfortyeight

import kotlin.random.Random

class TwentyFortyEightGame {
    var board = Array(4) { IntArray(4) { 0 } }
        private set
    var score = 0
        private set
    var isGameOver = false
        private set
    var isWon = false
        private set

    init {
        reset()
    }

    fun reset() {
        board = Array(4) { IntArray(4) { 0 } }
        score = 0
        isGameOver = false
        isWon = false
        spawnTile()
        spawnTile()
    }

    private fun spawnTile() {
        val emptyCells = mutableListOf<Pair<Int, Int>>()
        for (r in 0..3) {
            for (c in 0..3) {
                if (board[r][c] == 0) {
                    emptyCells.add(r to c)
                }
            }
        }

        if (emptyCells.isNotEmpty()) {
            val (r, c) = emptyCells[Random.nextInt(emptyCells.size)]
            board[r][c] = if (Random.nextFloat() < 0.9f) 2 else 4
        }
    }

    // Move directions: 0 = Up, 1 = Down, 2 = Left, 3 = Right
    // Returns true if any tile actually moved or merged
    fun move(direction: Int): Boolean {
        if (isGameOver) return false

        var moved = false
        val newBoard = Array(4) { IntArray(4) }
        for (i in 0..3) {
            newBoard[i] = board[i].clone()
        }

        when (direction) {
            0 -> { // UP
                for (c in 0..3) {
                    val list = mutableListOf<Int>()
                    for (r in 0..3) {
                        if (newBoard[r][c] != 0) list.add(newBoard[r][c])
                    }
                    val mergedList = mergeTiles(list)
                    // Write back
                    for (r in 0..3) {
                        val valBefore = newBoard[r][c]
                        val valAfter = if (r < mergedList.size) mergedList[r] else 0
                        newBoard[r][c] = valAfter
                        if (valBefore != valAfter) moved = true
                    }
                }
            }
            1 -> { // DOWN
                for (c in 0..3) {
                    val list = mutableListOf<Int>()
                    for (r in 3 downTo 0) {
                        if (newBoard[r][c] != 0) list.add(newBoard[r][c])
                    }
                    val mergedList = mergeTiles(list)
                    // Write back
                    for (r in 3 downTo 0) {
                        val index = 3 - r
                        val valBefore = newBoard[r][c]
                        val valAfter = if (index < mergedList.size) mergedList[index] else 0
                        newBoard[r][c] = valAfter
                        if (valBefore != valAfter) moved = true
                    }
                }
            }
            2 -> { // LEFT
                for (r in 0..3) {
                    val list = mutableListOf<Int>()
                    for (c in 0..3) {
                        if (newBoard[r][c] != 0) list.add(newBoard[r][c])
                    }
                    val mergedList = mergeTiles(list)
                    // Write back
                    for (c in 0..3) {
                        val valBefore = newBoard[r][c]
                        val valAfter = if (c < mergedList.size) mergedList[c] else 0
                        newBoard[r][c] = valAfter
                        if (valBefore != valAfter) moved = true
                    }
                }
            }
            3 -> { // RIGHT
                for (r in 0..3) {
                    val list = mutableListOf<Int>()
                    for (c in 3 downTo 0) {
                        if (newBoard[r][c] != 0) list.add(newBoard[r][c])
                    }
                    val mergedList = mergeTiles(list)
                    // Write back
                    for (c in 3 downTo 0) {
                        val index = 3 - c
                        val valBefore = newBoard[r][c]
                        val valAfter = if (index < mergedList.size) mergedList[index] else 0
                        newBoard[r][c] = valAfter
                        if (valBefore != valAfter) moved = true
                    }
                }
            }
        }

        if (moved) {
            board = newBoard
            spawnTile()
            checkGameStates()
        }

        return moved
    }

    private fun mergeTiles(list: List<Int>): List<Int> {
        val result = mutableListOf<Int>()
        var i = 0
        while (i < list.size) {
            if (i + 1 < list.size && list[i] == list[i + 1]) {
                val mergedVal = list[i] * 2
                result.add(mergedVal)
                score += mergedVal
                if (mergedVal == 2048) {
                    isWon = true
                }
                i += 2
            } else {
                result.add(list[i])
                i++
            }
        }
        return result
    }

    private fun checkGameStates() {
        // Check if there is any empty cell
        for (r in 0..3) {
            for (c in 0..3) {
                if (board[r][c] == 0) return
            }
        }

        // Check if there is any merge possible horizontally
        for (r in 0..3) {
            for (c in 0..2) {
                if (board[r][c] == board[r][c + 1]) return
            }
        }

        // Check if there is any merge possible vertically
        for (c in 0..3) {
            for (r in 0..2) {
                if (board[r][c] == board[r + 1][c]) return
            }
        }

        isGameOver = true
    }
}
