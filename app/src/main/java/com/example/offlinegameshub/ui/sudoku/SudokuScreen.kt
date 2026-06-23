package com.example.offlinegameshub.ui.sudoku

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.offlinegameshub.data.StatsManager
import com.example.offlinegameshub.game.sudoku.SudokuDifficulty
import com.example.offlinegameshub.game.sudoku.SudokuGame
import com.example.offlinegameshub.theme.*

@Composable
fun SudokuScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val statsManager = remember { StatsManager(context) }
    var selectedDifficulty by remember { mutableStateOf(SudokuDifficulty.EASY) }
    val game = remember { mutableStateOf(SudokuGame(selectedDifficulty)) }

    // Selected cell indices (-1 means none)
    var selectedRow by remember { mutableStateOf(-1) }
    var selectedCol by remember { mutableStateOf(-1) }
    var isNoteMode by remember { mutableStateOf(false) }

    // Board state tracking
    var board by remember { mutableStateOf(game.value.currentBoard) }
    var initialBoard by remember { mutableStateOf(game.value.initialBoard) }
    var notes by remember { mutableStateOf(game.value.notes) }
    var mistakes by remember { mutableStateOf(game.value.mistakes) }
    var isWon by remember { mutableStateOf(false) }
    var isLost by remember { mutableStateOf(false) }

    fun syncState() {
        board = game.value.currentBoard.map { it.clone() }.toTypedArray()
        initialBoard = game.value.initialBoard.map { it.clone() }.toTypedArray()
        notes = game.value.notes.map { row -> row.map { it.toMutableSet() }.toTypedArray() }.toTypedArray()
        mistakes = game.value.mistakes
        isWon = game.value.isGameWon()
        isLost = game.value.isGameOver()
    }

    fun startNewGame(diff: SudokuDifficulty) {
        selectedDifficulty = diff
        game.value = SudokuGame(diff)
        selectedRow = -1
        selectedCol = -1
        isNoteMode = false
        syncState()
    }

    // Save stats on completion
    LaunchedEffect(isWon, isLost) {
        if (isWon) {
            statsManager.incrementGamesPlayed("sudoku")
            statsManager.incrementGamesWon("sudoku")
        } else if (isLost) {
            statsManager.incrementGamesPlayed("sudoku")
        }
    }

    val selectedValue = if (selectedRow != -1 && selectedCol != -1) board[selectedRow][selectedCol] else 0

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
                text = "SUDOKU",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            // Blank spacer
            Spacer(modifier = Modifier.size(48.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Difficulty Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BgCardDark)
                .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            SudokuDifficulty.values().forEach { diff ->
                val isSelected = selectedDifficulty == diff
                TextButton(
                    onClick = { startNewGame(diff) },
                    colors = ButtonDefaults.textButtonColors(
                        containerColor = if (isSelected) AccentPurple.copy(alpha = 0.15f) else Color.Transparent,
                        contentColor = if (isSelected) AccentPurple else TextSecondary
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

        Spacer(modifier = Modifier.height(12.dp))

        // Mistakes Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Mistakes: $mistakes/${game.value.maxMistakes}",
                color = if (mistakes > 0) AccentPink else TextSecondary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )

            if (isLost || isWon) {
                Text(
                    text = if (isWon) "Victory! 🎉" else "Game Over ❌",
                    color = if (isWon) AccentEmerald else AccentPink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Board Area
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
                    .border(2.dp, GlassBorder, RoundedCornerShape(16.dp))
                    .padding(4.dp)
            ) {
                val boardSize = maxWidth
                val cellSize = boardSize / 9

                Column {
                    for (r in 0..8) {
                        Row {
                            for (c in 0..8) {
                                val valAtCell = board[r][c]
                                val initialVal = initialBoard[r][c]
                                val isInitial = initialVal != 0
                                val isSelected = r == selectedRow && c == selectedCol

                                // Highlight logic
                                val inSameGroup = (r == selectedRow || c == selectedCol ||
                                        (r / 3 == selectedRow / 3 && c / 3 == selectedCol / 3)) && (selectedRow != -1)
                                val matchesSelectedVal = selectedValue != 0 && valAtCell == selectedValue

                                SudokuCellView(
                                    value = valAtCell,
                                    isInitial = isInitial,
                                    isSelected = isSelected,
                                    inSameGroup = inSameGroup,
                                    matchesSelectedVal = matchesSelectedVal,
                                    cellNotes = notes[r][c],
                                    cellSize = cellSize,
                                    row = r,
                                    col = c,
                                    onClick = {
                                        if (!isLost && !isWon) {
                                            selectedRow = r
                                            selectedCol = c
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Controls: Note Mode and Erase
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Note Mode Toggle
            Button(
                onClick = { isNoteMode = !isNoteMode },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isNoteMode) AccentPurple.copy(alpha = 0.25f) else BgCardDark,
                    contentColor = if (isNoteMode) AccentPurple else Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
                    .border(
                        1.dp,
                        if (isNoteMode) AccentPurple else GlassBorder,
                        RoundedCornerShape(14.dp)
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.Create,
                    contentDescription = "Notes",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Notes", fontSize = 14.sp)
            }

            // Erase/Clear Cell
            Button(
                onClick = {
                    if (selectedRow != -1 && selectedCol != -1 && !isLost && !isWon) {
                        game.value.setNumber(selectedRow, selectedCol, 0)
                        syncState()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = BgCardDark,
                    contentColor = AccentPink
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp)
                    .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Erase",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Erase", fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Number Pad
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(BgCardDark)
                .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceSpacey(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            (1..9).forEach { num ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(AccentPurple.copy(alpha = 0.1f))
                        .border(1.dp, GlassBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            if (selectedRow != -1 && selectedCol != -1 && !isLost && !isWon) {
                                if (isNoteMode) {
                                    game.value.toggleNote(selectedRow, selectedCol, num)
                                } else {
                                    game.value.setNumber(selectedRow, selectedCol, num)
                                }
                                syncState()
                            }
                        }
                ) {
                    Text(
                        text = num.toString(),
                        color = AccentPurple,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
fun SudokuCellView(
    value: Int,
    isInitial: Boolean,
    isSelected: Boolean,
    inSameGroup: Boolean,
    matchesSelectedVal: Boolean,
    cellNotes: Set<Int>,
    cellSize: androidx.compose.ui.unit.Dp,
    row: Int,
    col: Int,
    onClick: () -> Unit
) {
    // Custom borders to demarcate the 3x3 grids clearly
    val borderThicknessTop = if (row % 3 == 0 && row != 0) 2.5.dp else 0.5.dp
    val borderThicknessLeft = if (col % 3 == 0 && col != 0) 2.5.dp else 0.5.dp

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(cellSize)
            .padding(
                top = borderThicknessTop,
                start = borderThicknessLeft,
                end = 0.5.dp,
                bottom = 0.5.dp
            )
            .background(
                when {
                    isSelected -> AccentCyan.copy(alpha = 0.25f)
                    matchesSelectedVal -> AccentPurple.copy(alpha = 0.2f)
                    inSameGroup -> AccentPurple.copy(alpha = 0.08f)
                    else -> Color.Transparent
                }
            )
            .border(
                0.5.dp,
                if (isSelected) AccentCyan else GlassBorder.copy(alpha = 0.3f)
            )
            .clickable(onClick = onClick)
    ) {
        if (value != 0) {
            Text(
                text = value.toString(),
                color = if (isInitial) Color.White else AccentCyan,
                fontWeight = if (isInitial) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 18.sp
            )
        } else if (cellNotes.isNotEmpty()) {
            // Render 3x3 notes mini grid inside the cell
            Column(
                modifier = Modifier.fillMaxSize().padding(1.dp),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                for (r in 0..2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (c in 0..2) {
                            val num = r * 3 + c + 1
                            if (cellNotes.contains(num)) {
                                Text(
                                    text = num.toString(),
                                    color = TextSecondary,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Arrangement.SpaceSpacey(): Arrangement.Horizontal {
    return Arrangement.SpaceAround
}
