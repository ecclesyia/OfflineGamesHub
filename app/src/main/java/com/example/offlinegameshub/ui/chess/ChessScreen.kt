package com.example.offlinegameshub.ui.chess

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.offlinegameshub.data.StatsManager
import com.example.offlinegameshub.game.chess.ChessColor
import com.example.offlinegameshub.game.chess.ChessEngine
import com.example.offlinegameshub.game.chess.ChessPiece
import com.example.offlinegameshub.theme.*

@Composable
fun ChessScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val statsManager = remember { StatsManager(context) }
    val engine = remember { ChessEngine() }

    // States for triggering UI updates
    var board by remember { mutableStateOf(engine.board.map { it.clone() }.toTypedArray()) }
    var turn by remember { mutableStateOf(engine.turn) }
    var captured by remember { mutableStateOf(engine.capturedPieces.toList()) }
    var checkedKingPos by remember { mutableStateOf(engine.checkedKingPos) }
    var isCheckmate by remember { mutableStateOf(false) }
    var isStalemate by remember { mutableStateOf(false) }

    // Click selection state
    var selectedRow by remember { mutableStateOf(-1) }
    var selectedCol by remember { mutableStateOf(-1) }
    var validMoves by remember { mutableStateOf<List<Pair<Int, Int>>>(emptyList()) }

    fun syncState() {
        board = engine.board.map { it.clone() }.toTypedArray()
        turn = engine.turn
        captured = engine.capturedPieces.toList()
        checkedKingPos = engine.checkedKingPos
        isCheckmate = engine.isCheckmate()
        isStalemate = engine.isStalemate()
    }

    fun handleCellClick(r: Int, c: Int) {
        if (isCheckmate || isStalemate) return

        val piece = board[r][c]
        
        // If clicking a valid move target
        if (validMoves.contains(r to c)) {
            val moved = engine.makeMove(selectedRow, selectedCol, r, c)
            if (moved) {
                selectedRow = -1
                selectedCol = -1
                validMoves = emptyList()
                syncState()
            }
        } 
        // If clicking one's own piece, select it
        else if (piece != null && piece.color == turn) {
            selectedRow = r
            selectedCol = c
            validMoves = engine.getLegalMoves(r, c)
        } 
        // Clicking empty space or enemy piece (not in legal moves)
        else {
            selectedRow = -1
            selectedCol = -1
            validMoves = emptyList()
        }
    }

    fun resetGame() {
        engine.reset()
        selectedRow = -1
        selectedCol = -1
        validMoves = emptyList()
        syncState()
    }

    // Save statistics on game complete
    LaunchedEffect(isCheckmate) {
        if (isCheckmate) {
            statsManager.incrementGamesPlayed("chess")
            // In local pass & play, we just increment won for chess.
            statsManager.incrementGamesWon("chess")
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BgDeepDark)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(BgCardDark)
                    .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = AccentCyan
                )
            }

            Text(
                text = "CHESS (2P)",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            IconButton(
                onClick = { resetGame() },
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(BgCardDark)
                    .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Restart",
                    tint = AccentGold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Status Indicator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(BgCardDark)
                .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (turn == ChessColor.WHITE) "Turn: WHITE" else "Turn: BLACK",
                color = if (turn == ChessColor.WHITE) Color.White else AccentCyan,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            // Dynamic states
            Text(
                text = when {
                    isCheckmate -> "CHECKMATE!"
                    isStalemate -> "STALEMATE!"
                    checkedKingPos != null -> "CHECK!"
                    else -> "Play local"
                },
                color = if (checkedKingPos != null || isCheckmate) AccentPink else TextSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // White captured pieces tray (shown above board for Black pieces that White captured)
        CapturedTray(
            captured = captured.filter { it.color == ChessColor.BLACK },
            title = "White Captured Pieces",
            textColor = Color.White
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Chess Board Container
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(BgCardDark)
                    .border(2.dp, GlassBorder, RoundedCornerShape(12.dp))
                    .padding(4.dp)
            ) {
                val boardSize = maxWidth
                val tileSize = boardSize / 8

                Column {
                    for (r in 0..7) {
                        Row {
                            for (c in 0..7) {
                                val piece = board[r][c]
                                val isTileSelected = r == selectedRow && c == selectedCol
                                val isValidTarget = validMoves.contains(r to c)
                                val isCheckedKing = checkedKingPos?.first == r && checkedKingPos?.second == c

                                ChessTileView(
                                    piece = piece,
                                    tileSize = tileSize,
                                    row = r,
                                    col = c,
                                    isSelected = isTileSelected,
                                    isValidTarget = isValidTarget,
                                    isChecked = isCheckedKing,
                                    onClick = { handleCellClick(r, c) }
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Black captured pieces tray (shown below board)
        CapturedTray(
            captured = captured.filter { it.color == ChessColor.WHITE },
            title = "Black Captured Pieces",
            textColor = AccentCyan
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun ChessTileView(
    piece: ChessPiece?,
    tileSize: androidx.compose.ui.unit.Dp,
    row: Int,
    col: Int,
    isSelected: Boolean,
    isValidTarget: Boolean,
    isChecked: Boolean,
    onClick: () -> Unit
) {
    // Alternate tile colors (light tile vs dark tile)
    val isLightTile = (row + col) % 2 == 0
    val tileBaseColor = if (isLightTile) Color(0xFF33304B) else Color(0xFF1B1832)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(tileSize)
            .background(
                when {
                    isChecked -> AccentPink.copy(alpha = 0.4f)
                    isSelected -> AccentGold.copy(alpha = 0.35f)
                    else -> tileBaseColor
                }
            )
            .clickable(onClick = onClick)
    ) {
        // Draw valid move indicator
        if (isValidTarget) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(AccentGold)
            )
        }

        // Draw Piece
        if (piece != null) {
            Text(
                text = piece.symbol,
                color = if (piece.color == ChessColor.WHITE) Color.White else AccentCyan,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun CapturedTray(captured: List<ChessPiece>, title: String, textColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(BgCardDark)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$title: ",
            color = TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
        if (captured.isEmpty()) {
            Text("-", color = TextSecondary, fontSize = 11.sp)
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                captured.forEach { piece ->
                    Text(
                        text = piece.symbol,
                        color = textColor,
                        fontSize = 18.sp
                    )
                }
            }
        }
    }
}
