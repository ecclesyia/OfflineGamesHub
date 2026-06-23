package com.example.offlinegameshub.ui.minesweeper

import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.offlinegameshub.data.StatsManager
import com.example.offlinegameshub.game.minesweeper.Difficulty
import com.example.offlinegameshub.game.minesweeper.GameStatus
import com.example.offlinegameshub.game.minesweeper.MinesweeperCell
import com.example.offlinegameshub.game.minesweeper.MinesweeperGame
import com.example.offlinegameshub.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MinesweeperScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val statsManager = remember { StatsManager(context) }
    val game = remember { MinesweeperGame(Difficulty.EASY) }
    
    // States for Compose triggering
    var boardState by remember { mutableStateOf(game.board) }
    var gameStatus by remember { mutableStateOf(game.status) }
    var timeElapsed by remember { mutableStateOf(game.timeElapsed) }
    var remainingMines by remember { mutableStateOf(game.remainingMines) }
    var isFlagMode by remember { mutableStateOf(false) }
    var selectedDifficulty by remember { mutableStateOf(Difficulty.EASY) }

    // Timer effect
    LaunchedEffect(gameStatus) {
        if (gameStatus == GameStatus.PLAYING) {
            while (true) {
                delay(1000)
                game.incrementTime()
                timeElapsed = game.timeElapsed
            }
        }
    }

    // Save stats on game won/lost
    LaunchedEffect(gameStatus) {
        if (gameStatus == GameStatus.WON) {
            statsManager.incrementGamesPlayed("minesweeper")
            statsManager.incrementGamesWon("minesweeper")
        } else if (gameStatus == GameStatus.LOST) {
            statsManager.incrementGamesPlayed("minesweeper")
        }
    }

    fun syncState() {
        boardState = game.board
        gameStatus = game.status
        timeElapsed = game.timeElapsed
        remainingMines = game.remainingMines
    }

    fun resetGame(diff: Difficulty) {
        game.difficulty = diff
        game.reset()
        syncState()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BgDeepDark)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header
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
                text = "MINESWEEPER",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            // Placeholder to align title
            Spacer(modifier = Modifier.size(48.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Difficulty Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BgCardDark)
                .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Difficulty.values().forEach { diff ->
                val isSelected = selectedDifficulty == diff
                TextButton(
                    onClick = {
                        selectedDifficulty = diff
                        resetGame(diff)
                    },
                    colors = ButtonDefaults.textButtonColors(
                        containerColor = if (isSelected) AccentCyan.copy(alpha = 0.15f) else Color.Transparent,
                        contentColor = if (isSelected) AccentCyan else TextSecondary
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = diff.name,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Stats Display Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(BgCardDark)
                .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceSpacey()
        ) {
            // Mines Count
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text("MINES", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    text = String.format("%03d", remainingMines),
                    color = AccentPink,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Reset Button with Emoji Status
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(27.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(AccentCyan.copy(0.2f), AccentPurple.copy(0.2f))
                        )
                    )
                    .border(1.dp, GlassBorder, RoundedCornerShape(27.dp))
                    .combinedClickable(onClick = { resetGame(selectedDifficulty) })
            ) {
                Text(
                    text = when (gameStatus) {
                        GameStatus.IDLE -> "😃"
                        GameStatus.PLAYING -> "😮"
                        GameStatus.WON -> "😎"
                        GameStatus.LOST -> "😵"
                    },
                    fontSize = 28.sp
                )
            }

            // Timer
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text("TIME", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    text = String.format("%03d", timeElapsed),
                    color = AccentGold,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Grid Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(BgCardDark)
                    .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                    .padding(8.dp)
            ) {
                val availableWidth = maxWidth
                val cellSize = (availableWidth - 16.dp) / selectedDifficulty.cols

                Column {
                    for (r in 0 until selectedDifficulty.rows) {
                        Row {
                            for (c in 0 until selectedDifficulty.cols) {
                                val cell = boardState[r][c]
                                MinesweeperCellView(
                                    cell = cell,
                                    cellSize = cellSize,
                                    isFlagMode = isFlagMode,
                                    onReveal = {
                                        game.revealCell(r, c)
                                        syncState()
                                    },
                                    onFlag = {
                                        game.toggleFlag(r, c)
                                        syncState()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tool Bar: Toggle flag mode
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(BgCardDark)
                .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (!isFlagMode) AccentCyan.copy(alpha = 0.15f) else Color.Transparent)
                    .combinedClickable { isFlagMode = false },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text("⛏️ Reveal", color = if (!isFlagMode) AccentCyan else TextSecondary, fontWeight = FontWeight.Bold)
            }
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isFlagMode) AccentPink.copy(alpha = 0.15f) else Color.Transparent)
                    .combinedClickable { isFlagMode = true },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text("🚩 Flag", color = if (isFlagMode) AccentPink else TextSecondary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MinesweeperCellView(
    cell: MinesweeperCell,
    cellSize: androidx.compose.ui.unit.Dp,
    isFlagMode: Boolean,
    onReveal: () -> Unit,
    onFlag: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(cellSize)
            .padding(1.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(
                when {
                    cell.isRevealed -> {
                        if (cell.hasMine) AccentPink.copy(0.3f) else BgDeepDark
                    }
                    else -> BgCardLight
                }
            )
            .border(
                1.dp,
                if (cell.isRevealed) GlassBorder.copy(alpha = 0.2f) else GlassBorder,
                RoundedCornerShape(4.dp)
            )
            .combinedClickable(
                onClick = {
                    if (isFlagMode) onFlag() else onReveal()
                },
                onLongClick = onFlag
            )
    ) {
        if (cell.isRevealed) {
            if (cell.hasMine) {
                Text(text = "💣", fontSize = 14.sp)
            } else if (cell.adjacentMines > 0) {
                Text(
                    text = cell.adjacentMines.toString(),
                    color = getNumberColor(cell.adjacentMines),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else if (cell.isFlagged) {
            Text(text = "🚩", fontSize = 14.sp)
        }
    }
}

private fun getNumberColor(num: Int): Color {
    return when (num) {
        1 -> Num1
        2 -> Num2
        3 -> Num3
        4 -> Num4
        5 -> Num5
        6 -> Num6
        7 -> Num7
        else -> Num8
    }
}

// Custom layout arrangement to avoid Compose import bugs with Arragement.SpaceEvenly vs SpaceAround on some platforms
@Composable
private fun Arrangement.SpaceSpacey(): Arrangement.Horizontal {
    return Arrangement.SpaceAround
}
