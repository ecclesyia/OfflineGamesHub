# 🎮 Offline Games Hub

Offline Games Hub is a premium, visually stunning Android application built entirely in **Kotlin** and **Jetpack Compose** using the modern **Navigation3** framework. The application provides a central dashboard to play classic offline games: Minesweeper, Sudoku, Chess (2-Player), and the 2048 sliding puzzle.

It features a cohesive, premium space-dark theme with neon indicators, detailed gameplay statistics, offline persistence via `SharedPreferences`, and a robust suite of local unit tests.

---

## ✨ Features

### 🏠 Main Dashboard
*   **Hero Stats Panel**: Displays cumulative games played, average win rate across all games, and the best score achieved in 2048.
*   **Persistent Progress**: Automatically saves statistics using local storage.
*   **Reset Stats**: Easily clear all progress using the delete icon on the header.
*   **Visual Highlights**: Grid selector with individual game cards detailing play counts, win rates, and custom game tags.

### 💣 Minesweeper
*   **Multiple Difficulties**: Easy (8x8, 10 mines), Medium (12x12, 22 mines), and Hard (16x16, 40 mines).
*   **Anti-Instadeath**: Guarantees that the first clicked cell (and its immediate neighbors) will never contain a mine.
*   **Intuitive Controls**: Supports a toolbar toggle for Dig/Flag modes and long-pressing to quickly place flags.
*   **Classic feedback**: Smileys respond dynamically to clicks, wins, and losses.

### 🔢 Sudoku
*   **Pencil/Notes Mode**: Draft possible digits in empty cells with a mini 3x3 layout.
*   **Visual Assistance**: Highlight the active cell, matching numbers across the board, and its 3x3 grid/row/column block.
*   **Mistakes System**: Standard 3-mistake limit with error indicators.
*   **Custom Generator**: Generates unique, valid boards categorized by difficulty.

### 👑 Chess (Local 2-Player)
*   **FIDE Rules Engine**: Validates movement paths, checks, checkmate, stalemate, and pawn promotion.
*   **Move Helper**: Highlights selected pieces and overlays green dots indicating valid movement destinations.
*   **Captured Pieces Trays**: Displays captured pieces grouped by color directly above and below the board.
*   **Check Warning**: Visually flashes the checked King's tile in red.

### 🟩 2048 Puzzle
*   **Slide Gestures**: Responsive drag listener tracks swipe directions to slide blocks smoothly.
*   **Dynamic Visuals**: Automatically styles block backgrounds in varying neon shades based on tile value.
*   **High Score Tracking**: Instantly saves and updates the best score on the dashboard.

---

## 🛠️ Technology Stack
*   **Language**: Kotlin (JDK 17)
*   **UI Framework**: Jetpack Compose (Declarative UI)
*   **Navigation**: AndroidX Navigation3 (Serializable route keys)
*   **Build Tool**: Gradle (Kotlin DSL, Version Catalog)
*   **Local Persistence**: Android SharedPreferences

---

## 📁 Project Structure

```text
OfflineGamesHub/
├── app/
│   ├── build.gradle.kts       # App-specific build configuration
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/offlinegameshub/
│       │   │   ├── MainActivity.kt        # Entry point
│       │   │   ├── Navigation.kt          # NavHost configuration
│       │   │   ├── NavigationKeys.kt      # Route key declarations
│       │   │   ├── data/
│       │   │   │   └── StatsManager.kt    # SharedPreferences stats persistence
│       │   │   ├── game/
│       │   │   │   ├── minesweeper/       # Minesweeper logic
│       │   │   │   ├── sudoku/            # Sudoku logic & generator
│       │   │   │   ├── chess/             # Chess FIDE rules validation
│       │   │   │   └── twentyfortyeight/  # 2048 sliding/merging engine
│       │   │   ├── theme/                 # Core theme & styling colors
│       │   │   └── ui/                    # Jetpack Compose Screens
│       │   └── res/                   # App launcher icons and XML
│       └── test/                      # Local Unit Tests
└── build.gradle.kts           # Root build configuration
```

---

## 🚀 Building and Running

### 1. Verification & Tests
Verify compilation and run tests directly using the command line:

```powershell
# Compile Kotlin files
.\gradlew compileDebugKotlin

# Run all game logic unit tests
.\gradlew test
```

### 2. Open in Android Studio
1. Open Android Studio.
2. Select **Open an Existing Project** and choose the directory: `C:\Users\themo\.gemini\antigravity\scratch\OfflineGamesHub`.
3. Wait for the Gradle sync to finish.
4. Select a virtual device (emulator) or connect a physical device.
5. Click **Run** (green play icon) or press `Shift + F10` to deploy the app.
