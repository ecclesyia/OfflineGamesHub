package com.example.offlinegameshub.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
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
import androidx.navigation3.runtime.NavKey
import com.example.offlinegameshub.Chess
import com.example.offlinegameshub.Minesweeper
import com.example.offlinegameshub.Sudoku
import com.example.offlinegameshub.TwentyFortyEight
import com.example.offlinegameshub.data.StatsManager
import com.example.offlinegameshub.data.GameStats
import com.example.offlinegameshub.theme.*

data class GameCardItem(
    val title: String,
    val description: String,
    val category: String,
    val routeKey: NavKey,
    val accentColor: Color,
    val emoji: String
)

@Composable
fun DashboardScreen(onGameClick: (NavKey) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val statsManager = remember { StatsManager(context) }

    // Live update states
    var totalPlayed by remember { mutableStateOf(0) }
    var avgWinRate by remember { mutableStateOf(0) }
    var highScore2048 by remember { mutableStateOf(0) }
    
    // Stats for specific games
    var minesweeperStats by remember { mutableStateOf(statsManager.getStats("minesweeper")) }
    var sudokuStats by remember { mutableStateOf(statsManager.getStats("sudoku")) }
    var chessStats by remember { mutableStateOf(statsManager.getStats("chess")) }
    var twentyfortyeightStats by remember { mutableStateOf(statsManager.getStats("twentyfortyeight")) }

    fun refreshStats() {
        val ms = statsManager.getStats("minesweeper")
        val sd = statsManager.getStats("sudoku")
        val ch = statsManager.getStats("chess")
        val tfe = statsManager.getStats("twentyfortyeight")

        minesweeperStats = ms
        sudokuStats = sd
        chessStats = ch
        twentyfortyeightStats = tfe

        val total = ms.played + sd.played + ch.played + tfe.played
        totalPlayed = total

        val totalWon = ms.won + sd.won + ch.won + tfe.won
        avgWinRate = if (total == 0) 0 else ((totalWon.toFloat() / total.toFloat()) * 100).toInt()
        highScore2048 = statsManager.getHighScore2048()
    }

    LaunchedEffect(Unit) {
        refreshStats()
    }

    val gamesList = remember {
        listOf(
            GameCardItem(
                title = "Minesweeper",
                description = "Clear mines on a grid using logic.",
                category = "FLAG & REVEAL",
                routeKey = Minesweeper,
                accentColor = AccentOrange,
                emoji = "💣"
            ),
            GameCardItem(
                title = "Sudoku",
                description = "9x9 number placement puzzle.",
                category = "LOGIC GRID",
                routeKey = Sudoku,
                accentColor = AccentPurple,
                emoji = "🔢"
            ),
            GameCardItem(
                title = "Chess (2P)",
                description = "Local pass-and-play matches.",
                category = "STRATEGY",
                routeKey = Chess,
                accentColor = AccentGold,
                emoji = "👑"
            ),
            GameCardItem(
                title = "2048 Puzzle",
                description = "Slide and merge matching blocks.",
                category = "SLIDE MERGE",
                routeKey = TwentyFortyEight,
                accentColor = AccentCyan,
                emoji = "🟩"
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BgDeepDark)
            .padding(16.dp)
    ) {
        // App Title/Header
        Spacer(modifier = Modifier.height(28.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "OFFLINE PLAY",
                    color = AccentCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp
                )
                Text(
                    text = "Games Hub",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            IconButton(
                onClick = {
                    statsManager.clearAllStats()
                    refreshStats()
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(BgCardDark)
                    .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Reset Stats",
                    tint = AccentPink
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Hero Stats Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .border(
                    1.dp,
                    Brush.linearGradient(listOf(AccentCyan, AccentPurple)),
                    RoundedCornerShape(24.dp)
                )
                .shadow(16.dp, ambientColor = AccentCyan, spotColor = AccentPurple),
            colors = CardDefaults.cardColors(containerColor = BgCardDark)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = totalPlayed.toString(),
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "GAMES PLAYED",
                        color = TextSecondary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Divider(
                    color = GlassBorder,
                    modifier = Modifier
                        .height(40.dp)
                        .width(1.dp)
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$avgWinRate%",
                        color = AccentEmerald,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "AVG WIN RATE",
                        color = TextSecondary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Divider(
                    color = GlassBorder,
                    modifier = Modifier
                        .height(40.dp)
                        .width(1.dp)
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = highScore2048.toString(),
                        color = AccentGold,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "BEST 2048",
                        color = TextSecondary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "CHOOSE A GAME",
            color = TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Grid of Games
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(gamesList) { gameItem ->
                val stats = when (gameItem.title) {
                    "Minesweeper" -> minesweeperStats
                    "Sudoku" -> sudokuStats
                    "Chess (2P)" -> chessStats
                    "2048 Puzzle" -> twentyfortyeightStats
                    else -> GameStats(0, 0)
                }
                
                GameCard(
                    game = gameItem,
                    stats = stats,
                    onClick = { onGameClick(gameItem.routeKey) }
                )
            }
        }
    }
}

@Composable
fun GameCard(game: GameCardItem, stats: GameStats, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = BgCardLight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header: Emoji & Category
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = game.emoji,
                    fontSize = 26.sp
                )
                Text(
                    text = game.category,
                    color = game.accentColor,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            // Title & Description
            Column {
                Text(
                    text = game.title,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = game.description,
                    color = TextSecondary,
                    fontSize = 10.sp,
                    lineHeight = 14.sp
                )
            }

            // Stats info
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Played: ${stats.played}",
                    color = TextSecondary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Win: ${stats.winRate}%",
                    color = AccentEmerald,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
