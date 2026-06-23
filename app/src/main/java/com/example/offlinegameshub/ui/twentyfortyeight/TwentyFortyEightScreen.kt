package com.example.offlinegameshub.ui.twentyfortyeight

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.offlinegameshub.data.StatsManager
import com.example.offlinegameshub.game.twentyfortyeight.TwentyFortyEightGame
import com.example.offlinegameshub.theme.*

@Composable
fun TwentyFortyEightScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val statsManager = remember { StatsManager(context) }
    val game = remember { TwentyFortyEightGame() }

    var board by remember { mutableStateOf(game.board.map { it.clone() }.toTypedArray()) }
    var score by remember { mutableStateOf(game.score) }
    var highScore by remember { mutableStateOf(statsManager.getHighScore2048()) }
    var isGameOver by remember { mutableStateOf(game.isGameOver) }
    var isWon by remember { mutableStateOf(game.isWon) }

    fun syncState() {
        board = game.board.map { it.clone() }.toTypedArray()
        score = game.score
        statsManager.saveHighScore2048(score)
        highScore = statsManager.getHighScore2048()
        isGameOver = game.isGameOver
        isWon = game.isWon
    }

    fun handleSwipe(direction: Int) {
        if (isGameOver) return
        val moved = game.move(direction)
        if (moved) {
            syncState()
        }
    }

    fun resetGame() {
        game.reset()
        syncState()
    }

    // Save stats on game completion
    LaunchedEffect(isGameOver, isWon) {
        if (isWon) {
            statsManager.incrementGamesPlayed("twentyfortyeight")
            statsManager.incrementGamesWon("twentyfortyeight")
        } else if (isGameOver) {
            statsManager.incrementGamesPlayed("twentyfortyeight")
        }
    }

    // Swiping gesture variables
    var accumulatedDragX = 0f
    var accumulatedDragY = 0f
    val swipeThreshold = 80f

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
                text = "2048 PUZZLE",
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
                    contentDescription = "Reset",
                    tint = AccentEmerald
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Scores Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Current Score Card
            Card(
                colors = CardDefaults.cardColors(containerColor = BgCardDark),
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, GlassBorder, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("SCORE", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = score.toString(),
                        color = AccentCyan,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // High Score Card
            Card(
                colors = CardDefaults.cardColors(containerColor = BgCardDark),
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, GlassBorder, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("BEST", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = highScore.toString(),
                        color = AccentGold,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Swipe Gesture Playboard
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = {
                            accumulatedDragX = 0f
                            accumulatedDragY = 0f
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            accumulatedDragX += dragAmount.x
                            accumulatedDragY += dragAmount.y
                        },
                        onDragEnd = {
                            val absX = kotlin.math.abs(accumulatedDragX)
                            val absY = kotlin.math.abs(accumulatedDragY)
                            if (maxOf(absX, absY) > swipeThreshold) {
                                if (absX > absY) {
                                    if (accumulatedDragX > 0) handleSwipe(3) else handleSwipe(2) // Right / Left
                                } else {
                                    if (accumulatedDragY > 0) handleSwipe(1) else handleSwipe(0) // Down / Up
                                }
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(BgCardDark)
                    .border(2.dp, GlassBorder, RoundedCornerShape(16.dp))
                    .padding(8.dp)
            ) {
                val boardSize = maxWidth
                val cellSize = (boardSize - 16.dp) / 4

                Column {
                    for (r in 0..3) {
                        Row {
                            for (c in 0..3) {
                                val value = board[r][c]
                                TileView(value = value, cellSize = cellSize)
                            }
                        }
                    }
                }

                // Overlay for game status
                if (isGameOver || isWon) {
                    Box(
                        modifier = Modifier
                            .size(boardSize)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black.copy(alpha = 0.8f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isWon) "YOU WIN! 🎉" else "GAME OVER ❌",
                                color = if (isWon) AccentEmerald else AccentPink,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { resetGame() },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Play Again", color = BgDeepDark, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Swipe to slide tiles and merge matching numbers!",
            color = TextSecondary,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}

@Composable
fun TileView(value: Int, cellSize: androidx.compose.ui.unit.Dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(cellSize)
            .padding(4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(getTileColor(value))
            .border(
                1.dp,
                if (value > 0) Color.Transparent else GlassBorder.copy(alpha = 0.15f),
                RoundedCornerShape(8.dp)
            )
    ) {
        if (value > 0) {
            Text(
                text = value.toString(),
                color = if (value <= 4) BgDeepDark else Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = if (value >= 1024) 16.sp else 20.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun getTileColor(value: Int): Color {
    return when (value) {
        2 -> Color(0xFF80DEEA)      // Soft cyan
        4 -> AccentCyan             // Neon cyan
        8 -> AccentPurple.copy(0.7f)
        16 -> AccentPurple
        32 -> AccentGold.copy(0.8f)
        64 -> AccentGold
        128 -> AccentOrange.copy(0.8f)
        256 -> AccentOrange
        512 -> AccentPink.copy(0.8f)
        1024 -> AccentPink
        2048 -> Color(0xFFD500F9)   // Deep magenta
        else -> BgCardLight         // Empty tile color
    }
}
