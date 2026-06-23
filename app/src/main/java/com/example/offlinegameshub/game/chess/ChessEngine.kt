package com.example.offlinegameshub.game.chess

import kotlin.math.abs

enum class ChessColor {
    WHITE, BLACK
}

enum class PieceType {
    PAWN, ROOK, KNIGHT, BISHOP, QUEEN, KING
}

data class ChessPiece(
    val type: PieceType,
    val color: ChessColor
) {
    val symbol: String
        get() = when (color) {
            ChessColor.WHITE -> when (type) {
                PieceType.PAWN -> "♙"
                PieceType.ROOK -> "♖"
                PieceType.KNIGHT -> "♘"
                PieceType.BISHOP -> "♗"
                PieceType.QUEEN -> "♕"
                PieceType.KING -> "♔"
            }
            ChessColor.BLACK -> when (type) {
                PieceType.PAWN -> "♟"
                PieceType.ROOK -> "♜"
                PieceType.KNIGHT -> "♞"
                PieceType.BISHOP -> "♝"
                PieceType.QUEEN -> "♛"
                PieceType.KING -> "♚"
            }
        }
}

class ChessEngine {
    var board = Array<Array<ChessPiece?>>(8) { Array(8) { null } }
        private set
    var turn = ChessColor.WHITE
        private set
    var moveHistory = mutableListOf<String>()
        private set
    var capturedPieces = mutableListOf<ChessPiece>()
        private set
    var checkedKingPos: Pair<Int, Int>? = null
        private set

    init {
        reset()
    }

    fun reset() {
        board = Array(8) { Array(8) { null } }
        turn = ChessColor.WHITE
        moveHistory.clear()
        capturedPieces.clear()
        checkedKingPos = null

        // Set up pawns
        for (col in 0..7) {
            board[1][col] = ChessPiece(PieceType.PAWN, ChessColor.BLACK)
            board[6][col] = ChessPiece(PieceType.PAWN, ChessColor.WHITE)
        }

        // Set up other pieces
        val backRow = arrayOf(
            PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP,
            PieceType.QUEEN, PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK
        )

        for (col in 0..7) {
            board[0][col] = ChessPiece(backRow[col], ChessColor.BLACK)
            board[7][col] = ChessPiece(backRow[col], ChessColor.WHITE)
        }
    }

    // Returns a list of valid destination coordinates (row, col) for a piece at (fromR, fromC)
    // Crucial: validates if move resolves or avoids checks.
    fun getLegalMoves(fromR: Int, fromC: Int): List<Pair<Int, Int>> {
        val piece = board[fromR][fromC] ?: return emptyList()
        if (piece.color != turn) return emptyList()

        val candidateMoves = getCandidateMoves(fromR, fromC, board)
        
        // Filter out moves that leave the king in check
        return candidateMoves.filter { (toR, toC) ->
            val tempBoard = board.map { it.clone() }.toTypedArray()
            
            // Execute move on temp board
            val movingPiece = tempBoard[fromR][fromC]
            tempBoard[toR][toC] = movingPiece
            tempBoard[fromR][fromC] = null

            // Check if king of current turn is in check on this temp board
            !isKingInCheck(turn, tempBoard)
        }
    }

    private fun getCandidateMoves(r: Int, c: Int, currentBoard: Array<Array<ChessPiece?>>): List<Pair<Int, Int>> {
        val piece = currentBoard[r][c] ?: return emptyList()
        val color = piece.color
        val moves = mutableListOf<Pair<Int, Int>>()

        when (piece.type) {
            PieceType.PAWN -> {
                val dir = if (color == ChessColor.WHITE) -1 else 1
                val startRow = if (color == ChessColor.WHITE) 6 else 1

                // 1 step forward
                val nextR = r + dir
                if (nextR in 0..7 && currentBoard[nextR][c] == null) {
                    moves.add(nextR to c)
                    // 2 steps forward
                    val doubleR = r + 2 * dir
                    if (r == startRow && currentBoard[doubleR][c] == null) {
                        moves.add(doubleR to c)
                    }
                }

                // Captures
                val captureCols = listOf(c - 1, c + 1)
                for (capCol in captureCols) {
                    if (capCol in 0..7 && nextR in 0..7) {
                        val target = currentBoard[nextR][capCol]
                        if (target != null && target.color != color) {
                            moves.add(nextR to capCol)
                        }
                    }
                }
            }

            PieceType.ROOK -> {
                addLineMoves(r, c, 1, 0, color, currentBoard, moves)
                addLineMoves(r, c, -1, 0, color, currentBoard, moves)
                addLineMoves(r, c, 0, 1, color, currentBoard, moves)
                addLineMoves(r, c, 0, -1, color, currentBoard, moves)
            }

            PieceType.BISHOP -> {
                addLineMoves(r, c, 1, 1, color, currentBoard, moves)
                addLineMoves(r, c, 1, -1, color, currentBoard, moves)
                addLineMoves(r, c, -1, 1, color, currentBoard, moves)
                addLineMoves(r, c, -1, -1, color, currentBoard, moves)
            }

            PieceType.QUEEN -> {
                // Combine Rook + Bishop moves
                addLineMoves(r, c, 1, 0, color, currentBoard, moves)
                addLineMoves(r, c, -1, 0, color, currentBoard, moves)
                addLineMoves(r, c, 0, 1, color, currentBoard, moves)
                addLineMoves(r, c, 0, -1, color, currentBoard, moves)
                addLineMoves(r, c, 1, 1, color, currentBoard, moves)
                addLineMoves(r, c, 1, -1, color, currentBoard, moves)
                addLineMoves(r, c, -1, 1, color, currentBoard, moves)
                addLineMoves(r, c, -1, -1, color, currentBoard, moves)
            }

            PieceType.KNIGHT -> {
                val knightOffsets = listOf(
                    -2 to -1, -2 to 1, -1 to -2, -1 to 2,
                    1 to -2, 1 to 2, 2 to -1, 2 to 1
                )
                for ((dr, dc) in knightOffsets) {
                    val nr = r + dr
                    val nc = c + dc
                    if (nr in 0..7 && nc in 0..7) {
                        val target = currentBoard[nr][nc]
                        if (target == null || target.color != color) {
                            moves.add(nr to nc)
                        }
                    }
                }
            }

            PieceType.KING -> {
                for (dr in -1..1) {
                    for (dc in -1..1) {
                        if (dr == 0 && dc == 0) continue
                        val nr = r + dr
                        val nc = c + dc
                        if (nr in 0..7 && nc in 0..7) {
                            val target = currentBoard[nr][nc]
                            if (target == null || target.color != color) {
                                moves.add(nr to nc)
                            }
                        }
                    }
                }
            }
        }
        return moves
    }

    private fun addLineMoves(
        r: Int, c: Int, dr: Int, dc: Int,
        color: ChessColor, currentBoard: Array<Array<ChessPiece?>>,
        moves: MutableList<Pair<Int, Int>>
    ) {
        var nr = r + dr
        var nc = c + dc
        while (nr in 0..7 && nc in 0..7) {
            val target = currentBoard[nr][nc]
            if (target == null) {
                moves.add(nr to nc)
            } else {
                if (target.color != color) {
                    moves.add(nr to nc)
                }
                break // Blocked by piece
            }
            nr += dr
            nc += dc
        }
    }

    // Helper to find King coordinates
    private fun findKing(color: ChessColor, currentBoard: Array<Array<ChessPiece?>>): Pair<Int, Int>? {
        for (r in 0..7) {
            for (c in 0..7) {
                val piece = currentBoard[r][c]
                if (piece != null && piece.type == PieceType.KING && piece.color == color) {
                    return r to c
                }
            }
        }
        return null
    }

    // Checks if the King of 'color' is currently in check
    private fun isKingInCheck(color: ChessColor, currentBoard: Array<Array<ChessPiece?>>): Boolean {
        val kingPos = findKing(color, currentBoard) ?: return false
        
        // Loop through all opponent pieces and check if any can attack the King
        val opponentColor = if (color == ChessColor.WHITE) ChessColor.BLACK else ChessColor.WHITE
        for (r in 0..7) {
            for (c in 0..7) {
                val piece = currentBoard[r][c]
                if (piece != null && piece.color == opponentColor) {
                    val candidateMoves = getCandidateMoves(r, c, currentBoard)
                    if (candidateMoves.contains(kingPos)) {
                        return true
                    }
                }
            }
        }
        return false
    }

    // Returns true if the move was successful
    fun makeMove(fromR: Int, fromC: Int, toR: Int, toC: Int): Boolean {
        val piece = board[fromR][fromC] ?: return false
        if (piece.color != turn) return false

        val legalMoves = getLegalMoves(fromR, fromC)
        if (!legalMoves.contains(toR to toC)) return false

        // Execute Move
        val target = board[toR][toC]
        if (target != null) {
            capturedPieces.add(target)
        }
        
        // Check for Pawn Promotion (auto-promote to Queen for ease of mobile play)
        if (piece.type == PieceType.PAWN && (toR == 0 || toR == 7)) {
            board[toR][toC] = ChessPiece(PieceType.QUEEN, piece.color)
        } else {
            board[toR][toC] = piece
        }
        board[fromR][fromC] = null

        // Add to history
        val moveStr = "${piece.type.name.first()}${getNotation(fromR, fromC)}->${getNotation(toR, toC)}"
        moveHistory.add(moveStr)

        // Alternate turns
        turn = if (turn == ChessColor.WHITE) ChessColor.BLACK else ChessColor.WHITE

        // Check if opposing King is now in check
        checkedKingPos = if (isKingInCheck(turn, board)) findKing(turn, board) else null

        return true
    }

    private fun getNotation(r: Int, c: Int): String {
        val file = ('a'.code + c).toChar()
        val rank = 8 - r
        return "$file$rank"
    }

    fun hasLegalMoves(color: ChessColor): Boolean {
        for (r in 0..7) {
            for (c in 0..7) {
                val piece = board[r][c]
                if (piece != null && piece.color == color) {
                    if (getLegalMoves(r, c).isNotEmpty()) {
                        return true
                    }
                }
            }
        }
        return false
    }

    fun isCheckmate(): Boolean {
        return checkedKingPos != null && !hasLegalMoves(turn)
    }

    fun isStalemate(): Boolean {
        return checkedKingPos == null && !hasLegalMoves(turn)
    }
}
