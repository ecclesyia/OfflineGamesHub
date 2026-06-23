package com.example.offlinegameshub

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.offlinegameshub.ui.dashboard.DashboardScreen
import com.example.offlinegameshub.ui.minesweeper.MinesweeperScreen
import com.example.offlinegameshub.ui.sudoku.SudokuScreen
import com.example.offlinegameshub.ui.chess.ChessScreen
import com.example.offlinegameshub.ui.twentyfortyeight.TwentyFortyEightScreen

@Composable
fun MainNavigation() {
  val backStack = rememberNavBackStack(Main)

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryProvider =
      entryProvider {
        entry<Main> {
          DashboardScreen(onGameClick = { navKey -> backStack.add(navKey) }, modifier = Modifier.fillMaxSize())
        }
        entry<Minesweeper> {
          MinesweeperScreen(onBack = { backStack.removeLastOrNull() }, modifier = Modifier.fillMaxSize())
        }
        entry<Sudoku> {
          SudokuScreen(onBack = { backStack.removeLastOrNull() }, modifier = Modifier.fillMaxSize())
        }
        entry<Chess> {
          ChessScreen(onBack = { backStack.removeLastOrNull() }, modifier = Modifier.fillMaxSize())
        }
        entry<TwentyFortyEight> {
          TwentyFortyEightScreen(onBack = { backStack.removeLastOrNull() }, modifier = Modifier.fillMaxSize())
        }
      },
  )
}
