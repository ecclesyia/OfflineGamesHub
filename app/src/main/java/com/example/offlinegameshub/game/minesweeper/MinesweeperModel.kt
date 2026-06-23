package com.example.offlinegameshub.game.minesweeper

import kotlin.random.Random

enum class Difficulty(val rows: Int, val cols: Int, val mines: Int) {
    EASY(8, 8, 10),
    MEDIUM(12, 12, 22),
    HARD(16, 16, 40)
}

enum class GameStatus {
    IDLE, PLAYING, WON, LOST
}

data class MinesweeperCell(
    val row: Int,
    val col: Int,
    val hasMine: Boolean = false,
    val isRevealed: Boolean = false,
    val isFlagged: Boolean = false,
    val adjacentMines: Int = 0
)

class MinesweeperGame(var difficulty: Difficulty = Difficulty.EASY) {
    var board = List(difficulty.rows) { r -> List(difficulty.cols) { c -> MinesweeperCell(r, c) } }
        private set
    var status = GameStatus.IDLE
        private set
    var timeElapsed = 0
        private set
    var remainingMines = difficulty.mines
        private set

    fun reset() {
        board = List(difficulty.rows) { r -> List(difficulty.cols) { c -> MinesweeperCell(r, c) } }
        status = GameStatus.IDLE
        timeElapsed = 0
        remainingMines = difficulty.mines
    }

    fun incrementTime() {
        if (status == GameStatus.PLAYING) {
            timeElapsed++
        }
    }

    private fun generateMines(clickRow: Int, clickCol: Int) {
        val allCoords = mutableListOf<Pair<Int, Int>>()
        for (r in 0 until difficulty.rows) {
            for (c in 0 until difficulty.cols) {
                // Avoid placing mine on click location or its 8 neighbors
                if (kotlin.math.abs(r - clickRow) > 1 || kotlin.math.abs(c - clickCol) > 1) {
                    allCoords.add(r to c)
                }
            }
        }

        // If not enough spaces outside neighbors, just avoid click location itself
        if (allCoords.size < difficulty.mines) {
            allCoords.clear()
            for (r in 0 until difficulty.rows) {
                for (c in 0 until difficulty.cols) {
                    if (r != clickRow || c != clickCol) {
                        allCoords.add(r to c)
                    }
                }
            }
        }

        val mineCoords = allCoords.shuffled().take(difficulty.mines).toSet()
        val tempBoard = board.map { rowList ->
            rowList.map { cell ->
                cell.copy(hasMine = mineCoords.contains(cell.row to cell.col))
            }
        }

        // Calculate adjacent mines
        board = tempBoard.map { rowList ->
            rowList.map { cell ->
                if (cell.hasMine) {
                    cell
                } else {
                    val adj = countAdjacentMines(tempBoard, cell.row, cell.col)
                    cell.copy(adjacentMines = adj)
                }
            }
        }
    }

    private fun countAdjacentMines(tempBoard: List<List<MinesweeperCell>>, r: Int, c: Int): Int {
        var count = 0
        for (dr in -1..1) {
            for (dc in -1..1) {
                val nr = r + dr
                val nc = c + dc
                if (nr in 0 until difficulty.rows && nc in 0 until difficulty.cols) {
                    if (tempBoard[nr][nc].hasMine) {
                        count++
                    }
                }
            }
        }
        return count
    }

    fun revealCell(r: Int, c: Int) {
        if (status == GameStatus.WON || status == GameStatus.LOST) return
        if (r !in 0 until difficulty.rows || c !in 0 until difficulty.cols) return

        val cell = board[r][c]
        if (cell.isRevealed || cell.isFlagged) return

        if (status == GameStatus.IDLE) {
            generateMines(r, c)
            status = GameStatus.PLAYING
        }

        if (board[r][c].hasMine) {
            // Hit a mine! Game Over.
            revealAllMines()
            status = GameStatus.LOST
            return
        }

        // Perform reveal
        val mutableBoard = board.map { it.toMutableList() }.toMutableList()
        floodFill(mutableBoard, r, c)
        board = mutableBoard.map { it.toList() }

        checkVictory()
    }

    private fun floodFill(mutableBoard: MutableList<MutableList<MinesweeperCell>>, r: Int, c: Int) {
        val cell = mutableBoard[r][c]
        if (cell.isRevealed || cell.isFlagged || cell.hasMine) return

        mutableBoard[r][c] = cell.copy(isRevealed = true)

        if (cell.adjacentMines == 0) {
            for (dr in -1..1) {
                for (dc in -1..1) {
                    val nr = r + dr
                    val nc = c + dc
                    if (nr in 0 until difficulty.rows && nc in 0 until difficulty.cols) {
                        floodFill(mutableBoard, nr, nc)
                    }
                }
            }
        }
    }

    fun toggleFlag(r: Int, c: Int) {
        if (status == GameStatus.WON || status == GameStatus.LOST) return
        if (status == GameStatus.IDLE) {
            // Can't flag on first click (idle), force playing first or just let it pass
            status = GameStatus.PLAYING
            generateMines(r, c)
        }

        val cell = board[r][c]
        if (cell.isRevealed) return

        val newFlagState = !cell.isFlagged
        board = board.map { rowList ->
            rowList.map { item ->
                if (item.row == r && item.col == c) {
                    item.copy(isFlagged = newFlagState)
                } else {
                    item
                }
            }
        }

        remainingMines += if (newFlagState) -1 else 1
        checkVictory()
    }

    private fun revealAllMines() {
        board = board.map { rowList ->
            rowList.map { cell ->
                if (cell.hasMine) cell.copy(isRevealed = true) else cell
            }
        }
    }

    private fun checkVictory() {
        var unrevealedSafeCells = 0
        for (r in 0 until difficulty.rows) {
            for (c in 0 until difficulty.cols) {
                val cell = board[r][c]
                if (!cell.hasMine && !cell.isRevealed) {
                    unrevealedSafeCells++
                }
            }
        }
        if (unrevealedSafeCells == 0) {
            status = GameStatus.WON
            // Auto flag remaining mines
            board = board.map { rowList ->
                rowList.map { cell ->
                    if (cell.hasMine && !cell.isFlagged) cell.copy(isFlagged = true) else cell
                }
            }
            remainingMines = 0
        }
    }
}
