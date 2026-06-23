package com.example.offlinegameshub

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Main : NavKey
@Serializable data object Minesweeper : NavKey
@Serializable data object Sudoku : NavKey
@Serializable data object Chess : NavKey
@Serializable data object TwentyFortyEight : NavKey
